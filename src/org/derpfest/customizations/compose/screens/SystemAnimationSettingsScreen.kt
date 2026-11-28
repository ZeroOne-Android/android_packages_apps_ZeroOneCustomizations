/*
 * SPDX-FileCopyrightText: 2026 Fakhri Adi Saputra
 * SPDX-License-Identifier: Apache-2.0
 */

package org.derpfest.customizations.compose.screens

import android.os.UserHandle
import android.provider.Settings
import android.view.animation.PathInterpolator
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.android.settings.R
import kotlinx.coroutines.delay
import org.derpfest.customizations.compose.components.ChoiceItem
import org.derpfest.customizations.compose.components.ChoiceList
import org.derpfest.customizations.compose.components.InfoBannerCard
import org.derpfest.customizations.compose.components.SettingsCard
import org.derpfest.customizations.compose.components.StatusChip

internal data class AnimationPresetSpec(
    val key: String,
    val titleRes: Int,
    val summaryRes: Int,
    val icon: ImageVector,
    val durationMs: Int,
    val x1: Float,
    val y1: Float,
    val x2: Float,
    val y2: Float,
)

internal val SYSTEM_ANIMATION_PRESETS = listOf(
    AnimationPresetSpec(
        key = "default",
        titleRes = R.string.df_anim_preset_default,
        summaryRes = R.string.df_anim_preset_default_summary,
        icon = Icons.Rounded.Tune,
        durationMs = 500,
        x1 = 0.20f,
        y1 = 0.00f,
        x2 = 0.00f,
        y2 = 1.00f,
    ),
    AnimationPresetSpec(
        key = "coloros",
        titleRes = R.string.df_anim_preset_coloros,
        summaryRes = R.string.df_anim_preset_coloros_summary,
        icon = Icons.Rounded.AutoAwesome,
        durationMs = 440,
        x1 = 0.18f,
        y1 = 0.90f,
        x2 = 0.14f,
        y2 = 1.00f,
    ),
    AnimationPresetSpec(
        key = "ios",
        titleRes = R.string.df_anim_preset_ios,
        summaryRes = R.string.df_anim_preset_ios_summary,
        icon = Icons.Rounded.Waves,
        durationMs = 480,
        x1 = 0.22f,
        y1 = 1.00f,
        x2 = 0.36f,
        y2 = 1.00f,
    ),
    AnimationPresetSpec(
        key = "hyperos",
        titleRes = R.string.df_anim_preset_hyperos,
        summaryRes = R.string.df_anim_preset_hyperos_summary,
        icon = Icons.Rounded.Animation,
        durationMs = 390,
        x1 = 0.12f,
        y1 = 0.96f,
        x2 = 0.16f,
        y2 = 1.00f,
    ),
    AnimationPresetSpec(
        key = "oneui",
        titleRes = R.string.df_anim_preset_oneui,
        summaryRes = R.string.df_anim_preset_oneui_summary,
        icon = Icons.Rounded.Speed,
        durationMs = 460,
        x1 = 0.22f,
        y1 = 0.25f,
        x2 = 0.00f,
        y2 = 1.00f,
    ),
    AnimationPresetSpec(
        key = "turbo",
        titleRes = R.string.df_anim_preset_turbo,
        summaryRes = R.string.df_anim_preset_turbo_summary,
        icon = Icons.Rounded.Bolt,
        durationMs = 280,
        x1 = 0.08f,
        y1 = 0.92f,
        x2 = 0.16f,
        y2 = 1.00f,
    ),
)

