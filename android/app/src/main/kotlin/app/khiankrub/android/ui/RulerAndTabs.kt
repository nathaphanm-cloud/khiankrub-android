// Copyright 2026 KhianKrub Android Contributors
// Licensed under the Apache License, Version 2.0

package app.khiankrub.android.ui

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardTab
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import uniffi.khiankrub_ffi.RulerState
import uniffi.khiankrub_ffi.TabStopInfo
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

internal const val PT_PER_CM = 72f / 2.54f
internal const val PT_PER_INCH = 72f

internal val RULER_TAB_KINDS = listOf("left", "center", "right", "decimal", "bar")

internal fun nextTabKind(current: String): String {
    val idx = RULER_TAB_KINDS.indexOf(current)
    return RULER_TAB_KINDS[(idx + 1).coerceAtLeast(0) % RULER_TAB_KINDS.size]
}

internal fun tabKindThaiLabel(kind: String): String = when (kind) {
    "center" -> "แท็บกลาง"
    "right" -> "แท็บขวา"
    "decimal" -> "แท็บทศนิยม"
    "bar" -> "แท็บเส้นกั้น"
    else -> "แท็บซ้าย"
}

internal fun tabLeaderThaiLabel(leader: String): String = when (leader) {
    "dot" -> "จุด . . ."
    "hyphen" -> "ขีด ---"
    "underscore" -> "เส้นใต้ ___"
    "middleDot" -> "จุดกลาง ···"
    else -> "ไม่มีเส้นนำ"
}

internal fun formatRulerLength(pt: Float, useCm: Boolean): String {
    val v = if (useCm) pt / PT_PER_CM else pt / PT_PER_INCH
    val unit = if (useCm) "ซม." else "นิ้ว"
    return String.format(Locale.US, "%.2f %s", v, unit)
}

internal data class RulerGuideOverlay(
    val xViewportPx: Float,
    val label: String,
    val isDeleting: Boolean = false,
)

private sealed class ActiveRulerDrag {
    data class FirstLine(val absPosPt: Float) : ActiveRulerDrag()
    data class LeftIndent(val leftPt: Float) : ActiveRulerDrag()
    data class RightIndent(val rightPt: Float) : ActiveRulerDrag()
    data class MoveTab(
        val oldPosPt: Float,
        val currentPosPt: Float,
        val align: String,
        val leader: String,
        val droppedOff: Boolean,
    ) : ActiveRulerDrag()

    data class PlaceTab(
        val currentPosPt: Float,
        val align: String,
        val droppedOff: Boolean,
    ) : ActiveRulerDrag()
}

private fun DrawScope.drawTabGlyph(
    x: Float,
    baseY: Float,
    kind: String,
    rtl: Boolean,
    color: Color,
    strokePx: Float,
    sizePx: Float,
) {
    val foot = if (rtl) -sizePx else sizePx
    val stemTop = baseY - sizePx * 1.15f
    when (kind) {
        "left" -> {
            drawLine(color, Offset(x, stemTop), Offset(x, baseY), strokeWidth = strokePx, cap = StrokeCap.Square)
            drawLine(color, Offset(x, baseY), Offset(x + foot, baseY), strokeWidth = strokePx, cap = StrokeCap.Square)
        }
        "right" -> {
            drawLine(color, Offset(x, stemTop), Offset(x, baseY), strokeWidth = strokePx, cap = StrokeCap.Square)
            drawLine(color, Offset(x - foot, baseY), Offset(x, baseY), strokeWidth = strokePx, cap = StrokeCap.Square)
        }
        "center" -> {
            drawLine(color, Offset(x, stemTop), Offset(x, baseY), strokeWidth = strokePx, cap = StrokeCap.Square)
            drawLine(color, Offset(x - sizePx, baseY), Offset(x + sizePx, baseY), strokeWidth = strokePx, cap = StrokeCap.Square)
        }
        "decimal" -> {
            drawLine(color, Offset(x, stemTop), Offset(x, baseY), strokeWidth = strokePx, cap = StrokeCap.Square)
            drawLine(color, Offset(x - sizePx, baseY), Offset(x + sizePx, baseY), strokeWidth = strokePx, cap = StrokeCap.Square)
            drawCircle(color, radius = strokePx * 0.85f, center = Offset(x + foot * 0.65f, baseY - sizePx * 0.6f))
        }
        "bar" -> {
            drawLine(color, Offset(x, baseY - sizePx * 1.45f), Offset(x, baseY), strokeWidth = strokePx, cap = StrokeCap.Square)
        }
        else -> {
            drawLine(color, Offset(x, stemTop), Offset(x, baseY), strokeWidth = strokePx, cap = StrokeCap.Square)
            drawLine(color, Offset(x, baseY), Offset(x + foot, baseY), strokeWidth = strokePx, cap = StrokeCap.Square)
        }
    }
}

