package com.abdownloadmanager.shared.util.ui.icon

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.unit.IntSize
import java.awt.Image
import java.awt.image.BufferedImage
import java.util.concurrent.ConcurrentHashMap
import javax.imageio.ImageIO
import kotlin.math.roundToInt

private const val SMALL_LOGO_RESOURCE = "/com/abdownloadmanager/shared/fdm_logo_small.png"

/** the small drawing has a larger arrow, it's for the title bar and the tray */
private const val SMALL_LOGO_MAX_SIDE = 36

internal actual fun loadAppLogo(): Painter = LogoPainter(
    large = readImage(APP_LOGO_RESOURCE),
    small = readImage(SMALL_LOGO_RESOURCE),
)

internal actual fun loadFlixLogo(): Painter = readImage(FLIX_LOGO_RESOURCE).let { LogoPainter(large = it, small = it) }

private fun readImage(resource: String): BufferedImage =
    MyIcons::class.java.getResourceAsStream(resource)!!.use { ImageIO.read(it) }

/**
 * Scales the logo to the exact pixels it's drawn on. Drawing one large image in a small place skips most of its
 * pixels and gives it rough edges.
 */
private class LogoPainter(
    private val large: BufferedImage,
    private val small: BufferedImage,
) : Painter() {
    private val scaled = ConcurrentHashMap<Int, ImageBitmap>()

    override val intrinsicSize = Size(large.width.toFloat(), large.height.toFloat())

    override fun DrawScope.onDraw() {
        val side = size.minDimension.roundToInt()
        if (side <= 0) return
        val image = scaled.getOrPut(side.coerceAtMost(large.width)) { scale(side.coerceAtMost(large.width)) }
        drawImage(image, dstSize = IntSize(side, side))
    }

    private fun scale(side: Int): ImageBitmap {
        val source = if (side <= SMALL_LOGO_MAX_SIDE) small else large
        if (side == source.width) return source.toComposeImageBitmap()
        val result = BufferedImage(side, side, BufferedImage.TYPE_INT_ARGB)
        val graphics = result.createGraphics()
        try {
            graphics.drawImage(source.getScaledInstance(side, side, Image.SCALE_AREA_AVERAGING), 0, 0, null)
        } finally {
            graphics.dispose()
        }
        return result.toComposeImageBitmap()
    }
}
