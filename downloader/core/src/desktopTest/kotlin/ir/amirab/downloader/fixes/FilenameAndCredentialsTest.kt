package ir.amirab.downloader.fixes

import ir.amirab.downloader.connection.response.headers.extractFileNameFromContentDisposition
import ir.amirab.downloader.downloaditem.http.HttpDownloadItem
import ir.amirab.downloader.downloaditem.media.MediaDownloadItem
import kotlin.test.Test
import kotlin.test.assertEquals

class FilenameAndCredentialsTest {
    private fun name(header: String) = extractFileNameFromContentDisposition(header)

    @Test
    fun spaceBeforeSemicolonIsNotPartOfTheName() {
        assertEquals("a.zip", name("""attachment; filename="a.zip" ; size=10"""))
        assertEquals("a.zip", name("""attachment; filename="a.zip" """))
        assertEquals("a.zip", name("""attachment; filename=a.zip ; size=10"""))
        assertEquals("a b.zip", name("""attachment; filename*=UTF-8''a%20b.zip ; size=10"""))
        assertEquals("a; b.zip", name("""attachment; filename="a; b.zip""""))
    }

    @Test
    fun httpItemTakesTheLinkOfAnotherItem() {
        val old = HttpDownloadItem(id = 1, link = "https://a.example/old", folder = "f", name = "x", dateAdded = 0)
        val new = HttpDownloadItem(id = 2, link = "https://a.example/new", folder = "g", name = "y", dateAdded = 0)
        val updated = old.copy().apply { withCredentials(new) }
        assertEquals(new.link, updated.link)
        assertEquals("x", updated.name)
    }

    @Test
    fun mediaItemIsChangedInPlace() {
        val old = MediaDownloadItem(id = 1, link = "https://a.example/old", folder = "f", name = "x", dateAdded = 0)
        val new = MediaDownloadItem(id = 2, link = "https://a.example/new", folder = "g", name = "y", dateAdded = 0)
        val updated = old.copy().apply { withCredentials(new) }
        assertEquals(new.link, updated.link)
        assertEquals("x", updated.name)
    }
}
