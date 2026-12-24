package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = TealPrimary,
    onPrimary = Color.White,
    primaryContainer = TealSoft,
    onPrimaryContainer = EmeraldDeep,
    secondary = AmberAccent,
    onSecondary = Color.White,
    secondaryContainer = AmberSoft,
    onSecondaryContainer = AmberText,
    tertiary = SuccessGreen,
    onTertiary = Color.White,
    tertiaryContainer = SuccessSoft,
    onTertiaryContainer = SuccessGreen,
    error = CoralError,
    onError = Color.White,
    errorContainer = CoralSoft,
    onErrorContainer = CoralError,
    background = SurfaceCanvas,
    onBackground = InkPrimary,
    surface = SurfaceCanvas,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = SurfaceCard,
    surfaceContainerLow = SurfaceSoft,
    surfaceContainer = SurfaceVariantLight,
    surfaceContainerHigh = Color(0xFFDFE9E7),
    surfaceContainerHighest = Color(0xFFD4E2E0),
    outline = OutlineLight,
    outlineVariant = Color(0xFFE3ECEB)
)

private val DarkColors = darkColorScheme(
    primary = TealLight,
    onPrimary = Color(0xFF003732),
    primaryContainer = Color(0xFF0E4F49),
    onPrimaryContainer = TealSoft,
    secondary = AmberAccent,
    onSecondary = Color(0xFF3E2600),
    secondaryContainer = Color(0xFF5C3A00),
    onSecondaryContainer = AmberSoft,
    tertiary = Color(0xFF34D399),
    onTertiary = Color(0xFF003922),
    tertiaryContainer = Color(0xFF064E3B),
    onTertiaryContainer = SuccessSoft,
    error = Color(0xFFFB7185),
    onError = Color(0xFF4C0519),
    errorContainer = Color(0xFF881337),
    onErrorContainer = CoralSoft,
    background = DarkBackground,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkInkSecondary,
    surfaceContainerLowest = DarkSurface,
    surfaceContainerLow = Color(0xFF162422),
    surfaceContainer = DarkSurfaceVariant,
    surfaceContainerHigh = Color(0xFF223532),
    surfaceContainerHighest = Color(0xFF2B413E),
    outline = DarkOutline,
    outlineVariant = Color(0xFF1E302E)
)

val NaysoftShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun NaysoftKasirTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColors else LightColors

    MaterialTheme(
        colorScheme = colors,
        typography = NaysoftTypography,
        shapes = NaysoftShapes,
        content = content
    )
}
