package com.abdownloadmanager.updateapplier

import com.abdownloadmanager.updatechecker.UpdateSource
import kotlinx.coroutines.runBlocking
import java.io.File
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class UpdateDownloaderTest {
    private val file = File.createTempFile("update", ".exe").apply { writeText("abc") }
    private var downloads = 0

    private val downloader = object : UpdateDownloader() {
        override suspend fun downloadUpdateFile(updateDirectDownloadLink: UpdateSource.DirectDownloadLink): File {
            downloads++
            return file
        }

        override suspend fun removeUpdateFiles(updateDirectDownloadLink: UpdateSource.DirectDownloadLink) {
            file.delete()
        }

        override suspend fun removeAllUpdateFiles() {}
    }

    private fun prepare(hash: String?) = runBlocking {
        downloader.prepareUpdate(
            UpdateSource.DirectDownloadLink("https://example.com/update.exe", "update.exe", hash, null)
        )
    }

    @AfterTest
    fun clean() {
        file.delete()
    }

    @Test
    fun `the right file is accepted`() {
        assertTrue(prepare("sha256:$ABC_SHA256").isValid())
        assertTrue(prepare("SHA256:${ABC_SHA256.uppercase()}").isValid())
        assertTrue(file.exists())
    }

    @Test
    fun `a changed file is refused and removed`() {
        file.appendText("d")
        assertFailsWith<IllegalStateException> { prepare("sha256:$ABC_SHA256") }
        assertFalse(file.exists())
    }

    @Test
    fun `nothing is downloaded without a checksum`() {
        assertFailsWith<IllegalArgumentException> { prepare(null) }
        assertEquals(0, downloads)
    }

    @Test
    fun `an unknown or an empty checksum is refused`() {
        assertFailsWith<IllegalStateException> { prepare("crc:352441c2") }
        assertFailsWith<IllegalStateException> { prepare("sha256:") }
    }

    private companion object {
        const val ABC_SHA256 = "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"
    }
}
