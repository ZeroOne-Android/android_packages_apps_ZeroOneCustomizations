/*
 * SPDX-FileCopyrightText: 2026 Fakhri Adi Saputra
 * SPDX-License-Identifier: Apache-2.0
 */

package org.zeroone.customizations.compose.data

import android.app.UiModeManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.os.UserHandle
import android.provider.Settings
import android.view.CrossWindowBlurListeners.CROSS_WINDOW_BLUR_SUPPORTED
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.android.internal.logging.nano.MetricsProto.MetricsEvent
import com.android.settings.R
import com.android.settings.core.SubSettingLauncher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.zeroone.customizations.compose.screens.readBootAnimationStyle
import org.zeroone.customizations.font.CustomFontController
import org.zeroone.customizations.utils.DeviceUtils

/** Destination opened when tapping a hub category or search result. */
sealed interface ZeroOneTarget {
    data class Fragment(
        val fragmentClass: String,
        @StringRes val titleRes: Int,
    ) : ZeroOneTarget

    data class Activity(
        val packageName: String,
        val className: String,
    ) : ZeroOneTarget
}

/**
 * Verifies an explicit external activity exists before showing or launching it,
 * matching the PackageManager check used for DerpFest dashboard suggestions.
 */
fun ZeroOneTarget.Activity.isAvailable(context: Context): Boolean {
    val intent = Intent(Intent.ACTION_MAIN).setComponent(ComponentName(packageName, className))
    return context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY) != null
}

fun launchZeroOneTarget(context: Context, target: ZeroOneTarget) {
    when (target) {
        is ZeroOneTarget.Fragment -> {
            SubSettingLauncher(context)
                .setDestination(target.fragmentClass)
                .setTitleRes(target.titleRes)
                .setSourceMetricsCategory(MetricsEvent.DERPFEST)
                .launch()
        }
        is ZeroOneTarget.Activity -> {
            val intent = Intent(Intent.ACTION_MAIN).setComponent(
                ComponentName(target.packageName, target.className),
            )
            if (context.packageManager.resolveActivity(
                    intent,
                    PackageManager.MATCH_DEFAULT_ONLY,
                ) != null
            ) {
                context.startActivity(intent)
            }
        }
    }
}

@Stable
class ZeroOneHubState(private val context: Context) {
    private val cr = context.contentResolver
    private val uiModeManager = context.getSystemService(UiModeManager::class.java)
    private val powerManager = context.getSystemService(PowerManager::class.java)

    val blurSupported: Boolean = CROSS_WINDOW_BLUR_SUPPORTED
    val hasCenteredCutout: Boolean = DeviceUtils.hasCenteredCutout(context)

    var darkMode by mutableStateOf(readDarkMode())
        private set
    var powerSaveMode by mutableStateOf(powerManager?.isPowerSaveMode == true)
        private set
    var blursEnabled by mutableStateOf(readBlursEnabled())
        private set
    var blurIntensity by mutableIntStateOf(readBlurIntensity())
        private set
    var headsUpBlur by mutableStateOf(readHeadsUpBlur())
        private set
    var edgeLightEnabled by mutableStateOf(readEdgeLightEnabled())
        private set
    var dynamicBarEnabled by mutableStateOf(readDynamicBarEnabled())
        private set
    var qsPanelCircular by mutableStateOf(readQsPanelCircular())
        private set
    var qsCcStyle by mutableIntStateOf(readQsCcStyle())
        private set
    var monetStyleLabel by mutableStateOf(readMonetStyleLabel())
        private set
    var animationPresetLabel by mutableStateOf(readAnimationPresetLabel())
        private set
    var bootAnimationLabel by mutableStateOf(readBootAnimationLabel())
        private set
    var activeFontName by mutableStateOf<String?>(null)
        internal set

    fun refresh() {
        darkMode = readDarkMode()
        powerSaveMode = powerManager?.isPowerSaveMode == true
        blursEnabled = readBlursEnabled()
        blurIntensity = readBlurIntensity()
        headsUpBlur = readHeadsUpBlur()
        edgeLightEnabled = readEdgeLightEnabled()
        dynamicBarEnabled = readDynamicBarEnabled()
        qsPanelCircular = readQsPanelCircular()
        qsCcStyle = readQsCcStyle()
        monetStyleLabel = readMonetStyleLabel()
        animationPresetLabel = readAnimationPresetLabel()
        bootAnimationLabel = readBootAnimationLabel()
    }

    private fun readBootAnimationLabel(): String =
        context.getString(readBootAnimationStyle().titleRes)

    fun updateDarkMode(enabled: Boolean) {
        if (powerSaveMode) return
        darkMode = enabled
        uiModeManager?.nightMode = if (enabled) {
            UiModeManager.MODE_NIGHT_YES
        } else {
            UiModeManager.MODE_NIGHT_NO
        }
    }

    fun updateBlursEnabled(enabled: Boolean) {
        blursEnabled = enabled
        Settings.Global.putInt(
            cr,
            Settings.Global.DISABLE_WINDOW_BLURS,
            if (enabled) 0 else 1,
        )
    }

    fun updateHeadsUpBlur(enabled: Boolean) {
        headsUpBlur = enabled
        Settings.System.putInt(
            cr,
            Settings.System.HEADS_UP_BLUR,
            if (enabled) 1 else 0,
        )
    }

    fun updateEdgeLightEnabled(enabled: Boolean) {
        edgeLightEnabled = enabled
        Settings.System.putIntForUser(
            cr,
            KEY_EDGE_LIGHT_ENABLED,
            if (enabled) 1 else 0,
            UserHandle.USER_CURRENT,
        )
    }

