/*
 * SPDX-FileCopyrightText: 2026 Fakhri Adi Saputra
 * SPDX-License-Identifier: Apache-2.0
 */

package org.zeroone.customizations.compose.data

import android.content.Context
import android.view.CrossWindowBlurListeners.CROSS_WINDOW_BLUR_SUPPORTED
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.Gradient
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SmartButton
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.ui.graphics.vector.ImageVector
import com.android.settings.R
import org.zeroone.customizations.utils.DeviceUtils

/** One searchable setting entry surfaced from the DerpFest Hub search bar. */
data class ZeroOneSearchEntry(
    val target: ZeroOneTarget,
    val categoryName: String,
    val section: String,
    val title: String,
    val summary: String? = null,
    val keywords: String = "",
    val icon: ImageVector,
)

/**
 * Search index spanning every ZeroOneCustomizations screen, Window Blurs, and DerpFestParts
 * entries reachable from the hub. External DerpFestParts targets are filtered through
 * PackageManager so unavailable activities are never shown.
 */
object ZeroOneSearchIndex {

    const val PARTS_PKG = "org.lineageos.lineageparts"

    val TARGET_MONET = ZeroOneTarget.Fragment(
        "org.zeroone.customizations.fragment.MonetSettings",
        R.string.monet_settings_title,
    )
    val TARGET_BLUR = ZeroOneTarget.Fragment(
        "com.android.settings.display.BlurSettings",
        R.string.window_blurs,
    )
    val TARGET_FONTS = ZeroOneTarget.Fragment(
        "org.zeroone.customizations.fragment.Fonts",
        R.string.fonts_title,
    )
    val TARGET_GRADIENTS = ZeroOneTarget.Fragment(
        "org.zeroone.customizations.fragment.GradientSettings",
        R.string.gradients_title,
    )
    val TARGET_ANIMATIONS = ZeroOneTarget.Fragment(
        "org.zeroone.customizations.fragment.SystemAnimationSettings",
        R.string.df_anim_title,
    )
    val TARGET_BOOT_ANIMATION = ZeroOneTarget.Fragment(
        "org.zeroone.customizations.fragment.BootAnimationSettings",
        R.string.zeroone_bootanim_title,
    )
    val TARGET_STATUS_BAR = ZeroOneTarget.Activity(
        PARTS_PKG,
        "org.lineageos.lineageparts.statusbar.StatusBarSettings",
    )
    val TARGET_NETWORK_SPEED = ZeroOneTarget.Activity(
        PARTS_PKG,
        "org.lineageos.lineageparts.statusbar.NetworkSpeedSettings",
    )
    val TARGET_TICKER = ZeroOneTarget.Activity(
        PARTS_PKG,
        "org.lineageos.lineageparts.statusbar.StatusbarTickerSettings",
    )
    val TARGET_LYRICS = ZeroOneTarget.Activity(
        PARTS_PKG,
        "org.lineageos.lineageparts.statusbar.StatusbarLyricSettings",
    )
    val TARGET_LIVE_STATUS = ZeroOneTarget.Fragment(
        "org.zeroone.customizations.fragment.LiveStatus",
        R.string.live_status_title,
    )
    val TARGET_DYNAMIC_BAR = ZeroOneTarget.Fragment(
        "org.zeroone.customizations.fragment.statusbar.DynamicBar",
        R.string.dynamic_bar,
    )
    val TARGET_DYNAMIC_ISLAND = ZeroOneTarget.Fragment(
        "org.zeroone.customizations.fragment.statusbar.DynamicIslandSettings",
        R.string.status_bar_dynamic_island_title,
    )
    val TARGET_QS = ZeroOneTarget.Fragment(
        "org.zeroone.customizations.fragment.QS",
        R.string.qs_title,
    )
    val TARGET_QS_LAYOUT = ZeroOneTarget.Fragment(
        "org.zeroone.customizations.fragment.QsLayoutSettings",
        R.string.qs_layout_settings_title,
    )
    val TARGET_QS_CLASSIC_LAYOUT = ZeroOneTarget.Fragment(
        "org.zeroone.customizations.fragment.QsClassicLayoutSettings",
        R.string.qs_layout_settings_title,
    )
    val TARGET_QS_HEADER_IMAGE = ZeroOneTarget.Fragment(
        "org.zeroone.customizations.fragment.QsHeaderImageSettings",
        R.string.qs_header_image_title,
    )
    val TARGET_NOTIFICATIONS = ZeroOneTarget.Fragment(
        "org.zeroone.customizations.fragment.Notifications",
        R.string.notifications_title,
    )
    val TARGET_HEADS_UP = ZeroOneTarget.Fragment(
        "org.zeroone.customizations.fragment.HeadsUpSettings",
        R.string.heads_up_notifications_title,
    )
    val TARGET_EDGE_LIGHT = ZeroOneTarget.Fragment(
        "org.zeroone.customizations.fragment.EdgeLightSettings",
        R.string.edge_light_title,
    )
    val TARGET_BUTTONS = ZeroOneTarget.Activity(
        PARTS_PKG,
        "org.lineageos.lineageparts.input.ButtonSettings",
    )
    val TARGET_TOUCH_GESTURES = ZeroOneTarget.Activity(
        PARTS_PKG,
        "org.lineageos.lineageparts.gestures.TouchscreenGestureSettings",
    )
    val TARGET_LOCKSCREEN = ZeroOneTarget.Fragment(
        "org.zeroone.customizations.fragment.Lockscreen",
        R.string.lockscreen_title,
    )
    val TARGET_MEDIA_ART = ZeroOneTarget.Fragment(
        "org.zeroone.customizations.fragment.MediaArtSettings",
        R.string.ls_media_art_title,
    )
    val TARGET_PULSE = ZeroOneTarget.Fragment(
        "org.zeroone.customizations.fragment.PulseSettings",
        R.string.pulse_settings_title,
    )
    val TARGET_SPOOFING = ZeroOneTarget.Fragment(
        "org.zeroone.customizations.fragment.Spoofing",
        R.string.spoofing_title,
    )
    val TARGET_OBSCURA = ZeroOneTarget.Fragment(
        "org.zeroone.customizations.fragment.ObscuraAppSettings",
        R.string.obscura_title,
    )
    val TARGET_MISC = ZeroOneTarget.Fragment(
        "org.zeroone.customizations.fragment.Misc",
        R.string.misc_title,
    )
    val TARGET_ABOUT = ZeroOneTarget.Fragment(
        "org.zeroone.customizations.fragment.About",
        R.string.about_title,
    )

