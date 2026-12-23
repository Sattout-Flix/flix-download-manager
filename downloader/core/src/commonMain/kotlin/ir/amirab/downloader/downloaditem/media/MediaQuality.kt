package ir.amirab.downloader.downloaditem.media

/**
 * [id] is what we persist and what the browser extension sends.
 * [maxHeight] the best available video that is not taller than this is selected
 */
data class MediaQuality(
    val id: String,
    val title: String,
    val maxHeight: Int?,
    val extension: String,
) {
    val isAudio get() = this == AudioMp3 || this == AudioM4a

    companion object {
        val Best = MediaQuality("best", "Best", null, "mp4")
        val P1080 = ofHeight(1080)
        val P720 = ofHeight(720)
        val AudioMp3 = MediaQuality("mp3", "Audio (MP3)", null, "mp3")
        val AudioM4a = MediaQuality("m4a", "Audio (M4A)", null, "m4a")
        val Default = P1080

        /** the usual ones, sites can have others like 540p */
        val entries = listOf(
            Best,
            MediaQuality("2160", "2160p (4K)", 2160, "mp4"),
            ofHeight(1440),
            P1080,
            P720,
            ofHeight(480),
            ofHeight(360),
            ofHeight(240),
            ofHeight(144),
            AudioMp3,
            AudioM4a,
        )
        private val validHeights = 1..10_000

        fun fromId(id: String?): MediaQuality {
            return entries.firstOrNull { it.id == id }
                ?: id?.toIntOrNull()?.takeIf { it in validHeights }?.let(::ofHeight)
                ?: Default
        }

        /** what the user can choose from, [current] is always one of them */
        fun entriesWith(current: MediaQuality): List<MediaQuality> {
            if (current in entries) return entries
            val height = current.maxHeight ?: 0
            val index = entries.indexOfFirst { it.maxHeight != null && it.maxHeight < height }
                .takeIf { it >= 0 } ?: entries.indexOf(AudioMp3)
            return entries.take(index) + current + entries.drop(index)
        }

        private fun ofHeight(height: Int) = MediaQuality("$height", "${height}p", height, "mp4")
    }
}
