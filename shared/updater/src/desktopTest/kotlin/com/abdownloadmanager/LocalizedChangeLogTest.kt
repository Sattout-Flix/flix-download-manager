package com.abdownloadmanager

import com.abdownloadmanager.updatechecker.localizedChangeLog
import kotlin.test.Test
import kotlin.test.assertEquals

class LocalizedChangeLogTest {
    private val notes = "### Fixed\r\n\r\n- a bug\r\n\r\n<!-- lang:ar -->\r\n\r\n### إصلاحات\r\n\r\n- عطل\r\n"

    @Test
    fun picksTheLanguageOfTheApp() {
        assertEquals("### إصلاحات\r\n\r\n- عطل", localizedChangeLog(notes, "ar_SA"))
    }

    @Test
    fun fallsBackToEnglish() {
        assertEquals("### Fixed\r\n\r\n- a bug", localizedChangeLog(notes, "en_US"))
        assertEquals("### Fixed\r\n\r\n- a bug", localizedChangeLog(notes, "fr_FR"))
    }

    @Test
    fun oldNotesStayAsTheyAre() {
        assertEquals("- a bug", localizedChangeLog("- a bug", "ar_SA"))
    }
}
