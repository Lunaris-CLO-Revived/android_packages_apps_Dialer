/*
 * Copyright (C) 2024-2026 Lunaris AOSP
 * SPDX-License-Identifier: Apache-2.0
 */

@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package com.android.dialer.expressive

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.SheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
internal fun DialerModalBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(),
    containerColor: Color = Color.Unspecified,
    content: @Composable ColumnScope.() -> Unit,
) {
    val isDark = isSystemInDarkTheme()
    val context = LocalContext.current
    val blurState = LocalDialerSystemBlur.current
    val blurActive = blurState.active
    val resolvedContainer = when {
        containerColor != Color.Unspecified -> containerColor
        blurActive && blurState.tintEnabled -> blurState.resolveTintColor(context)
        blurActive -> {
            val base = if (isDark) Color(0xFF111318) else Color(0xFFFFFFFF)
            base.copy(alpha = SYSTEM_BLUR_SURFACE_ALPHA)
        }
        else -> MaterialTheme.colorScheme.surfaceContainerLow
    }
    val scrimColor = when {
        blurActive -> if (isDark) Color(0xFF08090C).copy(alpha = 0.40f) else Color(0xFF0F1116).copy(alpha = 0.22f)
        else -> if (isDark) Color(0xFF08090C).copy(alpha = 0.56f) else Color(0xFF0F1116).copy(alpha = 0.36f)
    }
    val handleColor = if (isDark) Color.White.copy(alpha = 0.26f) else Color(0xFF0F1219).copy(alpha = 0.22f)
    val sheetShape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)

    val contentMotionScheme = MaterialTheme.motionScheme
    val sheetMotionScheme =
        remember(contentMotionScheme) {
            object : MotionScheme by contentMotionScheme {
                override fun <T> defaultSpatialSpec(): FiniteAnimationSpec<T> =
                    tween(durationMillis = 260)
            }
        }
    MaterialTheme(motionScheme = sheetMotionScheme) {
        ModalBottomSheet(
            onDismissRequest = onDismissRequest,
            modifier = modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top)),
            sheetState = sheetState,
            shape = sheetShape,
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onSurface,
            tonalElevation = 0.dp,
            scrimColor = scrimColor,
            dragHandle = null,
            contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        ) {
            ApplyDialerSheetBlur(blurState = blurState)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(sheetShape)
                    .background(resolvedContainer, sheetShape)
                    .then(
                        when {
                            blurActive && blurState.rim.enabled ->
                                Modifier.dialerSystemRim(sheetShape, blurState.rim)
                            !blurActive ->
                                Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, sheetShape)
                            else -> Modifier
                        }
                    )
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, bottom = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(handleColor),
                    )
                }
                CompositionLocalProvider(LocalOverscrollFactory provides null) {
                    MaterialTheme(motionScheme = contentMotionScheme) { content() }
                }
            }
        }
    }
}
