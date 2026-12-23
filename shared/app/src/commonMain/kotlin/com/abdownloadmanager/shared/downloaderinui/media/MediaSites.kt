package com.abdownloadmanager.shared.downloaderinui.media

import ir.amirab.util.HttpUrlUtils

/**
 * Links that are opened with the video downloader automatically.
 * It supports a lot of other sites too, but for them the user has to select it.
 */
object MediaSites {
    private val videoPaths = listOf("/watch", "/shorts/", "/live/", "/embed/")

    fun isKnownVideoLink(link: String): Boolean {
        val url = runCatching { HttpUrlUtils.createURL(link) }.getOrNull() ?: return false
        val host = url.host.removePrefix("www.").removePrefix("m.").removePrefix("music.")
        return when (host) {
            "youtu.be" -> url.encodedPath.length > 1
            "youtube.com", "youtube-nocookie.com" -> videoPaths.any { url.encodedPath.startsWith(it) }
            else -> false
        }
    }
}
