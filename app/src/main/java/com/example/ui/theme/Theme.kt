package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val ColorOutlineSubtle = androidx.compose.ui.graphics.Color(0xFF1F2636)

private val TVMegaDarkColorScheme = darkColorScheme(
    primary = TVMegaCrimson,
    onPrimary = TextPrimary,
    primaryContainer = TVMegaCrimsonSoft,
    onPrimaryContainer = TextPrimary,
    secondary = TVMegaAmber,
    onSecondary = ObsidianBg,
    secondaryContainer = TVMegaAmberSoft,
    onSecondaryContainer = TVMegaGold,
    tertiary = TVMegaSky,
    onTertiary = ObsidianBg,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceVariant,
    surfaceContainerHigh = ObsidianSurfaceHigh,
    surfaceContainerHighest = ObsidianElevated,
    outline = ObsidianBorder,
    outlineVariant = ColorOutlineSubtle,
    error = TVMegaLiveRed,
    onError = TextPrimary,
    scrim = ScrimOverlay,
)

val TVMegaShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

val LocalIsTvDevice = staticCompositionLocalOf { false }

/**
 * TVMega is strictly dark mode only across smartphones, tablets, and Android TV.
 * Automatically adjusts LayoutDirection for Arabic (RTL) vs English/French (LTR).
 */
@Composable
fun TVMegaTheme(
    languageCode: String = "en",
    isTv: Boolean = false,
    content: @Composable () -> Unit,
) {
    val isArabic = languageCode == "ar"
    val layoutDirection = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDirection,
        LocalIsTvDevice provides isTv,
    ) {
        MaterialTheme(
            colorScheme = TVMegaDarkColorScheme,
            typography = tvMegaTypography(isArabic),
            shapes = TVMegaShapes,
            content = content,
        )
    }
}
