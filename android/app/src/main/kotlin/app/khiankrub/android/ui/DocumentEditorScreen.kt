// Copyright 2026 KhianKrub Android Contributors
// Licensed under the Apache License, Version 2.0

package app.khiankrub.android.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.FormatAlignLeft
import androidx.compose.material.icons.automirrored.filled.FormatAlignRight
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.KeyboardTab
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Approval
import androidx.compose.material.icons.filled.BorderColor
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.FontDownload
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material.icons.filled.FormatAlignJustify
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatColorText
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.FormatStrikethrough
import androidx.compose.material.icons.filled.FormatUnderlined
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.KeyboardHide
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SaveAs
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.isPrimaryPressed
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.isShiftPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.PopupProperties
import app.khiankrub.android.DocumentStorage
import app.khiankrub.android.FontCatalogEntry
import app.khiankrub.android.FontManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import uniffi.khiankrub_ffi.DocumentSession
import uniffi.khiankrub_ffi.EditorState
import uniffi.khiankrub_ffi.InputContext
import uniffi.khiankrub_ffi.PageSizeInfo
import uniffi.khiankrub_ffi.SelectedObjectInfo
import java.nio.ByteBuffer
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

private fun computeHfRenderMode(st: EditorState): Int = when {
    !st.headerFooter.editing -> 0
    st.headerFooter.showDocumentText -> 1
    else -> 2
}

private data class PageBitmapEntry(
    val rev: Long,
    val scaleBucket: Int,
    val dark: Boolean,
    val hfRenderMode: Int,
    val frontBitmap: Bitmap,
    val prevBitmap: Bitmap?,
    val spareBitmap: Bitmap?,
    val imageBitmap: ImageBitmap,
)

private data class PageRenderTarget(
    val rev: Long,
    val scale: Float,
    val scaleBucket: Int,
    val dark: Boolean,
    val hfRenderMode: Int,
    val focusPage: Int,
)

private data class ViewportSnap(
    val widthPx: Float,
    val zoom: Float,
    val dark: Boolean,
    val fallbackPage: Int,
)

private sealed interface MouseDragOp {
    data class Start(val pageIdx: Int, val xPt: Float, val yPt: Float) : MouseDragOp
    data class Extend(val pageIdx: Int, val xPt: Float, val yPt: Float) : MouseDragOp
    data object End : MouseDragOp
}

private class LastMouseClickState(
    var timeMs: Long = 0L,
    var pageIdx: Int = -1,
    var pos: Offset = Offset.Zero,
)

private fun computeRenderScale(
    pageSize: PageSizeInfo,
    containerWidthPx: Float,
    horizontalMarginPx: Float,
    userZoom: Float,
): Pair<Float, Int> {
    val fitScale = ((containerWidthPx - horizontalMarginPx).coerceAtLeast(100f)) / pageSize.widthPt.coerceAtLeast(1f)
    val displayScale = fitScale * userZoom
    val maxScaleByPixels = (2100f / max(pageSize.widthPt, pageSize.heightPt).coerceAtLeast(1f)).coerceIn(1.0f, 3.0f)
    val steppedRenderScale = ((displayScale * 4f).roundToInt() / 4f).coerceIn(0.5f, maxScaleByPixels)
    val renderBucket = (steppedRenderScale * 100f).roundToInt()
    return steppedRenderScale to renderBucket
}

private fun obtainBackBuffer(cur: PageBitmapEntry?, w: Int, h: Int): Bitmap {
    val reusable = cur?.spareBitmap
    return if (reusable != null && reusable.isMutable && reusable.width == w && reusable.height == h) {
        reusable
    } else {
        Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    }
}

private fun keepMatchingBuffer(bmp: Bitmap?, w: Int, h: Int): Bitmap? =
    if (bmp != null && bmp.isMutable && bmp.width == w && bmp.height == h) bmp else null

private fun renderFullPageTripleBuffered(
    session: DocumentSession,
    pageIdx: Int,
    scale: Float,
    scaleBucket: Int,
    dark: Boolean,
    hfRenderMode: Int,
    cur: PageBitmapEntry?,
): PageBitmapEntry? = runCatching {
    val diff = session.renderPageDiff(pageIdx.toUInt(), scale, dark, 0uL)
    val w = diff.width.toInt().coerceAtLeast(1)
    val h = diff.fullPageHeightPx.toInt().coerceAtLeast(1)
    val target = obtainBackBuffer(cur, w, h)
    target.copyPixelsFromBuffer(ByteBuffer.wrap(diff.rgbaPixels))
    target.prepareToDraw()
    PageBitmapEntry(
        rev = diff.rev.toLong(),
        scaleBucket = scaleBucket,
        dark = dark,
        hfRenderMode = hfRenderMode,
        frontBitmap = target,
        prevBitmap = keepMatchingBuffer(cur?.frontBitmap, w, h),
        spareBitmap = keepMatchingBuffer(cur?.prevBitmap, w, h),
        imageBitmap = target.asImageBitmap(),
    )
}.getOrNull()

private fun renderDiffPageTripleBuffered(
    session: DocumentSession,
    pageIdx: Int,
    scale: Float,
    scaleBucket: Int,
    dark: Boolean,
    hfRenderMode: Int,
    cur: PageBitmapEntry,
    srcCopyPaint: Paint,
): PageBitmapEntry? = runCatching {
    val diff = session.renderPageDiff(
        pageIdx.toUInt(),
        scale,
        dark,
        cur.rev.toULong(),
    )
    val w = diff.width.toInt().coerceAtLeast(1)
    val fullH = diff.fullPageHeightPx.toInt().coerceAtLeast(1)
    if (cur.frontBitmap.width != w || cur.frontBitmap.height != fullH) {
        return@runCatching renderFullPageTripleBuffered(
            session = session,
            pageIdx = pageIdx,
            scale = scale,
            scaleBucket = scaleBucket,
            dark = dark,
            hfRenderMode = hfRenderMode,
            cur = cur,
        )
    }
    if (diff.unchanged || diff.height == 0u || diff.rgbaPixels.isEmpty()) {
        return@runCatching cur.copy(rev = diff.rev.toLong(), hfRenderMode = hfRenderMode)
    }
    val bh = diff.height.toInt().coerceAtLeast(1)
    val yOff = diff.yOffsetPx.toInt()
    val target = obtainBackBuffer(cur, w, fullH)
    if (yOff == 0 && bh == fullH) {
        target.copyPixelsFromBuffer(ByteBuffer.wrap(diff.rgbaPixels))
    } else {
        val canvas = android.graphics.Canvas(target)
        canvas.drawBitmap(cur.frontBitmap, 0f, 0f, srcCopyPaint)
        val bandBmp = Bitmap.createBitmap(w, bh, Bitmap.Config.ARGB_8888)
        bandBmp.copyPixelsFromBuffer(ByteBuffer.wrap(diff.rgbaPixels))
        canvas.drawBitmap(bandBmp, 0f, yOff.toFloat(), srcCopyPaint)
        bandBmp.recycle()
    }
    target.prepareToDraw()
    PageBitmapEntry(
        rev = diff.rev.toLong(),
        scaleBucket = scaleBucket,
        dark = dark,
        hfRenderMode = hfRenderMode,
        frontBitmap = target,
        prevBitmap = keepMatchingBuffer(cur.frontBitmap, w, fullH),
        spareBitmap = keepMatchingBuffer(cur.prevBitmap, w, fullH),
        imageBitmap = target.asImageBitmap(),
    )
}.getOrNull()

private data class QueuedImeItem(
    val op: EditorInputView.ImeEditOp,
    val ackCount: Int,
)

private data class OptimisticFormat(
    val baseRev: ULong,
    val fontName: String? = null,
    val fontSize: Float? = null,
    val bold: Boolean? = null,
    val italic: Boolean? = null,
    val underline: Boolean? = null,
    val strike: Boolean? = null,
    val superscript: Boolean? = null,
    val subscript: Boolean? = null,
    val textColorHex: String? = null,
    val highlightHex: String? = null,
    val highlightCleared: Boolean = false,
    val styleId: String? = null,
    val styleName: String? = null,
    val align: String? = null,
    val lineSpacing: Float? = null,
)

