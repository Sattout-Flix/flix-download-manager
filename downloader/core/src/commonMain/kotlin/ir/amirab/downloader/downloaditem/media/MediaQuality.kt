package ir.amirab.downloader.downloaditem.media

/**
 * [id] is what we persist and what the browser extension sends.
 * [maxHeight] the best available video that is not taller than this is selected
 */
enum class MediaQuality(
    val id: String,
    val title: String,
    val maxHeight: Int?,
    val extension: String,
) {
    Best("best", "Best", null, "mp4"),
    P2160("2160", "2160p (4K)", 2160, "mp4"),
    P1440("1440", "1440p", 1440, "mp4"),
    P1080("1080", "1080p", 1080, "mp4"),
    P720("720", "720p", 720, "mp4"),
    P480("480", "480p", 480, "mp4"),
    P360("360", "360p", 360, "mp4"),
    P240("240", "240p", 240, "mp4"),
    P144("144", "144p", 144, "mp4"),
    AudioMp3("mp3", "Audio (MP3)", null, "mp3"),
    AudioM4a("m4a", "Audio (M4A)", null, "m4a");

    val isAudio get() = this == AudioMp3 || this == AudioM4a

    companion object {
        val Default = P1080
        fun fromId(id: String?): MediaQuality = entries.firstOrNull { it.id == id } ?: Default
    }
}