@Composable
fun SystemAnimationSettingsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val cr = context.contentResolver
    val scrollState = rememberScrollState()
    val nestedScrollInterop = rememberNestedScrollInteropConnection()

    var selectedKey by remember {
        val raw = Settings.System.getStringForUser(
            cr,
            Settings.System.SYSTEM_ANIMATION_PRESET,
            UserHandle.USER_CURRENT,
        )
        mutableStateOf(
            if (SYSTEM_ANIMATION_PRESETS.any { it.key == raw }) raw!! else "default",
        )
    }
    var replayTick by remember { mutableIntStateOf(0) }

    val activePreset = remember(selectedKey) {
        SYSTEM_ANIMATION_PRESETS.firstOrNull { it.key == selectedKey }
            ?: SYSTEM_ANIMATION_PRESETS.first()
    }

    val choices = SYSTEM_ANIMATION_PRESETS.map { preset ->
        ChoiceItem(
            value = preset.key,
            title = stringResource(preset.titleRes),
            summary = stringResource(preset.summaryRes),
            icon = preset.icon,
        )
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
            AnimationPreviewCard(
                preset = activePreset,
                replayTick = replayTick,
                onReplay = { replayTick += 1 },
            )

            SettingsCard(
                title = stringResource(R.string.df_anim_section_presets),
                icon = Icons.Rounded.Animation,
            ) {
                ChoiceList(
                    choices = choices,
                    selected = selectedKey,
                    onSelect = { key ->
                        selectedKey = key
                        Settings.System.putStringForUser(
                            cr,
                            Settings.System.SYSTEM_ANIMATION_PRESET,
                            key,
                            UserHandle.USER_CURRENT,
                        )
                        replayTick += 1
                    },
                )
            }

            InfoBannerCard(
                title = stringResource(R.string.df_anim_info_title),
                summary = stringResource(R.string.df_anim_info_summary),
            )
        }
    }
}

@Composable
private fun AnimationPreviewCard(
    preset: AnimationPresetSpec,
    replayTick: Int,
    onReplay: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val interpolator = remember(preset) {
        PathInterpolator(preset.x1, preset.y1, preset.x2, preset.y2)
    }
    val linearTime = remember { Animatable(0f) }

    LaunchedEffect(preset.key, replayTick) {
        linearTime.snapTo(0f)
        delay(60L)
        linearTime.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = preset.durationMs,
                easing = LinearEasing,
            ),
        )
    }

    val rawT = linearTime.value
    val easedP = interpolator.getInterpolation(rawT)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraLarge)
            .background(
                Brush.linearGradient(
                    listOf(
                        colors.primaryContainer.copy(alpha = 0.55f),
                        colors.tertiaryContainer.copy(alpha = 0.45f),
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
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = stringResource(preset.titleRes),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.df_anim_preview_title),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                StatusChip(
                    label = "${preset.durationMs} ms",
                    onHero = false,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Live Bézier curve graph with moving playhead
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(104.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = colors.surfaceContainer.copy(alpha = 0.88f),
                ) {
                    val p = easedP
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                    ) {
                        val w = size.width
                        val h = size.height
                        // Reference grid diagonal
                        drawLine(
                            color = colors.outlineVariant.copy(alpha = 0.4f),
                            start = Offset(0f, h),
                            end = Offset(w, 0f),
                            strokeWidth = 2f,
                        )
                        val curvePath = Path()
                        val steps = 40
                        for (i in 0..steps) {
                            val t = i / steps.toFloat()
                            val y = interpolator.getInterpolation(t)
                            val px = t * w
                            val py = h - y * h
                            if (i == 0) curvePath.moveTo(px, py) else curvePath.lineTo(px, py)
                        }
                        drawPath(
                            path = curvePath,
                            color = colors.primary,
                            style = Stroke(width = 5f, cap = StrokeCap.Round),
                        )
                        val dotX = rawT * w
                        val dotY = h - p * h
                        drawCircle(
                            color = colors.tertiary,
                            radius = 7f,
                            center = Offset(dotX.coerceIn(0f, w), dotY.coerceIn(0f, h)),
                        )
                    }
                }

                // Mini transitioning app card
                Surface(
                    modifier = Modifier
                        .width(86.dp)
                        .height(104.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = colors.surfaceContainer.copy(alpha = 0.88f),
                ) {
                    val p = easedP
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        // Outgoing card receding subtly
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    val s = 1f - 0.1f * p
                                    scaleX = s
                                    scaleY = s
                                    alpha = (1f - 0.55f * p).coerceIn(0f, 1f)
                                }
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.surfaceBright),
                        )
                        // Incoming app surface sliding & scaling in
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    val s = 0.68f + 0.32f * p
                                    scaleX = s
                                    scaleY = s
                                    translationY = (1f - p) * 28f
                                    alpha = (p * 1.4f).coerceIn(0f, 1f)
                                }
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.primary),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = preset.icon,
                                contentDescription = null,
                                tint = colors.onPrimary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                FilledTonalButton(
                    onClick = onReplay,
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(R.string.df_anim_replay),
                        modifier = Modifier.padding(start = 4.dp),
                    )
                }
            }
        }
    }
}