private enum class ActiveSheet {
    NONE,
    FONT_FAMILY,
    FONT_SIZE,
    TEXT_COLOR,
    HIGHLIGHT,
    FONT_STYLE_HUB,
    PARAGRAPH_HUB,
    TABLE_HUB,
    THAI_DOC_TOOLS,
    TABS,
    HEADER_FOOTER,
    OBJECT_SIZE,
    OBJECT_WRAP,
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalCoroutinesApi::class)
@Composable
fun DocumentEditorScreen(
    session: DocumentSession,
    documentTitle: String,
    initialState: EditorState,
    onBackHome: () -> Unit,
    onSave: () -> Unit,
    onSaveAndExit: () -> Unit,
    isSaving: Boolean = false,
    onSaveAs: () -> Unit,
    onExportPdf: () -> Unit,
    onPrint: () -> Unit,
    onShareDocx: () -> Unit,
    onSharePdf: () -> Unit,
    onPickPicture: () -> Unit,
    onInsertTextFromFile: () -> Unit,
    onImportFont: () -> Unit,
    onOpenLicenses: () -> Unit,
    onDirtyRecoverySnapshot: () -> Unit,
    externalRefreshTick: Int,
    initialUserZoom: Float = 1.0f,
    initialDarkPage: Boolean = false,
    initialIsViewOnly: Boolean = false,
    onUiStateChanged: (userZoom: Float, darkPage: Boolean, isViewOnly: Boolean) -> Unit = { _, _, _ -> },
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val config = LocalConfiguration.current

    val hasHardwareKeyboard =
        config.keyboard == Configuration.KEYBOARD_QWERTY &&
            config.hardKeyboardHidden == Configuration.HARDKEYBOARDHIDDEN_NO
    val isCompactHeight = config.screenHeightDp < 500

    var state by remember(session) { mutableStateOf(initialState) }
    var userZoom by remember(session) { mutableFloatStateOf(initialUserZoom) }
    var darkPage by remember(session) { mutableStateOf(initialDarkPage) }
    var isViewOnly by remember(session) { mutableStateOf(initialIsViewOnly) }
    var externalKeyboardMode by remember(session) { mutableStateOf(hasHardwareKeyboard) }
    var initializedHwCheck by remember(session) { mutableStateOf(false) }

    LaunchedEffect(userZoom, darkPage, isViewOnly) {
        onUiStateChanged(userZoom, darkPage, isViewOnly)
    }

    var showOverflowMenu by remember { mutableStateOf(false) }
    var showFindBar by remember { mutableStateOf(false) }
    var showDiscardDialog by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf(false) }
    var activeSheet by remember { mutableStateOf(ActiveSheet.NONE) }
    var showRuler by remember { mutableStateOf(DocumentStorage.getShowRuler(context)) }
    var rulerUseCm by remember { mutableStateOf(DocumentStorage.getRulerUseCm(context)) }
    var thaiDigitsTypingMode by remember { mutableStateOf(DocumentStorage.getThaiDigitsTyping(context)) }
    var findMatchStatus by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var selectedTabKind by remember { mutableStateOf(DocumentStorage.getRulerTabKind(context)) }
    var rulerGuide by remember { mutableStateOf<RulerGuideOverlay?>(null) }
    // Read ONLY inside Canvas draw scope so 530ms caret blink triggers zero recompositions!
    val caretBlinkState = remember { mutableStateOf(true) }
    var imeView by remember { mutableStateOf<EditorInputView?>(null) }

    fun setShowRulerPersisted(on: Boolean) {
        showRuler = on
        DocumentStorage.setShowRuler(context, on)
        if (!on) rulerGuide = null
    }

    fun toggleRulerUnitPersisted() {
        val next = !rulerUseCm
        rulerUseCm = next
        DocumentStorage.setRulerUseCm(context, next)
    }

    fun cycleTabKindPersisted() {
        val next = nextTabKind(selectedTabKind)
        selectedTabKind = next
        DocumentStorage.setRulerTabKind(context, next)
    }

    fun toggleDarkPagePersisted() {
        val next = !darkPage
        darkPage = next
        DocumentStorage.setDarkPage(context, next)
    }

    fun toggleThaiDigitsTypingPersisted() {
        val next = !thaiDigitsTypingMode
        thaiDigitsTypingMode = next
        DocumentStorage.setThaiDigitsTyping(context, next)
        imeView?.thaiDigitsMode = next
        scope.launch {
            snackbarHostState.showSnackbar(
                if (next) "เปิดโหมดพิมพ์เลขไทย (๐–๙) เมื่อกดแป้นตัวเลข"
                else "ปิดโหมดพิมพ์เลขไทย (กลับเป็นอารบิก 0–9)"
            )
        }
    }
    var fontCatalog by remember { mutableStateOf(FontManager.peekCatalog()) }
    var optimisticFmt by remember(session) { mutableStateOf<OptimisticFormat?>(null) }

    val activeOpt = optimisticFmt?.takeIf { it.baseRev == state.rev }
    val effFontName = activeOpt?.fontName ?: state.fontName ?: "TH Sarabun New"
    val effFontSize = activeOpt?.fontSize ?: state.fontSize
    val effBold = activeOpt?.bold ?: state.bold
    val effItalic = activeOpt?.italic ?: state.italic
    val effUnderline = activeOpt?.underline ?: state.underline
    val effStrike = activeOpt?.strike ?: state.strike
    val effSuperscript = activeOpt?.superscript ?: state.superscript
    val effSubscript = activeOpt?.subscript ?: state.subscript
    val effColorHex = activeOpt?.textColorHex ?: state.textColorHex ?: "auto"
    val effHighlightHex = when {
        activeOpt?.highlightCleared == true -> null
        activeOpt?.highlightHex != null -> activeOpt.highlightHex
        else -> state.highlightHex
    }
    val effStyleId = activeOpt?.styleId ?: state.styleId
    val effStyleName = activeOpt?.styleName ?: state.styleName
    val effAlign = activeOpt?.align ?: state.align
    val effSpacing = activeOpt?.lineSpacing ?: state.lineSpacing

    fun updateOptimisticFmt(transform: (OptimisticFormat) -> OptimisticFormat) {
        val base = optimisticFmt?.takeIf { it.baseRev == state.rev } ?: OptimisticFormat(baseRev = state.rev)
        optimisticFmt = transform(base)
    }

    fun openSheetFast(sheet: ActiveSheet) {
        imeView?.flushComposingNow()
        if (sheet == ActiveSheet.FONT_FAMILY) {
            fontCatalog = FontManager.peekCatalog()
        }
        if (isCompactHeight) {
            imeView?.hideKeyboard()
        }
        activeSheet = if (activeSheet == sheet) ActiveSheet.NONE else sheet
    }

    LaunchedEffect(hasHardwareKeyboard) {
        if (!initializedHwCheck) {
            initializedHwCheck = true
            if (hasHardwareKeyboard) externalKeyboardMode = true
        } else {
            externalKeyboardMode = hasHardwareKeyboard
            if (hasHardwareKeyboard && !isViewOnly) {
                snackbarHostState.showSnackbar("ตรวจพบคีย์บอร์ดภายนอก · ซ่อนคีย์บอร์ดบนจอแล้ว")
            }
        }
    }

    LaunchedEffect(imeView, isViewOnly, externalKeyboardMode) {
        imeView?.let { v ->
            v.applyInputMode(
                readOnly = isViewOnly,
                suppressSoftKeyboard = isViewOnly || externalKeyboardMode,
            )
            if (!isViewOnly && externalKeyboardMode) {
                v.post { v.focusWithoutSoftKeyboard() }
            }
        }
        if (isViewOnly) {
            activeSheet = ActiveSheet.NONE
            imeView?.post { imeView?.focusWithoutSoftKeyboard() }
        }
    }

    val pageBitmaps = remember(session) { mutableStateMapOf<Int, PageBitmapEntry>() }
    val srcCopyPaint = remember {
        Paint().apply {
            isFilterBitmap = false
            xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC)
        }
    }
    val listState = rememberLazyListState()
    val hScrollState = rememberScrollState()
    var showGoToPageDialog by remember { mutableStateOf(false) }
    var isFastScrolling by remember { mutableStateOf(false) }
    val curIsFastScrolling by rememberUpdatedState(isFastScrolling)
    val viewedPageOneBased by remember(state.pages.size) {
        derivedStateOf { computeViewedPageIndex(listState, state.pages.size) + 1 }
    }
    val sessionDispatcher = remember(session) { Dispatchers.Default.limitedParallelism(1) }
    val renderSemaphore = remember(session) { Semaphore(2) }
    val dragChannel = remember(session) { Channel<Triple<Boolean, Int, Offset>>(Channel.CONFLATED) }
    val mouseDragChannel = remember(session) { Channel<MouseDragOp>(Channel.UNLIMITED) }
    var mouseContextMenu by remember { mutableStateOf<Offset?>(null) }
    var internalObjectClipSystemStamp by remember(session) { mutableStateOf<Pair<Long, String>?>(null) }
    var viewportCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val lastMouseClick = remember(session) { LastMouseClickState() }

    val defaultWidthPx = remember(config.screenWidthDp, density.density) {
        (config.screenWidthDp * density.density).roundToInt().coerceAtLeast(320)
    }
    var viewportWidthPxInt by remember { mutableIntStateOf(defaultWidthPx) }
    var viewportHeightPxInt by remember { mutableIntStateOf(600) }
    val horizontalMarginPx = with(density) { 24.dp.toPx() }

    // Pre-group selection rects once per state revision instead of filtering inside LazyColumn items
    val selRectsByPage = remember(state.rev, state.selectionRects) {
        if (state.selectionRects.isEmpty()) emptyMap()
        else state.selectionRects.groupBy { it.page.toInt() }
    }

    var displayedWordCount by remember(session) { mutableStateOf(initialState.wordCount) }

    val editQueueLock = remember(session) { Any() }
    val editQueue = remember(session) { ArrayDeque<QueuedImeItem>() }
    val editSignal = remember(session) { Channel<Unit>(Channel.CONFLATED) }

    fun hasPendingEdits(): Boolean = synchronized(editQueueLock) {
        editQueue.isNotEmpty()
    }

    fun drainEditQueueOnWorker(): Pair<EditorState?, Int> {
        var lastState: EditorState? = null
        var totalAcked = 0
        while (true) {
            val item = synchronized(editQueueLock) {
                if (editQueue.isEmpty()) null else editQueue.removeFirst()
            } ?: break
            totalAcked += item.ackCount
            val op = item.op
            val nextSt = runCatching {
                session.applyImeEdit(
                    op.replaceSelection,
                    op.deleteBeforeUtf16.toUInt(),
                    op.deleteAfterUtf16.toUInt(),
                    op.insertText,
                    op.anchorAdjustUtf16,
                    op.focusAdjustUtf16,
                )
            }.getOrNull()
            if (nextSt != null) {
                lastState = nextSt
            }
        }
        return lastState to totalAcked
    }

    suspend fun commitStateAtomically(
        st: EditorState,
        ackedImeOps: Int = 0,
        forceImeRestart: Boolean = false,
    ) {
        val inputCtx = runCatching { session.getInputContext(4096u) }.getOrNull()
        val snap = withContext(Dispatchers.Main.immediate) {
            ViewportSnap(
                widthPx = viewportWidthPxInt.toFloat(),
                zoom = userZoom,
                dark = darkPage,
                fallbackPage = state.selectedObject?.page?.toInt()
                    ?: state.caret?.page?.toInt()
                    ?: listState.firstVisibleItemIndex,
            )
        }
        val focusPage = st.selectedObject?.page?.toInt()
            ?: st.caret?.page?.toInt()
            ?: st.selectionRects.firstOrNull()?.page?.toInt()
            ?: snap.fallbackPage
        val curEntry = if (focusPage in st.pages.indices) {
            withContext(Dispatchers.Main.immediate) { pageBitmaps[focusPage] }
        } else {
            null
        }
        val targetHfMode = computeHfRenderMode(st)
        val patchedEntry = if (curEntry != null && focusPage in st.pages.indices) {
            val (targetScale, targetBucket) = computeRenderScale(
                pageSize = st.pages[focusPage],
                containerWidthPx = snap.widthPx,
                horizontalMarginPx = horizontalMarginPx,
                userZoom = snap.zoom,
            )
            if (curEntry.scaleBucket == targetBucket &&
                curEntry.dark == snap.dark &&
                curEntry.hfRenderMode == targetHfMode &&
                curEntry.rev != st.rev.toLong()
            ) {
                withContext(Dispatchers.Default) {
                    renderDiffPageTripleBuffered(
                        session = session,
                        pageIdx = focusPage,
                        scale = targetScale,
                        scaleBucket = targetBucket,
                        dark = snap.dark,
                        hfRenderMode = targetHfMode,
                        cur = curEntry,
                        srcCopyPaint = srcCopyPaint,
                    )
                }
            } else if (curEntry.scaleBucket == targetBucket &&
                curEntry.dark == snap.dark &&
                curEntry.hfRenderMode != targetHfMode
            ) {
                withContext(Dispatchers.Default) {
                    renderFullPageTripleBuffered(
                        session = session,
                        pageIdx = focusPage,
                        scale = targetScale,
                        scaleBucket = targetBucket,
                        dark = snap.dark,
                        hfRenderMode = targetHfMode,
                        cur = curEntry,
                    )
                }
            } else {
                null
            }
        } else {
            null
        }
        withContext(Dispatchers.Main.immediate) {
            Snapshot.withMutableSnapshot {
                state = st
                if (patchedEntry != null) {
                    val latestCur = pageBitmaps[focusPage]
                    if (latestCur == null ||
                        latestCur.scaleBucket != patchedEntry.scaleBucket ||
                        latestCur.dark != patchedEntry.dark ||
                        latestCur.rev <= patchedEntry.rev
                    ) {
                        pageBitmaps[focusPage] = patchedEntry
                    }
                }
            }
            imeView?.onSessionCommitted(inputCtx, ackedImeOps, forceImeRestart)
        }
    }

    fun enqueueImeEdit(op: EditorInputView.ImeEditOp) {
        if (isViewOnly) return
        val isPureInsert = op.replaceSelection &&
            op.deleteBeforeUtf16 == 0 &&
            op.deleteAfterUtf16 == 0 &&
            op.insertText.isNotEmpty() &&
            op.anchorAdjustUtf16 == 0 &&
            op.focusAdjustUtf16 == 0
        val isPureBackspace = op.replaceSelection &&
            op.deleteBeforeUtf16 > 0 &&
            op.deleteAfterUtf16 == 0 &&
            op.insertText.isEmpty() &&
            op.anchorAdjustUtf16 == 0 &&
            op.focusAdjustUtf16 == 0

        synchronized(editQueueLock) {
            val prev = editQueue.lastOrNull()
            if (prev != null &&
                isPureInsert &&
                prev.op.replaceSelection &&
                prev.op.deleteBeforeUtf16 == 0 &&
                prev.op.deleteAfterUtf16 == 0 &&
                prev.op.insertText.isNotEmpty() &&
                prev.op.anchorAdjustUtf16 == 0 &&
                prev.op.focusAdjustUtf16 == 0 &&
                prev.op.insertText.length + op.insertText.length <= 256
            ) {
                editQueue[editQueue.lastIndex] = QueuedImeItem(
                    op = prev.op.copy(insertText = prev.op.insertText + op.insertText),
                    ackCount = prev.ackCount + 1,
                )
            } else if (prev != null &&
                isPureBackspace &&
                prev.op.replaceSelection &&
                prev.op.deleteBeforeUtf16 > 0 &&
                prev.op.deleteAfterUtf16 == 0 &&
                prev.op.insertText.isEmpty() &&
                prev.op.anchorAdjustUtf16 == 0 &&
                prev.op.focusAdjustUtf16 == 0 &&
                prev.op.deleteBeforeUtf16 + op.deleteBeforeUtf16 <= 512
            ) {
                editQueue[editQueue.lastIndex] = QueuedImeItem(
                    op = prev.op.copy(deleteBeforeUtf16 = prev.op.deleteBeforeUtf16 + op.deleteBeforeUtf16),
                    ackCount = prev.ackCount + 1,
                )
            } else {
                editQueue.addLast(QueuedImeItem(op = op, ackCount = 1))
            }
        }
        editSignal.trySend(Unit)
    }

    LaunchedEffect(session) {
        for (sig in editSignal) {
            var (st, totalAcked) = withContext(sessionDispatcher) {
                drainEditQueueOnWorker()
            }
            while (hasPendingEdits()) {
                val (newer, moreAcked) = withContext(sessionDispatcher) {
                    drainEditQueueOnWorker()
                }
                totalAcked += moreAcked
                if (newer != null) st = newer
            }
            if (st != null) {
                commitStateAtomically(st, ackedImeOps = totalAcked, forceImeRestart = false)
            } else if (totalAcked > 0) {
                val ctx = withContext(Dispatchers.Default) {
                    runCatching { session.getInputContext(4096u) }.getOrNull()
                }
                imeView?.onSessionCommitted(ctx, totalAcked, forceRestart = false)
            }
        }
    }

    fun dispatchSessionOp(
        messageOnError: Boolean = false,
        forceImeRestart: Boolean = true,
        onCommitted: ((EditorState) -> Unit)? = null,
        block: () -> EditorState,
    ) {
        scope.launch(sessionDispatcher) {
            val (_, acked) = drainEditQueueOnWorker()
            runCatching(block)
                .onSuccess { st ->
                    commitStateAtomically(st, ackedImeOps = acked, forceImeRestart = forceImeRestart)
                    if (onCommitted != null) {
                        withContext(Dispatchers.Main.immediate) { onCommitted(st) }
                    }
                }
                .onFailure { err ->
                    val ctx = runCatching { session.getInputContext(4096u) }.getOrNull()
                    withContext(Dispatchers.Main.immediate) {
                        optimisticFmt = null
                        imeView?.onSessionCommitted(ctx, acked, forceRestart = true)
                    }
                    if (messageOnError) {
                        snackbarHostState.showSnackbar(err.message ?: "ไม่สามารถทำคำสั่งนี้ได้")
                    }
                }
        }
    }

    fun flushThenRun(action: () -> Unit) {
        imeView?.flushComposingNow()
        if (!hasPendingEdits()) {
            action()
        } else {
            scope.launch(sessionDispatcher) {
                val (st, acked) = drainEditQueueOnWorker()
                if (st != null) {
                    commitStateAtomically(st, ackedImeOps = acked, forceImeRestart = false)
                }
                withContext(Dispatchers.Main.immediate) {
                    action()
                }
            }
        }
    }

    LaunchedEffect(session) {
        for ((isStart, targetPage, pt) in dragChannel) {
            val (st, acked) = withContext(sessionDispatcher) {
                val (_, drained) = drainEditQueueOnWorker()
                val next = runCatching { session.dragSelectionHandle(isStart, targetPage.toUInt(), pt.x, pt.y) }.getOrNull()
                next to drained
            }
            if (st != null) commitStateAtomically(st, ackedImeOps = acked, forceImeRestart = false)
        }
    }

    LaunchedEffect(session) {
        var queuedOp: MouseDragOp? = null
        while (true) {
            var op = queuedOp ?: mouseDragChannel.receive()
            queuedOp = null
            if (op is MouseDragOp.Extend) {
                while (true) {
                    val peek = mouseDragChannel.tryReceive().getOrNull() ?: break
                    if (peek is MouseDragOp.Extend) {
                        op = peek
                    } else {
                        queuedOp = peek
                        break
                    }
                }
            }
            when (val current = op) {
                is MouseDragOp.Start -> {
                    val (st, acked) = withContext(sessionDispatcher) {
                        val (_, drained) = drainEditQueueOnWorker()
                        val next = runCatching {
                            session.tapAt(current.pageIdx.toUInt(), current.xPt, current.yPt, false)
                        }.getOrNull()
                        next to drained
                    }
                    if (st != null) commitStateAtomically(st, ackedImeOps = acked, forceImeRestart = false)
                }
                is MouseDragOp.Extend -> {
                    val (st, acked) = withContext(sessionDispatcher) {
                        val (_, drained) = drainEditQueueOnWorker()
                        val next = runCatching {
                            session.tapAt(current.pageIdx.toUInt(), current.xPt, current.yPt, true)
                        }.getOrNull()
                        next to drained
                    }
                    if (st != null) commitStateAtomically(st, ackedImeOps = acked, forceImeRestart = false)
                }
                is MouseDragOp.End -> {
                    val (st, acked) = withContext(sessionDispatcher) {
                        val (_, drained) = drainEditQueueOnWorker()
                        runCatching { session.getState() }.getOrNull() to drained
                    }
                    if (st != null) {
                        commitStateAtomically(st, ackedImeOps = acked, forceImeRestart = true)
                        withContext(Dispatchers.Main.immediate) {
                            when {
                                isViewOnly -> imeView?.hideKeyboard()
                                externalKeyboardMode || st.selectedObject != null -> imeView?.focusWithoutSoftKeyboard()
                            }
                        }
                    }
                }
            }
        }
    }

    LaunchedEffect(externalRefreshTick) {
        if (externalRefreshTick > 0) {
            fontCatalog = FontManager.peekCatalog()
            val (refreshed, acked) = withContext(sessionDispatcher) {
                val (_, drained) = drainEditQueueOnWorker()
                runCatching { session.getState() }.getOrNull() to drained
            }
            if (refreshed != null) commitStateAtomically(refreshed, ackedImeOps = acked, forceImeRestart = true)
        }
    }

    LaunchedEffect(state.rev) {
        delay(1400L)
        val wc = withContext(Dispatchers.Default) {
            runCatching { session.refreshWordCount() }.getOrNull()
        }
        if (wc != null) displayedWordCount = wc
    }

    LaunchedEffect(showInfoDialog) {
        if (showInfoDialog) {
            val wc = withContext(Dispatchers.Default) {
                runCatching { session.refreshWordCount() }.getOrNull()
            }
            if (wc != null) displayedWordCount = wc
        }
    }

    LaunchedEffect(state.rev, state.dirty) {
        if (state.dirty) {
            delay(5000L)
            onDirtyRecoverySnapshot()
        }
    }

    LaunchedEffect(state.rev, state.hasSelection) {
        caretBlinkState.value = true
        while (!state.hasSelection) {
            delay(530L)
            caretBlinkState.value = !caretBlinkState.value
        }
    }

    fun runCmd(id: String, params: JSONObject = JSONObject(), messageOnError: Boolean = true) {
        val allowedInViewOnly = id.startsWith("caret.") || id.startsWith("select.") || id == "edit.copy"
        if (isViewOnly && !allowedInViewOnly) return
        imeView?.flushComposingNow()
        val jsonStr = params.toString()
        val needsImeRestart = !id.startsWith("format.") &&
            !id.startsWith("para.") &&
            !id.startsWith("arrange.") &&
            !id.startsWith("picture.")
        dispatchSessionOp(messageOnError = messageOnError, forceImeRestart = needsImeRestart) {
            session.runCommand(id, jsonStr)
        }
    }

    fun readSystemClipboardStamp(): Pair<Long, String> {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val clip = cm?.primaryClip
        val ts = cm?.primaryClipDescription?.timestamp ?: 0L
        val txt = if (clip != null && clip.itemCount > 0) {
            clip.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
        } else {
            ""
        }
        return ts to txt
    }

    fun copySelectionToClipboard() {
        imeView?.flushComposingNow()
        scope.launch(sessionDispatcher) {
            val (_, acked) = drainEditQueueOnWorker()
            val fullText = runCatching { session.getSelectedText() }.getOrDefault("")
            val st = runCatching { session.runCommand("edit.copy", "{}") }.getOrNull()
            if (st != null) {
                commitStateAtomically(st, ackedImeOps = acked, forceImeRestart = false)
            } else if (acked > 0) {
                val ctx = runCatching { session.getInputContext(4096u) }.getOrNull()
                withContext(Dispatchers.Main.immediate) {
                    imeView?.onSessionCommitted(ctx, acked, forceRestart = false)
                }
            }
            val copiedObject = st?.clipboardHasObject == true
            withContext(Dispatchers.Main.immediate) {
                if (fullText.isNotEmpty()) {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    cm?.setPrimaryClip(ClipData.newPlainText("KhianKrub", fullText))
                }
                internalObjectClipSystemStamp = if (copiedObject) readSystemClipboardStamp() else null
            }
            when {
                copiedObject -> snackbarHostState.showSnackbar("คัดลอกรูปภาพแล้ว · กดค้างที่บรรทัดที่ต้องการเพื่อวาง")
                fullText.isNotEmpty() -> snackbarHostState.showSnackbar("คัดลอกข้อความแล้ว")
            }
        }
    }

    fun cutSelectionToClipboard() {
        if (isViewOnly) return
        imeView?.flushComposingNow()
        scope.launch(sessionDispatcher) {
            val (_, acked) = drainEditQueueOnWorker()
            val fullText = runCatching { session.getSelectedText() }.getOrDefault("")
            val st = runCatching { session.runCommand("edit.cut", "{}") }.getOrNull()
            val cutObject = st?.clipboardHasObject == true
            withContext(Dispatchers.Main.immediate) {
                if (fullText.isNotEmpty()) {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    cm?.setPrimaryClip(ClipData.newPlainText("KhianKrub", fullText))
                }
                internalObjectClipSystemStamp = if (cutObject) readSystemClipboardStamp() else null
            }
            if (st != null) {
                commitStateAtomically(st, ackedImeOps = acked, forceImeRestart = true)
            } else {
                val ctx = runCatching { session.getInputContext(4096u) }.getOrNull()
                withContext(Dispatchers.Main.immediate) {
                    imeView?.onSessionCommitted(ctx, acked, forceRestart = true)
                }
            }
            if (cutObject) {
                snackbarHostState.showSnackbar("ตัดรูปภาพแล้ว · กดค้างที่บรรทัดที่ต้องการเพื่อวาง")
            }
        }
    }

    fun pasteFromClipboard(plainTextOnly: Boolean = false) {
        if (isViewOnly) return
        imeView?.flushComposingNow()
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val clip = cm?.primaryClip
        val curStamp = readSystemClipboardStamp()

        // Priority 1: Internal rich object/picture copy inside KhianKrub (never shadowed by stale system text!)
        if (!plainTextOnly &&
            state.clipboardHasObject &&
            internalObjectClipSystemStamp != null &&
            curStamp == internalObjectClipSystemStamp
        ) {
            runCmd("edit.paste", JSONObject())
            return
        }

        // Priority 2: Image copied from another Android app (Chrome, Gallery, Screenshot)
        if (!plainTextOnly && clip != null && clip.itemCount > 0 && clip.description.hasMimeType("image/*")) {
            val imgUri = clip.getItemAt(0)?.uri
            if (imgUri != null) {
                scope.launch {
                    val bytes = withContext(Dispatchers.IO) {
                        runCatching { context.contentResolver.openInputStream(imgUri)?.use { it.readBytes() } }.getOrNull()
                    }
                    if (bytes != null && bytes.isNotEmpty()) {
                        dispatchSessionOp(forceImeRestart = false) { session.insertPictureBytes(bytes, 240f) }
                    } else {
                        snackbarHostState.showSnackbar("ไม่สามารถอ่านรูปภาพจากคลิปบอร์ดได้")
                    }
                }
                return
            }
        }

        // Priority 3: Text (or rich formatted fragment from KhianKrub when text matches)
        val clipText = curStamp.second
        if (plainTextOnly) {
            if (clipText.isNotEmpty()) {
                runCmd("edit.pasteText", JSONObject().put("text", clipText))
            } else if (state.hasClipboard) {
                runCmd("edit.pasteText", JSONObject())
            }
        } else if (clipText.isNotEmpty()) {
            runCmd("edit.paste", JSONObject().put("text", clipText))
        } else if (state.hasClipboard) {
            runCmd("edit.paste", JSONObject())
        }
    }

    val imeHost = remember(session) {
        object : EditorInputView.Host {
            override fun onApplyImeEdit(op: EditorInputView.ImeEditOp) {
                enqueueImeEdit(op)
            }

            override fun onBackspaceAtStart() {
                if (isViewOnly) return
                dispatchSessionOp(forceImeRestart = true) { session.backspace() }
            }

            override fun onDeleteForwardAtEnd() {
                if (isViewOnly) return
                runCmd("text.delete", messageOnError = false)
            }

            override fun onEnterKey() {
                if (isViewOnly) return
                dispatchSessionOp(forceImeRestart = true) { session.newParagraph() }
            }

            override fun onLineBreakKey() {
                runCmd("text.lineBreak", messageOnError = false)
            }

            override fun onPageBreakKey() {
                runCmd("text.pageBreak", messageOnError = false)
            }

            override fun onTabKey() {
                runCmd("text.tab", messageOnError = false)
            }

            override fun onBackTabKey() {
                runCmd("text.backTab", messageOnError = false)
            }

            override fun onNavigateCommand(cmdId: String, extend: Boolean) {
                runCmd(cmdId, JSONObject().put("extend", extend), messageOnError = false)
            }

            override fun onFormatCommand(cmdId: String) {
                when (cmdId) {
                    "format.bold" -> updateOptimisticFmt { it.copy(bold = !effBold) }
                    "format.italic" -> updateOptimisticFmt { it.copy(italic = !effItalic) }
                    "format.underline" -> updateOptimisticFmt { it.copy(underline = !effUnderline) }
                }
                runCmd(cmdId, messageOnError = false)
            }

            override fun onUndoShortcut() {
                runCmd("edit.undo", messageOnError = false)
            }

            override fun onRedoShortcut() {
                runCmd("edit.redo", messageOnError = false)
            }

            override fun onSaveShortcut() {
                if (!isViewOnly) flushThenRun(onSave)
            }

            override fun onFindShortcut() {
                imeView?.flushComposingNow()
                showFindBar = true
            }

            override fun onCopyShortcut() = copySelectionToClipboard()
            override fun onCutShortcut() = cutSelectionToClipboard()
            override fun onPasteShortcut() = pasteFromClipboard()
            override fun onSelectAllShortcut() = runCmd("select.all", messageOnError = false)

            override fun onEscapeKey() {
                when {
                    mouseContextMenu != null -> mouseContextMenu = null
                    activeSheet != ActiveSheet.NONE -> activeSheet = ActiveSheet.NONE
                    showFindBar -> {
                        scope.launch(sessionDispatcher) { runCatching { session.findText("", true) } }
                        showFindBar = false
                    }
                    state.hasSelection -> runCmd("select.collapse", messageOnError = false)
                    state.headerFooter.editing -> runCmd("insert.closeHeader", messageOnError = false)
                }
            }

            override fun readInputContext(): InputContext? =
                runCatching { session.getInputContext(4096u) }.getOrNull()
        }
    }

    LaunchedEffect(isViewOnly) {
        if (isViewOnly && state.headerFooter.editing) {
            dispatchSessionOp(messageOnError = false, forceImeRestart = false) {
                session.runCommand("insert.closeHeader", "{}")
            }
        }
    }

    fun requestBackHome() {
        if (isSaving) return
        imeView?.flushComposingNow()
        if (state.dirty || hasPendingEdits()) {
            imeView?.hideKeyboard()
            showDiscardDialog = true
            return
        }
        scope.launch(sessionDispatcher) {
            val (drainedSt, acked) = drainEditQueueOnWorker()
            val latest = drainedSt ?: runCatching { session.getState() }.getOrNull()
            if (latest != null) {
                commitStateAtomically(latest, ackedImeOps = acked, forceImeRestart = false)
            }
            withContext(Dispatchers.Main.immediate) {
                if (latest?.dirty == true) {
                    imeView?.hideKeyboard()
                    showDiscardDialog = true
                } else {
                    onBackHome()
                }
            }
        }
    }

    // ALWAYS intercept Android system Back / swipe-back inside the editor so unsaved edits
    // are never discarded silently without asking the user first.
    BackHandler(enabled = true) {
        when {
            showDiscardDialog -> showDiscardDialog = false
            showGoToPageDialog -> showGoToPageDialog = false
            showInfoDialog -> showInfoDialog = false
            mouseContextMenu != null -> mouseContextMenu = null
            activeSheet != ActiveSheet.NONE -> activeSheet = ActiveSheet.NONE
            showFindBar -> showFindBar = false
            state.headerFooter.editing -> runCmd("insert.closeHeader", messageOnError = false)
            else -> requestBackHome()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            containerColor = if (darkPage) KhianKrubColors.CanvasDark else KhianKrubColors.CanvasLight,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = KhianKrubColors.BandNavy,
                        titleContentColor = Color.White,
                        navigationIconContentColor = Color.White,
                        actionIconContentColor = Color.White,
                    ),
                    navigationIcon = {
                        IconButton(onClick = { requestBackHome() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "กลับ")
                        }
                    },
                    title = {
                        Column(
                            modifier = Modifier.clickable(enabled = state.pageCount > 1u) {
                                showGoToPageDialog = true
                            },
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (state.isPasswordProtected) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "เอกสารเข้ารหัสด้วยรหัสผ่าน",
                                        tint = KhianKrubColors.BandGold,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Spacer(Modifier.width(4.dp))
                                }
                                Text(
                                    text = documentTitle + if (state.dirty) " •" else "",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                            val modePrefix = when {
                                isViewOnly -> "อ่านอย่างเดียว · "
                                externalKeyboardMode -> "คีย์บอร์ดนอก · "
                                else -> ""
                            }
                            Text(
                                text = "${modePrefix}หน้า $viewedPageOneBased/${state.pageCount} · $displayedWordCount คำ",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isViewOnly) KhianKrubColors.BandGold else Color.White.copy(alpha = 0.85f),
                            )
                        }
                    },
                    actions = {
                        if (isViewOnly) {
                            IconButton(onClick = { isViewOnly = false }) {
                                Icon(
                                    Icons.Default.Edit,
                                    contentDescription = "สลับเป็นโหมดแก้ไข",
                                    tint = KhianKrubColors.BandGold,
                                )
                            }
                            if (state.dirty) {
                                IconButton(onClick = { flushThenRun(onSave) }) {
                                    Icon(Icons.Default.Save, contentDescription = "บันทึก", tint = KhianKrubColors.BandGold)
                                }
                            }
                        } else {
                            IconButton(onClick = {
                                imeView?.flushComposingNow()
                                isViewOnly = true
                            }) {
                                Icon(Icons.Default.Visibility, contentDescription = "โหมดอ่านอย่างเดียว")
                            }
                            IconButton(
                                onClick = { runCmd("edit.undo") },
                                enabled = state.canUndo,
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "เลิกทำ")
                            }
                            IconButton(
                                onClick = { runCmd("edit.redo") },
                                enabled = state.canRedo,
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = "ทำซ้ำ")
                            }
                            IconButton(onClick = { flushThenRun(onSave) }) {
                                Icon(Icons.Default.Save, contentDescription = "บันทึก", tint = KhianKrubColors.BandGold)
                            }
                        }
                        Box {
                            IconButton(onClick = {
                                activeSheet = ActiveSheet.NONE
                                showOverflowMenu = !showOverflowMenu
                            }) {
                                Icon(Icons.Default.MoreVert, contentDescription = "เพิ่มเติม")
                            }
                            DropdownMenu(
                                expanded = showOverflowMenu,
                                onDismissRequest = { showOverflowMenu = false },
                                properties = PopupProperties(focusable = false),
                            ) {
                                DropdownMenuItem(
                                    text = { Text(if (isViewOnly) "สลับเป็นโหมดแก้ไข" else "โหมดอ่านอย่างเดียว (View Only)") },
                                    leadingIcon = {
                                        Icon(
                                            if (isViewOnly) Icons.Default.Edit else Icons.Default.Visibility,
                                            contentDescription = null,
                                        )
                                    },
                                    onClick = {
                                        showOverflowMenu = false
                                        imeView?.flushComposingNow()
                                        isViewOnly = !isViewOnly
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text("ใช้คีย์บอร์ดภายนอก (ซ่อนคีย์บอร์ดบนจอ)") },
                                    leadingIcon = {
                                        Icon(
                                            if (externalKeyboardMode) Icons.Default.Check else Icons.Default.KeyboardHide,
                                            contentDescription = null,
                                        )
                                    },
                                    onClick = {
                                        showOverflowMenu = false
                                        imeView?.flushComposingNow()
                                        isViewOnly = false
                                        externalKeyboardMode = !externalKeyboardMode
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text("แสดงแถบไม้บรรทัดและหัว/ท้ายกระดาษ") },
                                    leadingIcon = {
                                        Icon(
                                            if (showRuler) Icons.Default.Check else Icons.Default.Straighten,
                                            contentDescription = null,
                                        )
                                    },
                                    onClick = {
                                        showOverflowMenu = false
                                        setShowRulerPersisted(!showRuler)
                                    },
                                )
                                if (!isViewOnly) {
                                    DropdownMenuItem(
                                        text = { Text("ฟอนต์ สี ไฮไลต์ และสไตล์…") },
                                        leadingIcon = { Icon(Icons.Default.Palette, contentDescription = null) },
                                        onClick = {
                                            showOverflowMenu = false
                                            openSheetFast(ActiveSheet.FONT_STYLE_HUB)
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = { Text("ย่อหน้า รายการ และระยะห่าง…") },
                                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.FormatListBulleted, contentDescription = null) },
                                        onClick = {
                                            showOverflowMenu = false
                                            openSheetFast(ActiveSheet.PARAGRAPH_HUB)
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = { Text(if (state.table.inTable) "เครื่องมือตาราง…" else "แทรกตาราง…") },
                                        leadingIcon = { Icon(Icons.Default.TableChart, contentDescription = null) },
                                        onClick = {
                                            showOverflowMenu = false
                                            openSheetFast(ActiveSheet.TABLE_HUB)
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = { Text("หัวกระดาษ / ท้ายกระดาษ / เลขหน้า…") },
                                        leadingIcon = { Icon(Icons.Default.Tag, contentDescription = null) },
                                        onClick = {
                                            showOverflowMenu = false
                                            openSheetFast(ActiveSheet.HEADER_FOOTER)
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = { Text("ตั้งค่าแท็บและระยะเยื้อง…") },
                                        leadingIcon = { Icon(Icons.Default.Tune, contentDescription = null) },
                                        onClick = {
                                            showOverflowMenu = false
                                            openSheetFast(ActiveSheet.TABS)
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = { Text("ตรายาง ลายน้ำ ชั้นความลับ & QR…") },
                                        leadingIcon = { Icon(Icons.Default.Approval, contentDescription = null) },
                                        onClick = {
                                            showOverflowMenu = false
                                            openSheetFast(ActiveSheet.THAI_DOC_TOOLS)
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = { Text("แทรกเนื้อหาจากไฟล์อื่น…") },
                                        leadingIcon = { Icon(Icons.Default.FileOpen, contentDescription = null) },
                                        onClick = {
                                            showOverflowMenu = false
                                            flushThenRun(onInsertTextFromFile)
                                        },
                                    )
                                }
                                HorizontalDivider()
                                DropdownMenuItem(
                                    text = { Text("บันทึกเป็นไฟล์ใหม่ (.docx)…") },
                                    leadingIcon = { Icon(Icons.Default.SaveAs, contentDescription = null) },
                                    onClick = { showOverflowMenu = false; flushThenRun(onSaveAs) },
                                )
                                DropdownMenuItem(
                                    text = { Text("ส่งออกเป็น PDF…") },
                                    leadingIcon = { Icon(Icons.Default.PictureAsPdf, contentDescription = null) },
                                    onClick = { showOverflowMenu = false; flushThenRun(onExportPdf) },
                                )
                                DropdownMenuItem(
                                    text = { Text("พิมพ์เอกสาร…") },
                                    leadingIcon = { Icon(Icons.Default.Print, contentDescription = null) },
                                    onClick = { showOverflowMenu = false; flushThenRun(onPrint) },
                                )
                                DropdownMenuItem(
                                    text = { Text("แชร์เป็น PDF") },
                                    leadingIcon = { Icon(Icons.Default.Share, contentDescription = null) },
                                    onClick = { showOverflowMenu = false; flushThenRun(onSharePdf) },
                                )
                                DropdownMenuItem(
                                    text = { Text("แชร์เป็น Word (.docx)") },
                                    leadingIcon = { Icon(Icons.Default.Share, contentDescription = null) },
                                    onClick = { showOverflowMenu = false; flushThenRun(onShareDocx) },
                                )
                                HorizontalDivider()
                                DropdownMenuItem(
                                    text = { Text(if (isViewOnly) "ค้นหาในเอกสาร" else "ค้นหาและแทนที่") },
                                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                    onClick = { showOverflowMenu = false; showFindBar = !showFindBar },
                                )
                                if (state.pageCount > 1u) {
                                    DropdownMenuItem(
                                        text = { Text("ข้ามไปยังหน้า… (1–${state.pageCount})") },
                                        leadingIcon = { Icon(Icons.Default.UnfoldMore, contentDescription = null) },
                                        onClick = { showOverflowMenu = false; showGoToPageDialog = true },
                                    )
                                }
                                if (!isViewOnly) {
                                    DropdownMenuItem(
                                        text = { Text("แทรกรูปภาพ…") },
                                        leadingIcon = { Icon(Icons.Default.Image, contentDescription = null) },
                                        onClick = { showOverflowMenu = false; flushThenRun(onPickPicture) },
                                    )
                                    DropdownMenuItem(
                                        text = { Text("ปรับรูปแบบไทยสำหรับ Word (กระจายไทย)") },
                                        leadingIcon = { Icon(Icons.Default.FormatAlignJustify, contentDescription = null) },
                                        onClick = {
                                            showOverflowMenu = false
                                            runCmd("para.fixThaiWordCompat")
                                            scope.launch {
                                                snackbarHostState.showSnackbar("ปรับจัดแนวกระจายไทยและภาษาไทยสำหรับ MS Word แล้ว (กดเลิกทำได้)")
                                            }
                                        },
                                    )
                                }
                                DropdownMenuItem(
                                    text = { Text(if (darkPage) "หน้ากระดาษสว่าง" else "หน้ากระดาษโหมดมืด") },
                                    leadingIcon = { Icon(Icons.Default.DarkMode, contentDescription = null) },
                                    onClick = { showOverflowMenu = false; toggleDarkPagePersisted() },
                                )
                                DropdownMenuItem(
                                    text = { Text("เพิ่มฟอนต์ (.ttf / .otf)…") },
                                    leadingIcon = { Icon(Icons.Default.FontDownload, contentDescription = null) },
                                    onClick = { showOverflowMenu = false; onImportFont() },
                                )
                                DropdownMenuItem(
                                    text = { Text("ข้อมูลเอกสาร & นับคำ") },
                                    leadingIcon = { Icon(Icons.Default.Info, contentDescription = null) },
                                    onClick = { showOverflowMenu = false; showInfoDialog = true },
                                )
                                DropdownMenuItem(
                                    text = { Text("เกี่ยวกับ เครดิต & ความเป็นส่วนตัว") },
                                    leadingIcon = { Icon(Icons.Default.Info, contentDescription = null) },
                                    onClick = { showOverflowMenu = false; onOpenLicenses() },
                                )
                            }
                        }
                    },
                )
            },
            bottomBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .imePadding()
                        .navigationBarsPadding()
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                    if (isViewOnly) {
                        ReaderBottomBar(
                            currentPage = viewedPageOneBased,
                            pageCount = state.pageCount.toInt(),
                            userZoom = userZoom,
                            darkPage = darkPage,
                            showRuler = showRuler,
                            onExitViewOnly = { isViewOnly = false },
                            onOpenGoToPage = { if (state.pageCount > 1u) showGoToPageDialog = true },
                            onToggleRuler = { setShowRulerPersisted(!showRuler) },
                            onToggleFind = { showFindBar = !showFindBar },
                            onToggleDarkPage = { toggleDarkPagePersisted() },
                            onZoomOut = { userZoom = (userZoom - 0.15f).coerceIn(0.6f, 3.5f) },
                            onZoomReset = { userZoom = 1.0f },
                            onZoomIn = { userZoom = (userZoom + 0.15f).coerceIn(0.6f, 3.5f) },
                        )
                    } else {
                        FormattingBottomBar(
                            fontName = effFontName,
                            fontSize = effFontSize,
                            bold = effBold,
                            italic = effItalic,
                            underline = effUnderline,
                            strike = effStrike,
                            textColorHex = effColorHex,
                            highlightHex = effHighlightHex,
                            styleId = effStyleId,
                            styleName = effStyleName,
                            align = effAlign,
                            isBulleted = state.isBulleted,
                            isNumbered = state.isNumbered,
                            inTable = state.table.inTable,
                            tableRows = state.table.rowCount.toInt(),
                            tableCols = state.table.colCount.toInt(),
                            userZoom = userZoom,
                            externalKeyboardMode = externalKeyboardMode,
                            showRuler = showRuler,
                            thaiDigitsTypingMode = thaiDigitsTypingMode,
                            onToggleRuler = { setShowRulerPersisted(!showRuler) },
                            onToggleThaiDigitsTyping = { toggleThaiDigitsTypingPersisted() },
                            onOpenThaiDocTools = { openSheetFast(ActiveSheet.THAI_DOC_TOOLS) },
                            onInsertTab = { runCmd("text.tab", messageOnError = false) },
                            onZoomOut = { userZoom = (userZoom - 0.15f).coerceIn(0.6f, 3.5f) },
                            onZoomReset = { userZoom = 1.0f },
                            onZoomIn = { userZoom = (userZoom + 0.15f).coerceIn(0.6f, 3.5f) },
                            onToggleSoftKeyboard = { isCurrentlyImeOpen ->
                                activeSheet = ActiveSheet.NONE
                                if (isCurrentlyImeOpen) {
                                    imeView?.hideKeyboard()
                                } else if (externalKeyboardMode) {
                                    externalKeyboardMode = false
                                    imeView?.applyInputMode(readOnly = false, suppressSoftKeyboard = false)
                                    imeView?.showKeyboard()
                                } else {
                                    imeView?.showKeyboard()
                                }
                            },
                            onToggleExternalKeyboard = {
                                activeSheet = ActiveSheet.NONE
                                externalKeyboardMode = !externalKeyboardMode
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        if (externalKeyboardMode) {
                                            "เปิดโหมดคีย์บอร์ดภายนอก · ซ่อนคีย์บอร์ดบนจอแล้ว"
                                        } else {
                                            "เปิดใช้คีย์บอร์ดบนจอปกติ"
                                        }
                                    )
                                }
                            },
                            onOpenStyleHub = { openSheetFast(ActiveSheet.FONT_STYLE_HUB) },
                            onOpenFontSheet = { openSheetFast(ActiveSheet.FONT_FAMILY) },
                            onOpenSizeSheet = { openSheetFast(ActiveSheet.FONT_SIZE) },
                            onToggleBold = {
                                updateOptimisticFmt { it.copy(bold = !effBold) }
                                runCmd("format.bold")
                            },
                            onToggleItalic = {
                                updateOptimisticFmt { it.copy(italic = !effItalic) }
                                runCmd("format.italic")
                            },
                            onToggleUnderline = {
                                updateOptimisticFmt { it.copy(underline = !effUnderline) }
                                runCmd("format.underline")
                            },
                            onToggleStrike = {
                                updateOptimisticFmt { it.copy(strike = !effStrike) }
                                runCmd("format.strikethrough")
                            },
                            onOpenColorSheet = { openSheetFast(ActiveSheet.TEXT_COLOR) },
                            onOpenHighlightSheet = { openSheetFast(ActiveSheet.HIGHLIGHT) },
                            onOpenParagraphHub = { openSheetFast(ActiveSheet.PARAGRAPH_HUB) },
                            onOpenTableHub = { openSheetFast(ActiveSheet.TABLE_HUB) },
                            onInsertPicture = { flushThenRun(onPickPicture) },
                            onPageBreak = { runCmd("text.pageBreak") },
                            onToggleThaiDigits = { runCmd("format.thaiDigits") },
                        )
                    }
                }
            },
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                if (showFindBar) {
                    FindReplaceBar(
                        readOnly = isViewOnly,
                        matchStatus = findMatchStatus,
                        onFind = { query, forward, wholeWord, matchCase, exceptWords ->
                            scope.launch(sessionDispatcher) {
                                val (_, acked) = drainEditQueueOnWorker()
                                runCatching {
                                    val res = session.findTextAdvanced(query, forward, wholeWord, matchCase, exceptWords)
                                    val st = session.getState()
                                    res to st
                                }.onSuccess { (res, st) ->
                                    commitStateAtomically(st, ackedImeOps = acked, forceImeRestart = true)
                                    withContext(Dispatchers.Main.immediate) {
                                        findMatchStatus = if (query.isEmpty()) null
                                        else (res.currentIndex.toInt() to res.count.toInt())
                                    }
                                    if (query.isNotEmpty() && res.count == 0u) {
                                        snackbarHostState.showSnackbar("ไม่พบ \"$query\"")
                                    }
                                }
                            }
                        },
                        onReplaceAll = { query, replacement, wholeWord, matchCase, exceptWords ->
                            scope.launch(sessionDispatcher) {
                                val (_, acked) = drainEditQueueOnWorker()
                                runCatching {
                                    val count = session.replaceAllAdvanced(query, replacement, wholeWord, matchCase, exceptWords)
                                    val st = session.getState()
                                    count to st
                                }.onSuccess { (count, st) ->
                                    commitStateAtomically(st, ackedImeOps = acked, forceImeRestart = true)
                                    withContext(Dispatchers.Main.immediate) {
                                        findMatchStatus = null
                                    }
                                    snackbarHostState.showSnackbar("แทนที่แล้ว $count ตำแหน่ง")
                                }
                            }
                        },
                        onClose = {
                            scope.launch(sessionDispatcher) { runCatching { session.findText("", true) } }
                            findMatchStatus = null
                            showFindBar = false
                            if (isViewOnly || externalKeyboardMode) {
                                imeView?.focusWithoutSoftKeyboard()
                            }
                        },
                    )
                }

                // Missing font subtle banner if document uses uninstalled fonts
                val fallbackShown = state.fontShownAs
                if (activeOpt?.fontName == null &&
                    !fallbackShown.isNullOrBlank() &&
                    state.fontName != null &&
                    !fallbackShown.equals(state.fontName, ignoreCase = true)
                ) {
                    Surface(
                        color = Color(0xFFFEF3C7),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "ไม่มีฟอนต์ \"${state.fontName}\" (แสดงด้วย $fallbackShown แทน)",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF92400E),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = "เพิ่มฟอนต์",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = KhianKrubColors.BandNavy,
                                modifier = Modifier
                                    .padding(start = 8.dp)
                                    .clickable { onImportFont() },
                            )
                        }
                    }
                }

                val containerWidthPx = viewportWidthPxInt.toFloat()
                val maxZoomedPageWidthPx = state.pages.maxOfOrNull { p ->
                    val pageFitScale = ((containerWidthPx - horizontalMarginPx).coerceAtLeast(100f)) / p.widthPt.coerceAtLeast(1f)
                    p.widthPt * pageFitScale * userZoom
                } ?: (containerWidthPx - horizontalMarginPx)
                val totalContentWidthPx = max(containerWidthPx, maxZoomedPageWidthPx + horizontalMarginPx)
                val totalContentWidthDp = with(density) { totalContentWidthPx.toDp() }

                val showUnifiedRibbon = showRuler || (!isViewOnly && state.headerFooter.editing)
                if (showUnifiedRibbon) {
                    val activePageIdx = state.ruler.pageIndex.toInt().coerceIn(0, (state.pages.size - 1).coerceAtLeast(0))
                    val activePageW = state.pages.getOrNull(activePageIdx)?.widthPt
                        ?: state.ruler.pageWidthPt.coerceAtLeast(1f)
                    val activeFitScale = ((containerWidthPx - horizontalMarginPx).coerceAtLeast(100f)) / activePageW.coerceAtLeast(1f)
                    val activeDisplayScale = activeFitScale * userZoom
                    val activePageWidthPx = activePageW * activeDisplayScale
                    val pageLeftInViewportPx = (totalContentWidthPx - activePageWidthPx) / 2f - hScrollState.value

                    HorizontalRulerBar(
                        ruler = state.ruler,
                        headerFooter = state.headerFooter,
                        displayScale = activeDisplayScale,
                        pageLeftInViewportPx = pageLeftInViewportPx,
                        darkTheme = darkPage,
                        readOnly = isViewOnly,
                        useCm = rulerUseCm,
                        selectedTabKind = selectedTabKind,
                        onCycleTabKind = { cycleTabKindPersisted() },
                        onToggleUnit = { toggleRulerUnitPersisted() },
                        onInsertTab = { runCmd("text.tab", messageOnError = false) },
                        onOpenTabsSheet = { openSheetFast(ActiveSheet.TABS) },
                        onEditHeader = {
                            val targetPage = if (state.headerFooter.editing) state.headerFooter.pageIndex.toInt() else activePageIdx
                            runCmd("insert.editHeader", JSONObject().put("page", targetPage))
                        },
                        onEditFooter = {
                            val targetPage = if (state.headerFooter.editing) state.headerFooter.pageIndex.toInt() else activePageIdx
                            runCmd("insert.editFooter", JSONObject().put("page", targetPage))
                        },
                        onOpenHeaderFooterSheet = { openSheetFast(ActiveSheet.HEADER_FOOTER) },
                        onCloseHeaderFooter = { runCmd("insert.closeHeader") },
                        onPrevSectionHf = { runCmd("hf.previous") },
                        onNextSectionHf = { runCmd("hf.next") },
                        onToggleLinkToPrevious = { runCmd("layout.linkToPrevious") },
                        onCloseRuler = { setShowRulerPersisted(false) },
                        onCommitIndents = { leftPt, rightPt, firstLinePt ->
                            val params = JSONObject()
                            if (leftPt != null) params.put("left", leftPt.toDouble())
                            if (rightPt != null) params.put("right", rightPt.toDouble())
                            if (firstLinePt != null) params.put("firstLine", firstLinePt.toDouble())
                            runCmd("para.indents", params)
                        },
                        onCommitTabSet = { posPt, align, leader ->
                            val stop = JSONObject()
                                .put("pos", posPt.toDouble())
                                .put("align", align)
                                .put("leader", leader)
                            runCmd("para.tabs", JSONObject().put("set", JSONArray().put(stop)))
                        },
                        onCommitTabMove = { oldPosPt, newPosPt, align, leader ->
                            val stop = JSONObject()
                                .put("pos", newPosPt.toDouble())
                                .put("align", align)
                                .put("leader", leader)
                            runCmd(
                                "para.tabs",
                                JSONObject()
                                    .put("clear", JSONArray().put(oldPosPt.toDouble()))
                                    .put("set", JSONArray().put(stop))
                            )
                        },
                        onCommitTabClear = { posPt ->
                            runCmd("para.tabs", JSONObject().put("clear", JSONArray().put(posPt.toDouble())))
                        },
                        onGuideChanged = { rulerGuide = it },
                    )
                }

                // Single-pass Box (NO SubcomposeLayout / BoxWithConstraints!) — height changes from
                // keyboard opening/closing never trigger recomposition of the document viewport!
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                        .onGloballyPositioned { viewportCoords = it }
                        .onSizeChanged { sz ->
                            if (sz.width > 0 && sz.width != viewportWidthPxInt) {
                                viewportWidthPxInt = sz.width
                            }
                            if (sz.height > 0 && sz.height != viewportHeightPxInt) {
                                viewportHeightPxInt = sz.height
                            }
                        }
                ) {
                    val pageCoordsMap = remember(session) { HashMap<Int, LayoutCoordinates>() }
                    var lastCommittedZoom by remember { mutableFloatStateOf(userZoom) }
                    var lastCommittedWidthPx by remember { mutableFloatStateOf(containerWidthPx) }
                    var pinchFocalPair by remember { mutableStateOf<Pair<Float, Float>?>(null) }
                    var pendingFocalAdjust by remember { mutableStateOf<Pair<Float, Float>?>(null) }

                    SideEffect {
                        if (userZoom != lastCommittedZoom) {
                            val prevW = lastCommittedWidthPx.coerceAtLeast(1f)
                            val (prevFx, newFx) = pinchFocalPair ?: (containerWidthPx / 2f to containerWidthPx / 2f)
                            val anchorRatio = ((hScrollState.value + prevFx) / prevW).coerceIn(0f, 1f)
                            pendingFocalAdjust = anchorRatio to newFx
                            lastCommittedZoom = userZoom
                            lastCommittedWidthPx = totalContentWidthPx
                            pinchFocalPair = null
                        } else if (abs(totalContentWidthPx - lastCommittedWidthPx) > 1f) {
                            lastCommittedWidthPx = totalContentWidthPx
                        }
                    }

                    LaunchedEffect(hScrollState.maxValue, totalContentWidthPx, pendingFocalAdjust) {
                        val pending = pendingFocalAdjust ?: return@LaunchedEffect
                        val (anchorRatio, focalX) = pending
                        val expectedMax = (totalContentWidthPx - containerWidthPx).roundToInt().coerceAtLeast(0)
                        if (abs(hScrollState.maxValue - expectedMax) <= 2) {
                            val target = (anchorRatio * totalContentWidthPx - focalX)
                                .coerceIn(0f, hScrollState.maxValue.toFloat())
                            hScrollState.scrollTo(target.roundToInt())
                            pendingFocalAdjust = null
                        }
                    }

                    // Hidden native IME / hardware-keyboard proxy view
                    AndroidView(
                        factory = { ctx ->
                            EditorInputView(ctx).also { v ->
                                v.host = imeHost
                                v.thaiDigitsMode = thaiDigitsTypingMode
                                v.syncInitialIfNeeded(runCatching { session.getInputContext(4096u) }.getOrNull())
                                v.applyInputMode(
                                    readOnly = isViewOnly,
                                    suppressSoftKeyboard = isViewOnly || externalKeyboardMode,
                                )
                                imeView = v
                            }
                        },
                        update = { v ->
                            v.host = imeHost
                            v.thaiDigitsMode = thaiDigitsTypingMode
                            v.applyInputMode(
                                readOnly = isViewOnly,
                                suppressSoftKeyboard = isViewOnly || externalKeyboardMode,
                            )
                        },
                        modifier = Modifier.size(1.dp),
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(containerWidthPx) {
                                awaitEachGesture {
                                    awaitFirstDown(requireUnconsumed = false)
                                    var wasPinching = false
                                    do {
                                        val event = awaitPointerEvent(PointerEventPass.Initial)
                                        val pressed = event.changes.count { it.pressed }
                                        if (pressed >= 2) {
                                            wasPinching = true
                                            val zoom = event.calculateZoom()
                                            val pan = event.calculatePan()
                                            val centroid = event.calculateCentroid(useCurrent = true)
                                            if (zoom.isFinite() && abs(zoom - 1f) > 0.001f) {
                                                val newZoom = (userZoom * zoom).coerceIn(0.6f, 3.5f)
                                                if (abs(newZoom - userZoom) > 0.0005f) {
                                                    val prevX = if (centroid.x.isFinite()) centroid.x - pan.x else containerWidthPx / 2f
                                                    val newX = if (centroid.x.isFinite()) centroid.x else containerWidthPx / 2f
                                                    pinchFocalPair = prevX to newX
                                                    userZoom = newZoom
                                                }
                                            } else if (pan.x.isFinite() && pan.x != 0f) {
                                                hScrollState.dispatchRawDelta(-pan.x)
                                            }
                                            if (pan.y.isFinite() && pan.y != 0f) {
                                                listState.dispatchRawDelta(-pan.y)
                                            }
                                            event.changes.forEach { it.consume() }
                                        } else if (wasPinching) {
                                            event.changes.forEach { it.consume() }
                                        }
                                    } while (event.changes.any { it.pressed })
                                }
                            }
                            .horizontalScroll(hScrollState),
                    ) {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .width(totalContentWidthDp)
                                .fillMaxHeight(),
                            contentPadding = PaddingValues(vertical = 14.dp, horizontal = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            items(state.pages.size, key = { it }) { pageIdx ->
                                val pageSize = state.pages[pageIdx]
                                val fitScale = ((containerWidthPx - horizontalMarginPx).coerceAtLeast(100f)) / pageSize.widthPt.coerceAtLeast(1f)
                                val displayScale = fitScale * userZoom
                                val (steppedRenderScale, renderBucket) = computeRenderScale(
                                    pageSize = pageSize,
                                    containerWidthPx = containerWidthPx,
                                    horizontalMarginPx = horizontalMarginPx,
                                    userZoom = userZoom,
                                )

                                val pageSelRects = selRectsByPage[pageIdx].orEmpty()
                                val pageCaret = state.caret?.takeIf { it.page.toInt() == pageIdx }
                                val primaryFocusPage = state.selectedObject?.page?.toInt()
                                    ?: state.caret?.page?.toInt()
                                    ?: state.selectionRects.firstOrNull()?.page?.toInt()
                                    ?: -1

                                val hfRenderMode = computeHfRenderMode(state)
                                val renderTarget = PageRenderTarget(
                                    rev = state.rev.toLong(),
                                    scale = steppedRenderScale,
                                    scaleBucket = renderBucket,
                                    dark = darkPage,
                                    hfRenderMode = hfRenderMode,
                                    focusPage = primaryFocusPage,
                                )
                                val currentTarget by rememberUpdatedState(renderTarget)

                                LaunchedEffect(pageIdx) {
                                    val targetChannel = Channel<PageRenderTarget>(Channel.CONFLATED)
                                    launch {
                                        snapshotFlow { currentTarget }.collect { t ->
                                            targetChannel.trySend(t)
                                        }
                                    }

                                    fun publishPageEntry(entry: PageBitmapEntry) {
                                        val latestCur = pageBitmaps[pageIdx]
                                        if (latestCur == null ||
                                            latestCur.scaleBucket != entry.scaleBucket ||
                                            latestCur.dark != entry.dark ||
                                            latestCur.hfRenderMode != entry.hfRenderMode ||
                                            latestCur.rev <= entry.rev
                                        ) {
                                            pageBitmaps[pageIdx] = entry
                                        }
                                        if (pageBitmaps.size > 6) {
                                            val farthestKey = pageBitmaps.keys.maxByOrNull { k -> abs(k - pageIdx) }
                                            if (farthestKey != null && farthestKey != pageIdx) {
                                                pageBitmaps.remove(farthestKey)
                                            }
                                        }
                                    }

                                    for (initialReq in targetChannel) {
                                        var req = initialReq
                                        while (true) {
                                            val newer = targetChannel.tryReceive().getOrNull() ?: break
                                            req = newer
                                        }

                                        val cur = pageBitmaps[pageIdx]
                                        if (cur != null &&
                                            cur.rev >= req.rev &&
                                            cur.scaleBucket == req.scaleBucket &&
                                            cur.dark == req.dark &&
                                            cur.hfRenderMode == req.hfRenderMode
                                        ) {
                                            continue
                                        }

                                        // Same zoom, dark mode & HF mode, newer revision: use Rust layout-diff strip
                                        // (instant 0ms no-op if page unchanged, or exact seamless band patch).
                                        if (cur != null &&
                                            cur.scaleBucket == req.scaleBucket &&
                                            cur.dark == req.dark &&
                                            cur.hfRenderMode == req.hfRenderMode &&
                                            cur.rev != req.rev
                                        ) {
                                            if (req.focusPage != -1 && req.focusPage != pageIdx) {
                                                delay(140L)
                                                while (true) {
                                                    val newer = targetChannel.tryReceive().getOrNull() ?: break
                                                    req = newer
                                                }
                                            }
                                            val curLatest = pageBitmaps[pageIdx]
                                            if (curLatest != null &&
                                                curLatest.scaleBucket == req.scaleBucket &&
                                                curLatest.dark == req.dark &&
                                                curLatest.hfRenderMode == req.hfRenderMode
                                            ) {
                                                if (curLatest.rev >= req.rev) continue
                                                val patched = withContext(Dispatchers.Default) {
                                                    renderDiffPageTripleBuffered(
                                                        session = session,
                                                        pageIdx = pageIdx,
                                                        scale = req.scale,
                                                        scaleBucket = req.scaleBucket,
                                                        dark = req.dark,
                                                        hfRenderMode = req.hfRenderMode,
                                                        cur = curLatest,
                                                        srcCopyPaint = srcCopyPaint,
                                                    )
                                                }
                                                if (patched != null) {
                                                    publishPageEntry(patched)
                                                    continue
                                                }
                                            }
                                        }

                                        // Debounce pinch-zoom slightly before full rasterization
                                        if (cur != null && cur.scaleBucket != req.scaleBucket && cur.dark == req.dark && cur.hfRenderMode == req.hfRenderMode) {
                                            delay(65L)
                                            while (true) {
                                                val newer = targetChannel.tryReceive().getOrNull() ?: break
                                                req = newer
                                            }
                                        }

                                        // Skip full rasterization of transient fly-by pages during high-speed scrollbar scrubbing.
                                        if (cur == null && curIsFastScrolling) {
                                            val deadline = SystemClock.uptimeMillis() + 110L
                                            while (curIsFastScrolling && SystemClock.uptimeMillis() < deadline) {
                                                delay(20L)
                                            }
                                        }

                                        val curBeforeFull = pageBitmaps[pageIdx]
                                        val fullEntry = renderSemaphore.withPermit {
                                            withContext(Dispatchers.Default) {
                                                renderFullPageTripleBuffered(
                                                    session = session,
                                                    pageIdx = pageIdx,
                                                    scale = req.scale,
                                                    scaleBucket = req.scaleBucket,
                                                    dark = req.dark,
                                                    hfRenderMode = req.hfRenderMode,
                                                    cur = curBeforeFull,
                                                )
                                            }
                                        }
                                        if (fullEntry != null) {
                                            publishPageEntry(fullEntry)
                                        }
                                    }
                                }

                                val cached = pageBitmaps[pageIdx]
                                val boxWdp = with(density) { (pageSize.widthPt * displayScale).toDp() }
                                val boxHdp = with(density) { (pageSize.heightPt * displayScale).toDp() }

                                DisposableEffect(pageIdx) {
                                    onDispose { pageCoordsMap.remove(pageIdx) }
                                }

                                val curDisplayScale by rememberUpdatedState(displayScale)
                                val curIsViewOnly by rememberUpdatedState(isViewOnly)
                                val curExternalKeyboardMode by rememberUpdatedState(externalKeyboardMode)
                                val curHasSelection by rememberUpdatedState(state.hasSelection)
                                val curSelectedObject by rememberUpdatedState(state.selectedObject)
                                val curViewportCoords by rememberUpdatedState(viewportCoords)
                                val curViewportWidthPx by rememberUpdatedState(viewportWidthPxInt.toFloat())
                                val curViewportHeightPx by rememberUpdatedState(viewportHeightPxInt.toFloat())
                                val curUserZoom by rememberUpdatedState(userZoom)

                                Box(
                                    modifier = Modifier
                                        .size(width = boxWdp, height = boxHdp)
                                        .onGloballyPositioned { coords -> pageCoordsMap[pageIdx] = coords }
                                        .shadow(3.dp, RoundedCornerShape(2.dp))
                                        .background(if (darkPage) Color(0xFF20222A) else Color.White)
                                        .pointerInput(pageIdx, displayScale, isViewOnly, externalKeyboardMode) {
                                            detectTapGestures(
                                                onTap = { offset ->
                                                    mouseContextMenu = null
                                                    activeSheet = ActiveSheet.NONE
                                                    val xPt = offset.x / displayScale
                                                    val yPt = offset.y / displayScale
                                                    imeView?.flushComposingNow()
                                                    if (!isViewOnly) {
                                                        dispatchSessionOp(
                                                            forceImeRestart = true,
                                                            onCommitted = { st ->
                                                                when {
                                                                    st.selectedObject != null -> imeView?.focusWithoutSoftKeyboard()
                                                                    externalKeyboardMode -> imeView?.focusWithoutSoftKeyboard()
                                                                    else -> imeView?.showKeyboard()
                                                                }
                                                            },
                                                        ) {
                                                            session.tapAt(pageIdx.toUInt(), xPt, yPt, false)
                                                        }
                                                    } else if (state.hasSelection || state.selectedObject != null) {
                                                        runCmd("select.collapse", messageOnError = false)
                                                        imeView?.hideKeyboard()
                                                    } else {
                                                        imeView?.hideKeyboard()
                                                    }
                                                },
                                                onDoubleTap = { offset ->
                                                    mouseContextMenu = null
                                                    activeSheet = ActiveSheet.NONE
                                                    val xPt = offset.x / displayScale
                                                    val yPt = offset.y / displayScale
                                                    imeView?.flushComposingNow()
                                                    dispatchSessionOp(
                                                        forceImeRestart = true,
                                                        onCommitted = { st ->
                                                            when {
                                                                isViewOnly -> imeView?.hideKeyboard()
                                                                st.selectedObject != null -> imeView?.focusWithoutSoftKeyboard()
                                                                externalKeyboardMode -> imeView?.focusWithoutSoftKeyboard()
                                                                else -> imeView?.showKeyboard()
                                                            }
                                                        },
                                                    ) {
                                                        session.doubleTapAt(pageIdx.toUInt(), xPt, yPt, !isViewOnly)
                                                    }
                                                },
                                                onLongPress = { offset ->
                                                    mouseContextMenu = null
                                                    activeSheet = ActiveSheet.NONE
                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    val xPt = offset.x / displayScale
                                                    val yPt = offset.y / displayScale
                                                    val pCoords = pageCoordsMap[pageIdx]
                                                    val vpCoords = curViewportCoords
                                                    val anchorInVp = if (vpCoords != null && pCoords != null && vpCoords.isAttached && pCoords.isAttached) {
                                                        vpCoords.localPositionOf(pCoords, offset)
                                                    } else {
                                                        Offset(curViewportWidthPx / 2f, curViewportHeightPx / 3f)
                                                    }
                                                    imeView?.flushComposingNow()
                                                    dispatchSessionOp(
                                                        forceImeRestart = true,
                                                        onCommitted = { st ->
                                                            if (!st.hasSelection && st.selectedObject == null) {
                                                                // Long-press on an empty line, empty cell, or blank space:
                                                                // pop up the Paste / Context menu right above the cursor!
                                                                mouseContextMenu = anchorInVp
                                                            }
                                                            if (isViewOnly) {
                                                                imeView?.hideKeyboard()
                                                            } else if (st.selectedObject != null || externalKeyboardMode) {
                                                                imeView?.focusWithoutSoftKeyboard()
                                                            }
                                                        },
                                                    ) {
                                                        session.selectWordAt(pageIdx.toUInt(), xPt, yPt)
                                                    }
                                                },
                                            )
                                        }
                                        // Inner pointerInput runs BEFORE detectTapGestures & LazyColumn in Main pass,
                                        // and AFTER child handles (SelectionHandleDot / SelectedObjectOverlay):
                                        // 1) Mouse left-click + drag selects text smoothly across lines & pages
                                        // 2) Secondary button (right-click) opens Cut/Copy/Paste context menu at pointer
                                        // 3) Touch events are completely untouched!
                                        .pointerInput(pageIdx) {
                                            val dragSlopPx = 4.dp.toPx()
                                            val doubleClickSlopPx = 14.dp.toPx()
                                            val autoScrollEdgePx = 36.dp.toPx()
                                            awaitPointerEventScope {
                                                while (true) {
                                                    val event = awaitPointerEvent(PointerEventPass.Main)
                                                    val first = event.changes.firstOrNull() ?: continue
                                                    if (first.isConsumed) continue

                                                    // Right-click (Mouse secondary button / trackpad 2-finger click / stylus secondary)
                                                    if (event.type == PointerEventType.Press && event.buttons.isSecondaryPressed) {
                                                        event.changes.forEach { it.consume() }
                                                        activeSheet = ActiveSheet.NONE
                                                        val localPos = first.position
                                                        val pCoords = pageCoordsMap[pageIdx]
                                                        val vpCoords = curViewportCoords
                                                        val anchorInVp = if (vpCoords != null && pCoords != null && vpCoords.isAttached && pCoords.isAttached) {
                                                            vpCoords.localPositionOf(pCoords, localPos)
                                                        } else {
                                                            Offset(curViewportWidthPx / 2f, curViewportHeightPx / 3f)
                                                        }
                                                        mouseContextMenu = anchorInVp

                                                        if (!curHasSelection && curSelectedObject == null && !curIsViewOnly) {
                                                            val scale = curDisplayScale.coerceAtLeast(0.1f)
                                                            val xPt = localPos.x / scale
                                                            val yPt = localPos.y / scale
                                                            imeView?.flushComposingNow()
                                                            dispatchSessionOp(
                                                                forceImeRestart = true,
                                                                onCommitted = { st ->
                                                                    when {
                                                                        curIsViewOnly -> imeView?.hideKeyboard()
                                                                        st.selectedObject != null || curExternalKeyboardMode -> imeView?.focusWithoutSoftKeyboard()
                                                                    }
                                                                },
                                                            ) {
                                                                session.tapAt(pageIdx.toUInt(), xPt, yPt, false)
                                                            }
                                                        }

                                                        while (true) {
                                                            val next = awaitPointerEvent(PointerEventPass.Main)
                                                            next.changes.forEach { it.consume() }
                                                            if (next.type == PointerEventType.Release || next.changes.none { it.pressed }) {
                                                                break
                                                            }
                                                        }
                                                        continue
                                                    }

                                                    // Mouse primary button: Click, Double-Click, Shift+Click, and Click-and-Drag Selection
                                                    if (event.type == PointerEventType.Press &&
                                                        first.type == PointerType.Mouse &&
                                                        event.buttons.isPrimaryPressed &&
                                                        !event.buttons.isSecondaryPressed
                                                    ) {
                                                        first.consume()
                                                        mouseContextMenu = null
                                                        activeSheet = ActiveSheet.NONE

                                                        val downId = first.id
                                                        val downPos = first.position
                                                        val shiftHeld = event.keyboardModifiers.isShiftPressed
                                                        val startScale = curDisplayScale.coerceAtLeast(0.1f)
                                                        val startXPt = downPos.x / startScale
                                                        val startYPt = downPos.y / startScale
                                                        var dragged = false

                                                        while (true) {
                                                            val next = awaitPointerEvent(PointerEventPass.Main)
                                                            val change = next.changes.firstOrNull { it.id == downId } ?: break
                                                            if (next.buttons.isSecondaryPressed) {
                                                                next.changes.forEach { it.consume() }
                                                                if (dragged) mouseDragChannel.trySend(MouseDragOp.End)
                                                                break
                                                            }
                                                            if (!change.pressed || !next.buttons.isPrimaryPressed) {
                                                                change.consume()
                                                                if (dragged) {
                                                                    mouseDragChannel.trySend(MouseDragOp.End)
                                                                } else {
                                                                    imeView?.flushComposingNow()
                                                                    val now = System.currentTimeMillis()
                                                                    val isDoubleClick = !shiftHeld &&
                                                                        lastMouseClick.pageIdx == pageIdx &&
                                                                        (now - lastMouseClick.timeMs) <= 400L &&
                                                                        (downPos - lastMouseClick.pos).getDistance() <= doubleClickSlopPx
                                                                    lastMouseClick.timeMs = if (isDoubleClick) 0L else now
                                                                    lastMouseClick.pageIdx = pageIdx
                                                                    lastMouseClick.pos = downPos

                                                                    if (isDoubleClick) {
                                                                        dispatchSessionOp(
                                                                            forceImeRestart = true,
                                                                            onCommitted = { st ->
                                                                                when {
                                                                                    curIsViewOnly -> imeView?.hideKeyboard()
                                                                                    st.selectedObject != null || curExternalKeyboardMode -> imeView?.focusWithoutSoftKeyboard()
                                                                                    else -> imeView?.showKeyboard()
                                                                                }
                                                                            },
                                                                        ) {
                                                                            session.doubleTapAt(pageIdx.toUInt(), startXPt, startYPt, !curIsViewOnly)
                                                                        }
                                                                    } else if (!curIsViewOnly || shiftHeld) {
                                                                        dispatchSessionOp(
                                                                            forceImeRestart = true,
                                                                            onCommitted = { st ->
                                                                                when {
                                                                                    curIsViewOnly -> imeView?.hideKeyboard()
                                                                                    st.selectedObject != null || curExternalKeyboardMode -> imeView?.focusWithoutSoftKeyboard()
                                                                                    else -> imeView?.showKeyboard()
                                                                                }
                                                                            },
                                                                        ) {
                                                                            session.tapAt(pageIdx.toUInt(), startXPt, startYPt, shiftHeld)
                                                                        }
                                                                    } else if (curHasSelection || curSelectedObject != null) {
                                                                        runCmd("select.collapse", messageOnError = false)
                                                                        imeView?.hideKeyboard()
                                                                    } else {
                                                                        imeView?.hideKeyboard()
                                                                    }
                                                                }
                                                                break
                                                            }

                                                            change.consume()
                                                            val curPos = change.position
                                                            if (!dragged && (curPos - downPos).getDistance() >= dragSlopPx) {
                                                                dragged = true
                                                                imeView?.flushComposingNow()
                                                                if (!shiftHeld) {
                                                                    mouseDragChannel.trySend(MouseDragOp.Start(pageIdx, startXPt, startYPt))
                                                                }
                                                            }
                                                            if (dragged) {
                                                                val liveScale = curDisplayScale.coerceAtLeast(0.1f)
                                                                val srcCoords = pageCoordsMap[pageIdx]
                                                                val (targetPage, targetXPt, targetYPt) = mapPointerAcrossPages(
                                                                    sourceCoords = srcCoords,
                                                                    localPos = curPos,
                                                                    fallbackPageIdx = pageIdx,
                                                                    allPageCoords = pageCoordsMap,
                                                                    displayScale = liveScale,
                                                                )
                                                                mouseDragChannel.trySend(MouseDragOp.Extend(targetPage, targetXPt, targetYPt))

                                                                val vpCoords = curViewportCoords
                                                                if (vpCoords != null && srcCoords != null && vpCoords.isAttached && srcCoords.isAttached) {
                                                                    val vpPos = vpCoords.localPositionOf(srcCoords, curPos)
                                                                    if (vpPos.y < autoScrollEdgePx) {
                                                                        listState.dispatchRawDelta(-16f)
                                                                    } else if (vpPos.y > curViewportHeightPx - autoScrollEdgePx) {
                                                                        listState.dispatchRawDelta(16f)
                                                                    }
                                                                    if (curUserZoom > 1.02f) {
                                                                        if (vpPos.x < autoScrollEdgePx) {
                                                                            hScrollState.dispatchRawDelta(-16f)
                                                                        } else if (vpPos.x > curViewportWidthPx - autoScrollEdgePx) {
                                                                            hScrollState.dispatchRawDelta(16f)
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                ) {
                                    val bmp = cached?.imageBitmap
                                    if (bmp != null) {
                                        Image(
                                            bitmap = bmp,
                                            contentDescription = "หน้า ${pageIdx + 1}",
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    }

                                    // Exact Caret & Selection Highlight overlay (100% frame-locked to Vello glyphs)
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        for (r in pageSelRects) {
                                            drawRect(
                                                color = KhianKrubColors.SelectionBlue,
                                                topLeft = Offset(r.x * displayScale, r.y * displayScale),
                                                size = Size(r.width * displayScale, r.height * displayScale),
                                            )
                                        }
                                        if (!isViewOnly && !state.hasSelection && pageCaret != null && caretBlinkState.value) {
                                            drawRect(
                                                color = if (darkPage) Color(0xFF93C5FD) else KhianKrubColors.CaretBlue,
                                                topLeft = Offset(pageCaret.x * displayScale, pageCaret.y * displayScale),
                                                size = Size(
                                                    (pageCaret.width * displayScale).coerceAtLeast(2.dp.toPx()),
                                                    pageCaret.height * displayScale,
                                                ),
                                            )
                                        }
                                    }

                                    // Dashed Header & Footer boundaries + Thai tags while editing Header/Footer
                                    if (!isViewOnly && state.headerFooter.editing) {
                                        HeaderFooterPageOverlay(
                                            pageSize = pageSize,
                                            displayScale = displayScale,
                                            darkPage = darkPage,
                                        )
                                    }

                                    // Selected picture / shape / chart resize & move overlay
                                    val pageSelectedObj = state.selectedObject?.takeIf { it.page.toInt() == pageIdx }
                                    if (!isViewOnly && pageSelectedObj != null) {
                                        SelectedObjectOverlay(
                                            obj = pageSelectedObj,
                                            stateRev = state.rev.toLong(),
                                            pageWidthPt = pageSize.widthPt,
                                            pageHeightPt = pageSize.heightPt,
                                            displayScale = displayScale,
                                            darkPage = darkPage,
                                            pageCoordsProvider = { pageCoordsMap[pageIdx] },
                                            onCommitBounds = { wPt, hPt, xPt, yPt, lockAspect ->
                                                dispatchSessionOp(forceImeRestart = false) {
                                                    session.resizeSelectedObject(
                                                        wPt,
                                                        hPt,
                                                        xPt,
                                                        yPt,
                                                        if (xPt != null && yPt != null) pageIdx.toUInt() else null,
                                                        lockAspect,
                                                    )
                                                }
                                            },
                                        )
                                    }

                                    // Draggable selection handles
                                    if (state.hasSelection && state.selectedObject == null && state.selectionRects.isNotEmpty()) {
                                        val firstGlobal = state.selectionRects.first()
                                        val lastGlobal = state.selectionRects.last()
                                        if (firstGlobal.page.toInt() == pageIdx) {
                                            SelectionHandleDot(
                                                isStartHandle = true,
                                                xPx = firstGlobal.x * displayScale,
                                                yPx = (firstGlobal.y + firstGlobal.height) * displayScale,
                                                lineHeightPx = (firstGlobal.height * displayScale).coerceAtLeast(with(density) { 14.dp.toPx() }),
                                                pageIdx = pageIdx,
                                                allPageCoords = pageCoordsMap,
                                                displayScale = displayScale,
                                                onDragStart = {
                                                    scope.launch(sessionDispatcher) { runCatching { session.beginSelectionDrag(true) } }
                                                },
                                                onDragToPage = { targetPage, xPt, yPt ->
                                                    dragChannel.trySend(Triple(true, targetPage, Offset(xPt, yPt)))
                                                },
                                                onDragEnd = {
                                                    scope.launch(sessionDispatcher) { runCatching { session.endSelectionDrag() } }
                                                },
                                            )
                                        }
                                        if (lastGlobal.page.toInt() == pageIdx) {
                                            SelectionHandleDot(
                                                isStartHandle = false,
                                                xPx = (lastGlobal.x + lastGlobal.width) * displayScale,
                                                yPx = (lastGlobal.y + lastGlobal.height) * displayScale,
                                                lineHeightPx = (lastGlobal.height * displayScale).coerceAtLeast(with(density) { 14.dp.toPx() }),
                                                pageIdx = pageIdx,
                                                allPageCoords = pageCoordsMap,
                                                displayScale = displayScale,
                                                onDragStart = {
                                                    scope.launch(sessionDispatcher) { runCatching { session.beginSelectionDrag(false) } }
                                                },
                                                onDragToPage = { targetPage, xPt, yPt ->
                                                    dragChannel.trySend(Triple(false, targetPage, Offset(xPt, yPt)))
                                                },
                                                onDragEnd = {
                                                    scope.launch(sessionDispatcher) { runCatching { session.endSelectionDrag() } }
                                                },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (abs(userZoom - 1.0f) > 0.04f && !state.hasSelection) {
                        Surface(
                            color = KhianKrubColors.BandNavyDark.copy(alpha = 0.88f),
                            shape = RoundedCornerShape(20.dp),
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 14.dp, bottom = 14.dp)
                                .clickable { userZoom = 1.0f },
                        ) {
                            Text(
                                text = "${(userZoom * 100).roundToInt()}% · พอดีจอ",
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            )
                        }
                    }

                    val selObj = state.selectedObject
                    if (selObj != null && !isViewOnly) {
                        val objPageSize = state.pages.getOrNull(selObj.page.toInt())
                        val objPageW = objPageSize?.widthPt ?: 595f
                        val objPageH = objPageSize?.heightPt ?: 842f
                        fun applyObjectScale(factor: Float) {
                            val next = computeScaledObjectBounds(selObj, objPageW, objPageH, factor)
                            dispatchSessionOp(forceImeRestart = false) {
                                session.resizeSelectedObject(
                                    next.width,
                                    next.height,
                                    if (selObj.isFloating) next.x else null,
                                    if (selObj.isFloating) next.y else null,
                                    if (selObj.isFloating) selObj.page else null,
                                    true,
                                )
                            }
                        }
                        Surface(
                            color = KhianKrubColors.BandNavyDark,
                            shape = RoundedCornerShape(24.dp),
                            shadowElevation = 6.dp,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 10.dp, start = 8.dp, end = 8.dp),
                        ) {
                            Row(
                                modifier = Modifier
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (selObj.canResize) {
                                    IconButton(
                                        onClick = { applyObjectScale(0.90f) },
                                        modifier = Modifier.size(38.dp),
                                    ) {
                                        Icon(Icons.Default.ZoomOut, contentDescription = "ย่อรูป 10%", tint = Color.White, modifier = Modifier.size(19.dp))
                                    }
                                    Surface(
                                        color = Color.White.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .padding(horizontal = 2.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable { activeSheet = ActiveSheet.OBJECT_SIZE },
                                    ) {
                                        Text(
                                            text = "${formatPtCm(selObj.width)}×${formatPtCm(selObj.height)} ซม.",
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                        )
                                    }
                                    IconButton(
                                        onClick = { applyObjectScale(1.10f) },
                                        modifier = Modifier.size(38.dp),
                                    ) {
                                        Icon(Icons.Default.ZoomIn, contentDescription = "ขยายรูป 10%", tint = Color.White, modifier = Modifier.size(19.dp))
                                    }
                                }
                                IconButton(
                                    onClick = { runCmd("arrange.rotate", JSONObject().put("direction", "right")) },
                                    modifier = Modifier.size(38.dp),
                                ) {
                                    Icon(Icons.Default.RotateRight, contentDescription = "หมุน 90°", tint = Color.White, modifier = Modifier.size(19.dp))
                                }
                                IconButton(
                                    onClick = { activeSheet = ActiveSheet.OBJECT_WRAP },
                                    modifier = Modifier.size(38.dp),
                                ) {
                                    Icon(Icons.Default.Layers, contentDescription = "การจัดวางรูป", tint = Color.White, modifier = Modifier.size(19.dp))
                                }
                                IconButton(
                                    onClick = { cutSelectionToClipboard() },
                                    modifier = Modifier.size(38.dp),
                                ) {
                                    Icon(Icons.Default.ContentCut, contentDescription = "ตัดรูป", tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = { copySelectionToClipboard() },
                                    modifier = Modifier.size(38.dp),
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "คัดลอกรูป", tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = {
                                        activeSheet = ActiveSheet.NONE
                                        dispatchSessionOp(forceImeRestart = false) { session.backspace() }
                                    },
                                    modifier = Modifier.size(38.dp),
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "ลบรูป", tint = Color(0xFFFCA5A5), modifier = Modifier.size(19.dp))
                                }
                            }
                        }
                    } else if (state.hasSelection && selObj == null) {
                        Surface(
                            color = KhianKrubColors.BandNavyDark,
                            shape = RoundedCornerShape(24.dp),
                            shadowElevation = 6.dp,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 10.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (!isViewOnly) {
                                    IconButton(onClick = { cutSelectionToClipboard() }) {
                                        Icon(Icons.Default.ContentCut, contentDescription = "ตัด", tint = Color.White, modifier = Modifier.size(18.dp))
                                    }
                                }
                                IconButton(onClick = { copySelectionToClipboard() }) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "คัดลอก", tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                                if (!isViewOnly) {
                                    IconButton(onClick = { pasteFromClipboard() }) {
                                        Icon(Icons.Default.ContentPaste, contentDescription = "วาง", tint = Color.White, modifier = Modifier.size(18.dp))
                                    }
                                }
                                IconButton(onClick = { runCmd("select.all") }) {
                                    Icon(Icons.Default.SelectAll, contentDescription = "เลือกทั้งหมด", tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }

                    // Right-edge draggable fast-scroll handle + floating page pill for long documents
                    DocumentFastScrollbarOverlay(
                        listState = listState,
                        pages = state.pages,
                        containerWidthPx = containerWidthPx,
                        horizontalMarginPx = horizontalMarginPx,
                        userZoom = userZoom,
                        darkPage = darkPage,
                        onFastScrollingChanged = { isFastScrolling = it },
                        onOpenGoToPage = {
                            if (state.pageCount > 1u) {
                                imeView?.hideKeyboard()
                                showGoToPageDialog = true
                            }
                        },
                        modifier = Modifier.align(Alignment.TopEnd),
                    )

                    val menuAnchor = mouseContextMenu
                    if (menuAnchor != null) {
                        val curStamp = readSystemClipboardStamp()
                        val pasteWillInsertObject = state.clipboardHasObject &&
                            internalObjectClipSystemStamp != null &&
                            curStamp == internalObjectClipSystemStamp
                        val hasSystemTextToPaste = curStamp.second.isNotEmpty()
                        MouseContextMenuOverlay(
                            anchorPx = menuAnchor,
                            viewportWidthPx = viewportWidthPxInt.toFloat(),
                            viewportHeightPx = viewportHeightPxInt.toFloat(),
                            isViewOnly = isViewOnly,
                            hasSelection = state.hasSelection,
                            selectedObject = state.selectedObject,
                            pasteWillInsertObject = pasteWillInsertObject,
                            hasSystemTextToPaste = hasSystemTextToPaste,
                            canUndo = state.canUndo,
                            canRedo = state.canRedo,
                            onDismiss = { mouseContextMenu = null },
                            onCut = {
                                mouseContextMenu = null
                                cutSelectionToClipboard()
                            },
                            onCopy = {
                                mouseContextMenu = null
                                copySelectionToClipboard()
                            },
                            onPaste = {
                                mouseContextMenu = null
                                pasteFromClipboard(plainTextOnly = false)
                            },
                            onPastePlainText = {
                                mouseContextMenu = null
                                pasteFromClipboard(plainTextOnly = true)
                            },
                            onInsertPicture = {
                                mouseContextMenu = null
                                flushThenRun(onPickPicture)
                            },
                            onSelectAll = {
                                mouseContextMenu = null
                                runCmd("select.all")
                            },
                            onDelete = {
                                mouseContextMenu = null
                                dispatchSessionOp(forceImeRestart = true) { session.backspace() }
                            },
                            onUndo = {
                                mouseContextMenu = null
                                runCmd("edit.undo")
                            },
                            onRedo = {
                                mouseContextMenu = null
                                runCmd("edit.redo")
                            },
                            onObjectSize = {
                                mouseContextMenu = null
                                activeSheet = ActiveSheet.OBJECT_SIZE
                            },
                            onObjectWrap = {
                                mouseContextMenu = null
                                activeSheet = ActiveSheet.OBJECT_WRAP
                            },
                            onObjectRotate = {
                                mouseContextMenu = null
                                runCmd("arrange.rotate", JSONObject().put("direction", "right"))
                            },
                        )
                    }

                    rulerGuide?.let { guide ->
                        RulerVerticalGuideOverlay(guide = guide)
                    }
                }
            }
        }

        // Instant in-window bottom sheet overlay (zero Dialog Window creation, zero IME focus thrashing!)
        if (activeSheet != ActiveSheet.NONE) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.36f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { activeSheet = ActiveSheet.NONE },
                contentAlignment = Alignment.BottomCenter,
            ) {
                Surface(
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 6.dp,
                    shadowElevation = 12.dp,
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxWidth()
                        .imePadding()
                        .navigationBarsPadding()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { /* consume tap inside sheet */ },
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .padding(top = 10.dp, bottom = 4.dp)
                                .width(36.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)),
                        )
                        when (activeSheet) {
                            ActiveSheet.FONT_FAMILY -> FontPickerSheet(
                                currentFont = effFontName,
                                catalog = fontCatalog,
                                onSelect = { family ->
                                    updateOptimisticFmt { it.copy(fontName = family) }
                                    activeSheet = ActiveSheet.NONE
                                    runCmd("format.font", JSONObject().put("name", family))
                                },
                                onImportFont = {
                                    activeSheet = ActiveSheet.NONE
                                    onImportFont()
                                },
                                onClose = { activeSheet = ActiveSheet.NONE },
                            )
                            ActiveSheet.FONT_SIZE -> FontSizePickerSheet(
                                currentSize = effFontSize ?: 16f,
                                onSelect = { size ->
                                    updateOptimisticFmt { it.copy(fontSize = size) }
                                    activeSheet = ActiveSheet.NONE
                                    runCmd("format.size", JSONObject().put("size", size.toDouble()))
                                },
                            )
                            ActiveSheet.TEXT_COLOR,
                            ActiveSheet.HIGHLIGHT,
                            ActiveSheet.FONT_STYLE_HUB -> FontStyleHighlightSheet(
                                initialTab = when (activeSheet) {
                                    ActiveSheet.FONT_STYLE_HUB -> FontHubTab.STYLES
                                    else -> FontHubTab.COLOR_HIGHLIGHT
                                },
                                highlightFirst = activeSheet != ActiveSheet.TEXT_COLOR,
                                fontName = effFontName,
                                fontSize = effFontSize,
                                bold = effBold,
                                italic = effItalic,
                                underline = effUnderline,
                                strike = effStrike,
                                superscript = effSuperscript,
                                subscript = effSubscript,
                                textColorHex = effColorHex,
                                highlightHex = effHighlightHex,
                                styleId = effStyleId,
                                styleName = effStyleName,
                                onSelectHighlight = { ooxmlColor, hex ->
                                    updateOptimisticFmt { it.copy(highlightHex = hex, highlightCleared = false) }
                                    runCmd("format.highlight", JSONObject().put("color", ooxmlColor))
                                },
                                onClearHighlight = {
                                    updateOptimisticFmt { it.copy(highlightHex = null, highlightCleared = true) }
                                    runCmd(
                                        "format.highlight",
                                        JSONObject().put("color", "none").put("clearShading", true),
                                    )
                                },
                                onSelectTextColor = { hex ->
                                    updateOptimisticFmt { it.copy(textColorHex = hex) }
                                    runCmd("format.color", JSONObject().put("color", hex))
                                },
                                onOpenFontPicker = {
                                    fontCatalog = FontManager.peekCatalog()
                                    activeSheet = ActiveSheet.FONT_FAMILY
                                },
                                onImportFont = {
                                    activeSheet = ActiveSheet.NONE
                                    onImportFont()
                                },
                                onOpenSizePicker = { activeSheet = ActiveSheet.FONT_SIZE },
                                onSelectSize = { size ->
                                    updateOptimisticFmt { it.copy(fontSize = size) }
                                    runCmd("format.size", JSONObject().put("size", size.toDouble()))
                                },
                                onGrowFont = { runCmd("format.growFont") },
                                onShrinkFont = { runCmd("format.shrinkFont") },
                                onToggleBold = {
                                    updateOptimisticFmt { it.copy(bold = !effBold) }
                                    runCmd("format.bold")
                                },
                                onToggleItalic = {
                                    updateOptimisticFmt { it.copy(italic = !effItalic) }
                                    runCmd("format.italic")
                                },
                                onToggleUnderline = {
                                    updateOptimisticFmt { it.copy(underline = !effUnderline) }
                                    runCmd("format.underline")
                                },
                                onToggleStrike = {
                                    updateOptimisticFmt { it.copy(strike = !effStrike) }
                                    runCmd("format.strikethrough")
                                },
                                onToggleSuperscript = {
                                    val next = !effSuperscript
                                    updateOptimisticFmt { it.copy(superscript = next, subscript = if (next) false else effSubscript) }
                                    runCmd("format.superscript")
                                },
                                onToggleSubscript = {
                                    val next = !effSubscript
                                    updateOptimisticFmt { it.copy(subscript = next, superscript = if (next) false else effSuperscript) }
                                    runCmd("format.subscript")
                                },
                                onToggleThaiDigits = { runCmd("format.thaiDigits") },
                                onSelectStyle = { sid, thaiLabel ->
                                    updateOptimisticFmt { it.copy(styleId = sid, styleName = thaiLabel) }
                                    runCmd("para.style", JSONObject().put("style", sid))
                                },
                                onClearFormatting = {
                                    updateOptimisticFmt {
                                        it.copy(
                                            bold = false,
                                            italic = false,
                                            underline = false,
                                            strike = false,
                                            superscript = false,
                                            subscript = false,
                                            textColorHex = "auto",
                                            highlightHex = null,
                                            highlightCleared = true,
                                        )
                                    }
                                    runCmd("format.clear")
                                },
                                onFixThaiWordCompat = {
                                    runCmd("para.fixThaiWordCompat")
                                    scope.launch {
                                        snackbarHostState.showSnackbar("ปรับจัดแนวกระจายไทยและภาษาไทยสำหรับ MS Word แล้ว (กดเลิกทำได้)")
                                    }
                                },
                                onClose = { activeSheet = ActiveSheet.NONE },
                            )
                            ActiveSheet.PARAGRAPH_HUB -> ParagraphToolsSheet(
                                align = effAlign,
                                isBulleted = state.isBulleted,
                                isNumbered = state.isNumbered,
                                lineSpacing = effSpacing,
                                spaceBeforePt = state.spaceBeforePt,
                                spaceAfterPt = state.spaceAfterPt,
                                keepNext = state.keepNext,
                                pageBreakBefore = state.pageBreakBefore,
                                onToggleBullets = { runCmd("para.bullets") },
                                onSelectBulletKind = { kind ->
                                    runCmd("para.bullets", JSONObject().put("kind", kind))
                                },
                                onSelectNumberingKind = { kind ->
                                    runCmd("para.numbering", JSONObject().put("kind", kind))
                                },
                                onSelectMultilevelKind = { kind ->
                                    runCmd("para.multilevel", JSONObject().put("kind", kind))
                                },
                                onSelectOfficialThaiList = { style, digits ->
                                    val needsNumbering = !state.isNumbered
                                    dispatchSessionOp(forceImeRestart = false) {
                                        if (needsNumbering) {
                                            session.runCommand("para.numbering", "{}")
                                        }
                                        val params = JSONObject()
                                            .put("style", style)
                                            .put("digits", digits)
                                            .toString()
                                        session.runCommand("list.levelStyle", params)
                                    }
                                },
                                onTurnOffList = {
                                    if (state.isBulleted) {
                                        runCmd("para.bullets", JSONObject().put("off", true))
                                    } else {
                                        runCmd("para.numbering", JSONObject().put("off", true))
                                    }
                                },
                                onRestartNumbering = { runCmd("para.restartNumbering") },
                                onContinueNumbering = { runCmd("para.continueNumbering") },
                                onIndent = { runCmd("para.indent") },
                                onOutdent = { runCmd("para.outdent") },
                                onApplyIndentPreset = { leftPt, rightPt, firstLinePt ->
                                    runCmd(
                                        "para.indents",
                                        JSONObject()
                                            .put("left", leftPt.toDouble())
                                            .put("right", rightPt.toDouble())
                                            .put("firstLine", firstLinePt.toDouble()),
                                    )
                                },
                                onOpenTabsSheet = { activeSheet = ActiveSheet.TABS },
                                onSelectAlign = { alignKey, cmd ->
                                    updateOptimisticFmt { it.copy(align = alignKey) }
                                    runCmd(cmd)
                                },
                                onSelectLineSpacing = { spacingVal ->
                                    updateOptimisticFmt { it.copy(lineSpacing = spacingVal) }
                                    runCmd("para.lineSpacing", JSONObject().put("value", spacingVal.toDouble()))
                                },
                                onSetSpaceBefore = { pt ->
                                    runCmd("para.spacing", JSONObject().put("before", pt.toDouble()))
                                },
                                onSetSpaceAfter = { pt ->
                                    runCmd("para.spacing", JSONObject().put("after", pt.toDouble()))
                                },
                                onToggleKeepNext = { on ->
                                    runCmd("para.keepNext", JSONObject().put("value", on))
                                },
                                onTogglePageBreakBefore = { on ->
                                    runCmd("para.pageBreakBefore", JSONObject().put("value", on))
                                },
                                onResetParagraph = { runCmd("para.reset") },
                                onFixThaiWordCompat = {
                                    runCmd("para.fixThaiWordCompat")
                                    scope.launch {
                                        snackbarHostState.showSnackbar("ปรับจัดแนวกระจายไทยและภาษาไทยสำหรับ MS Word แล้ว (กดเลิกทำได้)")
                                    }
                                },
                                onClose = { activeSheet = ActiveSheet.NONE },
                            )
                            ActiveSheet.TABLE_HUB -> TableToolsSheet(
                                table = state.table,
                                paraAlign = effAlign,
                                hasSelection = state.hasSelection,
                                useCm = rulerUseCm,
                                onInsertTable = { rows, cols, styleId ->
                                    activeSheet = ActiveSheet.NONE
                                    runCmd(
                                        "insert.table",
                                        JSONObject()
                                            .put("rows", rows)
                                            .put("cols", cols)
                                            .put("style", styleId),
                                    )
                                },
                                onInsertQuickTable = { kind ->
                                    activeSheet = ActiveSheet.NONE
                                    runCmd("table.quick", JSONObject().put("kind", kind))
                                },
                                onConvertTextToTable = { sep ->
                                    activeSheet = ActiveSheet.NONE
                                    runCmd("table.fromText", JSONObject().put("separator", sep))
                                },
                                onInsertRowAbove = { runCmd("table.insertRowAbove") },
                                onInsertRowBelow = { runCmd("table.insertRowBelow") },
                                onInsertColLeft = { runCmd("table.insertColumnLeft") },
                                onInsertColRight = { runCmd("table.insertColumnRight") },
                                onDeleteRow = { runCmd("table.deleteRow") },
                                onDeleteCol = { runCmd("table.deleteColumn") },
                                onDeleteTable = {
                                    activeSheet = ActiveSheet.NONE
                                    runCmd("table.deleteTable")
                                },
                                onSelectCell = { runCmd("table.selectCell") },
                                onSelectRow = { runCmd("table.selectRow") },
                                onSelectCol = { runCmd("table.selectColumn") },
                                onSelectTable = { runCmd("table.selectTable") },
                                onMergeCells = { runCmd("table.merge") },
                                onSplitCell = { cols ->
                                    runCmd("table.split", JSONObject().put("columns", cols))
                                },
                                onSplitTable = { runCmd("table.splitTable") },
                                onCellAlign = { value ->
                                    runCmd("table.cellAlign", JSONObject().put("value", value))
                                },
                                onTextDirection = { value ->
                                    runCmd("table.textDirection", JSONObject().put("value", value))
                                },
                                onTableAlign = { alignVal ->
                                    runCmd("table.properties", JSONObject().put("align", alignVal))
                                },
                                onAutoFit = { mode ->
                                    runCmd("table.autofit", JSONObject().put("mode", mode))
                                },
                                onDistributeCols = { runCmd("table.distributeColumns") },
                                onDistributeRows = { runCmd("table.distributeRows") },
                                onSetColumnWidthPt = { widthPt ->
                                    runCmd("table.columnWidth", JSONObject().put("width", widthPt.toDouble()))
                                },
                                onSetCellMargins = { topPt, leftPt, bottomPt, rightPt ->
                                    runCmd(
                                        "table.cellMargins",
                                        JSONObject()
                                            .put("top", topPt.toDouble())
                                            .put("left", leftPt.toDouble())
                                            .put("bottom", bottomPt.toDouble())
                                            .put("right", rightPt.toDouble()),
                                    )
                                },
                                onToggleRepeatHeader = { on ->
                                    runCmd("table.repeatHeader", JSONObject().put("value", on))
                                },
                                onSortTable = { desc ->
                                    runCmd("table.sort", JSONObject().put("descending", desc).put("header", state.table.headerRow))
                                },
                                onConvertTableToText = {
                                    activeSheet = ActiveSheet.NONE
                                    runCmd("table.toText", JSONObject().put("separator", "tab"))
                                },
                                onApplyTableStyle = { styleId ->
                                    runCmd("table.style", JSONObject().put("style", styleId))
                                },
                                onToggleLookOption = { key, value ->
                                    runCmd("table.look", JSONObject().put(key, value))
                                },
                                onSetCellShading = { hexOrNull ->
                                    val params = JSONObject()
                                    if (hexOrNull == null) params.put("color", JSONObject.NULL)
                                    else params.put("color", hexOrNull)
                                    runCmd("table.shading", params)
                                },
                                onApplyBorders = { kind, widthPt, scopeMode ->
                                    runCmd(
                                        "table.borders",
                                        JSONObject()
                                            .put("kind", kind)
                                            .put("width", widthPt.toDouble())
                                            .put("scope", scopeMode),
                                    )
                                },
                                onClose = { activeSheet = ActiveSheet.NONE },
                            )
                            ActiveSheet.THAI_DOC_TOOLS -> ThaiDocumentToolsSheet(
                                onInsertStamp = { id, place, ink, unit ->
                                    activeSheet = ActiveSheet.NONE
                                    val params = JSONObject()
                                        .put("id", id)
                                        .put("place", place)
                                        .put("ink", ink)
                                    if (unit.isNotEmpty()) params.put("unit", unit)
                                    runCmd("insert.stamp", params)
                                    scope.launch { snackbarHostState.showSnackbar("แทรกตราประทับลงเอกสารแล้ว (กดเลิกทำได้)") }
                                },
                                onSetWatermark = { text, diagonal, semitransparent ->
                                    activeSheet = ActiveSheet.NONE
                                    runCmd(
                                        "design.watermark",
                                        JSONObject()
                                            .put("text", text)
                                            .put("diagonal", diagonal)
                                            .put("semitransparent", semitransparent),
                                    )
                                    scope.launch { snackbarHostState.showSnackbar("ใส่ลายน้ำ \"$text\" แล้ว") }
                                },
                                onRemoveWatermark = {
                                    activeSheet = ActiveSheet.NONE
                                    runCmd("design.watermark", JSONObject().put("remove", true))
                                    scope.launch { snackbarHostState.showSnackbar("ลบลายน้ำออกแล้ว") }
                                },
                                onSetOfficialMarks = { secrecy, urgency ->
                                    val params = JSONObject()
                                    if (secrecy != null) params.put("secrecy", secrecy)
                                    if (urgency != null) params.put("urgency", urgency)
                                    runCmd("design.officialMarks", params)
                                },
                                onInsertQrCode = { text, sizePt, caption ->
                                    activeSheet = ActiveSheet.NONE
                                    runCmd(
                                        "insert.qrCode",
                                        JSONObject()
                                            .put("text", text)
                                            .put("size", sizePt.toDouble())
                                            .put("caption", caption),
                                    )
                                    scope.launch { snackbarHostState.showSnackbar("แทรก QR Code แล้ว") }
                                },
                                onInsertTextFromFile = {
                                    activeSheet = ActiveSheet.NONE
                                    flushThenRun(onInsertTextFromFile)
                                },
                                onClose = { activeSheet = ActiveSheet.NONE },
                            )
                            ActiveSheet.TABS -> TabsSettingsSheet(
                                ruler = state.ruler,
                                useCm = rulerUseCm,
                                onToggleUnit = { toggleRulerUnitPersisted() },
                                onAddTab = { posPt, align, leader ->
                                    val stop = JSONObject()
                                        .put("pos", posPt.toDouble())
                                        .put("align", align)
                                        .put("leader", leader)
                                    runCmd("para.tabs", JSONObject().put("set", JSONArray().put(stop)))
                                },
                                onClearTab = { posPt ->
                                    runCmd("para.tabs", JSONObject().put("clear", JSONArray().put(posPt.toDouble())))
                                },
                                onClearAllTabs = {
                                    runCmd("para.tabs", JSONObject().put("clearAll", true))
                                },
                                onSetDefaultTab = { defaultPt ->
                                    runCmd("para.tabs", JSONObject().put("default", defaultPt.toDouble()))
                                },
                                onApplyIndentPreset = { leftPt, rightPt, firstLinePt ->
                                    runCmd(
                                        "para.indents",
                                        JSONObject()
                                            .put("left", leftPt.toDouble())
                                            .put("right", rightPt.toDouble())
                                            .put("firstLine", firstLinePt.toDouble())
                                    )
                                },
                                onClose = { activeSheet = ActiveSheet.NONE },
                            )
                            ActiveSheet.HEADER_FOOTER -> {
                                val hfPageIdx = if (state.headerFooter.editing) {
                                    state.headerFooter.pageIndex.toInt()
                                } else {
                                    state.ruler.pageIndex.toInt().coerceIn(0, (state.pages.size - 1).coerceAtLeast(0))
                                }
                                PageNumberAndHfSheet(
                                    hf = state.headerFooter,
                                    activePageIndex = hfPageIdx,
                                    useCm = rulerUseCm,
                                    onToggleUnit = { toggleRulerUnitPersisted() },
                                    onEditHeader = { runCmd("insert.editHeader", JSONObject().put("page", hfPageIdx)) },
                                    onEditFooter = { runCmd("insert.editFooter", JSONObject().put("page", hfPageIdx)) },
                                    onCloseHeaderFooter = { runCmd("insert.closeHeader") },
                                    onRemoveHeader = { runCmd("insert.removeHeader") },
                                    onRemoveFooter = { runCmd("insert.removeFooter") },
                                    onInsertPageNumber = { position, align, format ->
                                        val params = JSONObject()
                                            .put("position", position)
                                            .put("align", align)
                                        if (format != null) params.put("format", format)
                                        runCmd("insert.pageNumber", params)
                                    },
                                    onInsertDate = {
                                        runCmd("insert.dateTime", JSONObject().put("format", "d/M/yyyy").put("update", true))
                                    },
                                    onSetPageNumberFormat = { format, startAt, continueFromPrev ->
                                        val params = JSONObject()
                                        if (format != null) params.put("format", format)
                                        if (continueFromPrev) {
                                            params.put("continue", true)
                                        } else if (startAt != null) {
                                            params.put("start", startAt)
                                        }
                                        runCmd("layout.pageNumberFormat", params)
                                    },
                                    onToggleDifferentFirst = { on ->
                                        runCmd("layout.differentFirstPage", JSONObject().put("value", on))
                                    },
                                    onToggleDifferentOddEven = { on ->
                                        runCmd("layout.differentOddEven", JSONObject().put("value", on))
                                    },
                                    onToggleHidePageNumberHere = {
                                        runCmd("hf.hidePageNumber", JSONObject().put("page", hfPageIdx))
                                    },
                                    onToggleLinkToPrevious = {
                                        runCmd("layout.linkToPrevious")
                                    },
                                    onToggleShowDocumentText = { on ->
                                        runCmd("hf.showDocumentText", JSONObject().put("value", on))
                                    },
                                    onSetHfPosition = { headerPt, footerPt ->
                                        val params = JSONObject()
                                        if (headerPt != null) params.put("header", headerPt.toDouble())
                                        if (footerPt != null) params.put("footer", footerPt.toDouble())
                                        runCmd("hf.position", params)
                                    },
                                    onClose = { activeSheet = ActiveSheet.NONE },
                                )
                            }
                            ActiveSheet.OBJECT_SIZE -> {
                                val obj = state.selectedObject
                                if (obj != null) {
                                    val pSize = state.pages.getOrNull(obj.page.toInt())
                                    val pW = pSize?.widthPt ?: 595f
                                    val pH = pSize?.heightPt ?: 842f
                                    ObjectSizePickerSheet(
                                        obj = obj,
                                        pageWidthPt = pW,
                                        pageHeightPt = pH,
                                        onScaleRelative = { factor ->
                                            val next = computeScaledObjectBounds(obj, pW, pH, factor)
                                            dispatchSessionOp(forceImeRestart = false) {
                                                session.resizeSelectedObject(
                                                    next.width,
                                                    next.height,
                                                    if (obj.isFloating) next.x else null,
                                                    if (obj.isFloating) next.y else null,
                                                    if (obj.isFloating) obj.page else null,
                                                    true,
                                                )
                                            }
                                        },
                                        onSelectPageWidthFraction = { fraction ->
                                            activeSheet = ActiveSheet.NONE
                                            val next = computePageWidthObjectBounds(obj, pW, pH, fraction)
                                            dispatchSessionOp(forceImeRestart = false) {
                                                session.resizeSelectedObject(
                                                    next.width,
                                                    next.height,
                                                    if (obj.isFloating) next.x else null,
                                                    if (obj.isFloating) next.y else null,
                                                    if (obj.isFloating) obj.page else null,
                                                    true,
                                                )
                                            }
                                        },
                                        onRotate = { dir ->
                                            runCmd("arrange.rotate", JSONObject().put("direction", dir))
                                        },
                                        onSetTransparency = { pct ->
                                            runCmd("picture.transparency", JSONObject().put("percent", pct.toDouble()))
                                        },
                                        onCompressPicture = { ppi, applyAll ->
                                            scope.launch(sessionDispatcher) {
                                                val (_, acked) = drainEditQueueOnWorker()
                                                runCatching {
                                                    val params = JSONObject()
                                                        .put("ppi", ppi)
                                                        .put("deleteCropped", true)
                                                        .put("all", applyAll)
                                                        .toString()
                                                    session.runCommand("picture.compress", params)
                                                }.onSuccess { st ->
                                                    commitStateAtomically(st, ackedImeOps = acked, forceImeRestart = false)
                                                    val scopeText = if (applyAll) "ทุกรูปในเอกสาร" else "รูปที่เลือก"
                                                    snackbarHostState.showSnackbar("บีบอัด$scopeText (${ppi} ppi) เรียบร้อยแล้ว (กดเลิกทำได้)")
                                                }.onFailure { err ->
                                                    snackbarHostState.showSnackbar("บีบอัดรูปไม่สำเร็จ: ${err.message}")
                                                }
                                            }
                                        },
                                        onZOrder = { cmdId ->
                                            runCmd(cmdId)
                                        },
                                        onResetPicture = {
                                            activeSheet = ActiveSheet.NONE
                                            runCmd("picture.reset")
                                        },
                                    )
                                } else {
                                    activeSheet = ActiveSheet.NONE
                                }
                            }
                            ActiveSheet.OBJECT_WRAP -> {
                                val obj = state.selectedObject
                                if (obj != null) {
                                    ObjectWrapPickerSheet(
                                        currentWrap = obj.wrap,
                                        onSelect = { wrapKey ->
                                            activeSheet = ActiveSheet.NONE
                                            runCmd("arrange.wrap", JSONObject().put("wrap", wrapKey))
                                        },
                                    )
                                } else {
                                    activeSheet = ActiveSheet.NONE
                                }
                            }
                            ActiveSheet.NONE -> {}
                        }
                    }
                }
            }
        }
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Save,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
            },
            title = {
                Text(
                    text = "ยังไม่ได้บันทึกการแก้ไข",
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Text(
                    text = "เอกสาร \"$documentTitle\" มีการแก้ไขที่ยังไม่ได้บันทึก ต้องการบันทึกก่อนกลับหน้าหลักหรือไม่?",
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDiscardDialog = false
                        flushThenRun { onSaveAndExit() }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = KhianKrubColors.BandNavy),
                ) {
                    Text("บันทึกและออก", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = {
                        showDiscardDialog = false
                        onBackHome()
                    }) {
                        Text("ไม่บันทึก", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
                    }
                    TextButton(onClick = { showDiscardDialog = false }) {
                        Text("ยกเลิก")
                    }
                }
            },
        )
    }

    if (showGoToPageDialog) {
        GoToPageDialog(
            currentPageOneBased = viewedPageOneBased,
            pageCount = state.pageCount.toInt(),
            onJumpToPage = { targetIdx ->
                showGoToPageDialog = false
                scope.launch {
                    listState.scrollToItem(targetIdx.coerceIn(0, (state.pages.size - 1).coerceAtLeast(0)), 0)
                }
            },
            onDismiss = { showGoToPageDialog = false },
        )
    }

    if (showInfoDialog) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            title = { Text("ข้อมูลเอกสาร") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("ชื่อไฟล์: $documentTitle")
                    Text("จำนวนหน้า: ${state.pageCount} หน้า")
                    Text("จำนวนคำ: $displayedWordCount คำ")
                    Text("ฟอนต์ปัจจุบัน: $effFontName${effFontSize?.let { " (${it.toInt()} pt)" } ?: ""}")
                    Text("จัดย่อหน้า: ${alignThaiLabel(effAlign)}")
                    if (state.isPasswordProtected) {
                        Text(
                            text = "สถานะความปลอดภัย: เข้ารหัสด้วยรหัสผ่าน (รองรับบันทึกเป็น .docx)",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    val appVerLabel = remember(context) {
                        runCatching {
                            val pi = context.packageManager.getPackageInfo(context.packageName, 0)
                            val code = androidx.core.content.pm.PackageInfoCompat.getLongVersionCode(pi)
                            "v${pi.versionName ?: "0.27.1-android.30"} (Build $code)"
                        }.getOrDefault("v0.27.1-android.30")
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                    Text(
                        text = "เขียนครับ สำหรับ Android $appVerLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showInfoDialog = false }) { Text("ปิด") }
            },
        )
    }
}

@Composable
private fun SelectionHandleDot(
    isStartHandle: Boolean,
    xPx: Float,
    yPx: Float,
    lineHeightPx: Float,
    pageIdx: Int,
    allPageCoords: Map<Int, LayoutCoordinates>,
    displayScale: Float,
    onDragStart: () -> Unit,
    onDragToPage: (targetPageIdx: Int, xPt: Float, yPt: Float) -> Unit,
    onDragEnd: () -> Unit,
) {
    var handleCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val currentLineHeightPx by rememberUpdatedState(lineHeightPx)
    val currentPageIdx by rememberUpdatedState(pageIdx)
    val currentDisplayScale by rememberUpdatedState(displayScale)
    val currentOnDragStart by rememberUpdatedState(onDragStart)
    val currentOnDragToPage by rememberUpdatedState(onDragToPage)
    val currentOnDragEnd by rememberUpdatedState(onDragEnd)

    Box(
        modifier = Modifier
            .offset { IntOffset((xPx - 22.dp.toPx()).roundToInt(), (yPx - 6.dp.toPx()).roundToInt()) }
            .size(44.dp)
            .onGloballyPositioned { handleCoords = it }
            .pointerInput(isStartHandle) {
                detectDragGestures(
                    onDragStart = { currentOnDragStart() },
                    onDragEnd = { currentOnDragEnd() },
                    onDragCancel = { currentOnDragEnd() },
                    onDrag = { change, _ ->
                        change.consume()
                        val hc = handleCoords ?: return@detectDragGestures
                        if (!hc.isAttached) return@detectDragGestures
                        val aimInHandle = Offset(change.position.x, change.position.y - currentLineHeightPx * 0.7f)
                        var bestPage = currentPageIdx
                        var bestLocal = Offset.Zero
                        var bestDist = Float.MAX_VALUE
                        var foundPage = false

                        for ((pIdx, pCoords) in allPageCoords) {
                            if (!pCoords.isAttached) continue
                            val local = pCoords.localPositionOf(hc, aimInHandle)
                            val pw = pCoords.size.width.toFloat()
                            val ph = pCoords.size.height.toFloat()
                            val dxOut = when {
                                local.x < 0f -> -local.x
                                local.x > pw -> local.x - pw
                                else -> 0f
                            }
                            val dyOut = when {
                                local.y < 0f -> -local.y
                                local.y > ph -> local.y - ph
                                else -> 0f
                            }
                            val dist = dxOut + dyOut * 2f
                            if (dist < bestDist) {
                                bestDist = dist
                                bestPage = pIdx
                                bestLocal = local
                                foundPage = true
                            }
                        }

                        if (!foundPage) return@detectDragGestures
                        val pc = allPageCoords[bestPage] ?: return@detectDragGestures
                        val scale = currentDisplayScale.coerceAtLeast(0.1f)
                        val xPt = bestLocal.x.coerceIn(0f, pc.size.width.toFloat()) / scale
                        val yPt = bestLocal.y.coerceIn(0f, pc.size.height.toFloat()) / scale
                        currentOnDragToPage(bestPage, xPt, yPt)
                    },
                )
            },
        contentAlignment = Alignment.TopCenter,
    ) {
        Box(
            modifier = Modifier
                .padding(top = 6.dp)
                .size(20.dp)
                .shadow(2.dp, CircleShape)
                .clip(CircleShape)
                .background(KhianKrubColors.CaretBlue)
                .border(2.5.dp, Color.White, CircleShape)
        )
    }
}

@Composable
private fun ReaderBottomBar(
    currentPage: Int,
    pageCount: Int,
    userZoom: Float,
    darkPage: Boolean,
    showRuler: Boolean,
    onExitViewOnly: () -> Unit,
    onOpenGoToPage: () -> Unit,
    onToggleRuler: () -> Unit,
    onToggleFind: () -> Unit,
    onToggleDarkPage: () -> Unit,
    onZoomOut: () -> Unit,
    onZoomReset: () -> Unit,
    onZoomIn: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = KhianKrubColors.BandNavy,
                modifier = Modifier
                    .height(34.dp)
                    .clickable(onClick = onExitViewOnly),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Text("แก้ไข", style = MaterialTheme.typography.labelMedium, color = Color.White)
                }
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier
                    .height(34.dp)
                    .clickable(enabled = pageCount > 1, onClick = onOpenGoToPage),
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "หน้า $currentPage/$pageCount",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            FmtIconBtn(Icons.Default.Straighten, "ไม้บรรทัด", showRuler, onToggleRuler)
            FmtIconBtn(Icons.Default.Search, "ค้นหา", false, onToggleFind)
            FmtIconBtn(Icons.Default.DarkMode, "โหมดมืด", darkPage, onToggleDarkPage)
            FmtIconBtn(Icons.Default.ZoomOut, "ย่อ", false, onZoomOut)
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = Color.Transparent,
                modifier = Modifier
                    .height(32.dp)
                    .clickable(onClick = onZoomReset),
            ) {
                Box(modifier = Modifier.padding(horizontal = 6.dp), contentAlignment = Alignment.Center) {
                    Text("${(userZoom * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall)
                }
            }
            FmtIconBtn(Icons.Default.ZoomIn, "ขยาย", false, onZoomIn)
        }
    }
}

@Composable
private fun SoftKeyboardToggleIconBtn(onToggle: (Boolean) -> Unit) {
    val imeOpen = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    IconButton(onClick = { onToggle(imeOpen) }, modifier = Modifier.size(38.dp)) {
        Icon(
            imageVector = if (imeOpen) Icons.Default.KeyboardHide else Icons.Default.Keyboard,
            contentDescription = if (imeOpen) "ซ่อนคีย์บอร์ดบนจอ" else "แสดงคีย์บอร์ดบนจอ",
            tint = MaterialTheme.colorScheme.primary,
        )
    }
}

@Composable
private fun FormattingBottomBar(
    fontName: String,
    fontSize: Float?,
    bold: Boolean,
    italic: Boolean,
    underline: Boolean,
    strike: Boolean,
    textColorHex: String,
    highlightHex: String?,
    styleId: String,
    styleName: String,
    align: String,
    isBulleted: Boolean,
    isNumbered: Boolean,
    inTable: Boolean,
    tableRows: Int,
    tableCols: Int,
    userZoom: Float,
    externalKeyboardMode: Boolean,
    showRuler: Boolean,
    thaiDigitsTypingMode: Boolean,
    onToggleRuler: () -> Unit,
    onToggleThaiDigitsTyping: () -> Unit,
    onOpenThaiDocTools: () -> Unit,
    onInsertTab: () -> Unit,
    onZoomOut: () -> Unit,
    onZoomReset: () -> Unit,
    onZoomIn: () -> Unit,
    onToggleSoftKeyboard: (isCurrentlyImeOpen: Boolean) -> Unit,
    onToggleExternalKeyboard: () -> Unit,
    onOpenStyleHub: () -> Unit,
    onOpenFontSheet: () -> Unit,
    onOpenSizeSheet: () -> Unit,
    onToggleBold: () -> Unit,
    onToggleItalic: () -> Unit,
    onToggleUnderline: () -> Unit,
    onToggleStrike: () -> Unit,
    onOpenColorSheet: () -> Unit,
    onOpenHighlightSheet: () -> Unit,
    onOpenParagraphHub: () -> Unit,
    onOpenTableHub: () -> Unit,
    onInsertPicture: () -> Unit,
    onPageBreak: () -> Unit,
    onToggleThaiDigits: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        SoftKeyboardToggleIconBtn(onToggle = onToggleSoftKeyboard)

        Surface(
            shape = RoundedCornerShape(8.dp),
            color = if (showRuler) KhianKrubColors.BandNavy else MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .height(36.dp)
                .clickable(onClick = onToggleRuler),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Straighten,
                    contentDescription = "แสดง/ซ่อนไม้บรรทัดและแท็บ",
                    tint = if (showRuler) KhianKrubColors.BandGold else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "ไม้บรรทัด",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (showRuler) FontWeight.Bold else FontWeight.Normal,
                    color = if (showRuler) Color.White else MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(8.dp),
            color = if (externalKeyboardMode) KhianKrubColors.BandNavy else MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .height(36.dp)
                .clickable(onClick = onToggleExternalKeyboard),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.KeyboardHide,
                    contentDescription = null,
                    tint = if (externalKeyboardMode) KhianKrubColors.BandGold else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "คีย์บอร์ดนอก",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (externalKeyboardMode) FontWeight.Bold else FontWeight.Normal,
                    color = if (externalKeyboardMode) Color.White else MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        val isCustomStyle = !styleId.equals("Normal", ignoreCase = true) && styleId.isNotBlank()
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = if (isCustomStyle) KhianKrubColors.BandNavy else MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .height(36.dp)
                .clickable(onClick = onOpenStyleHub),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Style,
                    contentDescription = "สไตล์ ฟอนต์ สี และไฮไลต์",
                    tint = if (isCustomStyle) KhianKrubColors.BandGold else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = thaiStyleLabel(styleId, styleName),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isCustomStyle) FontWeight.Bold else FontWeight.Medium,
                    color = if (isCustomStyle) Color.White else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .height(36.dp)
                .clickable(onClick = onOpenFontSheet),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = fontName,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .height(36.dp)
                .clickable(onClick = onOpenSizeSheet),
        ) {
            Box(
                modifier = Modifier.padding(horizontal = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                val txt = if (fontSize == null) "ขนาด" else if (fontSize % 1f == 0f) "${fontSize.toInt()}" else "$fontSize"
                Text(text = txt, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            }
        }

        FmtIconBtn(Icons.Default.FormatBold, "ตัวหนา", bold, onToggleBold)
        FmtIconBtn(Icons.Default.FormatItalic, "ตัวเอียง", italic, onToggleItalic)
        FmtIconBtn(Icons.Default.FormatUnderlined, "ขีดเส้นใต้", underline, onToggleUnderline)
        FmtIconBtn(Icons.Default.FormatStrikethrough, "ขีดฆ่า", strike, onToggleStrike)
        val parsedTextColor = parseHexColorOrNull(textColorHex)
        ColorIndicatorIconBtn(
            icon = Icons.Default.FormatColorText,
            description = "สีตัวอักษร",
            indicatorColor = parsedTextColor,
            emptyIndicatorColor = MaterialTheme.colorScheme.onSurface,
            active = parsedTextColor != null,
            onClick = onOpenColorSheet,
        )
        val parsedHighlightColor = parseHexColorOrNull(highlightHex)
        ColorIndicatorIconBtn(
            icon = Icons.Default.BorderColor,
            description = "สีไฮไลต์ข้อความ",
            indicatorColor = parsedHighlightColor,
            emptyIndicatorColor = Color(0xFFFFFF00),
            active = parsedHighlightColor != null,
            onClick = onOpenHighlightSheet,
        )

        // Consolidated Paragraph Hub (Bullets, Numbering, Indent/Outdent, Alignment, Line & Para Spacing)
        val paraActive = isBulleted || isNumbered
        val paraIcon = when {
            isBulleted -> Icons.AutoMirrored.Filled.FormatListBulleted
            isNumbered -> Icons.Default.FormatListNumbered
            align == "center" -> Icons.Default.FormatAlignCenter
            align == "right" -> Icons.AutoMirrored.Filled.FormatAlignRight
            align == "justify" || align == "distribute" || align == "thaiDistribute" -> Icons.Default.FormatAlignJustify
            else -> Icons.AutoMirrored.Filled.FormatAlignLeft
        }
        val paraLabel = when {
            isBulleted -> "หัวข้อ"
            isNumbered -> "ลำดับ"
            else -> "ย่อหน้า"
        }
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = when {
                paraActive -> KhianKrubColors.BandNavy
                align == "thaiDistribute" -> KhianKrubColors.BandGold.copy(alpha = 0.22f)
                else -> MaterialTheme.colorScheme.surfaceVariant
            },
            modifier = Modifier
                .height(36.dp)
                .clickable(onClick = onOpenParagraphHub),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = paraIcon,
                    contentDescription = "ย่อหน้า รายการ การเยื้อง และระยะห่าง",
                    tint = if (paraActive) KhianKrubColors.BandGold else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = paraLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (paraActive || align == "thaiDistribute") FontWeight.Bold else FontWeight.Medium,
                    color = if (paraActive) Color.White else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                )
            }
        }

        // Unified Table Tools Hub (Insert grid outside table; full Table Layout & Design inside table)
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = if (inTable) KhianKrubColors.BandNavy else MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .height(36.dp)
                .clickable(onClick = onOpenTableHub),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.TableChart,
                    contentDescription = if (inTable) "เครื่องมือตาราง" else "แทรกตาราง",
                    tint = if (inTable) KhianKrubColors.BandGold else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = if (inTable && tableRows > 0 && tableCols > 0) "ตาราง ${tableRows}×${tableCols}" else "ตาราง",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (inTable) FontWeight.Bold else FontWeight.Medium,
                    color = if (inTable) Color.White else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                )
            }
        }

        FmtIconBtn(Icons.AutoMirrored.Filled.KeyboardTab, "แทรกแท็บ (Tab)", false, onInsertTab)

        // Live Thai digit typing mode (maps keyboard 0-9 -> ๐-๙)
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = if (thaiDigitsTypingMode) KhianKrubColors.BandNavy else MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .height(36.dp)
                .clickable(onClick = onToggleThaiDigitsTyping),
        ) {
            Box(modifier = Modifier.padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
                Text(
                    text = if (thaiDigitsTypingMode) "พิมพ์ ๐–๙" else "๐–๙",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (thaiDigitsTypingMode) KhianKrubColors.BandGold else MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        // Convert selected/document digits between Arabic & Thai
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .height(36.dp)
                .clickable(onClick = onToggleThaiDigits),
        ) {
            Box(modifier = Modifier.padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
                Text("แปลง ๑๒๓", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            }
        }

        // Thai Official Tools Hub (Stamps, Watermarks, Secrecy/Urgency, QR Code, Insert from File)
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .height(36.dp)
                .clickable(onClick = onOpenThaiDocTools),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Approval,
                    contentDescription = "เครื่องมือเอกสารไทย (ตรายาง ลายน้ำ ชั้นความลับ QR)",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
                Text("ตรายาง/QR", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            }
        }

        FmtIconBtn(Icons.Default.Image, "แทรกรูป", false, onInsertPicture)

        Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .height(36.dp)
                .clickable(onClick = onPageBreak),
        ) {
            Box(modifier = Modifier.padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
                Text("ขึ้นหน้าใหม่", style = MaterialTheme.typography.labelMedium)
            }
        }

        FmtIconBtn(Icons.Default.ZoomOut, "ย่อ", false, onZoomOut)
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = Color.Transparent,
            modifier = Modifier
                .height(32.dp)
                .clickable(onClick = onZoomReset),
        ) {
            Box(modifier = Modifier.padding(horizontal = 6.dp), contentAlignment = Alignment.Center) {
                Text("${(userZoom * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall)
            }
        }
        FmtIconBtn(Icons.Default.ZoomIn, "ขยาย", false, onZoomIn)
    }
}

@Composable
private fun FmtIconBtn(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    active: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f) else Color.Transparent,
        modifier = Modifier.size(36.dp),
    ) {
        IconButton(onClick = onClick, modifier = Modifier.fillMaxSize()) {
            Icon(
                imageVector = icon,
                contentDescription = description,
                tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun FindReplaceBar(
    readOnly: Boolean,
    matchStatus: Pair<Int, Int>?,
    onFind: (query: String, forward: Boolean, wholeWord: Boolean, matchCase: Boolean, exceptWords: String) -> Unit,
    onReplaceAll: (query: String, replacement: String, wholeWord: Boolean, matchCase: Boolean, exceptWords: String) -> Unit,
    onClose: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var replaceWith by remember { mutableStateOf("") }
    var wholeWord by remember { mutableStateOf(false) }
    var matchCase by remember { mutableStateOf(false) }
    var showExceptions by remember { mutableStateOf(false) }
    var exceptInput by remember { mutableStateOf("") }

    fun parsedExceptionCount(): Int = exceptInput
        .split(',', '،', '\n')
        .count { it.trim().isNotEmpty() }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("ค้นหาคำ…") },
                    trailingIcon = matchStatus?.let { (idx, cnt) ->
                        {
                            Text(
                                text = if (cnt > 0) "${idx + 1}/$cnt" else "0/0",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (cnt > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(end = 6.dp),
                            )
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = { onFind(query, false, wholeWord, matchCase, exceptInput) }) {
                    Icon(Icons.Default.KeyboardArrowUp, contentDescription = "ก่อนหน้า")
                }
                IconButton(onClick = { onFind(query, true, wholeWord, matchCase, exceptInput) }) {
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = "ถัดไป")
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, contentDescription = "ปิด")
                }
            }

            // Thai-safe Find & Replace options (ICU4X Thai dictionary word boundaries + exclusions)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (wholeWord) KhianKrubColors.BandNavy else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.clickable { wholeWord = !wholeWord },
                ) {
                    Text(
                        text = if (wholeWord) "✓ เฉพาะทั้งคำไทย" else "เฉพาะทั้งคำไทย",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (wholeWord) FontWeight.Bold else FontWeight.Medium,
                        color = if (wholeWord) Color.White else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (matchCase) KhianKrubColors.BandNavy else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.clickable { matchCase = !matchCase },
                ) {
                    Text(
                        text = if (matchCase) "✓ ตรงตัวพิมพ์ Aa" else "ตรงตัวพิมพ์ Aa",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (matchCase) FontWeight.Bold else FontWeight.Medium,
                        color = if (matchCase) Color.White else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (showExceptions || exceptInput.isNotBlank()) KhianKrubColors.BandNavy else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.clickable { showExceptions = !showExceptions },
                ) {
                    Text(
                        text = if (exceptInput.isNotBlank()) "คำยกเว้น (${parsedExceptionCount()})" else "คำยกเว้น…",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (showExceptions || exceptInput.isNotBlank()) FontWeight.Bold else FontWeight.Medium,
                        color = if (showExceptions || exceptInput.isNotBlank()) Color.White else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }

            if (showExceptions) {
                OutlinedTextField(
                    value = exceptInput,
                    onValueChange = { exceptInput = it },
                    placeholder = { Text("คำที่ข้ามไม่แทนที่ เช่น การค้า, สินค้า (คั่นด้วยจุลภาค)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (!readOnly) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = replaceWith,
                        onValueChange = { replaceWith = it },
                        placeholder = { Text("แทนที่ด้วย…") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = {
                        if (query.isNotEmpty()) {
                            onReplaceAll(query, replaceWith, wholeWord, matchCase, exceptInput)
                        }
                    }) {
                        Text("แทนที่ทั้งหมด")
                    }
                }
            }
        }
    }
}

@Composable
private fun FontPickerSheet(
    currentFont: String,
    catalog: List<FontCatalogEntry>,
    onSelect: (String) -> Unit,
    onImportFont: () -> Unit,
    onClose: () -> Unit,
) {
    var filter by remember { mutableStateOf("") }
    val filtered = remember(catalog, filter) {
        if (filter.isBlank()) catalog
        else catalog.filter { it.family.contains(filter, ignoreCase = true) || it.description.contains(filter, ignoreCase = true) }
    }
    val accent = MaterialTheme.colorScheme.primary

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("เลือกฟอนต์", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onImportFont) {
                    Icon(Icons.Default.FontDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("เพิ่มฟอนต์…")
                }
                IconButton(onClick = onClose, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "ปิด", modifier = Modifier.size(18.dp))
                }
            }
        }
        OutlinedTextField(
            value = filter,
            onValueChange = { filter = it },
            placeholder = { Text("ค้นหาชื่อฟอนต์…") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(6.dp))
        LazyColumn(modifier = Modifier.heightIn(max = 260.dp)) {
            items(filtered, key = { it.family }) { entry ->
                val selected = entry.family.equals(currentFont, ignoreCase = true)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) accent.copy(alpha = 0.14f) else Color.Transparent)
                        .clickable { onSelect(entry.family) }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = entry.family,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 16.sp,
                        )
                        Text(
                            text = entry.description,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (selected) {
                        Text("✓", color = accent, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun FontSizePickerSheet(currentSize: Float, onSelect: (Float) -> Unit) {
    val sizes = listOf(8f, 9f, 10f, 11f, 12f, 14f, 16f, 18f, 20f, 22f, 24f, 28f, 36f, 48f, 72f)
    val accent = MaterialTheme.colorScheme.primary
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
        Text("ขนาดตัวอักษร (pt)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        LazyColumn(modifier = Modifier.heightIn(max = 250.dp)) {
            items(sizes) { sz ->
                val selected = abs(sz - currentSize) < 0.25f
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) accent.copy(alpha = 0.14f) else Color.Transparent)
                        .clickable { onSelect(sz) }
                        .padding(vertical = 10.dp, horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("${sz.toInt()} pt", fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                    if (selected) Text("✓", color = accent, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private fun alignThaiLabel(align: String): String = when (align) {
    "center" -> "กึ่งกลาง"
    "right" -> "ชิดขวา"
    "justify" -> "ชิดขอบ"
    "distribute" -> "กระจาย"
    "thaiDistribute" -> "กระจายแบบไทย"
    else -> "ชิดซ้าย"
}

private enum class ObjectHandle(val isCorner: Boolean) {
    TOP_LEFT(true),
    TOP_RIGHT(true),
    BOTTOM_LEFT(true),
    BOTTOM_RIGHT(true),
    TOP(false),
    BOTTOM(false),
    LEFT(false),
    RIGHT(false),
    MOVE(false),
}

private data class ObjectLiveRect(
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
)

private fun formatPtCm(pt: Float): String =
    String.format(Locale.US, "%.1f", (pt * 2.54f / 72f).coerceAtLeast(0f))

private fun computeScaledObjectBounds(
    obj: SelectedObjectInfo,
    pageWidthPt: Float,
    pageHeightPt: Float,
    scaleFactor: Float,
): ObjectLiveRect {
    val startW = obj.width.coerceAtLeast(12f)
    val startH = obj.height.coerceAtLeast(12f)
    val minSide = 24f
    val maxW = (pageWidthPt - 24f).coerceAtLeast(minSide)
    val maxH = (pageHeightPt - 24f).coerceAtLeast(minSide)
    val minScale = max(minSide / startW, minSide / startH)
    val maxScale = minOf(maxW / startW, maxH / startH).coerceAtLeast(minScale)
    val clamped = scaleFactor.coerceIn(minScale, maxScale)
    val newW = startW * clamped
    val newH = startH * clamped
    val newX = obj.x.coerceIn(0f, (pageWidthPt - newW).coerceAtLeast(0f))
    val newY = obj.y.coerceIn(0f, (pageHeightPt - newH).coerceAtLeast(0f))
    return ObjectLiveRect(newX, newY, newW, newH)
}

private fun computePageWidthObjectBounds(
    obj: SelectedObjectInfo,
    pageWidthPt: Float,
    pageHeightPt: Float,
    pageWidthFraction: Float,
): ObjectLiveRect {
    val startW = obj.width.coerceAtLeast(12f)
    val startH = obj.height.coerceAtLeast(12f)
    val aspect = (startW / startH).coerceIn(0.05f, 20f)
    val usableW = (pageWidthPt - 144f).coerceAtLeast(pageWidthPt * 0.72f)
    var newW = (usableW * pageWidthFraction).coerceIn(24f, (pageWidthPt - 24f).coerceAtLeast(24f))
    var newH = newW / aspect
    val maxH = (pageHeightPt - 96f).coerceAtLeast(36f)
    if (newH > maxH) {
        newH = maxH
        newW = (newH * aspect).coerceIn(24f, (pageWidthPt - 24f).coerceAtLeast(24f))
    }
    val newX = obj.x.coerceIn(0f, (pageWidthPt - newW).coerceAtLeast(0f))
    val newY = obj.y.coerceIn(0f, (pageHeightPt - newH).coerceAtLeast(0f))
    return ObjectLiveRect(newX, newY, newW, newH)
}

private fun computeResizedObjectRect(
    start: ObjectLiveRect,
    handle: ObjectHandle,
    dxPt: Float,
    dyPt: Float,
    pageWidthPt: Float,
    pageHeightPt: Float,
    isFloating: Boolean,
): ObjectLiveRect {
    val startW = start.width.coerceAtLeast(12f)
    val startH = start.height.coerceAtLeast(12f)
    val minSide = 24f
    val maxW = (pageWidthPt - 16f).coerceAtLeast(minSide)
    val maxH = (pageHeightPt - 16f).coerceAtLeast(minSide)

    if (handle == ObjectHandle.MOVE) {
        val nx = (start.x + dxPt).coerceIn(0f, (pageWidthPt - startW).coerceAtLeast(0f))
        val ny = (start.y + dyPt).coerceIn(0f, (pageHeightPt - startH).coerceAtLeast(0f))
        return ObjectLiveRect(nx, ny, startW, startH)
    }

    if (handle.isCorner) {
        val signX = if (handle == ObjectHandle.TOP_RIGHT || handle == ObjectHandle.BOTTOM_RIGHT) 1f else -1f
        val signY = if (handle == ObjectHandle.BOTTOM_LEFT || handle == ObjectHandle.BOTTOM_RIGHT) 1f else -1f
        val scaleX = (startW + signX * dxPt) / startW
        val scaleY = (startH + signY * dyPt) / startH
        val rawScale = if (abs(scaleX - 1f) >= abs(scaleY - 1f)) scaleX else scaleY
        val minScale = max(minSide / startW, minSide / startH)
        val maxScale = minOf(maxW / startW, maxH / startH).coerceAtLeast(minScale)
        val clamped = rawScale.coerceIn(minScale, maxScale)
        val newW = startW * clamped
        val newH = startH * clamped
        var newX = if (signX < 0f) start.x + startW - newW else start.x
        var newY = if (signY < 0f) start.y + startH - newH else start.y
        if (isFloating) {
            newX = newX.coerceIn(0f, (pageWidthPt - newW).coerceAtLeast(0f))
            newY = newY.coerceIn(0f, (pageHeightPt - newH).coerceAtLeast(0f))
        }
        return ObjectLiveRect(newX, newY, newW, newH)
    }

    var newX = start.x
    var newY = start.y
    var newW = startW
    var newH = startH
    when (handle) {
        ObjectHandle.RIGHT -> {
            newW = (startW + dxPt).coerceIn(minSide, maxW)
        }
        ObjectHandle.LEFT -> {
            newW = (startW - dxPt).coerceIn(minSide, maxW)
            newX = start.x + startW - newW
        }
        ObjectHandle.BOTTOM -> {
            newH = (startH + dyPt).coerceIn(minSide, maxH)
        }
        ObjectHandle.TOP -> {
            newH = (startH - dyPt).coerceIn(minSide, maxH)
            newY = start.y + startH - newH
        }
        else -> {}
    }
    if (isFloating) {
        newX = newX.coerceIn(0f, (pageWidthPt - newW).coerceAtLeast(0f))
        newY = newY.coerceIn(0f, (pageHeightPt - newH).coerceAtLeast(0f))
    }
    return ObjectLiveRect(newX, newY, newW, newH)
}

@Composable
private fun SelectedObjectOverlay(
    obj: SelectedObjectInfo,
    stateRev: Long,
    pageWidthPt: Float,
    pageHeightPt: Float,
    displayScale: Float,
    darkPage: Boolean,
    pageCoordsProvider: () -> LayoutCoordinates?,
    onCommitBounds: (widthPt: Float, heightPt: Float, xPt: Float?, yPt: Float?, lockAspect: Boolean) -> Unit,
) {
    val density = LocalDensity.current
    var dragRect by remember(obj.page) { mutableStateOf<ObjectLiveRect?>(null) }
    var dragHandle by remember(obj.page) { mutableStateOf<ObjectHandle?>(null) }
    var dragStartRect by remember(obj.page) { mutableStateOf<ObjectLiveRect?>(null) }
    var pendingCommitRev by remember(obj.page) { mutableStateOf<Long?>(null) }

    LaunchedEffect(stateRev, obj.x, obj.y, obj.width, obj.height) {
        val pending = pendingCommitRev
        if (pending != null && stateRev != pending) {
            dragRect = null
            dragHandle = null
            dragStartRect = null
            pendingCommitRev = null
        }
    }

    LaunchedEffect(pendingCommitRev) {
        if (pendingCommitRev != null) {
            delay(650L)
            dragRect = null
            dragHandle = null
            dragStartRect = null
            pendingCommitRev = null
        }
    }

    val baseRect = ObjectLiveRect(
        x = obj.x,
        y = obj.y,
        width = obj.width.coerceAtLeast(12f),
        height = obj.height.coerceAtLeast(12f),
    )
    val activeRect = dragRect ?: baseRect
    val pageWpx = pageWidthPt * displayScale
    val pageHpx = pageHeightPt * displayScale
    val leftPx = activeRect.x * displayScale
    val topPx = activeRect.y * displayScale
    val widthPx = activeRect.width * displayScale
    val heightPx = activeRect.height * displayScale
    val frameColor = if (darkPage) Color(0xFF60A5FA) else KhianKrubColors.CaretBlue

    // 1. Interior move zone (ONLY for floating objects so inline images never block scrolling)
    if (obj.isFloating) {
        var interiorCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
        val curActiveRect by rememberUpdatedState(activeRect)
        val curScale by rememberUpdatedState(displayScale)
        val curPageW by rememberUpdatedState(pageWidthPt)
        val curPageH by rememberUpdatedState(pageHeightPt)
        val curPageCoordsProvider by rememberUpdatedState(pageCoordsProvider)
        val curStateRev by rememberUpdatedState(stateRev)
        val curOnCommit by rememberUpdatedState(onCommitBounds)

        Box(
            modifier = Modifier
                .offset { IntOffset(leftPx.roundToInt(), topPx.roundToInt()) }
                .size(
                    width = with(density) { widthPx.coerceAtLeast(24f).toDp() },
                    height = with(density) { heightPx.coerceAtLeast(24f).toDp() },
                )
                .onGloballyPositioned { interiorCoords = it }
                .pointerInput(obj.page, obj.isFloating) {
                    val slopPx = viewConfiguration.touchSlop
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        if (currentEvent.buttons.isSecondaryPressed) return@awaitEachGesture
                        val pCoords = curPageCoordsProvider() ?: return@awaitEachGesture
                        val iCoords = interiorCoords ?: return@awaitEachGesture
                        if (!pCoords.isAttached || !iCoords.isAttached) return@awaitEachGesture
                        down.consume()

                        val startPagePx = pCoords.localPositionOf(iCoords, down.position)
                        val startRect = curActiveRect
                        var moved = false
                        var latestRect = startRect

                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (event.changes.count { it.pressed } >= 2 || change.isConsumed) {
                                if (moved) {
                                    dragRect = null
                                    dragHandle = null
                                    dragStartRect = null
                                }
                                break
                            }
                            if (!change.pressed) {
                                if (moved) {
                                    pendingCommitRev = curStateRev
                                    dragRect = latestRect
                                    curOnCommit(latestRect.width, latestRect.height, latestRect.x, latestRect.y, true)
                                }
                                break
                            }
                            change.consume()
                            val liveP = curPageCoordsProvider()
                            val liveI = interiorCoords
                            if (liveP == null || liveI == null || !liveP.isAttached || !liveI.isAttached) continue
                            val curPagePx = liveP.localPositionOf(liveI, change.position)
                            val deltaPx = curPagePx - startPagePx
                            if (!moved && deltaPx.getDistance() >= slopPx) {
                                moved = true
                                dragHandle = ObjectHandle.MOVE
                                dragStartRect = startRect
                                pendingCommitRev = null
                            }
                            if (moved) {
                                val scale = curScale.coerceAtLeast(0.1f)
                                latestRect = computeResizedObjectRect(
                                    start = startRect,
                                    handle = ObjectHandle.MOVE,
                                    dxPt = deltaPx.x / scale,
                                    dyPt = deltaPx.y / scale,
                                    pageWidthPt = curPageW,
                                    pageHeightPt = curPageH,
                                    isFloating = true,
                                )
                                dragRect = latestRect
                            }
                        }
                    }
                },
        )
    }

    // 2. Crisp selection border & live drag preview canvas (never steals touches)
    Canvas(modifier = Modifier.fillMaxSize()) {
        val isDragging = dragRect != null && pendingCommitRev == null
        val ghost = dragStartRect
        if (isDragging && ghost != null) {
            drawRect(
                color = frameColor.copy(alpha = 0.28f),
                topLeft = Offset(ghost.x * displayScale, ghost.y * displayScale),
                size = Size(ghost.width * displayScale, ghost.height * displayScale),
                style = Stroke(width = 1.dp.toPx()),
            )
            drawRect(
                color = frameColor.copy(alpha = 0.12f),
                topLeft = Offset(leftPx, topPx),
                size = Size(widthPx, heightPx),
            )
        }
        drawRect(
            color = frameColor,
            topLeft = Offset(leftPx, topPx),
            size = Size(widthPx, heightPx),
            style = Stroke(
                width = 2.dp.toPx(),
                pathEffect = if (isDragging) {
                    PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 4.dp.toPx()), 0f)
                } else {
                    null
                },
            ),
        )
    }

    // 3. Live dimension badge while dragging
    if (dragRect != null && pendingCommitRev == null) {
        val refW = (dragStartRect?.width ?: baseRect.width).coerceAtLeast(1f)
        val pct = ((activeRect.width / refW) * 100f).roundToInt().coerceAtLeast(1)
        val badgeText = if (dragHandle == ObjectHandle.MOVE) {
            "ตำแหน่ง ${formatPtCm(activeRect.x)}, ${formatPtCm(activeRect.y)} ซม."
        } else {
            "${formatPtCm(activeRect.width)} × ${formatPtCm(activeRect.height)} ซม. · $pct%"
        }
        val badgeYpx = with(density) {
            val above = topPx - 36.dp.toPx()
            if (above >= 4.dp.toPx()) above else (topPx + 8.dp.toPx()).coerceAtMost((pageHpx - 32.dp.toPx()).coerceAtLeast(0f))
        }
        val badgeXpx = with(density) {
            (leftPx + widthPx / 2f - 78.dp.toPx()).coerceIn(6.dp.toPx(), (pageWpx - 162.dp.toPx()).coerceAtLeast(6.dp.toPx()))
        }
        Surface(
            color = KhianKrubColors.BandNavyDark.copy(alpha = 0.92f),
            shape = RoundedCornerShape(14.dp),
            shadowElevation = 4.dp,
            modifier = Modifier.offset { IntOffset(badgeXpx.roundToInt(), badgeYpx.roundToInt()) },
        ) {
            Text(
                text = badgeText,
                color = Color.White,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            )
        }
    }

    // 4. Draggable resize handles (4 proportional corners + 4 edge midpoints when side >= 84dp)
    if (obj.canResize) {
        val edgeThresholdPx = with(density) { 84.dp.toPx() }
        val handleSpecs = buildList {
            add(Triple(ObjectHandle.TOP_LEFT, leftPx, topPx))
            add(Triple(ObjectHandle.TOP_RIGHT, leftPx + widthPx, topPx))
            add(Triple(ObjectHandle.BOTTOM_LEFT, leftPx, topPx + heightPx))
            add(Triple(ObjectHandle.BOTTOM_RIGHT, leftPx + widthPx, topPx + heightPx))
            if (widthPx >= edgeThresholdPx) {
                add(Triple(ObjectHandle.TOP, leftPx + widthPx / 2f, topPx))
                add(Triple(ObjectHandle.BOTTOM, leftPx + widthPx / 2f, topPx + heightPx))
            }
            if (heightPx >= edgeThresholdPx) {
                add(Triple(ObjectHandle.LEFT, leftPx, topPx + heightPx / 2f))
                add(Triple(ObjectHandle.RIGHT, leftPx + widthPx, topPx + heightPx / 2f))
            }
        }

        for ((handle, hxRaw, hyRaw) in handleSpecs) {
            val hx = hxRaw.coerceIn(0f, pageWpx)
            val hy = hyRaw.coerceIn(0f, pageHpx)
            ObjectResizeHandle(
                handle = handle,
                centerXPx = hx,
                centerYPx = hy,
                frameColor = frameColor,
                baseRect = activeRect,
                pageWidthPt = pageWidthPt,
                pageHeightPt = pageHeightPt,
                displayScale = displayScale,
                isFloating = obj.isFloating,
                pageCoordsProvider = pageCoordsProvider,
                onDragStart = { h, startR ->
                    pendingCommitRev = null
                    dragHandle = h
                    dragStartRect = startR
                    dragRect = startR
                },
                onDragUpdate = { nextR ->
                    dragRect = nextR
                },
                onDragCommit = { finalR, lockAspect ->
                    pendingCommitRev = stateRev
                    dragRect = finalR
                    onCommitBounds(
                        finalR.width,
                        finalR.height,
                        if (obj.isFloating) finalR.x else null,
                        if (obj.isFloating) finalR.y else null,
                        lockAspect,
                    )
                },
                onDragCancel = {
                    pendingCommitRev = null
                    dragRect = null
                    dragHandle = null
                    dragStartRect = null
                },
            )
        }
    }
}

@Composable
private fun ObjectResizeHandle(
    handle: ObjectHandle,
    centerXPx: Float,
    centerYPx: Float,
    frameColor: Color,
    baseRect: ObjectLiveRect,
    pageWidthPt: Float,
    pageHeightPt: Float,
    displayScale: Float,
    isFloating: Boolean,
    pageCoordsProvider: () -> LayoutCoordinates?,
    onDragStart: (ObjectHandle, ObjectLiveRect) -> Unit,
    onDragUpdate: (ObjectLiveRect) -> Unit,
    onDragCommit: (ObjectLiveRect, Boolean) -> Unit,
    onDragCancel: () -> Unit,
) {
    var handleCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val curBaseRect by rememberUpdatedState(baseRect)
    val curPageW by rememberUpdatedState(pageWidthPt)
    val curPageH by rememberUpdatedState(pageHeightPt)
    val curScale by rememberUpdatedState(displayScale)
    val curIsFloating by rememberUpdatedState(isFloating)
    val curPageCoordsProvider by rememberUpdatedState(pageCoordsProvider)
    val curOnStart by rememberUpdatedState(onDragStart)
    val curOnUpdate by rememberUpdatedState(onDragUpdate)
    val curOnCommit by rememberUpdatedState(onDragCommit)
    val curOnCancel by rememberUpdatedState(onDragCancel)

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .offset { IntOffset((centerXPx - 22.dp.toPx()).roundToInt(), (centerYPx - 22.dp.toPx()).roundToInt()) }
            .size(44.dp)
            .onGloballyPositioned { handleCoords = it }
            .pointerInput(handle) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val pCoords = curPageCoordsProvider() ?: return@awaitEachGesture
                    val hCoords = handleCoords ?: return@awaitEachGesture
                    if (!pCoords.isAttached || !hCoords.isAttached) return@awaitEachGesture
                    down.consume()

                    val startPagePx = pCoords.localPositionOf(hCoords, down.position)
                    val startRect = curBaseRect
                    var moved = false
                    var latestRect = startRect

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (event.changes.count { it.pressed } >= 2 || change.isConsumed) {
                            if (moved) curOnCancel()
                            break
                        }
                        if (!change.pressed) {
                            if (moved) {
                                curOnCommit(latestRect, handle.isCorner)
                            } else {
                                curOnCancel()
                            }
                            break
                        }
                        change.consume()
                        val liveP = curPageCoordsProvider()
                        val liveH = handleCoords
                        if (liveP == null || liveH == null || !liveP.isAttached || !liveH.isAttached) continue
                        val curPagePx = liveP.localPositionOf(liveH, change.position)
                        val deltaPx = curPagePx - startPagePx
                        if (!moved && deltaPx.getDistance() >= 2f) {
                            moved = true
                            curOnStart(handle, startRect)
                        }
                        if (moved) {
                            val scale = curScale.coerceAtLeast(0.1f)
                            latestRect = computeResizedObjectRect(
                                start = startRect,
                                handle = handle,
                                dxPt = deltaPx.x / scale,
                                dyPt = deltaPx.y / scale,
                                pageWidthPt = curPageW,
                                pageHeightPt = curPageH,
                                isFloating = curIsFloating,
                            )
                            curOnUpdate(latestRect)
                        }
                    }
                }
            },
    ) {
        when {
            handle.isCorner -> {
                Box(
                    modifier = Modifier
                        .size(15.dp)
                        .shadow(3.dp, CircleShape)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(2.5.dp, frameColor, CircleShape),
                )
            }
            handle == ObjectHandle.TOP || handle == ObjectHandle.BOTTOM -> {
                Box(
                    modifier = Modifier
                        .size(width = 22.dp, height = 8.dp)
                        .shadow(2.dp, RoundedCornerShape(4.dp))
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.White)
                        .border(2.dp, frameColor, RoundedCornerShape(4.dp)),
                )
            }
            else -> {
                Box(
                    modifier = Modifier
                        .size(width = 8.dp, height = 22.dp)
                        .shadow(2.dp, RoundedCornerShape(4.dp))
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.White)
                        .border(2.dp, frameColor, RoundedCornerShape(4.dp)),
                )
            }
        }
    }
}

