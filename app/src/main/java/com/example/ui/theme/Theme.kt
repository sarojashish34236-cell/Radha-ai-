package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val RadhaDarkColorScheme = darkColorScheme(
    primary = CrimsonPrimary,
    onPrimary = WarmIvory,
    primaryContainer = CrimsonContainer,
    onPrimaryContainer = CrimsonGlow,
    secondary = RoyalAmethyst,
    onSecondary = WarmIvory,
    secondaryContainer = AmethystContainer,
    onSecondaryContainer = WarmIvory,
    tertiary = RoyalGold,
    onTertiary = ObsidianPlum,
    tertiaryContainer = GoldContainer,
    onTertiaryContainer = WarmGoldSoft,
    background = ObsidianPlum,
    onBackground = WarmIvory,
    surface = DeepRoyalPurple,
    onSurface = WarmIvory,
    surfaceVariant = ElevatedAubergine,
    onSurfaceVariant = LavenderMuted,
    surfaceContainerLowest = ObsidianPlum,
    surfaceContainerLow = DeepRoyalPurple,
    surfaceContainer = ElevatedAubergine,
    surfaceContainerHigh = HighAubergine,
    surfaceContainerHighest = PlumBorder,
    outline = PlumBorder,
    outlineVariant = Color(0xFF33154B),
    error = SoftError,
    onError = ObsidianPlum
)

private val RadhaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun RadhaTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = false
                controller.isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = RadhaDarkColorScheme,
        typography = RadhaTypography,
        shapes = RadhaShapes,
        content = content
    )
}
