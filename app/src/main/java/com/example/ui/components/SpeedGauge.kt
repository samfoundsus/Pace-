package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.models.TestStage
import com.example.data.settings.SpeedUnit
import com.example.ui.theme.DownloadColor
import com.example.ui.theme.GaugeValueTextStyle
import com.example.ui.theme.LocalAnimationsEnabled
import com.example.ui.theme.UploadColor
import com.example.viewmodel.GaugeDisplayMetric
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val GAUGE_START_ANGLE = 135f
private const val GAUGE_SWEEP_ANGLE = 270f
private const val WAVE_SEGMENT_STEP_DEG = 2.5f
private const val WAVE_FREQUENCY = 10f
private val GAUGE_STROKE_WIDTH = 18.dp
private val GAUGE_WAVE_AMPLITUDE = 3.2.dp
private val SPEED_SCALE_STOPS = doubleArrayOf(0.0, 5.0, 10.0, 25.0, 50.0, 100.0, 250.0, 500.0, 1000.0)
private const val TWO_PI = (2.0 * PI).toFloat()
private const val DEG_TO_RAD = (PI / 180.0).toFloat()

/**
 * Maps Mbps onto [0f, 1f] using a piecewise perceptual scale so both 10 Mbps mobile links
 * and 1000 Mbps fiber links produce expressive, readable arc travel.
 */
internal fun speedToGaugeFraction(speedMbps: Double): Float {
    if (speedMbps <= 0.0) return 0f
    val maxStop = SPEED_SCALE_STOPS.last()
    if (speedMbps >= maxStop) return 1f
    val segmentCount = SPEED_SCALE_STOPS.size - 1
    for (i in 0 until segmentCount) {
        val low = SPEED_SCALE_STOPS[i]
        val high = SPEED_SCALE_STOPS[i + 1]
        if (speedMbps <= high) {
            val localFraction = ((speedMbps - low) / (high - low)).toFloat()
            return ((i + localFraction) / segmentCount).coerceIn(0f, 1f)
        }
    }
    return 1f
}

