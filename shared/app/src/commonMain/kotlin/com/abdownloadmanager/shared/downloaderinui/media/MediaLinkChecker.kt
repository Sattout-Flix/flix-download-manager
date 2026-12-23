package com.abdownloadmanager.shared.downloaderinui.media

import com.abdownloadmanager.shared.downloaderinui.DownloadSize
import com.abdownloadmanager.shared.downloaderinui.LinkChecker
import com.abdownloadmanager.shared.util.FilenameFixer
import ir.amirab.downloader.downloaditem.media.MediaDownloadCredentials
import ir.amirab.downloader.downloaditem.media.MediaExtractor
import ir.amirab.downloader.downloaditem.media.MediaInfo
import ir.amirab.downloader.downloaditem.media.MediaQuality
import ir.amirab.downloader.downloaditem.media.toMediaSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MediaLinkChecker(
    credentials: MediaDownloadCredentials,
    private val extractor: MediaExtractor,
) : LinkChecker<MediaDownloadCredentials, MediaInfo, DownloadSize.Bytes>(
    initialCredentials = credentials
) {
    private val _suggestedName = MutableStateFlow<String?>(null)
    override val suggestedName: StateFlow<String?> = _suggestedName.asStateFlow()
    private val _downloadSize = MutableStateFlow<DownloadSize.Bytes?>(null)
    override val downloadSize: StateFlow<DownloadSize.Bytes?> = _downloadSize.asStateFlow()

    override fun infoUpdated(responseInfo: MediaInfo?) {
        // a stream doesn't have a title, only the name of its playlist
        _suggestedName.value = responseInfo?.takeIf { !credentials.value.isStream }?.let {
            createFileName(it.title, MediaQuality.fromId(credentials.value.quality))
        }
        _downloadSize.value = responseInfo?.size?.let(DownloadSize::Bytes)
    }

    override suspend fun actualCheck(credentials: MediaDownloadCredentials): MediaInfo {
        return extractor.probe(credentials.toMediaSource(), MediaQuality.fromId(credentials.quality))
    }

    companion object {
        // the full path is limited to 259 characters on windows
        private const val MAX_TITLE_LENGTH = 120

        fun withExtensionOf(name: String, quality: MediaQuality): String {
            val currentExtension = MediaQuality.entries.firstOrNull { name.endsWith(".${it.extension}", true) }?.extension
                ?: return name
            return "${name.dropLast(currentExtension.length + 1)}.${quality.extension}"
        }

        fun createFileName(title: String, quality: MediaQuality): String {
            return FilenameFixer.fix("${title.take(MAX_TITLE_LENGTH).trim()}.${quality.extension}")
        }
    }
}
