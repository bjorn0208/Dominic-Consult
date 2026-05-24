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

private val DarkColorScheme =
  darkColorScheme(
    primary = Gold500,
    secondary = GreenGrowth,
    tertiary = Gold400,
    background = Slate900,
    surface = Slate800,
    onPrimary = Slate900,
    onSecondary = Slate900,
    onBackground = TextLight,
    onSurface = TextLight,
    surfaceVariant = Slate700,
    onSurfaceVariant = TextMuted,
    error = RedAlert
  )

private val LightColorScheme =
  lightColorScheme(
    primary = Gold600,
    secondary = GreenGrowth,
    tertiary = Gold500,
    background = Color(0xFFFAFAFA),
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = Color(0xFF475569),
    error = RedAlert
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Force premium dark layout by default for consulting elegance
  dynamicColor: Boolean = false, // Disable dynamic colors to preserve our beautiful Gold600/Slate theme
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