@Composable
private fun ObjectSizePickerSheet(
    obj: SelectedObjectInfo,
    pageWidthPt: Float,
    pageHeightPt: Float,
    onScaleRelative: (Float) -> Unit,
    onSelectPageWidthFraction: (Float) -> Unit,
    onRotate: (String) -> Unit,
    onSetTransparency: (Float) -> Unit,
    onCompressPicture: (ppi: Int, applyAll: Boolean) -> Unit,
    onZOrder: (cmdId: String) -> Unit,
    onResetPicture: () -> Unit,
) {
    val accent = MaterialTheme.colorScheme.primary
    var transparencyPct by remember(obj) { mutableFloatStateOf(0f) }
    val usableW = (pageWidthPt - 144f).coerceAtLeast(pageWidthPt * 0.72f)
    val widthPresets = listOf(
        0.25f to "เล็ก (25% ของหน้า)",
        0.50f to "กลาง (50% ของหน้า)",
        0.75f to "ใหญ่ (75% ของหน้า)",
        1.00f to "พอดีความกว้างกรอบหน้า (100%)",
    )
    Column(
        modifier = Modifier
            .heightIn(max = 520.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Text("ปรับขนาดและแต่งรูปภาพ", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text(
            text = "ขนาดปัจจุบัน: ${formatPtCm(obj.width)} × ${formatPtCm(obj.height)} ซม. (${obj.width.roundToInt()} × ${obj.height.roundToInt()} pt)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(
                0.80f to "-20%",
                0.90f to "-10%",
                1.10f to "+10%",
                1.20f to "+20%",
            ).forEach { (factor, label) ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = accent.copy(alpha = 0.12f),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onScaleRelative(factor) },
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(vertical = 10.dp),
                    ) {
                        Text(label, color = accent, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Text("ขนาดเทียบกับหน้ากระดาษ (คงสัดส่วน)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(4.dp))
        for ((fraction, label) in widthPresets) {
            val targetW = usableW * fraction
            val approxMatch = abs(obj.width - targetW) < 10f
            val preview = computePageWidthObjectBounds(obj, pageWidthPt, pageHeightPt, fraction)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (approxMatch) accent.copy(alpha = 0.14f) else Color.Transparent)
                    .clickable { onSelectPageWidthFraction(fraction) }
                    .padding(vertical = 10.dp, horizontal = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(label, fontWeight = if (approxMatch) FontWeight.Bold else FontWeight.Normal)
                Text(
                    "${formatPtCm(preview.width)} × ${formatPtCm(preview.height)} ซม.",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (approxMatch) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        HorizontalDivider()
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(
                "left" to "หมุนซ้าย 90°",
                "right" to "หมุนขวา 90°",
                "flipHorizontal" to "พลิกแนวนอน",
            ).forEach { (dir, label) ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onRotate(dir) },
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(vertical = 9.dp, horizontal = 4.dp),
                    ) {
                        Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                }
            }
        }

        if (obj.isFloating) {
            Spacer(Modifier.height(10.dp))
            Text("จัดลำดับชั้นวัตถุ (Z-Order)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                listOf(
                    "arrange.bringToFront" to "หน้าสุด",
                    "arrange.bringForward" to "ขึ้น 1 ชั้น",
                    "arrange.sendBackward" to "ลง 1 ชั้น",
                    "arrange.sendToBack" to "หลังสุด",
                ).forEach { (cmdId, label) ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onZOrder(cmdId) },
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                        ) {
                            Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        }
                    }
                }
            }
        }

        if (obj.isPicture) {
            Spacer(Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(Modifier.height(10.dp))

            // Picture Transparency
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("ความโปร่งใสของรูป (Transparency)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                Text("${transparencyPct.roundToInt()}%", style = MaterialTheme.typography.labelMedium, color = accent, fontWeight = FontWeight.Bold)
            }
            Slider(
                value = transparencyPct,
                onValueChange = { transparencyPct = it },
                onValueChangeFinished = { onSetTransparency(transparencyPct) },
                valueRange = 0f..90f,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                listOf(0f to "ทึบ 0%", 25f to "จาง 25%", 50f to "จาง 50%", 75f to "จาง 75%").forEach { (pct, label) ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (abs(transparencyPct - pct) < 4f) KhianKrubColors.BandNavy else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                transparencyPct = pct
                                onSetTransparency(pct)
                            },
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 7.dp)) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (abs(transparencyPct - pct) < 4f) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Compress Picture (reduce DOCX file size)
            Text("บีบอัดรูปภาพเพื่อลดขนาดไฟล์ (.docx)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                listOf(
                    330 to "330 ppi\nพิมพ์คม",
                    220 to "220 ppi\nมาตรฐาน",
                    150 to "150 ppi\nแชร์/เว็บ",
                    96 to "96 ppi\nประหยัดสุด",
                ).forEach { (ppi, label) ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onCompressPicture(ppi, false) },
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp)) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = { onCompressPicture(150, true) }) {
                    Text("บีบอัดทุกรูปในเอกสาร (150 ppi)")
                }
                TextButton(onClick = onResetPicture) {
                    Text("คืนค่ารูปเดิม")
                }
            }
        }
    }
}

