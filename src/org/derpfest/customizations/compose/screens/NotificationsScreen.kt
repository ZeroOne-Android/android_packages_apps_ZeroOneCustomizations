/*
 * SPDX-FileCopyrightText: 2026 Fakhri Adi Saputra
 * SPDX-License-Identifier: Apache-2.0
 */

package org.derpfest.customizations.compose.screens

import android.os.SystemProperties
import android.os.UserHandle
import android.provider.Settings
import android.view.CrossWindowBlurListeners.CROSS_WINDOW_BLUR_SUPPORTED
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.DoNotDisturbOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.ShortText
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.android.internal.util.derp.derpUtils
import com.android.settings.R
import org.derpfest.customizations.compose.components.ChoiceDialogRow
import org.derpfest.customizations.compose.components.ChoiceItem
import org.derpfest.customizations.compose.components.NavRow
import org.derpfest.customizations.compose.components.SettingSlider
import org.derpfest.customizations.compose.components.SettingSwitch
import org.derpfest.customizations.compose.components.SettingsCard
import org.derpfest.customizations.compose.data.DerpFestHubState
import org.derpfest.customizations.compose.data.DerpFestSearchIndex
import org.derpfest.customizations.compose.data.launchDerpFestTarget

@Composable
fun NotificationsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val cr = context.contentResolver
    val lifecycleOwner = LocalLifecycleOwner.current
    val scrollState = rememberScrollState()
    val nestedScrollInterop = rememberNestedScrollInteropConnection()
    val hasFlashlight = remember(context) { derpUtils.deviceHasFlashlight(context) }

    fun readHeadsUpEnabled() =
        Settings.Global.getInt(cr, Settings.Global.HEADS_UP_NOTIFICATIONS_ENABLED, 1) != 0

    fun readCompactHeadsUp() =
        SystemProperties.getBoolean(PROP_COMPACT_HEADS_UP, false)

    fun readBlursEnabled() =
        Settings.Global.getInt(cr, Settings.Global.DISABLE_WINDOW_BLURS, 0) == 0

    fun readHeadsUpBlur() =
        Settings.System.getInt(cr, Settings.System.HEADS_UP_BLUR, 1) != 0

    fun readEdgeLightEnabled() =
        Settings.System.getIntForUser(
            cr,
            DerpFestHubState.KEY_EDGE_LIGHT_ENABLED,
            0,
            UserHandle.USER_CURRENT,
        ) != 0

    fun readEdgeLightInGame() =
        Settings.System.getIntForUser(
            cr,
            Settings.System.EDGE_LIGHT_IN_GAME,
            0,
            UserHandle.USER_CURRENT,
        ) != 0

    fun readFlashOnCall() =
        Settings.System.getIntForUser(
            cr,
            Settings.System.FLASHLIGHT_ON_CALL,
            0,
            UserHandle.USER_CURRENT,
        )

    fun readFlashIgnoreDnd() =
        Settings.System.getIntForUser(
            cr,
            Settings.System.FLASHLIGHT_ON_CALL_IGNORE_DND,
            0,
            UserHandle.USER_CURRENT,
        ) != 0

    fun readFlashRate() =
        Settings.System.getIntForUser(
            cr,
            Settings.System.FLASHLIGHT_ON_CALL_RATE,
            1,
            UserHandle.USER_CURRENT,
        ).coerceIn(1, 5)

    var headsUpEnabled by remember { mutableStateOf(readHeadsUpEnabled()) }
    var compactHeadsUp by remember { mutableStateOf(readCompactHeadsUp()) }
    var blursEnabled by remember { mutableStateOf(readBlursEnabled()) }
    var headsUpBlur by remember { mutableStateOf(readHeadsUpBlur()) }
    var edgeLightEnabled by remember { mutableStateOf(readEdgeLightEnabled()) }
    var edgeLightInGame by remember { mutableStateOf(readEdgeLightInGame()) }

    var flashOnCall by remember { mutableIntStateOf(readFlashOnCall()) }
    var flashIgnoreDnd by remember { mutableStateOf(readFlashIgnoreDnd()) }
    var flashRate by remember { mutableIntStateOf(readFlashRate()) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                headsUpEnabled = readHeadsUpEnabled()
                compactHeadsUp = readCompactHeadsUp()
                blursEnabled = readBlursEnabled()
                headsUpBlur = readHeadsUpBlur()
                edgeLightEnabled = readEdgeLightEnabled()
                edgeLightInGame = readEdgeLightInGame()
                flashOnCall = readFlashOnCall()
                flashIgnoreDnd = readFlashIgnoreDnd()
                flashRate = readFlashRate()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val flashEntries = stringArrayResource(R.array.flashlight_on_call_entries)
    val flashValues = stringArrayResource(R.array.flashlight_on_call_values)
    val flashChoices = remember(flashEntries, flashValues) {
        flashValues.mapIndexed { idx, raw ->
            ChoiceItem(
                value = raw.toIntOrNull() ?: idx,
                title = flashEntries.getOrElse(idx) { raw },
                icon = Icons.Rounded.FlashlightOn,
            )
        }
    }

    val hzUnit = " " + stringResource(R.string.unit_hz)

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
            // 1. Heads-Up & Pop-ups Card
            SettingsCard(
                title = stringResource(R.string.df_notif_section_headsup),
                icon = Icons.Rounded.NotificationsActive,
            ) {
                NavRow(
                    title = stringResource(R.string.heads_up_notifications_title),
                    summary = stringResource(R.string.heads_up_notifications_summary),
                    icon = Icons.Rounded.NotificationsActive,
                    badgeText = stringResource(
                        if (headsUpEnabled) R.string.df_hub_state_on else R.string.df_hub_state_off,
                    ),
                    onClick = { launchDerpFestTarget(context, DerpFestSearchIndex.TARGET_HEADS_UP) },
                )

                SettingSwitch(
                    title = stringResource(R.string.compact_heads_up_notifications_enabled_title),
                    subtitle = stringResource(R.string.compact_heads_up_notifications_enabled_summary),
                    checked = compactHeadsUp,
                    icon = Icons.Rounded.ShortText,
                    onCheckedChange = { enabled ->
                        compactHeadsUp = enabled
                        SystemProperties.set(PROP_COMPACT_HEADS_UP, if (enabled) "true" else "false")
                    },
                )

                if (CROSS_WINDOW_BLUR_SUPPORTED) {
                    SettingSwitch(
                        title = stringResource(R.string.heads_up_blur_title),
                        subtitle = stringResource(
                            if (blursEnabled) R.string.heads_up_blur_summary
                            else R.string.df_hub_quick_headsup_blur_locked,
                        ),
                        checked = headsUpBlur && blursEnabled,
                        enabled = blursEnabled,
                        icon = Icons.Rounded.BlurOn,
                        onCheckedChange = { enabled ->
                            headsUpBlur = enabled
                            Settings.System.putInt(
                                cr,
                                Settings.System.HEADS_UP_BLUR,
                                if (enabled) 1 else 0,
                            )
                        },
                    )
                }
            }

            // 2. Edge Lighting Card
            SettingsCard(
                title = stringResource(R.string.edge_light_category_title),
                icon = Icons.Rounded.AutoAwesome,
            ) {
                NavRow(
                    title = stringResource(R.string.edge_light_title),
                    summary = stringResource(R.string.edge_light_summary),
                    icon = Icons.Rounded.AutoAwesome,
                    badgeText = stringResource(
                        if (edgeLightEnabled) R.string.df_hub_state_on else R.string.df_hub_state_off,
                    ),
                    onClick = { launchDerpFestTarget(context, DerpFestSearchIndex.TARGET_EDGE_LIGHT) },
                )
                SettingSwitch(
                    title = stringResource(R.string.edge_light_in_game_title),
                    subtitle = stringResource(R.string.edge_light_in_game_summary),
                    checked = edgeLightInGame,
                    icon = Icons.Rounded.SportsEsports,
                    onCheckedChange = { enabled ->
                        edgeLightInGame = enabled
                        Settings.System.putIntForUser(
                            cr,
                            Settings.System.EDGE_LIGHT_IN_GAME,
                            if (enabled) 1 else 0,
                            UserHandle.USER_CURRENT,
                        )
                    },
                )
            }

            // 3. Flashlight for Incoming Calls Card
            if (hasFlashlight) {
                SettingsCard(
                    title = stringResource(R.string.flashlight_category_title),
                    icon = Icons.Rounded.FlashlightOn,
                ) {
                    ChoiceDialogRow(
                        title = stringResource(R.string.flashlight_on_call_title),
                        summary = flashChoices.firstOrNull { it.value == flashOnCall }?.title,
                        icon = Icons.Rounded.FlashlightOn,
                        choices = flashChoices,
                        selected = flashOnCall,
                        onSelect = { mode ->
                            flashOnCall = mode
                            Settings.System.putIntForUser(
                                cr,
                                Settings.System.FLASHLIGHT_ON_CALL,
                                mode,
                                UserHandle.USER_CURRENT,
                            )
                        },
                    )

                    SettingSwitch(
                        title = stringResource(R.string.flashlight_on_call_ignore_dnd_title),
                        subtitle = stringResource(R.string.flashlight_on_call_ignore_dnd_summary),
                        checked = flashIgnoreDnd,
                        enabled = flashOnCall > 1,
                        icon = Icons.Rounded.DoNotDisturbOff,
                        onCheckedChange = { enabled ->
                            flashIgnoreDnd = enabled
                            Settings.System.putIntForUser(
                                cr,
                                Settings.System.FLASHLIGHT_ON_CALL_IGNORE_DND,
                                if (enabled) 1 else 0,
                                UserHandle.USER_CURRENT,
                            )
                        },
                    )

                    SettingSlider(
                        title = stringResource(R.string.flashlight_on_call_rate_title),
                        value = flashRate,
                        min = 1,
                        max = 5,
                        step = 1,
                        unit = hzUnit,
                        enabled = flashOnCall > 0,
                        onValueChange = { rate ->
                            flashRate = rate
                            Settings.System.putIntForUser(
                                cr,
                                Settings.System.FLASHLIGHT_ON_CALL_RATE,
                                rate,
                                UserHandle.USER_CURRENT,
                            )
                        },
                    )
                }
            }
        }
    }
}

private const val PROP_COMPACT_HEADS_UP = "persist.sys.compact_heads_up_notification.always_show"
