package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.example.data.settings.ContrastLevel

/**
 * Calm Google Material 3 teal tonal palette for the Compact Expressive design system.
 * Includes full Default, Medium, and High contrast fallback schemes for both Light and Dark themes,
 * ensuring >= 4.5:1 text contrast and >= 3:1 icon/outline contrast across every level.
 */

// Shared semantic aliases used by non-Compose exporters (e.g., PDF export)
val ExpressiveBlue40 = Color(0xFF00696E)
val ExpressiveTeal40 = Color(0xFF445E86)

// --- Light Default ---
val CalmLightDefault = lightColorScheme(
    primary = Color(0xFF00696E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF9DF0F4),
    onPrimaryContainer = Color(0xFF002022),
    secondary = Color(0xFF4A6364),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCCE8E9),
    onSecondaryContainer = Color(0xFF041F20),
    tertiary = Color(0xFF445E86),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFD6E3FF),
    onTertiaryContainer = Color(0xFF001B3C),
    background = Color(0xFFF4FBFB),
    onBackground = Color(0xFF161D1D),
    surface = Color(0xFFF4FBFB),
    onSurface = Color(0xFF161D1D),
    surfaceVariant = Color(0xFFDAE5E5),
    onSurfaceVariant = Color(0xFF3E4949),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFEEF5F5),
    surfaceContainer = Color(0xFFE8EFEF),
    surfaceContainerHigh = Color(0xFFE2EAEA),
    surfaceContainerHighest = Color(0xFFDCE4E4),
    outline = Color(0xFF566262),
    outlineVariant = Color(0xFFBEC9C9),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
)

// --- Light Medium Contrast ---
val CalmLightMedium = lightColorScheme(
    primary = Color(0xFF004F53),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF1A7D82),
    onPrimaryContainer = Color(0xFFFFFFFF),
    secondary = Color(0xFF324B4C),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFF597273),
    onSecondaryContainer = Color(0xFFFFFFFF),
    tertiary = Color(0xFF2B466D),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFF536E97),
    onTertiaryContainer = Color(0xFFFFFFFF),
    background = Color(0xFFF0F7F7),
    onBackground = Color(0xFF0D1414),
    surface = Color(0xFFF0F7F7),
    onSurface = Color(0xFF0D1414),
    surfaceVariant = Color(0xFFD1DCDC),
    onSurfaceVariant = Color(0xFF2A3535),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFE7F0F0),
    surfaceContainer = Color(0xFFDCE7E7),
    surfaceContainerHigh = Color(0xFFD0DEDE),
    surfaceContainerHighest = Color(0xFFC5D4D4),
    outline = Color(0xFF3D4A4A),
    outlineVariant = Color(0xFF5E6D6D),
    error = Color(0xFF8C1D18),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFDA342E),
    onErrorContainer = Color(0xFFFFFFFF),
)

// --- Light High Contrast ---
val CalmLightHigh = lightColorScheme(
    primary = Color(0xFF003235),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF004F53),
    onPrimaryContainer = Color(0xFFFFFFFF),
    secondary = Color(0xFF162D2E),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFF324B4C),
    onSecondaryContainer = Color(0xFFFFFFFF),
    tertiary = Color(0xFF122C50),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFF2B466D),
    onTertiaryContainer = Color(0xFFFFFFFF),
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF000000),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF000000),
    surfaceVariant = Color(0xFFD8E3E3),
    onSurfaceVariant = Color(0xFF192222),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFECF3F3),
    surfaceContainer = Color(0xFFE1EAEA),
    surfaceContainerHigh = Color(0xFFD3DFDF),
    surfaceContainerHighest = Color(0xFFC5D5D5),
    outline = Color(0xFF212C2C),
    outlineVariant = Color(0xFF3B4848),
    error = Color(0xFF601410),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFFFFFFF),
)

