package com.example.engine

import com.example.data.CardDocument
import com.example.data.ClipartElement
import com.example.data.ClipartSource
import com.example.data.DesignElement
import com.example.data.LineElement
import com.example.data.LineStyle
import com.example.data.ShapeElement
import com.example.data.ShapeKind
import com.example.data.TextAlignMode
import com.example.data.TextElement
import java.util.UUID

data class WeddingSnippet(
    val id: String,
    val title: String,
    val subtitle: String,
    val previewDevanagari: String,
    val buildElements: (doc: CardDocument) -> List<DesignElement>
)

/**
 * Module 9: Ready-Made Hindi Wedding Matter Snippets.
 * Every inserted snippet expands into fully independent, permanently editable layers!
 */
object WeddingSnippets {

    val all: List<WeddingSnippet> = listOf(
        WeddingSnippet(
            id = "mangalik_ganesh",
            title = "Mangalik Heading",
            subtitle = "Ganesh Ji + ॥ श्री गणेशाय नमः ॥",
            previewDevanagari = "॥ श्री गणेशाय नमः ॥",
            buildElements = { doc ->
                val cx = doc.cardXMm + doc.cardWidthMm / 2f
                val top = doc.cardYMm + 8f
                val grp = UUID.randomUUID().toString()
                listOf(
                    ClipartElement(
                        name = "Ganesh Emblem",
                        xMm = cx - 9f,
                        yMm = top,
                        widthMm = 18f,
                        heightMm = 20f,
                        groupId = grp,
                        source = ClipartSource.BUILTIN,
                        assetKey = "ganesh_royal"
                    ),
                    TextElement(
                        name = "Shree Ganeshay Namah",
                        xMm = cx - 42f,
                        yMm = top + 20f,
                        widthMm = 84f,
                        heightMm = 10f,
                        groupId = grp,
                        text = "॥ श्री गणेशाय नमः ॥",
                        fontKey = "rozha_one",
                        fontSizePt = 16f,
                        fontWeight = 700,
                        align = TextAlignMode.CENTER
                    )
                )
            }
        ),
        WeddingSnippet(
            id = "vakratunda_shloka",
            title = "Vakratunda Shloka",
            subtitle = "Traditional 2-line Ganesh invocation",
            previewDevanagari = "वक्रतुण्ड महाकाय सूर्यकोटि समप्रभ...",
            buildElements = { doc ->
                val cx = doc.cardXMm + doc.cardWidthMm / 2f
                val top = doc.cardYMm + 14f
                listOf(
                    TextElement(
                        name = "Vakratunda Shloka",
                        xMm = cx - 64f,
                        yMm = top,
                        widthMm = 128f,
                        heightMm = 16f,
                        text = "॥ वक्रतुण्ड महाकाय सूर्यकोटि समप्रभ ।\nनिर्विघ्नं कुरु मे देव सर्वकार्येषु सर्वदा ॥",
                        fontKey = "tiro_devanagari",
                        fontSizePt = 10.5f,
                        fontWeight = 600,
                        lineHeightMult = 1.35f,
                        align = TextAlignMode.CENTER
                    )
                )
            }
        ),
        WeddingSnippet(
            id = "vaivahik_karyakram_4date",
            title = "वैवाहिक कार्यक्रम (4-Date Block)",
            subtitle = "Black pill banner + 4 aligned date frames",
            previewDevanagari = "तिलक • मड़वा • विवाह • विदाई",
            buildElements = { doc ->
                val cx = doc.cardXMm + doc.cardWidthMm / 2f
                val top = doc.cardYMm + 34f
                val totalW = (doc.cardWidthMm - 20f).coerceAtMost(160f)
                val gap = 4f
                val boxW = (totalW - gap * 3f) / 4f
                val startX = cx - totalW / 2f
                val grp = UUID.randomUUID().toString()

                val items = mutableListOf<DesignElement>()
                // Black rounded pill heading banner
                items.add(
                    ShapeElement(
                        name = "Program Pill Banner",
                        xMm = cx - 34f,
                        yMm = top,
                        widthMm = 68f,
                        heightMm = 10f,
                        groupId = grp,
                        kind = ShapeKind.ROUNDED_PILL,
                        fillArgb = 0xFF000000.toInt(),
                        borderArgb = 0xFF000000.toInt(),
                        borderThicknessPt = 0.8f,
                        cornerRadiusMm = 5f
                    )
                )
                items.add(
                    TextElement(
                        name = "Program Heading Text",
                        xMm = cx - 32f,
                        yMm = top + 1.2f,
                        widthMm = 64f,
                        heightMm = 8f,
                        groupId = grp,
                        text = "वैवाहिक कार्यक्रम",
                        fontKey = "yatra_one",
                        fontSizePt = 14f,
                        fontWeight = 700,
                        colorArgb = 0xFFFFFFFF.toInt(),
                        align = TextAlignMode.CENTER
                    )
                )

                val events = listOf(
                    "शुभ तिलक" to "14 फरवरी 2026\nसायं 5:00 बजे",
                    "शुभ मड़वा / हल्दी" to "16 फरवरी 2026\nप्रातः 10:00 बजे",
                    "शुभ विवाह" to "17 फरवरी 2026\nसायं 7:00 बजे",
                    "विदाई / प्रीतिभोज" to "18 फरवरी 2026\nप्रातः 9:00 बजे"
                )
                events.forEachIndexed { idx, (label, dateStr) ->
                    val bx = startX + idx * (boxW + gap)
                    val by = top + 14f
                    items.add(
                        ClipartElement(
                            name = "Date Frame ${idx + 1}",
                            xMm = bx,
                            yMm = by,
                            widthMm = boxW,
                            heightMm = 26f,
                            groupId = grp,
                            source = ClipartSource.BUILTIN,
                            assetKey = "frame_ornamental",
                            lockAspectRatio = false
                        )
                    )
                    items.add(
                        TextElement(
                            name = label,
                            xMm = bx + 2f,
                            yMm = by + 3.5f,
                            widthMm = boxW - 4f,
                            heightMm = 8f,
                            groupId = grp,
                            text = label,
                            fontKey = "eczar",
                            fontSizePt = 9.5f,
                            fontWeight = 700,
                            align = TextAlignMode.CENTER
                        )
                    )
                    items.add(
                        TextElement(
                            name = "$label Date",
                            xMm = bx + 2f,
                            yMm = by + 11.5f,
                            widthMm = boxW - 4f,
                            heightMm = 12f,
                            groupId = grp,
                            text = dateStr,
                            fontKey = "noto_sans_dev",
                            fontSizePt = 7.5f,
                            fontWeight = 500,
                            lineHeightMult = 1.3f,
                            align = TextAlignMode.CENTER
                        )
                    )
                }
                items
            }
        ),
        WeddingSnippet(
            id = "bride_groom_block",
            title = "Bride & Groom Block",
            subtitle = "Two-column चिरंजीवी एवं आयुष्मती",
            previewDevanagari = "चि. वर  संग  आयु. वधू",
            buildElements = { doc ->
                val cx = doc.cardXMm + doc.cardWidthMm / 2f
                val top = doc.cardYMm + 52f
                val grp = UUID.randomUUID().toString()
                listOf(
                    TextElement(
                        name = "Groom Details",
                        xMm = cx - 72f,
                        yMm = top,
                        widthMm = 60f,
                        heightMm = 32f,
                        groupId = grp,
                        text = "चिरंजीवी\nअमित कुमार\n(सुपुत्र : श्री रमेश कुमार शर्मा)\nनिवास : मुख्य बाजार, नगर",
                        fontKey = "rozha_one",
                        fontSizePt = 11.5f,
                        lineHeightMult = 1.35f,
                        align = TextAlignMode.CENTER
                    ),
                    TextElement(
                        name = "Sang Connector",
                        xMm = cx - 12f,
                        yMm = top + 8f,
                        widthMm = 24f,
                        heightMm = 12f,
                        groupId = grp,
                        text = "संग",
                        fontKey = "amita",
                        fontSizePt = 15f,
                        fontWeight = 700,
                        align = TextAlignMode.CENTER
                    ),
                    TextElement(
                        name = "Bride Details",
                        xMm = cx + 12f,
                        yMm = top,
                        widthMm = 60f,
                        heightMm = 32f,
                        groupId = grp,
                        text = "आयुष्मती\nप्रिया कुमारी\n(सुपुत्री : श्री सुरेश प्रसाद गुप्ता)\nनिवास : स्टेशन रोड, नगर",
                        fontKey = "rozha_one",
                        fontSizePt = 11.5f,
                        lineHeightMult = 1.35f,
                        align = TextAlignMode.CENTER
                    ),
                    LineElement(
                        name = "Couple Divider",
                        xMm = cx - 50f,
                        yMm = top + 34f,
                        widthMm = 100f,
                        heightMm = 2f,
                        groupId = grp,
                        style = LineStyle.DOUBLE,
                        thicknessPt = 1.0f
                    )
                )
            }
        ),
        WeddingSnippet(
            id = "footer_family",
            title = "दर्शनाभिलाषी / विनीत Footer",
            subtitle = "Two-column hosts & well-wishers block",
            previewDevanagari = "दर्शनाभिलाषी • विनीत • स्वागताकांक्षी",
            buildElements = { doc ->
                val cx = doc.cardXMm + doc.cardWidthMm / 2f
                val bottom = doc.cardYMm + doc.cardHeightMm - 34f
                val grp = UUID.randomUUID().toString()
                listOf(
                    TextElement(
                        name = "Darshanabhilashi",
                        xMm = cx - 72f,
                        yMm = bottom,
                        widthMm = 68f,
                        heightMm = 24f,
                        groupId = grp,
                        text = "दर्शनाभिलाषी\nसमस्त परिवारजन, भाई एवं\nमित्रमंडली",
                        fontKey = "noto_serif_dev",
                        fontSizePt = 9.5f,
                        lineHeightMult = 1.3f,
                        align = TextAlignMode.CENTER
                    ),
                    TextElement(
                        name = "Vinit Swagatakankshi",
                        xMm = cx + 4f,
                        yMm = bottom,
                        widthMm = 68f,
                        heightMm = 24f,
                        groupId = grp,
                        text = "विनीत / स्वागताकांक्षी\nश्री राजेन्द्र प्रसाद एवं समस्त परिवार\nमो. 98765-43210",
                        fontKey = "noto_serif_dev",
                        fontSizePt = 9.5f,
                        lineHeightMult = 1.3f,
                        align = TextAlignMode.CENTER
                    )
                )
            }
        ),
        WeddingSnippet(
            id = "bal_manuhar",
            title = "बाल मनुहार (Cute Request)",
            subtitle = "Traditional kids invitation line",
            previewDevanagari = "मेले मामा/चाचा की शादी में जलूल से जलूल आना",
            buildElements = { doc ->
                val cx = doc.cardXMm + doc.cardWidthMm / 2f
                val bottom = doc.cardYMm + doc.cardHeightMm - 18f
                listOf(
                    TextElement(
                        name = "Bal Manuhar",
                        xMm = cx - 58f,
                        yMm = bottom,
                        widthMm = 116f,
                        heightMm = 12f,
                        text = "बाल मनुहार : मेले मामा / चाचा की शादी में जलूल से जलूल आना !",
                        fontKey = "kalam",
                        fontSizePt = 10f,
                        fontWeight = 600,
                        align = TextAlignMode.CENTER
                    )
                )
            }
        ),
        WeddingSnippet(
            id = "corner_border_set",
            title = "4-Corner Royal Borders",
            subtitle = "Auto-mirrored corners fitted to card",
            previewDevanagari = "┏  Royal Frame  ┓",
            buildElements = { doc ->
                val pad = 4f
                val s = 22f
                val x0 = doc.cardXMm + pad
                val y0 = doc.cardYMm + pad
                val x1 = doc.cardXMm + doc.cardWidthMm - pad - s
                val y1 = doc.cardYMm + doc.cardHeightMm - pad - s
                val grp = UUID.randomUUID().toString()
                listOf(
                    ClipartElement(
                        name = "Top-Left Corner", xMm = x0, yMm = y0, widthMm = s, heightMm = s,
                        groupId = grp, source = ClipartSource.BUILTIN, assetKey = "corner_royal"
                    ),
                    ClipartElement(
                        name = "Top-Right Corner", xMm = x1, yMm = y0, widthMm = s, heightMm = s,
                        groupId = grp, source = ClipartSource.BUILTIN, assetKey = "corner_royal",
                        flipHorizontal = true
                    ),
                    ClipartElement(
                        name = "Bottom-Left Corner", xMm = x0, yMm = y1, widthMm = s, heightMm = s,
                        groupId = grp, source = ClipartSource.BUILTIN, assetKey = "corner_royal",
                        flipVertical = true
                    ),
                    ClipartElement(
                        name = "Bottom-Right Corner", xMm = x1, yMm = y1, widthMm = s, heightMm = s,
                        groupId = grp, source = ClipartSource.BUILTIN, assetKey = "corner_royal",
                        flipHorizontal = true, flipVertical = true
                    ),
                )
            }
        )
    )

