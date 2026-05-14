package com.example.nammaplatform.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val RailwayColorScheme = lightColorScheme(
    primary = RailwayBlue,
    onPrimary = RailwayYellow,
    secondary = RailwayYellow,
    onSecondary = RailwayBlue,
    background = RailwayYellow,
    onBackground = RailwayBlue,
    surface = RailwayYellow,
    onSurface = RailwayBlue,
)

@Composable
fun NammaPlatformTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is disabled to maintain Railway branding
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = RailwayColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
