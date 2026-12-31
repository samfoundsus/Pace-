package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import com.example.R

/**
 * Downloadable Google Fonts provider backed by Google Play Services certificates in
 * res/values/font_certs.xml. Zero font files are bundled in the APK.
 *
 * Primary family: "Google Sans Flex" (weights 400, 500, 600).
 * Secondary fallback: "Roboto Flex" (weights 400, 500, 600).
 * Final fallback: platform SansSerif (handled automatically while loading or when offline /
 * without Play Services so text is never blank and the app never crashes or blocks).
 */
private val GoogleFontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs,
)

private val GoogleSansFlexFont = GoogleFont("Google Sans Flex")
private val RobotoFlexFont = GoogleFont("Roboto Flex")

val AppFontFamily: FontFamily = FontFamily(
    Font(googleFont = GoogleSansFlexFont, fontProvider = GoogleFontProvider, weight = FontWeight.Normal),
    Font(googleFont = GoogleSansFlexFont, fontProvider = GoogleFontProvider, weight = FontWeight.Medium),
    Font(googleFont = GoogleSansFlexFont, fontProvider = GoogleFontProvider, weight = FontWeight.SemiBold),
    Font(googleFont = RobotoFlexFont, fontProvider = GoogleFontProvider, weight = FontWeight.Normal),
    Font(googleFont = RobotoFlexFont, fontProvider = GoogleFontProvider, weight = FontWeight.Medium),
    Font(googleFont = RobotoFlexFont, fontProvider = GoogleFontProvider, weight = FontWeight.SemiBold),
)

// Semantic aliases retained for existing screen/component imports.
val PlusJakartaSans: FontFamily = AppFontFamily
val JetBrainsMono: FontFamily = FontFamily.Monospace

/**
 * Calm tabular numeric readout styles for the live gauge and metric cards so digits
 * stay aligned without horizontal jitter while matching the calm 500–600 weight ceiling.
 */
val GaugeValueTextStyle = TextStyle(
    fontFamily = AppFontFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 54.sp,
    lineHeight = 58.sp,
    letterSpacing = (-1.0).sp,
    fontFeatureSettings = "tnum",
)

val MetricValueTextStyle = TextStyle(
    fontFamily = AppFontFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 24.sp,
    lineHeight = 30.sp,
    letterSpacing = (-0.3).sp,
    fontFeatureSettings = "tnum",
)

/**
 * Calm, compact Material 3 Expressive type scale:
 * - Large top app bar / tab titles: 30sp weight 500
 * - Section headers: 13sp weight 500 (labelLarge)
 * - Titles: 16sp weight 500
 * - Body & supporting text: 14sp weight 400
 * - Buttons, chips & tabs: 13sp weight 500
 * - Captions: 12sp minimum everywhere, weight 400
 * - No weight above 600, no wide letter spacing, no all caps.
 */
val SpeedTestTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 44.sp,
        lineHeight = 50.sp,
        letterSpacing = (-0.25).sp,
    ),
    displayMedium = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 36.sp,
        lineHeight = 42.sp,
        letterSpacing = (-0.2).sp,
    ),
    displaySmall = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = 0.sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = 0.sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = 0.sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = 0.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.sp,
    ),
    displayLargeEmphasized = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 46.sp,
        lineHeight = 52.sp,
        letterSpacing = (-0.25).sp,
    ),
    headlineMediumEmphasized = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = 0.sp,
    ),
    headlineSmallEmphasized = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp,
    ),
    titleLargeEmphasized = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = 0.sp,
    ),
    titleMediumEmphasized = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp,
    ),
    bodyLargeEmphasized = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp,
    ),
    labelLargeEmphasized = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.sp,
    ),
)
