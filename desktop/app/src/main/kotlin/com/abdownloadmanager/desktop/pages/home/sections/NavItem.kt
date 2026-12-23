package com.abdownloadmanager.desktop.pages.home.sections

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.abdownloadmanager.shared.util.div
import com.abdownloadmanager.shared.util.ui.LocalContentColor
import com.abdownloadmanager.shared.util.ui.WithContentColor
import com.abdownloadmanager.shared.util.ui.myColors
import com.abdownloadmanager.shared.util.ui.theme.myShapes

/** an entry of the side column: a lit glass tile when it's the chosen one */
@Composable
internal fun Modifier.navItem(
    isSelected: Boolean,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
): Modifier {
    val isHovered by interactionSource.collectIsHoveredAsState()
    val shape = myShapes.defaultRounded
    val color = myColors.onBackground
    val base = clip(shape).hoverable(interactionSource)
    return when {
        isSelected -> base
            .background(Brush.verticalGradient(listOf(color / 0.10f, color / 0.04f)))
            .border(1.dp, color / 0.09f, shape)

        isHovered -> base.background(color / 0.05f)
        else -> base
    }
}

/** the icon of the chosen entry takes the accent color */
@Composable
internal fun NavItemIcon(
    isSelected: Boolean,
    content: @Composable () -> Unit,
) {
    WithContentColor(
        if (isSelected) myColors.primary else LocalContentColor.current,
        content = content,
    )
}
