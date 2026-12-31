package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.data.settings.ContrastLevel
import com.example.data.settings.SpeedUnit
import com.example.data.settings.ThemeMode
import com.example.data.settings.UserSettings
import com.example.ui.components.ExpressiveSegmentedControl
import com.example.ui.components.ExpressiveSwitch
import com.example.ui.components.TabScreenHeader
import com.example.ui.components.TabScreenHeaderDefaults
import com.example.ui.theme.ExpressiveShapeTokens
import com.example.ui.theme.LocalAnimationsEnabled
import com.example.ui.theme.expressiveGroupedTileShape
import com.example.viewmodel.UpdateUiState

@Composable
fun SettingsScreen(
    settings: UserSettings,
    onThemeModeChange: (ThemeMode) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onContrastLevelChange: (ContrastLevel) -> Unit = {},
    onSpeedUnitChange: (SpeedUnit) -> Unit,
    onLiteModeChange: (Boolean) -> Unit,
    onHapticFeedbackChange: (Boolean) -> Unit,
    onMobileDataWarningChange: (Boolean) -> Unit,
    onIncludeCommunityServersChange: (Boolean) -> Unit = {},
    onAutoCheckUpdatesChange: (Boolean) -> Unit = {},
    updateUiState: UpdateUiState = UpdateUiState.Idle,
    onCheckUpdatesClick: () -> Unit = {},
    hasCrashReport: Boolean = false,
    onOpenCrashReport: () -> Unit = {},
    onRefreshCrashReport: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        onRefreshCrashReport()
    }

    val supportsDynamicColor = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val githubRepo = BuildConfig.GITHUB_REPO.trim()
    val hasGithubRepo = githubRepo.isNotEmpty()

    var showThemeDialog by remember { mutableStateOf(false) }
    var showUnitsDialog by remember { mutableStateOf(false) }
    var privacyExpanded by remember { mutableStateOf(false) }
    var licensesExpanded by remember { mutableStateOf(false) }

    val openUrl: (String) -> Unit = { url ->
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }

    if (showThemeDialog) {
        RadioChoiceDialog(
            title = stringResource(R.string.settings_theme_dialog_title),
            options = listOf(
                ThemeMode.SYSTEM to stringResource(R.string.settings_theme_system),
                ThemeMode.LIGHT to stringResource(R.string.settings_theme_light),
                ThemeMode.DARK to stringResource(R.string.settings_theme_dark),
            ),
            selected = settings.themeMode,
            onSelect = { mode ->
                onThemeModeChange(mode)
                showThemeDialog = false
            },
            onDismiss = { showThemeDialog = false },
            tagPrefix = "theme_option",
        )
    }

    if (showUnitsDialog) {
        RadioChoiceDialog(
            title = stringResource(R.string.settings_units_dialog_title),
            options = listOf(
                SpeedUnit.MBPS to stringResource(R.string.unit_mbps),
                SpeedUnit.MB_PER_SEC to stringResource(R.string.unit_mb_per_sec),
            ),
            selected = settings.speedUnit,
            onSelect = { unit ->
                onSpeedUnitChange(unit)
                showUnitsDialog = false
            },
            onDismiss = { showUnitsDialog = false },
            tagPrefix = "unit_option",
        )
    }

    val themeSummary = when (settings.themeMode) {
        ThemeMode.SYSTEM -> stringResource(R.string.settings_theme_system)
        ThemeMode.LIGHT -> stringResource(R.string.settings_theme_light)
        ThemeMode.DARK -> stringResource(R.string.settings_theme_dark)
    }

    val contrastSummary = when (settings.contrastLevel) {
        ContrastLevel.DEFAULT -> stringResource(R.string.settings_contrast_summary_default)
        ContrastLevel.MEDIUM -> stringResource(R.string.settings_contrast_summary_medium)
        ContrastLevel.HIGH -> stringResource(R.string.settings_contrast_summary_high)
    }

    val unitSummary = when (settings.speedUnit) {
        SpeedUnit.MBPS -> stringResource(R.string.unit_mbps)
        SpeedUnit.MB_PER_SEC -> stringResource(R.string.unit_mb_per_sec)
    }

    val aboutTileCount = if (hasGithubRepo) 4 else 3

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("settings_screen"),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
        ) {
            TabScreenHeader(
                title = stringResource(R.string.settings_title),
                titleTestTag = "settings_screen_title",
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(
                    start = ExpressiveShapeTokens.ScreenHorizontalPadding,
                    end = ExpressiveShapeTokens.ScreenHorizontalPadding,
                    top = TabScreenHeaderDefaults.ContentTopGap,
                    bottom = 24.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(ExpressiveShapeTokens.SectionSpacing),
            ) {
                item(key = "section_appearance") {
                    SettingsSection(title = stringResource(R.string.settings_appearance_section)) {
                        ContrastTile(
                            summary = contrastSummary,
                            selected = settings.contrastLevel,
                            onSelect = onContrastLevelChange,
                            hapticEnabled = settings.hapticFeedback,
                            shape = expressiveGroupedTileShape(index = 0, count = 3),
                        )

                        SettingsChoiceTile(
                            title = stringResource(R.string.settings_theme_label),
                            summary = themeSummary,
                            index = 1,
                            count = 3,
                            onClick = { showThemeDialog = true },
                            testTag = "settings_theme_row",
                        )

                        SettingsSwitchTile(
                            title = stringResource(R.string.settings_dynamic_color_title),
                            summary = if (supportsDynamicColor) {
                                stringResource(R.string.settings_dynamic_color_summary)
                            } else {
                                stringResource(R.string.settings_dynamic_color_unsupported)
                            },
                            checked = supportsDynamicColor && settings.dynamicColor,
                            enabled = supportsDynamicColor,
                            hapticEnabled = settings.hapticFeedback,
                            highlightWhenChecked = true,
                            index = 2,
                            count = 3,
                            onCheckedChange = onDynamicColorChange,
                            testTag = "switch_dynamic_color",
                        )
                    }
                }

                item(key = "section_test") {
                    SettingsSection(title = stringResource(R.string.settings_test_section)) {
                        SettingsChoiceTile(
                            title = stringResource(R.string.settings_units_label),
                            summary = unitSummary,
                            index = 0,
                            count = 4,
                            onClick = { showUnitsDialog = true },
                            testTag = "settings_units_row",
                        )

                        SettingsSwitchTile(
                            title = stringResource(R.string.settings_lite_mode_title),
                            summary = stringResource(R.string.settings_lite_mode_subtitle),
                            checked = settings.liteMode,
                            enabled = true,
                            hapticEnabled = settings.hapticFeedback,
                            index = 1,
                            count = 4,
                            onCheckedChange = onLiteModeChange,
                            testTag = "switch_lite_mode",
                        )

                        SettingsSwitchTile(
                            title = stringResource(R.string.settings_haptics_title),
                            summary = stringResource(R.string.settings_haptics_subtitle),
                            checked = settings.hapticFeedback,
                            enabled = true,
                            hapticEnabled = settings.hapticFeedback,
                            index = 2,
                            count = 4,
                            onCheckedChange = onHapticFeedbackChange,
                            testTag = "switch_haptic_feedback",
                        )

                        SettingsSwitchTile(
                            title = stringResource(R.string.settings_community_servers_title),
                            summary = stringResource(R.string.settings_community_servers_subtitle),
                            checked = settings.includeCommunityServers,
                            enabled = true,
                            hapticEnabled = settings.hapticFeedback,
                            index = 3,
                            count = 4,
                            onCheckedChange = onIncludeCommunityServersChange,
                            testTag = "switch_include_community_servers",
                        )
                    }
                }

                item(key = "section_data") {
                    SettingsSection(title = stringResource(R.string.settings_data_section)) {
                        SettingsSwitchTile(
                            title = stringResource(R.string.settings_mobile_warning_title),
                            summary = stringResource(R.string.settings_mobile_warning_subtitle),
                            checked = settings.mobileDataWarning,
                            enabled = true,
                            hapticEnabled = settings.hapticFeedback,
                            index = 0,
                            count = 1,
                            onCheckedChange = onMobileDataWarningChange,
                            testTag = "switch_mobile_data_warning",
                        )
                    }
                }

                if (hasGithubRepo) {
                    item(key = "section_updates") {
                        SettingsSection(title = stringResource(R.string.settings_updates_section)) {
                            UpdateCheckTile(
                                updateUiState = updateUiState,
                                index = 0,
                                count = 2,
                                onCheckClick = onCheckUpdatesClick,
                                onUpdateClick = { url -> openUrl(url) },
                            )

                            SettingsSwitchTile(
                                title = stringResource(R.string.settings_auto_updates_title),
                                summary = stringResource(R.string.settings_auto_updates_subtitle),
                                checked = settings.autoCheckUpdates,
                                enabled = true,
                                hapticEnabled = settings.hapticFeedback,
                                highlightWhenChecked = true,
                                index = 1,
                                count = 2,
                                onCheckedChange = onAutoCheckUpdatesChange,
                                testTag = "switch_auto_check_updates",
                            )
                        }
                    }
                }

                item(key = "section_privacy") {
                    SettingsSection(title = stringResource(R.string.settings_privacy_section)) {
                        ExpandableInfoTile(
                            title = stringResource(R.string.settings_privacy_title),
                            summary = stringResource(R.string.settings_privacy_summary),
                            body = stringResource(R.string.settings_privacy_body),
                            bodyTextStyle = MaterialTheme.typography.bodyMedium,
                            expanded = privacyExpanded,
                            hapticEnabled = settings.hapticFeedback,
                            onToggle = { privacyExpanded = !privacyExpanded },
                            index = 0,
                            count = 1,
                            testTag = "settings_privacy_tile",
                        )
                    }
                }

                if (hasCrashReport) {
                    item(key = "section_diagnostics") {
                        SettingsSection(title = stringResource(R.string.settings_diagnostics_section)) {
                            SettingsChoiceTile(
                                title = stringResource(R.string.settings_last_crash_report_title),
                                summary = stringResource(R.string.settings_last_crash_report_summary),
                                index = 0,
                                count = 1,
                                onClick = onOpenCrashReport,
                                showChevron = true,
                                testTag = "settings_last_crash_report_row",
                            )
                        }
                    }
                }

                item(key = "section_about") {
                    SettingsSection(title = stringResource(R.string.settings_about_section)) {
                        SettingsChoiceTile(
                            title = stringResource(R.string.settings_about_version_title),
                            summary = BuildConfig.VERSION_NAME,
                            index = 0,
                            count = aboutTileCount,
                            onClick = null,
                            testTag = "settings_about_version",
                        )

                        SettingsChoiceTile(
                            title = stringResource(R.string.settings_about_build_date_title),
                            summary = BuildConfig.BUILD_DATE,
                            index = 1,
                            count = aboutTileCount,
                            onClick = null,
                            testTag = "settings_about_build_date",
                        )

                        ExpandableInfoTile(
                            title = stringResource(R.string.settings_about_licenses_title),
                            summary = stringResource(R.string.settings_about_licenses_summary),
                            body = stringResource(R.string.settings_about_licenses_body),
                            bodyTextStyle = MaterialTheme.typography.bodySmall,
                            expanded = licensesExpanded,
                            hapticEnabled = settings.hapticFeedback,
                            onToggle = { licensesExpanded = !licensesExpanded },
                            index = 2,
                            count = aboutTileCount,
                            testTag = "settings_about_licenses",
                        )

                        if (hasGithubRepo) {
                            SettingsChoiceTile(
                                title = stringResource(R.string.settings_about_source_title),
                                summary = "github.com/$githubRepo",
                                index = 3,
                                count = aboutTileCount,
                                onClick = { openUrl("https://github.com/$githubRepo") },
                                showChevron = true,
                                testTag = "settings_about_source",
                            )
                        }
                    }
                }

                item(key = "brand_footer") {
                    Text(
                        text = stringResource(R.string.settings_footer_brand),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, bottom = 12.dp)
                            .testTag("settings_brand_footer"),
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 16.dp, bottom = 10.dp),
        )
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(ExpressiveShapeTokens.GroupedGap),
        ) {
            content()
        }
    }
}

