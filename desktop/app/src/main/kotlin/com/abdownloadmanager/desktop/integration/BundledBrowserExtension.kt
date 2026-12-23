package com.abdownloadmanager.desktop.integration

import com.abdownloadmanager.desktop.utils.AppInfo
import java.io.File

/**
 * The extension isn't in the browser stores, so it's shipped with the app and the user loads it
 * with "Load unpacked". Browsers use that folder forever, so it's copied to a place that doesn't
 * change when the app is updated or moved.
 */
object BundledBrowserExtension {
    private const val DIRECTORY_NAME = "browser-extension"

    private val bundled: File?
        get() = System.getProperty("compose.application.resources.dir")
            ?.let { File(it, DIRECTORY_NAME) }
            ?.takeIf { it.resolve("manifest.json").isFile }

    private val installed: File
        get() = AppInfo.dataDir.resolve(DIRECTORY_NAME)

    /** @return the folder that the user has to select, or null if this build has no extension */
    fun prepare(): File? {
        val source = bundled ?: return null
        val target = installed
        val files = source.walkTopDown().filter { it.isFile }.map { it.relativeTo(source) }.toSet()
        for (file in files) {
            source.resolve(file.path).copyTo(target.resolve(file.path), overwrite = true)
        }
        // remove what the previous version left there
        target.walkTopDown()
            .filter { it.isFile && it.relativeTo(target) !in files }
            .toList()
            .forEach { it.delete() }
        return target
    }

    /** after an app update, the browser picks the new files up on its next start */
    fun updateIfInstalled() {
        if (!installed.resolve("manifest.json").isFile) return
        val source = bundled ?: return
        val isSame = source.walkTopDown().filter { it.isFile }.all {
            val other = installed.resolve(it.relativeTo(source).path)
            other.isFile && other.length() == it.length() && other.readBytes().contentEquals(it.readBytes())
        }
        if (!isSame) prepare()
    }
}
