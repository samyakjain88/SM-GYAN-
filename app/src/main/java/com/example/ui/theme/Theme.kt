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
    primary = ElectricBlue,
    onPrimary = PureWhite,
    primaryContainer = ElectricBlueSoft,
    onPrimaryContainer = DeepNavy,
    secondary = RoyalPurple,
    onSecondary = PureWhite,
    secondaryContainer = RoyalPurpleSoft,
    onSecondaryContainer = RoyalPurpleDark,
    tertiary = SkyBlueAccent,
    onTertiary = PureWhite,
    tertiaryContainer = SkyBlueSoft,
    onTertiaryContainer = SkyBlueDark,
    background = SoftOffWhite,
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
    onErrorContainer = Color(0xFF991B1B)
)

private val SmGyanDarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = MidnightNavy,
    primaryContainer = Color(0xFF1E3A8A),
    onPrimaryContainer = ElectricBlueSoft,
    secondary = DarkSecondary,
    onSecondary = MidnightNavy,
    secondaryContainer = DarkPurpleContainer,
    onSecondaryContainer = RoyalPurpleSoft,
    tertiary = DarkTertiary,
    onTertiary = MidnightNavy,
    tertiaryContainer = DeepNavyElevated,
    onTertiaryContainer = DarkOnSurface,
    background = DeepNavyBg,
    onBackground = DarkOnSurface,
    surface = DeepNavyCard,
    onSurface = DarkOnSurface,
    surfaceVariant = DeepNavyElevated,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DeepNavyBorder,
    outlineVariant = DeepNavyBorder,
    error = Color(0xFFF87171),
    onError = MidnightNavy,
    errorContainer = Color(0xFF451A1A),
    onErrorContainer = Color(0xFFFECACA)
)

private val SmGyanShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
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
