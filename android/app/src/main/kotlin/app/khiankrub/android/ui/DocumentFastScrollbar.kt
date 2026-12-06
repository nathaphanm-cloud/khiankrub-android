// Copyright 2026 KhianKrub Android Contributors
// Licensed under the Apache License, Version 2.0

package app.khiankrub.android.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FirstPage
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.LastPage
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import uniffi.khiankrub_ffi.PageSizeInfo
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Exact cumulative Y-offset layout of every page in the document LazyColumn.
 * Supports smooth 1:1 fast-scrolling across hundreds of pages, including mixed portrait/landscape sizes.
 */
internal class PageScrollLayout(
    val pageTopsPx: FloatArray,
    val pageHeightsPx: FloatArray,
    val totalHeightPx: Float,
    val verticalPaddingPx: Float,
) {
    val pageCount: Int get() = pageHeightsPx.size

    /** Maps a continuous scroll fraction `[0f, 1f]` to `(pageIndex, scrollOffsetPx)` for `LazyListState.scrollToItem`. */
    fun fractionToPageAndOffset(fraction: Float, viewportHeightPx: Float): Pair<Int, Int> {
        if (pageCount <= 0) return 0 to 0
        val f = fraction.coerceIn(0f, 1f)
        val maxScroll = (totalHeightPx - viewportHeightPx).coerceAtLeast(0f)
        val targetY = f * maxScroll
        // Binary search the last page whose top <= targetY (relative to contentPadding top).
        val contentY = (targetY - verticalPaddingPx).coerceAtLeast(0f)
        var lo = 0
        var hi = pageCount - 1
        while (lo < hi) {
            val mid = (lo + hi + 1) ushr 1
            if (pageTopsPx[mid] <= contentY) lo = mid else hi = mid - 1
        }
        val offsetInItem = (contentY - pageTopsPx[lo]).roundToInt().coerceAtLeast(0)
        return lo to offsetInItem
    }

    /** Maps the current `LazyListState` scroll position back to `[0f, 1f]`. */
    fun positionToFraction(
        firstIndex: Int,
        firstOffsetPx: Int,
        canScrollBackward: Boolean,
        canScrollForward: Boolean,
        viewportHeightPx: Float,
    ): Float {
        if (pageCount <= 0) return 0f
        if (!canScrollBackward) return 0f
        if (!canScrollForward) return 1f
        val maxScroll = (totalHeightPx - viewportHeightPx).coerceAtLeast(1f)
        val idx = firstIndex.coerceIn(0, pageCount - 1)
        val currentY = verticalPaddingPx + pageTopsPx[idx] + firstOffsetPx.coerceAtLeast(0)
        return (currentY / maxScroll).coerceIn(0f, 1f)
    }

    companion object {
        fun build(
            pages: List<PageSizeInfo>,
            containerWidthPx: Float,
            horizontalMarginPx: Float,
            userZoom: Float,
            verticalPaddingPx: Float,
            itemSpacingPx: Float,
        ): PageScrollLayout {
            val n = pages.size
            val tops = FloatArray(n)
            val heights = FloatArray(n)
            var y = 0f
            val availW = (containerWidthPx - horizontalMarginPx).coerceAtLeast(100f)
            for (i in 0 until n) {
                val p = pages[i]
                val fitScale = availW / p.widthPt.coerceAtLeast(1f)
                val h = (p.heightPt * fitScale * userZoom).coerceAtLeast(40f)
                tops[i] = y
                heights[i] = h
                y += h + if (i + 1 < n) itemSpacingPx else 0f
            }
            val total = y + verticalPaddingPx * 2f
            return PageScrollLayout(tops, heights, total, verticalPaddingPx)
        }
    }
}

/**
 * Returns the 0-based page index currently centered in the document viewport.
 */
internal fun computeViewedPageIndex(listState: LazyListState, pageCount: Int): Int {
    if (pageCount <= 1) return 0
    val info = listState.layoutInfo
    val vis = info.visibleItemsInfo
    if (vis.isEmpty()) return listState.firstVisibleItemIndex.coerceIn(0, pageCount - 1)
    val midY = (info.viewportStartOffset + info.viewportEndOffset) / 2
    val centered = vis.minByOrNull { item ->
        val itemCenter = item.offset + item.size / 2
        abs(itemCenter - midY)
    }
    return (centered?.index ?: listState.firstVisibleItemIndex).coerceIn(0, pageCount - 1)
}

