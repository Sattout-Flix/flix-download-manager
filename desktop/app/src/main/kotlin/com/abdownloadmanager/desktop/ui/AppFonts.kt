package com.abdownloadmanager.desktop.ui

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.platform.Font

/** Archivo (OFL-1.1). The system's fonts are used for the letters that it doesn't have, like Arabic */
object AppFonts {
    val text = FontFamily(
        Font("fonts/archivo/Regular.ttf", FontWeight.Normal),
        Font("fonts/archivo/SemiBold.ttf", FontWeight.SemiBold),
        Font("fonts/archivo/Bold.ttf", FontWeight.Bold),
    )

    /** only for the name of the app */
    val wordmark = FontFamily(
        Font("fonts/archivo/ItalicBlack.ttf", FontWeight.Black, FontStyle.Italic),
    )
}
