/*
 * SPDX-FileCopyrightText: 2026 Fakhri Adi Saputra
 * SPDX-License-Identifier: Apache-2.0
 */

package org.zeroone.customizations.compose.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.SystemProperties
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.DataArray
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.android.settings.R
import java.io.File
import java.util.zip.ZipFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.zeroone.customizations.compose.components.ChoiceItem
import org.zeroone.customizations.compose.components.ChoiceList
import org.zeroone.customizations.compose.components.InfoBannerCard
import org.zeroone.customizations.compose.components.SettingsCard

private const val TAG = "BootAnimationSettings"

/**
 * Read by bootanimation (frameworks/base cmds/bootanimation) at boot, labeled bootanim_system_prop
 * so that Settings may set it. "default" or unset plays the stock ZeroOne animation.
 */
const val PROP_BOOTANIM_STYLE = "persist.bootanim.zeroone.style"

private const val MEDIA_DIR = "/product/media"

internal data class BootAnimationStyle(
    val key: String,
    val titleRes: Int,
    val summaryRes: Int,
    val icon: ImageVector,
) {
    /** The zip bootanimation plays for this style in the light or dark theme. */
    fun file(dark: Boolean): File {
        val stem = if (key == BOOTANIM_DEFAULT) "bootanimation" else "bootanimation-$key"
        val darkFile = File(MEDIA_DIR, "$stem-dark.zip")
        return if (dark && darkFile.exists()) darkFile else File(MEDIA_DIR, "$stem.zip")
    }

    val installed: Boolean
        get() = key == BOOTANIM_DEFAULT || File(MEDIA_DIR, "bootanimation-$key.zip").exists()
}

internal const val BOOTANIM_DEFAULT = "default"

internal val BOOT_ANIMATION_STYLES = listOf(
    BootAnimationStyle(
        BOOTANIM_DEFAULT,
        R.string.zeroone_bootanim_style_default,
        R.string.zeroone_bootanim_style_default_summary,
        Icons.Rounded.AutoAwesome,
    ),
    BootAnimationStyle(
        "pulse",
        R.string.zeroone_bootanim_style_pulse,
        R.string.zeroone_bootanim_style_pulse_summary,
        Icons.Rounded.FavoriteBorder,
    ),
    BootAnimationStyle(
        "orbit",
        R.string.zeroone_bootanim_style_orbit,
        R.string.zeroone_bootanim_style_orbit_summary,
        Icons.Rounded.BlurOn,
    ),
    BootAnimationStyle(
        "binary",
        R.string.zeroone_bootanim_style_binary,
        R.string.zeroone_bootanim_style_binary_summary,
        Icons.Rounded.DataArray,
    ),
)

/** The selected style, or the default one when the property is unset or names a missing style. */
internal fun readBootAnimationStyle(): BootAnimationStyle {
    val key = SystemProperties.get(PROP_BOOTANIM_STYLE, BOOTANIM_DEFAULT)
    return BOOT_ANIMATION_STYLES.firstOrNull { it.key == key && it.installed }
        ?: BOOT_ANIMATION_STYLES.first()
}

@Composable
fun BootAnimationSettingsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val nestedScrollInterop = rememberNestedScrollInteropConnection()
    val styles = remember { BOOT_ANIMATION_STYLES.filter { it.installed } }
    var selected by remember { mutableStateOf(readBootAnimationStyle()) }
    var replayTick by remember { mutableIntStateOf(0) }

    val choices = styles.map { style ->
        ChoiceItem(
            value = style.key,
            title = stringResource(style.titleRes),
            summary = stringResource(style.summaryRes),
            icon = style.icon,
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
            BootAnimationPreviewCard(
                style = selected,
                replayTick = replayTick,
                onReplay = { replayTick += 1 },
            )

            SettingsCard(
                title = stringResource(R.string.zeroone_bootanim_section_styles),
                icon = Icons.Rounded.RestartAlt,
            ) {
                ChoiceList(
                    choices = choices,
                    selected = selected.key,
                    onSelect = { key ->
                        val style = styles.first { it.key == key }
                        try {
                            SystemProperties.set(PROP_BOOTANIM_STYLE, key)
                            selected = style
                            replayTick += 1
                        } catch (e: RuntimeException) {
                            Log.e(TAG, "Unable to set $PROP_BOOTANIM_STYLE to $key", e)
                            Toast.makeText(
                                context,
                                R.string.zeroone_bootanim_save_failed,
                                Toast.LENGTH_SHORT,
                            ).show()
                        }
                    },
                )
            }

            InfoBannerCard(
                title = stringResource(R.string.zeroone_bootanim_info_title),
                summary = stringResource(R.string.zeroone_bootanim_info_summary),
            )
        }
    }
}