    fun build(context: Context): List<ZeroOneSearchEntry> {
        fun s(id: Int) = context.getString(id)
        val entries = ArrayList<ZeroOneSearchEntry>()
        val availabilityCache = HashMap<ZeroOneTarget.Activity, Boolean>()

        fun isTargetAvailable(target: ZeroOneTarget): Boolean = when (target) {
            is ZeroOneTarget.Fragment -> true
            is ZeroOneTarget.Activity -> availabilityCache.getOrPut(target) {
                target.isAvailable(context)
            }
        }

        fun add(
            target: ZeroOneTarget,
            category: String,
            section: String,
            title: String,
            icon: ImageVector,
            summary: String? = null,
            keywords: String = "",
        ) {
            if (!isTargetAvailable(target)) return
            entries.add(
                ZeroOneSearchEntry(
                    target = target,
                    categoryName = category,
                    section = section,
                    title = title,
                    summary = summary,
                    keywords = keywords,
                    icon = icon,
                ),
            )
        }

        // --- Monet / Theme ---
        val monetCat = s(R.string.monet_settings)
        val generalSec = s(R.string.df_hub_section_general)
        add(TARGET_MONET, monetCat, generalSec, s(R.string.monet_settings_title),
            Icons.Rounded.Palette, null, "monet material you theme palette color accent")
        add(TARGET_MONET, monetCat, generalSec, s(R.string.monet_engine_style_title),
            Icons.Rounded.Palette, null,
            "tonal spot vibrant expressive spritz rainbow fruit salad content monochromatic fidelity")
        add(TARGET_MONET, monetCat, generalSec, s(R.string.monet_engine_color_source_title),
            Icons.Rounded.Palette, null, "wallpaper home lock preset source")
        add(TARGET_MONET, monetCat, generalSec, s(R.string.monet_engine_custom_color_title),
            Icons.Rounded.Palette, s(R.string.monet_engine_custom_color_summary), "accent picker hex")
        add(TARGET_MONET, monetCat, generalSec, s(R.string.monet_engine_wallpaper_color_title),
            Icons.Rounded.Palette, s(R.string.monet_engine_wallpaper_color_summary), "wallpaper seed")
        add(TARGET_MONET, monetCat, generalSec, s(R.string.monet_engine_custom_bgcolor_title),
            Icons.Rounded.Palette, s(R.string.monet_engine_custom_bgcolor_summary), "background color")
        add(TARGET_MONET, monetCat, generalSec, s(R.string.monet_engine_luminance_factor_title),
            Icons.Rounded.Palette, s(R.string.monet_engine_luminance_factor_summary), "brightness lightness")
        add(TARGET_MONET, monetCat, generalSec, s(R.string.monet_engine_chroma_factor_title),
            Icons.Rounded.Palette, s(R.string.monet_engine_chroma_factor_summary), "saturation colorfulness")
        add(TARGET_MONET, monetCat, generalSec, s(R.string.monet_engine_whole_palette_title),
            Icons.Rounded.Palette, s(R.string.monet_engine_whole_palette_summary), "palette")
        add(TARGET_MONET, monetCat, generalSec, s(R.string.monet_engine_tint_background_title),
            Icons.Rounded.Palette, s(R.string.monet_engine_tint_background_summary), "surface tint")

        // --- Window Blurs ---
        if (CROSS_WINDOW_BLUR_SUPPORTED) {
            val blurCat = s(R.string.window_blurs)
            add(TARGET_BLUR, blurCat, generalSec, s(R.string.window_blurs),
                Icons.Rounded.BlurOn, s(R.string.df_hub_blur_preview_summary),
                "glass frosted window blur shade transparency")
            add(TARGET_BLUR, blurCat, s(R.string.df_blur_section_shade), s(R.string.blur_intensity_title),
                Icons.Rounded.BlurOn, null, "shade blur radius strength percent opacity")
            add(TARGET_BLUR, blurCat, s(R.string.df_blur_section_shade), s(R.string.df_blur_opacity_title),
                Icons.Rounded.BlurOn, null, "shade transparency alpha opacity glass")
            add(TARGET_BLUR, blurCat, s(R.string.df_blur_section_headsup), s(R.string.heads_up_blur_title),
                Icons.Rounded.BlurOn, s(R.string.heads_up_blur_summary),
                "heads up notification pop-up frosted blur intensity opacity")
            add(TARGET_BLUR, blurCat, s(R.string.df_blur_section_volume), s(R.string.df_blur_volume_intensity_title),
                Icons.Rounded.BlurOn, null, "volume dialog panel blur intensity opacity transparency")
        }

        // --- Fonts ---
        val fontsCat = s(R.string.fonts_title)
        add(TARGET_FONTS, fontsCat, s(R.string.custom_font_source_category),
            s(R.string.custom_font_import_title), Icons.Rounded.FontDownload,
            s(R.string.custom_font_import_summary), "ttf otf zip typeface font")
        add(TARGET_FONTS, fontsCat, s(R.string.custom_font_current_category),
            s(R.string.custom_font_restore_title), Icons.Rounded.FontDownload,
            s(R.string.custom_font_restore_summary), "reset default typeface")

        // --- Gradients ---
        val gradCat = s(R.string.gradients_title)
        val gradToggles = s(R.string.gradient_toggles_category_title)
        val gradColors = s(R.string.gradient_colors_category_title)
        add(TARGET_GRADIENTS, gradCat, gradToggles, s(R.string.qs_tile_gradient_enabled_title),
            Icons.Rounded.Gradient, null, "quick settings tile gradient")
        add(TARGET_GRADIENTS, gradCat, gradToggles, s(R.string.qs_brightness_gradient_enabled_title),
            Icons.Rounded.Gradient, null, "brightness slider gradient")
        add(TARGET_GRADIENTS, gradCat, gradToggles, s(R.string.volume_slider_gradient_title),
            Icons.Rounded.Gradient, s(R.string.volume_slider_gradient_summary), "volume dialog gradient")
        add(TARGET_GRADIENTS, gradCat, gradToggles, s(R.string.qs_chip_gradient_enabled_title),
            Icons.Rounded.Gradient, s(R.string.qs_chip_gradient_enabled_summary), "signal battery chip")
        add(TARGET_GRADIENTS, gradCat, gradColors, s(R.string.gradient_start_color_title),
            Icons.Rounded.Gradient, null, "gradient custom start end color")
        add(TARGET_GRADIENTS, gradCat, gradColors, s(R.string.gradient_end_color_title),
            Icons.Rounded.Gradient, null, "gradient custom start end color")

        // --- Status Bar & DerpFestParts ---
        val sbCat = s(R.string.statusbar_title)
        add(TARGET_STATUS_BAR, sbCat, generalSec, s(R.string.statusbar_title),
            Icons.Rounded.ViewAgenda, s(R.string.statusbar_summary),
            "clock battery icon percentage carrier quick pulldown brightness slide logo")
        add(TARGET_NETWORK_SPEED, sbCat, s(R.string.df_hub_section_network),
            s(R.string.df_hub_section_network), Icons.Rounded.ViewAgenda, null,
            "network traffic monitor indicator speed kb mb status bar")
        add(TARGET_TICKER, sbCat, s(R.string.df_hub_section_ticker),
            s(R.string.df_hub_section_ticker), Icons.Rounded.MusicNote, null,
            "status bar ticker notification lyric text")
        val lyricsCat = s(R.string.lyrics_title)
        add(TARGET_LYRICS, lyricsCat, generalSec, s(R.string.lyrics_title),
            Icons.Rounded.MusicNote, s(R.string.lyrics_summary),
            "music song lyrics translation sources word timing")

        // --- Live Status (Dynamic Bar & Dynamic Island) ---
        val liveCat = s(R.string.live_status_title)
        add(TARGET_DYNAMIC_BAR, liveCat, s(R.string.dynamic_bar), s(R.string.dynamic_bar),
            Icons.Rounded.RadioButtonChecked, s(R.string.dynamic_bar_summary),
            "pill chip recording media timer stopwatch alarm charging bluetooth hotspot ringer vpn torch")
        add(TARGET_DYNAMIC_BAR, liveCat, s(R.string.dynamic_bar),
            s(R.string.dynamic_bar_chip_style_title), Icons.Rounded.RadioButtonChecked, null,
            "chip style compact notifications keyguard lockscreen")
        if (DeviceUtils.hasCenteredCutout(context)) {
            add(TARGET_DYNAMIC_ISLAND, liveCat, s(R.string.status_bar_dynamic_island_title),
                s(R.string.status_bar_dynamic_island_title), Icons.Rounded.RadioButtonChecked,
                s(R.string.status_bar_dynamic_island_summary),
                "cutout punch hole island media calls screen recording live scores width height")
        }

        // --- Quick Settings ---
        val qsCat = s(R.string.qs_title)
        val qsGeneral = s(R.string.general_category_title)
        val qsAppear = s(R.string.qs_appearance_category_title)
        val qsBright = s(R.string.brightness_category_title)
        val qsData = s(R.string.data_usage_category_title)
        val qsFooter = s(R.string.footer_category_title)
        add(TARGET_QS, qsCat, qsGeneral, s(R.string.qs_panel_style_title),
            Icons.Rounded.DashboardCustomize, s(R.string.qs_panel_style_summary),
            "card circular classic modern dual shade")
        add(TARGET_QS, qsCat, qsGeneral, s(R.string.zeroone_qs_cc_section_title),
            Icons.Rounded.DashboardCustomize, s(R.string.zeroone_qs_cc_section_subtitle),
            "control center oxygenos coloros hyperos ios liquid glass originos vertical brightness volume slider")
        add(TARGET_QS, qsCat, qsGeneral, s(R.string.qs_tile_shape_title),
            Icons.Rounded.DashboardCustomize, null, "tile shape dynamic rounded square circle")
        add(TARGET_QS, qsCat, qsGeneral, s(R.string.qs_tile_icon_shape_title),
            Icons.Rounded.DashboardCustomize, null, "classic icon shape squircle cookie teardrop")
        add(TARGET_QS, qsCat, qsGeneral, s(R.string.qs_tile_label_hide_title),
            Icons.Rounded.DashboardCustomize, s(R.string.qs_tile_label_hide_summary), "labels text")
        add(TARGET_QS, qsCat, qsGeneral, s(R.string.qs_tile_animation_style_title),
            Icons.Rounded.DashboardCustomize, null, "animation bounce ripple flip pulse spin squish")
        add(TARGET_QS, qsCat, qsGeneral, s(R.string.qs_bouncy_motion_mechanics_title),
            Icons.Rounded.DashboardCustomize, s(R.string.qs_bouncy_motion_mechanics_summary), "spring motion")
        add(TARGET_QS_LAYOUT, qsCat, s(R.string.qs_layout_settings_title),
            s(R.string.qs_layout_settings_title), Icons.Rounded.DashboardCustomize,
            s(R.string.qs_layout_category_summary), "columns rows grid landscape portrait")
        add(TARGET_QS_CLASSIC_LAYOUT, qsCat, s(R.string.qs_layout_settings_title),
            "${s(R.string.qs_layout_settings_title)} (${s(R.string.qs_panel_style_circular)})",
            Icons.Rounded.DashboardCustomize, s(R.string.qs_layout_settings_summary),
            "classic columns rows grid")
        add(TARGET_QS, qsCat, qsAppear, s(R.string.qs_panel_bg_use_new_tint_title),
            Icons.Rounded.DashboardCustomize, s(R.string.qs_panel_bg_use_new_tint_summary), "tint color")
        add(TARGET_QS, qsCat, qsAppear, s(R.string.qs_show_lunar_calendar_title),
            Icons.Rounded.DashboardCustomize, s(R.string.qs_show_lunar_calendar_summary), "date calendar")
        add(TARGET_QS, qsCat, qsBright, s(R.string.qs_brightness_slider_shape_title),
            Icons.Rounded.DashboardCustomize, null, "slider shape circle rounded square")
        add(TARGET_QS, qsCat, qsBright, s(R.string.df_qs_slider_thickness_title),
            Icons.Rounded.DashboardCustomize, null, "qs slider thin thick height brightness volume")
        add(TARGET_QS, qsCat, qsBright, s(R.string.df_qs_slider_thumb_title),
            Icons.Rounded.DashboardCustomize, null, "qs slider thumb bar circle pill hidden handle")
        add(TARGET_QS, qsCat, s(R.string.df_volume_panel_section), s(R.string.df_volume_panel_style_title),
            Icons.Rounded.VolumeUp, null, "volume panel vertical horizontal top side layout")
        add(TARGET_QS, qsCat, s(R.string.df_volume_panel_section), s(R.string.df_volume_panel_left_title),
            Icons.Rounded.VolumeUp, s(R.string.df_volume_panel_left_summary), "volume left right side")
        add(TARGET_QS, qsCat, qsBright, s(R.string.qs_brightness_use_new_tint_title),
            Icons.Rounded.DashboardCustomize, s(R.string.qs_brightness_use_new_tint_summary), "slider tint")
        add(TARGET_QS, qsCat, qsBright, s(R.string.qs_show_auto_brightness_title),
            Icons.Rounded.DashboardCustomize, s(R.string.qs_show_auto_brightness_summary), "adaptive icon")
        add(TARGET_QS_HEADER_IMAGE, qsCat, s(R.string.qs_header_image_title),
            s(R.string.qs_header_image_title), Icons.Rounded.DashboardCustomize,
            s(R.string.qs_header_image_summary), "header banner daylight custom photo")
        add(TARGET_QS, qsCat, qsData, s(R.string.qs_footer_datausage_title),
            Icons.Rounded.DashboardCustomize, null, "data usage daily weekly footer")
        add(TARGET_QS, qsCat, qsFooter, s(R.string.qs_show_edit_button_title),
            Icons.Rounded.DashboardCustomize, s(R.string.qs_show_edit_button_summary), "footer pencil")
        add(TARGET_QS, qsCat, qsFooter, s(R.string.qs_show_settings_icon_title),
            Icons.Rounded.DashboardCustomize, s(R.string.qs_show_settings_icon_summary), "footer gear")
        add(TARGET_QS, qsCat, qsFooter, s(R.string.qs_show_power_menu_icon_title),
            Icons.Rounded.DashboardCustomize, s(R.string.qs_show_power_menu_icon_summary), "footer power")

        // --- System Animations ---
        val animCat = s(R.string.df_anim_title)
        add(TARGET_ANIMATIONS, animCat, s(R.string.df_anim_section_presets), s(R.string.df_anim_title),
            Icons.Rounded.Animation, s(R.string.df_anim_summary),
            "animation transition preset curve zerolauncher coloros ios hyperos oneui turbo speed")

        // --- Boot animation ---
        val bootCat = s(R.string.zeroone_bootanim_title)
        add(TARGET_BOOT_ANIMATION, bootCat, s(R.string.zeroone_bootanim_section_styles), bootCat,
            Icons.Rounded.RestartAlt, s(R.string.zeroone_bootanim_summary),
            "boot animation bootanimation startup splash pulse orbit binary")

        // --- Notifications, Heads-Up, Edge Lighting ---
        val notifCat = s(R.string.notifications_title)
        add(TARGET_HEADS_UP, notifCat, s(R.string.heads_up_notifications_title),
            s(R.string.heads_up_notifications_title), Icons.Rounded.Notifications,
            s(R.string.heads_up_notifications_summary),
            "pop up peek timeout snooze less boring stoplist blacklist")
        add(TARGET_HEADS_UP, notifCat, s(R.string.df_headsup_section_appearance),
            s(R.string.df_headsup_corner_radius_title), Icons.Rounded.Notifications, null,
            "heads up corner radius roundness pill card shape")
        add(TARGET_NOTIFICATIONS, notifCat, generalSec,
            s(R.string.compact_heads_up_notifications_enabled_title), Icons.Rounded.Notifications,
            s(R.string.compact_heads_up_notifications_enabled_summary), "compact heads up mini")
        add(TARGET_NOTIFICATIONS, notifCat, s(R.string.flashlight_category_title),
            s(R.string.flashlight_on_call_title), Icons.Rounded.Notifications, null,
            "blink torch call ring dnd rate")
        add(TARGET_EDGE_LIGHT, notifCat, s(R.string.edge_light_category_title),
            s(R.string.edge_light_title), Icons.Rounded.AutoAwesome, s(R.string.edge_light_summary),
            "edge light glow ambient pulse stroke width color breathing wave sparkle chase comet")
        add(TARGET_EDGE_LIGHT, notifCat, s(R.string.edge_light_category_title),
            s(R.string.edge_light_in_game_title), Icons.Rounded.SportsEsports,
            s(R.string.edge_light_in_game_summary),
            "edge light game gaming heads up suppress replace glow")

        // --- Buttons & Gestures (DerpFestParts) ---
        val buttonsCat = s(R.string.buttons_title)
        add(TARGET_BUTTONS, buttonsCat, s(R.string.df_hub_section_gestures),
            s(R.string.buttons_title), Icons.Rounded.SmartButton, s(R.string.buttons_summary),
            "volume panel left right power menu torch navbar navigation bar keys screenshot")
        add(TARGET_TOUCH_GESTURES, buttonsCat, s(R.string.df_hub_section_gestures),
            s(R.string.df_hub_section_gestures), Icons.Rounded.SmartButton, null,
            "touchscreen gestures double tap swipe screen off")

        // --- Lockscreen, Media Art, Pulse ---
        val lsCat = s(R.string.lockscreen_title)
        add(TARGET_LOCKSCREEN, lsCat, generalSec, s(R.string.lockscreen_hide_status_bar_title),
            Icons.Rounded.Lock, null, "lock screen status bar hide")
        add(TARGET_LOCKSCREEN, lsCat, generalSec, s(R.string.enable_fingerprint_ripple_effect_title),
            Icons.Rounded.Lock, null, "fod udfps ripple vibrate unlock")
        add(TARGET_LOCKSCREEN, lsCat, generalSec, s(R.string.screen_off_animation_title),
            Icons.Rounded.Lock, null, "animation crt scale screen off")
        add(TARGET_LOCKSCREEN, lsCat, generalSec, s(R.string.charging_animation_title),
            Icons.Rounded.Lock, null, "charging ripple flash glow battery animation")
        add(TARGET_LOCKSCREEN, lsCat, generalSec, s(R.string.lockscreen_battery_info_title),
            Icons.Rounded.Lock, null, "wattage current voltage temperature charging info")
        add(TARGET_LOCKSCREEN, lsCat, generalSec, s(R.string.now_playing_title),
            Icons.Rounded.Lock, null, "music recognition song identify")
        add(TARGET_MEDIA_ART, lsCat, s(R.string.ls_media_art_title),
            s(R.string.ls_media_art_title), Icons.Rounded.Lock, null,
            "album cover art ambient blur fade filter lockscreen")
        add(TARGET_PULSE, lsCat, s(R.string.pulse_visualizer_category_title),
            s(R.string.pulse_settings_title), Icons.Rounded.AutoAwesome, null,
            "audio music visualizer equalizer bars renderer color")

        // --- Spoofing & Obscura ---
        val spoofCat = s(R.string.spoofing_title)
        add(TARGET_SPOOFING, spoofCat, s(R.string.spoofing_integrity_category_title),
            s(R.string.pi_spoof_title), Icons.Rounded.Shield, null,
            "play integrity pif fingerprint pihooks")
        add(TARGET_SPOOFING, spoofCat, s(R.string.spoofing_attestation_category_title),
            s(R.string.keybox_data_title), Icons.Rounded.Shield, null,
            "keybox attestation strong integrity excluded apps")
        add(TARGET_SPOOFING, spoofCat, s(R.string.spoofing_apps_category_title),
            s(R.string.gphotos_spoof_title), Icons.Rounded.Shield, null,
            "google photos unlimited backup per app spoof games")

        val obscuraCat = s(R.string.obscura_title)
        add(TARGET_OBSCURA, obscuraCat, generalSec, s(R.string.obscura_title),
            Icons.Rounded.VisibilityOff, s(R.string.obscura_summary),
            "hide app sandbox isolate internet storage spoof adb developer options root detector")

        // --- Miscellaneous & About ---
        val miscCat = s(R.string.misc_title)
        add(TARGET_MISC, miscCat, s(R.string.security_category_title),
            s(R.string.ignore_window_secure_title), Icons.Rounded.Tune,
            s(R.string.ignore_window_secure_summary), "screenshot screen record flag_secure")
        add(TARGET_MISC, miscCat, s(R.string.security_category_title),
            s(R.string.hide_screen_capture_status_title), Icons.Rounded.Tune,
            s(R.string.hide_screen_capture_status_summary), "screen record privacy")
        add(TARGET_MISC, miscCat, s(R.string.dashboard_category_title),
            s(R.string.theming_settings_dashboard_icons_title), Icons.Rounded.Tune, null,
            "settings dashboard icons style")
        add(TARGET_MISC, miscCat, s(R.string.experimental_category_title),
            s(R.string.accesscard_title), Icons.Rounded.Tune,
            s(R.string.accesscard_summary), "nfc card")

        val aboutCat = s(R.string.about_title)
        add(TARGET_ABOUT, aboutCat, generalSec, s(R.string.about_title),
            Icons.Rounded.Info, s(R.string.about_summary), "zeroone derpfest upstream telegram github links")

        return entries
    }

    /**
     * Multi-word case-insensitive search matching ZeroLauncher's ranking:
     * every query word must match, with title matches and prefix matches ranked first.
     */
    fun search(entries: List<ZeroOneSearchEntry>, query: String): List<ZeroOneSearchEntry> {
        val words = query.trim().lowercase().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (words.isEmpty()) return emptyList()
        return entries
            .mapNotNull { entry ->
                val title = entry.title.lowercase()
                val rest = listOfNotNull(
                    entry.summary,
                    entry.section,
                    entry.keywords,
                    entry.categoryName,
                ).joinToString(" ").lowercase()
                if (words.any { it !in title && it !in rest }) return@mapNotNull null
                val inTitle = words.count { it in title }
                val prefix = if (title.startsWith(words[0])) 1 else 0
                entry to (inTitle * 2 + prefix)
            }
            .sortedByDescending { it.second }
            .map { it.first }
    }
}
