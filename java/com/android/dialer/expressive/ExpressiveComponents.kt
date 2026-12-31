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

@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package com.android.dialer.expressive

import androidx.annotation.DrawableRes
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.android.dialer.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterIsInstance

/** Material Symbols Rounded, shared by the Compose screens. */
enum class DialerSymbol(@DrawableRes val drawableRes: Int) {
    Expand(R.drawable.ic_ms_expand_more_24),
    Check(R.drawable.ic_ms_check_24),
    Sim(R.drawable.ic_ms_sim_card_24),
    Bell(R.drawable.ic_ms_notifications_24),
    Vibrate(R.drawable.ic_ms_vibration_24),
    Accessibility(R.drawable.ic_ms_accessibility_new_24),
    Lock(R.drawable.ic_ms_lock_24),
    Info(R.drawable.ic_ms_info_24),
    Backspace(R.drawable.ic_ms_backspace_24),
    Copy(R.drawable.ic_ms_content_copy_24),
    Share(R.drawable.ic_ms_share_24),
    Edit(R.drawable.ic_ms_edit_24),
    Photo(R.drawable.ic_ms_photo_camera_24),
    Work(R.drawable.ic_ms_work_24),
    Headset(R.drawable.ic_ms_headphones_24),
    Bluetooth(R.drawable.ic_ms_bluetooth_24),
    EndCall(R.drawable.ic_ms_call_end_24),
    Phone(R.drawable.ic_ms_call_24),
    History(R.drawable.ic_ms_history_24),
    People(R.drawable.ic_ms_group_24),
    Star(R.drawable.ic_ms_star_24),
    Search(R.drawable.ic_ms_search_24),
    Back(R.drawable.ic_ms_arrow_back_24),
    Close(R.drawable.ic_ms_close_24),
    More(R.drawable.ic_ms_more_vert_24),
    Keypad(R.drawable.ic_ms_dialpad_24),
    Voicemail(R.drawable.ic_ms_voicemail_24),
    Delete(R.drawable.ic_ms_delete_24),
    Message(R.drawable.ic_ms_chat_24),
    Add(R.drawable.ic_ms_add_24),
    Mic(R.drawable.ic_ms_mic_24),
    Speaker(R.drawable.ic_ms_volume_up_24),
    Pause(R.drawable.ic_ms_pause_24),
    Stop(R.drawable.ic_ms_stop_24),
    Play(R.drawable.ic_ms_play_arrow_24),
    Save(R.drawable.ic_ms_save_24),
    Swap(R.drawable.ic_ms_swap_calls_24),
    Video(R.drawable.ic_ms_videocam_24),
    Record(R.drawable.ic_ms_fiber_manual_record_24),
    Block(R.drawable.ic_ms_block_24),
    Settings(R.drawable.ic_ms_settings_24),
    Person(R.drawable.ic_ms_person_24)
}

@Composable
fun Symbol(symbol: DialerSymbol, description: String? = null, modifier: Modifier = Modifier.size(24.dp)) {
    Icon(painterResource(symbol.drawableRes), description, modifier)
}

/** Command grouped deck: 16.dp outer corners, flush 0.dp inner edges. */
internal fun dialerGroupedShape(first: Boolean, last: Boolean) = RoundedCornerShape(
    topStart = if (first) 16.dp else 0.dp,
    topEnd = if (first) 16.dp else 0.dp,
    bottomStart = if (last) 16.dp else 0.dp,
    bottomEnd = if (last) 16.dp else 0.dp
)

@Composable
internal fun Modifier.commandGroupSlice(
    first: Boolean,
    last: Boolean,
    radiusDp: Dp = 16.dp,
): Modifier {
    val stroke = MaterialTheme.colorScheme.outlineVariant
    val shape = dialerGroupedShape(first, last)
    return this
        .clip(shape)
        .drawBehind {
            val s = 1.dp.toPx()
            val half = s / 2f
            val r = radiusDp.toPx()
            drawLine(stroke, Offset(half, if (first) r else 0f), Offset(half, if (last) size.height - r else size.height), s)
            drawLine(stroke, Offset(size.width - half, if (first) r else 0f), Offset(size.width - half, if (last) size.height - r else size.height), s)
            if (first && !last) {
                drawLine(stroke, Offset(r, half), Offset(size.width - r, half), s)
            }
            if (last && !first) {
                drawLine(stroke, Offset(r, size.height - half), Offset(size.width - r, size.height - half), s)
            }
            if (!last) {
                val inset = 14.dp.toPx()
                drawLine(stroke, Offset(inset, size.height - half), Offset(size.width - inset, size.height - half), s)
            }
        }
        .then(if (first && last) Modifier.border(1.dp, stroke, shape) else Modifier)
}

