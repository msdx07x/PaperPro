package com.example.data

import java.util.UUID
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

const val MM_TO_PT = 72.0 / 25.4 // Exact PDF conversion: 1 mm = 2.83464567 pt
const val A4_SHORT_MM = 210.0f
const val A4_LONG_MM = 297.0f

enum class PageOrientation(val label: String) {
    PORTRAIT("Portrait (210×297 mm)"),
    LANDSCAPE("Landscape (297×210 mm)");

    val widthMm: Float get() = if (this == PORTRAIT) A4_SHORT_MM else A4_LONG_MM
    val heightMm: Float get() = if (this == PORTRAIT) A4_LONG_MM else A4_SHORT_MM
}

enum class FoldType(val label: String) {
    NONE("No Fold"),
    TWO_PART("2-Part Fold"),
    THREE_PART("3-Part Fold")
}

enum class FoldDirection(val label: String) {
    VERTICAL("Left / Right"),
    HORIZONTAL("Top / Bottom")
}

data class FoldConfig(
    val type: FoldType = FoldType.NONE,
    val direction: FoldDirection = FoldDirection.VERTICAL,
    val gapMm: Float = 12.7f // 0.5 inch default PageMaker fold gap
)

data class NoPrintZone(
    val id: String = UUID.randomUUID().toString(),
    val leftCm: Float,   // a
    val rightCm: Float,  // b
    val topCm: Float,    // c
    val bottomCm: Float, // d
    val label: String = ""
) {
    fun rectOnCard(cardX: Float, cardY: Float, cardW: Float, cardH: Float): RectMm {
        val zx = cardX + (leftCm * 10f)
        val zy = cardY + (topCm * 10f)
        val zw = cardW - ((leftCm + rightCm) * 10f)
        val zh = cardH - ((topCm + bottomCm) * 10f)
        return RectMm(zx, zy, zw, zh)
    }

    val displayTag: String
        get() {
            val fmt = { v: Float ->
                if (v == v.toInt().toFloat()) v.toInt().toString() else String.format("%.1f", v)
            }
            return "NO PRINT (${fmt(leftCm)},${fmt(rightCm)},${fmt(topCm)},${fmt(bottomCm)})"
        }
}

data class RectMm(
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float
) {
    val right: Float get() = x + w
    val bottom: Float get() = y + h
    val centerX: Float get() = x + w / 2f
    val centerY: Float get() = y + h / 2f

    fun intersects(other: RectMm): Boolean {
        val eps = 0.05f
        return x < other.right - eps &&
            right > other.x + eps &&
            y < other.bottom - eps &&
            bottom > other.y + eps
    }
}

enum class TextAlignMode(val label: String) {
    LEFT("Left"),
    CENTER("Center"),
    RIGHT("Right")
}

enum class ShapeKind(val label: String) {
    RECTANGLE("Rectangle"),
    ROUNDED_PILL("Pill Banner"),
    CIRCLE("Circle"),
    OVAL("Oval"),
    DIAMOND("Diamond Badge")
}

enum class LineStyle(val label: String) {
    SOLID("Solid"),
    DASHED("Dashed"),
    DOTTED("Dotted"),
    DOUBLE("Double")
}

enum class ClipartSource {
    BUILTIN,
    CUSTOM_RASTER,
    CUSTOM_SVG
}

sealed interface DesignElement {
    val id: String
    val name: String
    val xMm: Float
    val yMm: Float
    val widthMm: Float
    val heightMm: Float
    val rotationDeg: Float
    val isLocked: Boolean
    val isVisible: Boolean
    val opacity: Float
    val groupId: String?

    fun withPosition(newX: Float, newY: Float): DesignElement
    fun withSize(newW: Float, newH: Float): DesignElement
    fun withRotation(deg: Float): DesignElement
    fun withLocked(locked: Boolean): DesignElement
    fun withVisible(visible: Boolean): DesignElement
    fun withName(newName: String): DesignElement
    fun withOpacity(newOpacity: Float): DesignElement
    fun withGroupId(newGroupId: String?): DesignElement
    fun duplicateWithOffset(offsetMm: Float = 4f): DesignElement

