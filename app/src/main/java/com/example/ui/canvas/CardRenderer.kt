package com.example.ui.canvas

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.os.Build
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.data.CardDocument
import com.example.data.ClipartElement
import com.example.data.ClipartSource
import com.example.data.DesignElement
import com.example.data.FoldDirection
import com.example.data.FoldType
import com.example.data.LineElement
import com.example.data.LineStyle
import com.example.data.ShapeElement
import com.example.data.ShapeKind
import com.example.data.TextAlignMode
import com.example.data.TextElement
import com.example.engine.ClipartLibrary
import com.example.engine.FontRegistry
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Single unified exact-mm Canvas renderer shared by:
 *  - Interactive A4 Workspace Preview
 *  - HD Vector PDF Export (PdfDocument Canvas)
 * Zero discrepancy between screen layout and physical tracing printout.
 */
object CardRenderer {

    private const val PT_TO_MM = 25.4f / 72f
    private val bitmapCache = ConcurrentHashMap<String, Bitmap>()

    fun clearBitmapCache() {
        bitmapCache.clear()
    }

    /**
     * Render the complete A4 sheet into [canvas].
     * Caller sets up scale so 1 logical unit in [canvas] == [scale] pixels/points per mm.
     */
    fun renderSheet(
        context: Context,
        canvas: Canvas,
        doc: CardDocument,
        scale: Float, // px per mm (on screen) OR 72/25.4 pt per mm (in PDF)
        forPrintExport: Boolean,
        tracingBwMode: Boolean
    ) {
        val pageW = doc.pageWidthMm * scale
        val pageH = doc.pageHeightMm * scale

        // White A4 paper base
        val paperPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, 0f, pageW, pageH, paperPaint)

        // Card background & outer boundary
        val cardLeft = doc.cardXMm * scale
        val cardTop = doc.cardYMm * scale
        val cardRight = (doc.cardXMm + doc.cardWidthMm) * scale
        val cardBottom = (doc.cardYMm + doc.cardHeightMm) * scale
        val cardRect = RectF(cardLeft, cardTop, cardRight, cardBottom)

