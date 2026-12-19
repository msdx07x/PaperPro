package com.example.engine

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class ClipartCategory(val label: String) {
    ALL("All"),
    SACRED("Sacred"),
    BORDERS("Borders"),
    CEREMONY("Ceremony"),
    FRAMES("Frames"),
    CUSTOM("Custom")
}

data class ClipartItem(
    val key: String,
    val name: String,
    val category: ClipartCategory,
    val defaultWidthMm: Float = 24f,
    val defaultHeightMm: Float = 24f
)

/**
 * 14+ authentic Indian wedding vector cliparts rendered directly via android.graphics.Path.
 * Crisp at any zoom on screen AND 2400+ DPI vector sharp in exported PDFs.
 */
object ClipartLibrary {

    val builtins: List<ClipartItem> = listOf(
        ClipartItem("ganesh_royal", "Ganesh Ji", ClipartCategory.SACRED, 22f, 26f),
        ClipartItem("swastika_sacred", "Swastika", ClipartCategory.SACRED, 16f, 16f),
        ClipartItem("kalash_mangal", "Mangal Kalash", ClipartCategory.SACRED, 18f, 24f),
        ClipartItem("om_emblem", "Om Emblem", ClipartCategory.SACRED, 18f, 18f),
        ClipartItem("corner_royal", "Royal Corner", ClipartCategory.BORDERS, 28f, 28f),
        ClipartItem("corner_paisley", "Paisley Corner", ClipartCategory.BORDERS, 26f, 26f),
        ClipartItem("corner_floral", "Floral Corner", ClipartCategory.BORDERS, 26f, 26f),
        ClipartItem("side_lotus", "Lotus Repeat", ClipartCategory.BORDERS, 34f, 10f),
        ClipartItem("side_chain", "Chain Border", ClipartCategory.BORDERS, 36f, 8f),
        ClipartItem("shahnai_pair", "Shahnai Pair", ClipartCategory.CEREMONY, 28f, 16f),
        ClipartItem("doli_palki", "Doli / Palki", ClipartCategory.CEREMONY, 30f, 18f),
        ClipartItem("couple_silhouette", "Bride & Groom", ClipartCategory.CEREMONY, 24f, 24f),
        ClipartItem("frame_ornamental", "Date Frame Box", ClipartCategory.FRAMES, 36f, 22f),
        ClipartItem("frame_arch", "Arch Date Frame", ClipartCategory.FRAMES, 34f, 26f),
        ClipartItem("lotus_divider", "Lotus Divider", ClipartCategory.BORDERS, 46f, 10f),
    )

