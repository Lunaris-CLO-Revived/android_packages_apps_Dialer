/*
 * Copyright (C) 2024-2026 Lunaris AOSP
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License
 */

package com.android.dialer.expressive

import android.app.Activity
import android.content.ContextWrapper
import android.content.SharedPreferences
import android.view.WindowManager
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import androidx.preference.PreferenceManager

// Call actions keep their semantic colors in every theme.
internal val AnswerGreen = Color(0xFF28A745)
internal val EndCallRed = Color(0xFFDC362E)

private const val MONOCHROME_THEME = "monochrome_theme"
internal val LocalMonochromeTheme = staticCompositionLocalOf { false }
internal val LocalDialerBlurEnabled = staticCompositionLocalOf { false }

private val CommandDarkColorScheme = darkColorScheme(
    primary = Color(0xFFF3F4F7),
    onPrimary = Color(0xFF08090C),
    primaryContainer = Color(0xFF191C23),
    onPrimaryContainer = Color(0xFFF3F4F7),
    secondary = Color(0xFF939AAA),
    onSecondary = Color(0xFF08090C),
    secondaryContainer = Color(0xFF1E222B),
    onSecondaryContainer = Color(0xFFF3F4F7),
    tertiary = Color(0xFF34C759),
    onTertiary = Color(0xFF06210E),
    tertiaryContainer = Color(0xFF0F3320),
    onTertiaryContainer = Color(0xFF4ADE80),
    error = Color(0xFFFF5B57),
    onError = Color(0xFF2B0909),
    errorContainer = Color(0xFF361416),
    onErrorContainer = Color(0xFFFF9B98),
    background = Color(0xFF08090C),
    onBackground = Color(0xFFF3F4F7),
    surface = Color(0xFF08090C),
    onSurface = Color(0xFFF3F4F7),
    surfaceVariant = Color(0xFF191C23),
    onSurfaceVariant = Color(0xFF939AAA),
    surfaceContainerLowest = Color(0xFF0D0F14),
    surfaceContainerLow = Color(0xFF111318),
    surfaceContainer = Color(0xFF161920),
    surfaceContainerHigh = Color(0xFF191C23),
    surfaceContainerHighest = Color(0xFF20232C),
    outline = Color(0xFF3D4352),
    outlineVariant = Color(0x14FFFFFF),
)

private val CommandLightColorScheme = lightColorScheme(
    primary = Color(0xFF0F1116),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF2F3F6),
    onPrimaryContainer = Color(0xFF0F1116),
    secondary = Color(0xFF555C6B),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFECEEF3),
    onSecondaryContainer = Color(0xFF0F1116),
    tertiary = Color(0xFF1B8A3E),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFE1F4E6),
    onTertiaryContainer = Color(0xFF0D4B21),
    error = Color(0xFFC62828),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFDE8E8),
    onErrorContainer = Color(0xFF7F1D1D),
    background = Color(0xFFF6F6F8),
    onBackground = Color(0xFF0F1116),
    surface = Color(0xFFF6F6F8),
    onSurface = Color(0xFF0F1116),
    surfaceVariant = Color(0xFFF2F3F6),
    onSurfaceVariant = Color(0xFF555C6B),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFF1F2F6),
    surfaceContainerHigh = Color(0xFFF2F3F6),
    surfaceContainerHighest = Color(0xFFE7E9EF),
    outline = Color(0xFFAEB5C2),
    outlineVariant = Color(0x170F1219),
)

@Composable
internal fun ApplyDialerSheetBlur(
    blurState: DialerSystemBlurState = LocalDialerSystemBlur.current,
) {
    val view = LocalView.current
    val density = LocalDensity.current
    val blurRadiusPx = remember(density, blurState.active, blurState.radiusDp) {
        if (blurState.active) with(density) { blurState.radiusDp.dp.roundToPx().coerceAtLeast(0) } else 0
    }
    DisposableEffect(view, blurState.active, blurRadiusPx) {
        val window = (view.parent as? DialogWindowProvider)?.window ?: return@DisposableEffect onDispose {}
        val params = window.attributes
        val hadBlurFlag = (params.flags and WindowManager.LayoutParams.FLAG_BLUR_BEHIND) != 0
        val prevRadius = params.blurBehindRadius
        val prevDim = params.dimAmount
        if (blurState.active && blurRadiusPx > 0) {
            window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
            window.attributes = window.attributes.apply {
                blurBehindRadius = blurRadiusPx
                dimAmount = 0f
            }
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
            window.attributes = window.attributes.apply {
                blurBehindRadius = 0
                dimAmount = 0f
            }
        }
        onDispose {
            val restore = window.attributes
            if (hadBlurFlag) {
                window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
            }
            restore.blurBehindRadius = prevRadius
            restore.dimAmount = prevDim
            window.attributes = restore
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DialerExpressiveTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val context = LocalContext.current
    val preferences = remember(context) { PreferenceManager.getDefaultSharedPreferences(context) }
    var monochrome by remember(preferences) { mutableStateOf(preferences.getBoolean(MONOCHROME_THEME, false)) }
    DisposableEffect(preferences) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == null || key == MONOCHROME_THEME) {
                monochrome = preferences.getBoolean(MONOCHROME_THEME, false)
            }
        }
        preferences.registerOnSharedPreferenceChangeListener(listener)
        monochrome = preferences.getBoolean(MONOCHROME_THEME, false)
        onDispose { preferences.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    val baseColors = if (dark) CommandDarkColorScheme else CommandLightColorScheme
    val colors = if (monochrome) baseColors.withMonochromeColors(dark) else baseColors
    val systemBlur = rememberDialerSystemBlurState()
    val view = LocalView.current
    SideEffect {
        var owner = context
        while (owner is ContextWrapper && owner !is Activity) owner = owner.baseContext
        (owner as? Activity)?.window?.let { window ->
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !dark
                isAppearanceLightNavigationBars = !dark
            }
        }
    }
    MaterialExpressiveTheme(
        colorScheme = colors,
        motionScheme = MotionScheme.standard(),
        shapes = Shapes(
            extraSmall = RoundedCornerShape(8.dp),
            small = RoundedCornerShape(10.dp),
            medium = RoundedCornerShape(12.dp),
            large = RoundedCornerShape(16.dp),
            extraLarge = RoundedCornerShape(22.dp),
        ),
        typography = rememberDialerTypography(),
        content = {
            CompositionLocalProvider(
                LocalMonochromeTheme provides monochrome,
                LocalDialerSystemBlur provides systemBlur,
                LocalDialerBlurEnabled provides systemBlur.active,
                LocalContentColor provides colors.onSurface,
                content = content
            )
        }
    )
}
