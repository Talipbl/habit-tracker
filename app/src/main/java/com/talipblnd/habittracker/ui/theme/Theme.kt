package com.talipblnd.habittracker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import com.talipblnd.habittracker.domain.ThemeMode

private val LightColors = lightColorScheme(
    primary = HabitColors.Primary,
    onPrimary = HabitColors.OnPrimary,
    primaryContainer = HabitColors.PrimaryContainer,
    onPrimaryContainer = HabitColors.OnPrimaryContainer,
    secondary = HabitColors.Secondary,
    onSecondary = HabitColors.OnSecondary,
    secondaryContainer = HabitColors.SecondaryContainer,
    onSecondaryContainer = HabitColors.OnSecondaryContainer,
    tertiary = HabitColors.Tertiary,
    onTertiary = HabitColors.OnTertiary,
    tertiaryContainer = HabitColors.TertiaryContainer,
    onTertiaryContainer = HabitColors.OnTertiaryContainer,
    background = HabitColors.BackgroundLight,
    onBackground = HabitColors.OnBackgroundLight,
    surface = HabitColors.SurfaceLight,
    onSurface = HabitColors.OnSurfaceLight,
    surfaceVariant = HabitColors.SurfaceVariantLight,
    onSurfaceVariant = HabitColors.OnSurfaceVariantLight,
    outline = HabitColors.OutlineLight,
    error = HabitColors.Error,
    onError = HabitColors.OnError
)

private val DarkColors = darkColorScheme(
    primary = HabitColors.PrimaryDark,
    onPrimary = HabitColors.OnPrimaryDark,
    primaryContainer = HabitColors.PrimaryContainerDark,
    onPrimaryContainer = HabitColors.OnPrimaryContainerDark,
    secondary = HabitColors.SecondaryDark,
    onSecondary = HabitColors.OnSecondaryDark,
    secondaryContainer = HabitColors.SecondaryContainerDark,
    onSecondaryContainer = HabitColors.OnSecondaryContainerDark,
    tertiary = HabitColors.PrimaryDark,
    onTertiary = HabitColors.OnPrimaryDark,
    tertiaryContainer = HabitColors.PrimaryContainerDark,
    onTertiaryContainer = HabitColors.OnPrimaryContainerDark,
    background = HabitColors.BackgroundDark,
    onBackground = HabitColors.OnBackgroundDark,
    surface = HabitColors.SurfaceDark,
    onSurface = HabitColors.OnSurfaceDark,
    surfaceVariant = HabitColors.SurfaceVariantDark,
    onSurfaceVariant = HabitColors.OnSurfaceVariantDark,
    outline = HabitColors.OutlineDark,
    error = HabitColors.Error,
    onError = HabitColors.OnError
)

@Composable
fun HabitTrackerTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        shapes = HabitShapes,
        content = content
    )
}
