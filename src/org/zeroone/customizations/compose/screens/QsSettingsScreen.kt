/*
 * SPDX-FileCopyrightText: 2026 Fakhri Adi Saputra
 * SPDX-License-Identifier: Apache-2.0
 */

package org.zeroone.customizations.compose.screens

import android.content.Context
import android.graphics.Matrix
import android.graphics.Path
import android.os.UserHandle
import android.provider.Settings
import android.util.PathParser
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Gradient
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Circle
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.CropSquare
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.DataUsage
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.LabelOff
import androidx.compose.material.icons.rounded.LinearScale
import androidx.compose.material.icons.rounded.Nfc
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.RoundedCorner
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.ViewModule
import androidx.compose.material.icons.rounded.ViewStream
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.android.internal.logging.nano.MetricsProto.MetricsEvent
import com.android.settings.R
import lineageos.providers.LineageSettings
import org.zeroone.customizations.ZeroOneEasterEggPrefs
import org.zeroone.customizations.compose.components.ChoiceDialogRow
import org.zeroone.customizations.compose.components.ChoiceItem
import org.zeroone.customizations.compose.components.ChoiceList
import org.zeroone.customizations.compose.components.CompactChoiceGrid
import org.zeroone.customizations.compose.components.Haptic
import org.zeroone.customizations.compose.components.InfoBannerCard
import org.zeroone.customizations.compose.components.NavRow
import org.zeroone.customizations.compose.components.SettingSwitch
import org.zeroone.customizations.compose.components.SettingsCard
import org.zeroone.customizations.compose.components.rememberHaptic
import org.zeroone.customizations.compose.components.squishable
import org.zeroone.customizations.compose.data.ZeroOneSearchIndex
import org.zeroone.customizations.compose.data.launchZeroOneTarget
import org.zeroone.customizations.fragment.QsShadePanels
import org.zeroone.customizations.preference.QsTileIconShapePathData