    fun boundsMm(): RectMm {
        if (abs(rotationDeg % 360f) < 0.1f) {
            return RectMm(xMm, yMm, max(0.5f, widthMm), max(0.5f, heightMm))
        }
        val rad = Math.toRadians(rotationDeg.toDouble())
        val c = abs(cos(rad)).toFloat()
        val s = abs(sin(rad)).toFloat()
        val rw = widthMm * c + heightMm * s
        val rh = widthMm * s + heightMm * c
        val cx = xMm + widthMm / 2f
        val cy = yMm + heightMm / 2f
        return RectMm(cx - rw / 2f, cy - rh / 2f, max(0.5f, rw), max(0.5f, rh))
    }
}

data class TextElement(
    override val id: String = UUID.randomUUID().toString(),
    override val name: String = "Text Layer",
    override val xMm: Float,
    override val yMm: Float,
    override val widthMm: Float = 70f,
    override val heightMm: Float = 16f,
    override val rotationDeg: Float = 0f,
    override val isLocked: Boolean = false,
    override val isVisible: Boolean = true,
    override val opacity: Float = 1f,
    override val groupId: String? = null,
    val text: String = "॥ श्री गणेशाय नमः ॥",
    val fontKey: String = "rozha_one",
    val fontSizePt: Float = 18f,
    val fontWeight: Int = 700,
    val syntheticStrokePt: Float = 0f, // -0.3f thin to +2.0f bold outline
    val letterSpacingEm: Float = 0f,
    val lineHeightMult: Float = 1.25f,
    val colorArgb: Int = 0xFF000000.toInt(),
    val align: TextAlignMode = TextAlignMode.CENTER
) : DesignElement {
    override fun withPosition(newX: Float, newY: Float) = copy(xMm = newX, yMm = newY)
    override fun withSize(newW: Float, newH: Float) = copy(widthMm = max(6f, newW), heightMm = max(4f, newH))
    override fun withRotation(deg: Float) = copy(rotationDeg = normalizeAngle(deg))
    override fun withLocked(locked: Boolean) = copy(isLocked = locked)
    override fun withVisible(visible: Boolean) = copy(isVisible = visible)
    override fun withName(newName: String) = copy(name = newName)
    override fun withOpacity(newOpacity: Float) = copy(opacity = newOpacity.coerceIn(0.05f, 1f))
    override fun withGroupId(newGroupId: String?) = copy(groupId = newGroupId)
    override fun duplicateWithOffset(offsetMm: Float) = copy(
        id = UUID.randomUUID().toString(),
        name = "$name Copy",
        xMm = xMm + offsetMm,
        yMm = yMm + offsetMm,
        groupId = null
    )
}

data class ShapeElement(
    override val id: String = UUID.randomUUID().toString(),
    override val name: String = "Shape",
    override val xMm: Float,
    override val yMm: Float,
    override val widthMm: Float = 60f,
    override val heightMm: Float = 12f,
    override val rotationDeg: Float = 0f,
    override val isLocked: Boolean = false,
    override val isVisible: Boolean = true,
    override val opacity: Float = 1f,
    override val groupId: String? = null,
    val kind: ShapeKind = ShapeKind.ROUNDED_PILL,
    val fillArgb: Int = 0xFF000000.toInt(),
    val isFillTransparent: Boolean = false,
    val borderArgb: Int = 0xFF000000.toInt(),
    val borderThicknessPt: Float = 1.0f,
    val cornerRadiusMm: Float = 4.0f
) : DesignElement {
    override fun withPosition(newX: Float, newY: Float) = copy(xMm = newX, yMm = newY)
    override fun withSize(newW: Float, newH: Float) = copy(widthMm = max(2f, newW), heightMm = max(2f, newH))
    override fun withRotation(deg: Float) = copy(rotationDeg = normalizeAngle(deg))
    override fun withLocked(locked: Boolean) = copy(isLocked = locked)
    override fun withVisible(visible: Boolean) = copy(isVisible = visible)
    override fun withName(newName: String) = copy(name = newName)
    override fun withOpacity(newOpacity: Float) = copy(opacity = newOpacity.coerceIn(0.05f, 1f))
    override fun withGroupId(newGroupId: String?) = copy(groupId = newGroupId)
    override fun duplicateWithOffset(offsetMm: Float) = copy(
        id = UUID.randomUUID().toString(),
        name = "$name Copy",
        xMm = xMm + offsetMm,
        yMm = yMm + offsetMm,
        groupId = null
    )
}

