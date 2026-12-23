package com.abdownloadmanager.updateapplier

import com.abdownloadmanager.updatechecker.UpdateSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.security.MessageDigest

interface UpdatePreparer {
    interface PreparedUpdate {
        fun isValid(): Boolean
    }

    suspend fun prepareUpdate(source: UpdateSource): PreparedUpdate
    suspend fun disposeUpdate(updateSource: UpdateSource)
    suspend fun disposeAllUpdates()
    fun accept(updateSource: UpdateSource): Boolean
}

abstract class UpdateDownloader : UpdatePreparer {
    data class PreparedUpdateFile(
        val file: File
    ) : UpdatePreparer.PreparedUpdate {
        override fun isValid(): Boolean {
            return file.exists()
        }

    }

    override fun accept(updateSource: UpdateSource): Boolean {
        return updateSource is UpdateSource.DirectDownloadLink
    }

    override suspend fun prepareUpdate(source: UpdateSource): UpdatePreparer.PreparedUpdate {
        source as UpdateSource.DirectDownloadLink
        val checksum = requireNotNull(source.hash) {
            "The release has no checksum for ${source.name}. Please update it manually"
        }
        val file = downloadUpdateFile(source)
        if (file.exists() && !file.matchesChecksum(checksum)) {
            // otherwise the same file is used again in the next try
            removeUpdateFiles(source)
            error("The checksum of ${source.name} doesn't match the release, so it's not installed. Please try again")
        }
        return PreparedUpdateFile(file)
    }

    override suspend fun disposeUpdate(updateSource: UpdateSource) {
        removeUpdateFiles(updateSource as UpdateSource.DirectDownloadLink)
    }

    override suspend fun disposeAllUpdates() {
        return removeAllUpdateFiles()
    }


    abstract suspend fun downloadUpdateFile(updateDirectDownloadLink: UpdateSource.DirectDownloadLink): File
    abstract suspend fun removeUpdateFiles(updateDirectDownloadLink: UpdateSource.DirectDownloadLink)
    abstract suspend fun removeAllUpdateFiles()
}

/** @param checksum `algorithm:value`, for example `sha256:0123...` */
internal suspend fun File.matchesChecksum(checksum: String): Boolean {
    val algorithm = when (val name = checksum.substringBefore(':').lowercase()) {
        "sha256" -> "SHA-256"
        "sha512" -> "SHA-512"
        else -> error("Unknown checksum: $name. Please update it manually")
    }
    val actual = withContext(Dispatchers.IO) {
        val digest = MessageDigest.getInstance(algorithm)
        inputStream().use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        digest.digest().joinToString("") { "%02x".format(it) }
    }
    return actual.equals(checksum.substringAfter(':').trim(), ignoreCase = true)
}
