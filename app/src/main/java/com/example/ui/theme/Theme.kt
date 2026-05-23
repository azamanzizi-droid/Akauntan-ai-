package com.example.ui.theme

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

private val LightColorScheme =
  lightColorScheme(
    primary = Indigo600,
    onPrimary = TrueWhite,
    primaryContainer = Indigo50,
    onPrimaryContainer = Indigo800,
    secondary = Slate600,
    onSecondary = TrueWhite,
    background = NeutralLightBg,
    onBackground = Slate900,
    surface = TrueWhite,
    onSurface = Slate900,
    surfaceVariant = SlateCardBg,
    onSurfaceVariant = Slate500,
    outline = SlateBorder,
    error = RoseRed
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = Indigo600,
    onPrimary = TrueWhite,
    primaryContainer = Indigo800,
    onPrimaryContainer = Indigo50,
    secondary = Slate500,
    onSecondary = TrueWhite,
    background = Slate900,
    onBackground = NeutralLightBg,
    surface = Color(0xFF1E293B), // Darker slate
    onSurface = NeutralLightBg,
    surfaceVariant = Color(0xFF334155),
    onSurfaceVariant = Slate500,
    outline = Color(0xFF475569),
    error = RoseRed
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Dynamic color is available on Android 12+
  dynamicColor: Boolean = false, // Force our designated beautiful theme!
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
