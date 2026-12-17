package com.nongnghiepviet.tranviet.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val TranVietLightColorScheme = lightColorScheme(
    primary = ForestEmerald,
    onPrimary = PureSurface,
    primaryContainer = ForestEmeraldContainer,
    onPrimaryContainer = OnForestEmeraldContainer,
    secondary = PythonOchre,
    onSecondary = PureSurface,
    secondaryContainer = PythonOchreContainer,
    onSecondaryContainer = OnPythonOchreContainer,
    tertiary = TerrariumAmber,
    onTertiary = PureSurface,
    tertiaryContainer = TerrariumAmberContainer,
    onTertiaryContainer = OnTerrariumAmberContainer,
    background = WarmLinenBackground,
    onBackground = InkOnLight,
    surface = PureSurface,
    onSurface = InkOnLight,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = MutedInkOnLight,
    outline = WarmOutline,
    outlineVariant = WarmOutlineVariant,
    error = ErrorLight,
    onError = OnErrorLight,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight
)

private val TranVietDarkColorScheme = darkColorScheme(
    primary = ForestEmeraldLight,
    onPrimary = OnForestEmeraldContainer,
    primaryContainer = ForestEmeraldDark,
    onPrimaryContainer = ForestEmeraldContainer,
    secondary = PythonOchreLight,
    onSecondary = OnPythonOchreContainer,
    secondaryContainer = PythonOchreDark,
    onSecondaryContainer = PythonOchreContainer,
    tertiary = TerrariumAmberLight,
    onTertiary = OnTerrariumAmberContainer,
    tertiaryContainer = TerrariumAmberDark,
    onTertiaryContainer = TerrariumAmberContainer,
    background = TerrariumNightBg,
    onBackground = InkOnDark,
    surface = TerrariumNightSurface,
    onSurface = InkOnDark,
    surfaceVariant = TerrariumNightSurfaceVariant,
    onSurfaceVariant = MutedInkOnDark,
    outline = OutlineOnDark,
    outlineVariant = OutlineVariantOnDark,
    error = ErrorDark,
    onError = OnErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark
)

val TranVietShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun TranVietTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    fontScale: Float = 1.0f,
    content: @Composable () -> Unit
) {
    // dynamicColor = false locked by design contract for brand consistency with icon & banner
    val colorScheme = if (darkTheme) TranVietDarkColorScheme else TranVietLightColorScheme
    val typography = createTranVietTypography(fontScale)

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        shapes = TranVietShapes,
        content = content
    )
}
