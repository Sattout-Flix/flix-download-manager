package com.abdownloadmanager.shared.ui.widget

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import com.abdownloadmanager.shared.util.div
import com.abdownloadmanager.shared.util.ui.myColors
import com.abdownloadmanager.shared.util.ui.widget.accentBrush


@Composable
fun PrimaryMainActionButton(
    text: String,
    modifier: Modifier,
    enabled: Boolean = true,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit,
) {
    val rim = Brush.verticalGradient(listOf(Color.White / 0.35f, Color.White / 0.05f))
    ActionButton(
        text = text,
        modifier = modifier,
        enabled = enabled,
        onClick = onClick,
        onLongClick = onLongClick,
        backgroundColor = myColors.accentBrush,
        disabledBackgroundColor = SolidColor(myColors.primary / 0.3f),
        borderColor = rim,
        focusedBorderColor = SolidColor(myColors.onBackground),
        disabledBorderColor = SolidColor(Color.Transparent),
        contentColor = myColors.onPrimaryGradient,
    )
}
