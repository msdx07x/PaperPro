package com.example.ui.canvas

import android.graphics.Color as AColor
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ActiveTool
import com.example.data.CardDocument
import com.example.data.ClipartElement
import com.example.data.DesignElement
import com.example.data.SnapGuide
import com.example.data.TextElement
import com.example.ui.theme.GuideCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RestrictionRed
import com.example.ui.theme.SelectionBlue
import com.example.ui.theme.SnapMagenta
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

private val RULER_THICKNESS = 24.dp

/**
 * Modules 1, 11 & 13:
 * Live calibrated Horizontal (Top) & Vertical (Left) cm/mm Rulers synchronized with zoom & pan,
 * plus exact-mm interactive A4 sheet canvas supporting drag, resize, snapping & pinch-zoom.
 */
@Composable
fun A4WorkspaceCanvas(
    doc: CardDocument,
    selectedIds: Set<String>,
    collidingIds: Set<String>,
    snapGuides: List<SnapGuide>,
    tracingBwMode: Boolean,
    activeTool: ActiveTool,
    multiSelectMode: Boolean,
    zoomRequestVersion: Int,
    classicPageMakerTheme: Boolean = false,
    modifier: Modifier = Modifier,
    onSelectElement: (id: String?, addToSelection: Boolean) -> Unit,
    onDoubleTapText: (TextElement) -> Unit,
    onPlaceTextAt: (xMm: Float, yMm: Float) -> Unit,
    onBeginDrag: () -> Unit,
    onDragSelectedBy: (dxMm: Float, dyMm: Float) -> Unit,
    onEndDrag: () -> Unit,
    onResizeElement: (id: String, newWidthMm: Float, newHeightMm: Float) -> Unit,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val rulerPx = with(density) { RULER_THICKNESS.toPx() }

    var viewportSize by remember { mutableStateOf(IntSize.Zero) }

    // Visual viewport zoom/pan state ONLY (never alters underlying mm coordinates!)
    var zoom by remember { mutableFloatStateOf(1f) }
    var panX by remember { mutableFloatStateOf(0f) }
    var panY by remember { mutableFloatStateOf(0f) }

    // Compute baseline pixels-per-mm so A4 fits cleanly with generous breathing margin
    val basePxPerMm = remember(viewportSize, doc.pageWidthMm, doc.pageHeightMm) {
        if (viewportSize.width <= 0 || viewportSize.height <= 0) 3f
        else {
            val availW = (viewportSize.width - 36f).coerceAtLeast(100f)
            val availH = (viewportSize.height - 36f).coerceAtLeast(100f)
            min(availW / doc.pageWidthMm, availH / doc.pageHeightMm)
        }
    }

    // Reset zoom/pan when user taps Fit to Screen
    var lastResetVer by remember { mutableStateOf(zoomRequestVersion) }
    if (zoomRequestVersion != lastResetVer) {
        lastResetVer = zoomRequestVersion
        zoom = 1f
        panX = 0f
        panY = 0f
    }

    val scale = basePxPerMm * zoom
    val sheetW = doc.pageWidthMm * scale
    val sheetH = doc.pageHeightMm * scale
    val sheetLeft = (viewportSize.width - sheetW) / 2f + panX
    val sheetTop = (viewportSize.height - sheetH) / 2f + panY

    val deskBg = if (classicPageMakerTheme) Color(0xFFB4B4B4) else ObsidianBg
    val rulerBg = if (classicPageMakerTheme) Color(0xFFFFFFFF) else StudioSurface
    val rulerBorder = if (classicPageMakerTheme) Color(0xFF404040) else StudioBorder
    val cornerBg = if (classicPageMakerTheme) Color(0xFFEAE6DF) else StudioSurface

    Column(modifier = modifier.background(deskBg)) {
        // Top Ruler Row: corner cm badge + Horizontal ruler
        Row(modifier = Modifier.fillMaxWidth().height(RULER_THICKNESS)) {
            Box(
                modifier = Modifier
                    .size(RULER_THICKNESS)
                    .background(cornerBg),
                contentAlignment = Alignment.Center
            ) {
                if (classicPageMakerTheme) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val dash = PathEffect.dashPathEffect(floatArrayOf(3f, 2f), 0f)
                        drawLine(Color(0xFF333333), Offset(size.width / 2f, 2f), Offset(size.width / 2f, size.height - 2f), 1.2f, pathEffect = dash)
                        drawLine(Color(0xFF333333), Offset(2f, size.height / 2f), Offset(size.width - 2f, size.height / 2f), 1.2f, pathEffect = dash)
                        drawLine(rulerBorder, Offset(0f, size.height - 1f), Offset(size.width, size.height - 1f), 1f)
                        drawLine(rulerBorder, Offset(size.width - 1f, 0f), Offset(size.width - 1f, size.height), 1f)
                    }
                } else {
                    Text("cm", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(rulerBg)
                    .clipToBounds()
            ) {
                drawHorizontalRuler(doc.pageWidthMm, sheetLeft, scale, classicPageMakerTheme)
                drawLine(rulerBorder, Offset(0f, size.height - 1f), Offset(size.width, size.height - 1f), 1f)
            }
        }

        // Main Area: Vertical Ruler + Drafting Canvas
        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            Canvas(
                modifier = Modifier
                    .width(RULER_THICKNESS)
                    .fillMaxHeight()
                    .background(rulerBg)
                    .clipToBounds()
            ) {
                drawVerticalRuler(doc.pageHeightMm, sheetTop, scale, classicPageMakerTheme)
                drawLine(rulerBorder, Offset(size.width - 1f, 0f), Offset(size.width - 1f, size.height), 1f)
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clipToBounds()
                    .onSizeChanged { viewportSize = it }
                    // Tap / Double-Tap hit testing in exact mm coordinates
                    .pointerInput(doc.elements, scale, sheetLeft, sheetTop, activeTool, multiSelectMode) {
                        detectTapGestures(
                            onDoubleTap = { pos ->
                                val mx = (pos.x - sheetLeft) / scale
                                val my = (pos.y - sheetTop) / scale
                                val hit = hitTestElement(doc.elements, mx, my)
                                if (hit is TextElement) {
                                    onSelectElement(hit.id, false)
                                    onDoubleTapText(hit)
                                }
                            },
                            onTap = { pos ->
                                val mx = (pos.x - sheetLeft) / scale
                                val my = (pos.y - sheetTop) / scale
                                if (activeTool == ActiveTool.TEXT) {
                                    if (mx in 0f..doc.pageWidthMm && my in 0f..doc.pageHeightMm) {
                                        onPlaceTextAt(mx, my)
                                    }
                                    return@detectTapGestures
                                }
                                val hit = hitTestElement(doc.elements, mx, my)
                                onSelectElement(hit?.id, multiSelectMode)
                            }
                        )
                    }
                    // Combined Drag element / Resize corner / Pinch-Zoom & Pan
                    .pointerInput(doc.elements, selectedIds, scale, sheetLeft, sheetTop, activeTool) {
                        awaitPointerEventScope {
                            while (true) {
                                val firstDown = awaitPointerEvent().changes.firstOrNull { it.pressed } ?: continue
                                val downPos = firstDown.position
                                val downMmX = (downPos.x - sheetLeft) / scale
                                val downMmY = (downPos.y - sheetTop) / scale

                                // Check resize handle on single selected unlocked element
                                val singleSelected = if (selectedIds.size == 1) {
                                    doc.elements.firstOrNull { it.id in selectedIds && !it.isLocked && it.isVisible }
                                } else null

                                val handleHit = singleSelected?.let { el ->
                                    val hx = el.xMm + el.widthMm
                                    val hy = el.yMm + el.heightMm
                                    val hitRadiusMm = max(6f, 22f / scale)
                                    abs(downMmX - hx) <= hitRadiusMm && abs(downMmY - hy) <= hitRadiusMm
                                } ?: false

                                val elementHit = if (!handleHit && activeTool == ActiveTool.SELECT) {
                                    hitTestElement(doc.elements, downMmX, downMmY)
                                } else null

                                val isMultiTouch = currentEvent.changes.count { it.pressed } >= 2

                                if (!isMultiTouch && handleHit && singleSelected != null) {
                                    onBeginDrag()
                                    val initW = singleSelected.widthMm
                                    val initH = singleSelected.heightMm
                                    var totalDx = 0f
                                    var totalDy = 0f
                                    firstDown.consume()
                                    while (true) {
                                        val ev = awaitPointerEvent()
                                        val ch = ev.changes.firstOrNull { it.id == firstDown.id } ?: break
                                        if (!ch.pressed) {
                                            ch.consume()
                                            break
                                        }
                                        val delta = ch.position - ch.previousPosition
                                        totalDx += delta.x / scale
                                        totalDy += delta.y / scale
                                        onResizeElement(singleSelected.id, initW + totalDx, initH + totalDy)
                                        ch.consume()
                                    }
                                    onEndDrag()
                                } else if (!isMultiTouch && elementHit != null && !elementHit.isLocked && elementHit.id in selectedIds) {
                                    onBeginDrag()
                                    var prevMm = downPos
                                    while (true) {
                                        val ev = awaitPointerEvent()
                                        if (ev.changes.count { it.pressed } >= 2) {
                                            onEndDrag()
                                            break
                                        }
                                        val ch = ev.changes.firstOrNull { it.id == firstDown.id } ?: break
                                        if (!ch.pressed) {
                                            ch.consume()
                                            break
                                        }
                                        val delta = ch.position - prevMm
                                        if (abs(delta.x) > 0.5f || abs(delta.y) > 0.5f) {
                                            onDragSelectedBy(delta.x / scale, delta.y / scale)
                                            prevMm = ch.position
                                        }
                                        ch.consume()
                                    }
                                    onEndDrag()
                                } else {
                                    // Pan / Zoom drafting table
                                    var moved = false
                                    while (true) {
                                        val ev = awaitPointerEvent()
                                        val pressed = ev.changes.filter { it.pressed }
                                        if (pressed.isEmpty()) break
                                        if (pressed.size >= 2) {
                                            val p0 = pressed[0]
                                            val p1 = pressed[1]
                                            val prevDist = (p0.previousPosition - p1.previousPosition).getDistance()
                                            val currDist = (p0.position - p1.position).getDistance()
                                            if (prevDist > 1f) {
                                                val zFactor = currDist / prevDist
                                                zoom = (zoom * zFactor).coerceIn(0.6f, 6.0f)
                                            }
                                            val prevMid = (p0.previousPosition + p1.previousPosition) / 2f
                                            val currMid = (p0.position + p1.position) / 2f
                                            panX += currMid.x - prevMid.x
                                            panY += currMid.y - prevMid.y
                                            moved = true
                                            pressed.forEach { it.consume() }
                                        } else {
                                            val ch = pressed[0]
                                            val d = ch.position - ch.previousPosition
                                            if (d.getDistance() > 2f || moved) {
                                                panX += d.x
                                                panY += d.y
                                                moved = true
                                                ch.consume()
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    if (!classicPageMakerTheme) {
                        // Subtle dot-grid drafting table backdrop (Phone Mode)
                        val gridStep = 28f
                        var gx = 12f
                        while (gx < size.width) {
                            var gy = 12f
                            while (gy < size.height) {
                                drawCircle(Color(0xFF1A1E30), radius = 1.4f, center = Offset(gx, gy))
                                gy += gridStep
                            }
                            gx += gridStep
                        }
                    }

                    // Sheet shadow (classic sharp PageMaker offset shadow vs soft modern shadow)
                    drawRect(
                        color = if (classicPageMakerTheme) Color(0xFF222222) else Color.Black.copy(alpha = 0.55f),
                        topLeft = if (classicPageMakerTheme) Offset(sheetLeft + 5f, sheetTop + 5f) else Offset(sheetLeft + 8f, sheetTop + 10f),
                        size = Size(sheetW, sheetH)
                    )

                    // Render exact-mm A4 sheet via shared CardRenderer
                    drawIntoCanvas { composeCanvas ->
                        val nc = composeCanvas.nativeCanvas
                        nc.save()
                        nc.translate(sheetLeft, sheetTop)
                        CardRenderer.renderSheet(
                            context = context,
                            canvas = nc,
                            doc = doc,
                            scale = scale,
                            forPrintExport = false,
                            tracingBwMode = tracingBwMode
                        )
                        nc.restore()
                    }

                    // Smart snapping guide lines (Magenta)
                    val snapStroke = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f)
                    snapGuides.forEach { g ->
                        if (g.isVertical) {
                            val sx = sheetLeft + g.positionMm * scale
                            drawLine(
                                color = SnapMagenta,
                                start = Offset(sx, sheetTop),
                                end = Offset(sx, sheetTop + sheetH),
                                strokeWidth = 2.0f,
                                pathEffect = snapStroke
                            )
                        } else {
                            val sy = sheetTop + g.positionMm * scale
                            drawLine(
                                color = SnapMagenta,
                                start = Offset(sheetLeft, sy),
                                end = Offset(sheetLeft + sheetW, sy),
                                strokeWidth = 2.0f,
                                pathEffect = snapStroke
                            )
                        }
                    }

                    // Live No-Print collision warning outlines (Bright Red!)
                    collidingIds.forEach { cid ->
                        val el = doc.elements.firstOrNull { it.id == cid } ?: return@forEach
                        val b = el.boundsMm()
                        drawRect(
                            color = RestrictionRed,
                            topLeft = Offset(sheetLeft + b.x * scale - 2f, sheetTop + b.y * scale - 2f),
                            size = Size(b.w * scale + 4f, b.h * scale + 4f),
                            style = Stroke(width = 3.2f)
                        )
                    }

                    // Crisp page edge border in Classic PageMaker mode
                    if (classicPageMakerTheme) {
                        drawRect(
                            color = Color.Black,
                            topLeft = Offset(sheetLeft, sheetTop),
                            size = Size(sheetW, sheetH),
                            style = Stroke(width = 1.6f)
                        )
                    }

                    // Selection boxes & resize handle
                    selectedIds.forEach { sid ->
                        val el = doc.elements.firstOrNull { it.id == sid } ?: return@forEach
                        val ex = sheetLeft + el.xMm * scale
                        val ey = sheetTop + el.yMm * scale
                        val ew = el.widthMm * scale
                        val eh = el.heightMm * scale
                        if (classicPageMakerTheme) {
                            val strokeColor = if (el.isLocked) Color(0xFFB45309) else Color(0xFF000080)
                            drawRect(
                                color = strokeColor,
                                topLeft = Offset(ex - 1f, ey - 1f),
                                size = Size(ew + 2f, eh + 2f),
                                style = Stroke(
                                    width = 1.5f,
                                    pathEffect = if (el.isLocked) PathEffect.dashPathEffect(floatArrayOf(6f, 4f), 0f) else null
                                )
                            )
                            // Classic PageMaker black square corner handles
                            if (!el.isLocked) {
                                val hs = 8f
                                val corners = listOf(
                                    Offset(ex - hs / 2f, ey - hs / 2f),
                                    Offset(ex + ew - hs / 2f, ey - hs / 2f),
                                    Offset(ex - hs / 2f, ey + eh - hs / 2f),
                                    Offset(ex + ew - hs / 2f, ey + eh - hs / 2f),
                                    Offset(ex + ew / 2f - hs / 2f, ey - hs / 2f),
                                    Offset(ex + ew / 2f - hs / 2f, ey + eh - hs / 2f),
                                )
                                corners.forEach { c ->
                                    drawRect(Color.Black, topLeft = c, size = Size(hs, hs))
                                }
                            }
                        } else {
                            val color = if (el.isLocked) Color(0xFFF59E0B) else SelectionBlue
                            drawRect(
                                color = color,
                                topLeft = Offset(ex - 1f, ey - 1f),
                                size = Size(ew + 2f, eh + 2f),
                                style = Stroke(
                                    width = 2.4f,
                                    pathEffect = if (el.isLocked) PathEffect.dashPathEffect(floatArrayOf(8f, 5f), 0f) else null
                                )
                            )
                            // Corner resize handle for single unlocked selection
                            if (selectedIds.size == 1 && !el.isLocked) {
                                val hx = ex + ew
                                val hy = ey + eh
                                drawCircle(Color.White, radius = 9.5f, center = Offset(hx, hy))
                                drawCircle(SelectionBlue, radius = 9.5f, center = Offset(hx, hy), style = Stroke(2.5f))
                            }
                        }
                    }
                }

                // Bottom-left floating canvas status pill (Phone mode only; Laptop uses bottom PageMaker Control Palette)
                if (!classicPageMakerTheme) {
                    Surface(
                        color = StudioSurface.copy(alpha = 0.88f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(10.dp)
                    ) {
                        val wCm = fmt1(doc.cardWidthMm / 10f)
                        val hCm = fmt1(doc.cardHeightMm / 10f)
                        val modeTag = if (tracingBwMode) "B&W TRACE" else "COLOR"
                        val text = if (activeTool == ActiveTool.TEXT) {
                            "Tap anywhere on A4 to place text • ${(zoom * 100).toInt()}%"
                        } else {
                            "Card ${wCm}×${hCm}cm • $modeTag • ${(zoom * 100).toInt()}%"
                        }
                        Text(
                            text = text,
                            color = if (activeTool == ActiveTool.TEXT) GuideCyan else TextSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                // Collision warning banner pill when any element overlaps No-Print zone
                if (collidingIds.isNotEmpty()) {
                    Surface(
                        color = RestrictionRed.copy(alpha = 0.94f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 8.dp)
                    ) {
                        Text(
                            text = "Warning: ${collidingIds.size} item(s) overlap No-Print Zone!",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun hitTestElement(elements: List<DesignElement>, mx: Float, my: Float): DesignElement? {
    // Reverse order so top-most layer wins
    for (i in elements.indices.reversed()) {
        val el = elements[i]
        if (!el.isVisible) continue
        val b = el.boundsMm()
        val pad = 2.0f
        if (mx in (b.x - pad)..(b.right + pad) && my in (b.y - pad)..(b.bottom + pad)) {
            return el
        }
    }
    return null
}

private fun DrawScope.drawHorizontalRuler(
    pageWidthMm: Float,
    sheetLeft: Float,
    scale: Float,
    classic: Boolean = false
) {
    val labelPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        color = if (classic) AColor.BLACK else AColor.rgb(148, 163, 184)
        textSize = if (classic) 20f else 22f
        isFakeBoldText = classic
        textAlign = android.graphics.Paint.Align.LEFT
    }
    val majorCol = if (classic) Color.Black else Color(0xFF94A3B8)
    val midCol = if (classic) Color(0xFF333333) else Color(0xFF64748B)
    val minorCol = if (classic) Color(0xFF666666) else Color(0xFF3F4866)
    val startMm = floor(-sheetLeft / scale).toInt().coerceAtLeast(0)
    val endMm = (floor((size.width - sheetLeft) / scale).toInt() + 1).coerceAtMost(pageWidthMm.toInt())

    for (mm in startMm..endMm) {
        val sx = sheetLeft + mm * scale
        when {
            mm % 10 == 0 -> {
                drawLine(majorCol, Offset(sx, size.height - 20f), Offset(sx, size.height), if (classic) 1.6f else 1.4f)
                drawIntoCanvas { c ->
                    c.nativeCanvas.drawText("${mm / 10}", sx + 3f, size.height - 22f, labelPaint)
                }
            }
            mm % 5 == 0 -> {
                drawLine(midCol, Offset(sx, size.height - 12f), Offset(sx, size.height), 1.0f)
            }
            scale >= 2.0f -> {
                drawLine(minorCol, Offset(sx, size.height - 6f), Offset(sx, size.height), 0.8f)
            }
        }
    }
}

private fun DrawScope.drawVerticalRuler(
    pageHeightMm: Float,
    sheetTop: Float,
    scale: Float,
    classic: Boolean = false
) {
    val labelPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        color = if (classic) AColor.BLACK else AColor.rgb(148, 163, 184)
        textSize = if (classic) 19f else 20f
        isFakeBoldText = classic
        textAlign = android.graphics.Paint.Align.CENTER
    }
    val majorCol = if (classic) Color.Black else Color(0xFF94A3B8)
    val midCol = if (classic) Color(0xFF333333) else Color(0xFF64748B)
    val minorCol = if (classic) Color(0xFF666666) else Color(0xFF3F4866)
    val startMm = floor(-sheetTop / scale).toInt().coerceAtLeast(0)
    val endMm = (floor((size.height - sheetTop) / scale).toInt() + 1).coerceAtMost(pageHeightMm.toInt())

    for (mm in startMm..endMm) {
        val sy = sheetTop + mm * scale
        when {
            mm % 10 == 0 -> {
                drawLine(majorCol, Offset(size.width - 20f, sy), Offset(size.width, sy), if (classic) 1.6f else 1.4f)
                drawIntoCanvas { c ->
                    c.nativeCanvas.save()
                    c.nativeCanvas.rotate(-90f, size.width - 26f, sy + 12f)
                    c.nativeCanvas.drawText("${mm / 10}", size.width - 26f, sy + 12f, labelPaint)
                    c.nativeCanvas.restore()
                }
            }
            mm % 5 == 0 -> {
                drawLine(midCol, Offset(size.width - 12f, sy), Offset(size.width, sy), 1.0f)
            }
            scale >= 2.0f -> {
                drawLine(minorCol, Offset(size.width - 6f, sy), Offset(size.width, sy), 0.8f)
            }
        }
    }
}

private fun fmt1(v: Float): String =
    if (v == v.toInt().toFloat()) v.toInt().toString() else String.format("%.1f", v)
