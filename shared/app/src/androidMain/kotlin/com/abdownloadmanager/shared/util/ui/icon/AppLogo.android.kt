package com.abdownloadmanager.shared.util.ui.icon

import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter

internal actual fun loadAppLogo(): Painter {
    val image = MyIcons::class.java.getResourceAsStream(APP_LOGO_RESOURCE)!!.use { BitmapFactory.decodeStream(it) }
    return BitmapPainter(image.asImageBitmap(), filterQuality = FilterQuality.High)
}
