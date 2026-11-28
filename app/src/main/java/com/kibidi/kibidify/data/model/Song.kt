package com.kibidi.kibidify.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Song(
    val id: String,
    val title: String,
    val artist: String,
    val durationSeconds: Long = 0,
    val thumbnailUrl: String = "",
    val streamUrl: String = "",
    val uploaderUrl: String = "",
    val isLive: Boolean = false
) {
    val durationFormatted: String
        get() {
            val minutes = durationSeconds / 60
            val seconds = durationSeconds % 60
            return "%d:%02d".format(minutes, seconds)
        }
}