// --- Dark Default ---
val CalmDarkDefault = darkColorScheme(
    primary = Color(0xFF80D4D8),
    onPrimary = Color(0xFF003639),
    primaryContainer = Color(0xFF004F53),
    onPrimaryContainer = Color(0xFF9DF0F4),
    secondary = Color(0xFFB0CCCD),
    onSecondary = Color(0xFF1B3435),
    secondaryContainer = Color(0xFF264041),
    onSecondaryContainer = Color(0xFFCCE8E9),
    tertiary = Color(0xFFACC7F4),
    onTertiary = Color(0xFF123055),
    tertiaryContainer = Color(0xFF2B466D),
    onTertiaryContainer = Color(0xFFD6E3FF),
    background = Color(0xFF0E1415),
    onBackground = Color(0xFFDEE4E4),
    surface = Color(0xFF0E1415),
    onSurface = Color(0xFFDEE4E4),
    surfaceVariant = Color(0xFF263031),
    onSurfaceVariant = Color(0xFFB4C0C0),
    surfaceContainerLowest = Color(0xFF090F10),
    surfaceContainerLow = Color(0xFF141C1D),
    surfaceContainer = Color(0xFF1A2223),
    surfaceContainerHigh = Color(0xFF222B2C),
    surfaceContainerHighest = Color(0xFF2C3637),
    outline = Color(0xFF7B8788),
    outlineVariant = Color(0xFF394445),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
)

// --- Dark Medium Contrast ---
val CalmDarkMedium = darkColorScheme(
    primary = Color(0xFF9FE6EA),
    onPrimary = Color(0xFF002022),
    primaryContainer = Color(0xFF4CA0A4),
    onPrimaryContainer = Color(0xFF000000),
    secondary = Color(0xFFC5E0E1),
    onSecondary = Color(0xFF0F2627),
    secondaryContainer = Color(0xFF6E8B8C),
    onSecondaryContainer = Color(0xFF000000),
    tertiary = Color(0xFFC3D9FA),
    onTertiary = Color(0xFF001C3B),
    tertiaryContainer = Color(0xFF6C88B2),
    onTertiaryContainer = Color(0xFF000000),
    background = Color(0xFF090E0F),
    onBackground = Color(0xFFEDF4F4),
    surface = Color(0xFF090E0F),
    onSurface = Color(0xFFEDF4F4),
    surfaceVariant = Color(0xFF2E3839),
    onSurfaceVariant = Color(0xFFCEDADA),
    surfaceContainerLowest = Color(0xFF040708),
    surfaceContainerLow = Color(0xFF121A1B),
    surfaceContainer = Color(0xFF1C2526),
    surfaceContainerHigh = Color(0xFF273233),
    surfaceContainerHighest = Color(0xFF323F40),
    outline = Color(0xFF96A3A4),
    outlineVariant = Color(0xFF6B7879),
    error = Color(0xFFFFC5BD),
    onError = Color(0xFF470002),
    errorContainer = Color(0xFFFF6D63),
    onErrorContainer = Color(0xFF000000),
)

// --- Dark High Contrast ---
val CalmDarkHigh = darkColorScheme(
    primary = Color(0xFFD4F8FA),
    onPrimary = Color(0xFF000000),
    primaryContainer = Color(0xFF80D4D8),
    onPrimaryContainer = Color(0xFF000000),
    secondary = Color(0xFFDEF3F4),
    onSecondary = Color(0xFF000000),
    secondaryContainer = Color(0xFFB0CCCD),
    onSecondaryContainer = Color(0xFF000000),
    tertiary = Color(0xFFE3ECFF),
    onTertiary = Color(0xFF000000),
    tertiaryContainer = Color(0xFFACC7F4),
    onTertiaryContainer = Color(0xFF000000),
    background = Color(0xFF000000),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF000000),
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF253031),
    onSurfaceVariant = Color(0xFFE8F0F0),
    surfaceContainerLowest = Color(0xFF000000),
    surfaceContainerLow = Color(0xFF121A1B),
    surfaceContainer = Color(0xFF1C2526),
    surfaceContainerHigh = Color(0xFF273233),
    surfaceContainerHighest = Color(0xFF334041),
    outline = Color(0xFFC2CFD0),
    outlineVariant = Color(0xFF96A4A5),
    error = Color(0xFFFFEAE7),
    onError = Color(0xFF000000),
    errorContainer = Color(0xFFFFABA1),
    onErrorContainer = Color(0xFF000000),
)