/** Frames of a boot animation decoded for the preview, played at [fps]. */
private class PreviewFrames(val frames: List<ImageBitmap>, val introCount: Int, val fps: Int)

@Composable
private fun BootAnimationPreviewCard(
    style: BootAnimationStyle,
    replayTick: Int,
    onReplay: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val dark = isSystemInDarkTheme()
    // The colors bootanimation tints with: the wallpaper colors SystemUI stores for it, or the
    // current theme's accents before they are set.
    val color0 = remember(colors.primary) {
        SystemProperties.getInt("persist.bootanim.color1", 0).takeIf { it != 0 }
            ?: colors.primary.toArgb()
    }
    val color1 = remember(colors.tertiary) {
        SystemProperties.getInt("persist.bootanim.color2", 0).takeIf { it != 0 }
            ?: colors.tertiary.toArgb()
    }

    val preview by produceState<PreviewFrames?>(null, style.key, dark, color0, color1) {
        value = null
        value = withContext(Dispatchers.IO) {
            loadPreviewFrames(style.file(dark), color0, color1)
        }
    }
    var frameIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(preview, replayTick) {
        val p = preview ?: return@LaunchedEffect
        if (p.frames.isEmpty()) return@LaunchedEffect
        val frameMs = (1000L / p.fps).coerceAtLeast(16L)
        frameIndex = 0
        // Intro once, then loop the rest like the device does while it boots.
        while (true) {
            delay(frameMs)
            val next = frameIndex + 1
            frameIndex = if (next < p.frames.size) next else p.introCount.coerceAtMost(p.frames.size - 1)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraLarge)
            .background(colors.surfaceBright)
            .border(1.dp, colors.outlineVariant.copy(alpha = 0.3f), MaterialTheme.shapes.extraLarge)
            .padding(18.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // A phone-shaped screen showing the animation in the current theme.
            Box(
                modifier = Modifier
                    .height(240.dp)
                    .aspectRatio(0.5f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(if (dark) Color.Black else Color.White)
                    .border(2.dp, colors.outline.copy(alpha = 0.35f), RoundedCornerShape(22.dp)),
                contentAlignment = Alignment.Center,
            ) {
                val p = preview
                when {
                    p == null -> CircularProgressIndicator(modifier = Modifier.size(28.dp))
                    p.frames.isEmpty() -> Text(
                        text = stringResource(R.string.zeroone_bootanim_preview_unavailable),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(8.dp),
                    )
                    else -> Image(
                        bitmap = p.frames[frameIndex.coerceIn(0, p.frames.size - 1)],
                        contentDescription = stringResource(R.string.zeroone_bootanim_preview_title),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = stringResource(style.titleRes),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface,
                )
                Text(
                    text = stringResource(R.string.zeroone_bootanim_preview_title),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
                Text(
                    text = stringResource(style.summaryRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp),
                )
                FilledTonalButton(onClick = onReplay, modifier = Modifier.padding(top = 10.dp)) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Text(
                        text = stringResource(R.string.zeroone_bootanim_replay),
                        modifier = Modifier.padding(start = 6.dp),
                    )
                }
            }
        }
    }
}

/**
 * Decodes the intro and loop parts of a boot animation zip at preview size and tints them the way
 * bootanimation's dynamic coloring shader does: a pixel with all four channels set is a shade of
 * white, any other is red * color0 + green * color1. Every other frame is kept, played at half
 * the animation's frame rate, to keep the preview light on memory.
 */
private fun loadPreviewFrames(file: File, color0: Int, color1: Int): PreviewFrames {
    if (!file.canRead()) return PreviewFrames(emptyList(), 0, 30)
    return try {
        ZipFile(file).use { zip ->
            val desc = zip.getEntry("desc.txt")?.let { e ->
                zip.getInputStream(e).bufferedReader().readLines()
            } ?: return PreviewFrames(emptyList(), 0, 30)
            val header = desc.firstOrNull()?.trim()?.split(Regex("\\s+")).orEmpty()
            val fps = header.getOrNull(2)?.toIntOrNull()?.coerceIn(1, 120) ?: 30
            // Part lines are "p|c count pause folder ..."; the first is the intro, the second loops.
            val parts = desc.drop(1)
                .map { it.trim().split(Regex("\\s+")) }
                .filter { it.size >= 4 && (it[0] == "p" || it[0] == "c") }
                .map { it[3] }
                .take(2)
            val step = 2
            val opts = BitmapFactory.Options().apply {
                inSampleSize = 6
                inPremultiplied = false
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val tint = Tint(color0, color1)
            val frames = ArrayList<ImageBitmap>()
            var introCount = 0
            parts.forEachIndexed { partIndex, folder ->
                val names = zip.entries().asSequence()
                    .map { it.name }
                    .filter { it.startsWith("$folder/") && it.endsWith(".png") }
                    .sorted()
                    .toList()
                names.filterIndexed { i, _ -> i % step == 0 }.forEach { name ->
                    val raw = zip.getInputStream(zip.getEntry(name)).use {
                        BitmapFactory.decodeStream(it, null, opts)
                    } ?: return@forEach
                    frames += tint.apply(raw).asImageBitmap()
                    raw.recycle()
                }
                if (partIndex == 0) introCount = frames.size
            }
            PreviewFrames(frames, if (parts.size > 1) introCount else 0, (fps / step).coerceAtLeast(1))
        }
    } catch (e: Exception) {
        Log.w(TAG, "Unable to load the preview of $file", e)
        PreviewFrames(emptyList(), 0, 30)
    }
}

private class Tint(color0: Int, color1: Int) {
    private val r0 = (color0 shr 16 and 0xff) / 255f
    private val g0 = (color0 shr 8 and 0xff) / 255f
    private val b0 = (color0 and 0xff) / 255f
    private val r1 = (color1 shr 16 and 0xff) / 255f
    private val g1 = (color1 shr 8 and 0xff) / 255f
    private val b1 = (color1 and 0xff) / 255f

    fun apply(mask: Bitmap): Bitmap {
        val w = mask.width
        val h = mask.height
        val px = IntArray(w * h)
        mask.getPixels(px, 0, w, 0, 0, w, h)
        val threshold = 13 // 0.05 * 255
        for (i in px.indices) {
            val c = px[i]
            val a = c ushr 24
            val r = c shr 16 and 0xff
            val g = c shr 8 and 0xff
            val b = c and 0xff
            px[i] = if (r >= threshold && g >= threshold && b >= threshold && a >= threshold) {
                val v = (r + g + b + a) / 4
                (0xff shl 24) or (v shl 16) or (v shl 8) or v
            } else {
                val fr = r / 255f
                val fg = g / 255f
                val outR = ((fr * r0 + fg * r1).coerceAtMost(1f) * 255f).toInt()
                val outG = ((fr * g0 + fg * g1).coerceAtMost(1f) * 255f).toInt()
                val outB = ((fr * b0 + fg * b1).coerceAtMost(1f) * 255f).toInt()
                (0xff shl 24) or (outR shl 16) or (outG shl 8) or outB
            }
        }
        return Bitmap.createBitmap(px, w, h, Bitmap.Config.ARGB_8888)
    }
}
