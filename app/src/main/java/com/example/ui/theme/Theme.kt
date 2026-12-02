package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val QuizMasterDarkColorScheme = darkColorScheme(
    primary = ChampionshipGold500,
    onPrimary = ChampionshipGoldTextDark,
    primaryContainer = RoyalNavy700,
    onPrimaryContainer = ChampionshipGold100,
    secondary = RoyalNavy200,
    onSecondary = RoyalNavy950,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = InkLight,
    tertiary = EmeraldWin500,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldWin700,
    onTertiaryContainer = EmeraldWin100,
    background = RoyalNavy950,
    onBackground = InkLight,
    surface = DarkSurface,
    onSurface = InkLight,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = InkLightMuted,
    outline = DarkOutline,
    error = CrimsonAlert500,
    onError = Color.White,
    errorContainer = CrimsonAlert700,
    onErrorContainer = CrimsonAlert100
)

private val QuizMasterLightColorScheme = lightColorScheme(
    primary = RoyalNavy800,
    onPrimary = Color.White,
    primaryContainer = RoyalNavy100,
    onPrimaryContainer = RoyalNavy900,
    secondary = ChampionshipGold600,
    onSecondary = Color.White,
    secondaryContainer = ChampionshipGold100,
    onSecondaryContainer = ChampionshipGoldTextDark,
    tertiary = EmeraldWin700,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldWin100,
    onTertiaryContainer = EmeraldWin700,
    background = IvoryBackground,
    onBackground = InkDark,
    surface = IvorySurface,
    onSurface = InkDark,
    surfaceVariant = IvorySurfaceVariant,
    onSurfaceVariant = InkMuted,
    outline = OutlineLight,
    error = CrimsonAlert500,
    onError = Color.White,
    errorContainer = CrimsonAlert100,
    onErrorContainer = CrimsonAlert700
)

val QuizMasterShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun QuizMasterTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> QuizMasterDarkColorScheme
        else -> QuizMasterLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = QuizMasterTypography,
        shapes = QuizMasterShapes,
        content = content
    )
}
