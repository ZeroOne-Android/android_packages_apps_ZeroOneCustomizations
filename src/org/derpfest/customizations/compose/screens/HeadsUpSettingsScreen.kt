/*
 * SPDX-FileCopyrightText: 2026 Fakhri Adi Saputra
 * SPDX-License-Identifier: Apache-2.0
 */

package org.derpfest.customizations.compose.screens

import android.content.Context
import android.os.UserHandle
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.NotificationsPaused
import androidx.compose.material.icons.rounded.RoundedCorner
import androidx.compose.material.icons.rounded.Snooze
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.android.settings.R
import org.derpfest.customizations.compose.components.ChoiceDialogRow
import org.derpfest.customizations.compose.components.ChoiceItem
import org.derpfest.customizations.compose.components.NavRow
import org.derpfest.customizations.compose.components.SettingSlider
import org.derpfest.customizations.compose.components.SettingSwitch
import org.derpfest.customizations.compose.components.SettingsCard
import org.derpfest.customizations.compose.data.DerpFestTarget
import org.derpfest.customizations.compose.data.launchDerpFestTarget

private fun readSystemUiInt(context: Context, name: String, fallback: Int): Int {
    return runCatching {
        val res = context.packageManager.getResourcesForApplication("com.android.systemui")
        val id = res.getIdentifier("com.android.systemui:integer/$name", null, null)
        if (id != 0) res.getInteger(id) else fallback
    }.getOrDefault(fallback)
}