@Composable
fun SpeedGauge(
    speedMbps: Double,
    stage: TestStage,
    isWarmingUp: Boolean,
    stageProgress: Float,
    livePingMs: Double?,
    speedUnit: SpeedUnit = SpeedUnit.MBPS,
    completedMetric: GaugeDisplayMetric = GaugeDisplayMetric.DOWNLOAD,
    onToggleMetric: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val animationsEnabled = LocalAnimationsEnabled.current
    val isRunning = stage == TestStage.PING || stage == TestStage.DOWNLOAD || stage == TestStage.UPLOAD
    val isCompletedToggleable = stage == TestStage.COMPLETED && onToggleMetric != null

    val targetFraction = when (stage) {
        TestStage.PING -> stageProgress.coerceIn(0f, 1f)
        TestStage.DOWNLOAD, TestStage.UPLOAD, TestStage.COMPLETED -> speedToGaugeFraction(speedMbps)
        TestStage.IDLE -> 0f
    }

    // Critically damped spring so the arc feels fluid with zero overshoot past 100%.
    val animatedFractionState = animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = if (animationsEnabled) {
            spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessLow,
            )
        } else {
            snap()
        },
        label = "gaugeFraction",
    )

    // Smooth numeric readout for active test phases; snap instantly if animations are off.
    val numericTarget = if (stage == TestStage.PING && livePingMs != null) {
        livePingMs.toFloat()
    } else {
        speedMbps.toFloat()
    }
    val animatedDisplayValue by animateFloatAsState(
        targetValue = numericTarget,
        animationSpec = if (animationsEnabled) {
            spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMediumLow,
            )
        } else {
            snap()
        },
        label = "gaugeDisplayValue",
    )

    // Gentle M3 Expressive wave amplitude active only while running, fading smoothly to 0 when stopped.
    val waveAmplitudeFactorState = animateFloatAsState(
        targetValue = if (isRunning && animationsEnabled) 1f else 0f,
        animationSpec = if (animationsEnabled) {
            MaterialTheme.motionScheme.defaultEffectsSpec()
        } else {
            snap()
        },
        label = "gaugeWaveAmplitude",
    )

    val wavePhaseState = if (isRunning && animationsEnabled) {
        val infiniteTransition = rememberInfiniteTransition(label = "gaugeWavePhase")
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = TWO_PI,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1500, easing = LinearEasing),
            ),
            label = "gaugeWavePhaseValue",
        )
    } else {
        null
    }

    val density = LocalDensity.current
    val strokeWidthPx = remember(density) { with(density) { GAUGE_STROKE_WIDTH.toPx() } }
    val maxWaveAmplitudePx = remember(density) { with(density) { GAUGE_WAVE_AMPLITUDE.toPx() } }
    val strokeStyle = remember(strokeWidthPx) {
        Stroke(width = strokeWidthPx, cap = StrokeCap.Round, join = StrokeJoin.Round)
    }
    val trackStrokeStyle = remember(strokeWidthPx) {
        Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
    }
    // Pre-allocated Path reused across draw frames — zero allocations in draw code.
    val wavePath = remember { Path() }

    val downloadColor = DownloadColor
    val uploadColor = UploadColor
    val defaultStageLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val defaultValueColor = MaterialTheme.colorScheme.onSurface
    val effectsSpec = MaterialTheme.motionScheme.defaultEffectsSpec<androidx.compose.ui.graphics.Color>()

    val targetArcColor = when {
        stage == TestStage.DOWNLOAD -> downloadColor
        stage == TestStage.UPLOAD -> uploadColor
        stage == TestStage.COMPLETED && completedMetric == GaugeDisplayMetric.UPLOAD -> uploadColor
        stage == TestStage.COMPLETED -> downloadColor
        else -> MaterialTheme.colorScheme.primary
    }

    val targetStageLabelColor = when {
        stage == TestStage.DOWNLOAD -> downloadColor
        stage == TestStage.UPLOAD -> uploadColor
        stage == TestStage.COMPLETED && completedMetric == GaugeDisplayMetric.UPLOAD -> uploadColor
        stage == TestStage.COMPLETED -> downloadColor
        else -> defaultStageLabelColor
    }

    val targetValueColor = when {
        stage == TestStage.DOWNLOAD -> downloadColor
        stage == TestStage.UPLOAD -> uploadColor
        stage == TestStage.COMPLETED && completedMetric == GaugeDisplayMetric.UPLOAD -> uploadColor
        stage == TestStage.COMPLETED -> downloadColor
        else -> defaultValueColor
    }

    val progressColor by animateColorAsState(
        targetValue = targetArcColor,
        animationSpec = if (animationsEnabled) effectsSpec else snap(),
        label = "gaugeArcColor",
    )
    val stageLabelColor by animateColorAsState(
        targetValue = targetStageLabelColor,
        animationSpec = if (animationsEnabled) effectsSpec else snap(),
        label = "gaugeStageLabelColor",
    )
    val valueTextColor by animateColorAsState(
        targetValue = targetValueColor,
        animationSpec = if (animationsEnabled) effectsSpec else snap(),
        label = "gaugeValueTextColor",
    )

    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest

    val formattedSpeed = formatSpeedValue(speedMbps, speedUnit)
    val displaySpeed = if (stage == TestStage.PING && livePingMs != null) {
        formatLatencyReadout(animatedDisplayValue.toDouble().coerceAtLeast(0.0))
    } else if (isRunning) {
        formatSpeedValue(animatedDisplayValue.toDouble().coerceAtLeast(0.0), speedUnit)
    } else {
        formattedSpeed
    }
    val unitLabel = speedUnitLabel(speedUnit)
    val gaugeCd = stringResource(R.string.cd_speed_gauge, formattedSpeed, unitLabel)

    val stageCaption = when {
        stage == TestStage.IDLE -> stringResource(R.string.stage_idle)
        stage == TestStage.PING -> stringResource(R.string.stage_ping)
        stage == TestStage.DOWNLOAD && isWarmingUp -> stringResource(R.string.stage_warming_up)
        stage == TestStage.DOWNLOAD -> stringResource(R.string.stage_download)
        stage == TestStage.UPLOAD && isWarmingUp -> stringResource(R.string.stage_warming_up)
        stage == TestStage.UPLOAD -> stringResource(R.string.stage_upload)
        completedMetric == GaugeDisplayMetric.UPLOAD -> stringResource(R.string.metric_upload)
        else -> stringResource(R.string.metric_download)
    }

    val tapModifier = if (isCompletedToggleable) {
        Modifier
            .clip(CircleShape)
            .clickable(
                role = Role.Button,
                onClickLabel = if (completedMetric == GaugeDisplayMetric.DOWNLOAD) {
                    stringResource(R.string.gauge_tap_for_upload)
                } else {
                    stringResource(R.string.gauge_tap_for_download)
                },
                onClick = { onToggleMetric?.invoke() },
            )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .sizeIn(minWidth = 232.dp, maxWidth = 272.dp, minHeight = 232.dp, maxHeight = 272.dp)
            .aspectRatio(1f)
            .then(tapModifier)
            .testTag("speed_gauge")
            .semantics { contentDescription = gaugeCd },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val inset = strokeWidthPx / 2f + maxWaveAmplitudePx
            val arcDiameter = (size.minDimension - inset * 2f).coerceAtLeast(0f)
            val topLeft = Offset((size.width - arcDiameter) / 2f, (size.height - arcDiameter) / 2f)
            val arcSize = Size(arcDiameter, arcDiameter)
            val centerX = size.width * 0.5f
            val centerY = size.height * 0.5f
            val baseRadius = arcDiameter * 0.5f

            drawArc(
                color = trackColor,
                startAngle = GAUGE_START_ANGLE,
                sweepAngle = GAUGE_SWEEP_ANGLE,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = trackStrokeStyle,
            )

            val sweep = (GAUGE_SWEEP_ANGLE * animatedFractionState.value)
                .coerceIn(0f, GAUGE_SWEEP_ANGLE)
            if (sweep > 0.5f) {
                val ampFactor = waveAmplitudeFactorState.value
                val phase = wavePhaseState?.value ?: 0f

                if (ampFactor > 0.02f && sweep > 4f) {
                    wavePath.reset()
                    val stepCount = (sweep / WAVE_SEGMENT_STEP_DEG).toInt().coerceAtLeast(2)
                    val endDeg = sweep
                    // Taper the wave smoothly in across the arc and peak gently toward the leading end.
                    for (i in 0..stepCount) {
                        val t = i.toFloat() / stepCount.toFloat()
                        val relDeg = t * endDeg
                        val angleRad = (GAUGE_START_ANGLE + relDeg) * DEG_TO_RAD
                        // Subtle envelope: steady flat body with a gentle wave along the leading half.
                        val envelope = ((t - 0.35f) / 0.65f).coerceIn(0f, 1f)
                        val waveOffset = sin(t * WAVE_FREQUENCY - phase) *
                            maxWaveAmplitudePx * ampFactor * envelope
                        val r = baseRadius + waveOffset
                        val x = centerX + r * cos(angleRad)
                        val y = centerY + r * sin(angleRad)
                        if (i == 0) {
                            wavePath.moveTo(x, y)
                        } else {
                            wavePath.lineTo(x, y)
                        }
                    }
                    drawPath(
                        path = wavePath,
                        color = progressColor,
                        style = strokeStyle,
                    )
                } else {
                    drawArc(
                        color = progressColor,
                        startAngle = GAUGE_START_ANGLE,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = trackStrokeStyle,
                    )
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stageCaption,
                style = MaterialTheme.typography.labelLargeEmphasized,
                color = stageLabelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("gauge_stage_label"),
            )

            Spacer(modifier = Modifier.height(6.dp))

            val primaryUnit = if (stage == TestStage.PING && livePingMs != null) {
                stringResource(R.string.unit_ms)
            } else {
                unitLabel
            }

            Text(
                text = displaySpeed,
                style = GaugeValueTextStyle,
                color = valueTextColor,
                maxLines = 1,
                modifier = Modifier.testTag("gauge_value_text"),
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = primaryUnit,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )

            if (isCompletedToggleable) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (completedMetric == GaugeDisplayMetric.DOWNLOAD) {
                        stringResource(R.string.gauge_tap_for_upload)
                    } else {
                        stringResource(R.string.gauge_tap_for_download)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    modifier = Modifier.testTag("gauge_toggle_hint"),
                )
            }
        }
    }
}
