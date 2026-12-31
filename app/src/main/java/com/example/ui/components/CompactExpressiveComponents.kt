package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ExpressiveShapeTokens
import com.example.ui.theme.LocalAnimationsEnabled

/**
 * Equal-width connected segmented button group matching the Compact Expressive screenshots.
 * - Selected segment morphs into a filled pill with an 18dp checkmark icon.
 * - Unselected segments sit in surfaceContainerHigh with outer rounded corners and 4dp inner corners.
 * - Supports 200% font scaling cleanly by wrapping text rather than truncating.
 * - Guarantees 48dp minimum interactive touch targets without inflating the 40dp visual bar.
 */
@Composable
fun <T> ExpressiveSegmentedControl(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    hapticEnabled: Boolean = true,
    tagPrefix: String = "segment",
) {
    val animationsEnabled = LocalAnimationsEnabled.current
    val haptic = LocalHapticFeedback.current
    val spatialDpSpec = MaterialTheme.motionScheme.fastSpatialSpec<Dp>()
    val effectsColorSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Color>()
    val effectsFloatSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val spatialIntSpec = MaterialTheme.motionScheme.fastSpatialSpec<androidx.compose.ui.unit.IntSize>()

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        options.forEachIndexed { index, (value, label) ->
            val isSelected = value == selected
            val interactionSource = remember(value) { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()

            val targetStartCorner = when {
                isPressed -> 10.dp
                isSelected -> ExpressiveShapeTokens.SegmentOuterCorner
                index == 0 -> ExpressiveShapeTokens.SegmentOuterCorner
                else -> ExpressiveShapeTokens.SegmentInnerCorner
            }
            val targetEndCorner = when {
                isPressed -> 10.dp
                isSelected -> ExpressiveShapeTokens.SegmentOuterCorner
                index == options.lastIndex -> ExpressiveShapeTokens.SegmentOuterCorner
                else -> ExpressiveShapeTokens.SegmentInnerCorner
            }

            val startCorner by animateDpAsState(
                targetValue = targetStartCorner,
                animationSpec = if (animationsEnabled) spatialDpSpec else snap(),
                label = "segmentStartCorner",
            )
            val endCorner by animateDpAsState(
                targetValue = targetEndCorner,
                animationSpec = if (animationsEnabled) spatialDpSpec else snap(),
                label = "segmentEndCorner",
            )
            val containerColor by animateColorAsState(
                targetValue = if (isSelected) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                },
                animationSpec = if (animationsEnabled) effectsColorSpec else snap(),
                label = "segmentContainer",
            )
            val contentColor by animateColorAsState(
                targetValue = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                animationSpec = if (animationsEnabled) effectsColorSpec else snap(),
                label = "segmentContent",
            )

            val shape = RoundedCornerShape(
                topStart = startCorner,
                bottomStart = startCorner,
                topEnd = endCorner,
                bottomEnd = endCorner,
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clip(shape)
                    .clickable(
                        enabled = enabled,
                        interactionSource = interactionSource,
                        indication = androidx.compose.material3.ripple(),
                        role = Role.RadioButton,
                        onClick = {
                            if (hapticEnabled && !isSelected) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onSelect(value)
                        },
                    )
                    .testTag("${tagPrefix}_${value.toString().lowercase()}"),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = shape,
                    color = containerColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = ExpressiveShapeTokens.SegmentHeight),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AnimatedVisibility(
                            visible = isSelected,
                            enter = if (animationsEnabled) {
                                fadeIn(effectsFloatSpec) + expandHorizontally(spatialIntSpec)
                            } else {
                                fadeIn(snap())
                            },
                            exit = if (animationsEnabled) {
                                fadeOut(effectsFloatSpec) + shrinkHorizontally(spatialIntSpec)
                            } else {
                                fadeOut(snap())
                            },
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = contentColor,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                        }
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = contentColor,
                            textAlign = TextAlign.Center,
                            softWrap = true,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Expressive Material 3 switch matching the screenshots: checkmark icon in thumb when ON,
 * close (X) icon in thumb when OFF, with subtle light haptic feedback.
 */
@Composable
fun ExpressiveSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    hapticEnabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
) {
    val haptic = LocalHapticFeedback.current
    Switch(
        checked = checked,
        onCheckedChange = { next ->
            if (hapticEnabled) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            onCheckedChange(next)
        },
        enabled = enabled,
        interactionSource = interactionSource,
        thumbContent = {
            Icon(
                imageVector = if (checked) Icons.Rounded.Check else Icons.Rounded.Close,
                contentDescription = null,
                modifier = Modifier.size(SwitchDefaults.IconSize),
            )
        },
        modifier = modifier,
    )
}

/**
 * Compact 32dp expressive chip with 16dp check icon when selected and spring-morphed press shape.
 */
@Composable
fun CompactExpressiveChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    hapticEnabled: Boolean = true,
) {
    val animationsEnabled = LocalAnimationsEnabled.current
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val spatialDpSpec = MaterialTheme.motionScheme.fastSpatialSpec<Dp>()
    val effectsColorSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Color>()

    val cornerRadius by animateDpAsState(
        targetValue = when {
            isPressed -> 8.dp
            selected -> 16.dp
            else -> 12.dp
        },
        animationSpec = if (animationsEnabled) spatialDpSpec else snap(),
        label = "chipCorner",
    )
    val containerColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        animationSpec = if (animationsEnabled) effectsColorSpec else snap(),
        label = "chipContainer",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        animationSpec = if (animationsEnabled) effectsColorSpec else snap(),
        label = "chipContent",
    )
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                role = Role.Checkbox,
                onClick = {
                    if (hapticEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onClick()
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = shape,
            color = containerColor,
            modifier = Modifier.heightIn(min = ExpressiveShapeTokens.ChipHeight),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = contentColor,
                    softWrap = true,
                )
            }
        }
    }
}
