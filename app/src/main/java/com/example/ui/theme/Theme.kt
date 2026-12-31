package com.example.ui.theme

import android.content.Context
import android.database.ContentObserver
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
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
import com.example.data.settings.ContrastLevel

val LocalAnimationsEnabled = compositionLocalOf { true }

/**
 * Single source of truth for Download and Upload theme roles across the entire application.
 * Compatible with Dynamic Color on and off, Default/Medium/High contrast, and light/dark themes.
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
 * respecting Android 12+ Dynamic Color and user contrast level.
 */
fun resolveShareCardColors(
    context: Context? = null,
    dynamicColor: Boolean = true,
    contrastLevel: ContrastLevel = ContrastLevel.DEFAULT,
): Pair<Int, Int> {
    val base = if (dynamicColor && context != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        runCatching { dynamicDarkColorScheme(context) }.getOrDefault(CalmDarkDefault)
    } else {
        fallbackColorScheme(darkTheme = true, contrastLevel = contrastLevel)
    }
    val scheme = if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        applyContrastToDynamicScheme(base, darkTheme = true, contrastLevel = contrastLevel)
    } else {
        base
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

/**
 * Observes [Settings.Global.ANIMATOR_DURATION_SCALE] live via a ContentObserver and on resume so
 * toggling "Remove animations" takes effect immediately without restarting the app.
 */
@Composable
fun rememberAnimationsEnabled(): Boolean {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var animatorScale by remember(context) {
        mutableFloatStateOf(readAnimatorDurationScale(context))
    }

    DisposableEffect(lifecycleOwner, context) {
        val resolver = context.contentResolver
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                animatorScale = readAnimatorDurationScale(context)
            }
        }
        val uri = Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE)
        runCatching {
            if (uri != null) {
                resolver.registerContentObserver(uri, false, observer)
            }
        }
        val lifecycleObserver = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                animatorScale = readAnimatorDurationScale(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(lifecycleObserver)
        onDispose {
            runCatching { resolver.unregisterContentObserver(observer) }
            lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
        }
    }

    return animatorScale > 0f
}

@Composable
fun SpeedtestTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    contrastLevel: ContrastLevel = ContrastLevel.DEFAULT,
    content: @Composable () -> Unit,
) {
    val animationsEnabled = rememberAnimationsEnabled()
    val useDynamic = dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val colorScheme = if (useDynamic) {
        val context = LocalContext.current
        val base = if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        applyContrastToDynamicScheme(
            base = base,
            darkTheme = darkTheme,
            contrastLevel = contrastLevel,
        )
    } else {
        fallbackColorScheme(
            darkTheme = darkTheme,
            contrastLevel = contrastLevel,
        )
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
