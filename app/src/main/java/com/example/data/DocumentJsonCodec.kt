package com.example.data

import org.json.JSONArray
import org.json.JSONObject

/**
 * Deterministic JSON codec for:
 *  - Auto-save drafts in Room
 *  - Full card & selected block Presets (.json export/import)
 *  - Embedded round-trip editable project payload inside exported PDFs
 */
object DocumentJsonCodec {

    private const val SCHEMA_VERSION = 1

    fun encodeDocument(doc: CardDocument): String {
        val root = JSONObject()
        root.put("schema", SCHEMA_VERSION)
        root.put("id", doc.id)
        root.put("title", doc.title)
        root.put("orientation", doc.orientation.name)
        root.put("cardWidthMm", doc.cardWidthMm.toDouble())
        root.put("cardHeightMm", doc.cardHeightMm.toDouble())
        if (doc.cardOffsetXMm != null) root.put("cardOffsetXMm", doc.cardOffsetXMm.toDouble())
        if (doc.cardOffsetYMm != null) root.put("cardOffsetYMm", doc.cardOffsetYMm.toDouble())
        root.put("printCardOuterBorder", doc.printCardOuterBorder)
        root.put("cardBackgroundArgb", doc.cardBackgroundArgb)
        root.put("printCalibrationBar", doc.printCalibrationBar)
        root.put("updatedAtMs", doc.updatedAtMs)

        val fold = JSONObject().apply {
            put("type", doc.foldConfig.type.name)
            put("direction", doc.foldConfig.direction.name)
            put("gapMm", doc.foldConfig.gapMm.toDouble())
        }
        root.put("foldConfig", fold)

        val zones = JSONArray()
        doc.noPrintZones.forEach { z ->
            zones.put(JSONObject().apply {
                put("id", z.id)
                put("leftCm", z.leftCm.toDouble())
                put("rightCm", z.rightCm.toDouble())
                put("topCm", z.topCm.toDouble())
                put("bottomCm", z.bottomCm.toDouble())
                put("label", z.label)
            })
        }
        root.put("noPrintZones", zones)

        root.put("elements", encodeElementsArray(doc.elements))
        return root.toString()
    }

    fun decodeDocument(json: String): CardDocument? {
        return runCatching {
            val root = JSONObject(json)
            val orientation = enumValueOrDefault(root.optString("orientation"), PageOrientation.LANDSCAPE)
            val foldObj = root.optJSONObject("foldConfig")
            val foldConfig = if (foldObj != null) {
                FoldConfig(
                    type = enumValueOrDefault(foldObj.optString("type"), FoldType.NONE),
                    direction = enumValueOrDefault(foldObj.optString("direction"), FoldDirection.VERTICAL),
                    gapMm = foldObj.optDouble("gapMm", 12.7).toFloat()
                )
            } else FoldConfig()

            val zonesArr = root.optJSONArray("noPrintZones") ?: JSONArray()
            val zones = mutableListOf<NoPrintZone>()
            for (i in 0 until zonesArr.length()) {
                val z = zonesArr.getJSONObject(i)
                zones.add(
                    NoPrintZone(
                        id = z.optString("id"),
                        leftCm = z.optDouble("leftCm", 0.0).toFloat(),
                        rightCm = z.optDouble("rightCm", 0.0).toFloat(),
                        topCm = z.optDouble("topCm", 0.0).toFloat(),
                        bottomCm = z.optDouble("bottomCm", 0.0).toFloat(),
                        label = z.optString("label", "")
                    )
                )
            }

            val elements = decodeElementsArray(root.optJSONArray("elements") ?: JSONArray())

            CardDocument(
                id = root.optString("id").ifBlank { java.util.UUID.randomUUID().toString() },
                title = root.optString("title", "Untitled Shadi Card"),
                orientation = orientation,
                cardWidthMm = root.optDouble("cardWidthMm", 200.0).toFloat(),
                cardHeightMm = root.optDouble("cardHeightMm", 140.0).toFloat(),
                cardOffsetXMm = if (root.has("cardOffsetXMm")) root.optDouble("cardOffsetXMm").toFloat() else null,
                cardOffsetYMm = if (root.has("cardOffsetYMm")) root.optDouble("cardOffsetYMm").toFloat() else null,
                printCardOuterBorder = root.optBoolean("printCardOuterBorder", false),
                cardBackgroundArgb = root.optInt("cardBackgroundArgb", 0xFFFFFFFF.toInt()),
                printCalibrationBar = root.optBoolean("printCalibrationBar", true),
                foldConfig = foldConfig,
                noPrintZones = zones,
                elements = elements,
                updatedAtMs = root.optLong("updatedAtMs", System.currentTimeMillis())
            )
        }.getOrNull()
    }

