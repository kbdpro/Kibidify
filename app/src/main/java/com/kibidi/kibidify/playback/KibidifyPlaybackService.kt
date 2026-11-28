package com.kibidi.kibidify.playback

import android.app.PendingIntent
import android.content.Intent
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.kibidi.kibidify.MainActivity
import com.kibidi.kibidify.data.model.Song
import com.kibidi.kibidify.engine.AutoplayManager
import java.io.File

@OptIn(UnstableApi::class)
class KibidifyPlaybackService : MediaSessionService() {

    private var mediaSession: MediaSession? = null
    lateinit var player: ExoPlayer
        private set

    lateinit var autoplayManager: AutoplayManager
        private set

    private var currentSong: Song? = null
    private var playbackStartMs: Long = 0L

    companion object {
        private var simpleCache: SimpleCache? = null

        @Synchronized
        fun getCache(context: android.content.Context, maxMb: Int): SimpleCache {
            if (simpleCache == null) {
                val cacheDir = File(context.cacheDir, "audio_cache")
                val evictor = LeastRecentlyUsedCacheEvictor(maxMb.toLong() * 1024 * 1024)
                simpleCache = SimpleCache(cacheDir, evictor)
            }
            return simpleCache!!
        }
    }

    override fun onCreate() {
        super.onCreate()
        autoplayManager = AutoplayManager(this)

        // 1. Ultra-light pure Audio Renderers Factory
        val renderersFactory = DefaultRenderersFactory(this)
            .setExtensionRendererMode(DefaultRenderersFactory.EXTENSION_RENDERER_MODE_OFF)

        // 2. Audio-only caching data source
        val httpDataSource = DefaultHttpDataSource.Factory()
            .setUserAgent("Kibidify/1.0.0 (Linux; Android)")
            .setConnectTimeoutMs(8000)
            .setReadTimeoutMs(15000)

        val cacheDataSourceFactory = CacheDataSource.Factory()
            .setCache(getCache(this, 50))
            .setUpstreamDataSourceFactory(httpDataSource)
            .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)

        val mediaSourceFactory = DefaultMediaSourceFactory(cacheDataSourceFactory)

        // 3. Audio Attributes (automatic ducking & pause on call)
        val audioAttributes = AudioAttributes.Builder()
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .setUsage(C.USAGE_MEDIA)
            .build()

        player = ExoPlayer.Builder(this, renderersFactory)
            .setMediaSourceFactory(mediaSourceFactory)
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_NETWORK)
            .build()

        player.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED) {
                    onSongFinished()
                }
            }
        })

        // 4. Activity pending intent for notification clicks
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        mediaSession = MediaSession.Builder(this, player)
            .setSessionActivity(pendingIntent)
            .build()
    }

    fun playSong(song: Song) {
        currentSong = song
        playbackStartMs = System.currentTimeMillis()

        autoplayManager.startSong(song) { streamUrl ->
            val metadata = MediaMetadata.Builder()
                .setTitle(song.title)
                .setArtist(song.artist)
                .setArtworkUri(android.net.Uri.parse(song.thumbnailUrl))
                .build()

            val mediaItem = MediaItem.Builder()
                .setUri(streamUrl)
                .setMediaMetadata(metadata)
                .build()

            player.setMediaItem(mediaItem)
            player.prepare()
            player.play()
        }
    }

    private fun onSongFinished() {
        currentSong?.let { song ->
            val playedDuration = player.currentPosition
            val totalDuration = player.duration
            autoplayManager.recordTrackCompleted(song, playedDuration, totalDuration)
        }

        // Auto play next song from smart radio queue
        val nextSong = autoplayManager.getNextAutoplaySong()
        if (nextSong != null) {
            playSong(nextSong)
        }
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        return mediaSession
    }

    override fun onDestroy() {
        mediaSession?.run {
            player.release()
            release()
            mediaSession = null
        }
        super.onDestroy()
    }
}
