/*
 * SPDX-FileCopyrightText: 2026 Fakhri Adi Saputra
 * SPDX-License-Identifier: Apache-2.0
 */

package org.zeroone.customizations.compose.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.Gradient
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SmartButton
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.android.settings.R
import org.zeroone.customizations.compose.components.BlurPreviewCard
import org.zeroone.customizations.compose.components.HeroOverviewCard
import org.zeroone.customizations.compose.components.MetricTile
import org.zeroone.customizations.compose.components.NavRow
import org.zeroone.customizations.compose.components.QuickToggleTile
import org.zeroone.customizations.compose.components.SettingsCard
import org.zeroone.customizations.compose.components.StatusChip
import org.zeroone.customizations.compose.data.ZeroOneSearchIndex
import org.zeroone.customizations.compose.data.ZeroOneTarget
import org.zeroone.customizations.compose.data.isAvailable
import org.zeroone.customizations.compose.data.launchZeroOneTarget
import org.zeroone.customizations.compose.data.rememberZeroOneHubState

@Composable
fun ZeroOneHubScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val state = rememberZeroOneHubState()
    val scrollState = rememberScrollState()
    val nestedScrollInterop = rememberNestedScrollInteropConnection()
    var searchQuery by rememberSaveable { mutableStateOf("") }

    val openTarget: (ZeroOneTarget) -> Unit = remember(context) {
        { target -> launchZeroOneTarget(context, target) }
    }

    val statusBarAvailable = remember(context) { ZeroOneSearchIndex.TARGET_STATUS_BAR.isAvailable(context) }
    val lyricsAvailable = remember(context) { ZeroOneSearchIndex.TARGET_LYRICS.isAvailable(context) }
    val buttonsAvailable = remember(context) { ZeroOneSearchIndex.TARGET_BUTTONS.isAvailable(context) }

    BackHandler(enabled = searchQuery.isNotEmpty()) {
        searchQuery = ""
    }

    val qsStyleLabel = if (state.qsCcStyle != 0) {
        stringResource(zeroOneCcPresetTitleRes(state.qsCcStyle))
    } else {
        stringResource(
            if (state.qsPanelCircular) R.string.qs_panel_style_circular else R.string.qs_panel_style_card,
        )
    }
    val blurMetricValue = if (state.blursEnabled) {
        stringResource(R.string.blur_intensity_value, state.blurIntensity)
    } else {
        stringResource(R.string.df_hub_state_off)
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(nestedScrollInterop)
                .verticalScroll(scrollState)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            HubSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
            )

            if (searchQuery.isNotBlank()) {
                HubSearchResults(
                    query = searchQuery,
                    onOpen = openTarget,
                )
                return@Column
            }

            // 1. Bento Hero Overview Card
            HeroOverviewCard(
                title = stringResource(R.string.df_hub_title),
                subtitle = stringResource(R.string.df_hub_subtitle),
                icon = Icons.Rounded.AutoAwesome,
                trailingAction = {
                    StatusChip(
                        label = stringResource(R.string.monet_settings),
                        icon = Icons.Rounded.Palette,
                        onClick = { openTarget(ZeroOneSearchIndex.TARGET_MONET) },
                    )
                },
                metricsContent = {
                    MetricTile(
                        label = stringResource(R.string.df_hub_metric_theme),
                        value = state.monetStyleLabel,
                        icon = Icons.Rounded.Palette,
                        onClick = { openTarget(ZeroOneSearchIndex.TARGET_MONET) },
                    )
                    if (state.blurSupported) {
                        MetricTile(
                            label = stringResource(R.string.df_hub_metric_blur),
                            value = blurMetricValue,
                            icon = Icons.Rounded.BlurOn,
                            highlight = state.blursEnabled,
                            onClick = { openTarget(ZeroOneSearchIndex.TARGET_BLUR) },
                        )
                    }
                    MetricTile(
                        label = stringResource(R.string.df_hub_metric_qs),
                        value = qsStyleLabel,
                        icon = Icons.Rounded.DashboardCustomize,
                        onClick = { openTarget(ZeroOneSearchIndex.TARGET_QS) },
                    )
                },
                chipsContent = {
                    StatusChip(
                        label = stringResource(R.string.df_hub_chip_onyx),
                        icon = Icons.Rounded.Widgets,
                    )
                    StatusChip(
                        label = stringResource(R.string.df_hub_chip_rom),
                        icon = Icons.Rounded.Tune,
                    )
                },
            )

            // 2. Quick Controls (2x2 Bento Grid)
            Text(
                text = stringResource(R.string.df_hub_quick_controls),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(start = 4.dp, top = 2.dp),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                QuickToggleTile(
                    title = stringResource(R.string.dark_ui_mode),
                    subtitle = stringResource(
                        if (state.powerSaveMode) R.string.dark_mode_summary_powersave
                        else R.string.dark_mode_summary_default,
                    ),
                    checked = state.darkMode,
                    enabled = !state.powerSaveMode,
                    onCheckedChange = state::updateDarkMode,
                    icon = Icons.Rounded.DarkMode,
                    modifier = Modifier.weight(1f),
                )
                if (state.blurSupported) {
                    QuickToggleTile(
                        title = stringResource(R.string.df_hub_quick_blur_title),
                        subtitle = if (state.blursEnabled) {
                            stringResource(R.string.df_hub_quick_blur_summary_on, state.blurIntensity)
                        } else {
                            stringResource(R.string.df_hub_quick_blur_summary_off)
                        },
                        checked = state.blursEnabled,
                        onCheckedChange = state::updateBlursEnabled,
                        icon = Icons.Rounded.BlurOn,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    QuickToggleTile(
                        title = stringResource(R.string.df_hub_quick_edge_light_title),
                        subtitle = stringResource(R.string.df_hub_quick_edge_light_summary),
                        checked = state.edgeLightEnabled,
                        onCheckedChange = state::updateEdgeLightEnabled,
                        icon = Icons.Rounded.AutoAwesome,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            if (state.blurSupported) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuickToggleTile(
                        title = stringResource(R.string.df_hub_quick_headsup_blur_title),
                        subtitle = stringResource(
                            if (state.blursEnabled) R.string.df_hub_quick_headsup_blur_summary
                            else R.string.df_hub_quick_headsup_blur_locked,
                        ),
                        checked = state.headsUpBlur && state.blursEnabled,
                        enabled = state.blursEnabled,
                        onCheckedChange = state::updateHeadsUpBlur,
                        icon = Icons.Rounded.NotificationsActive,
                        modifier = Modifier.weight(1f),
                    )
                    QuickToggleTile(
                        title = stringResource(R.string.df_hub_quick_edge_light_title),
                        subtitle = stringResource(R.string.df_hub_quick_edge_light_summary),
                        checked = state.edgeLightEnabled,
                        onCheckedChange = state::updateEdgeLightEnabled,
                        icon = Icons.Rounded.AutoAwesome,
                        modifier = Modifier.weight(1f),
                    )
                }

                // 3. Live Window Blur Preview Card
                BlurPreviewCard(
                    blursEnabled = state.blursEnabled,
                    blurIntensity = state.blurIntensity,
                    onClick = { openTarget(ZeroOneSearchIndex.TARGET_BLUR) },
                )
            }

            // 4. Bento Category Sections — every existing DerpFest setting stays reachable.
            SettingsCard(
                title = stringResource(R.string.df_hub_section_appearance),
                icon = Icons.Rounded.Palette,
            ) {
                NavRow(
                    title = stringResource(R.string.monet_settings),
                    summary = stringResource(R.string.monet_settings_title),
                    icon = Icons.Rounded.Palette,
                    badgeText = state.monetStyleLabel,
                    onClick = { openTarget(ZeroOneSearchIndex.TARGET_MONET) },
                )
                NavRow(
                    title = stringResource(R.string.fonts_title),
                    summary = stringResource(R.string.fonts_summary),
                    icon = Icons.Rounded.FontDownload,
                    badgeText = state.activeFontName,
                    onClick = { openTarget(ZeroOneSearchIndex.TARGET_FONTS) },
                )
                NavRow(
                    title = stringResource(R.string.gradients_title),
                    summary = stringResource(R.string.gradients_summary),
                    icon = Icons.Rounded.Gradient,
                    onClick = { openTarget(ZeroOneSearchIndex.TARGET_GRADIENTS) },
                )
                NavRow(
                    title = stringResource(R.string.df_anim_title),
                    summary = stringResource(R.string.df_anim_summary),
                    icon = Icons.Rounded.Animation,
                    badgeText = state.animationPresetLabel,
                    onClick = { openTarget(ZeroOneSearchIndex.TARGET_ANIMATIONS) },
                )
                NavRow(
                    title = stringResource(R.string.zeroone_bootanim_title),
                    summary = stringResource(R.string.zeroone_bootanim_summary),
                    icon = Icons.Rounded.RestartAlt,
                    badgeText = state.bootAnimationLabel,
                    onClick = { openTarget(ZeroOneSearchIndex.TARGET_BOOT_ANIMATION) },
                )
            }

            SettingsCard(
                title = stringResource(R.string.df_hub_section_system_ui),
                icon = Icons.Rounded.DashboardCustomize,
            ) {
                if (statusBarAvailable) {
                    NavRow(
                        title = stringResource(R.string.statusbar_title),
                        summary = stringResource(R.string.statusbar_summary),
                        icon = Icons.Rounded.ViewAgenda,
                        onClick = { openTarget(ZeroOneSearchIndex.TARGET_STATUS_BAR) },
                    )
                }
                NavRow(
                    title = stringResource(R.string.qs_title),
                    summary = stringResource(R.string.qs_summary),
                    icon = Icons.Rounded.DashboardCustomize,
                    badgeText = qsStyleLabel,
                    onClick = { openTarget(ZeroOneSearchIndex.TARGET_QS) },
                )
                NavRow(
                    title = stringResource(R.string.live_status_title),
                    summary = stringResource(
                        if (state.hasCenteredCutout) R.string.live_status_summary
                        else R.string.live_status_summary_no_cutout,
                    ),
                    icon = Icons.Rounded.RadioButtonChecked,
                    badgeText = if (state.dynamicBarEnabled) {
                        stringResource(R.string.df_hub_state_on)
                    } else null,
                    onClick = { openTarget(ZeroOneSearchIndex.TARGET_LIVE_STATUS) },
                )
                if (lyricsAvailable) {
                    NavRow(
                        title = stringResource(R.string.lyrics_title),
                        summary = stringResource(R.string.lyrics_summary),
                        icon = Icons.Rounded.MusicNote,
                        onClick = { openTarget(ZeroOneSearchIndex.TARGET_LYRICS) },
                    )
                }
            }

            SettingsCard(
                title = stringResource(R.string.df_hub_section_alerts_input),
                icon = Icons.Rounded.Notifications,
            ) {
                NavRow(
                    title = stringResource(R.string.notifications_title),
                    summary = stringResource(R.string.notifications_summary),
                    icon = Icons.Rounded.Notifications,
                    badgeText = if (state.edgeLightEnabled) {
                        stringResource(R.string.edge_light_title)
                    } else null,
                    onClick = { openTarget(ZeroOneSearchIndex.TARGET_NOTIFICATIONS) },
                )
                NavRow(
                    title = stringResource(R.string.lockscreen_title),
                    summary = stringResource(R.string.lockscreen_summary),
                    icon = Icons.Rounded.Lock,
                    onClick = { openTarget(ZeroOneSearchIndex.TARGET_LOCKSCREEN) },
                )
                if (buttonsAvailable) {
                    NavRow(
                        title = stringResource(R.string.buttons_title),
                        summary = stringResource(R.string.buttons_summary),
                        icon = Icons.Rounded.SmartButton,
                        onClick = { openTarget(ZeroOneSearchIndex.TARGET_BUTTONS) },
                    )
                }
            }

            SettingsCard(
                title = stringResource(R.string.df_hub_section_system),
                icon = Icons.Rounded.Shield,
            ) {
                NavRow(
                    title = stringResource(R.string.spoofing_title),
                    summary = stringResource(R.string.spoofing_summary),
                    icon = Icons.Rounded.Shield,
                    onClick = { openTarget(ZeroOneSearchIndex.TARGET_SPOOFING) },
                )
                NavRow(
                    title = stringResource(R.string.obscura_title),
                    summary = stringResource(R.string.obscura_summary),
                    icon = Icons.Rounded.VisibilityOff,
                    onClick = { openTarget(ZeroOneSearchIndex.TARGET_OBSCURA) },
                )
                NavRow(
                    title = stringResource(R.string.misc_title),
                    summary = stringResource(R.string.misc_summary),
                    icon = Icons.Rounded.Tune,
                    onClick = { openTarget(ZeroOneSearchIndex.TARGET_MISC) },
                )
                NavRow(
                    title = stringResource(R.string.about_title),
                    summary = stringResource(R.string.about_summary),
                    icon = Icons.Rounded.Info,
                    onClick = { openTarget(ZeroOneSearchIndex.TARGET_ABOUT) },
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
private fun HubSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focus = LocalFocusManager.current
    val colors = MaterialTheme.colorScheme
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        placeholder = {
            Text(
                text = stringResource(R.string.df_hub_search_hint),
                color = colors.onSurfaceVariant,
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = colors.primary,
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.df_hub_search_clear),
                        tint = colors.onSurfaceVariant,
                    )
                }
            }
        },
        shape = RoundedCornerShape(28.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = colors.surfaceBright,
            unfocusedContainerColor = colors.surfaceBright,
            focusedBorderColor = colors.primary,
            unfocusedBorderColor = colors.outlineVariant.copy(alpha = 0.5f),
            cursorColor = colors.primary,
        ),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() }),
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
private fun HubSearchResults(
    query: String,
    onOpen: (ZeroOneTarget) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val focus = LocalFocusManager.current
    val index = remember(context) { ZeroOneSearchIndex.build(context) }
    val results = remember(index, query) { ZeroOneSearchIndex.search(index, query) }

    if (results.isEmpty()) {
        Text(
            text = stringResource(R.string.df_hub_search_no_match, query.trim()),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 16.dp),
        )
        return
    }

    SettingsCard(
        title = pluralStringResource(R.plurals.df_hub_search_results, results.size, results.size),
        icon = Icons.Rounded.Search,
        modifier = modifier,
    ) {
        results.forEach { entry ->
            NavRow(
                title = entry.title,
                summary = "${entry.categoryName} \u203A ${entry.section}",
                icon = entry.icon,
                onClick = {
                    focus.clearFocus()
                    onOpen(entry.target)
                },
            )
        }
    }
}
