package com.abdownloadmanager.updatechecker

/** release notes can hold other languages after English, each one starts with a line like <!-- lang:ar --> */
private val languageMarker = Regex("""<!--\s*lang:([a-zA-Z]+)\s*-->""")

/**
 * The part of the release notes in [language] (like "ar_SA"), or the English one when there is no such part.
 */
fun localizedChangeLog(changeLog: String, language: String): String {
    val markers = languageMarker.findAll(changeLog).toList()
    if (markers.isEmpty()) return changeLog
    val wanted = language.takeWhile { it.isLetter() }
    val index = markers.indexOfFirst { it.groupValues[1].equals(wanted, ignoreCase = true) }
    val part = if (index == -1) {
        changeLog.substring(0, markers.first().range.first)
    } else {
        val end = markers.getOrNull(index + 1)?.range?.first ?: changeLog.length
        changeLog.substring(markers[index].range.last + 1, end)
    }
    return part.trim()
}