@Composable
private fun ContrastTile(
    summary: String,
    selected: ContrastLevel,
    onSelect: (ContrastLevel) -> Unit,
    hapticEnabled: Boolean,
    shape: Shape,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("settings_contrast_tile"),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_contrast_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))
            ExpressiveSegmentedControl(
                options = listOf(
                    ContrastLevel.DEFAULT to stringResource(R.string.settings_contrast_default),
                    ContrastLevel.MEDIUM to stringResource(R.string.settings_contrast_medium),
                    ContrastLevel.HIGH to stringResource(R.string.settings_contrast_high),
                ),
                selected = selected,
                onSelect = onSelect,
                hapticEnabled = hapticEnabled,
                tagPrefix = "contrast_option",
            )
        }
    }
}

@Composable
private fun rememberAnimatedGroupedTileShape(
    index: Int,
    count: Int,
    pressed: Boolean,
    expanded: Boolean = false,
): Shape {
    val animationsEnabled = LocalAnimationsEnabled.current
    val spatialDpSpec = MaterialTheme.motionScheme.fastSpatialSpec<Dp>()
    val spec = if (animationsEnabled) spatialDpSpec else snap()

    val isTop = index == 0 || count <= 1
    val isBottom = index == count - 1 || count <= 1

    val baseTop = if (isTop) ExpressiveShapeTokens.GroupedOuterCorner else ExpressiveShapeTokens.GroupedInnerCorner
    val baseBottom = if (isBottom) ExpressiveShapeTokens.GroupedOuterCorner else ExpressiveShapeTokens.GroupedInnerCorner

    val targetTop = when {
        pressed && isTop -> ExpressiveShapeTokens.ActionPressedCorner
        pressed -> 14.dp
        expanded -> ExpressiveShapeTokens.SelectedOptionCorner
        else -> baseTop
    }
    val targetBottom = when {
        pressed && isBottom -> ExpressiveShapeTokens.ActionPressedCorner
        pressed -> 14.dp
        expanded -> ExpressiveShapeTokens.SelectedOptionCorner
        else -> baseBottom
    }

    val topRadius by animateDpAsState(
        targetValue = targetTop,
        animationSpec = spec,
        label = "settingsTileTopCorner",
    )
    val bottomRadius by animateDpAsState(
        targetValue = targetBottom,
        animationSpec = spec,
        label = "settingsTileBottomCorner",
    )
    return RoundedCornerShape(
        topStart = topRadius,
        topEnd = topRadius,
        bottomStart = bottomRadius,
        bottomEnd = bottomRadius,
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun UpdateCheckTile(
    updateUiState: UpdateUiState,
    index: Int,
    count: Int,
    onCheckClick: () -> Unit,
    onUpdateClick: (String) -> Unit,
) {
    val animationsEnabled = LocalAnimationsEnabled.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val shape = rememberAnimatedGroupedTileShape(
        index = index,
        count = count,
        pressed = isPressed,
    )

    val summary = when (updateUiState) {
        UpdateUiState.Idle -> null
        UpdateUiState.Checking -> stringResource(R.string.settings_check_updates_checking)
        UpdateUiState.UpToDate -> stringResource(R.string.settings_check_updates_up_to_date)
        is UpdateUiState.Available -> stringResource(
            R.string.settings_check_updates_available,
            updateUiState.release.versionName,
        )
        UpdateUiState.Error -> stringResource(R.string.settings_check_updates_error)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(
                enabled = updateUiState !is UpdateUiState.Checking,
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                role = Role.Button,
                onClick = onCheckClick,
            )
            .testTag("settings_check_updates_row"),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.settings_check_updates_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (summary != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            when (updateUiState) {
                UpdateUiState.Checking -> {
                    Spacer(modifier = Modifier.width(12.dp))
                    if (animationsEnabled) {
                        LoadingIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    } else {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                is UpdateUiState.Available -> {
                    Spacer(modifier = Modifier.width(8.dp))
                    TextButton(
                        onClick = { onUpdateClick(updateUiState.release.apkDownloadUrl) },
                        shapes = ButtonDefaults.shapes(
                            shape = RoundedCornerShape(50),
                            pressedShape = RoundedCornerShape(ExpressiveShapeTokens.ActionPressedCorner),
                        ),
                        modifier = Modifier.testTag("settings_update_download_button"),
                    ) {
                        Text(
                            text = stringResource(R.string.settings_check_updates_action),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
                else -> Unit
            }
        }
    }
}

@Composable
private fun ExpandableInfoTile(
    title: String,
    summary: String,
    body: String,
    bodyTextStyle: androidx.compose.ui.text.TextStyle,
    expanded: Boolean,
    hapticEnabled: Boolean,
    onToggle: () -> Unit,
    index: Int,
    count: Int,
    testTag: String,
) {
    val animationsEnabled = LocalAnimationsEnabled.current
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val shape = rememberAnimatedGroupedTileShape(
        index = index,
        count = count,
        pressed = isPressed,
        expanded = expanded,
    )

    val spatialInt = MaterialTheme.motionScheme.defaultSpatialSpec<androidx.compose.ui.unit.IntSize>()
    val spatialFloat = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    val effectsFloat = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = if (animationsEnabled) spatialFloat else snap(),
        label = "dropdownChevronRotation",
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                role = Role.Button,
                onClick = {
                    if (hapticEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onToggle()
                },
            )
            .testTag(testTag),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 36.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.rotate(chevronRotation),
                )
            }
            AnimatedVisibility(
                visible = expanded,
                enter = if (animationsEnabled) {
                    fadeIn(effectsFloat) + expandVertically(spatialInt)
                } else {
                    fadeIn(snap())
                },
                exit = if (animationsEnabled) {
                    fadeOut(effectsFloat) + shrinkVertically(spatialInt)
                } else {
                    fadeOut(snap())
                },
            ) {
                Text(
                    text = body,
                    style = bodyTextStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 12.dp),
                )
            }
        }
    }
}

@Composable
private fun SettingsChoiceTile(
    title: String,
    summary: String,
    index: Int,
    count: Int,
    onClick: (() -> Unit)?,
    showChevron: Boolean = false,
    testTag: String,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val shape = rememberAnimatedGroupedTileShape(
        index = index,
        count = count,
        pressed = onClick != null && isPressed,
    )
    val clickableModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = androidx.compose.material3.ripple(),
            role = Role.Button,
            onClick = onClick,
        )
    } else {
        Modifier
    }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .then(clickableModifier)
            .testTag(testTag),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (showChevron) {
                Spacer(modifier = Modifier.width(12.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun SettingsSwitchTile(
    title: String,
    summary: String,
    checked: Boolean,
    enabled: Boolean,
    index: Int,
    count: Int,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
    hapticEnabled: Boolean = true,
    highlightWhenChecked: Boolean = false,
) {
    val animationsEnabled = LocalAnimationsEnabled.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val shape = rememberAnimatedGroupedTileShape(
        index = index,
        count = count,
        pressed = enabled && isPressed,
    )
    val effectsColor = MaterialTheme.motionScheme.defaultEffectsSpec<Color>()
    val contentAlpha = if (enabled) 1f else 0.52f
    val targetContainer = if (highlightWhenChecked && checked && enabled) {
        lerp(MaterialTheme.colorScheme.surfaceContainer, MaterialTheme.colorScheme.primaryContainer, 0.30f)
    } else {
        MaterialTheme.colorScheme.surfaceContainer
    }
    val containerColor by animateColorAsState(
        targetValue = targetContainer,
        animationSpec = if (animationsEnabled) effectsColor else snap(),
        label = "switchTileContainer",
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                role = Role.Switch,
                onClick = { onCheckedChange(!checked) },
            ),
        shape = shape,
        color = containerColor,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 68.dp)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .alpha(contentAlpha),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            ExpressiveSwitch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                enabled = enabled,
                hapticEnabled = hapticEnabled,
                interactionSource = interactionSource,
                modifier = Modifier.testTag(testTag),
            )
        }
    }
}

