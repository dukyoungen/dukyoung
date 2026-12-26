package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.unit.dp

private val LightColorScheme =
  lightColorScheme(
    primary = DispatchBlue,
    onPrimary = SurfaceWhite,
    primaryContainer = DispatchBlueSoft,
    onPrimaryContainer = DispatchBlueDark,
    secondary = NavyInk,
    onSecondary = SurfaceWhite,
    secondaryContainer = ColorTokens.SecondaryContainerLight,
    onSecondaryContainer = NavyInk,
    background = CanvasLight,
    onBackground = NavyInk,
    surface = SurfaceWhite,
    onSurface = NavyInk,
    surfaceVariant = ColorTokens.SurfaceVariantLight,
    onSurfaceVariant = SlateMuted,
    outline = BorderLight,
    outlineVariant = ColorTokens.OutlineVariantLight,
    error = LightDispatchColors.danger,
    onError = SurfaceWhite,
    errorContainer = LightDispatchColors.dangerSoft,
    onErrorContainer = LightDispatchColors.danger,
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = DispatchBlueBright,
    onPrimary = NavyInk,
    primaryContainer = ColorTokens.PrimaryContainerDark,
    onPrimaryContainer = DispatchBlueSoft,
    secondary = TextDarkSecondary,
    onSecondary = CanvasDark,
    secondaryContainer = SurfaceAltDark,
    onSecondaryContainer = TextDarkPrimary,
    background = CanvasDark,
    onBackground = TextDarkPrimary,
    surface = SurfaceDark,
    onSurface = TextDarkPrimary,
    surfaceVariant = SurfaceAltDark,
    onSurfaceVariant = TextDarkSecondary,
    outline = BorderDark,
    outlineVariant = ColorTokens.OutlineVariantDark,
    error = DarkDispatchColors.danger,
    onError = CanvasDark,
    errorContainer = DarkDispatchColors.dangerSoft,
    onErrorContainer = DarkDispatchColors.danger,
  )

private object ColorTokens {
  val SecondaryContainerLight = androidx.compose.ui.graphics.Color(0xFFE8EDF5)
  val SurfaceVariantLight = androidx.compose.ui.graphics.Color(0xFFEEF2F8)
  val OutlineVariantLight = androidx.compose.ui.graphics.Color(0xFFEDF1F7)
  val PrimaryContainerDark = androidx.compose.ui.graphics.Color(0xFF1E3A8A)
  val OutlineVariantDark = androidx.compose.ui.graphics.Color(0xFF1E2B42)
}

private val DispatchShapes =
  Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp),
  )

object DispatchThemeTokens {
  val colors: DispatchColors
    @Composable @ReadOnlyComposable get() = LocalDispatchColors.current
}

@Composable
fun TruckDispatchTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val semanticColors = if (darkTheme) DarkDispatchColors else LightDispatchColors

  CompositionLocalProvider(LocalDispatchColors provides semanticColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      shapes = DispatchShapes,
      content = content,
    )
  }
}
