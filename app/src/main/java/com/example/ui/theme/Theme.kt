package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

enum class ThemeMode(val label: String) {
  SYSTEM("跟随系统"),
  MATCHA_DAY("清晨茶室"),
  NIGHT_DESK("深夜摸鱼"),
}

private val LightColors =
  lightColorScheme(
    primary = MatchaPrimary,
    onPrimary = MatchaOnPrimary,
    primaryContainer = MatchaContainer,
    onPrimaryContainer = MatchaOnContainer,
    secondary = KoiAmberSecondary,
    onSecondary = KoiOnSecondary,
    secondaryContainer = KoiContainer,
    onSecondaryContainer = KoiOnContainer,
    tertiary = PondTealTertiary,
    onTertiary = PondOnTertiary,
    tertiaryContainer = PondContainer,
    onTertiaryContainer = PondOnContainer,
    background = CreamBackground,
    onBackground = InkOnLight,
    surface = CreamSurface,
    onSurface = InkOnLight,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = MutedInkOnLight,
    outline = WarmOutline,
  )

private val DarkColors =
  darkColorScheme(
    primary = MatchaPrimaryDark,
    onPrimary = MatchaOnPrimaryDark,
    primaryContainer = MatchaContainerDark,
    onPrimaryContainer = MatchaOnContainerDark,
    secondary = KoiAmberDark,
    onSecondary = KoiOnSecondaryDark,
    secondaryContainer = KoiContainerDark,
    onSecondaryContainer = KoiOnContainerDark,
    tertiary = PondTealDark,
    onTertiary = PondOnTertiaryDark,
    tertiaryContainer = PondContainerDark,
    onTertiaryContainer = PondOnContainerDark,
    background = NightDeskBackground,
    onBackground = InkOnDark,
    surface = NightDeskSurface,
    onSurface = InkOnDark,
    surfaceVariant = NightDeskSurfaceVariant,
    onSurfaceVariant = MutedInkOnDark,
    outline = NightDeskOutline,
  )

val MoyuShapes =
  Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
  )

@Composable
fun MoyuTheme(
  themeMode: ThemeMode = ThemeMode.SYSTEM,
  content: @Composable () -> Unit,
) {
  val useDark =
    when (themeMode) {
      ThemeMode.SYSTEM -> isSystemInDarkTheme()
      ThemeMode.MATCHA_DAY -> false
      ThemeMode.NIGHT_DESK -> true
    }

  MaterialTheme(
    colorScheme = if (useDark) DarkColors else LightColors,
    typography = MoyuTypography,
    shapes = MoyuShapes,
    content = content,
  )
}