    fun encodeElements(elements: List<DesignElement>): String =
        JSONObject().apply {
            put("schema", SCHEMA_VERSION)
            put("kind", "BLOCK")
            put("elements", encodeElementsArray(elements))
        }.toString()

    fun decodeElements(json: String): List<DesignElement> {
        return runCatching {
            val root = JSONObject(json)
            decodeElementsArray(root.optJSONArray("elements") ?: JSONArray())
        }.getOrDefault(emptyList())
    }

    private fun encodeElementsArray(elements: List<DesignElement>): JSONArray {
        val arr = JSONArray()
        for (el in elements) {
            val o = JSONObject().apply {
                put("id", el.id)
                put("name", el.name)
                put("xMm", el.xMm.toDouble())
                put("yMm", el.yMm.toDouble())
                put("widthMm", el.widthMm.toDouble())
                put("heightMm", el.heightMm.toDouble())
                put("rotationDeg", el.rotationDeg.toDouble())
                put("isLocked", el.isLocked)
                put("isVisible", el.isVisible)
                put("opacity", el.opacity.toDouble())
                if (el.groupId != null) put("groupId", el.groupId)
            }
            when (el) {
                is TextElement -> {
                    o.put("type", "TEXT")
                    o.put("text", el.text)
                    o.put("fontKey", el.fontKey)
                    o.put("fontSizePt", el.fontSizePt.toDouble())
                    o.put("fontWeight", el.fontWeight)
                    o.put("syntheticStrokePt", el.syntheticStrokePt.toDouble())
                    o.put("letterSpacingEm", el.letterSpacingEm.toDouble())
                    o.put("lineHeightMult", el.lineHeightMult.toDouble())
                    o.put("colorArgb", el.colorArgb)
                    o.put("align", el.align.name)
                }
                is ShapeElement -> {
                    o.put("type", "SHAPE")
                    o.put("kind", el.kind.name)
                    o.put("fillArgb", el.fillArgb)
                    o.put("isFillTransparent", el.isFillTransparent)
                    o.put("borderArgb", el.borderArgb)
                    o.put("borderThicknessPt", el.borderThicknessPt.toDouble())
                    o.put("cornerRadiusMm", el.cornerRadiusMm.toDouble())
                }
                is LineElement -> {
                    o.put("type", "LINE")
                    o.put("style", el.style.name)
                    o.put("colorArgb", el.colorArgb)
                    o.put("thicknessPt", el.thicknessPt.toDouble())
                }
                is ClipartElement -> {
                    o.put("type", "CLIPART")
                    o.put("source", el.source.name)
                    o.put("assetKey", el.assetKey)
                    o.put("tintArgb", el.tintArgb)
                    o.put("flipHorizontal", el.flipHorizontal)
                    o.put("flipVertical", el.flipVertical)
                    o.put("invertColors", el.invertColors)
                    o.put("bwThreshold", el.bwThreshold)
                    o.put("lockAspectRatio", el.lockAspectRatio)
                    o.put("tileCount", el.tileCount)
                    o.put("tileVertical", el.tileVertical)
                }
            }
            arr.put(o)
        }
        return arr
    }

