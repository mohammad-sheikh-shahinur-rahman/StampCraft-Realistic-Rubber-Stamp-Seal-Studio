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
      primary = Color(0xFF90CAF9),
      onPrimary = Color(0xFF0D3B66),
      primaryContainer = Color(0xFF1D4ED8),
      onPrimaryContainer = Color(0xFFDBEAFE),
      secondary = Color(0xFFCE93D8),
      tertiary = Color(0xFF81C784),
      background = Color(0xFF0F172A),
      onBackground = Color(0xFFF8FAFC),
      surface = Color(0xFF1E293B),
      onSurface = Color(0xFFF1F5F9),
      surfaceVariant = Color(0xFF334155),
      onSurfaceVariant = Color(0xFFCBD5E1)
  )

private val LightColorScheme =
  lightColorScheme(
      primary = Color(0xFF1D4ED8),
      onPrimary = Color(0xFFFFFFFF),
      primaryContainer = Color(0xFFDBEAFE),
      onPrimaryContainer = Color(0xFF1E40AF),
      secondary = Color(0xFF7C3AED),
      tertiary = Color(0xFF059669),
      background = Color(0xFFF8FAFC),
      onBackground = Color(0xFF0F172A),
      surface = Color(0xFFFFFFFF),
      onSurface = Color(0xFF1E293B),
      surfaceVariant = Color(0xFFF1F5F9),
      onSurfaceVariant = Color(0xFF475569)
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Dynamic color is available on Android 12+
  dynamicColor: Boolean = false,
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
