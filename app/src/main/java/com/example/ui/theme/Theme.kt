package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.model.MushafThemeMode

private val ParchmentColorScheme =
  lightColorScheme(
    primary = EmeraldDeep,
    onPrimary = ParchmentBg,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = EmeraldDarkText,
    secondary = GoldAntique,
    onSecondary = Color.White,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = GoldDarkText,
    tertiary = Color(0xFF7D5438),
    background = ParchmentBg,
    onBackground = ParchmentInk,
    surface = ParchmentSurface,
    onSurface = ParchmentInk,
    surfaceVariant = ParchmentCard,
    onSurfaceVariant = ParchmentMutedInk,
    surfaceContainerLowest = Color(0xFFFFFCF5),
    surfaceContainerLow = Color(0xFFF7F1E6),
    surfaceContainer = ParchmentCard,
    surfaceContainerHigh = ParchmentCardHigh,
    surfaceContainerHighest = Color(0xFFE3D5BD),
    outline = ParchmentOutline,
    outlineVariant = Color(0xFFE0D5C1),
  )

private val CrispLightColorScheme =
  lightColorScheme(
    primary = EmeraldDeep,
    onPrimary = Color.White,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = EmeraldDarkText,
    secondary = GoldAntique,
    onSecondary = Color.White,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = GoldDarkText,
    background = CrispLightBg,
    onBackground = ParchmentInk,
    surface = CrispLightBg,
    onSurface = ParchmentInk,
    surfaceVariant = CrispLightCard,
    onSurfaceVariant = ParchmentMutedInk,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF7F8F6),
    surfaceContainer = CrispLightCard,
    surfaceContainerHigh = CrispLightCardHigh,
    outline = Color(0xFFCBD4CE),
    outlineVariant = Color(0xFFE2E8E4),
  )

private val NightColorScheme =
  darkColorScheme(
    primary = NightEmerald,
    onPrimary = NightOnEmerald,
    primaryContainer = NightEmeraldContainer,
    onPrimaryContainer = NightEmeraldContainerText,
    secondary = NightGold,
    onSecondary = NightOnGold,
    secondaryContainer = NightGoldContainer,
    onSecondaryContainer = NightGoldContainerText,
    background = NightBg,
    onBackground = NightInk,
    surface = NightSurface,
    onSurface = NightInk,
    surfaceVariant = NightCard,
    onSurfaceVariant = NightMutedInk,
    surfaceContainerLowest = Color(0xFF0A100E),
    surfaceContainerLow = Color(0xFF121B18),
    surfaceContainer = NightCard,
    surfaceContainerHigh = NightCardHigh,
    surfaceContainerHighest = Color(0xFF2D3F39),
    outline = NightOutline,
    outlineVariant = Color(0xFF26352F),
  )

private val AlQuranShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun AlQuranTheme(
  themeMode: MushafThemeMode = MushafThemeMode.PARCHMENT,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when (themeMode) {
      MushafThemeMode.PARCHMENT -> ParchmentColorScheme
      MushafThemeMode.LIGHT -> CrispLightColorScheme
      MushafThemeMode.NIGHT -> NightColorScheme
    }

  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = AlQuranTypography,
      shapes = AlQuranShapes,
      content = content,
    )
  }
}
