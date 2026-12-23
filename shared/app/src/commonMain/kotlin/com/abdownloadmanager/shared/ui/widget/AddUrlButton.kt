package com.abdownloadmanager.shared.ui.widget

import com.abdownloadmanager.shared.util.ui.widget.accentBrush
import com.abdownloadmanager.shared.util.div
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.border
import com.abdownloadmanager.shared.util.ui.widget.MyIcon
import com.abdownloadmanager.shared.util.ui.icon.MyIcons
import com.abdownloadmanager.shared.util.ui.myColors
import com.abdownloadmanager.shared.util.ui.theme.myTextSizes
import com.abdownloadmanager.shared.util.ui.WithContentAlpha
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.abdownloadmanager.resources.Res
import com.abdownloadmanager.shared.util.ui.theme.myShapes
import ir.amirab.util.compose.resources.myStringResource

@Composable
fun AddUrlButton(
    modifier: Modifier=Modifier,
    onClick:()->Unit
) {
    val shape = myShapes.defaultRounded
    val downloadIcon = MyIcons.download
    Row(
        modifier
            .clip(shape)
            .background(myColors.accentBrush)
            .border(1.dp, Brush.verticalGradient(listOf(Color.White / 0.35f, Color.White / 0.05f)), shape)
            .clickable(onClick = onClick)
            .height(34.dp)
//            .width(120.dp)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,

        ) {
        WithContentAlpha(1f) {
            MyIcon(downloadIcon, null, Modifier.size(16.dp), tint = myColors.onPrimaryGradient)
            Spacer(Modifier.width(10.dp))
            Text(
                myStringResource(Res.string.new_download),
                Modifier,
                maxLines = 1,
                fontSize = myTextSizes.base,
                fontWeight = FontWeight.Bold,
                color = myColors.onPrimaryGradient,
            )
        }
    }

}
