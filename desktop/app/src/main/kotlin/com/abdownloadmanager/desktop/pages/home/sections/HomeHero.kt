package com.abdownloadmanager.desktop.pages.home.sections

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abdownloadmanager.desktop.pages.home.HomeComponent
import com.abdownloadmanager.desktop.ui.AppFonts
import com.abdownloadmanager.desktop.utils.AppInfo
import com.abdownloadmanager.resources.Res
import com.abdownloadmanager.shared.util.isolateLtr
import com.abdownloadmanager.shared.ui.theme.DefaultThemes
import com.abdownloadmanager.shared.ui.widget.Text
import com.abdownloadmanager.shared.ui.widget.Tooltip
import com.abdownloadmanager.shared.util.LocalSpeedUnit
import com.abdownloadmanager.shared.util.convertPositiveBytesToSizeUnit
import com.abdownloadmanager.shared.util.div
import com.abdownloadmanager.shared.util.ui.MyColors
import com.abdownloadmanager.shared.util.ui.icon.MyIcons
import com.abdownloadmanager.shared.util.ui.myColors
import com.abdownloadmanager.shared.util.ui.theme.myTextSizes
import com.abdownloadmanager.shared.util.ui.widget.MyIcon
import com.abdownloadmanager.shared.util.ui.widget.drawGlow
import ir.amirab.util.compose.IconSource
import ir.amirab.util.compose.asStringSource
import ir.amirab.util.compose.resources.myStringResource
import androidx.compose.ui.unit.LayoutDirection

/** a name in the letters of the logo. it's a name, so it's the same in every language */
@Composable
internal fun Wordmark(text: String, fontSize: TextUnit, brush: Brush, modifier: Modifier = Modifier) {
    BasicText(
        text = text,
        modifier = modifier.padding(end = 4.dp),
        maxLines = 1,
        style = TextStyle(
            brush = brush,
            fontSize = fontSize,
            fontFamily = AppFonts.wordmark,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
        ),
    )
}

/** the evening sky behind the card: two colors that go with the accent */
private fun skyOf(colors: MyColors): Pair<Color, Color> = when (colors.id) {
    DefaultThemes.glassBlue.id -> Color(0xFF184A8A) to Color(0xFF1A2068)
    DefaultThemes.glassYellow.id -> Color(0xFF7E461E) to Color(0xFF421E3A)
    DefaultThemes.glassGreen.id -> Color(0xFF125C4E) to Color(0xFF102E4A)
    DefaultThemes.glassPurple.id -> Color(0xFF70267C) to Color(0xFF301874)
    DefaultThemes.glassOrange.id -> Color(0xFF7A2A55) to Color(0xFF3A1650)
    else -> lerp(colors.primary, Color.Black, 0.55f) to lerp(colors.secondary, Color.Black, 0.7f)
}