@Composable
private fun <T> RadioChoiceDialog(
    title: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
    tagPrefix: String,
) {
    val animationsEnabled = LocalAnimationsEnabled.current
    val spatialSpec = if (animationsEnabled) {
        MaterialTheme.motionScheme.fastSpatialSpec<Dp>()
    } else {
        snap()
    }
    val effectsSpec = if (animationsEnabled) {
        MaterialTheme.motionScheme.defaultEffectsSpec<Color>()
    } else {
        snap()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(ExpressiveShapeTokens.GroupedOuterCorner),
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                options.forEach { (value, label) ->
                    val isSelected = value == selected
                    val cornerRadius by animateDpAsState(
                        targetValue = if (isSelected) {
                            ExpressiveShapeTokens.SelectedOptionCorner
                        } else {
                            ExpressiveShapeTokens.UnselectedOptionCorner
                        },
                        animationSpec = spatialSpec,
                        label = "radio_option_corner",
                    )
                    val containerColor by animateColorAsState(
                        targetValue = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            Color.Transparent
                        },
                        animationSpec = effectsSpec,
                        label = "radio_option_container",
                    )
                    val optionShape = RoundedCornerShape(cornerRadius)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(optionShape)
                            .clickable(
                                role = Role.RadioButton,
                                onClick = { onSelect(value) },
                            )
                            .testTag("${tagPrefix}_${value.toString().lowercase()}"),
                        shape = optionShape,
                        color = containerColor,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = null,
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                shapes = ButtonDefaults.shapes(
                    shape = RoundedCornerShape(50),
                    pressedShape = RoundedCornerShape(ExpressiveShapeTokens.ActionPressedCorner),
                ),
            ) {
                Text(
                    text = stringResource(R.string.action_cancel),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        },
    )
}
