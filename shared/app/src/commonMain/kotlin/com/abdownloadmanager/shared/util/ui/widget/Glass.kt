package com.abdownloadmanager.shared.util.ui.widget

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.abdownloadmanager.shared.util.div
import com.abdownloadmanager.shared.util.ui.MyColors
import com.abdownloadmanager.shared.util.ui.myColors
import com.abdownloadmanager.shared.util.ui.theme.myShapes

/** cards and the side column, between the window's background and its controls */
val MyColors.panel: Color
    get() = lerp(background, surface, 0.5f)

/** lit from above, for the things that are pressed */
val MyColors.accentBrush: Brush
    get() = Brush.verticalGradient(listOf(lerp(primary, Color.White, 0.22f), primary))

/** a quiet control over any panel */
val MyColors.controlBrush: Brush
    get() = Brush.verticalGradient(listOf(lerp(surface, onSurface, 0.07f), surface))

/**
 * a panel with a lit rim.
 * the shape is painted and not clipped: on desktop the clip of a big panel sometimes kept a wrong size,
 * and only a small circle of the panel was visible
 */
@Composable
fun Modifier.glassCard(shape: Shape = myShapes.defaultRounded): Modifier {
    val colors = myColors
    return background(colors.panel, shape)
        .background(Brush.verticalGradient(listOf(colors.onBackground / 0.04f, colors.onBackground / 0.01f)), shape)
        .border(
            1.dp,
            Brush.verticalGradient(listOf(colors.onBackground / 0.13f, colors.onBackground / 0.06f)),
            shape,
        )
}

/** the background of a window: a glow in the far top corner, and the side column when there is one */
fun Modifier.glassWindow(colors: MyColors, sidePanelWidth: Dp = 0.dp): Modifier {
    return background(colors.background).drawBehind {
        val isRtl = layoutDirection == LayoutDirection.Rtl
        drawGlow(
            color = colors.primary / if (colors.isLight) 0.08f else 0.13f,
            center = Offset(size.width * if (isRtl) 0.15f else 0.85f, -size.height * 0.1f),
            radius = Size(620.dp.toPx(), 340.dp.toPx()),
        )
        val width = sidePanelWidth.toPx().coerceAtMost(size.width)
        if (width > 0f) {
            val start = if (isRtl) size.width - width else 0f
            val panel = Size(width, size.height)
            drawRect(colors.panel, Offset(start, 0f), panel)
            drawRect(
                Brush.verticalGradient(listOf(colors.primary / 0.06f, Color.Transparent), endY = size.height * 0.4f),
                Offset(start, 0f),
                panel,
            )
            drawRect(
                colors.onBackground / 0.1f,
                Offset(if (isRtl) start else width - 1.dp.toPx(), 0f),
                Size(1.dp.toPx(), size.height),
            )
        }
    }
}

/** an elliptic light that fades to nothing */
fun DrawScope.drawGlow(color: Color, center: Offset, radius: Size) {
    if (radius.width <= 0f || radius.height <= 0f) return
    withTransform({ scale(1f, radius.height / radius.width, center) }) {
        drawCircle(
            brush = Brush.radialGradient(listOf(color, color.copy(alpha = 0f)), center, radius.width),
            radius = radius.width,
            center = center,
        )
    }
}