data class LineElement(
    override val id: String = UUID.randomUUID().toString(),
    override val name: String = "Line",
    override val xMm: Float,
    override val yMm: Float,
    override val widthMm: Float = 80f,
    override val heightMm: Float = 3f,
    override val rotationDeg: Float = 0f,
    override val isLocked: Boolean = false,
    override val isVisible: Boolean = true,
    override val opacity: Float = 1f,
    override val groupId: String? = null,
    val style: LineStyle = LineStyle.SOLID,
    val colorArgb: Int = 0xFF000000.toInt(),
    val thicknessPt: Float = 1.2f
) : DesignElement {
    override fun withPosition(newX: Float, newY: Float) = copy(xMm = newX, yMm = newY)
    override fun withSize(newW: Float, newH: Float) = copy(widthMm = max(2f, newW), heightMm = max(1f, newH))
    override fun withRotation(deg: Float) = copy(rotationDeg = normalizeAngle(deg))
    override fun withLocked(locked: Boolean) = copy(isLocked = locked)
    override fun withVisible(visible: Boolean) = copy(isVisible = visible)
    override fun withName(newName: String) = copy(name = newName)
    override fun withOpacity(newOpacity: Float) = copy(opacity = newOpacity.coerceIn(0.05f, 1f))
    override fun withGroupId(newGroupId: String?) = copy(groupId = newGroupId)
    override fun duplicateWithOffset(offsetMm: Float) = copy(
        id = UUID.randomUUID().toString(),
        name = "$name Copy",
        xMm = xMm + offsetMm,
        yMm = yMm + offsetMm,
        groupId = null
    )
}

data class ClipartElement(
    override val id: String = UUID.randomUUID().toString(),
    override val name: String = "Clipart",
    override val xMm: Float,
    override val yMm: Float,
    override val widthMm: Float = 24f,
    override val heightMm: Float = 24f,
    override val rotationDeg: Float = 0f,
    override val isLocked: Boolean = false,
    override val isVisible: Boolean = true,
    override val opacity: Float = 1f,
    override val groupId: String? = null,
    val source: ClipartSource = ClipartSource.BUILTIN,
    val assetKey: String, // built-in id OR local file path
    val tintArgb: Int = 0xFF000000.toInt(),
    val flipHorizontal: Boolean = false,
    val flipVertical: Boolean = false,
    val invertColors: Boolean = false,
    val bwThreshold: Int = 140, // 0..255 for raster tracing
    val lockAspectRatio: Boolean = true,
    val tileCount: Int = 1, // >1 repeats motif cleanly without stretching
    val tileVertical: Boolean = false
) : DesignElement {
    override fun withPosition(newX: Float, newY: Float) = copy(xMm = newX, yMm = newY)
    override fun withSize(newW: Float, newH: Float) = copy(
        widthMm = max(3f, newW),
        heightMm = if (lockAspectRatio && widthMm > 0f && heightMm > 0f) {
            max(3f, newW * (heightMm / widthMm))
        } else {
            max(3f, newH)
        }
    )
    override fun withRotation(deg: Float) = copy(rotationDeg = normalizeAngle(deg))
    override fun withLocked(locked: Boolean) = copy(isLocked = locked)
    override fun withVisible(visible: Boolean) = copy(isVisible = visible)
    override fun withName(newName: String) = copy(name = newName)
    override fun withOpacity(newOpacity: Float) = copy(opacity = newOpacity.coerceIn(0.05f, 1f))
    override fun withGroupId(newGroupId: String?) = copy(groupId = newGroupId)
    override fun duplicateWithOffset(offsetMm: Float) = copy(
        id = UUID.randomUUID().toString(),
        name = "$name Copy",
        xMm = xMm + offsetMm,
        yMm = yMm + offsetMm,
        groupId = null
    )
}

fun normalizeAngle(deg: Float): Float {
    var d = deg % 360f
    if (d < 0f) d += 360f
    return d
}

