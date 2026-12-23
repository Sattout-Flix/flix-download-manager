package ir.amirab.downloader.downloaditem.media

import ir.amirab.downloader.DownloadManager
import ir.amirab.downloader.destination.DownloadDestination
import ir.amirab.downloader.downloaditem.DownloadJob
import ir.amirab.downloader.downloaditem.DownloadJobExtraConfig
import ir.amirab.downloader.downloaditem.DownloadJobStatus
import ir.amirab.downloader.downloaditem.DownloadStatus
import ir.amirab.downloader.downloaditem.IDownloadItem
import ir.amirab.downloader.utils.ExceptionUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.job
import kotlinx.coroutines.launch

class MediaDownloadJob(
    override val downloadItem: MediaDownloadItem,
    downloadManager: DownloadManager,
    private val extractor: MediaExtractor,
) : DownloadJob(downloadManager) {
    private lateinit var destination: MediaDownloadDestination

    @Volatile
    private var downloadedSize = 0L

    /** null until we know it */
    @Volatile
    var totalSize: Long? = null
        private set

    @Volatile
    private var lastSavedItem: MediaDownloadItem? = null

    override fun getDestination(): DownloadDestination = destination

    override fun initializeDestination() {
        destination = MediaDownloadDestination(
            outputFile = downloadManager.calculateOutputFile(downloadItem),
            workingDirectory = downloadManager.downloadDataFolder.resolve(id.toString()),
        )
    }

    override suspend fun actualBoot() {
        initializeDestination()
        totalSize = downloadItem.contentLength.takeIf { it > 0 }
        downloadedSize = if (downloadItem.status == DownloadStatus.Completed) {
            totalSize ?: 0
        } else {
            destination.workingDirectory.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        }
    }

    override suspend fun reset() {
        pause()
        destination.cleanUpJunkFiles()
        downloadedSize = 0
        totalSize = null
        downloadItem.contentLength = IDownloadItem.LENGTH_UNKNOWN
        downloadItem.status = DownloadStatus.Added
        downloadItem.startTime = null
        downloadItem.completeTime = null
        saveState()
        downloadManager.onDownloadItemChange(downloadItem)
    }

    override suspend fun resume() {
        if (!_isDownloadActive.compareAndSet(expect = false, update = true)) return
        boot()
        val newScope = newScopeBasedOn(scope)
        activeDownloadScope = newScope
        onDownloadResuming(true)
        newScope.launch { download(newScope) }
    }

    private suspend fun download(activeScope: CoroutineScope) {
        try {
            downloadItem.status = DownloadStatus.Downloading
            if (downloadItem.startTime == null) {
                downloadItem.startTime = System.currentTimeMillis()
            }
            saveState()
            val file = extractor.download(
                request = MediaDownloadRequest(
                    source = downloadItem.toMediaSource(),
                    quality = MediaQuality.fromId(downloadItem.quality),
                    workingDirectory = destination.workingDirectory,
                    connectionCount = downloadItem.preferredConnectionCount
                        ?: downloadManager.settings.defaultThreadCount,
                    speedLimit = listOf(
                        downloadItem.speedLimit,
                        downloadManager.settings.globalSpeedLimit,
                    ).filter { it > 0 }.minOrNull() ?: 0,
                ),
                onProgress = ::onProgress,
            )
            destination.resultFile = file
            onDownloadFinished()
        } catch (e: Exception) {
            // pause() cancels the active scope (and reports it) by itself
            if (!ExceptionUtils.isNormalCancellation(e) && activeDownloadScope === activeScope) {
                // we are inside the scope that is going to be canceled
                scope.launch { pause(e) }
            }
        }
    }

    private fun onProgress(progress: MediaProgress) {
        when (progress) {
            is MediaProgress.PreparingTools -> {
                _status.update { DownloadJobStatus.PreparingFile(progress.percent) }
            }

            is MediaProgress.Downloading -> {
                downloadedSize = progress.downloaded
                progress.total?.let {
                    totalSize = it
                    downloadItem.contentLength = it
                }
                if (_status.value != DownloadJobStatus.Downloading) {
                    onDownloadResumed()
                }
            }

            MediaProgress.Processing -> {
                _status.update { DownloadJobStatus.PreparingFile(null) }
            }
        }
    }

    override suspend fun pause(throwable: Throwable) {
        boot()
        val active = activeDownloadScope
        activeDownloadScope = null
        active?.coroutineContext?.job?.cancelAndJoin()
        onDownloadCanceled(throwable)
    }

    override fun onDownloadFinishedBeforeSave() {
        val length = destination.outputFile.length()
        downloadItem.contentLength = length
        totalSize = length
        downloadedSize = length
    }

    override fun getDownloadedSize(): Long = downloadedSize

    override suspend fun actualSaveState() {
        if (lastSavedItem != downloadItem) {
            val copy = downloadItem.copy()
            downloadManager.dlListDb.update(downloadItem)
            lastSavedItem = copy
        }
    }

    override suspend fun actualRestoreState() {}

    // yt-dlp only accepts the limits on startup, so they are applied on the next resume
    override fun reloadSettings() {}

    override suspend fun changeConfig(
        updater: (IDownloadItem) -> Unit,
        extraConfig: DownloadJobExtraConfig?
    ): IDownloadItem {
        boot()
        val previous = downloadItem.copy()
        val new = downloadItem.copy().apply(updater)
        val mediaChanged = previous.toMediaSource() != new.toMediaSource() || previous.quality != new.quality
        val destinationChanged = downloadManager.calculateOutputFile(previous) !=
                downloadManager.calculateOutputFile(new)
        val limitsChanged = previous.speedLimit != new.speedLimit ||
                previous.preferredConnectionCount != new.preferredConnectionCount
        val wasActive = isDownloadActive.value
        val shouldRestart = wasActive && (mediaChanged || destinationChanged || limitsChanged)
        if (shouldRestart) pause()
        if (destinationChanged) destination.moveOutput(downloadManager.calculateOutputFile(new))
        // pause may have changed the status
        val status = downloadItem.status
        downloadItem.applyFrom(new)
        if (shouldRestart) downloadItem.status = status
        if (mediaChanged && downloadItem.status != DownloadStatus.Completed) {
            // the old partial files belong to another video/quality
            destination.cleanUpJunkFiles()
            downloadedSize = 0
            totalSize = null
            downloadItem.contentLength = IDownloadItem.LENGTH_UNKNOWN
        }
        if (destinationChanged) initializeDestination()
        saveState()
        if (shouldRestart) resume()
        return downloadItem
    }

    override suspend fun extraConfigsReceived(config: DownloadJobExtraConfig) {}
}
