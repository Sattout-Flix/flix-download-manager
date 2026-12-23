package com.abdownloadmanager.shared.util.ui.icon

import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter

internal actual fun loadAppLogo(): Painter = loadImage(APP_LOGO_RESOURCE)

internal actual fun loadFlixLogo(): Painter = loadImage(FLIX_LOGO_RESOURCE)

private fun loadImage(resource: String): Painter {
    val image = MyIcons::class.java.getResourceAsStream(resource)!!.use { BitmapFactory.decodeStream(it) }
    return BitmapPainter(image.asImageBitmap(), filterQuality = FilterQuality.High)
}
