package com.abdownloadmanager.shared.util.ui.icon

import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.toComposeImageBitmap
import javax.imageio.ImageIO

internal actual fun loadAppLogo(): Painter {
    val image = MyIcons::class.java.getResourceAsStream(APP_LOGO_RESOURCE)!!.use { ImageIO.read(it) }
    return BitmapPainter(image.toComposeImageBitmap(), filterQuality = FilterQuality.High)
}
