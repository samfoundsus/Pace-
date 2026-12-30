package com.example.ui.theme

import android.content.Context
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

val LocalAnimationsEnabled = compositionLocalOf { true }

private val FallbackLightColorScheme = lightColorScheme(
    primary = ExpressiveBlue40,
    onPrimary = ExpressiveBlueOn40,
    primaryContainer = ExpressiveBlueContainer90,
    onPrimaryContainer = ExpressiveBlueOnContainer10,
    secondary = ExpressiveIris40,
    onSecondary = ExpressiveIrisOn40,
    secondaryContainer = ExpressiveIrisContainer90,
    onSecondaryContainer = ExpressiveIrisOnContainer10,
    tertiary = ExpressiveTeal40,
    onTertiary = ExpressiveTealOn40,
    tertiaryContainer = ExpressiveTealContainer90,
    onTertiaryContainer = ExpressiveTealOnContainer10,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLowest = LightSurfaceContainerLowest,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = LightSurfaceContainerHighest,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = LightError,
    onError = LightOnError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer,
)

private val FallbackDarkColorScheme = darkColorScheme(
    primary = ExpressiveBlue80,
    onPrimary = ExpressiveBlueOn20,
    primaryContainer = ExpressiveBlueContainer30,
    onPrimaryContainer = ExpressiveBlueOnContainer90,
    secondary = ExpressiveIris80,
    onSecondary = ExpressiveIrisOn20,
    secondaryContainer = ExpressiveIrisContainer30,
    onSecondaryContainer = ExpressiveIrisOnContainer90,
    tertiary = ExpressiveTeal80,
    onTertiary = ExpressiveTealOn20,
    tertiaryContainer = ExpressiveTealContainer30,
    onTertiaryContainer = ExpressiveTealOnContainer90,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = DarkSurfaceContainerLowest,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceContainerHighest,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
)

/**
 * Single source of truth for Download and Upload theme roles across the entire application.
 * Compatible with Dynamic Color on and off, and with light and dark themes.
 */
val DownloadColor: Color
    @Composable
    @ReadOnlyComposable
    get() = MaterialTheme.colorScheme.primary

val UploadColor: Color
    @Composable
    @ReadOnlyComposable
    get() = MaterialTheme.colorScheme.tertiary

val ColorScheme.downloadColor: Color
    get() = primary

val ColorScheme.uploadColor: Color
    get() = tertiary

/**
 * Resolves the DownloadColor and UploadColor ARGB ints for the dark-surface share card bitmap,
 * respecting Android 12+ Dynamic Color when available and falling back to the dark theme palette.
 */
fun resolveShareCardColors(
    context: Context? = null,
    dynamicColor: Boolean = true,
): Pair<Int, Int> {
    val scheme = if (dynamicColor && context != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        runCatching { dynamicDarkColorScheme(context) }.getOrDefault(FallbackDarkColorScheme)
    } else {
        FallbackDarkColorScheme
    }
    return scheme.downloadColor.toArgb() to scheme.uploadColor.toArgb()
}

private fun readAnimatorDurationScale(context: Context): Float {
    return runCatching {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        )
    }.getOrDefault(1f)
}

@Composable
fun rememberAnimationsEnabled(): Boolean {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var animatorScale by remember(context) {
        mutableFloatStateOf(readAnimatorDurationScale(context))
    }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                animatorScale = readAnimatorDurationScale(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    return animatorScale > 0f
}

@Composable
fun SpeedtestTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val animationsEnabled = rememberAnimationsEnabled()
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> FallbackDarkColorScheme
        else -> FallbackLightColorScheme
    }

    CompositionLocalProvider(LocalAnimationsEnabled provides animationsEnabled) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            motionScheme = MotionScheme.expressive(),
            shapes = SpeedTestShapes,
            typography = SpeedTestTypography,
            content = content,
        )
    }
}
