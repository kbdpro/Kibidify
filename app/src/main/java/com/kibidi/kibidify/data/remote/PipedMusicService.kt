package com.kibidi.kibidify.data.remote

import com.kibidi.kibidify.data.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

object PipedMusicService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    // High availability instances with auto-fallback
    private val INSTANCES = listOf(
        "https://pipedapi.kavin.rocks",
        "https://api.piped.privacydev.net",
        "https://piped-api.lunar.icu",
        "https://pipedapi.tokhmi.xyz",
        "https://pipedapi.leptons.xyz"
    )

    private var currentInstanceIndex = 0

    private fun getBaseUrl(): String {
        return INSTANCES[currentInstanceIndex % INSTANCES.size]
    }

    private fun switchToNextInstance() {
        currentInstanceIndex = (currentInstanceIndex + 1) % INSTANCES.size
    }

    /**
     * Search songs across YouTube Music via Piped
     */
    suspend fun searchSongs(query: String): List<Song> = withContext(Dispatchers.IO) {
        val encodedQuery = URLEncoder.encode(query, "UTF-8")
        val attempts = INSTANCES.size

        for (i in 0 until attempts) {
            val url = "${getBaseUrl()}/search?q=$encodedQuery&filter=music_songs"
            try {
                val request = Request.Builder().url(url).build()
                val response = client.newCall(request).execute()
                if (response.isSuccessful) {
                    val bodyString = response.body?.string() ?: return@withContext emptyList()
                    val root = json.parseToJsonElement(bodyString).jsonObject
                    val items = root["items"]?.jsonArray ?: return@withContext emptyList()

                    val songs = mutableListOf<Song>()
                    for (item in items) {
                        val obj = item.jsonObject
                        val itemUrl = obj["url"]?.jsonPrimitive?.contentOrNull ?: ""
                        val videoId = itemUrl.removePrefix("/watch?v=")
                        if (videoId.isNotEmpty()) {
                            val title = obj["title"]?.jsonPrimitive?.contentOrNull ?: "Bilinmeyen Şarkı"
                            val artist = obj["uploaderName"]?.jsonPrimitive?.contentOrNull ?: "Bilinmeyen Sanatçı"
                            val duration = obj["duration"]?.jsonPrimitive?.longOrNull ?: 0L
                            val thumb = obj["thumbnail"]?.jsonPrimitive?.contentOrNull ?: ""

                            songs.add(
                                Song(
                                    id = videoId,
                                    title = title,
                                    artist = artist,
                                    durationSeconds = duration,
                                    thumbnailUrl = thumb
                                )
                            )
                        }
                    }
                    if (songs.isNotEmpty()) return@withContext songs
                }
            } catch (e: Exception) {
                // Fallback to next healthy instance
                switchToNextInstance()
            }
        }
        emptyList()
    }

    /**
     * Extract pure high-quality Opus / AAC audio stream URL and related songs for autoplay
     */
    suspend fun getStreamAndRelated(videoId: String): Pair<String, List<Song>> = withContext(Dispatchers.IO) {
        val attempts = INSTANCES.size

        for (i in 0 until attempts) {
            val url = "${getBaseUrl()}/streams/$videoId"
            try {
                val request = Request.Builder().url(url).build()
                val response = client.newCall(request).execute()
                if (response.isSuccessful) {
                    val bodyString = response.body?.string() ?: continue
                    val root = json.parseToJsonElement(bodyString).jsonObject

                    // 1. Extract pure audio stream (Opus preferred for ultra-lightweight streaming)
                    val audioStreams = root["audioStreams"]?.jsonArray ?: continue
                    var bestAudioUrl = ""
                    var highestBitrate = 0

                    for (stream in audioStreams) {
                        val streamObj = stream.jsonObject
                        val streamUrl = streamObj["url"]?.jsonPrimitive?.contentOrNull ?: ""
                        val bitrate = streamObj["bitrate"]?.jsonPrimitive?.longOrNull?.toInt() ?: 0
                        val mimeType = streamObj["mimeType"]?.jsonPrimitive?.contentOrNull ?: ""

                        // Prefer opus/webm or aac
                        if (streamUrl.isNotEmpty() && (bitrate > highestBitrate || bestAudioUrl.isEmpty())) {
                            bestAudioUrl = streamUrl
                            highestBitrate = bitrate
                        }
                    }

                    // 2. Extract related songs for Autoplay / Smart Radio
                    val relatedStreams = root["relatedStreams"]?.jsonArray ?: emptyList()
                    val relatedSongs = mutableListOf<Song>()

                    for (rel in relatedStreams) {
                        val relObj = rel.jsonObject
                        val relUrl = relObj["url"]?.jsonPrimitive?.contentOrNull ?: ""
                        val relId = relUrl.removePrefix("/watch?v=")
                        if (relId.isNotEmpty() && relId != videoId) {
                            val title = relObj["title"]?.jsonPrimitive?.contentOrNull ?: "Önerilen Şarkı"
                            val artist = relObj["uploaderName"]?.jsonPrimitive?.contentOrNull ?: "Sanatçı"
                            val duration = relObj["duration"]?.jsonPrimitive?.longOrNull ?: 0L
                            val thumb = relObj["thumbnail"]?.jsonPrimitive?.contentOrNull ?: ""

                            relatedSongs.add(
                                Song(
                                    id = relId,
                                    title = title,
                                    artist = artist,
                                    durationSeconds = duration,
                                    thumbnailUrl = thumb
                                )
                            )
                        }
                    }

                    if (bestAudioUrl.isNotEmpty()) {
                        return@withContext Pair(bestAudioUrl, relatedSongs)
                    }
                }
            } catch (e: Exception) {
                switchToNextInstance()
            }
        }
        Pair("", emptyList())
    }
}
