package com.kibidi.kibidify.data.remote

import com.kibidi.kibidify.data.model.LyricsResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

object LrcLibService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    /**
     * Fetch synchronized karaoke-style lyrics from LRCLIB
     */
    suspend fun getLyrics(trackName: String, artistName: String, durationSeconds: Long): LyricsResponse? =
        withContext(Dispatchers.IO) {
            try {
                // Clean track title (strip "(Official Audio)", "[4K]", etc.)
                val cleanTitle = trackName
                    .replace(Regex("""\s*[\(\[][^()\[\]]*(official|audio|video|lyrics|hd|4k)[^()\[\]]*[\)\]]""", RegexOption.IGNORE_CASE), "")
                    .trim()

                val encodedTrack = URLEncoder.encode(cleanTitle, "UTF-8")
                val encodedArtist = URLEncoder.encode(artistName, "UTF-8")
                val url = "https://lrclib.net/api/get?track_name=$encodedTrack&artist_name=$encodedArtist&duration=$durationSeconds"

                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", "Kibidify/1.0.0 (Android; https://github.com/kibidify)")
                    .build()

                val response = client.newCall(request).execute()
                if (response.isSuccessful) {
                    val bodyString = response.body?.string() ?: return@withContext null
                    return@withContext json.decodeFromString<LyricsResponse>(bodyString)
                }
            } catch (e: Exception) {
                // Ignore lyrics failure gracefully
            }
            null
        }
}