@Composable
fun HeadsUpSettingsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val cr = context.contentResolver
    val scrollState = rememberScrollState()
    val nestedScrollInterop = rememberNestedScrollInteropConnection()

    val defaultTimeout = remember(context) {
        readSystemUiInt(context, "heads_up_notification_decay", 5000)
    }
    val defaultSnooze = remember(context) {
        readSystemUiInt(context, "heads_up_default_snooze_length_ms", 0)
    }

    var enabled by remember {
        mutableStateOf(
            Settings.Global.getInt(cr, Settings.Global.HEADS_UP_NOTIFICATIONS_ENABLED, 1) != 0,
        )
    }
    var lessBoring by remember {
        mutableStateOf(
            Settings.System.getInt(cr, Settings.System.LESS_BORING_HEADS_UP, 0) != 0,
        )
    }
    var timeoutMs by remember {
        mutableIntStateOf(
            Settings.System.getInt(cr, Settings.System.HEADS_UP_TIMEOUT, defaultTimeout),
        )
    }
    var snoozeMs by remember {
        mutableIntStateOf(
            Settings.System.getInt(cr, Settings.System.HEADS_UP_NOTIFICATION_SNOOZE, defaultSnooze),
        )
    }
    var cornerRadiusDp by remember {
        mutableIntStateOf(
            Settings.System.getIntForUser(
                cr,
                Settings.System.HEADS_UP_CORNER_RADIUS,
                -1,
                UserHandle.USER_CURRENT,
            ),
        )
    }

    val timeoutEntries = stringArrayResource(R.array.heads_up_time_out_entries)
    val timeoutValues = stringArrayResource(R.array.heads_up_time_out_values)
    val timeoutChoices = remember(timeoutEntries, timeoutValues) {
        timeoutValues.mapIndexed { idx, raw ->
            ChoiceItem(
                value = raw.toIntOrNull() ?: defaultTimeout,
                title = timeoutEntries.getOrElse(idx) { raw },
                icon = Icons.Rounded.Timer,
            )
        }
    }

    val snoozeEntries = stringArrayResource(R.array.heads_up_snooze_entries)
    val snoozeValues = stringArrayResource(R.array.heads_up_snooze_values)
    val snoozeChoices = remember(snoozeEntries, snoozeValues) {
        snoozeValues.mapIndexed { idx, raw ->
            ChoiceItem(
                value = raw.toIntOrNull() ?: 0,
                title = snoozeEntries.getOrElse(idx) { raw },
                icon = Icons.Rounded.Snooze,
            )
        }
    }

    val timeoutSummary = stringResource(R.string.heads_up_time_out_summary, timeoutMs / 1000)
    val snoozeSummary = when (snoozeMs) {
        0 -> stringResource(R.string.heads_up_snooze_disabled_summary)
        60000 -> stringResource(R.string.heads_up_snooze_summary_one_minute)
        else -> stringResource(R.string.heads_up_snooze_summary, snoozeMs / 60 / 1000)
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
            // 1. Live Heads-Up Corner Preview
            HeadsUpCornerPreviewCard(cornerRadiusDp = cornerRadiusDp)

            // 2. Master toggle card
            SettingsCard(
                title = stringResource(R.string.heads_up_notifications_title),
                icon = Icons.Rounded.NotificationsActive,
            ) {
                SettingSwitch(
                    title = stringResource(R.string.heads_up_notifications_enable),
                    subtitle = stringResource(R.string.heads_up_notifications_summary),
                    checked = enabled,
                    icon = Icons.Rounded.NotificationsActive,
                    onCheckedChange = { value ->
                        enabled = value
                        Settings.Global.putInt(
                            cr,
                            Settings.Global.HEADS_UP_NOTIFICATIONS_ENABLED,
                            if (value) 1 else 0,
                        )
                    },
                )
            }

            // 3. Appearance (Corner Radius) Card
            SettingsCard(
                title = stringResource(R.string.df_headsup_section_appearance),
                icon = Icons.Rounded.RoundedCorner,
                trailing = if (cornerRadiusDp >= 0) {
                    {
                        TextButton(
                            onClick = {
                                cornerRadiusDp = -1
                                Settings.System.putIntForUser(
                                    cr,
                                    Settings.System.HEADS_UP_CORNER_RADIUS,
                                    -1,
                                    UserHandle.USER_CURRENT,
                                )
                            },
                        ) {
                            Text(stringResource(R.string.df_blur_reset))
                        }
                    }
                } else null,
            ) {
                val sliderValue = if (cornerRadiusDp < 0) 24 else cornerRadiusDp.coerceIn(0, 32)
                SettingSlider(
                    title = stringResource(R.string.df_headsup_corner_radius_title),
                    value = sliderValue,
                    min = 0,
                    max = 32,
                    step = 2,
                    enabled = enabled,
                    valueLabel = { v ->
                        if (cornerRadiusDp < 0) {
                            stringResource(R.string.df_headsup_corner_radius_default)
                        } else {
                            stringResource(R.string.df_headsup_corner_radius_dp, v)
                        }
                    },
                    onValueChange = { value ->
                        cornerRadiusDp = value
                        Settings.System.putIntForUser(
                            cr,
                            Settings.System.HEADS_UP_CORNER_RADIUS,
                            value,
                            UserHandle.USER_CURRENT,
                        )
                    },
                )
            }

            // 2. Timing & Behavior Card
            SettingsCard(
                title = stringResource(R.string.df_headsup_section_behavior),
                icon = Icons.Rounded.Tune,
            ) {
                SettingSwitch(
                    title = stringResource(R.string.less_boring_heads_up_title),
                    subtitle = stringResource(R.string.less_boring_heads_up_summary),
                    checked = lessBoring,
                    enabled = enabled,
                    icon = Icons.Rounded.NotificationsPaused,
                    onCheckedChange = { value ->
                        lessBoring = value
                        Settings.System.putInt(
                            cr,
                            Settings.System.LESS_BORING_HEADS_UP,
                            if (value) 1 else 0,
                        )
                    },
                )

                ChoiceDialogRow(
                    title = stringResource(R.string.heads_up_time_out_title),
                    summary = timeoutSummary,
                    icon = Icons.Rounded.Timer,
                    choices = timeoutChoices,
                    selected = timeoutMs,
                    enabled = enabled,
                    onSelect = { value ->
                        timeoutMs = value
                        Settings.System.putInt(cr, Settings.System.HEADS_UP_TIMEOUT, value)
                    },
                )

                ChoiceDialogRow(
                    title = stringResource(R.string.heads_up_snooze_title),
                    summary = snoozeSummary,
                    icon = Icons.Rounded.Snooze,
                    choices = snoozeChoices,
                    selected = snoozeMs,
                    enabled = enabled,
                    onSelect = { value ->
                        snoozeMs = value
                        Settings.System.putInt(
                            cr,
                            Settings.System.HEADS_UP_NOTIFICATION_SNOOZE,
                            value,
                        )
                    },
                )
            }

            // 3. App Filters Card
            SettingsCard(
                title = stringResource(R.string.df_headsup_section_filters),
                icon = Icons.Rounded.FilterList,
            ) {
                NavRow(
                    title = stringResource(R.string.heads_up_stoplist_title),
                    summary = stringResource(R.string.heads_up_stoplist_summary),
                    icon = Icons.Rounded.NotificationsOff,
                    enabled = enabled,
                    onClick = {
                        launchDerpFestTarget(
                            context,
                            DerpFestTarget.Fragment(
                                "org.derpfest.customizations.fragment.HeadsUpStoplistSettings",
                                R.string.heads_up_stoplist_title,
                            ),
                        )
                    },
                )
                NavRow(
                    title = stringResource(R.string.heads_up_blacklist_title),
                    summary = stringResource(R.string.heads_up_blacklist_summary),
                    icon = Icons.Rounded.Block,
                    enabled = enabled,
                    onClick = {
                        launchDerpFestTarget(
                            context,
                            DerpFestTarget.Fragment(
                                "org.derpfest.customizations.fragment.HeadsUpBlacklistSettings",
                                R.string.heads_up_blacklist_title,
                            ),
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun HeadsUpCornerPreviewCard(cornerRadiusDp: Int) {
    val colors = MaterialTheme.colorScheme
    val effectiveRadius = (if (cornerRadiusDp < 0) 24 else cornerRadiusDp.coerceIn(0, 32)).dp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraLarge)
            .background(
                Brush.linearGradient(
                    listOf(
                        colors.primaryContainer.copy(alpha = 0.5f),
                        colors.secondaryContainer.copy(alpha = 0.45f),
                    ),
                ),
            )
            .border(
                1.dp,
                colors.outlineVariant.copy(alpha = 0.3f),
                MaterialTheme.shapes.extraLarge,
            )
            .padding(18.dp),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(effectiveRadius),
            color = colors.surfaceContainer.copy(alpha = 0.94f),
            tonalElevation = 4.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(colors.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = colors.onPrimaryContainer,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.df_headsup_preview_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.df_headsup_preview_body),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
