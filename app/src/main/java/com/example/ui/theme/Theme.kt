package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val TruGoldDarkColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = ObsidianBlack,
    primaryContainer = GoldContainer,
    onPrimaryContainer = GoldBright,
    secondary = BuyGreen,
    onSecondary = ObsidianBlack,
    secondaryContainer = BuyGreenBg,
    onSecondaryContainer = BuyGreen,
    tertiary = SellRed,
    onTertiary = TextPrimary,
    tertiaryContainer = SellRedBg,
    onTertiaryContainer = SellRed,
    background = ObsidianBlack,
    onBackground = TextPrimary,
    surface = ObsidianCard,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianElevated,
    onSurfaceVariant = TextMuted,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = ObsidianHeader,
    surfaceContainer = ObsidianCard,
    surfaceContainerHigh = ObsidianElevated,
    surfaceContainerHighest = ObsidianPressed,
    outline = CardBorder,
    outlineVariant = SignalBorder,
    error = SellRed,
    onError = TextPrimary,
)

private val TruGoldShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(20.dp),
)

@Composable
fun TruGoldTheme(
    content: @Composable () -> Unit,
) {
    // Locked to the intentional obsidian-and-gold dark terminal aesthetic.
    MaterialTheme(
        colorScheme = TruGoldDarkColorScheme,
        typography = TruGoldTypography,
        shapes = TruGoldShapes,
        content = content,
    )
}
