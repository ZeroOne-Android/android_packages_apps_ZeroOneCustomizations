/*
 * SPDX-FileCopyrightText: 2022 The Nameless-AOSP Project
 * SPDX-FileCopyrightText: 2026 Fakhri Adi Saputra
 * SPDX-License-Identifier: Apache-2.0
 */

package org.derpfest.customizations.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.android.internal.logging.nano.MetricsProto
import com.android.settings.R
import com.android.settings.SettingsPreferenceFragment
import org.derpfest.customizations.compose.screens.HeadsUpSettingsScreen
import org.derpfest.customizations.compose.theme.DerpFestTheme

class HeadsUpSettings : SettingsPreferenceFragment() {

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        // Rendered in Jetpack Compose via onCreateView; all Heads-Up options stay reachable.
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View = ComposeView(requireContext()).apply {
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        setContent {
            DerpFestTheme {
                HeadsUpSettingsScreen()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        activity?.title = getString(R.string.heads_up_notifications_title)
    }

    override fun getMetricsCategory(): Int = MetricsProto.MetricsEvent.DERPFEST
}
