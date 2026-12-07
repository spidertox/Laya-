/**
 * Laya Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.laya.music.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.laya.music.R
import com.laya.music.ui.component.ChipsRow
import com.laya.music.ui.ios.compat.FilterChip
import com.laya.music.ui.ios.compat.Icon
import com.laya.music.ui.ios.compat.Text
import com.laya.music.ui.theme.rememberArtworkTint
import com.laya.music.viewmodels.FeedMood
import com.music.innertube.pages.HomePage

/** "Refresh" pill followed by YouTube Music's own chips or built-in [FeedMood] chips. */
@Composable
internal fun HomeFeedFilterRow(
    moodChips: List<HomePage.Chip>,
    selectedChip: HomePage.Chip?,
    onSelected: (HomePage.Chip?) -> Unit,
    scrollState: ScrollState,
    modifier: Modifier = Modifier,
    sideInset: androidx.compose.ui.unit.Dp = 0.dp,
    showMoodFilters: Boolean = true,
    selectedPresetMood: FeedMood? = null,
    onPresetMoodSelected: ((FeedMood?) -> Unit)? = null,
    isRefreshing: Boolean = false,
    onRefresh: (() -> Unit)? = null,
) {
    val haptic = LocalHapticFeedback.current
    val refreshPill: (@Composable androidx.compose.foundation.layout.RowScope.() -> Unit)? =
        onRefresh?.let { triggerRefresh ->
            {
                MoodRefreshPill(
                    label = stringResource(R.string.refresh_feed),
                    isRefreshing = isRefreshing,
                    selected = isRefreshing,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        triggerRefresh()
                    },
                )
            }
        }

    if (moodChips.isNotEmpty()) {
        ChipsRow(
            chips = listOf<Pair<HomePage.Chip?, String>>(null to stringResource(R.string.filter_all)) +
                moodChips.map { it to it.title },
            currentValue = selectedChip,
            onValueUpdate = onSelected,
            modifier = modifier,
            scrollState = scrollState,
            sideInset = sideInset,
            leadingContent = refreshPill,
        )
    } else if (showMoodFilters && onPresetMoodSelected != null) {
        ChipsRow(
            chips = listOf<Pair<FeedMood?, String>>(null to stringResource(R.string.filter_all)) +
                FeedMood.entries.map { it to stringResource(it.labelRes) },
            currentValue = selectedPresetMood,
            onValueUpdate = onPresetMoodSelected,
            modifier = modifier,
            scrollState = scrollState,
            sideInset = sideInset,
            leadingContent = refreshPill,
        )
    } else if (refreshPill != null) {
        ChipsRow(
            chips = emptyList<Pair<Unit, String>>(),
            currentValue = Unit,
            onValueUpdate = {},
            modifier = modifier,
            scrollState = scrollState,
            sideInset = sideInset,
            leadingContent = refreshPill,
        )
    }
}

/** Pill with a rotating refresh glyph used in the Home filter bar and Mood Mix shelf. */
@Composable
internal fun MoodRefreshPill(
    label: String,
    isRefreshing: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
) {
    val rotation = if (isRefreshing) {
        val transition = rememberInfiniteTransition(label = "refreshSpin")
        val angle by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 850, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "refreshAngle",
        )
        angle
    } else {
        0f
    }

    FilterChip(
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        leadingIcon = {
            Icon(
                painter = painterResource(R.drawable.refresh),
                contentDescription = null,
                modifier = Modifier
                    .size(16.dp)
                    .graphicsLayer { rotationZ = rotation },
            )
        },
        label = { Text(label) },
    )
}

/**
 * The image YouTube Music pairs with a chip, pinned to the top and fading through its own
 * tone into the page. [scrolledPx] fades it out and drifts it up as the feed scrolls.
 */
@Composable
internal fun HomeChipBackdrop(url: String?, fadeTo: Color, scrolledPx: () -> Float) {
    Crossfade(targetState = url, label = "homeChipBackdrop") { current ->
        if (current == null) return@Crossfade
        val artTone = rememberArtworkTint(current).firstOrNull() ?: fadeTo
        // Light pages keep dark text, so the veil leans toward the page colour to stay readable.
        val tone = if (fadeTo.luminance() < 0.5f) artTone else lerp(artTone, fadeTo, 0.6f)
        Box(
            Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.7f)
                .graphicsLayer {
                    val scrolled = scrolledPx()
                    alpha = (1f - scrolled / size.height).coerceIn(0f, 1f)
                    translationY = -scrolled / 2f
                },
        ) {
            AsyncImage(
                model = current,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier.matchParentSize(),
            )
            Box(
                Modifier.matchParentSize().background(
                    Brush.verticalGradient(
                        0f to tone.copy(alpha = 0.2f),
                        0.45f to tone.copy(alpha = 0.55f),
                        0.75f to tone,
                        1f to fadeTo,
                    ),
                ),
            )
        }
    }
}
