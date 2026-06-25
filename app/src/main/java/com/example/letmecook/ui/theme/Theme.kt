package com.example.letmecook.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    background = DarkBackGround, // Scaffold Background color
    primary = RedPrimary, // Primary Theme Color
    secondary = White, // Primary Text Color
    tertiary = LightGrey, // Secondary Text Color
    primaryContainer = DarkCardColor, // Card color
    secondaryContainer = SecondaryDarkGrey, // Card Background color
    tertiaryContainer = Color(0xFFE0E0E0)
)

private val LightColorScheme = lightColorScheme(
    background = WhiteBackGround, // Scaffold Background color
    primary = RedPrimary, // Primary Theme Color
    secondary = Black, // Primary Text Color
    tertiary = DarkWhite, // Secondary Text Color
    primaryContainer = WhiteCardColor, // Card color
    secondaryContainer = SecondaryWhite, // Card Background color
    tertiaryContainer = Color(0xFFE0E0E0)
)

@Composable
fun LetMeCookTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor -> {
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