    private fun decodeElementsArray(arr: JSONArray): List<DesignElement> {
        val list = mutableListOf<DesignElement>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val id = o.optString("id").ifBlank { java.util.UUID.randomUUID().toString() }
            val name = o.optString("name", "Layer")
            val xMm = o.optDouble("xMm", 20.0).toFloat()
            val yMm = o.optDouble("yMm", 20.0).toFloat()
            val wMm = o.optDouble("widthMm", 40.0).toFloat()
            val hMm = o.optDouble("heightMm", 15.0).toFloat()
            val rot = o.optDouble("rotationDeg", 0.0).toFloat()
            val locked = o.optBoolean("isLocked", false)
            val visible = o.optBoolean("isVisible", true)
            val opacity = o.optDouble("opacity", 1.0).toFloat()
            val groupId = if (o.has("groupId")) o.optString("groupId").ifBlank { null } else null

            when (o.optString("type")) {
                "TEXT" -> list.add(
                    TextElement(
                        id = id, name = name, xMm = xMm, yMm = yMm, widthMm = wMm, heightMm = hMm,
                        rotationDeg = rot, isLocked = locked, isVisible = visible, opacity = opacity,
                        groupId = groupId,
                        text = o.optString("text", ""),
                        fontKey = o.optString("fontKey", "rozha_one"),
                        fontSizePt = o.optDouble("fontSizePt", 18.0).toFloat(),
                        fontWeight = o.optInt("fontWeight", 700),
                        syntheticStrokePt = o.optDouble("syntheticStrokePt", 0.0).toFloat(),
                        letterSpacingEm = o.optDouble("letterSpacingEm", 0.0).toFloat(),
                        lineHeightMult = o.optDouble("lineHeightMult", 1.25).toFloat(),
                        colorArgb = o.optInt("colorArgb", 0xFF000000.toInt()),
                        align = enumValueOrDefault(o.optString("align"), TextAlignMode.CENTER)
                    )
                )
                "SHAPE" -> list.add(
                    ShapeElement(
                        id = id, name = name, xMm = xMm, yMm = yMm, widthMm = wMm, heightMm = hMm,
                        rotationDeg = rot, isLocked = locked, isVisible = visible, opacity = opacity,
                        groupId = groupId,
                        kind = enumValueOrDefault(o.optString("kind"), ShapeKind.RECTANGLE),
                        fillArgb = o.optInt("fillArgb", 0xFF000000.toInt()),
                        isFillTransparent = o.optBoolean("isFillTransparent", false),
                        borderArgb = o.optInt("borderArgb", 0xFF000000.toInt()),
                        borderThicknessPt = o.optDouble("borderThicknessPt", 1.0).toFloat(),
                        cornerRadiusMm = o.optDouble("cornerRadiusMm", 3.0).toFloat()
                    )
                )
                "LINE" -> list.add(
                    LineElement(
                        id = id, name = name, xMm = xMm, yMm = yMm, widthMm = wMm, heightMm = hMm,
                        rotationDeg = rot, isLocked = locked, isVisible = visible, opacity = opacity,
                        groupId = groupId,
                        style = enumValueOrDefault(o.optString("style"), LineStyle.SOLID),
                        colorArgb = o.optInt("colorArgb", 0xFF000000.toInt()),
                        thicknessPt = o.optDouble("thicknessPt", 1.2).toFloat()
                    )
                )
                "CLIPART" -> list.add(
                    ClipartElement(
                        id = id, name = name, xMm = xMm, yMm = yMm, widthMm = wMm, heightMm = hMm,
                        rotationDeg = rot, isLocked = locked, isVisible = visible, opacity = opacity,
                        groupId = groupId,
                        source = enumValueOrDefault(o.optString("source"), ClipartSource.BUILTIN),
                        assetKey = o.optString("assetKey", "ganesh_royal"),
                        tintArgb = o.optInt("tintArgb", 0xFF000000.toInt()),
                        flipHorizontal = o.optBoolean("flipHorizontal", false),
                        flipVertical = o.optBoolean("flipVertical", false),
                        invertColors = o.optBoolean("invertColors", false),
                        bwThreshold = o.optInt("bwThreshold", 140),
                        lockAspectRatio = o.optBoolean("lockAspectRatio", true),
                        tileCount = o.optInt("tileCount", 1),
                        tileVertical = o.optBoolean("tileVertical", false)
                    )
                )
            }
        }
        return list
    }

    private inline fun <reified T : Enum<T>> enumValueOrDefault(raw: String, fallback: T): T =
        runCatching { enumValueOf<T>(raw) }.getOrDefault(fallback)
}
