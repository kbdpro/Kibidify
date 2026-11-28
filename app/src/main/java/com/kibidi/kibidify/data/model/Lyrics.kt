package com.kibidi.kibidify.data.model

import kotlinx.serialization.Serializable

@Serializable
data class LyricsLine(
    val timeMs: Long,
    val text: String
)

@Serializable
data class LyricsResponse(
    val id: Long? = null,
    val trackName: String? = null,
    val artistName: String? = null,
    val plainLyrics: String? = null,
    val syncedLyrics: String? = null
) {
    fun parseSyncedLines(): List<LyricsLine> {
        val raw = syncedLyrics ?: return emptyList()
        val lines = mutableListOf<LyricsLine>()
        val regex = Regex("""\[(\d{2}):(\d{2})\.(\d{2,3})\](.*)""")

        raw.lines().forEach { line ->
            val match = regex.find(line.trim())
            if (match != null) {
                val min = match.groupValues[1].toLongOrNull() ?: 0L
                val sec = match.groupValues[2].toLongOrNull() ?: 0L
                val msStr = match.groupValues[3]
                val ms = if (msStr.length == 2) msStr.toLong() * 10 else msStr.toLong()
                val totalMs = (min * 60 + sec) * 1000 + ms
                val text = match.groupValues[4].trim()
                if (text.isNotEmpty()) {
                    lines.add(LyricsLine(totalMs, text))
                }
            }
        }
        return lines.sortedBy { it.timeMs }
    }
}
