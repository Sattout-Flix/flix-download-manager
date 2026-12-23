package com.abdownloadmanager.shared.downloaderinui.media.edit

import com.abdownloadmanager.shared.downloaderinui.DownloadSize
import com.abdownloadmanager.shared.downloaderinui.edit.CanEditDownloadResult
import com.abdownloadmanager.shared.downloaderinui.edit.DownloadConflictDetector
import ir.amirab.downloader.downloaditem.media.MediaDownloadCredentials
import com.abdownloadmanager.shared.downloaderinui.media.MediaLinkChecker
import ir.amirab.downloader.downloaditem.media.MediaInfo
import com.abdownloadmanager.shared.downloaderinui.edit.EditDownloadChecker
import ir.amirab.downloader.downloaditem.media.MediaDownloadItem
import ir.amirab.util.FileNameValidator
import ir.amirab.util.HttpUrlUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class MediaEditDownloadChecker(
    currentDownloadItem: MutableStateFlow<MediaDownloadItem>,
    editedDownloadItem: MutableStateFlow<MediaDownloadItem>,
    linkChecker: MediaLinkChecker,
    conflictDetector: DownloadConflictDetector,
    scope: CoroutineScope
) : EditDownloadChecker<MediaDownloadItem, MediaDownloadCredentials, MediaInfo, DownloadSize.Bytes, MediaLinkChecker>(
    currentDownloadItem = currentDownloadItem,
    editedDownloadItem = editedDownloadItem,
    linkChecker = linkChecker,
    conflictDetector = conflictDetector,
    scope = scope,
) {
    init {
        editedDownloadItem
            .onEach {
                _canEditResult.value = CanEditDownloadResult.Waiting
            }.launchIn(scope)
    }

    override fun check() {
        _canEditResult.value = CanEditDownloadResult.Waiting
        _canEditResult.value = check(
            current = currentDownloadItem.value,
            edited = editedDownloadItem.value,
        )
    }

    private fun check(
        current: MediaDownloadItem,
        edited: MediaDownloadItem,
    ): CanEditDownloadResult {
        if (current == edited) {
            return CanEditDownloadResult.NothingChanged
        }
        if (!HttpUrlUtils.isValidUrl(edited.link)) {
            return CanEditDownloadResult.InvalidURL
        }
        if (edited.name != current.name) {
            if (!FileNameValidator.isValidFileName(edited.name)) {
                return CanEditDownloadResult.InvalidFileName
            }
            if (conflictDetector.checkAlreadyExists(current, edited)) {
                return CanEditDownloadResult.FileNameAlreadyExists
            }
        }
        return CanEditDownloadResult.CanEdit(emptyList())
    }
}