    /**
     * Starter card shown on first launch so the workspace immediately showcases
     * PagePro's precision A4 Shadi Card layout (all layers unlocked & editable!).
     */
    fun createStarterDocument(): CardDocument {
        val base = CardDocument(
            title = "Shubh Vivah — Royal Sample",
            cardWidthMm = 200f,
            cardHeightMm = 140f,
            printCalibrationBar = true
        )
        val cx = base.cardXMm + base.cardWidthMm / 2f
        val y0 = base.cardYMm
        val elements = mutableListOf<DesignElement>()

        // 4 Royal Corners
        elements.addAll(all.first { it.id == "corner_border_set" }.buildElements(base))

        // Ganesh Ji + Heading
        elements.add(
            ClipartElement(
                name = "Ganesh Ji Emblem",
                xMm = cx - 9f,
                yMm = y0 + 7f,
                widthMm = 18f,
                heightMm = 20f,
                source = ClipartSource.BUILTIN,
                assetKey = "ganesh_royal"
            )
        )
        elements.add(
            TextElement(
                name = "Mangalik Heading",
                xMm = cx - 44f,
                yMm = y0 + 27f,
                widthMm = 88f,
                heightMm = 10f,
                text = "॥ श्री गणेशाय नमः ॥",
                fontKey = "rozha_one",
                fontSizePt = 16f,
                fontWeight = 700,
                align = TextAlignMode.CENTER
            )
        )
        elements.add(
            ClipartElement(
                name = "Center Divider",
                xMm = cx - 26f,
                yMm = y0 + 37f,
                widthMm = 52f,
                heightMm = 7f,
                source = ClipartSource.BUILTIN,
                assetKey = "lotus_divider"
            )
        )
        // Vaivahik Karyakram Pill Banner
        elements.add(
            ShapeElement(
                name = "Program Pill Banner",
                xMm = cx - 34f,
                yMm = y0 + 47f,
                widthMm = 68f,
                heightMm = 10.5f,
                kind = ShapeKind.ROUNDED_PILL,
                fillArgb = 0xFF000000.toInt(),
                borderArgb = 0xFF000000.toInt(),
                borderThicknessPt = 0.6f,
                cornerRadiusMm = 5.2f
            )
        )
        elements.add(
            TextElement(
                name = "Program Title",
                xMm = cx - 31f,
                yMm = y0 + 48.2f,
                widthMm = 62f,
                heightMm = 8f,
                text = "वैवाहिक कार्यक्रम",
                fontKey = "yatra_one",
                fontSizePt = 14f,
                fontWeight = 700,
                colorArgb = 0xFFFFFFFF.toInt(),
                align = TextAlignMode.CENTER
            )
        )
        // 4 Event Boxes
        val events = listOf(
            "शुभ तिलक" to "14 फरवरी 2026\nसायं 5:00 बजे",
            "शुभ मड़वा" to "16 फरवरी 2026\nप्रातः 10:00 बजे",
            "शुभ विवाह" to "17 फरवरी 2026\nसायं 7:00 बजे",
            "विदाई / प्रीतिभोज" to "18 फरवरी 2026\nप्रातः 9:00 बजे"
        )
        val totalW = 162f
        val gap = 4f
        val bw = (totalW - gap * 3) / 4f
        val sx = cx - totalW / 2f
        events.forEachIndexed { idx, (title, dt) ->
            val bx = sx + idx * (bw + gap)
            elements.add(
                ClipartElement(
                    name = "Date Frame ${idx + 1}",
                    xMm = bx,
                    yMm = y0 + 62f,
                    widthMm = bw,
                    heightMm = 26f,
                    source = ClipartSource.BUILTIN,
                    assetKey = "frame_ornamental",
                    lockAspectRatio = false
                )
            )
            elements.add(
                TextElement(
                    name = title,
                    xMm = bx + 2f,
                    yMm = y0 + 66f,
                    widthMm = bw - 4f,
                    heightMm = 7f,
                    text = title,
                    fontKey = "eczar",
                    fontSizePt = 9.5f,
                    fontWeight = 700,
                    align = TextAlignMode.CENTER
                )
            )
            elements.add(
                TextElement(
                    name = "$title Date",
                    xMm = bx + 2f,
                    yMm = y0 + 73.5f,
                    widthMm = bw - 4f,
                    heightMm = 12f,
                    text = dt,
                    fontKey = "noto_sans_dev",
                    fontSizePt = 7.5f,
                    fontWeight = 500,
                    lineHeightMult = 1.3f,
                    align = TextAlignMode.CENTER
                )
            )
        }
        // Couple Name Line
        elements.add(
            TextElement(
                name = "Bride & Groom Names",
                xMm = cx - 68f,
                yMm = y0 + 96f,
                widthMm = 136f,
                heightMm = 14f,
                text = "चि. अमित कुमार   संग   आयु. प्रिया कुमारी",
                fontKey = "rozha_one",
                fontSizePt = 16.5f,
                fontWeight = 700,
                align = TextAlignMode.CENTER
            )
        )
        elements.add(
            TextElement(
                name = "Footer Line",
                xMm = cx - 62f,
                yMm = y0 + 114f,
                widthMm = 124f,
                heightMm = 12f,
                text = "विनीत : समस्त परिवारजन  •  मो. 98765-43210",
                fontKey = "noto_serif_dev",
                fontSizePt = 9.5f,
                align = TextAlignMode.CENTER
            )
        )

        return base.copy(elements = elements)
    }
}
