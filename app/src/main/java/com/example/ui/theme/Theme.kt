package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ZooLightColorScheme = lightColorScheme(
    primary = MangoPrimary,
    onPrimary = CreamSurface,
    primaryContainer = MangoSoft,
    onPrimaryContainer = CocoaInk,
    secondary = MintSecondary,
    onSecondary = CreamSurface,
    secondaryContainer = MintSoft,
    onSecondaryContainer = CocoaInk,
    tertiary = SkyTertiary,
    onTertiary = CreamSurface,
    tertiaryContainer = SkySoft,
    onTertiaryContainer = CocoaInk,
    error = BerryAccent,
    onError = CreamSurface,
    errorContainer = BerrySoft,
    onErrorContainer = CocoaInk,
    background = CreamCanvas,
    onBackground = CocoaInk,
    surface = CreamSurface,
    onSurface = CocoaInk,
    surfaceVariant = ButtercreamCard,
    onSurfaceVariant = CocoaMuted,
    outline = OutlineWarm
)

private val ZooDarkColorScheme = darkColorScheme(
    primary = MangoPrimary,
    onPrimary = BedtimeBg,
    primaryContainer = MangoDeep,
    onPrimaryContainer = BedtimeInk,
    secondary = MintSecondary,
    onSecondary = BedtimeBg,
    secondaryContainer = MintDeep,
    onSecondaryContainer = BedtimeInk,
    tertiary = SkyTertiary,
    onTertiary = BedtimeBg,
    tertiaryContainer = SkyDeep,
    onTertiaryContainer = BedtimeInk,
    error = BerryAccent,
    onError = BedtimeBg,
    errorContainer = BerryDeep,
    onErrorContainer = BedtimeInk,
    background = BedtimeBg,
    onBackground = BedtimeInk,
    surface = BedtimeSurface,
    onSurface = BedtimeInk,
    surfaceVariant = BedtimeCard,
    onSurfaceVariant = BedtimeMuted,
    outline = BedtimeCard
)

val ZooCalcShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun ZooCalcTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ZooDarkColorScheme else ZooLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ZooCalcTypography,
        shapes = ZooCalcShapes,
        content = content
    )
}
