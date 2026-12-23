package com.abdownloadmanager.shared.ui.widget

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import com.abdownloadmanager.shared.util.div
import com.abdownloadmanager.shared.util.ui.icon.MyIcons
import com.abdownloadmanager.shared.util.ui.myColors
import com.abdownloadmanager.shared.util.ui.widget.accentBrush
import ir.amirab.util.compose.IconSource
import ir.amirab.util.compose.StringSource


@Composable
fun PrimaryMainIconButton(
    icon: IconSource,
    contentDescription: StringSource,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val rim = Brush.verticalGradient(listOf(Color.White / 0.35f, Color.White / 0.05f))
    IconActionButtonWithBrush(
        icon = icon,
        contentDescription = contentDescription,
        modifier = modifier,
        enabled = enabled,
        onClick = onClick,
        backgroundColor = myColors.accentBrush,
        disabledBackgroundColor = SolidColor(myColors.primary / 0.3f),
        borderColor = rim,
        disabledBorderColor = SolidColor(Color.Transparent),
        contentColor = myColors.onPrimaryGradient,
    )
}
