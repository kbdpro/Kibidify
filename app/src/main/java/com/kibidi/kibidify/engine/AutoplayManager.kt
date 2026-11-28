package com.kibidi.kibidify.engine

import android.content.Context
import com.kibidi.kibidify.data.model.Song
import com.kibidi.kibidify.data.remote.PipedMusicService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AutoplayManager(private val context: Context) {

    private val tasteProfile = TasteProfileEngine(context)
    private val scope = CoroutineScope(Dispatchers.Default)

    private val _queue = MutableStateFlow<List<Song>>(emptyList())
    val queue: StateFlow<List<Song>> = _queue.asStateFlow()

    private val recentlyPlayed = mutableSetOf<String>()

    var isAutoplayEnabled: Boolean = true

    /**
     * Start playing a seed song and trigger smart radio / autoplay queue
     */
    fun startSong(song: Song, onStreamReady: (String) -> Unit) {
        recentlyPlayed.add(song.id)
        if (recentlyPlayed.size > 100) {
            recentlyPlayed.remove(recentlyPlayed.first())
        }

        scope.launch {
            val (streamUrl, related) = PipedMusicService.getStreamAndRelated(song.id)
            if (streamUrl.isNotEmpty()) {
                onStreamReady(streamUrl)
            }

            if (isAutoplayEnabled && related.isNotEmpty()) {
                val ranked = tasteProfile.rankCandidateSongs(related, recentlyPlayed)
                _queue.value = ranked
            }
        }
    }

    /**
     * Get the next song when current track ends
     */
    fun getNextAutoplaySong(): Song? {
        val currentQueue = _queue.value
        if (currentQueue.isEmpty()) return null

        val nextSong = currentQueue.first()
        _queue.value = currentQueue.drop(1)
        return nextSong
    }

    fun recordTrackCompleted(song: Song, playedMs: Long, totalMs: Long) {
        tasteProfile.recordPlayback(song, playedMs, totalMs)
    }

    fun clearQueue() {
        _queue.value = emptyList()
    }
}
