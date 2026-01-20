package com.example.scoutingapp.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    background = DarkGray,
    onBackground = White,

    surface = DarkGray,
    onSurface = White,

    surfaceVariant = Black,
    onSurfaceVariant = White,

    primary = Yellow,
    onPrimary = Black,
    outline = Black,
    inversePrimary = DarkYellow,

    primaryContainer = LightGray,
    onPrimaryContainer = White,
    outlineVariant = White,

    error = Red,
    onError = White,
)

private val LightColorScheme = lightColorScheme(
    background = DarkGray,
    onBackground = White,

    surface = DarkGray,
    onSurface = White,

    surfaceVariant = Black,
    onSurfaceVariant = White,

    primary = Yellow,
    onPrimary = Black,
    outline = Black,

    primaryContainer = LightGray,
    onPrimaryContainer = White,
    outlineVariant = White,

    error = Red,
    onError = White,
)

@Composable
fun ScoutingAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}