@Composable
internal fun rememberAnimatedGroupedShape(first: Boolean, last: Boolean, expanded: Boolean): RoundedCornerShape {
    val spec = tween<Dp>(durationMillis = 180)
    val top by animateDpAsState(if (first || expanded) 16.dp else 0.dp, spec, label = "group top")
    val bottom by animateDpAsState(if (last || expanded) 16.dp else 0.dp, spec, label = "group bottom")
    return RoundedCornerShape(topStart = top, topEnd = top, bottomStart = bottom, bottomEnd = bottom)
}

internal enum class CallerBadgeTone {
    Error,
    Warning,
    Verified,
    Neutral
}

@Composable
internal fun ExpressiveStatusBadge(
    text: String,
    tone: CallerBadgeTone,
    modifier: Modifier = Modifier,
    icon: DialerSymbol? = null
) {
    val dark = isSystemInDarkTheme()
    val monochrome = LocalMonochromeTheme.current
    val colors = MaterialTheme.colorScheme
    val (container, foreground) = when {
        monochrome && tone != CallerBadgeTone.Error -> colors.surfaceContainerHigh to colors.onSurfaceVariant
        tone == CallerBadgeTone.Error -> colors.errorContainer to colors.error
        tone == CallerBadgeTone.Warning -> if (dark) Color(0xFF38290A) to Color(0xFFFBBF24) else Color(0xFFFFF3D6) to Color(0xFF9A6200)
        tone == CallerBadgeTone.Verified -> if (dark) Color(0xFF0F3320) to Color(0xFF34C759) else Color(0xFFE1F4E6) to Color(0xFF1B8A3E)
        else -> colors.surfaceContainerHigh to colors.onSurfaceVariant
    }
    Surface(
        modifier,
        shape = RoundedCornerShape(7.dp),
        color = container,
        contentColor = foreground,
    ) {
        Row(
            Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) Symbol(icon, modifier = Modifier.size(12.dp))
            Text(
                text.uppercase(),
                fontFamily = FontFamily.Monospace,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp,
                maxLines = 1,
            )
        }
    }
}