@Composable
fun QsSettingsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val cr = context.contentResolver
    val lifecycleOwner = LocalLifecycleOwner.current
    val scrollState = rememberScrollState()
    val nestedScrollInterop = rememberNestedScrollInteropConnection()

    fun getSysInt(key: String, def: Int) =
        Settings.System.getIntForUser(cr, key, def, UserHandle.USER_CURRENT)

    fun putSysInt(key: String, value: Int) {
        Settings.System.putIntForUser(cr, key, value, UserHandle.USER_CURRENT)
    }

    fun getSecInt(key: String, def: Int) =
        Settings.Secure.getIntForUser(cr, key, def, UserHandle.USER_CURRENT)

    fun putSecInt(key: String, value: Int) {
        Settings.Secure.putIntForUser(cr, key, value, UserHandle.USER_CURRENT)
    }

    fun getSecStr(key: String, def: String) =
        Settings.Secure.getStringForUser(cr, key, UserHandle.USER_CURRENT) ?: def

    fun putSecStr(key: String, value: String) {
        Settings.Secure.putStringForUser(cr, key, value, UserHandle.USER_CURRENT)
    }

    var ccStyle by remember { mutableIntStateOf(getSecInt(KEY_QS_CC_STYLE, 0)) }
    var ccShowLabels by remember { mutableIntStateOf(getSecInt(KEY_QS_CC_SHOW_LABELS, -1)) }
    var panelStyle by remember { mutableIntStateOf(getSecInt(KEY_QS_PANEL_STYLE, 0)) }
    var tileStyle by remember { mutableIntStateOf(getSecInt(KEY_QS_TILE_STYLE, 0)) }
    var dualShade by remember { mutableStateOf(QsShadePanels.isDualShadeEnabled(context)) }
    var tileShape by remember { mutableIntStateOf(getSysInt(KEY_QS_TILE_SHAPE, 0)) }
    var tileAnimStyle by remember { mutableIntStateOf(getSecInt(KEY_QS_TILE_ANIM_STYLE, 0)) }
    var bouncyMotion by remember { mutableStateOf(getSysInt(KEY_QS_BOUNCY_MOTION, 1) != 0) }
    var hideLabels by remember { mutableStateOf(getSecInt(KEY_QS_TILE_LABEL_HIDE, 0) != 0) }
    var tileIconShape by remember {
        mutableStateOf(getSecStr(KEY_QS_TILE_ICON_SHAPE, QsTileIconShapePathData.DEFAULT_KEY))
    }
    var classicRandomAccent by remember {
        mutableStateOf(getSysInt(KEY_QS_CLASSIC_RANDOM_ACCENT, 0) != 0)
    }
    var easterEggUnlocked by remember {
        mutableStateOf(ZeroOneEasterEggPrefs.isAboutLogoEasterEggFinished(context))
    }

    var panelNewTint by remember { mutableStateOf(getSysInt(KEY_QS_PANEL_NEW_TINT, 0) != 0) }
    var lunarCalendar by remember { mutableStateOf(getSysInt(KEY_QS_LUNAR_CALENDAR, 0) != 0) }

    var brightnessShape by remember { mutableIntStateOf(getSysInt(KEY_QS_BRIGHTNESS_SHAPE, 0)) }
    var sliderThickness by remember {
        mutableIntStateOf(getSysInt(Settings.System.QS_SLIDER_THICKNESS, 0))
    }
    var sliderThumbShape by remember {
        mutableIntStateOf(getSysInt(Settings.System.QS_SLIDER_THUMB_SHAPE, 0))
    }
    var brightnessNewTint by remember { mutableStateOf(getSysInt(KEY_QS_BRIGHTNESS_NEW_TINT, 0) != 0) }
    var showAutoBrightness by remember {
        mutableStateOf(
            LineageSettings.Secure.getIntForUser(
                cr,
                KEY_QS_SHOW_AUTO_BRIGHTNESS,
                1,
                UserHandle.USER_CURRENT,
            ) != 0,
        )
    }

    var volumePanelStyle by remember {
        mutableIntStateOf(getSysInt(Settings.System.VOLUME_PANEL_STYLE, 0))
    }
    var volumePanelOnLeft by remember {
        mutableStateOf(
            LineageSettings.Secure.getIntForUser(
                cr,
                LineageSettings.Secure.VOLUME_PANEL_ON_LEFT,
                0,
                UserHandle.USER_CURRENT,
            ) != 0,
        )
    }

    var showDataUsage by remember { mutableStateOf(getSecInt(KEY_QS_SHOW_DATA_USAGE, 1) != 0) }
    var dataUsageCycle by remember { mutableIntStateOf(getSecInt(KEY_QS_DATA_USAGE_CYCLE, 0)) }
    var showEditBtn by remember { mutableStateOf(getSysInt(KEY_QS_SHOW_EDIT_BUTTON, 1) != 0) }
    var showSettingsBtn by remember { mutableStateOf(getSysInt(KEY_QS_SHOW_SETTINGS_ICON, 1) != 0) }
    var showPowerBtn by remember { mutableStateOf(getSysInt(KEY_QS_SHOW_POWER_MENU_ICON, 1) != 0) }

    var showIconShapeDialog by remember { mutableStateOf(false) }

    DisposableEffect(context, lifecycleOwner) {
        val observer = QsShadePanels.registerDualShadeObserver(cr) {
            dualShade = QsShadePanels.isDualShadeEnabled(context)
        }
        val lifecycleObserver = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                ccStyle = getSecInt(KEY_QS_CC_STYLE, 0)
                ccShowLabels = getSecInt(KEY_QS_CC_SHOW_LABELS, -1)
                panelStyle = getSecInt(KEY_QS_PANEL_STYLE, 0)
                tileStyle = getSecInt(KEY_QS_TILE_STYLE, 0)
                dualShade = QsShadePanels.isDualShadeEnabled(context)
                easterEggUnlocked = ZeroOneEasterEggPrefs.isAboutLogoEasterEggFinished(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(lifecycleObserver)
        onDispose {
            cr.unregisterContentObserver(observer)
            lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
        }
    }

    val styleIsCircular = panelStyle == 1

    val tileShapeEntries = stringArrayResource(R.array.qs_tile_shape_entries)
    val tileShapeChoices = remember(tileShapeEntries) {
        val icons = listOf(
            Icons.Rounded.AutoAwesome,
            Icons.Rounded.RoundedCorner,
            Icons.Rounded.CropSquare,
            Icons.Rounded.Circle,
        )
        tileShapeEntries.mapIndexed { index, title ->
            ChoiceItem(value = index, title = title, icon = icons.getOrElse(index) { Icons.Rounded.Category })
        }
    }

    val tileStyleEntries = stringArrayResource(R.array.zeroone_qs_tile_style_entries)
    val tileStyleSummaries = stringArrayResource(R.array.zeroone_qs_tile_style_summaries)
    val tileStyleChoices = remember(tileStyleEntries, tileStyleSummaries) {
        val icons = listOf(
            Icons.Rounded.AutoAwesome,
            Icons.Rounded.BlurOn,
            Icons.Rounded.CropSquare,
            Icons.Rounded.Gradient,
            Icons.Rounded.Contrast,
            Icons.Rounded.Palette,
        )
        tileStyleEntries.mapIndexed { index, title ->
            ChoiceItem(
                value = index,
                title = title,
                summary = tileStyleSummaries.getOrNull(index),
                icon = icons.getOrElse(index) { Icons.Rounded.Category },
            )
        }
    }

    val tileAnimEntries = stringArrayResource(R.array.qs_tile_animation_style_entries)
    val tileAnimChoices = remember(tileAnimEntries) {
        tileAnimEntries.mapIndexed { index, title ->
            ChoiceItem(value = index, title = title, icon = Icons.Rounded.Animation)
        }
    }

    val iconShapeEntries = stringArrayResource(R.array.qs_tile_icon_shape_entries)
    val iconShapeValues = stringArrayResource(R.array.qs_tile_icon_shape_values)
    val currentIconShapeLabel = remember(tileIconShape, iconShapeEntries, iconShapeValues) {
        val idx = iconShapeValues.indexOf(tileIconShape)
        if (idx in iconShapeEntries.indices) iconShapeEntries[idx]
        else iconShapeEntries.firstOrNull().orEmpty()
    }

    val brightnessShapeEntries = stringArrayResource(R.array.qs_brightness_slider_shape_entries)
    val brightnessShapeChoices = remember(brightnessShapeEntries) {
        val icons = listOf(
            Icons.Rounded.LinearScale,
            Icons.Rounded.Circle,
            Icons.Rounded.RoundedCorner,
        )
        brightnessShapeEntries.mapIndexed { index, title ->
            ChoiceItem(value = index, title = title, icon = icons.getOrElse(index) { Icons.Rounded.LinearScale })
        }
    }

    val cycleEntries = stringArrayResource(R.array.qs_data_usage_cycle_type_entries)
    val cycleChoices = remember(cycleEntries) {
        cycleEntries.mapIndexed { index, title ->
            ChoiceItem(value = index, title = title, icon = Icons.Rounded.DataUsage)
        }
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
            // 1. Live Interactive QS / Control Center Preview
            if (ccStyle != 0) {
                ZeroOneCcInteractiveHeroPreview(
                    presetId = ccStyle,
                    labelOverride = ccShowLabels,
                )
            } else {
                QsPanelLivePreviewCard(
                    styleIsCircular = styleIsCircular,
                    tileShape = tileShape,
                    tileIconShape = tileIconShape,
                    hideLabels = hideLabels,
                    brightnessShape = brightnessShape,
                    sliderThickness = sliderThickness,
                    sliderThumbShape = sliderThumbShape,
                    showAutoBrightness = showAutoBrightness,
                )
            }

            // 1b. Control Center Theme Gallery (ZeroOne / OxygenOS 15 / ColorOS 16 / HyperOS 3 / iOS 26 / OriginOS 6)
            SettingsCard(
                title = stringResource(R.string.zeroone_qs_cc_section_title),
                icon = Icons.Rounded.AutoAwesome,
            ) {
                Text(
                    text = stringResource(R.string.zeroone_qs_cc_section_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
                ZeroOneCcPresetGallery(
                    selectedPreset = ccStyle,
                    onSelectPreset = { presetId ->
                        ccStyle = presetId
                        putSecInt(KEY_QS_CC_STYLE, presetId)
                    },
                )
                AnimatedVisibility(visible = ccStyle != 0) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.zeroone_qs_cc_labels_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 4.dp, top = 4.dp),
                        )
                        CompactChoiceGrid(
                            choices = listOf(
                                ChoiceItem(
                                    value = -1,
                                    title = stringResource(R.string.zeroone_qs_cc_labels_auto),
                                    icon = Icons.Rounded.AutoAwesome,
                                ),
                                ChoiceItem(
                                    value = 1,
                                    title = stringResource(R.string.zeroone_qs_cc_labels_show),
                                    icon = Icons.Rounded.ViewModule,
                                ),
                                ChoiceItem(
                                    value = 0,
                                    title = stringResource(R.string.zeroone_qs_cc_labels_hide),
                                    icon = Icons.Rounded.LabelOff,
                                ),
                            ),
                            selected = ccShowLabels,
                            onSelect = { mode ->
                                ccShowLabels = mode
                                putSecInt(KEY_QS_CC_SHOW_LABELS, mode)
                            },
                        )
                    }
                }
            }

            AnimatedVisibility(visible = ccStyle != 0) {
                InfoBannerCard(
                    title = stringResource(
                        R.string.zeroone_qs_cc_active_banner_title,
                        stringResource(zeroOneCcPresetTitleRes(ccStyle)),
                    ),
                    summary = stringResource(R.string.zeroone_qs_cc_active_banner_summary),
                    actionLabel = if (!dualShade && QsShadePanels.canChangeShadePanels(context)) {
                        stringResource(R.string.qs_layout_open_shade_panels)
                    } else null,
                    onActionClick = if (!dualShade && QsShadePanels.canChangeShadePanels(context)) {
                        { QsShadePanels.launchShadePanels(context, MetricsEvent.DERPFEST) }
                    } else null,
                )
            }

            // 2. Dual shade banner when modern card mode + Separate panels is active
            AnimatedVisibility(visible = ccStyle == 0 && !styleIsCircular && dualShade) {
                InfoBannerCard(
                    title = stringResource(R.string.qs_layout_dual_shade_banner_title),
                    summary = stringResource(R.string.qs_layout_dual_shade_banner_summary),
                    actionLabel = if (QsShadePanels.canChangeShadePanels(context)) {
                        stringResource(R.string.qs_layout_open_shade_panels)
                    } else null,
                    onActionClick = if (QsShadePanels.canChangeShadePanels(context)) {
                        { QsShadePanels.launchShadePanels(context, MetricsEvent.DERPFEST) }
                    } else null,
                )
            }

            // 3. Classic Panel & Tiles Card (shown for ZeroOne Expressive default preset)
            AnimatedVisibility(visible = ccStyle == 0) {
            SettingsCard(
                title = stringResource(R.string.df_qs_section_panel),
                icon = Icons.Rounded.DashboardCustomize,
            ) {
                CompactChoiceGrid(
                    choices = listOf(
                        ChoiceItem(
                            value = 0,
                            title = stringResource(R.string.qs_panel_style_card),
                            icon = Icons.Rounded.ViewModule,
                        ),
                        ChoiceItem(
                            value = 1,
                            title = stringResource(R.string.qs_panel_style_circular),
                            icon = Icons.Rounded.Circle,
                        ),
                    ),
                    selected = panelStyle,
                    onSelect = { style ->
                        panelStyle = style
                        putSecInt(KEY_QS_PANEL_STYLE, style)
                    },
                )

                Text(
                    text = stringResource(R.string.zeroone_qs_tile_style_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp, top = 4.dp),
                )
                ChoiceList(
                    choices = tileStyleChoices,
                    selected = tileStyle,
                    onSelect = { value ->
                        tileStyle = value
                        putSecInt(KEY_QS_TILE_STYLE, value)
                    },
                )

                if (!styleIsCircular) {
                    Text(
                        text = stringResource(R.string.qs_tile_shape_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 4.dp, top = 4.dp),
                    )
                    CompactChoiceGrid(
                        choices = tileShapeChoices,
                        selected = tileShape,
                        onSelect = { value ->
                            tileShape = value
                            putSysInt(KEY_QS_TILE_SHAPE, value)
                        },
                    )
                    NavRow(
                        title = stringResource(R.string.qs_layout_settings_title),
                        summary = stringResource(
                            if (dualShade) R.string.qs_layout_settings_summary_dual_shade
                            else R.string.qs_layout_category_summary,
                        ),
                        icon = Icons.Rounded.GridView,
                        enabled = !dualShade,
                        onClick = { launchZeroOneTarget(context, ZeroOneSearchIndex.TARGET_QS_LAYOUT) },
                    )
                } else {
                    SettingSwitch(
                        title = stringResource(R.string.qs_tile_label_hide_title),
                        subtitle = stringResource(R.string.qs_tile_label_hide_summary),
                        checked = hideLabels,
                        icon = Icons.Rounded.LabelOff,
                        onCheckedChange = { enabled ->
                            hideLabels = enabled
                            putSecInt(KEY_QS_TILE_LABEL_HIDE, if (enabled) 1 else 0)
                        },
                    )
                    NavRow(
                        title = stringResource(R.string.qs_tile_icon_shape_title),
                        summary = currentIconShapeLabel,
                        icon = Icons.Rounded.Category,
                        badgeText = currentIconShapeLabel,
                        onClick = { showIconShapeDialog = true },
                    )
                    NavRow(
                        title = stringResource(R.string.qs_layout_settings_title),
                        summary = stringResource(
                            if (dualShade) R.string.qs_classic_layout_settings_summary_dual_shade
                            else R.string.qs_layout_settings_summary,
                        ),
                        icon = Icons.Rounded.GridView,
                        onClick = {
                            launchZeroOneTarget(context, ZeroOneSearchIndex.TARGET_QS_CLASSIC_LAYOUT)
                        },
                    )
                    if (easterEggUnlocked) {
                        SettingSwitch(
                            title = stringResource(R.string.qs_tiles_classic_random_accent_title),
                            subtitle = stringResource(R.string.qs_tiles_classic_random_accent_summary),
                            checked = classicRandomAccent,
                            icon = Icons.Rounded.Palette,
                            onCheckedChange = { enabled ->
                                classicRandomAccent = enabled
                                putSysInt(KEY_QS_CLASSIC_RANDOM_ACCENT, if (enabled) 1 else 0)
                            },
                        )
                    }
                }

                ChoiceDialogRow(
                    title = stringResource(R.string.qs_tile_animation_style_title),
                    summary = tileAnimChoices.firstOrNull { it.value == tileAnimStyle }?.title,
                    icon = Icons.Rounded.Animation,
                    choices = tileAnimChoices,
                    selected = tileAnimStyle,
                    onSelect = { value ->
                        tileAnimStyle = value
                        putSecInt(KEY_QS_TILE_ANIM_STYLE, value)
                    },
                )

                SettingSwitch(
                    title = stringResource(R.string.qs_bouncy_motion_mechanics_title),
                    subtitle = stringResource(R.string.qs_bouncy_motion_mechanics_summary),
                    checked = bouncyMotion,
                    icon = Icons.Rounded.AutoAwesome,
                    onCheckedChange = { enabled ->
                        bouncyMotion = enabled
                        putSysInt(KEY_QS_BOUNCY_MOTION, if (enabled) 1 else 0)
                    },
                )
            }
            }

            // 4. Appearance & Header Card
            SettingsCard(
                title = stringResource(R.string.df_qs_section_header_appearance),
                icon = Icons.Rounded.ColorLens,
            ) {
                SettingSwitch(
                    title = stringResource(R.string.qs_panel_bg_use_new_tint_title),
                    subtitle = stringResource(R.string.qs_panel_bg_use_new_tint_summary),
                    checked = panelNewTint,
                    icon = Icons.Rounded.Palette,
                    onCheckedChange = { enabled ->
                        panelNewTint = enabled
                        putSysInt(KEY_QS_PANEL_NEW_TINT, if (enabled) 1 else 0)
                    },
                )
                SettingSwitch(
                    title = stringResource(R.string.qs_show_lunar_calendar_title),
                    subtitle = stringResource(R.string.qs_show_lunar_calendar_summary),
                    checked = lunarCalendar,
                    icon = Icons.Rounded.CalendarMonth,
                    onCheckedChange = { enabled ->
                        lunarCalendar = enabled
                        putSysInt(KEY_QS_LUNAR_CALENDAR, if (enabled) 1 else 0)
                    },
                )
                NavRow(
                    title = stringResource(R.string.qs_header_image_title),
                    summary = stringResource(R.string.qs_header_image_summary),
                    icon = Icons.Rounded.Image,
                    onClick = {
                        launchZeroOneTarget(context, ZeroOneSearchIndex.TARGET_QS_HEADER_IMAGE)
                    },
                )
            }

            // 5. QS Sliders Card (Brightness & Volume sliders)
            SettingsCard(
                title = stringResource(R.string.df_qs_section_sliders),
                icon = Icons.Rounded.BrightnessHigh,
            ) {
                Text(
                    text = stringResource(R.string.qs_brightness_slider_shape_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp),
                )
                CompactChoiceGrid(
                    choices = brightnessShapeChoices,
                    selected = brightnessShape,
                    onSelect = { value ->
                        brightnessShape = value
                        putSysInt(KEY_QS_BRIGHTNESS_SHAPE, value)
                    },
                )
                Text(
                    text = stringResource(R.string.df_qs_slider_thickness_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp, top = 4.dp),
                )
                CompactChoiceGrid(
                    choices = listOf(
                        ChoiceItem(
                            value = 1,
                            title = stringResource(R.string.df_qs_slider_thickness_thin),
                            icon = Icons.Rounded.LinearScale,
                        ),
                        ChoiceItem(
                            value = 0,
                            title = stringResource(R.string.df_qs_slider_thickness_normal),
                            icon = Icons.Rounded.Tune,
                        ),
                        ChoiceItem(
                            value = 2,
                            title = stringResource(R.string.df_qs_slider_thickness_thick),
                            icon = Icons.Rounded.ViewStream,
                        ),
                    ),
                    selected = sliderThickness,
                    onSelect = { value ->
                        sliderThickness = value
                        putSysInt(Settings.System.QS_SLIDER_THICKNESS, value)
                    },
                )
                Text(
                    text = stringResource(R.string.df_qs_slider_thumb_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp, top = 4.dp),
                )
                CompactChoiceGrid(
                    choices = listOf(
                        ChoiceItem(
                            value = 0,
                            title = stringResource(R.string.df_qs_slider_thumb_bar),
                            icon = Icons.Rounded.LinearScale,
                        ),
                        ChoiceItem(
                            value = 1,
                            title = stringResource(R.string.df_qs_slider_thumb_circle),
                            icon = Icons.Rounded.Circle,
                        ),
                        ChoiceItem(
                            value = 2,
                            title = stringResource(R.string.df_qs_slider_thumb_pill),
                            icon = Icons.Rounded.RoundedCorner,
                        ),
                        ChoiceItem(
                            value = 3,
                            title = stringResource(R.string.df_qs_slider_thumb_hidden),
                            icon = Icons.Rounded.VisibilityOff,
                        ),
                    ),
                    selected = sliderThumbShape,
                    onSelect = { value ->
                        sliderThumbShape = value
                        putSysInt(Settings.System.QS_SLIDER_THUMB_SHAPE, value)
                    },
                )
                SettingSwitch(
                    title = stringResource(R.string.qs_brightness_use_new_tint_title),
                    subtitle = stringResource(R.string.qs_brightness_use_new_tint_summary),
                    checked = brightnessNewTint,
                    icon = Icons.Rounded.ColorLens,
                    onCheckedChange = { enabled ->
                        brightnessNewTint = enabled
                        putSysInt(KEY_QS_BRIGHTNESS_NEW_TINT, if (enabled) 1 else 0)
                    },
                )
                SettingSwitch(
                    title = stringResource(R.string.qs_show_auto_brightness_title),
                    subtitle = stringResource(R.string.qs_show_auto_brightness_summary),
                    checked = showAutoBrightness,
                    icon = Icons.Rounded.BrightnessAuto,
                    onCheckedChange = { enabled ->
                        showAutoBrightness = enabled
                        LineageSettings.Secure.putIntForUser(
                            cr,
                            KEY_QS_SHOW_AUTO_BRIGHTNESS,
                            if (enabled) 1 else 0,
                            UserHandle.USER_CURRENT,
                        )
                    },
                )
            }

            // 6. Volume Panel Style & Side Card
            SettingsCard(
                title = stringResource(R.string.df_volume_panel_section),
                icon = Icons.Rounded.VolumeUp,
            ) {
                VolumePanelPreviewBox(
                    isHorizontal = volumePanelStyle == 1,
                    onLeft = volumePanelOnLeft,
                )
                Text(
                    text = stringResource(R.string.df_volume_panel_style_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp, top = 4.dp),
                )
                CompactChoiceGrid(
                    choices = listOf(
                        ChoiceItem(
                            value = 0,
                            title = stringResource(R.string.df_volume_panel_vertical),
                            icon = Icons.Rounded.VolumeUp,
                        ),
                        ChoiceItem(
                            value = 1,
                            title = stringResource(R.string.df_volume_panel_horizontal),
                            icon = Icons.Rounded.LinearScale,
                        ),
                    ),
                    selected = volumePanelStyle,
                    onSelect = { value ->
                        volumePanelStyle = value
                        putSysInt(Settings.System.VOLUME_PANEL_STYLE, value)
                    },
                )
                SettingSwitch(
                    title = stringResource(R.string.df_volume_panel_left_title),
                    subtitle = stringResource(R.string.df_volume_panel_left_summary),
                    checked = volumePanelOnLeft,
                    icon = Icons.Rounded.SwapHoriz,
                    onCheckedChange = { enabled ->
                        volumePanelOnLeft = enabled
                        LineageSettings.Secure.putIntForUser(
                            cr,
                            LineageSettings.Secure.VOLUME_PANEL_ON_LEFT,
                            if (enabled) 1 else 0,
                            UserHandle.USER_CURRENT,
                        )
                    },
                )
            }

            // 6. Data Usage & Footer Card
            SettingsCard(
                title = stringResource(R.string.df_qs_section_data_footer),
                icon = Icons.Rounded.Tune,
            ) {
                SettingSwitch(
                    title = stringResource(R.string.qs_footer_datausage_title),
                    subtitle = stringResource(
                        if (dataUsageCycle == 1) R.string.qs_footer_datausage_summary_weekly
                        else R.string.qs_footer_datausage_summary_daily,
                    ),
                    checked = showDataUsage,
                    icon = Icons.Rounded.DataUsage,
                    onCheckedChange = { enabled ->
                        showDataUsage = enabled
                        putSecInt(KEY_QS_SHOW_DATA_USAGE, if (enabled) 1 else 0)
                    },
                )
                ChoiceDialogRow(
                    title = stringResource(R.string.qs_data_usage_cycle_type_title),
                    summary = stringResource(R.string.qs_data_usage_cycle_type_summary),
                    icon = Icons.Rounded.CalendarMonth,
                    choices = cycleChoices,
                    selected = dataUsageCycle,
                    enabled = showDataUsage,
                    onSelect = { value ->
                        dataUsageCycle = value
                        putSecInt(KEY_QS_DATA_USAGE_CYCLE, value)
                    },
                )
                SettingSwitch(
                    title = stringResource(R.string.qs_show_edit_button_title),
                    subtitle = stringResource(R.string.qs_show_edit_button_summary),
                    checked = showEditBtn,
                    icon = Icons.Rounded.Edit,
                    onCheckedChange = { enabled ->
                        showEditBtn = enabled
                        putSysInt(KEY_QS_SHOW_EDIT_BUTTON, if (enabled) 1 else 0)
                    },
                )
                SettingSwitch(
                    title = stringResource(R.string.qs_show_settings_icon_title),
                    subtitle = stringResource(R.string.qs_show_settings_icon_summary),
                    checked = showSettingsBtn,
                    icon = Icons.Rounded.Settings,
                    onCheckedChange = { enabled ->
                        showSettingsBtn = enabled
                        putSysInt(KEY_QS_SHOW_SETTINGS_ICON, if (enabled) 1 else 0)
                    },
                )
                SettingSwitch(
                    title = stringResource(R.string.qs_show_power_menu_icon_title),
                    subtitle = stringResource(R.string.qs_show_power_menu_icon_summary),
                    checked = showPowerBtn,
                    icon = Icons.Rounded.PowerSettingsNew,
                    onCheckedChange = { enabled ->
                        showPowerBtn = enabled
                        putSysInt(KEY_QS_SHOW_POWER_MENU_ICON, if (enabled) 1 else 0)
                    },
                )
            }
        }
    }

    if (showIconShapeDialog) {
        QsIconShapePickerDialog(
            entries = iconShapeEntries,
            values = iconShapeValues,
            selectedKey = tileIconShape,
            onSelect = { key ->
                tileIconShape = key
                putSecStr(KEY_QS_TILE_ICON_SHAPE, key)
                showIconShapeDialog = false
            },
            onDismiss = { showIconShapeDialog = false },
        )
    }
}