        if (!tracingBwMode && doc.cardBackgroundArgb != Color.WHITE) {
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = doc.cardBackgroundArgb
                style = Paint.Style.FILL
            }
            canvas.drawRect(cardRect, bgPaint)
        }

        // Card boundary guide (on screen: crisp dark outline; in PDF: only if toggle ON)
        if (!forPrintExport) {
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (tracingBwMode) Color.BLACK else Color.rgb(30, 41, 59)
                style = Paint.Style.STROKE
                strokeWidth = max(1.2f, 0.3f * scale)
                pathEffect = if (doc.printCardOuterBorder) null
                else DashPathEffect(floatArrayOf(6f, 4f), 0f)
            }
            canvas.drawRect(cardRect, borderPaint)
        } else if (doc.printCardOuterBorder) {
            val cutPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.BLACK
                style = Paint.Style.STROKE
                strokeWidth = 0.25f * scale
            }
            canvas.drawRect(cardRect, cutPaint)
        }

        // Draw all visible design elements in z-order
        for (el in doc.elements) {
            if (!el.isVisible) continue
            drawElement(context, canvas, el, scale, tracingBwMode)
        }

        // Export Guarantee: keep interior white-out mask AND show red outline in exported PDF
        if (forPrintExport) {
            val whiteOut = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                style = Paint.Style.FILL
            }
            val redOutline = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(220, 38, 38)
                style = Paint.Style.STROKE
                strokeWidth = (0.5f * scale).coerceAtLeast(1.2f)
            }
            doc.noPrintRectsMm().forEach { (_, r) ->
                val rect = RectF(
                    r.x * scale,
                    r.y * scale,
                    r.right * scale,
                    r.bottom * scale
                )
                canvas.drawRect(rect, whiteOut)
                canvas.drawRect(rect, redOutline)
            }

            // Optional 5.0 cm calibration check bar on unused A4 margin
            if (doc.printCalibrationBar) {
                drawCalibrationBar(canvas, doc, scale)
            }
        } else {
            // Non-printing on-screen fold guides & No-Print hatched restriction overlays
            drawFoldGuides(canvas, doc, scale)
            drawNoPrintOverlays(canvas, doc, scale)
        }
    }

    private fun drawCalibrationBar(canvas: Canvas, doc: CardDocument, scale: Float) {
        val barLenMm = 50f // Exact 5.0 cm
        val marginMm = 10f
        val barX = if (doc.pageWidthMm - barLenMm - marginMm > 0f) {
            (doc.pageWidthMm - barLenMm - marginMm) * scale
        } else marginMm * scale
        // Pick top or bottom margin outside card
        val topSpace = doc.cardYMm
        val barY = if (topSpace >= 12f) {
            (topSpace - 6f).coerceAtLeast(6f) * scale
        } else {
            (doc.pageHeightMm - 6f) * scale
        }

        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            style = Paint.Style.STROKE
            strokeWidth = 0.35f * scale
        }
        val tickH = 2.4f * scale
        canvas.drawLine(barX, barY, barX + barLenMm * scale, barY, p)
        for (cm in 0..5) {
            val tx = barX + (cm * 10f) * scale
            canvas.drawLine(tx, barY - tickH, tx, barY + tickH * 0.4f, p)
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 2.6f * scale
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            "SCALE CHECK: EXACT 5.0 cm (100% ACTUAL SIZE)",
            barX + (barLenMm / 2f) * scale,
            barY + 3.8f * scale,
            labelPaint
        )
    }

    private fun drawFoldGuides(canvas: Canvas, doc: CardDocument, scale: Float) {
        if (doc.foldConfig.type == FoldType.NONE) return
        val guideColor = Color.rgb(6, 182, 212) // Cyan
        val centerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = guideColor
            style = Paint.Style.STROKE
            strokeWidth = 1.6f
            pathEffect = DashPathEffect(floatArrayOf(10f, 6f), 0f)
        }
        val gapPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(170, 6, 182, 212)
            style = Paint.Style.STROKE
            strokeWidth = 1.0f
            pathEffect = DashPathEffect(floatArrayOf(4f, 4f), 0f)
        }
        val fillBand = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(24, 6, 182, 212)
            style = Paint.Style.FILL
        }

        val positions = doc.foldGuidePositionsMm()
        val halfGap = doc.foldConfig.gapMm / 2f
        val isVert = doc.foldConfig.direction == FoldDirection.VERTICAL

        positions.chunked(3).forEach { triple ->
            if (triple.size == 3) {
                val (gStart, center, gEnd) = triple
                if (isVert) {
                    val top = doc.cardYMm * scale
                    val bot = (doc.cardYMm + doc.cardHeightMm) * scale
                    canvas.drawRect(gStart * scale, top, gEnd * scale, bot, fillBand)
                    canvas.drawLine(gStart * scale, top, gStart * scale, bot, gapPaint)
                    canvas.drawLine(gEnd * scale, top, gEnd * scale, bot, gapPaint)
                    canvas.drawLine(center * scale, top, center * scale, bot, centerPaint)
                } else {
                    val left = doc.cardXMm * scale
                    val right = (doc.cardXMm + doc.cardWidthMm) * scale
                    canvas.drawRect(left, gStart * scale, right, gEnd * scale, fillBand)
                    canvas.drawLine(left, gStart * scale, right, gStart * scale, gapPaint)
                    canvas.drawLine(left, gEnd * scale, right, gEnd * scale, gapPaint)
                    canvas.drawLine(left, center * scale, right, center * scale, centerPaint)
                }
            }
        }
        // Label small gap measurement on canvas
        val lbl = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(8, 145, 178)
            textSize = (2.6f * scale).coerceIn(10f, 18f)
            textAlign = Paint.Align.CENTER
        }
        positions.getOrNull(1)?.let { center ->
            val txt = "FOLD ${(halfGap * 2f / 10f).let { String.format("%.2f", it) }}cm GAP"
            if (isVert) {
                canvas.drawText(txt, center * scale, (doc.cardYMm - 1.8f) * scale, lbl)
            } else {
                canvas.drawText(txt, (doc.cardXMm + 16f) * scale, (center - 1.2f) * scale, lbl)
            }
        }
    }

    private fun drawNoPrintOverlays(canvas: Canvas, doc: CardDocument, scale: Float) {
        if (doc.noPrintZones.isEmpty()) return
        val redFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(46, 239, 68, 68)
            style = Paint.Style.FILL
        }
        val redBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(220, 38, 38)
            style = Paint.Style.STROKE
            strokeWidth = 2.0f
            pathEffect = DashPathEffect(floatArrayOf(8f, 5f), 0f)
        }
        val hatchPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(95, 220, 38, 38)
            style = Paint.Style.STROKE
            strokeWidth = 1.1f
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(185, 28, 28)
            textSize = (2.6f * scale).coerceIn(9f, 16f)
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }

        doc.noPrintRectsMm().forEach { (zone, r) ->
            val rect = RectF(r.x * scale, r.y * scale, r.right * scale, r.bottom * scale)
            canvas.drawRect(rect, redFill)
            // Diagonal hatching clipped to zone
            canvas.save()
            canvas.clipRect(rect)
            val step = (3.5f * scale).coerceAtLeast(8f)
            val maxDim = rect.width() + rect.height()
            var d = -rect.height()
            while (d < maxDim) {
                canvas.drawLine(
                    rect.left + d, rect.top,
                    rect.left + d + rect.height(), rect.bottom,
                    hatchPaint
                )
                d += step
            }
            canvas.restore()
            canvas.drawRect(rect, redBorder)
            val tag = if (zone.label.isNotBlank()) "${zone.label} • ${zone.displayTag}" else zone.displayTag
            canvas.drawText(tag, rect.centerX(), rect.centerY() + labelPaint.textSize * 0.35f, labelPaint)
        }
    }

    private fun resolveInk(argb: Int, tracingBwMode: Boolean): Int {
        if (!tracingBwMode) return argb
        val r = Color.red(argb)
        val g = Color.green(argb)
        val b = Color.blue(argb)
        val luma = 0.299f * r + 0.587f * g + 0.114f * b
        return if (luma > 180f) Color.WHITE else Color.BLACK
    }

    private fun drawElement(
        context: Context,
        canvas: Canvas,
        el: DesignElement,
        scale: Float,
        tracingBwMode: Boolean
    ) {
        val x = el.xMm * scale
        val y = el.yMm * scale
        val w = el.widthMm * scale
        val h = el.heightMm * scale
        val alphaInt = (el.opacity * 255).toInt().coerceIn(0, 255)

        canvas.save()
        canvas.translate(x, y)
        if (abs(el.rotationDeg) > 0.05f) {
            canvas.rotate(el.rotationDeg, w / 2f, h / 2f)
        }

        when (el) {
            is ShapeElement -> drawShape(canvas, el, w, h, scale, tracingBwMode, alphaInt)
            is LineElement -> drawLine(canvas, el, w, h, scale, tracingBwMode, alphaInt)
            is TextElement -> drawText(context, canvas, el, w, h, scale, tracingBwMode, alphaInt)
            is ClipartElement -> drawClipart(canvas, el, w, h, tracingBwMode, alphaInt)
        }
        canvas.restore()
    }

    private fun drawShape(
        canvas: Canvas,
        el: ShapeElement,
        w: Float,
        h: Float,
        scale: Float,
        tracingBwMode: Boolean,
        alphaInt: Int
    ) {
        val rect = RectF(0f, 0f, w, h)
        val radiusPx = (el.cornerRadiusMm * scale).coerceAtMost(min(w, h) / 2f)
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = resolveInk(el.fillArgb, tracingBwMode)
            alpha = alphaInt
        }
        val borderPx = el.borderThicknessPt * PT_TO_MM * scale
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = resolveInk(el.borderArgb, tracingBwMode)
            strokeWidth = borderPx
            alpha = alphaInt
        }

        when (el.kind) {
            ShapeKind.RECTANGLE -> {
                if (!el.isFillTransparent) canvas.drawRect(rect, fillPaint)
                if (borderPx > 0.05f) canvas.drawRect(rect, strokePaint)
            }
            ShapeKind.ROUNDED_PILL -> {
                val r = if (el.cornerRadiusMm > 0f) radiusPx else min(w, h) / 2f
                if (!el.isFillTransparent) canvas.drawRoundRect(rect, r, r, fillPaint)
                if (borderPx > 0.05f) canvas.drawRoundRect(rect, r, r, strokePaint)
            }
            ShapeKind.CIRCLE -> {
                val rad = min(w, h) / 2f
                if (!el.isFillTransparent) canvas.drawCircle(w / 2f, h / 2f, rad, fillPaint)
                if (borderPx > 0.05f) canvas.drawCircle(w / 2f, h / 2f, rad, strokePaint)
            }
            ShapeKind.OVAL -> {
                if (!el.isFillTransparent) canvas.drawOval(rect, fillPaint)
                if (borderPx > 0.05f) canvas.drawOval(rect, strokePaint)
            }
            ShapeKind.DIAMOND -> {
                val p = Path().apply {
                    moveTo(w / 2f, 0f)
                    lineTo(w, h / 2f)
                    lineTo(w / 2f, h)
                    lineTo(0f, h / 2f)
                    close()
                }
                if (!el.isFillTransparent) canvas.drawPath(p, fillPaint)
                if (borderPx > 0.05f) canvas.drawPath(p, strokePaint)
            }
        }
    }

    private fun drawLine(
        canvas: Canvas,
        el: LineElement,
        w: Float,
        h: Float,
        scale: Float,
        tracingBwMode: Boolean,
        alphaInt: Int
    ) {
        val strokePx = max(0.3f, el.thicknessPt * PT_TO_MM * scale)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = resolveInk(el.colorArgb, tracingBwMode)
            style = Paint.Style.STROKE
            strokeWidth = strokePx
            alpha = alphaInt
            strokeCap = Paint.Cap.ROUND
        }
        val cy = h / 2f
        when (el.style) {
            LineStyle.SOLID -> canvas.drawLine(0f, cy, w, cy, p)
            LineStyle.DASHED -> {
                p.pathEffect = DashPathEffect(floatArrayOf(strokePx * 4f, strokePx * 2.5f), 0f)
                canvas.drawLine(0f, cy, w, cy, p)
            }
            LineStyle.DOTTED -> {
                p.pathEffect = DashPathEffect(floatArrayOf(strokePx * 0.4f, strokePx * 2.6f), 0f)
                canvas.drawLine(0f, cy, w, cy, p)
            }
            LineStyle.DOUBLE -> {
                val offset = max(strokePx * 1.4f, 0.45f * scale)
                canvas.drawLine(0f, cy - offset, w, cy - offset, p)
                p.strokeWidth = max(0.25f, strokePx * 0.65f)
                canvas.drawLine(0f, cy + offset, w, cy + offset, p)
            }
        }
    }

    private fun drawText(
        context: Context,
        canvas: Canvas,
        el: TextElement,
        w: Float,
        h: Float,
        scale: Float,
        tracingBwMode: Boolean,
        alphaInt: Int
    ) {
        val inkColor = resolveInk(el.colorArgb, tracingBwMode)
        val textSizePx = max(2f, el.fontSizePt * PT_TO_MM * scale)
        val tf = FontRegistry.resolveTypeface(context, el.fontKey, el.fontWeight)
        val align = when (el.align) {
            TextAlignMode.LEFT -> Layout.Alignment.ALIGN_NORMAL
            TextAlignMode.CENTER -> Layout.Alignment.ALIGN_CENTER
            TextAlignMode.RIGHT -> Layout.Alignment.ALIGN_OPPOSITE
        }

        val widthInt = max(10, w.toInt())
        val basePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkColor
            alpha = alphaInt
            typeface = tf
            textSize = textSizePx
            letterSpacing = el.letterSpacingEm
            isFakeBoldText = el.fontWeight >= 700
        }

        // Synthetic Stroke / Thickness slider (-0.3 pt thin to +2.0 pt bold outline)
        val strokeDeltaPt = el.syntheticStrokePt
        if (strokeDeltaPt > 0.02f) {
            val strokePaint = TextPaint(basePaint).apply {
                style = Paint.Style.STROKE
                strokeWidth = strokeDeltaPt * PT_TO_MM * scale * 1.3f
                strokeJoin = Paint.Join.ROUND
                strokeCap = Paint.Cap.ROUND
            }
            buildStaticLayout(el.text, strokePaint, widthInt, align, el.lineHeightMult).draw(canvas)
        } else if (strokeDeltaPt < -0.02f) {
            // Subtle thinning halo using white hairline stroke for screen-printing crispness
            val thinPaint = TextPaint(basePaint).apply {
                style = Paint.Style.STROKE
                color = if (inkColor == Color.WHITE) Color.BLACK else Color.WHITE
                strokeWidth = abs(strokeDeltaPt) * PT_TO_MM * scale
            }
            buildStaticLayout(el.text, basePaint, widthInt, align, el.lineHeightMult).draw(canvas)
            buildStaticLayout(el.text, thinPaint, widthInt, align, el.lineHeightMult).draw(canvas)
            return
        }

        buildStaticLayout(el.text, basePaint, widthInt, align, el.lineHeightMult).draw(canvas)
    }

    private fun buildStaticLayout(
        text: CharSequence,
        paint: TextPaint,
        width: Int,
        align: Layout.Alignment,
        lineMult: Float
    ): StaticLayout {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            StaticLayout.Builder.obtain(text, 0, text.length, paint, width)
                .setAlignment(align)
                .setLineSpacing(0f, lineMult)
                .setIncludePad(false)
                .build()
        } else {
            @Suppress("DEPRECATION")
            StaticLayout(text, paint, width, align, lineMult, 0f, false)
        }
    }

    private fun drawClipart(
        canvas: Canvas,
        el: ClipartElement,
        w: Float,
        h: Float,
        tracingBwMode: Boolean,
        alphaInt: Int
    ) {
        val baseInk = resolveInk(el.tintArgb, tracingBwMode)
        val inkColor = if (el.invertColors) {
            if (baseInk == Color.WHITE) Color.BLACK else Color.WHITE
        } else baseInk

        val count = el.tileCount.coerceIn(1, 12)
        val tileW = if (el.tileVertical) w else w / count
        val tileH = if (el.tileVertical) h / count else h

        for (i in 0 until count) {
            val ox = if (el.tileVertical) 0f else i * tileW
            val oy = if (el.tileVertical) i * tileH else 0f
            canvas.save()
            canvas.translate(ox, oy)
            if (el.flipHorizontal || el.flipVertical) {
                canvas.scale(
                    if (el.flipHorizontal) -1f else 1f,
                    if (el.flipVertical) -1f else 1f,
                    tileW / 2f,
                    tileH / 2f
                )
            }
            if (el.source == ClipartSource.BUILTIN) {
                ClipartLibrary.drawBuiltinClipart(canvas, el.assetKey, tileW, tileH, inkColor, alphaInt)
            } else {
                val bmp = loadProcessedRaster(el.assetKey, el.bwThreshold, el.invertColors, tracingBwMode)
                if (bmp != null) {
                    val p = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                        alpha = alphaInt
                    }
                    canvas.drawBitmap(bmp, null, RectF(0f, 0f, tileW, tileH), p)
                } else {
                    ClipartLibrary.drawBuiltinClipart(canvas, "frame_ornamental", tileW, tileH, inkColor, alphaInt)
                }
            }
            canvas.restore()
        }
    }

    private fun loadProcessedRaster(
        path: String,
        threshold: Int,
        invert: Boolean,
        bwMode: Boolean
    ): Bitmap? {
        val cacheKey = "${path}_${threshold}_${invert}_$bwMode"
        bitmapCache[cacheKey]?.let { return it }
        val file = File(path)
        if (!file.exists()) return null

        val raw = runCatching { BitmapFactory.decodeFile(path) }.getOrNull() ?: return null
        val maxDim = if (file.name.startsWith("pdf_page_")) 2000 else 1000
        val scaled = if (raw.width > maxDim || raw.height > maxDim) {
            val ratio = maxDim.toFloat() / max(raw.width, raw.height)
            Bitmap.createScaledBitmap(raw, (raw.width * ratio).toInt().coerceAtLeast(1), (raw.height * ratio).toInt().coerceAtLeast(1), true)
        } else raw

        val applyThreshold = bwMode || threshold in 1..254 || invert
        if (!applyThreshold) {
            bitmapCache[cacheKey] = scaled
            return scaled
        }

        val out = Bitmap.createBitmap(scaled.width, scaled.height, Bitmap.Config.ARGB_8888)
        val pixels = IntArray(scaled.width * scaled.height)
        scaled.getPixels(pixels, 0, scaled.width, 0, 0, scaled.width, scaled.height)
        for (idx in pixels.indices) {
            val c = pixels[idx]
            val a = Color.alpha(c)
            if (a < 24) {
                pixels[idx] = Color.TRANSPARENT
                continue
            }
            val lum = (0.299f * Color.red(c) + 0.587f * Color.green(c) + 0.114f * Color.blue(c)).toInt()
            val isInk = if (invert) lum >= threshold else lum < threshold
            pixels[idx] = if (isInk) {
                if (invert) Color.WHITE else Color.BLACK
            } else {
                Color.TRANSPARENT
            }
        }
        out.setPixels(pixels, 0, scaled.width, 0, 0, scaled.width, scaled.height)
        if (bitmapCache.size > 24) bitmapCache.clear()
        bitmapCache[cacheKey] = out
        return out
    }
}