    private fun readDarkMode(): Boolean {
        val uiMode = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        return uiMode == Configuration.UI_MODE_NIGHT_YES
    }

    private fun readBlursEnabled(): Boolean =
        Settings.Global.getInt(cr, Settings.Global.DISABLE_WINDOW_BLURS, 0) == 0

    private fun readBlurIntensity(): Int =
        Settings.System.getInt(cr, Settings.System.BLUR_INTENSITY, DEFAULT_BLUR_INTENSITY)
            .coerceIn(0, 200)

    private fun readHeadsUpBlur(): Boolean =
        Settings.System.getInt(cr, Settings.System.HEADS_UP_BLUR, 1) != 0

    private fun readEdgeLightEnabled(): Boolean =
        Settings.System.getIntForUser(cr, KEY_EDGE_LIGHT_ENABLED, 0, UserHandle.USER_CURRENT) != 0

    private fun readDynamicBarEnabled(): Boolean =
        Settings.System.getIntForUser(cr, KEY_DYNAMIC_BAR_ENABLED, 0, UserHandle.USER_CURRENT) != 0

    private fun readQsPanelCircular(): Boolean =
        Settings.Secure.getIntForUser(cr, KEY_QS_PANEL_STYLE, 0, UserHandle.USER_CURRENT) == 1

    private fun readQsCcStyle(): Int =
        Settings.Secure.getIntForUser(cr, KEY_QS_CC_STYLE, 0, UserHandle.USER_CURRENT)

    private fun readMonetStyleLabel(): String {
        val raw = Settings.Secure.getStringForUser(
            cr,
            Settings.Secure.THEME_CUSTOMIZATION_OVERLAY_PACKAGES,
            UserHandle.USER_CURRENT,
        )
        val styleValue = runCatching {
            if (raw.isNullOrBlank()) DEFAULT_MONET_STYLE
            else JSONObject(raw).optString(OVERLAY_CATEGORY_THEME_STYLE, DEFAULT_MONET_STYLE)
                .ifBlank { DEFAULT_MONET_STYLE }
        }.getOrDefault(DEFAULT_MONET_STYLE)

        val values = context.resources.getStringArray(R.array.monet_engine_style_values)
        val entries = context.resources.getStringArray(R.array.monet_engine_style_entries)
        val index = values.indexOf(styleValue)
        return if (index in entries.indices) entries[index] else entries.firstOrNull().orEmpty()
    }

    private fun readAnimationPresetLabel(): String {
        val raw = Settings.System.getStringForUser(
            cr,
            Settings.System.SYSTEM_ANIMATION_PRESET,
            UserHandle.USER_CURRENT,
        )
        val resId = when (raw) {
            "coloros" -> R.string.df_anim_preset_coloros
            "ios" -> R.string.df_anim_preset_ios
            "hyperos" -> R.string.df_anim_preset_hyperos
            "oneui" -> R.string.df_anim_preset_oneui
            "turbo" -> R.string.df_anim_preset_turbo
            else -> R.string.df_anim_preset_default
        }
        return context.getString(resId)
    }

    companion object {
        private const val DEFAULT_BLUR_INTENSITY = 100
        private const val DEFAULT_MONET_STYLE = "TONAL_SPOT"
        private const val OVERLAY_CATEGORY_THEME_STYLE = "android.theme.customization.theme_style"
        const val KEY_EDGE_LIGHT_ENABLED = "edge_light_enabled"
        const val KEY_DYNAMIC_BAR_ENABLED = "ax_dynamic_bar_enabled"
        const val KEY_QS_PANEL_STYLE = "qs_panel_style"
        const val KEY_QS_CC_STYLE = "zeroone_qs_cc_style"
    }
}

@Composable
fun rememberZeroOneHubState(): ZeroOneHubState {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val state = remember(context) { ZeroOneHubState(context) }
    var fontReloadTick by remember { mutableIntStateOf(0) }

    LaunchedEffect(context, fontReloadTick) {
        state.activeFontName = withContext(Dispatchers.IO) {
            runCatching { CustomFontController(context).activeFontName() }.getOrNull()
        }
    }

    DisposableEffect(context, lifecycleOwner, state) {
        val cr = context.contentResolver
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                state.refresh()
            }
        }
        val uris = listOf(
            Settings.Global.getUriFor(Settings.Global.DISABLE_WINDOW_BLURS),
            Settings.System.getUriFor(Settings.System.BLUR_INTENSITY),
            Settings.System.getUriFor(Settings.System.HEADS_UP_BLUR),
            Settings.System.getUriFor(ZeroOneHubState.KEY_EDGE_LIGHT_ENABLED),
            Settings.System.getUriFor(ZeroOneHubState.KEY_DYNAMIC_BAR_ENABLED),
            Settings.Secure.getUriFor(ZeroOneHubState.KEY_QS_PANEL_STYLE),
            Settings.Secure.getUriFor(Settings.Secure.THEME_CUSTOMIZATION_OVERLAY_PACKAGES),
            Settings.System.getUriFor(Settings.System.SYSTEM_ANIMATION_PRESET),
        )
        uris.forEach { uri ->
            runCatching { cr.registerContentObserver(uri, false, observer) }
        }

        val powerReceiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context, intent: Intent) {
                state.refresh()
            }
        }
        context.registerReceiver(
            powerReceiver,
            IntentFilter(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED),
        )

        val lifecycleObserver = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                state.refresh()
                fontReloadTick += 1
            }
        }
        lifecycleOwner.lifecycle.addObserver(lifecycleObserver)

        onDispose {
            cr.unregisterContentObserver(observer)
            runCatching { context.unregisterReceiver(powerReceiver) }
            lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
        }
    }

    return state
}