fun fallbackColorScheme(
    darkTheme: Boolean,
    contrastLevel: ContrastLevel,
): ColorScheme = when {
    darkTheme && contrastLevel == ContrastLevel.HIGH -> CalmDarkHigh
    darkTheme && contrastLevel == ContrastLevel.MEDIUM -> CalmDarkMedium
    darkTheme -> CalmDarkDefault
    contrastLevel == ContrastLevel.HIGH -> CalmLightHigh
    contrastLevel == ContrastLevel.MEDIUM -> CalmLightMedium
    else -> CalmLightDefault
}

/**
 * Applies in-app Medium or High contrast adjustments on top of an Android 12+ dynamic color scheme
 * so Settings > Appearance > Contrast works consistently on Android 12/13 without relying on
 * Android 14+ system contrast APIs.
 */
fun applyContrastToDynamicScheme(
    base: ColorScheme,
    darkTheme: Boolean,
    contrastLevel: ContrastLevel,
): ColorScheme {
    if (contrastLevel == ContrastLevel.DEFAULT) return base
    val strength = if (contrastLevel == ContrastLevel.HIGH) 0.72f else 0.35f
    val fgExtreme = if (darkTheme) Color.White else Color.Black
    val bgExtreme = if (darkTheme) Color.Black else Color.White

    val newBg = if (contrastLevel == ContrastLevel.HIGH) bgExtreme else lerp(base.background, bgExtreme, 0.35f)
    val newSurface = if (contrastLevel == ContrastLevel.HIGH) bgExtreme else lerp(base.surface, bgExtreme, 0.35f)

    return base.copy(
        background = newBg,
        onBackground = lerp(base.onBackground, fgExtreme, if (contrastLevel == ContrastLevel.HIGH) 1f else 0.55f),
        surface = newSurface,
        onSurface = lerp(base.onSurface, fgExtreme, if (contrastLevel == ContrastLevel.HIGH) 1f else 0.55f),
        onSurfaceVariant = lerp(base.onSurfaceVariant, fgExtreme, strength),
        outline = lerp(base.outline, fgExtreme, strength * 0.85f),
        outlineVariant = lerp(base.outlineVariant, fgExtreme, strength * 0.55f),
        surfaceContainerLowest = bgExtreme,
        surfaceContainerLow = lerp(base.surfaceContainerLow, fgExtreme, if (contrastLevel == ContrastLevel.HIGH) 0.05f else 0.02f),
        surfaceContainer = lerp(base.surfaceContainer, fgExtreme, if (contrastLevel == ContrastLevel.HIGH) 0.08f else 0.04f),
        surfaceContainerHigh = lerp(base.surfaceContainerHigh, fgExtreme, if (contrastLevel == ContrastLevel.HIGH) 0.12f else 0.06f),
        surfaceContainerHighest = lerp(base.surfaceContainerHighest, fgExtreme, if (contrastLevel == ContrastLevel.HIGH) 0.16f else 0.08f),
        primary = lerp(base.primary, fgExtreme, if (contrastLevel == ContrastLevel.HIGH) 0.45f else 0.22f),
        onPrimary = if (contrastLevel == ContrastLevel.HIGH) bgExtreme else base.onPrimary,
        primaryContainer = if (contrastLevel == ContrastLevel.HIGH) base.primary else base.primaryContainer,
        onPrimaryContainer = if (contrastLevel == ContrastLevel.HIGH) bgExtreme else base.onPrimaryContainer,
        tertiary = lerp(base.tertiary, fgExtreme, if (contrastLevel == ContrastLevel.HIGH) 0.45f else 0.20f),
    )
}