    fun drawBuiltinClipart(
        canvas: Canvas,
        assetKey: String,
        w: Float,
        h: Float,
        inkColor: Int,
        alpha: Int = 255
    ) {
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = inkColor
            this.alpha = alpha
        }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = inkColor
            this.alpha = alpha
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            strokeWidth = (minOf(w, h) * 0.045f).coerceAtLeast(0.8f)
        }
        val thinPaint = Paint(strokePaint).apply {
            strokeWidth = (minOf(w, h) * 0.024f).coerceAtLeast(0.5f)
        }

        // Normalize into 0..100 coordinate space
        canvas.save()
        canvas.scale(w / 100f, h / 100f)

        val scaleRef = minOf(w, h) / 100f
        strokePaint.strokeWidth = 3.8f / scaleRef.coerceAtLeast(0.05f) * 0.045f * 100f / 4.5f * 4.5f
        // Simpler uniform logical widths in 100x100 space
        strokePaint.strokeWidth = 3.6f
        thinPaint.strokeWidth = 1.9f

        when (assetKey) {
            "ganesh_royal" -> drawGanesh(canvas, fillPaint, strokePaint, thinPaint)
            "swastika_sacred" -> drawSwastika(canvas, fillPaint, strokePaint)
            "kalash_mangal" -> drawKalash(canvas, fillPaint, strokePaint, thinPaint)
            "om_emblem" -> drawOm(canvas, fillPaint, strokePaint)
            "corner_royal" -> drawRoyalCorner(canvas, fillPaint, strokePaint, thinPaint)
            "corner_paisley" -> drawPaisleyCorner(canvas, fillPaint, strokePaint, thinPaint)
            "corner_floral" -> drawFloralCorner(canvas, fillPaint, strokePaint, thinPaint)
            "side_lotus" -> drawLotusBorder(canvas, fillPaint, strokePaint, thinPaint)
            "side_chain" -> drawChainBorder(canvas, fillPaint, strokePaint, thinPaint)
            "shahnai_pair" -> drawShahnai(canvas, fillPaint, strokePaint, thinPaint)
            "doli_palki" -> drawDoli(canvas, fillPaint, strokePaint, thinPaint)
            "couple_silhouette" -> drawCouple(canvas, fillPaint, strokePaint, thinPaint)
            "frame_ornamental" -> drawOrnamentalFrame(canvas, fillPaint, strokePaint, thinPaint)
            "frame_arch" -> drawArchFrame(canvas, fillPaint, strokePaint, thinPaint)
            "lotus_divider" -> drawLotusDivider(canvas, fillPaint, strokePaint, thinPaint)
            else -> drawOrnamentalFrame(canvas, fillPaint, strokePaint, thinPaint)
        }
        canvas.restore()
    }

    private fun drawGanesh(canvas: Canvas, fill: Paint, stroke: Paint, thin: Paint) {
        // Ornamental halo arch
        canvas.drawCircle(50f, 50f, 44f, thin)
        canvas.drawCircle(50f, 50f, 40f, thin)
        // Crown (Mukut)
        val crown = Path().apply {
            moveTo(35f, 34f)
            lineTo(39f, 20f)
            lineTo(44f, 27f)
            lineTo(50f, 12f)
            lineTo(56f, 27f)
            lineTo(61f, 20f)
            lineTo(65f, 34f)
            close()
        }
        canvas.drawPath(crown, fill)
        // Tilak on forehead
        val tilak = Path().apply {
            moveTo(50f, 36f)
            lineTo(47f, 45f)
            lineTo(53f, 45f)
            close()
        }
        canvas.drawPath(tilak, stroke)
        // Ears
        val leftEar = Path().apply {
            moveTo(36f, 38f)
            cubicTo(14f, 30f, 12f, 64f, 32f, 60f)
            cubicTo(36f, 58f, 38f, 49f, 36f, 38f)
            close()
        }
        val rightEar = Path().apply {
            moveTo(64f, 38f)
            cubicTo(86f, 30f, 88f, 64f, 68f, 60f)
            cubicTo(64f, 58f, 62f, 49f, 64f, 38f)
            close()
        }
        canvas.drawPath(leftEar, stroke)
        canvas.drawPath(rightEar, stroke)
        // Head outline & stylized trunk
        val headTrunk = Path().apply {
            moveTo(34f, 35f)
            quadTo(50f, 29f, 66f, 35f)
            moveTo(46f, 48f)
            cubicTo(45f, 62f, 40f, 75f, 52f, 81f)
            cubicTo(60f, 85f, 66f, 77f, 60f, 72f)
            cubicTo(56f, 69f, 52f, 73f, 55f, 76f)
        }
        stroke.strokeWidth = 5.2f
        canvas.drawPath(headTrunk, stroke)
        stroke.strokeWidth = 3.6f
        // Eyes
        canvas.drawCircle(42f, 44f, 2.3f, fill)
        canvas.drawCircle(58f, 44f, 2.3f, fill)
        // Tusk accents
        val tusk = Path().apply {
            moveTo(41f, 58f); lineTo(34f, 66f)
            moveTo(59f, 58f); lineTo(63f, 63f)
        }
        canvas.drawPath(tusk, stroke)
        // Lotus pedestal base
        val lotus = Path().apply {
            moveTo(26f, 88f)
            quadTo(50f, 78f, 74f, 88f)
            quadTo(50f, 94f, 26f, 88f)
            close()
        }
        canvas.drawPath(lotus, fill)
    }

    private fun drawSwastika(canvas: Canvas, fill: Paint, stroke: Paint) {
        val sp = Paint(stroke).apply {
            strokeWidth = 10.5f
            strokeCap = Paint.Cap.SQUARE
        }
        val p = Path().apply {
            // Vertical arm
            moveTo(50f, 18f); lineTo(50f, 82f)
            // Horizontal arm
            moveTo(18f, 50f); lineTo(82f, 50f)
            // Top right turn
            moveTo(50f, 18f); lineTo(84f, 18f)
            // Bottom left turn
            moveTo(50f, 82f); lineTo(16f, 82f)
            // Right bottom turn
            moveTo(82f, 50f); lineTo(82f, 84f)
            // Left top turn
            moveTo(18f, 50f); lineTo(18f, 16f)
        }
        canvas.drawPath(p, sp)
        // Four sacred dots (Bindus)
        canvas.drawCircle(34f, 34f, 5.2f, fill)
        canvas.drawCircle(66f, 34f, 5.2f, fill)
        canvas.drawCircle(34f, 66f, 5.2f, fill)
        canvas.drawCircle(66f, 66f, 5.2f, fill)
    }

    private fun drawKalash(canvas: Canvas, fill: Paint, stroke: Paint, thin: Paint) {
        // Coconut top
        canvas.drawOval(RectF(39f, 12f, 61f, 34f), fill)
        // Mango leaves fanning left & right
        val leaves = Path().apply {
            moveTo(41f, 32f); quadTo(18f, 16f, 12f, 36f); quadTo(28f, 32f, 41f, 38f); close()
            moveTo(59f, 32f); quadTo(82f, 16f, 88f, 36f); quadTo(72f, 32f, 59f, 38f); close()
            moveTo(43f, 28f); quadTo(28f, 8f, 24f, 22f); quadTo(35f, 24f, 44f, 34f); close()
            moveTo(57f, 28f); quadTo(72f, 8f, 76f, 22f); quadTo(65f, 24f, 56f, 34f); close()
        }
        canvas.drawPath(leaves, fill)
        // Neck rim
        canvas.drawRoundRect(RectF(33f, 36f, 67f, 44f), 4f, 4f, fill)
        // Pot body
        val pot = Path().apply {
            moveTo(36f, 44f)
            cubicTo(14f, 58f, 18f, 88f, 38f, 90f)
            lineTo(62f, 90f)
            cubicTo(82f, 88f, 86f, 58f, 64f, 44f)
            close()
        }
        canvas.drawPath(pot, stroke)
        // Ornamental belly band
        canvas.drawLine(25f, 64f, 75f, 64f, thin)
        canvas.drawLine(26f, 70f, 74f, 70f, thin)
        // Tiny swastika mark on pot
        val mini = Paint(stroke).apply { strokeWidth = 2.6f }
        canvas.drawLine(50f, 50f, 50f, 60f, mini)
        canvas.drawLine(45f, 55f, 55f, 55f, mini)
        canvas.drawLine(50f, 50f, 56f, 50f, mini)
        canvas.drawLine(50f, 60f, 44f, 60f, mini)
        // Base ring
        canvas.drawRoundRect(RectF(32f, 88f, 68f, 94f), 3f, 3f, fill)
    }

    private fun drawOm(canvas: Canvas, fill: Paint, stroke: Paint) {
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = fill.color
            alpha = fill.alpha
            textAlign = Paint.Align.CENTER
            textSize = 72f
            isFakeBoldText = true
        }
        canvas.drawCircle(50f, 50f, 45f, stroke)
        canvas.drawText("ॐ", 50f, 73f, textPaint)
    }

    private fun drawRoyalCorner(canvas: Canvas, fill: Paint, stroke: Paint, thin: Paint) {
        // Double L-border anchored top-left
        canvas.drawLine(6f, 6f, 94f, 6f, stroke)
        canvas.drawLine(6f, 6f, 6f, 94f, stroke)
        canvas.drawLine(14f, 14f, 80f, 14f, thin)
        canvas.drawLine(14f, 14f, 14f, 80f, thin)
        // Ornamental corner medallion
        canvas.drawCircle(24f, 24f, 10f, fill)
        val innerWhite = Paint(fill).apply { color = if (fill.color == Color.WHITE) Color.BLACK else Color.WHITE }
        canvas.drawCircle(24f, 24f, 5f, innerWhite)
        canvas.drawCircle(24f, 24f, 2.5f, fill)
        // Scrolling paisley curls along arms
        val scroll = Path().apply {
            moveTo(36f, 22f); cubicTo(52f, 16f, 60f, 32f, 46f, 32f)
            moveTo(22f, 36f); cubicTo(16f, 52f, 32f, 60f, 32f, 46f)
            moveTo(58f, 18f); quadTo(74f, 28f, 88f, 14f)
            moveTo(18f, 58f); quadTo(28f, 74f, 14f, 88f)
        }
        canvas.drawPath(scroll, stroke)
        // Diamond finials
        drawDiamond(canvas, 92f, 10f, 5f, fill)
        drawDiamond(canvas, 10f, 92f, 5f, fill)
    }

    private fun drawPaisleyCorner(canvas: Canvas, fill: Paint, stroke: Paint, thin: Paint) {
        val mainPaisley = Path().apply {
            moveTo(16f, 16f)
            cubicTo(48f, 10f, 68f, 36f, 48f, 52f)
            cubicTo(30f, 66f, 10f, 48f, 16f, 16f)
            close()
        }
        canvas.drawPath(mainPaisley, stroke)
        canvas.drawCircle(34f, 34f, 9f, fill)
        // Top & left curling tendrils
        val tendrils = Path().apply {
            moveTo(6f, 6f); lineTo(92f, 6f)
            moveTo(6f, 6f); lineTo(6f, 92f)
            moveTo(52f, 18f); quadTo(78f, 22f, 84f, 6f)
            moveTo(18f, 52f); quadTo(22f, 78f, 6f, 84f)
        }
        canvas.drawPath(tendrils, thin)
        canvas.drawCircle(72f, 16f, 3.5f, fill)
        canvas.drawCircle(16f, 72f, 3.5f, fill)
        canvas.drawCircle(86f, 12f, 2.5f, fill)
        canvas.drawCircle(12f, 86f, 2.5f, fill)
    }

    private fun drawFloralCorner(canvas: Canvas, fill: Paint, stroke: Paint, thin: Paint) {
        canvas.drawLine(8f, 8f, 92f, 8f, stroke)
        canvas.drawLine(8f, 8f, 8f, 92f, stroke)
        // 8-petal rosette
        for (i in 0 until 8) {
            canvas.save()
            canvas.rotate(i * 45f, 26f, 26f)
            canvas.drawOval(RectF(22f, 10f, 30f, 24f), stroke)
            canvas.restore()
        }
        canvas.drawCircle(26f, 26f, 5.5f, fill)
        // Side leaf sprigs
        val leaves = Path().apply {
            moveTo(46f, 14f); quadTo(62f, 26f, 78f, 14f); quadTo(62f, 6f, 46f, 14f)
            moveTo(14f, 46f); quadTo(26f, 62f, 14f, 78f); quadTo(6f, 62f, 14f, 46f)
        }
        canvas.drawPath(leaves, fill)
        canvas.drawCircle(88f, 16f, 4f, thin)
        canvas.drawCircle(16f, 88f, 4f, thin)
    }

    private fun drawLotusBorder(canvas: Canvas, fill: Paint, stroke: Paint, thin: Paint) {
        canvas.drawLine(0f, 12f, 100f, 12f, stroke)
        canvas.drawLine(0f, 88f, 100f, 88f, stroke)
        val centers = listOf(16.5f, 50f, 83.5f)
        centers.forEach { cx ->
            val petal = Path().apply {
                moveTo(cx, 20f)
                quadTo(cx + 12f, 48f, cx, 78f)
                quadTo(cx - 12f, 48f, cx, 20f)
                close()
            }
            canvas.drawPath(petal, fill)
            canvas.drawCircle(cx - 14f, 50f, 4f, thin)
            canvas.drawCircle(cx + 14f, 50f, 4f, thin)
        }
    }

    private fun drawChainBorder(canvas: Canvas, fill: Paint, stroke: Paint, thin: Paint) {
        canvas.drawLine(0f, 14f, 100f, 14f, thin)
        canvas.drawLine(0f, 86f, 100f, 86f, thin)
        for (i in 0 until 5) {
            val cx = 10f + i * 20f
            drawDiamond(canvas, cx, 50f, 11f, stroke)
            canvas.drawCircle(cx, 50f, 3.6f, fill)
        }
    }

    private fun drawLotusDivider(canvas: Canvas, fill: Paint, stroke: Paint, thin: Paint) {
        canvas.drawLine(2f, 50f, 36f, 50f, stroke)
        canvas.drawLine(64f, 50f, 98f, 50f, stroke)
        canvas.drawCircle(36f, 50f, 3.2f, fill)
        canvas.drawCircle(64f, 50f, 3.2f, fill)
        drawDiamond(canvas, 50f, 50f, 18f, stroke)
        drawDiamond(canvas, 50f, 50f, 9f, fill)
        canvas.drawLine(14f, 38f, 28f, 38f, thin)
        canvas.drawLine(72f, 62f, 86f, 62f, thin)
    }

    private fun drawShahnai(canvas: Canvas, fill: Paint, stroke: Paint, thin: Paint) {
        // Two crossed royal shahnai trumpets
        val drawOne = { angle: Float ->
            canvas.save()
            canvas.rotate(angle, 50f, 50f)
            val horn = Path().apply {
                moveTo(10f, 47f)
                lineTo(72f, 43f)
                lineTo(90f, 30f)
                lineTo(90f, 70f)
                lineTo(72f, 57f)
                lineTo(10f, 53f)
                close()
            }
            canvas.drawPath(horn, stroke)
            canvas.drawOval(RectF(86f, 30f, 94f, 70f), fill)
            canvas.drawCircle(34f, 50f, 2.2f, fill)
            canvas.drawCircle(44f, 50f, 2.2f, fill)
            canvas.drawCircle(54f, 50f, 2.2f, fill)
            canvas.restore()
        }
        drawOne(-22f)
        drawOne(22f)
        canvas.drawCircle(50f, 50f, 5f, fill)
        canvas.drawLine(50f, 55f, 50f, 76f, thin)
        drawDiamond(canvas, 50f, 80f, 5f, fill)
    }

    private fun drawDoli(canvas: Canvas, fill: Paint, stroke: Paint, thin: Paint) {
        // Carrying bamboo pole
        canvas.drawLine(4f, 40f, 96f, 40f, stroke)
        // Curved canopy roof
        val roof = Path().apply {
            moveTo(22f, 40f)
            cubicTo(30f, 14f, 70f, 14f, 78f, 40f)
            close()
        }
        canvas.drawPath(roof, fill)
        // Crown finial
        canvas.drawCircle(50f, 12f, 4.5f, fill)
        // Cabin box with curtains
        canvas.drawRect(RectF(26f, 40f, 74f, 78f), stroke)
        val curtainLeft = Path().apply {
            moveTo(28f, 42f); quadTo(42f, 56f, 28f, 74f); close()
        }
        val curtainRight = Path().apply {
            moveTo(72f, 42f); quadTo(58f, 56f, 72f, 74f); close()
        }
        canvas.drawPath(curtainLeft, fill)
        canvas.drawPath(curtainRight, fill)
        // Bottom tassel rail
        canvas.drawLine(20f, 78f, 80f, 78f, stroke)
        for (x in listOf(28f, 39f, 50f, 61f, 72f)) {
            canvas.drawLine(x, 78f, x, 88f, thin)
            canvas.drawCircle(x, 89f, 2.2f, fill)
        }
    }

    private fun drawCouple(canvas: Canvas, fill: Paint, stroke: Paint, thin: Paint) {
        // Ceremonial arch around couple
        val arch = Path().apply {
            moveTo(10f, 90f)
            lineTo(10f, 44f)
            quadTo(50f, -2f, 90f, 44f)
            lineTo(90f, 90f)
        }
        canvas.drawPath(arch, thin)
        // Groom (Left) with Safa turban
        canvas.drawCircle(36f, 34f, 9f, fill)
        val safa = Path().apply {
            moveTo(25f, 32f); quadTo(36f, 16f, 47f, 30f); close()
        }
        canvas.drawPath(safa, fill)
        val groomBody = Path().apply {
            moveTo(24f, 46f)
            lineTo(48f, 46f)
            lineTo(51f, 86f)
            lineTo(22f, 86f)
            close()
        }
        canvas.drawPath(groomBody, fill)
        // Bride (Right) with veil & flared lehenga
        canvas.drawCircle(64f, 37f, 8f, fill)
        val brideBody = Path().apply {
            moveTo(54f, 48f)
            lineTo(74f, 48f)
            lineTo(84f, 86f)
            lineTo(48f, 86f)
            close()
        }
        canvas.drawPath(brideBody, fill)
        // Garland arc between them
        val garland = Path().apply {
            moveTo(42f, 48f)
            quadTo(50f, 64f, 58f, 48f)
        }
        canvas.drawPath(garland, stroke)
        // Floor line
        canvas.drawLine(8f, 88f, 92f, 88f, stroke)
    }

    private fun drawOrnamentalFrame(canvas: Canvas, fill: Paint, stroke: Paint, thin: Paint) {
        canvas.drawRoundRect(RectF(6f, 8f, 94f, 92f), 8f, 8f, stroke)
        canvas.drawRoundRect(RectF(12f, 14f, 88f, 86f), 5f, 5f, thin)
        // Corner diamonds
        drawDiamond(canvas, 8f, 10f, 5f, fill)
        drawDiamond(canvas, 92f, 10f, 5f, fill)
        drawDiamond(canvas, 8f, 90f, 5f, fill)
        drawDiamond(canvas, 92f, 90f, 5f, fill)
        // Top & bottom center crest
        drawDiamond(canvas, 50f, 8f, 6f, fill)
        drawDiamond(canvas, 50f, 92f, 6f, fill)
    }

    private fun drawArchFrame(canvas: Canvas, fill: Paint, stroke: Paint, thin: Paint) {
        val outer = Path().apply {
            moveTo(8f, 92f)
            lineTo(8f, 36f)
            cubicTo(8f, 14f, 34f, 18f, 50f, 6f)
            cubicTo(66f, 18f, 92f, 14f, 92f, 36f)
            lineTo(92f, 92f)
            close()
        }
        canvas.drawPath(outer, stroke)
        val inner = Path().apply {
            moveTo(15f, 85f)
            lineTo(15f, 39f)
            cubicTo(15f, 22f, 37f, 24f, 50f, 14f)
            cubicTo(63f, 24f, 85f, 22f, 85f, 39f)
            lineTo(85f, 85f)
            close()
        }
        canvas.drawPath(inner, thin)
        canvas.drawCircle(50f, 6f, 3.8f, fill)
        drawDiamond(canvas, 12f, 92f, 4f, fill)
        drawDiamond(canvas, 88f, 92f, 4f, fill)
    }

    private fun drawDiamond(canvas: Canvas, cx: Float, cy: Float, r: Float, paint: Paint) {
        val p = Path().apply {
            moveTo(cx, cy - r)
            lineTo(cx + r, cy)
            lineTo(cx, cy + r)
            lineTo(cx - r, cy)
            close()
        }
        canvas.drawPath(p, paint)
    }

    fun getOrbitPoints(count: Int, cx: Float, cy: Float, r: Float): List<Pair<Float, Float>> =
        (0 until count).map { i ->
            val a = 2.0 * PI * i / count
            (cx + r * cos(a)).toFloat() to (cy + r * sin(a)).toFloat()
        }
}
