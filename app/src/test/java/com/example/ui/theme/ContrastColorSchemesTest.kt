package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

class ContrastColorSchemesTest {

    private data class NamedScheme(
        val name: String,
        val scheme: ColorScheme,
    )

    private val allFallbackSchemes = listOf(
        NamedScheme("CalmLightDefault", CalmLightDefault),
        NamedScheme("CalmLightMedium", CalmLightMedium),
        NamedScheme("CalmLightHigh", CalmLightHigh),
        NamedScheme("CalmDarkDefault", CalmDarkDefault),
        NamedScheme("CalmDarkMedium", CalmDarkMedium),
        NamedScheme("CalmDarkHigh", CalmDarkHigh),
    )

    @Test
    fun allFallbackSchemes_meetTextContrastRequirements() {
        for ((name, scheme) in allFallbackSchemes) {
            val textPairs = listOf(
                "onBackground/background" to (scheme.onBackground to scheme.background),
                "onSurface/surface" to (scheme.onSurface to scheme.surface),
                "onSurface/surfaceContainer" to (scheme.onSurface to scheme.surfaceContainer),
                "onSurfaceVariant/surface" to (scheme.onSurfaceVariant to scheme.surface),
                "onSurfaceVariant/surfaceContainer" to (scheme.onSurfaceVariant to scheme.surfaceContainer),
                "onPrimary/primary" to (scheme.onPrimary to scheme.primary),
                "onPrimaryContainer/primaryContainer" to (scheme.onPrimaryContainer to scheme.primaryContainer),
                "onSecondaryContainer/secondaryContainer" to (scheme.onSecondaryContainer to scheme.secondaryContainer),
                "onTertiary/tertiary" to (scheme.onTertiary to scheme.tertiary),
                "onError/error" to (scheme.onError to scheme.error),
                "onErrorContainer/errorContainer" to (scheme.onErrorContainer to scheme.errorContainer),
            )
            for ((label, pair) in textPairs) {
                val ratio = contrastRatio(pair.first, pair.second)
                assertTrue(
                    "$name $label contrast ratio $ratio is below 4.5:1",
                    ratio >= 4.5,
                )
            }
        }
    }

    @Test
    fun allFallbackSchemes_meetIconAndOutlineContrastRequirements() {
        for ((name, scheme) in allFallbackSchemes) {
            val nonTextPairs = listOf(
                "outline/surface" to (scheme.outline to scheme.surface),
                "outline/surfaceContainer" to (scheme.outline to scheme.surfaceContainer),
                "primary/surface" to (scheme.primary to scheme.surface),
                "tertiary/surface" to (scheme.tertiary to scheme.surface),
            )
            for ((label, pair) in nonTextPairs) {
                val ratio = contrastRatio(pair.first, pair.second)
                assertTrue(
                    "$name $label contrast ratio $ratio is below 3.0:1",
                    ratio >= 3.0,
                )
            }
        }
    }

    @Test
    fun contrastProgression_increasesInLightAndDark() {
        // Light theme progression
        val lightDefaultText = contrastRatio(CalmLightDefault.onSurfaceVariant, CalmLightDefault.surface)
        val lightMediumText = contrastRatio(CalmLightMedium.onSurfaceVariant, CalmLightMedium.surface)
        val lightHighText = contrastRatio(CalmLightHigh.onSurfaceVariant, CalmLightHigh.surface)
        assertTrue(
            "Light onSurfaceVariant/surface should increase: default=$lightDefaultText, medium=$lightMediumText, high=$lightHighText",
            lightMediumText > lightDefaultText && lightHighText > lightMediumText,
        )

        val lightDefaultOutline = contrastRatio(CalmLightDefault.outline, CalmLightDefault.surface)
        val lightMediumOutline = contrastRatio(CalmLightMedium.outline, CalmLightMedium.surface)
        val lightHighOutline = contrastRatio(CalmLightHigh.outline, CalmLightHigh.surface)
        assertTrue(
            "Light outline/surface should increase: default=$lightDefaultOutline, medium=$lightMediumOutline, high=$lightHighOutline",
            lightMediumOutline > lightDefaultOutline && lightHighOutline > lightMediumOutline,
        )

        // Dark theme progression
        val darkDefaultText = contrastRatio(CalmDarkDefault.onSurfaceVariant, CalmDarkDefault.surface)
        val darkMediumText = contrastRatio(CalmDarkMedium.onSurfaceVariant, CalmDarkMedium.surface)
        val darkHighText = contrastRatio(CalmDarkHigh.onSurfaceVariant, CalmDarkHigh.surface)
        assertTrue(
            "Dark onSurfaceVariant/surface should increase: default=$darkDefaultText, medium=$darkMediumText, high=$darkHighText",
            darkMediumText > darkDefaultText && darkHighText > darkMediumText,
        )

        val darkDefaultOutline = contrastRatio(CalmDarkDefault.outline, CalmDarkDefault.surface)
        val darkMediumOutline = contrastRatio(CalmDarkMedium.outline, CalmDarkMedium.surface)
        val darkHighOutline = contrastRatio(CalmDarkHigh.outline, CalmDarkHigh.surface)
        assertTrue(
            "Dark outline/surface should increase: default=$darkDefaultOutline, medium=$darkMediumOutline, high=$darkHighOutline",
            darkMediumOutline > darkDefaultOutline && darkHighOutline > darkMediumOutline,
        )
    }

    private fun contrastRatio(foreground: Color, background: Color): Double {
        val l1 = relativeLuminance(foreground)
        val l2 = relativeLuminance(background)
        val lighter = max(l1, l2)
        val darker = min(l1, l2)
        return (lighter + 0.05) / (darker + 0.05)
    }

    private fun relativeLuminance(color: Color): Double {
        val r = linearize(color.red.toDouble())
        val g = linearize(color.green.toDouble())
        val b = linearize(color.blue.toDouble())
        return 0.2126 * r + 0.7152 * g + 0.0722 * b
    }

    private fun linearize(channel: Double): Double =
        if (channel <= 0.04045) channel / 12.92 else ((channel + 0.055) / 1.055).pow(2.4)
}