/**
 * Draggable right-edge fast-scroll handle with live floating page badge (`หน้า X / Y`).
 * Designed for effortless navigation across 100+ page documents without obstructing reading or editing.
 */
@Composable
internal fun DocumentFastScrollbarOverlay(
    listState: LazyListState,
    pages: List<PageSizeInfo>,
    containerWidthPx: Float,
    horizontalMarginPx: Float,
    userZoom: Float,
    darkPage: Boolean,
    onFastScrollingChanged: (Boolean) -> Unit,
    onOpenGoToPage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val verticalPaddingPx = with(density) { 14.dp.toPx() }
    val itemSpacingPx = with(density) { 12.dp.toPx() }
    val trackTopPadPx = with(density) { 12.dp.toPx() }
    val trackBottomPadPx = with(density) { 12.dp.toPx() }
    val thumbHeightDp = 54.dp
    val thumbHeightPx = with(density) { thumbHeightDp.toPx() }
    val bubbleHeightPx = with(density) { 36.dp.toPx() }

    val scrollLayout = remember(pages, containerWidthPx, horizontalMarginPx, userZoom, verticalPaddingPx, itemSpacingPx) {
        PageScrollLayout.build(
            pages = pages,
            containerWidthPx = containerWidthPx,
            horizontalMarginPx = horizontalMarginPx,
            userZoom = userZoom,
            verticalPaddingPx = verticalPaddingPx,
            itemSpacingPx = itemSpacingPx,
        )
    }
    val curScrollLayout by rememberUpdatedState(scrollLayout)
    val curOnFastScrollingChanged by rememberUpdatedState(onFastScrollingChanged)

    var overlayHeightPx by remember { mutableIntStateOf(0) }
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }
    var dragTargetPageIdx by remember { mutableIntStateOf(0) }
    var showBubble by remember { mutableStateOf(false) }

    val canScroll by remember(pages.size) {
        derivedStateOf {
            pages.size > 1 || listState.canScrollForward || listState.canScrollBackward
        }
    }

    val listFraction by remember(scrollLayout, overlayHeightPx) {
        derivedStateOf {
            val vpH = overlayHeightPx.toFloat().coerceAtLeast(1f)
            scrollLayout.positionToFraction(
                firstIndex = listState.firstVisibleItemIndex,
                firstOffsetPx = listState.firstVisibleItemScrollOffset,
                canScrollBackward = listState.canScrollBackward,
                canScrollForward = listState.canScrollForward,
                viewportHeightPx = vpH,
            )
        }
    }

    val viewedPageIdx by remember(pages.size) {
        derivedStateOf { computeViewedPageIndex(listState, pages.size) }
    }

    // Keep the page badge briefly visible while scrolling or after releasing the drag handle.
    LaunchedEffect(isDragging, listState.isScrollInProgress) {
        if (isDragging || listState.isScrollInProgress) {
            showBubble = true
        } else if (showBubble) {
            delay(1800L)
            showBubble = false
        }
    }

    if (!canScroll) return

    val activeFraction = if (isDragging) dragFraction else listFraction
    val activeAlpha by animateFloatAsState(
        targetValue = if (isDragging || listState.isScrollInProgress || showBubble) 1f else 0.56f,
        animationSpec = tween(durationMillis = 180),
        label = "fastScrollAlpha",
    )

    val usableTrackPx = (overlayHeightPx.toFloat() - trackTopPadPx - trackBottomPadPx - thumbHeightPx).coerceAtLeast(1f)
    val thumbTopPx = (trackTopPadPx + activeFraction * usableTrackPx).roundToInt()
    val bubbleTopPx = (thumbTopPx + (thumbHeightPx - bubbleHeightPx) / 2f)
        .coerceIn(trackTopPadPx, (overlayHeightPx.toFloat() - trackBottomPadPx - bubbleHeightPx).coerceAtLeast(trackTopPadPx))
        .roundToInt()

    val displayedPage = ((if (isDragging) dragTargetPageIdx else viewedPageIdx) + 1).coerceIn(1, pages.size.coerceAtLeast(1))
    val totalPages = pages.size.coerceAtLeast(1)

    val curActiveFraction by rememberUpdatedState(activeFraction)
    val curOverlayHeightPx by rememberUpdatedState(overlayHeightPx)

    Box(
        modifier = modifier
            .fillMaxHeight()
            .onSizeChanged { sz ->
                if (sz.height > 0 && sz.height != overlayHeightPx) {
                    overlayHeightPx = sz.height
                }
            },
        contentAlignment = Alignment.TopEnd,
    ) {
        // Floating page indicator bubble to the left of the handle (clickable to open Go To Page!)
        AnimatedVisibility(
            visible = (isDragging || showBubble) && totalPages > 1,
            enter = fadeIn(tween(120)),
            exit = fadeOut(tween(260)),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 44.dp)
                .offset { IntOffset(0, bubbleTopPx) },
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = KhianKrubColors.BandNavyDark.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, KhianKrubColors.BandGold.copy(alpha = 0.65f)),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .height(36.dp)
                    .clickable(onClick = onOpenGoToPage),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "หน้า $displayedPage",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = KhianKrubColors.BandGold,
                    )
                    Text(
                        text = "/ $totalPages",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.9f),
                    )
                }
            }
        }

        // Right-edge slim touch gutter + track + tactile drag capsule
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(36.dp)
                .alpha(activeAlpha)
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                        down.consume()

                        val h = curOverlayHeightPx.toFloat().coerceAtLeast(1f)
                        val usable = (h - trackTopPadPx - trackBottomPadPx - thumbHeightPx).coerceAtLeast(1f)
                        val curThumbTop = trackTopPadPx + curActiveFraction * usable

                        val hitThumb = down.position.y in (curThumbTop - 20f)..(curThumbTop + thumbHeightPx + 20f)
                        val grabOffset = if (hitThumb) {
                            down.position.y - curThumbTop
                        } else {
                            thumbHeightPx / 2f
                        }

                        isDragging = true
                        curOnFastScrollingChanged(true)

                        fun applyY(pointerY: Float) {
                            val nextFrac = ((pointerY - grabOffset - trackTopPadPx) / usable).coerceIn(0f, 1f)
                            dragFraction = nextFrac
                            val (targetPage, targetOffset) = curScrollLayout.fractionToPageAndOffset(nextFrac, h)
                            dragTargetPageIdx = targetPage
                            scope.launch {
                                listState.scrollToItem(targetPage, targetOffset)
                            }
                        }

                        // If user tapped outside the thumb on the track, jump immediately!
                        if (!hitThumb) {
                            applyY(down.position.y)
                        } else {
                            dragFraction = curActiveFraction
                            val (p, _) = curScrollLayout.fractionToPageAndOffset(curActiveFraction, h)
                            dragTargetPageIdx = p
                        }

                        try {
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) {
                                    change.consume()
                                    break
                                }
                                change.consume()
                                applyY(change.position.y)
                            }
                        } finally {
                            isDragging = false
                            curOnFastScrollingChanged(false)
                        }
                    }
                },
            contentAlignment = Alignment.TopEnd,
        ) {
            // Subtle vertical track bar along the right edge
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(top = 14.dp, bottom = 14.dp, end = 6.dp)
                    .width(if (isDragging) 5.dp else 3.5.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(
                        when {
                            isDragging -> KhianKrubColors.BandNavy.copy(alpha = 0.42f)
                            darkPage -> Color.White.copy(alpha = 0.18f)
                            else -> Color.Black.copy(alpha = 0.13f)
                        }
                    ),
            )

            // Tactile draggable capsule handle (ปุ่มสไลด์ด้านข้าง)
            Surface(
                shape = RoundedCornerShape(topStart = 20.dp, bottomStart = 20.dp, topEnd = 8.dp, bottomEnd = 8.dp),
                color = if (isDragging) KhianKrubColors.BandNavy else KhianKrubColors.BandNavy.copy(alpha = 0.90f),
                border = BorderStroke(
                    width = if (isDragging) 1.5.dp else 1.dp,
                    color = if (isDragging) KhianKrubColors.BandGold else Color.White.copy(alpha = 0.35f),
                ),
                shadowElevation = if (isDragging) 8.dp else 4.dp,
                modifier = Modifier
                    .offset { IntOffset(0, thumbTopPx) }
                    .padding(end = 2.dp)
                    .width(28.dp)
                    .height(thumbHeightDp),
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.UnfoldMore,
                        contentDescription = "เลื่อนหน้าเอกสารขึ้นลง",
                        tint = KhianKrubColors.BandGold,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

/**
 * Quick "Go To Page" dialog with numeric input, interactive slider, and instant First / Prev / Next / Last buttons.
 */
@Composable
internal fun GoToPageDialog(
    currentPageOneBased: Int,
    pageCount: Int,
    onJumpToPage: (pageIndexZeroBased: Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val safeTotal = pageCount.coerceAtLeast(1)
    val clampedCurrent = currentPageOneBased.coerceIn(1, safeTotal)
    var inputText by remember(clampedCurrent, safeTotal) { mutableStateOf(clampedCurrent.toString()) }
    var sliderPage by remember(clampedCurrent, safeTotal) { mutableFloatStateOf(clampedCurrent.toFloat()) }

    fun submitInput() {
        val parsed = inputText.trim().toIntOrNull()
        val target = (parsed ?: sliderPage.roundToInt()).coerceIn(1, safeTotal)
        onJumpToPage(target - 1)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("ข้ามไปยังหน้า", fontWeight = FontWeight.Bold)
                Text(
                    text = "ทั้งหมด $safeTotal หน้า",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { raw ->
                        val digits = raw.filter { it.isDigit() }.take(5)
                        inputText = digits
                        digits.toIntOrNull()?.let { n ->
                            sliderPage = n.coerceIn(1, safeTotal).toFloat()
                        }
                    },
                    label = { Text("ระบุเลขหน้า (1–$safeTotal)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Go,
                    ),
                    keyboardActions = KeyboardActions(onGo = { submitInput() }),
                    modifier = Modifier.fillMaxWidth(),
                )

                if (safeTotal > 1) {
                    Column {
                        Slider(
                            value = sliderPage.coerceIn(1f, safeTotal.toFloat()),
                            onValueChange = { v ->
                                sliderPage = v
                                inputText = v.roundToInt().coerceIn(1, safeTotal).toString()
                            },
                            valueRange = 1f..safeTotal.toFloat(),
                            colors = SliderDefaults.colors(
                                thumbColor = KhianKrubColors.BandNavy,
                                activeTrackColor = KhianKrubColors.BandNavy,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("หน้า 1", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                "หน้า ${sliderPage.roundToInt()}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text("หน้า $safeTotal", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                // Instant jump shortcuts: First / Prev / Next / Last
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    OutlinedButton(
                        onClick = { onJumpToPage(0) },
                        enabled = clampedCurrent > 1,
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Default.FirstPage, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(2.dp))
                        Text("หน้าแรก", style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(
                        onClick = { onJumpToPage(safeTotal - 1) },
                        enabled = clampedCurrent < safeTotal,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("หน้าสุดท้าย", style = MaterialTheme.typography.labelSmall)
                        Spacer(Modifier.width(2.dp))
                        Icon(Icons.Default.LastPage, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    OutlinedButton(
                        onClick = { onJumpToPage((clampedCurrent - 2).coerceAtLeast(0)) },
                        enabled = clampedCurrent > 1,
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Default.KeyboardArrowLeft, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text("หน้าก่อน", style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(
                        onClick = { onJumpToPage(clampedCurrent.coerceAtMost(safeTotal - 1)) },
                        enabled = clampedCurrent < safeTotal,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("หน้าถัดไป", style = MaterialTheme.typography.labelSmall)
                        Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { submitInput() },
                colors = ButtonDefaults.buttonColors(containerColor = KhianKrubColors.BandNavy),
            ) {
                Text("ไปที่หน้านี้", color = Color.White, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("ยกเลิก")
            }
        },
    )
}