@Composable
internal fun HorizontalRulerBar(
    ruler: RulerState,
    displayScale: Float,
    pageLeftInViewportPx: Float,
    darkTheme: Boolean,
    readOnly: Boolean,
    useCm: Boolean,
    selectedTabKind: String,
    onCycleTabKind: () -> Unit,
    onToggleUnit: () -> Unit,
    onInsertTab: () -> Unit,
    onOpenTabsSheet: () -> Unit,
    onCloseRuler: () -> Unit,
    onCommitIndents: (leftPt: Float?, rightPt: Float?, firstLinePt: Float?) -> Unit,
    onCommitTabSet: (posPt: Float, align: String, leader: String) -> Unit,
    onCommitTabMove: (oldPosPt: Float, newPosPt: Float, align: String, leader: String) -> Unit,
    onCommitTabClear: (posPt: Float) -> Unit,
    onGuideChanged: (RulerGuideOverlay?) -> Unit,
) {
    val density = LocalDensity.current
    var activeDrag by remember { mutableStateOf<ActiveRulerDrag?>(null) }

    DisposableEffect(Unit) {
        onDispose { onGuideChanged(null) }
    }

    val curRuler by rememberUpdatedState(ruler)
    val curScale by rememberUpdatedState(displayScale.coerceAtLeast(0.1f))
    val curPageLeftPx by rememberUpdatedState(pageLeftInViewportPx)
    val curReadOnly by rememberUpdatedState(readOnly)
    val curUseCm by rememberUpdatedState(useCm)
    val curSelectedTabKind by rememberUpdatedState(selectedTabKind)
    val curOnCommitIndents by rememberUpdatedState(onCommitIndents)
    val curOnCommitTabSet by rememberUpdatedState(onCommitTabSet)
    val curOnCommitTabMove by rememberUpdatedState(onCommitTabMove)
    val curOnCommitTabClear by rememberUpdatedState(onCommitTabClear)
    val curOnGuideChanged by rememberUpdatedState(onGuideChanged)

    val unitPt = if (useCm) PT_PER_CM else PT_PER_INCH
    val snapStepPt = if (useCm) PT_PER_CM / 4f else PT_PER_INCH / 8f

    fun pagePtToPx(ptFromPageLeft: Float): Float = curPageLeftPx + ptFromPageLeft * curScale
    fun pxToPagePt(xPx: Float): Float = (xPx - curPageLeftPx) / curScale

    fun colDistToPx(distFromStartPt: Float, r: RulerState): Float {
        val pagePt = if (r.paraBidi) (r.colXPt + r.colWidthPt) - distFromStartPt else r.colXPt + distFromStartPt
        return pagePtToPx(pagePt)
    }

    fun pxToColDist(xPx: Float, r: RulerState): Float {
        val pagePt = pxToPagePt(xPx)
        return if (r.paraBidi) (r.colXPt + r.colWidthPt) - pagePt else pagePt - r.colXPt
    }

    fun snapVal(pt: Float, minPt: Float, maxPt: Float): Float {
        val step = if (curUseCm) PT_PER_CM / 4f else PT_PER_INCH / 8f
        val snapped = (pt / step).roundToInt() * step
        return snapped.coerceIn(minPt, maxPt.coerceAtLeast(minPt))
    }

    val barBg = if (darkTheme) Color(0xFF1A1D24) else Color(0xFFECEFF4)
    val marginShade = if (darkTheme) Color(0xFF282D38) else Color(0xFFD5DCE6)
    val textBg = if (darkTheme) Color(0xFF2F3542) else Color.White
    val tickColor = if (darkTheme) Color(0xFFA6B0C2) else Color(0xFF526074)
    val borderColor = if (darkTheme) Color(0xFF394150) else Color(0xFFC5CFDC)
    val handleFill = if (darkTheme) KhianKrubColors.BandGold else KhianKrubColors.BandNavy
    val handleStroke = if (darkTheme) Color(0xFF111827) else Color.White
    val tabColor = if (darkTheme) Color(0xFFF8FAFC) else Color(0xFF0F172A)

    val textPaint = remember(density, darkTheme) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            textSize = with(density) { 9.5.dp.toPx() }
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            color = tickColor.toArgb()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(barBg)
    ) {
        // Compact Ruler & Tab Controls Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (!readOnly) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (darkTheme) Color(0xFF272D3A) else Color.White,
                        border = BorderStroke(1.dp, borderColor),
                        modifier = Modifier
                            .height(26.dp)
                            .clickable(onClick = onCycleTabKind),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Canvas(modifier = Modifier.size(14.dp)) {
                                val cx = when (selectedTabKind) {
                                    "left" -> size.width * 0.32f
                                    "right" -> size.width * 0.68f
                                    else -> size.width * 0.5f
                                }
                                drawTabGlyph(
                                    x = cx,
                                    baseY = size.height * 0.82f,
                                    kind = selectedTabKind,
                                    rtl = false,
                                    color = tabColor,
                                    strokePx = 1.8.dp.toPx(),
                                    sizePx = 5.dp.toPx(),
                                )
                            }
                            Text(
                                text = tabKindThaiLabel(selectedTabKind),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Medium,
                                color = if (darkTheme) Color(0xFFE2E8F0) else Color(0xFF1E293B),
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (darkTheme) Color(0xFF272D3A) else Color.White,
                        border = BorderStroke(1.dp, borderColor),
                        modifier = Modifier
                            .height(26.dp)
                            .clickable(onClick = onInsertTab),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardTab,
                                contentDescription = "แทรกแท็บ",
                                tint = if (darkTheme) KhianKrubColors.BandGold else KhianKrubColors.BandNavy,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "Tab",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (darkTheme) Color(0xFFE2E8F0) else Color(0xFF1E293B),
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (darkTheme) Color(0xFF272D3A) else Color.White,
                        border = BorderStroke(1.dp, borderColor),
                        modifier = Modifier
                            .height(26.dp)
                            .clickable(onClick = onOpenTabsSheet),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = "ตั้งค่าแท็บและเยื้อง",
                                tint = if (darkTheme) Color(0xFF93C5FD) else KhianKrubColors.BandNavy,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "ตั้งค่าแท็บ",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (darkTheme) Color(0xFFE2E8F0) else Color(0xFF1E293B),
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                } else {
                    Text(
                        text = "ไม้บรรทัด (โหมดอ่านอย่างเดียว)",
                        style = MaterialTheme.typography.labelSmall,
                        color = tickColor,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (darkTheme) Color(0xFF272D3A) else Color.White,
                border = BorderStroke(1.dp, borderColor),
                modifier = Modifier
                    .height(26.dp)
                    .clickable(onClick = onToggleUnit),
            ) {
                Box(modifier = Modifier.padding(horizontal = 8.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = if (useCm) "ซม." else "นิ้ว",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (darkTheme) KhianKrubColors.BandGold else KhianKrubColors.BandNavy,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }

            IconButton(
                onClick = onCloseRuler,
                modifier = Modifier.size(26.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "ซ่อนไม้บรรทัด",
                    tint = tickColor,
                    modifier = Modifier.size(16.dp),
                )
            }
        }

        // Full-Width Interactive Ruler Scale aligned 1:1 with the document page underneath
        val hitSlopPx = with(density) { 20.dp.toPx() }
        val dropOffPx = with(density) { 30.dp.toPx() }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp)
                .clipToBounds()
                .pointerInput(readOnly) {
                    if (readOnly) return@pointerInput
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val r = curRuler
                        val h = size.height.toFloat()
                        val colW = r.colWidthPt.coerceAtLeast(36f)
                        val firstAbsPt = (r.indentLeftPt + r.indentFirstPt).coerceIn(0f, colW)
                        val firstX = colDistToPx(firstAbsPt, r)
                        val leftX = colDistToPx(r.indentLeftPt, r)
                        val rightX = colDistToPx(colW - r.indentRightPt, r)

                        val downX = down.position.x
                        val downY = down.position.y

                        val distFirst = abs(downX - firstX)
                        val distLeft = abs(downX - leftX)
                        val distRight = abs(downX - rightX)

                        // Hit priority: Indent handles first (upper half favors FirstLine, lower half favors Left/Right),
                        // then existing Tab Stops, otherwise place a new Tab Stop on the white text strip.
                        var drag: ActiveRulerDrag? = null
                        if (downY < h * 0.48f && distFirst <= hitSlopPx) {
                            drag = ActiveRulerDrag.FirstLine(firstAbsPt)
                        } else if (distRight <= hitSlopPx && distRight <= distLeft && distRight <= distFirst) {
                            drag = ActiveRulerDrag.RightIndent(r.indentRightPt)
                        } else if (distLeft <= hitSlopPx && (downY >= h * 0.45f || distLeft < distFirst)) {
                            drag = ActiveRulerDrag.LeftIndent(r.indentLeftPt)
                        } else if (distFirst <= hitSlopPx) {
                            drag = ActiveRulerDrag.FirstLine(firstAbsPt)
                        }

                        if (drag == null) {
                            val nearestTab = r.tabs
                                .map { t -> t to abs(downX - colDistToPx(t.posPt, r)) }
                                .filter { it.second <= hitSlopPx }
                                .minByOrNull { it.second }
                                ?.first
                            if (nearestTab != null) {
                                drag = ActiveRulerDrag.MoveTab(
                                    oldPosPt = nearestTab.posPt,
                                    currentPosPt = nearestTab.posPt,
                                    align = nearestTab.align,
                                    leader = nearestTab.leader,
                                    droppedOff = false,
                                )
                            }
                        }

                        if (drag == null) {
                            val rawDist = pxToColDist(downX, r)
                            if (rawDist in -4f..(colW + 4f)) {
                                val snapped = snapVal(rawDist, 0f, colW)
                                drag = ActiveRulerDrag.PlaceTab(
                                    currentPosPt = snapped,
                                    align = curSelectedTabKind,
                                    droppedOff = false,
                                )
                            }
                        }

                        if (drag == null) return@awaitEachGesture

                        fun publishGuide(d: ActiveRulerDrag) {
                            when (d) {
                                is ActiveRulerDrag.FirstLine -> curOnGuideChanged(
                                    RulerGuideOverlay(
                                        xViewportPx = colDistToPx(d.absPosPt, r),
                                        label = "เยื้องบรรทัดแรก ${formatRulerLength(d.absPosPt, curUseCm)}",
                                    )
                                )
                                is ActiveRulerDrag.LeftIndent -> curOnGuideChanged(
                                    RulerGuideOverlay(
                                        xViewportPx = colDistToPx(d.leftPt, r),
                                        label = "เยื้องซ้าย ${formatRulerLength(d.leftPt, curUseCm)}",
                                    )
                                )
                                is ActiveRulerDrag.RightIndent -> curOnGuideChanged(
                                    RulerGuideOverlay(
                                        xViewportPx = colDistToPx(colW - d.rightPt, r),
                                        label = "เยื้องขวา ${formatRulerLength(d.rightPt, curUseCm)}",
                                    )
                                )
                                is ActiveRulerDrag.MoveTab -> curOnGuideChanged(
                                    RulerGuideOverlay(
                                        xViewportPx = colDistToPx(d.currentPosPt, r),
                                        label = if (d.droppedOff) "ปล่อยเพื่อลบแท็บ" else "${tabKindThaiLabel(d.align)} ${formatRulerLength(d.currentPosPt, curUseCm)}",
                                        isDeleting = d.droppedOff,
                                    )
                                )
                                is ActiveRulerDrag.PlaceTab -> curOnGuideChanged(
                                    RulerGuideOverlay(
                                        xViewportPx = colDistToPx(d.currentPosPt, r),
                                        label = if (d.droppedOff) "ยกเลิกการวางแท็บ" else "วาง${tabKindThaiLabel(d.align)} ${formatRulerLength(d.currentPosPt, curUseCm)}",
                                        isDeleting = d.droppedOff,
                                    )
                                )
                            }
                        }

                        down.consume()
                        activeDrag = drag
                        publishGuide(drag)

                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) {
                                change.consume()
                                break
                            }
                            change.consume()
                            val px = change.position.x
                            val py = change.position.y
                            val rawDist = pxToColDist(px, r)
                            val off = py < -dropOffPx || py > h + dropOffPx

                            drag = when (val cur = drag!!) {
                                is ActiveRulerDrag.FirstLine -> {
                                    val snappedAbs = snapVal(rawDist, 0f, (colW - 18f).coerceAtLeast(0f))
                                    cur.copy(absPosPt = snappedAbs)
                                }
                                is ActiveRulerDrag.LeftIndent -> {
                                    val maxL = (colW - r.indentRightPt - 28f).coerceAtLeast(0f)
                                    val snappedL = snapVal(rawDist, 0f, maxL)
                                    cur.copy(leftPt = snappedL)
                                }
                                is ActiveRulerDrag.RightIndent -> {
                                    val maxR = (colW - r.indentLeftPt - 28f).coerceAtLeast(0f)
                                    val snappedR = snapVal(colW - rawDist, 0f, maxR)
                                    cur.copy(rightPt = snappedR)
                                }
                                is ActiveRulerDrag.MoveTab -> {
                                    val snappedPos = snapVal(rawDist, 0f, colW)
                                    cur.copy(currentPosPt = snappedPos, droppedOff = off)
                                }
                                is ActiveRulerDrag.PlaceTab -> {
                                    val snappedPos = snapVal(rawDist, 0f, colW)
                                    cur.copy(currentPosPt = snappedPos, droppedOff = off)
                                }
                            }
                            activeDrag = drag
                            publishGuide(drag!!)
                        }

                        val finalDrag = drag
                        activeDrag = null
                        curOnGuideChanged(null)

                        when (finalDrag) {
                            is ActiveRulerDrag.FirstLine -> {
                                val newFirstRel = finalDrag.absPosPt - r.indentLeftPt
                                if (abs(newFirstRel - r.indentFirstPt) > 0.25f) {
                                    curOnCommitIndents(null, null, newFirstRel)
                                }
                            }
                            is ActiveRulerDrag.LeftIndent -> {
                                if (abs(finalDrag.leftPt - r.indentLeftPt) > 0.25f) {
                                    curOnCommitIndents(finalDrag.leftPt, null, null)
                                }
                            }
                            is ActiveRulerDrag.RightIndent -> {
                                if (abs(finalDrag.rightPt - r.indentRightPt) > 0.25f) {
                                    curOnCommitIndents(null, finalDrag.rightPt, null)
                                }
                            }
                            is ActiveRulerDrag.MoveTab -> {
                                if (finalDrag.droppedOff) {
                                    curOnCommitTabClear(finalDrag.oldPosPt)
                                } else if (abs(finalDrag.currentPosPt - finalDrag.oldPosPt) > 0.5f) {
                                    curOnCommitTabMove(
                                        finalDrag.oldPosPt,
                                        finalDrag.currentPosPt,
                                        finalDrag.align,
                                        finalDrag.leader,
                                    )
                                }
                            }
                            is ActiveRulerDrag.PlaceTab -> {
                                if (!finalDrag.droppedOff) {
                                    curOnCommitTabSet(finalDrag.currentPosPt, finalDrag.align, "none")
                                }
                            }
                            null -> {}
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val h = size.height
                val barTop = 3.dp.toPx()
                val barBottom = h - 3.dp.toPx()
                val barHeight = (barBottom - barTop).coerceAtLeast(1f)
                val midY = barTop + barHeight / 2f

                val r = ruler
                val pageX0 = pagePtToPx(0f)
                val pageX1 = pagePtToPx(r.pageWidthPt)
                val colX0 = pagePtToPx(r.colXPt)
                val colX1 = pagePtToPx(r.colXPt + r.colWidthPt)

                // Shaded margins across the full page width
                drawRect(
                    color = marginShade,
                    topLeft = Offset(pageX0, barTop),
                    size = Size((pageX1 - pageX0).coerceAtLeast(0f), barHeight),
                )
                // Bright text column strip
                drawRect(
                    color = textBg,
                    topLeft = Offset(colX0, barTop),
                    size = Size((colX1 - colX0).coerceAtLeast(0f), barHeight),
                )
                // Subtle top/bottom border on page strip
                drawLine(borderColor, Offset(pageX0, barTop), Offset(pageX1, barTop), strokeWidth = 1.dp.toPx())
                drawLine(borderColor, Offset(pageX0, barBottom), Offset(pageX1, barBottom), strokeWidth = 1.dp.toPx())

                // Tick graduations & unit labels anchored at column start (0)
                val divs = if (useCm) 4 else 8
                val step = unitPt / divs
                val pxPerUnit = unitPt * displayScale
                val labelEvery = when {
                    pxPerUnit >= 24f -> 1
                    pxPerUnit >= 12f -> 2
                    else -> 5
                }
                val startPt = if (r.paraBidi) r.pageWidthPt - (r.colXPt + r.colWidthPt) else r.colXPt
                val minIdx = floor((-startPt) / step).toInt()
                val maxIdx = ceil((r.pageWidthPt - startPt) / step).toInt()
                val tickStroke = 1.dp.toPx()
                val smallTickHalf = 2.2.dp.toPx()
                val medTickHalf = 4.2.dp.toPx()
                val textBaseline = midY - (textPaint.ascent() + textPaint.descent()) / 2f

                for (i in minIdx..maxIdx) {
                    val distPt = i * step
                    val pagePt = startPt + distPt
                    if (pagePt < -0.5f || pagePt > r.pageWidthPt + 0.5f) continue
                    val x = colDistToPx(distPt, r)
                    if (x < -20f || x > size.width + 20f) continue
                    if (i % divs == 0) {
                        val unitNum = i / divs
                        if (unitNum != 0 && abs(unitNum) % labelEvery == 0) {
                            drawContext.canvas.nativeCanvas.drawText(
                                abs(unitNum).toString(),
                                x,
                                textBaseline,
                                textPaint,
                            )
                        }
                    } else if (i % (divs / 2) == 0) {
                        drawLine(tickColor, Offset(x, midY - medTickHalf), Offset(x, midY + medTickHalf), strokeWidth = tickStroke)
                    } else if (pxPerUnit >= 22f) {
                        drawLine(tickColor.copy(alpha = 0.65f), Offset(x, midY - smallTickHalf), Offset(x, midY + smallTickHalf), strokeWidth = tickStroke)
                    }
                }

                // Subtle Word-style default tab stop marks along bottom edge past last custom tab
                val defTab = r.defaultTabPt.coerceAtLeast(6f)
                val lastCustomTab = r.tabs.maxOfOrNull { it.posPt } ?: 0f
                var dt = (floor(lastCustomTab / defTab) + 1f) * defTab
                val defTickH = 2.8.dp.toPx()
                while (dt < r.colWidthPt - 1f) {
                    val tx = colDistToPx(dt, r)
                    drawLine(
                        color = tickColor.copy(alpha = 0.55f),
                        start = Offset(tx, barBottom),
                        end = Offset(tx, barBottom + defTickH),
                        strokeWidth = 1.dp.toPx(),
                    )
                    dt += defTab
                }

                // Custom Tab Stops
                val draggingOldPos = (activeDrag as? ActiveRulerDrag.MoveTab)?.oldPosPt
                val tabStrokePx = 1.7.dp.toPx()
                val tabSizePx = 5.5.dp.toPx()
                for (tab in r.tabs) {
                    if (draggingOldPos != null && abs(tab.posPt - draggingOldPos) < 0.25f) continue
                    val tx = colDistToPx(tab.posPt, r)
                    drawTabGlyph(tx, barBottom - 1.dp.toPx(), tab.align, r.paraBidi, tabColor, tabStrokePx, tabSizePx)
                }

                // Preview dragged/new Tab Stop
                when (val d = activeDrag) {
                    is ActiveRulerDrag.MoveTab -> if (!d.droppedOff) {
                        val tx = colDistToPx(d.currentPosPt, r)
                        drawTabGlyph(tx, barBottom - 1.dp.toPx(), d.align, r.paraBidi, KhianKrubColors.BandGold, tabStrokePx * 1.25f, tabSizePx * 1.1f)
                    }
                    is ActiveRulerDrag.PlaceTab -> if (!d.droppedOff) {
                        val tx = colDistToPx(d.currentPosPt, r)
                        drawTabGlyph(tx, barBottom - 1.dp.toPx(), d.align, r.paraBidi, KhianKrubColors.BandGold, tabStrokePx * 1.25f, tabSizePx * 1.1f)
                    }
                    else -> {}
                }

                // Paragraph Indent Markers (live preview during drag)
                val effLeftPt = (activeDrag as? ActiveRulerDrag.LeftIndent)?.leftPt ?: r.indentLeftPt
                val effRightPt = (activeDrag as? ActiveRulerDrag.RightIndent)?.rightPt ?: r.indentRightPt
                val effFirstAbsPt = when (val d = activeDrag) {
                    is ActiveRulerDrag.FirstLine -> d.absPosPt
                    is ActiveRulerDrag.LeftIndent -> d.leftPt + r.indentFirstPt
                    else -> r.indentLeftPt + r.indentFirstPt
                }

                val firstX = colDistToPx(effFirstAbsPt, r)
                val leftX = colDistToPx(effLeftPt, r)
                val rightX = colDistToPx(r.colWidthPt - effRightPt, r)
                val halfW = 5.5.dp.toPx()
                val triH = 6.5.dp.toPx()
                val outlineStroke = Stroke(width = 1.dp.toPx())

                // 1) First-line indent downward triangle at top
                val firstPath = Path().apply {
                    moveTo(firstX - halfW, barTop - 1.dp.toPx())
                    lineTo(firstX + halfW, barTop - 1.dp.toPx())
                    lineTo(firstX, barTop - 1.dp.toPx() + triH)
                    close()
                }
                drawPath(firstPath, color = handleFill)
                drawPath(firstPath, color = handleStroke, style = outlineStroke)

                // 2) Left indent upward triangle + rectangular base at bottom
                val leftTriBase = barBottom - 2.dp.toPx()
                val leftPath = Path().apply {
                    moveTo(leftX - halfW, leftTriBase)
                    lineTo(leftX + halfW, leftTriBase)
                    lineTo(leftX, leftTriBase - triH)
                    close()
                }
                drawPath(leftPath, color = handleFill)
                drawPath(leftPath, color = handleStroke, style = outlineStroke)
                drawRect(
                    color = handleFill,
                    topLeft = Offset(leftX - halfW, leftTriBase),
                    size = Size(halfW * 2f, 3.2.dp.toPx()),
                )

                // 3) Right indent upward triangle at bottom-right
                val rightPath = Path().apply {
                    moveTo(rightX - halfW, barBottom + 1.dp.toPx())
                    lineTo(rightX + halfW, barBottom + 1.dp.toPx())
                    lineTo(rightX, barBottom + 1.dp.toPx() - triH)
                    close()
                }
                drawPath(rightPath, color = handleFill)
                drawPath(rightPath, color = handleStroke, style = outlineStroke)
            }
        }
        HorizontalDivider(color = borderColor)
    }
}