/** the card on top of the list. it's dark in every theme, so its texts are always light */
@Composable
internal fun HomeHero(component: HomeComponent, modifier: Modifier = Modifier) {
    val colors = myColors
    val shape = RoundedCornerShape(16.dp)
    val activeCount by component.activeDownloadCountFlow.collectAsState()
    val speed by component.globalSpeedFlow.collectAsState(0L)
    val finishedCount = component.completedList.collectAsState().value.size
    Row(
        modifier
            .height(132.dp)
            .clip(shape)
            .sky(colors)
            .border(
                1.dp,
                Brush.horizontalGradient(
                    listOf(Color.White / 0.08f, colors.primary / 0.9f, colors.primaryVariant / 0.5f, Color.White / 0.08f)
                ),
                shape,
            )
            .padding(horizontal = 24.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                myStringResource(Res.string.home_tagline),
                color = colors.primaryVariant,
                fontWeight = FontWeight.Bold,
                fontSize = myTextSizes.base,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(MyIcons.appIcon.rememberPainter(), null, Modifier.size(42.dp))
                Spacer(Modifier.width(10.dp))
                Wordmark(AppInfo.shortName, 36.sp, Brush.verticalGradient(listOf(Color.White, Color(0xFFC9CED9))))
            }
            Spacer(Modifier.height(4.dp))
            Text(
                myStringResource(
                    if (activeCount > 0) Res.string.home_status_active else Res.string.home_status_idle
                ),
                color = Color(0xFFD6CFE2),
                fontSize = myTextSizes.base,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(16.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0x8C20222C))
                    .border(1.dp, Color.White / 0.14f, RoundedCornerShape(14.dp))
                    .padding(horizontal = 6.dp, vertical = 10.dp),
            ) {
                val speedWithUnit = convertPositiveBytesToSizeUnit(speed, LocalSpeedUnit.current)
                Stat(
                    icon = MyIcons.speed,
                    value = speedWithUnit?.let { "${it.formatedValue()} ${it.unit}/s".isolateLtr() } ?: "0",
                    label = myStringResource(Res.string.speed),
                    modifier = Modifier.width(136.dp),
                )
                Stat(
                    icon = MyIcons.activeCount,
                    value = "$activeCount",
                    label = myStringResource(Res.string.downloading),
                    modifier = Modifier.width(134.dp),
                )
                Stat(
                    icon = MyIcons.check,
                    value = "$finishedCount",
                    label = myStringResource(Res.string.finished),
                    modifier = Modifier.width(112.dp),
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                for (theme in DefaultThemes.glassThemes) {
                    ColorSquare(
                        theme = theme,
                        isSelected = theme.id == colors.id,
                        onClick = { component.setTheme(theme.id) },
                    )
                }
            }
        }
    }
}

private fun Modifier.sky(colors: MyColors): Modifier {
    val (sky, deepSky) = skyOf(colors)
    return background(Brush.verticalGradient(listOf(Color(0xFF171027), Color(0xFF0D0F16)))).drawBehind {
        fun x(fraction: Float) = size.width * if (layoutDirection == LayoutDirection.Rtl) 1 - fraction else fraction
        drawGlow(deepSky / 0.85f, Offset(x(0.54f), size.height * 0.2f), Size(480.dp.toPx(), 220.dp.toPx()))
        drawGlow(sky / 0.75f, Offset(x(0.92f), size.height * 0.4f), Size(520.dp.toPx(), 240.dp.toPx()))
        drawGlow(colors.primary / 0.75f, Offset(x(0.74f), size.height * 1.15f), Size(400.dp.toPx(), 170.dp.toPx()))
    }
}

@Composable
private fun Stat(
    icon: IconSource,
    value: String,
    label: String,
    modifier: Modifier,
) {
    Row(
        modifier.padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val shape = RoundedCornerShape(9.dp)
        Box(
            Modifier
                .size(30.dp)
                .clip(shape)
                .background(myColors.primary / 0.14f)
                .border(1.dp, myColors.primary / 0.35f, shape),
            contentAlignment = Alignment.Center,
        ) {
            MyIcon(icon, null, Modifier.size(15.dp), tint = myColors.primaryVariant)
        }
        Spacer(Modifier.width(9.dp))
        Column {
            Text(
                value,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = myTextSizes.lg,
                maxLines = 1,
            )
            Text(
                label,
                color = Color.White / 0.62f,
                fontSize = myTextSizes.sm,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ColorSquare(
    theme: MyColors,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Tooltip(theme.name.asStringSource()) {
        Column(
            Modifier.clickable(role = Role.RadioButton, onClick = onClick),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(
                Modifier
                    .size(16.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(Brush.linearGradient(listOf(theme.primaryVariant, theme.primary)))
            )
            Spacer(Modifier.height(3.dp))
            // like the mark of a running program on the taskbar
            Spacer(
                Modifier
                    .size(width = 12.dp, height = 2.dp)
                    .clip(RoundedCornerShape(1.dp))
                    .background(if (isSelected) Color.White else Color.Transparent)
            )
        }
    }
}
