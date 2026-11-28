/*
 * SPDX-FileCopyrightText: DerpFest AOSP
 * SPDX-FileCopyrightText: 2026 Fakhri Adi Saputra
 * SPDX-License-Identifier: Apache-2.0
 */

package org.derpfest.customizations.fragment

import android.content.ContentResolver
import android.content.Context
import android.os.Bundle
import android.os.UserHandle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.android.internal.logging.nano.MetricsProto.MetricsEvent
import com.android.internal.util.derp.derpUtils
import com.android.settings.R
import com.android.settings.SettingsPreferenceFragment
import com.android.settings.search.BaseSearchIndexProvider
import com.android.settingslib.search.SearchIndexable
import org.derpfest.customizations.compose.screens.NotificationsScreen
import org.derpfest.customizations.compose.theme.DerpFestTheme

@SearchIndexable
class Notifications : SettingsPreferenceFragment() {

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        // Rendered in Jetpack Compose via onCreateView; SEARCH_INDEX_DATA_PROVIDER keeps XML indexing.
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View = ComposeView(requireContext()).apply {
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        setContent {
            DerpFestTheme {
                NotificationsScreen()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        activity?.title = getString(R.string.notifications_title)
    }

    override fun getMetricsCategory(): Int = MetricsEvent.DERPFEST

    companion object {
        const val TAG = "DerpFestCustomizations"

        private const val FLASHLIGHT_CALL_PREF = "flashlight_on_call"
        private const val FLASHLIGHT_DND_PREF = "flashlight_on_call_ignore_dnd"
        private const val FLASHLIGHT_RATE_PREF = "flashlight_on_call_rate"

        @JvmStatic
        fun reset(context: Context) {
            val resolver: ContentResolver = context.contentResolver
            Settings.System.putIntForUser(
                resolver,
                Settings.System.FLASHLIGHT_ON_CALL,
                0,
                UserHandle.USER_CURRENT,
            )
            Settings.System.putIntForUser(
                resolver,
                Settings.System.FLASHLIGHT_ON_CALL_IGNORE_DND,
                0,
                UserHandle.USER_CURRENT,
            )
            Settings.System.putIntForUser(
                resolver,
                Settings.System.FLASHLIGHT_ON_CALL_RATE,
                1,
                UserHandle.USER_CURRENT,
            )
        }

        @JvmField
        val SEARCH_INDEX_DATA_PROVIDER: BaseSearchIndexProvider =
            object : BaseSearchIndexProvider(R.xml.notifications) {
                override fun getNonIndexableKeys(context: Context): MutableList<String> {
                    val keys = super.getNonIndexableKeys(context)
                    if (!derpUtils.deviceHasFlashlight(context)) {
                        keys.add(FLASHLIGHT_CALL_PREF)
                        keys.add(FLASHLIGHT_DND_PREF)
                        keys.add(FLASHLIGHT_RATE_PREF)
                    }
                    return keys
                }
            }
    }
}
