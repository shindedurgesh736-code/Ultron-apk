package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val UltronDarkColorScheme = darkColorScheme(
  primary = NeonRedPrimary,
  onPrimary = Color.White,
  primaryContainer = NeonCrimsonDark,
  onPrimaryContainer = NeonRedBright,
  secondary = NeonRedBright,
  onSecondary = Color.White,
  secondaryContainer = UltronSurfaceBorder,
  onSecondaryContainer = HudTextPrimary,
  tertiary = HudCyanAccent,
  onTertiary = Color.Black,
  background = UltronPureBlack,
  onBackground = HudTextPrimary,
  surface = UltronDarkBg,
  onSurface = HudTextPrimary,
  surfaceVariant = UltronSurfaceDark,
  onSurfaceVariant = HudTextSecondary,
  outline = NeonRedDeep,
  outlineVariant = UltronSurfaceBorder
)

@Composable
fun UltronTheme(
  content: @Composable () -> Unit
) {
  MaterialTheme(
    colorScheme = UltronDarkColorScheme,
    typography = UltronTypography,
    content = content
  )
}
