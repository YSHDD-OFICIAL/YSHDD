package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val ColorOverlaySubtle = androidx.compose.ui.graphics.Color(0xFF2B211A)

private val YshddDarkColorScheme = darkColorScheme(
    primary = SoftGold,
    onPrimary = ObsidianBlack,
    primaryContainer = DarkCoffee,
    onPrimaryContainer = ChampagneGold,
    secondary = ChampagneGold,
    onSecondary = ObsidianBlack,
    secondaryContainer = RoastedUmber,
    onSecondaryContainer = WarmWhite,
    tertiary = MutedGold,
    onTertiary = WarmWhite,
    background = ObsidianBlack,
    onBackground = WarmWhite,
    surface = CarbonSurface,
    onSurface = WarmWhite,
    surfaceVariant = EspressoSurface,
    onSurfaceVariant = WarmGray,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = CarbonSurface,
    surfaceContainer = EspressoSurface,
    surfaceContainerHigh = DarkCoffee,
    surfaceContainerHighest = RoastedUmber,
    outline = WalnutBorder,
    outlineVariant = ColorOverlaySubtle,
    error = DeepError,
    onError = ObsidianBlack
)

val YshddShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun YshddMusicTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = false
                    isAppearanceLightNavigationBars = false
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = YshddDarkColorScheme,
        typography = AppTypography,
        shapes = YshddShapes,
        content = content
    )
}