@Composable
internal fun <T> ExpressiveChoiceGroup(
    values: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    onSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    scrollable: Boolean = false
) {
    val haptic = LocalHapticFeedback.current
    val colors = MaterialTheme.colorScheme
    val containerModifier = if (scrollable) modifier.horizontalScroll(rememberScrollState()) else modifier
    Surface(
        modifier = containerModifier,
        shape = RoundedCornerShape(11.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Row(
            Modifier.selectableGroup().padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            values.forEach { value ->
                val isSelected = value == selected
                val interaction = remember { MutableInteractionSource() }
                val container by animateColorAsState(
                    if (isSelected) colors.primary else Color.Transparent,
                    tween(150),
                    label = "choice bg"
                )
                val content by animateColorAsState(
                    if (isSelected) colors.onPrimary else colors.onSurfaceVariant,
                    tween(150),
                    label = "choice fg"
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = container,
                    contentColor = content
                ) {
                    Row(
                        Modifier
                            .heightIn(min = 34.dp)
                            .selectable(
                                selected = isSelected,
                                interactionSource = interaction,
                                indication = LocalIndication.current,
                                role = Role.RadioButton,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelected(value)
                                }
                            )
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            label(value),
                            maxLines = 1,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun DialerEmblem(symbol: DialerSymbol, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier,
        shape = RoundedCornerShape(12.dp),
        color = colors.surfaceContainerHigh,
        contentColor = colors.onSurface,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Symbol(symbol, modifier = Modifier.fillMaxSize(.46f))
        }
    }
}

@Composable
fun ExpressiveTile(
    onClick: () -> Unit, modifier: Modifier = Modifier, selected: Boolean = false,
    enabled: Boolean = true, onLongClick: (() -> Unit)? = null,
    interactionSource: MutableInteractionSource? = null,
    highlightOnPress: Boolean = false, onLongClickLabel: String? = null,
    restingRadius: Dp = 14.dp,
    selectedRadius: Dp = 14.dp,
    pressedRadius: Dp = 12.dp,
    shadowElevation: Dp = 0.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
    color: Color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
    contentColor: Color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
    content: @Composable RowScope.() -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val interaction = interactionSource ?: remember { MutableInteractionSource() }
    val pressed by produceState(false, interaction, enabled) {
        value = false
        if (enabled) {
            interaction.interactions.filterIsInstance<PressInteraction>().collectLatest { event ->
                when (event) {
                    is PressInteraction.Press -> value = true
                    is PressInteraction.Release -> {
                        delay(90)
                        value = false
                    }
                    is PressInteraction.Cancel -> value = false
                }
            }
        }
    }
    val scale by animateFloatAsState(if (pressed) .96f else 1f, tween(110), label = "press")
    val radius by animateDpAsState(if (pressed) pressedRadius else if (selected) selectedRadius else restingRadius,
        tween(110), label = "shape")
    val background by animateColorAsState(if (pressed && highlightOnPress) colors.primary else color,
        tween(120), label = "tile color")
    val foreground by animateColorAsState(if (pressed && highlightOnPress) colors.onPrimary else contentColor,
        tween(120), label = "tile content")
    val haptic = LocalHapticFeedback.current
    val useBorder = color == colors.surfaceContainerHigh || color == colors.surfaceContainerLow
    Surface(
        modifier.graphicsLayer { scaleX = scale; scaleY = scale; alpha = if (enabled) 1f else .42f },
        shape = RoundedCornerShape(radius),
        color = background,
        contentColor = foreground,
        border = if (useBorder && !selected) BorderStroke(1.dp, colors.outlineVariant) else null,
        shadowElevation = shadowElevation,
    ) {
        Row(Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .combinedClickable(enabled = enabled, interactionSource = interaction,
                indication = LocalIndication.current, role = Role.Button,
                onLongClick = onLongClick, onLongClickLabel = onLongClickLabel, onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onClick()
                }).padding(contentPadding),
            horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
            content = content)
    }
}

data class DialerNavItem(
    val index: Int,
    val key: String,
    val label: String,
    val icon: DialerSymbol
)

@Composable
fun FloatingDialerBar(
    selected: Int,
    labels: List<String>,
    onSelect: (Int) -> Unit,
    compact: Boolean = false,
    hiddenItems: Set<String> = emptySet(),
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val items = listOf(
        DialerNavItem(0, "recents", labels.getOrElse(0) { "" }, DialerSymbol.History),
        DialerNavItem(1, "speed_dial", labels.getOrElse(1) { "" }, DialerSymbol.Keypad),
        DialerNavItem(2, "favorites", labels.getOrElse(2) { "" }, DialerSymbol.Star),
        DialerNavItem(3, "contacts", labels.getOrElse(3) { "" }, DialerSymbol.People),
        DialerNavItem(4, "voicemail", labels.getOrElse(4) { "" }, DialerSymbol.Voicemail)
    )
    val visibleItems = items.filter { it.key !in hiddenItems && it.index.toString() !in hiddenItems }
    val haptic = LocalHapticFeedback.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = modifier
            .widthIn(max = if (compact) 288.dp else 440.dp)
            .animateContentSize(tween(180))
    ) {
        Row(
            Modifier.padding(5.dp).selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            visibleItems.forEach { navItem ->
                val active = selected == navItem.index
                val interaction = remember { MutableInteractionSource() }
                val pressed by interaction.collectIsPressedAsState()
                val scale by animateFloatAsState(if (pressed) .95f else 1f, tween(110), label = "nav press")
                val weight by animateFloatAsState(if (active && !compact) 1.9f else 1f, tween(180), label = "nav width")
                val bg by animateColorAsState(if (active) colors.primary else Color.Transparent, tween(150), label = "nav color")
                val fg by animateColorAsState(if (active) colors.onPrimary else colors.onSurfaceVariant, tween(150), label = "nav fg")
                Row(
                    Modifier.weight(weight).heightIn(min = 48.dp)
                        .graphicsLayer { scaleX = scale; scaleY = scale }
                        .clip(RoundedCornerShape(13.dp))
                        .background(bg)
                        .selectable(
                            active,
                            interactionSource = interaction,
                            indication = LocalIndication.current,
                            role = Role.Tab,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelect(navItem.index)
                            }
                        )
                        .semantics { contentDescription = navItem.label }
                        .padding(horizontal = if (active && !compact) 8.dp else 4.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CompositionLocalProvider(LocalContentColor provides fg) {
                        Symbol(navItem.icon, modifier = Modifier.size(20.dp))
                        AnimatedVisibility(
                            !compact && active,
                            enter = fadeIn(tween(130)) + expandHorizontally(tween(160)),
                            exit = fadeOut(tween(100)) + shrinkHorizontally(tween(130))
                        ) {
                            Text(
                                navItem.label,
                                Modifier.padding(start = 6.dp).clearAndSetSemantics {},
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveLoading(label: String) {
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxWidth().padding(48.dp).semantics { liveRegion = LiveRegionMode.Polite },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = colors.surfaceContainerLow,
            border = BorderStroke(1.dp, colors.outlineVariant),
        ) {
            LoadingIndicator(Modifier.padding(12.dp).size(48.dp), color = colors.primary)
        }
        Text(label, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
    }
}

@Composable
fun ContactAvatar(name: String, modifier: Modifier = Modifier, large: Boolean = false, number: String = "") {
    val photo = rememberCallerPhoto(number, if (large) 256 else 128)
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(if (large) 22.dp else 12.dp)
    Surface(
        modifier.size(if (large) 92.dp else 40.dp),
        shape = shape,
        color = colors.surfaceContainerHigh,
        contentColor = colors.onSurface,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (photo != null) Image(photo, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            else Text(
                name.trim().firstOrNull()?.uppercase() ?: "?",
                style = if (large) MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold)
                else MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}
