package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalAnimationsEnabled
import kotlinx.coroutines.delay

/**
 * Staggered spring reveal wrapper that animates alpha, subtle vertical translation, and scale
 * purely through [graphicsLayer] so child content does not recompose during animation frames.
 * Respects [LocalAnimationsEnabled] and snaps immediately when system animations are disabled.
 */
@Composable
fun StaggeredExpressiveReveal(
    visible: Boolean,
    delayMillis: Long = 0L,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val animationsEnabled = LocalAnimationsEnabled.current
    val density = LocalDensity.current
    val offsetPx = remember(density) { with(density) { 18.dp.toPx() } }
    val progress = remember { Animatable(if (visible && !animationsEnabled) 1f else if (visible) 0f else 0f) }
    val motionSpec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()

    LaunchedEffect(visible, animationsEnabled, delayMillis) {
        if (!visible) {
            progress.snapTo(0f)
        } else if (!animationsEnabled) {
            progress.snapTo(1f)
        } else {
            if (delayMillis > 0L) delay(delayMillis)
            progress.animateTo(targetValue = 1f, animationSpec = motionSpec)
        }
    }

    Box(
        modifier = modifier.graphicsLayer {
            val p = progress.value
            alpha = p.coerceIn(0f, 1f)
            translationY = (1f - p) * offsetPx
            val scale = 0.96f + 0.04f * p.coerceIn(0f, 1.05f)
            scaleX = scale
            scaleY = scale
        },
    ) {
        content()
    }
}
