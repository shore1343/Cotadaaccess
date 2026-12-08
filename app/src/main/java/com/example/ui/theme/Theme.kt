package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class CotadaColors(
  val cardSurface: Color,
  val softSurface: Color,
  val headingPrimary: Color,
  val accentBlue: Color,
  val border: Color,
  val allowedFg: Color,
  val allowedBg: Color,
  val allowedTextSecondary: Color,
  val deniedFg: Color,
  val deniedBg: Color,
  val deniedTextSecondary: Color,
  val warningFg: Color,
  val warningBg: Color,
  val chipSelectedBg: Color,
  val chipSelectedText: Color
)

private val LightCotadaColors = CotadaColors(
  cardSurface = WhiteSurface,
  softSurface = SoftIceBlue,
  headingPrimary = UfpelDarkBlue,
  accentBlue = UfpelLightBlue,
  border = BorderLight,
  allowedFg = AccessAllowedGreen,
  allowedBg = AccessAllowedBgLight,
  allowedTextSecondary = Color(0xFF065F46),
  deniedFg = AccessDeniedRed,
  deniedBg = AccessDeniedBgLight,
  deniedTextSecondary = Color(0xFF991B1B),
  warningFg = WarningAmber,
  warningBg = WarningAmberBg,
  chipSelectedBg = LightBlueContainer,
  chipSelectedText = UfpelDarkBlue
)

private val DarkCotadaColors = CotadaColors(
  cardSurface = DarkSurface,
  softSurface = DarkSurfaceVariant,
  headingPrimary = Color(0xFFE0F2FE),
  accentBlue = UfpelLightBlueBright,
  border = DarkBorder,
  allowedFg = AccessAllowedGreenLight,
  allowedBg = AccessAllowedBgDark,
  allowedTextSecondary = Color(0xFFA7F3D0),
  deniedFg = AccessDeniedRedLight,
  deniedBg = AccessDeniedBgDark,
  deniedTextSecondary = Color(0xFFFECACA),
  warningFg = WarningAmberLight,
  warningBg = WarningAmberBgDark,
  chipSelectedBg = UfpelDarkBlue,
  chipSelectedText = Color(0xFFE0F2FE)
)

val LocalCotadaColors = staticCompositionLocalOf { LightCotadaColors }

// White Theme (Default) with Dark Blue and Light Blue
private val WhiteColorScheme = lightColorScheme(
  primary = UfpelDarkBlue,
  onPrimary = Color.White,
  primaryContainer = LightBlueContainer,
  onPrimaryContainer = UfpelDarkBlue,
  secondary = UfpelLightBlue,
  onSecondary = Color.White,
  secondaryContainer = SoftIceBlue,
  onSecondaryContainer = UfpelDarkBlueAccent,
  tertiary = UfpelLightBlueBright,
  onTertiary = UfpelDarkBlue,
  background = OffWhiteSurface,
  onBackground = TextDark,
  surface = WhiteSurface,
  onSurface = TextDark,
  surfaceVariant = SoftIceBlue,
  onSurfaceVariant = TextMuted,
  outline = BorderLight,
  outlineVariant = BorderSubtle,
  error = AccessDeniedRed,
  onError = Color.White,
  errorContainer = AccessDeniedBgLight,
  onErrorContainer = AccessDeniedRed
)

private val DarkColorScheme = darkColorScheme(
  primary = UfpelLightBlueBright,
  onPrimary = UfpelDarkBlue,
  primaryContainer = UfpelDarkBlue,
  onPrimaryContainer = LightBlueContainer,
  secondary = UfpelLightBlue,
  onSecondary = Color.White,
  secondaryContainer = Color(0xFF0F2B48),
  onSecondaryContainer = Color(0xFFBAE6FD),
  background = DarkBackground,
  onBackground = DarkTextPrimary,
  surface = DarkSurface,
  onSurface = DarkTextPrimary,
  surfaceVariant = DarkSurfaceVariant,
  onSurfaceVariant = DarkTextMuted,
  outline = DarkBorder,
  error = AccessDeniedRedLight,
  onError = Color(0xFF450A0A)
)

@Composable
fun CotadaAccessTheme(
  darkTheme: Boolean = false,
  content: @Composable () -> Unit
) {
  val colorScheme = if (darkTheme) DarkColorScheme else WhiteColorScheme
  val extendedColors = if (darkTheme) DarkCotadaColors else LightCotadaColors

  CompositionLocalProvider(LocalCotadaColors provides extendedColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      content = content
    )
  }
}
