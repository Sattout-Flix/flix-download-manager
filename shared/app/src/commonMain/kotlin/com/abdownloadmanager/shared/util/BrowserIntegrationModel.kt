package com.abdownloadmanager.shared.util

import androidx.compose.runtime.Immutable
import ir.amirab.util.compose.IconSource
import com.abdownloadmanager.shared.util.ui.icon.MyIcons

sealed class BrowserType(
    val code:String
){
    data object Firefox : BrowserType("firefox")
    data object Chrome : BrowserType("chrome")
    data object Opera : BrowserType("opera")
    data object Edge : BrowserType("edge")
    data object Brave : BrowserType("brave")
}
fun BrowserType.getName():String{
    return when(this){
        BrowserType.Chrome -> "Google Chrome"
        BrowserType.Edge -> "Microsoft Edge"
        BrowserType.Firefox -> "Mozilla Firefox"
        BrowserType.Opera -> "Opera"
        BrowserType.Brave -> "Brave"
    }
}
fun BrowserType.getIcon(): IconSource {
    return when(this){
        BrowserType.Chrome -> MyIcons.browserGoogleChrome
        BrowserType.Edge -> MyIcons.browserMicrosoftEdge
        BrowserType.Firefox -> MyIcons.browserMozillaFirefox
        BrowserType.Opera -> MyIcons.browserOpera
        BrowserType.Brave -> MyIcons.browserBrave
    }
}
fun BrowserType.getExtensionsPage(): String {
    return when (this) {
        BrowserType.Chrome -> "chrome://extensions"
        BrowserType.Edge -> "edge://extensions"
        BrowserType.Firefox -> "about:addons"
        BrowserType.Opera -> "opera://extensions"
        BrowserType.Brave -> "brave://extensions"
    }
}
@Immutable
data class BrowserIntegrationModel(
    val type: BrowserType,
    val url:String,
)
