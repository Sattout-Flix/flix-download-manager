package ir.amirab.downloader.utils

enum class OnDuplicateStrategy {
    AddNumbered,
    OverrideDownload,
    Abort,;

    companion object{
        fun default() = AddNumbered
    }
}
fun OnDuplicateStrategy?.orDefault() = this?:OnDuplicateStrategy.default()

/**
 * The user can ask to always add numbered files; overriding is never remembered because it removes a file.
 */
fun effectiveDuplicateStrategy(
    chosen: OnDuplicateStrategy?,
    isDuplicate: Boolean,
    alwaysAddNumbered: Boolean,
): OnDuplicateStrategy? {
    return chosen ?: OnDuplicateStrategy.AddNumbered.takeIf { isDuplicate && alwaysAddNumbered }
}