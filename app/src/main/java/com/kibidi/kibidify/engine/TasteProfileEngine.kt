package com.kibidi.kibidify.engine

import android.content.Context
import android.content.SharedPreferences
import com.kibidi.kibidify.data.model.Song

class TasteProfileEngine(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("kibidify_taste_profile", Context.MODE_PRIVATE)

    /**
     * Record listening analytics to train local taste profile
     */
    fun recordPlayback(song: Song, playedMs: Long, totalMs: Long) {
        if (totalMs <= 0) return

        val ratio = playedMs.toFloat() / totalMs.toFloat()
        val artistKey = "artist_${song.artist.lowercase().trim()}"
        val currentArtistScore = prefs.getInt(artistKey, 0)

        val skipKey = "skip_${song.id}"
        val likeKey = "like_${song.id}"

        if (ratio >= 0.70f) {
            // Highly liked!
            prefs.edit()
                .putInt(artistKey, currentArtistScore + 3)
                .putBoolean(likeKey, true)
                .apply()
        } else if (playedMs < 15_000 && ratio < 0.20f) {
            // Early skip! Negative affinity
            prefs.edit()
                .putInt(artistKey, (currentArtistScore - 2).coerceAtLeast(-10))
                .putBoolean(skipKey, true)
                .apply()
        }
    }

    /**
     * Rank a list of candidate songs based on personalized listening habits
     */
    fun rankCandidateSongs(candidates: List<Song>, recentlyPlayedIds: Set<String>): List<Song> {
        return candidates
            .filterNot { recentlyPlayedIds.contains(it.id) }
            .filterNot { prefs.getBoolean("skip_${it.id}", false) } // Filter disliked tracks
            .sortedByDescending { song ->
                val artistKey = "artist_${song.artist.lowercase().trim()}"
                val artistScore = prefs.getInt(artistKey, 0)
                val isLiked = if (prefs.getBoolean("like_${song.id}", false)) 10 else 0
                artistScore + isLiked
            }
    }
}
