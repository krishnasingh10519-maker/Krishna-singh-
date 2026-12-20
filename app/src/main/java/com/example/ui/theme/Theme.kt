package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.paletteByName

@Immutable
data class OxygenStyleTokens(
    val isDark: Boolean = true,
    val accent: Color = MaroonPrimaryDark,
    val accentDeep: Color = MaroonDeepWine,
    val muted: Color = MaroonMutedDark,
    val border: Color = MaroonBorderDark,
    val glassRim: Color = MaroonGlassRim,
    val cardStyle: String = "glass",
    val animStyle: String = "smooth",
    val paletteName: String = "Maroon",
)

val LocalOxygenStyle = staticCompositionLocalOf { OxygenStyleTokens() }

private val OxygenShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun OxygenOSTheme(
    themeMode: String? = "dark",
    paletteName: String? = null,
    cardStyle: String = "glass",
    animStyle: String = "smooth",
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode?.lowercase()) {
        "light" -> false
        "dark" -> true
        else -> systemDark
    }
    val palette = paletteByName(paletteName)
    val accent = if (useDark) palette.primaryDark else palette.primaryLight
    val accentSoftBg = if (useDark) Color(0xFF2B0F19) else Color(0xFFFFFFFF)
    val bgColor = if (useDark) MaroonBgDark else OxygenBgLight
    val surfaceVariant = if (useDark) MaroonSurfaceElevated else OxygenSurfaceVariantLight
    val textColor = if (useDark) MaroonTextDark else OxygenTextLight
    val mutedColor = if (useDark) MaroonMutedDark else OxygenMutedLight
    val borderColor = if (useDark) MaroonBorderDark else OxygenBorderLight
    val rimColor = if (useDark) Color(0x2EFFBED2) else Color(0x99FFFFFF)

    val colorScheme = if (useDark) {
        darkColorScheme(
            primary = accent,
            onPrimary = Color.White,
            primaryContainer = accent.copy(alpha = 0.22f),
            onPrimaryContainer = textColor,
            secondary = palette.secondary,
            onSecondary = Color.White,
            secondaryContainer = palette.secondary.copy(alpha = 0.24f),
            onSecondaryContainer = textColor,
            tertiary = OxygenOk,
            background = bgColor,
            onBackground = textColor,
            surface = accentSoftBg,
            onSurface = textColor,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = mutedColor,
            outline = borderColor,
            outlineVariant = borderColor.copy(alpha = 0.6f),
            error = OxygenBad,
            onError = Color.White,
        )
    } else {
        lightColorScheme(
            primary = accent,
            onPrimary = Color.White,
            primaryContainer = accent.copy(alpha = 0.14f),
            onPrimaryContainer = textColor,
            secondary = palette.secondary,
            onSecondary = Color.White,
            secondaryContainer = palette.secondary.copy(alpha = 0.12f),
            onSecondaryContainer = textColor,
            tertiary = OxygenOk,
            background = bgColor,
            onBackground = textColor,
            surface = accentSoftBg,
            onSurface = textColor,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = mutedColor,
            outline = borderColor,
            outlineVariant = borderColor.copy(alpha = 0.6f),
            error = OxygenBad,
            onError = Color.White,
        )
    }

    val tokens = OxygenStyleTokens(
        isDark = useDark,
        accent = accent,
        accentDeep = palette.secondary,
        muted = mutedColor,
        border = borderColor,
        glassRim = rimColor,
        cardStyle = cardStyle.lowercase(),
        animStyle = animStyle.lowercase(),
        paletteName = palette.name,
    )

    CompositionLocalProvider(LocalOxygenStyle provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = OxygenTypography,
            shapes = OxygenShapes,
            content = content,
        )
    }
}
