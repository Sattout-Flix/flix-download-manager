package com.abdownloadmanager.shared.downloaderinui.media

import ir.amirab.downloader.downloaditem.DownloadJobStatus
import ir.amirab.downloader.downloaditem.IDownloadItem
import ir.amirab.downloader.downloaditem.media.MediaDownloadJob
import ir.amirab.downloader.monitor.ProcessingDownloadItemFactoryInputs
import ir.amirab.downloader.monitor.RangeBasedProcessingDownloadItemState
import ir.amirab.downloader.monitor.UiRangedPart
import ir.amirab.downloader.part.PartDownloadStatus
import ir.amirab.downloader.utils.calcPercent

object UiProcessingItemForMediaFactory {
    fun create(
        props: ProcessingDownloadItemFactoryInputs<MediaDownloadJob>
    ): RangeBasedProcessingDownloadItemState {
        val job = props.downloadJob
        val item = job.downloadItem
        val downloaded = job.getDownloadedSize()
        val total = job.totalSize
        return RangeBasedProcessingDownloadItemState(
            id = job.id,
            folder = item.folder,
            name = item.name,
            downloadLink = item.link,
            contentLength = total ?: IDownloadItem.LENGTH_UNKNOWN,
            saveLocation = item.name,
            dateAdded = item.dateAdded,
            startTime = item.startTime ?: 0,
            completeTime = item.completeTime ?: 0,
            status = job.status.value,
            speed = props.speed,
            // the extractor manages the connections, so we show it as one part
            parts = listOf(
                UiRangedPart(
                    id = 0,
                    status = if (job.status.value is DownloadJobStatus.IsActive) {
                        PartDownloadStatus.ReceivingData
                    } else {
                        PartDownloadStatus.IDLE
                    },
                    howMuchProceed = downloaded,
                    percent = total?.let { calcPercent(downloaded, it) },
                    length = total,
                    partSpace = 1f,
                )
            ),
            supportResume = true,
            isWaiting = props.isWaiting,
        )
    }
}
