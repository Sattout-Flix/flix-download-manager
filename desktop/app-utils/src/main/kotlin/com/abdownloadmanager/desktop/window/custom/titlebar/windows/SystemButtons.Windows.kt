package com.abdownloadmanager.desktop.window.custom.titlebar.windows

import com.abdownloadmanager.shared.util.ui.LocalContentColor
import ir.amirab.util.compose.IconSource
import com.abdownloadmanager.shared.util.ui.widget.MyIcon
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.abdownloadmanager.desktop.window.custom.isWindowFocused
import com.abdownloadmanager.desktop.window.custom.isWindowMaximized
import com.abdownloadmanager.desktop.window.custom.titlebar.SystemButtonType
import com.abdownloadmanager.shared.util.ui.icon.MyIcons
import com.abdownloadmanager.shared.util.ui.myColors
import com.abdownloadmanager.resources.Res
import ir.amirab.util.compose.StringSource
import ir.amirab.util.compose.asStringSource

@Composable
private fun SystemButton(
    onClick: () -> Unit,
    background: Color = Color.Transparent,
    onBackground: Color = LocalContentColor.current,
    hoveredBackgroundColor: Color = LocalContentColor.current.copy(alpha = 0.1f),
    onHoveredBackgroundColor: Color = LocalContentColor.current,
    icon: IconSource,
    contentDescription: StringSource,
    modifier: Modifier = Modifier,
) {
    val isFocused = isWindowFocused()
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    // the whole cell is clickable (also the corner of the screen when the window is maximized),
    // but only a small pill is painted, so it doesn't cover what is around it
    Box(
        modifier = modifier
            .fillMaxHeight()
            .width(48.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(width = 32.dp, height = 24.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(
                    animateColorAsState(
                        when {
                            isHovered -> hoveredBackgroundColor
                            else -> background
                        }
                    ).value
                ),
            contentAlignment = Alignment.Center,
        ) {
            MyIcon(
                icon = icon,
                contentDescription = contentDescription.rememberString(),
                tint = animateColorAsState(
                    when {
                        isHovered -> onHoveredBackgroundColor
                        else -> onBackground
                    }.copy(
                        alpha = if (isFocused || isHovered) {
                            1f
                        } else {
                            0.5f
                        }
                    )
                ).value,
                modifier = Modifier.requiredSize(8.dp),
            )
        }
    }
}


@Composable
private fun CloseButton(
    onRequestClose: () -> Unit,
    modifier: Modifier,
) {
    SystemButton(
        onRequestClose,
        background = Color.Transparent,
        onBackground = myColors.onBackground,
        hoveredBackgroundColor = Color(0xFFc42b1c),
        onHoveredBackgroundColor = myColors.onError,
        icon = MyIcons.windowClose,
        contentDescription = Res.string.window_close.asStringSource(),
        modifier = modifier,
    )
}

@Composable
internal fun WindowsSystemButtons(
    onRequestClose: () -> Unit,
    onRequestMinimize: (() -> Unit)?,
    onToggleMaximize: (() -> Unit)?,
    buttons: List<SystemButtonType>,
) {
    Row(
        // Toolbar is aligned center vertically, so I fill that and place it on top
        modifier = Modifier.fillMaxHeight().wrapContentHeight(Alignment.Top),
        verticalAlignment = Alignment.Top
    ) {
        buttons.forEach {
            when (it) {
                SystemButtonType.Close -> {
                    CloseButton(
                        onRequestClose = onRequestClose,
                        modifier = Modifier
                    )
                }

                SystemButtonType.Minimize -> {
                    onRequestMinimize?.let {
                        SystemButton(
                            icon = MyIcons.windowMinimize,
                            contentDescription = Res.string.window_minimize.asStringSource(),
                            onClick = onRequestMinimize,
                        )
                    }
                }

                SystemButtonType.Maximize -> {
                    onToggleMaximize?.let {
                        val isMaximized = isWindowMaximized()
                        SystemButton(
                            icon = if (isMaximized) {
                                MyIcons.windowFloating
                            } else {
                                MyIcons.windowMaximize
                            },
                            contentDescription = if (isMaximized) {
                                Res.string.window_restore
                            } else {
                                Res.string.window_maximize
                            }.asStringSource(),
                            onClick = onToggleMaximize,
                        )
                    }
                }
            }
        }
    }
}
