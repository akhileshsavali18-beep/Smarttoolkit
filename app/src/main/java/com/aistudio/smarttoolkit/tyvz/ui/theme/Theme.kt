package com.aistudio.smarttoolkit.tyvz.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme =
  darkColorScheme(
    primary = ApsBlueLight,
    onPrimary = Color(0xFF0F172A),
    primaryContainer = IndigoDarkContainer,
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = Color(0xFF7DD3FC),
    onSecondary = Color(0xFF082F49),
    secondaryContainer = Color(0xFF0C4A6E),
    onSecondaryContainer = SkySecondaryContainer,
    tertiary = Color(0xFF6EE7B7),
    onTertiary = Color(0xFF022C22),
    tertiaryContainer = Color(0xFF064E3B),
    onTertiaryContainer = Color(0xFFD1FAE5),
    background = Color.Black,
    surface = Color(0xFF121212),
    surfaceVariant = Color(0xFF202020),
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF101010),
    surfaceContainer = Color(0xFF121212),
    surfaceContainerHigh = Color(0xFF1C1C1C),
    surfaceContainerHighest = Color(0xFF242424),
    onBackground = OnSurfaceDark,
    onSurface = OnSurfaceDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = ApsBlueLight,
    outlineVariant = Color(0xFF365B86),
  )

private val LightColorScheme =
  lightColorScheme(
    primary = ApsBlue,
    onPrimary = Color.White,
    primaryContainer = ApsBlueContainer,
    onPrimaryContainer = ApsOnBlueContainer,
    secondary = Color(0xFF0369A1),
    onSecondary = Color.White,
    secondaryContainer = SkySecondaryContainer,
    onSecondaryContainer = SkyOnSecondaryContainer,
    tertiary = Color(0xFF047857),
    onTertiary = Color.White,
    tertiaryContainer = CategoryFinanceBg,
    onTertiaryContainer = Color(0xFF065F46),
    background = Color.White,
    surface = SurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Slate50,
    surfaceContainer = Color(0xFFF5F8FC),
    surfaceContainerHigh = Slate100,
    surfaceContainerHighest = Color(0xFFEDF2F8),
    onBackground = OnSurfaceLight,
    onSurface = OnSurfaceLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    outline = Slate500,
    outlineVariant = OutlineLight,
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

  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window
      if (window != null) {
        val insetsController = WindowCompat.getInsetsController(window, view)
        // In Light Theme: surface/background is light, so appearanceLightStatusBars = true (dark/black icons)
        // In Dark Theme: surface/background is dark, so appearanceLightStatusBars = false (white icons)
        insetsController.isAppearanceLightStatusBars = !darkTheme
        insetsController.isAppearanceLightNavigationBars = !darkTheme

        // Seamless blend with app surface background
        val statusBarColor = colorScheme.background.toArgb()
        window.statusBarColor = statusBarColor
        window.navigationBarColor = colorScheme.background.toArgb()
      }
    }
  }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}

@Composable
fun ApsToolsTheme(
  content: @Composable () -> Unit,
) {
  val context = LocalContext.current
  val preferencesManager = androidx.compose.runtime.remember { com.aistudio.smarttoolkit.tyvz.model.AppPreferencesManager.getInstance(context) }
  val themeMode by preferencesManager.themeMode.collectAsState()

  val isDarkTheme = when (themeMode) {
    com.aistudio.smarttoolkit.tyvz.model.ThemeMode.LIGHT -> false
    com.aistudio.smarttoolkit.tyvz.model.ThemeMode.DARK -> true
  }

  MyApplicationTheme(
    darkTheme = isDarkTheme,
    dynamicColor = false,
    content = content
  )
}

