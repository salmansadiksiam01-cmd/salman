package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val SpiLightScheme = lightColorScheme(
    primary = SpiNavy,
    onPrimary = Color.White,
    primaryContainer = SpiNavyContainer,
    onPrimaryContainer = SpiNavyDeep,
    secondary = SpiGold,
    onSecondary = SpiNavyDeep,
    secondaryContainer = SpiGoldSoft,
    onSecondaryContainer = Color(0xFF5C3D00),
    tertiary = SpiMintDeep,
    onTertiary = Color.White,
    tertiaryContainer = SpiMintSoft,
    onTertiaryContainer = Color(0xFF06403B),
    background = LightBg,
    onBackground = LightText,
    surface = LightSurface,
    onSurface = LightText,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextMuted,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF7FAFD),
    surfaceContainer = LightSurface,
    surfaceContainerHigh = Color(0xFFEDF3F8),
    surfaceContainerHighest = LightSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = StatusDanger,
    onError = Color.White,
    errorContainer = StatusDangerBg,
    onErrorContainer = Color(0xFF7F1D1D),
)

private val SpiDarkScheme = darkColorScheme(
    primary = SpiGold,
    onPrimary = SpiNavyDeep,
    primaryContainer = Color(0xFF173D5E),
    onPrimaryContainer = SpiGold,
    secondary = SpiMint,
    onSecondary = SpiNavyDeep,
    secondaryContainer = Color(0xFF113836),
    onSecondaryContainer = SpiMint,
    tertiary = Color(0xFF56C2A8),
    onTertiary = SpiNavyDeep,
    tertiaryContainer = StatusOkBgDark,
    onTertiaryContainer = Color(0xFF7EE8C9),
    background = DarkBg,
    onBackground = DarkText,
    surface = DarkSurface,
    onSurface = DarkText,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextMuted,
    surfaceContainerLowest = Color(0xFF040E18),
    surfaceContainerLow = Color(0xFF091826),
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = DarkSurfaceHigh,
    surfaceContainerHighest = DarkSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = StatusDangerBgDark,
    onErrorContainer = Color(0xFFFECACA),
)

val SpiShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun SpiItClubTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) SpiDarkScheme else SpiLightScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = SpiTypography,
        shapes = SpiShapes,
        content = content,
    )
}