@Composable
private fun ObjectWrapPickerSheet(
    currentWrap: String,
    onSelect: (String) -> Unit,
) {
    val accent = MaterialTheme.colorScheme.primary
    val options = listOf(
        Triple("inline", "อยู่ในบรรทัดเดียวกับข้อความ (Inline)", "รูปเลื่อนไปพร้อมข้อความ เหมาะกับรายงานและเอกสารวิชาการ"),
        Triple("square", "ตัดข้อความแบบสี่เหลี่ยม (Square)", "ข้อความไหลรอบกรอบรูป · ลากกลางรูปเพื่อย้ายอิสระได้"),
        Triple("tight", "ตัดข้อความแบบชิดรูป (Tight)", "ข้อความไหลชิดขอบรูป · ลากกลางรูปเพื่อย้ายอิสระได้"),
        Triple("topAndBottom", "ข้อความอยู่บนและล่าง (Top & Bottom)", "เว้นบรรทัดบน-ล่างรูป · ลากกลางรูปเพื่อย้ายอิสระได้"),
        Triple("behindText", "อยู่หลังข้อความ (Behind Text)", "วางรูปเป็นพื้นหลัง · ลากกลางรูปเพื่อย้ายอิสระได้"),
        Triple("inFrontOfText", "อยู่หน้าข้อความ (In Front of Text)", "วางรูปลอยทับข้อความ · ลากกลางรูปเพื่อย้ายอิสระได้"),
    )
    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Text("การจัดวางรูปกับข้อความ", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        for ((key, title, desc) in options) {
            val selected = currentWrap == key
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selected) accent.copy(alpha = 0.14f) else Color.Transparent)
                    .clickable { onSelect(key) }
                    .padding(vertical = 9.dp, horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
                    Text(
                        desc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (selected) {
                    Spacer(Modifier.width(8.dp))
                    Text("✓", color = accent, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private fun mapPointerAcrossPages(
    sourceCoords: LayoutCoordinates?,
    localPos: Offset,
    fallbackPageIdx: Int,
    allPageCoords: Map<Int, LayoutCoordinates>,
    displayScale: Float,
): Triple<Int, Float, Float> {
    val scale = displayScale.coerceAtLeast(0.1f)
    if (sourceCoords == null || !sourceCoords.isAttached || allPageCoords.isEmpty()) {
        return Triple(fallbackPageIdx, (localPos.x / scale).coerceAtLeast(0f), (localPos.y / scale).coerceAtLeast(0f))
    }

    var bestPage = fallbackPageIdx
    var bestLocal = localPos
    var bestDist = Float.MAX_VALUE
    var found = false

    for ((pIdx, pCoords) in allPageCoords) {
        if (!pCoords.isAttached) continue
        val local = pCoords.localPositionOf(sourceCoords, localPos)
        val pw = pCoords.size.width.toFloat()
        val ph = pCoords.size.height.toFloat()
        val dxOut = when {
            local.x < 0f -> -local.x
            local.x > pw -> local.x - pw
            else -> 0f
        }
        val dyOut = when {
            local.y < 0f -> -local.y
            local.y > ph -> local.y - ph
            else -> 0f
        }
        val dist = dxOut + dyOut * 2f
        if (dist < bestDist) {
            bestDist = dist
            bestPage = pIdx
            bestLocal = Offset(
                local.x.coerceIn(0f, pw.coerceAtLeast(1f)),
                local.y.coerceIn(0f, ph.coerceAtLeast(1f)),
            )
            found = true
        }
    }

    return if (found) {
        Triple(bestPage, bestLocal.x / scale, bestLocal.y / scale)
    } else {
        Triple(fallbackPageIdx, (localPos.x / scale).coerceAtLeast(0f), (localPos.y / scale).coerceAtLeast(0f))
    }
}

@Composable
private fun MouseContextMenuOverlay(
    anchorPx: Offset,
    viewportWidthPx: Float,
    viewportHeightPx: Float,
    isViewOnly: Boolean,
    hasSelection: Boolean,
    selectedObject: SelectedObjectInfo?,
    pasteWillInsertObject: Boolean,
    hasSystemTextToPaste: Boolean,
    canUndo: Boolean,
    canRedo: Boolean,
    onDismiss: () -> Unit,
    onCut: () -> Unit,
    onCopy: () -> Unit,
    onPaste: () -> Unit,
    onPastePlainText: () -> Unit,
    onInsertPicture: () -> Unit,
    onSelectAll: () -> Unit,
    onDelete: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onObjectSize: () -> Unit,
    onObjectWrap: () -> Unit,
    onObjectRotate: () -> Unit,
) {
    val density = LocalDensity.current
    var menuSize by remember { mutableStateOf(IntSize.Zero) }
    val fallbackWpx = with(density) { 224.dp.toPx() }
    val fallbackHpx = with(density) { 220.dp.toPx() }
    val padPx = with(density) { 8.dp.toPx() }
    val fingerClearancePx = with(density) { 14.dp.toPx() }
    val menuW = if (menuSize.width > 0) menuSize.width.toFloat() else fallbackWpx
    val menuH = if (menuSize.height > 0) menuSize.height.toFloat() else fallbackHpx

    val posX = (anchorPx.x - menuW * 0.25f).coerceIn(padPx, (viewportWidthPx - menuW - padPx).coerceAtLeast(padPx))
    // Prefer showing slightly above the cursor/finger (especially when keyboard is open below);
    // fall back to below the anchor if near the top of the viewport.
    val posY = when {
        anchorPx.y - menuH - fingerClearancePx >= padPx -> anchorPx.y - menuH - fingerClearancePx
        anchorPx.y + menuH + padPx <= viewportHeightPx -> (anchorPx.y + padPx).coerceAtLeast(padPx)
        else -> (viewportHeightPx - menuH - padPx).coerceAtLeast(padPx)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Full-viewport backdrop dismisses menu cleanly on outside left-click, right-click, or touch
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val ev = awaitPointerEvent(PointerEventPass.Main)
                            if (ev.type == PointerEventType.Press) {
                                ev.changes.forEach { it.consume() }
                                onDismiss()
                            }
                        }
                    }
                },
        )

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            shadowElevation = 10.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
            modifier = Modifier
                .offset { IntOffset(posX.roundToInt(), posY.roundToInt()) }
                .width(228.dp)
                .onSizeChanged { menuSize = it },
        ) {
            Column(modifier = Modifier.padding(vertical = 6.dp)) {
                if (selectedObject != null) {
                    MouseContextMenuRow(
                        icon = Icons.Default.ContentCopy,
                        label = "คัดลอกรูป",
                        shortcut = "Ctrl+C",
                        onClick = onCopy,
                    )
                    if (!isViewOnly) {
                        MouseContextMenuRow(
                            icon = Icons.Default.ContentCut,
                            label = "ตัดรูป",
                            shortcut = "Ctrl+X",
                            onClick = onCut,
                        )
                        if (selectedObject.canResize) {
                            MouseContextMenuRow(
                                icon = Icons.Default.ZoomIn,
                                label = "ปรับขนาดรูป…",
                                onClick = onObjectSize,
                            )
                        }
                        MouseContextMenuRow(
                            icon = Icons.Default.Layers,
                            label = "การจัดวางรูป…",
                            onClick = onObjectWrap,
                        )
                        MouseContextMenuRow(
                            icon = Icons.Default.RotateRight,
                            label = "หมุนขวา 90°",
                            onClick = onObjectRotate,
                        )
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        MouseContextMenuRow(
                            icon = Icons.Default.Delete,
                            label = "ลบรูป",
                            shortcut = "Del",
                            destructive = true,
                            onClick = onDelete,
                        )
                    }
                } else if (!hasSelection) {
                    // Empty line / caret popup: put Paste prominently right at the top!
                    if (!isViewOnly) {
                        MouseContextMenuRow(
                            icon = Icons.Default.ContentPaste,
                            label = if (pasteWillInsertObject) "วางรูปภาพ" else "วาง",
                            shortcut = "Ctrl+V",
                            emphasized = true,
                            onClick = onPaste,
                        )
                        if (hasSystemTextToPaste && !pasteWillInsertObject) {
                            MouseContextMenuRow(
                                icon = Icons.Default.ContentPaste,
                                label = "วางแบบข้อความล้วน",
                                onClick = onPastePlainText,
                            )
                        }
                        MouseContextMenuRow(
                            icon = Icons.Default.Image,
                            label = "แทรกรูปภาพ…",
                            onClick = onInsertPicture,
                        )
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    }
                    MouseContextMenuRow(
                        icon = Icons.Default.SelectAll,
                        label = "เลือกทั้งหมด",
                        shortcut = "Ctrl+A",
                        onClick = onSelectAll,
                    )
                    if (!isViewOnly && (canUndo || canRedo)) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        if (canUndo) {
                            MouseContextMenuRow(
                                icon = Icons.AutoMirrored.Filled.Undo,
                                label = "เลิกทำ",
                                shortcut = "Ctrl+Z",
                                onClick = onUndo,
                            )
                        }
                        if (canRedo) {
                            MouseContextMenuRow(
                                icon = Icons.AutoMirrored.Filled.Redo,
                                label = "ทำซ้ำ",
                                shortcut = "Ctrl+Y",
                                onClick = onRedo,
                            )
                        }
                    }
                } else {
                    if (!isViewOnly) {
                        MouseContextMenuRow(
                            icon = Icons.Default.ContentCut,
                            label = "ตัด",
                            shortcut = "Ctrl+X",
                            enabled = true,
                            onClick = onCut,
                        )
                    }
                    MouseContextMenuRow(
                        icon = Icons.Default.ContentCopy,
                        label = "คัดลอก",
                        shortcut = "Ctrl+C",
                        enabled = true,
                        onClick = onCopy,
                    )
                    if (!isViewOnly) {
                        MouseContextMenuRow(
                            icon = Icons.Default.ContentPaste,
                            label = if (pasteWillInsertObject) "วางรูปภาพ" else "วาง",
                            shortcut = "Ctrl+V",
                            onClick = onPaste,
                        )
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    MouseContextMenuRow(
                        icon = Icons.Default.SelectAll,
                        label = "เลือกทั้งหมด",
                        shortcut = "Ctrl+A",
                        onClick = onSelectAll,
                    )
                    if (!isViewOnly) {
                        MouseContextMenuRow(
                            icon = Icons.Default.Delete,
                            label = "ลบข้อความที่เลือก",
                            shortcut = "Del",
                            destructive = true,
                            onClick = onDelete,
                        )
                    }
                    if (!isViewOnly && (canUndo || canRedo)) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        if (canUndo) {
                            MouseContextMenuRow(
                                icon = Icons.AutoMirrored.Filled.Undo,
                                label = "เลิกทำ",
                                shortcut = "Ctrl+Z",
                                onClick = onUndo,
                            )
                        }
                        if (canRedo) {
                            MouseContextMenuRow(
                                icon = Icons.AutoMirrored.Filled.Redo,
                                label = "ทำซ้ำ",
                                shortcut = "Ctrl+Y",
                                onClick = onRedo,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MouseContextMenuRow(
    icon: ImageVector,
    label: String,
    shortcut: String? = null,
    enabled: Boolean = true,
    emphasized: Boolean = false,
    destructive: Boolean = false,
    onClick: () -> Unit,
) {
    val contentColor = when {
        !enabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.36f)
        destructive -> MaterialTheme.colorScheme.error
        emphasized -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurface
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (enabled) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = label,
            color = contentColor,
            fontWeight = if (emphasized) FontWeight.Bold else FontWeight.Normal,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
        if (shortcut != null) {
            Text(
                text = shortcut,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (enabled) 0.72f else 0.32f),
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}
