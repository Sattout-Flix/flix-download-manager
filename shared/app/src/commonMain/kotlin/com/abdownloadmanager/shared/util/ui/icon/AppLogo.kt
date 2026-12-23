package com.abdownloadmanager.shared.util.ui.icon

import androidx.compose.ui.graphics.painter.Painter

internal const val APP_LOGO_RESOURCE = "/com/abdownloadmanager/shared/flix_logo.png"

/** the logo is an image, not a vector like the other icons */
internal expect fun loadAppLogo(): Painter