data class CardDocument(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "Untitled Shadi Card",
    val orientation: PageOrientation = PageOrientation.LANDSCAPE,
    val cardWidthMm: Float = 200f,  // 20.0 cm
    val cardHeightMm: Float = 140f, // 14.0 cm
    val cardOffsetXMm: Float? = null, // null = auto-centered on A4
    val cardOffsetYMm: Float? = null,
    val printCardOuterBorder: Boolean = false,
    val cardBackgroundArgb: Int = 0xFFFFFFFF.toInt(),
    val printCalibrationBar: Boolean = true,
    val foldConfig: FoldConfig = FoldConfig(),
    val noPrintZones: List<NoPrintZone> = emptyList(),
    val elements: List<DesignElement> = emptyList(),
    val updatedAtMs: Long = System.currentTimeMillis()
) {
    val pageWidthMm: Float get() = orientation.widthMm
    val pageHeightMm: Float get() = orientation.heightMm
    val cardXMm: Float get() = cardOffsetXMm ?: ((pageWidthMm - cardWidthMm) / 2f)
    val cardYMm: Float get() = cardOffsetYMm ?: ((pageHeightMm - cardHeightMm) / 2f)

    val cardRectMm: RectMm get() = RectMm(cardXMm, cardYMm, cardWidthMm, cardHeightMm)

    fun noPrintRectsMm(): List<Pair<NoPrintZone, RectMm>> =
        noPrintZones.map { it to it.rectOnCard(cardXMm, cardYMm, cardWidthMm, cardHeightMm) }

    fun collidingElementIds(): Set<String> {
        if (noPrintZones.isEmpty()) return emptySet()
        val zones = noPrintRectsMm().map { it.second }
        val result = mutableSetOf<String>()
        for (el in elements) {
            if (!el.isVisible) continue
            val b = el.boundsMm()
            if (zones.any { it.intersects(b) }) {
                result.add(el.id)
            }
        }
        return result
    }

    fun foldGuidePositionsMm(): List<Float> {
        return when (foldConfig.type) {
            FoldType.NONE -> emptyList()
            FoldType.TWO_PART -> {
                if (foldConfig.direction == FoldDirection.VERTICAL) {
                    val mid = cardXMm + cardWidthMm / 2f
                    listOf(mid - foldConfig.gapMm / 2f, mid, mid + foldConfig.gapMm / 2f)
                } else {
                    val mid = cardYMm + cardHeightMm / 2f
                    listOf(mid - foldConfig.gapMm / 2f, mid, mid + foldConfig.gapMm / 2f)
                }
            }
            FoldType.THREE_PART -> {
                if (foldConfig.direction == FoldDirection.VERTICAL) {
                    val p1 = cardXMm + cardWidthMm / 3f
                    val p2 = cardXMm + (cardWidthMm * 2f) / 3f
                    listOf(
                        p1 - foldConfig.gapMm / 2f, p1, p1 + foldConfig.gapMm / 2f,
                        p2 - foldConfig.gapMm / 2f, p2, p2 + foldConfig.gapMm / 2f
                    )
                } else {
                    val p1 = cardYMm + cardHeightMm / 3f
                    val p2 = cardYMm + (cardHeightMm * 2f) / 3f
                    listOf(
                        p1 - foldConfig.gapMm / 2f, p1, p1 + foldConfig.gapMm / 2f,
                        p2 - foldConfig.gapMm / 2f, p2, p2 + foldConfig.gapMm / 2f
                    )
                }
            }
        }
    }
}

enum class HindiInputMode(val shortLabel: String, val fullLabel: String) {
    HINGLISH("हिं Phonetic", "Hinglish → हिंदी"),
    KEYPAD("अ Keypad", "On-Screen Varnamala"),
    DIRECT("EN Direct", "Direct Keyboard")
}

enum class WorkspaceMode(val label: String) {
    PHONE("Phone"),
    LAPTOP("Laptop")
}

enum class ActiveTool {
    SELECT,
    TEXT
}

data class SnapGuide(
    val isVertical: Boolean,
    val positionMm: Float
)

data class UndoStack<T>(
    private val past: List<T> = emptyList(),
    private val future: List<T> = emptyList(),
    private val maxSteps: Int = 60
) {
    val canUndo: Boolean get() = past.isNotEmpty()
    val canRedo: Boolean get() = future.isNotEmpty()
    val undoCount: Int get() = past.size

    fun push(current: T): UndoStack<T> {
        val nextPast = (past + current).takeLast(maxSteps)
        return UndoStack(past = nextPast, future = emptyList(), maxSteps = maxSteps)
    }

    fun undo(current: T): Pair<T, UndoStack<T>>? {
        if (past.isEmpty()) return null
        val prev = past.last()
        return prev to UndoStack(past.dropLast(1), future + current, maxSteps)
    }

    fun redo(current: T): Pair<T, UndoStack<T>>? {
        if (future.isEmpty()) return null
        val next = future.last()
        return next to UndoStack(past + current, future.dropLast(1), maxSteps)
    }

    fun clear(): UndoStack<T> = UndoStack(maxSteps = maxSteps)
}
