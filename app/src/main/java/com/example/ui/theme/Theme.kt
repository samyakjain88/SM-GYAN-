package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val SmGyanLightColorScheme = lightColorScheme(
    primary = BrandBlue,
    onPrimary = PureWhite,
    primaryContainer = SoftBlueTint,
    onPrimaryContainer = DeepNavy,
    secondary = BrandPurple,
    onSecondary = PureWhite,
    secondaryContainer = PurpleSoft,
    onSecondaryContainer = BrandPurpleDark,
    tertiary = IndigoAccent,
    onTertiary = PureWhite,
    tertiaryContainer = IndigoContainer,
    onTertiaryContainer = DeepNavy,
    background = IceCanvas,
    onBackground = InkPrimary,
    surface = PureWhite,
    onSurface = InkPrimary,
    surfaceVariant = IceBlueContainer,
    onSurfaceVariant = InkSecondary,
    outline = BorderMist,
    outlineVariant = BorderMist,
    error = CoralError,
    onError = PureWhite,
    errorContainer = CoralContainer,
    onErrorContainer = CoralError
)

private val SmGyanDarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = MidnightNavy,
    primaryContainer = BrandBlueDark,
    onPrimaryContainer = SoftBlueTint,
    secondary = DarkPurple,
    onSecondary = MidnightNavy,
    secondaryContainer = DarkPurpleContainer,
    onSecondaryContainer = PurpleSoft,
    tertiary = SkyHighlight,
    onTertiary = MidnightNavy,
    tertiaryContainer = DarkSurfaceVariant,
    onTertiaryContainer = DarkOnSurface,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkBorder,
    outlineVariant = DarkBorder,
    error = Color(0xFFF87171),
    onError = MidnightNavy,
    errorContainer = Color(0xFF4A1B18),
    onErrorContainer = Color(0xFFFFDAD6)
)

private val SmGyanShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SmGyanTheme(
    darkTheme: Boolean = false,
    useDevanagari: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) SmGyanDarkColorScheme else SmGyanLightColorScheme
    val typography = buildSmGyanTypography(useDevanagari = useDevanagari)

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        shapes = SmGyanShapes,
        content = content
    )
}