@Composable
internal fun RulerVerticalGuideOverlay(
    guide: RulerGuideOverlay,
    modifier: Modifier = Modifier,
) {
    val lineColor = if (guide.isDeleting) Color(0xFFDC2626) else KhianKrubColors.BandNavy
    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (!guide.isDeleting) {
                drawLine(
                    color = lineColor.copy(alpha = 0.72f),
                    start = Offset(guide.xViewportPx, 0f),
                    end = Offset(guide.xViewportPx, size.height),
                    strokeWidth = 1.25.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
                )
            }
        }
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = if (guide.isDeleting) Color(0xFFDC2626) else KhianKrubColors.BandNavy,
            shadowElevation = 6.dp,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 8.dp),
        ) {
            Text(
                text = guide.label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            )
        }
    }
}

@Composable
internal fun TabsSettingsSheet(
    ruler: RulerState,
    useCm: Boolean,
    onToggleUnit: () -> Unit,
    onAddTab: (posPt: Float, align: String, leader: String) -> Unit,
    onClearTab: (posPt: Float) -> Unit,
    onClearAllTabs: () -> Unit,
    onSetDefaultTab: (defaultPt: Float) -> Unit,
    onApplyIndentPreset: (leftPt: Float, rightPt: Float, firstLinePt: Float) -> Unit,
    onClose: () -> Unit,
) {
    val unitLabel = if (useCm) "ซม." else "นิ้ว"
    val unitFactor = if (useCm) PT_PER_CM else PT_PER_INCH

    var posInput by remember(useCm) { mutableStateOf(if (useCm) "2.50" else "1.00") }
    var chosenAlign by remember { mutableStateOf("left") }
    var chosenLeader by remember { mutableStateOf("none") }

    val alignOptions = listOf(
        "left" to "ซ้าย",
        "center" to "กลาง",
        "right" to "ขวา",
        "decimal" to "ทศนิยม",
        "bar" to "เส้นกั้น",
    )
    val leaderOptions = listOf(
        "none" to "ไม่มี",
        "dot" to "จุด . . .",
        "hyphen" to "ขีด ---",
        "underscore" to "เส้นใต้ ___",
    )
    val defaultTabPresets = listOf(
        36.0f to "1.27 ซม. (0.5\")",
        (1.5f * PT_PER_CM) to "1.5 ซม.",
        (2.0f * PT_PER_CM) to "2.0 ซม.",
        72.0f to "2.54 ซม. (1\")",
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 520.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "ตั้งค่าแท็บและระยะเยื้อง",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onToggleUnit) {
                    Text("หน่วย: $unitLabel", fontWeight = FontWeight.SemiBold)
                }
                IconButton(onClick = onClose, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "ปิด", modifier = Modifier.size(18.dp))
                }
            }
        }

        // Section 1: Existing Tab Stops on current paragraph
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "ตำแหน่งแท็บของย่อหน้านี้ (${ruler.tabs.size})",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
            )
            if (ruler.tabs.isNotEmpty()) {
                TextButton(onClick = onClearAllTabs) {
                    Text("ล้างทั้งหมด", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        if (ruler.tabs.isEmpty()) {
            Text(
                text = "ยังไม่มีแท็บกำหนดเอง · แตะบนไม้บรรทัดหรือเพิ่มตำแหน่งด้านล่างได้เลย",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                for (tab: TabStopInfo in ruler.tabs) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column {
                                Text(
                                    text = "${formatRulerLength(tab.posPt, useCm)} · ${tabKindThaiLabel(tab.align)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                if (tab.leader != "none") {
                                    Text(
                                        text = "เส้นนำ: ${tabLeaderThaiLabel(tab.leader)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            IconButton(
                                onClick = { onClearTab(tab.posPt) },
                                modifier = Modifier.size(30.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "ลบแท็บ",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider()

        // Section 2: Add new Tab Stop with exact position, alignment & leader
        Text(
            text = "เพิ่มตำแหน่งแท็บใหม่",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = posInput,
                onValueChange = { posInput = it },
                label = { Text("ตำแหน่ง ($unitLabel)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f),
            )
            Button(
                onClick = {
                    val parsed = posInput.replace(',', '.').trim().toFloatOrNull()
                    if (parsed != null && parsed.isFinite() && parsed >= 0f) {
                        val pt = (parsed * unitFactor).coerceIn(0f, ruler.colWidthPt.coerceAtLeast(36f))
                        onAddTab(pt, chosenAlign, chosenLeader)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = KhianKrubColors.BandNavy),
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("เพิ่มแท็บ")
            }
        }

        Text("การจัดแนวแท็บ", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            for ((key, label) in alignOptions) {
                val active = chosenAlign == key
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (active) KhianKrubColors.BandNavy else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.clickable { chosenAlign = key },
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }
        }

        Text("เส้นนำแท็บ (Leader)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            for ((key, label) in leaderOptions) {
                val active = chosenLeader == key
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (active) KhianKrubColors.BandNavy else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.clickable { chosenLeader = key },
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }
        }

        HorizontalDivider()

        // Section 3: Default Tab Stop spacing
        Text(
            text = "ระยะแท็บเริ่มต้นของเอกสาร: ${formatRulerLength(ruler.defaultTabPt, useCm)}",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            for ((ptVal, label) in defaultTabPresets) {
                val active = abs(ruler.defaultTabPt - ptVal) < 1.5f
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (active) KhianKrubColors.BandGold.copy(alpha = 0.28f) else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.clickable { onSetDefaultTab(ptVal) },
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }
        }

        HorizontalDivider()

        // Section 4: Quick Thai Paragraph Indent Presets
        Text(
            text = "ระยะเยื้องย่อหน้า (ซ้าย ${formatRulerLength(ruler.indentLeftPt, useCm)} · บรรทัดแรก ${formatRulerLength(ruler.indentFirstPt, useCm)} · ขวา ${formatRulerLength(ruler.indentRightPt, useCm)})",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
        )
        val indentPresets = listOf(
            Triple("ปกติ (0)", Triple(0f, 0f, 0f), "ล้างเยื้อง"),
            Triple("ย่อหน้าไทย 1.25 ซม.", Triple(0f, 0f, 1.25f * PT_PER_CM), "firstLine 1.25"),
            Triple("ย่อหน้าไทย 1.5 ซม.", Triple(0f, 0f, 1.5f * PT_PER_CM), "firstLine 1.5"),
            Triple("แขวน 1.25 ซม.", Triple(1.25f * PT_PER_CM, 0f, -1.25f * PT_PER_CM), "hanging"),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            for ((label, vals, _) in indentPresets) {
                val (lPt, rPt, fPt) = vals
                val active = abs(ruler.indentLeftPt - lPt) < 1.5f &&
                    abs(ruler.indentRightPt - rPt) < 1.5f &&
                    abs(ruler.indentFirstPt - fPt) < 1.5f
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (active) KhianKrubColors.BandNavy else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.clickable { onApplyIndentPreset(lPt, rPt, fPt) },
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
    }
}