@Composable
private fun QsPanelLivePreviewCard(
    styleIsCircular: Boolean,
    tileShape: Int,
    tileIconShape: String,
    hideLabels: Boolean,
    brightnessShape: Int,
    sliderThickness: Int,
    sliderThumbShape: Int,
    showAutoBrightness: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    val cardCorner = when (tileShape) {
        1 -> 18.dp
        2 -> 10.dp
        3 -> 28.dp
        else -> 14.dp
    }
    val sliderHeight = when (sliderThickness) {
        1 -> 18.dp
        2 -> 34.dp
        else -> 26.dp
    }
    val sliderCorner = when (brightnessShape) {
        1 -> 24.dp
        2 -> 8.dp
        else -> 14.dp
    }.coerceAtMost(sliderHeight / 2f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraLarge)
            .background(
                Brush.linearGradient(
                    listOf(
                        colors.primaryContainer.copy(alpha = 0.55f),
                        colors.tertiaryContainer.copy(alpha = 0.4f),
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
            shape = RoundedCornerShape(24.dp),
            color = colors.surfaceContainer.copy(alpha = 0.92f),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (!styleIsCircular) {
                    val tiles = listOf(
                        Triple(Icons.Rounded.Wifi, "Wi-Fi", true),
                        Triple(Icons.Rounded.Bluetooth, "Bluetooth", true),
                        Triple(Icons.Rounded.FlashlightOn, "Flashlight", false),
                        Triple(Icons.Rounded.Nfc, "NFC", false),
                    )
                    tiles.chunked(2).forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            row.forEach { (icon, label, active) ->
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp)
                                        .clip(RoundedCornerShape(cardCorner))
                                        .background(
                                            if (active) colors.primary
                                            else colors.surfaceBright,
                                        )
                                        .padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = if (active) colors.onPrimary else colors.onSurface,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (active) colors.onPrimary else colors.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                } else {
                    val tiles = listOf(
                        Triple(Icons.Rounded.Wifi, "Wi-Fi", true),
                        Triple(Icons.Rounded.Bluetooth, "BT", true),
                        Triple(Icons.Rounded.FlashlightOn, "Torch", false),
                        Triple(Icons.Rounded.Nfc, "NFC", false),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        tiles.forEach { (icon, label, active) ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Box(
                                    modifier = Modifier.size(46.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    TileMaskPreviewCanvas(
                                        shapeKey = tileIconShape,
                                        fillColor = if (active) colors.primary
                                        else colors.surfaceBright,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = if (active) colors.onPrimary else colors.onSurface,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                if (!hideLabels) {
                                    Text(
                                        text = label,
                                        fontSize = 10.sp,
                                        color = colors.onSurfaceVariant,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }

                // Live Brightness slider preview
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height((sliderHeight + 8.dp).coerceAtLeast(26.dp)),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(sliderHeight)
                                .clip(RoundedCornerShape(sliderCorner))
                                .background(colors.surfaceBright),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.64f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(sliderCorner))
                                    .background(colors.primary),
                            )
                            Icon(
                                imageVector = Icons.Rounded.BrightnessHigh,
                                contentDescription = null,
                                tint = colors.onPrimary,
                                modifier = Modifier
                                    .padding(start = 8.dp)
                                    .size(if (sliderThickness == 1) 12.dp else 14.dp),
                            )
                        }
                        if (sliderThumbShape != 3) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Spacer(modifier = Modifier.weight(0.64f))
                                when (sliderThumbShape) {
                                    1 -> Box(
                                        modifier = Modifier
                                            .size((sliderHeight * 0.72f).coerceIn(14.dp, 22.dp))
                                            .clip(CircleShape)
                                            .background(colors.primary)
                                            .border(2.dp, colors.surfaceContainer, CircleShape),
                                    )
                                    2 -> Box(
                                        modifier = Modifier
                                            .width(8.dp)
                                            .height(sliderHeight + 4.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(colors.primary)
                                            .border(
                                                1.5.dp,
                                                colors.surfaceContainer,
                                                RoundedCornerShape(4.dp),
                                            ),
                                    )
                                    else -> Box(
                                        modifier = Modifier
                                            .width(4.dp)
                                            .height(sliderHeight + 6.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(colors.primary),
                                    )
                                }
                                Spacer(modifier = Modifier.weight(0.36f))
                            }
                        }
                    }
                    if (showAutoBrightness) {
                        Box(
                            modifier = Modifier
                                .size(sliderHeight)
                                .clip(if (brightnessShape == 2) RoundedCornerShape(8.dp) else CircleShape)
                                .background(colors.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.BrightnessAuto,
                                contentDescription = null,
                                tint = colors.onPrimaryContainer,
                                modifier = Modifier.size(if (sliderThickness == 1) 11.dp else 14.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VolumePanelPreviewBox(
    isHorizontal: Boolean,
    onLeft: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(92.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        colors.secondaryContainer.copy(alpha = 0.45f),
                        colors.primaryContainer.copy(alpha = 0.35f),
                    ),
                ),
            )
            .border(1.dp, colors.outlineVariant.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
            .padding(12.dp),
    ) {
        if (isHorizontal) {
            Row(
                modifier = Modifier
                    .align(if (onLeft) Alignment.TopStart else Alignment.TopEnd)
                    .width(196.dp)
                    .height(34.dp)
                    .clip(RoundedCornerShape(17.dp))
                    .background(colors.surfaceContainer.copy(alpha = 0.94f))
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.VolumeUp,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(16.dp),
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(colors.surfaceBright),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.65f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(5.dp))
                            .background(colors.primary),
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .align(if (onLeft) Alignment.CenterStart else Alignment.CenterEnd)
                    .width(34.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(17.dp))
                    .background(colors.surfaceContainer.copy(alpha = 0.94f))
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Box(
                    modifier = Modifier
                        .width(10.dp)
                        .weight(1f)
                        .clip(RoundedCornerShape(5.dp))
                        .background(colors.surfaceBright),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.65f)
                            .clip(RoundedCornerShape(5.dp))
                            .background(colors.primary),
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Icon(
                    imageVector = Icons.Rounded.VolumeUp,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}

@Composable
private fun TileMaskPreviewCanvas(
    shapeKey: String,
    fillColor: Color,
    modifier: Modifier = Modifier,
) {
    if (shapeKey == "just_icons") return
    val pathData = remember(shapeKey) { QsTileIconShapePathData.pathDataForPreview(shapeKey) }
    val viewBox = remember(shapeKey) { QsTileIconShapePathData.viewBoxForPreview(shapeKey) }
    val strokeFraction = remember(shapeKey) {
        QsTileIconShapePathData.previewStrokeFractionFor(shapeKey)
    }
    val rawPath = remember(pathData) {
        runCatching { PathParser.createPathFromPathData(pathData) }.getOrNull()
    }

    Canvas(modifier = modifier) {
        val src = rawPath ?: return@Canvas
        val scaled = Path(src)
        val matrix = Matrix().apply {
            val scale = minOf(size.width, size.height) / viewBox
            val dx = (size.width - viewBox * scale) / 2f
            val dy = (size.height - viewBox * scale) / 2f
            setScale(scale, scale)
            postTranslate(dx, dy)
        }
        scaled.transform(matrix)
        val composePath = scaled.asComposePath()
        if (strokeFraction > 0f) {
            drawPath(
                path = composePath,
                color = fillColor,
                style = Stroke(width = (minOf(size.width, size.height) * strokeFraction).coerceAtLeast(2f)),
            )
        } else {
            drawPath(path = composePath, color = fillColor)
        }
    }
}

@Composable
private fun QsIconShapePickerDialog(
    entries: Array<String>,
    values: Array<String>,
    selectedKey: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val haptic = rememberHaptic()
    val colors = MaterialTheme.colorScheme
    val items = remember(entries, values) {
        values.mapIndexed { idx, key ->
            key to entries.getOrElse(idx) { key }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.qs_tile_icon_shape_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(360.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(items, key = { it.first }) { (key, label) ->
                    val selected = key == selectedKey
                    Surface(
                        onClick = {
                            haptic(Haptic.CLICK)
                            onSelect(key)
                        },
                        shape = MaterialTheme.shapes.large,
                        color = if (selected) colors.primaryContainer
                        else colors.surfaceContainerHigh.copy(alpha = 0.7f),
                        border = if (selected) BorderStroke(1.5.dp, colors.primary) else null,
                        modifier = Modifier.squishable(scaleDown = 0.94f),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier.size(38.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                TileMaskPreviewCanvas(
                                    shapeKey = key,
                                    fillColor = if (selected) colors.primary else colors.secondary,
                                    modifier = Modifier.fillMaxSize(),
                                )
                                if (key == "just_icons") {
                                    Icon(
                                        imageVector = Icons.Rounded.FlashlightOn,
                                        contentDescription = null,
                                        tint = if (selected) colors.primary else colors.onSurface,
                                        modifier = Modifier.size(20.dp),
                                    )
                                } else if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = colors.onPrimary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) colors.onPrimaryContainer else colors.onSurface,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(android.R.string.cancel))
            }
        },
    )
}

private const val KEY_QS_PANEL_STYLE = "qs_panel_style"
/** Read by SystemUI's QSTileStyles: 0 default, 1 glass, 2 outline, 3 aurora, 4 mono, 5 pastel. */
private const val KEY_QS_TILE_STYLE = "zeroone_qs_tile_style"
private const val KEY_QS_TILE_SHAPE = "qs_tile_shape"
private const val KEY_QS_TILE_ANIM_STYLE = "qs_tile_animation_style"
private const val KEY_QS_BOUNCY_MOTION = "qs_bouncy_motion_mechanics"
private const val KEY_QS_TILE_LABEL_HIDE = "qs_tile_label_hide"
private const val KEY_QS_TILE_ICON_SHAPE = "qs_tile_icon_shape"
private const val KEY_QS_CLASSIC_RANDOM_ACCENT = "qs_tiles_classic_random_accent"
private const val KEY_QS_PANEL_NEW_TINT = "qs_panel_bg_use_new_tint"
private const val KEY_QS_LUNAR_CALENDAR = "qs_show_lunar_calendar"
private const val KEY_QS_BRIGHTNESS_SHAPE = "qs_brightness_slider_shape"
private const val KEY_QS_BRIGHTNESS_NEW_TINT = "qs_brightness_use_new_tint"
private const val KEY_QS_SHOW_AUTO_BRIGHTNESS = "qs_show_auto_brightness"
private const val KEY_QS_SHOW_DATA_USAGE = "qs_show_data_usage"
private const val KEY_QS_DATA_USAGE_CYCLE = "qs_data_usage_cycle_type"
private const val KEY_QS_SHOW_EDIT_BUTTON = "qs_show_edit_button"
private const val KEY_QS_SHOW_SETTINGS_ICON = "qs_show_settings_icon"
private const val KEY_QS_SHOW_POWER_MENU_ICON = "qs_show_power_menu_icon"
