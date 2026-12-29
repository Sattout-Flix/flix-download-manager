package ir.amirab.downloader.fixes

import ir.amirab.downloader.utils.OnDuplicateStrategy
import ir.amirab.downloader.utils.effectiveDuplicateStrategy
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DuplicateStrategyTest {
    @Test
    fun asksUnlessTheUserSaidOtherwise() {
        assertNull(effectiveDuplicateStrategy(null, isDuplicate = true, alwaysAddNumbered = false))
        assertEquals(
            OnDuplicateStrategy.AddNumbered,
            effectiveDuplicateStrategy(null, isDuplicate = true, alwaysAddNumbered = true),
        )
    }

    @Test
    fun nothingToDecideWithoutADuplicate() {
        assertNull(effectiveDuplicateStrategy(null, isDuplicate = false, alwaysAddNumbered = true))
    }

    @Test
    fun theChoiceInTheDialogWins() {
        assertEquals(
            OnDuplicateStrategy.OverrideDownload,
            effectiveDuplicateStrategy(OnDuplicateStrategy.OverrideDownload, isDuplicate = true, alwaysAddNumbered = true),
        )
    }
}
