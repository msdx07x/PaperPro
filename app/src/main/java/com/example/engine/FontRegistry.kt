package com.example.engine

import android.content.Context
import android.graphics.Typeface
import androidx.annotation.FontRes
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.CustomFontEntity
import java.io.File
import java.util.concurrent.ConcurrentHashMap

enum class FontCategory(val label: String) {
    HINDI_HEADING("Hindi Royal"),
    HINDI_BODY("Hindi Body"),
    ENGLISH("English"),
    CUSTOM("Custom .ttf")
}

data class FontDescriptor(
    val key: String,
    val displayName: String,
    val previewSample: String,
    val category: FontCategory,
    @FontRes val resId: Int? = null,
    val filePath: String? = null
)

object FontRegistry {
    private val typefaceCache = ConcurrentHashMap<String, Typeface>()

    val builtinFonts: List<FontDescriptor> = listOf(
        // Hindi Festive & Royal Headings
        FontDescriptor("rozha_one", "Rozha One", "॥ श्री गणेशाय नमः ॥", FontCategory.HINDI_HEADING, R.font.rozha_one),
        FontDescriptor("yatra_one", "Yatra One", "शुभ विवाह निमंत्रण", FontCategory.HINDI_HEADING, R.font.yatra_one),
        FontDescriptor("eczar", "Eczar", "वैवाहिक कार्यक्रम", FontCategory.HINDI_HEADING, R.font.eczar),
        FontDescriptor("khand", "Khand", "मांगलिक उत्सव", FontCategory.HINDI_HEADING, R.font.khand),
        FontDescriptor("amita", "Amita", "स्नेहिल आमंत्रण", FontCategory.HINDI_HEADING, R.font.amita),
        FontDescriptor("kalam", "Kalam", "दर्शनाभिलाषी", FontCategory.HINDI_HEADING, R.font.kalam),
        FontDescriptor("tiro_devanagari", "Tiro Devanagari", "चिरंजीवी एवं आयुष्मती", FontCategory.HINDI_HEADING, R.font.tiro_devanagari_hindi),
        FontDescriptor("modak", "Modak", "शुभ लग्न", FontCategory.HINDI_HEADING, R.font.modak),

        // Hindi Clean Body
        FontDescriptor("noto_sans_dev", "Noto Sans Devanagari", "दिनांक व समय : सायं 7 बजे", FontCategory.HINDI_BODY, R.font.noto_sans_devanagari),
        FontDescriptor("noto_serif_dev", "Noto Serif Devanagari", "सपरिवार सादर आमंत्रित हैं", FontCategory.HINDI_BODY, R.font.noto_serif_devanagari),
        FontDescriptor("hind", "Hind", "प्रीतिभोज एवं आशीर्वाद", FontCategory.HINDI_BODY, R.font.hind),
        FontDescriptor("mukta", "Mukta", "निवास स्थान एवं मार्ग", FontCategory.HINDI_BODY, R.font.mukta),
        FontDescriptor("poppins", "Poppins", "विनीत : समस्त परिवार", FontCategory.HINDI_BODY, R.font.poppins),

        // English Wedding Fonts
        FontDescriptor("great_vibes", "Great Vibes", "Wedding Invitation", FontCategory.ENGLISH, R.font.great_vibes),
        FontDescriptor("alex_brush", "Alex Brush", "Save The Date", FontCategory.ENGLISH, R.font.alex_brush),
        FontDescriptor("allura", "Allura", "With Best Compliments", FontCategory.ENGLISH, R.font.allura),
        FontDescriptor("dancing_script", "Dancing Script", "Royal Celebration", FontCategory.ENGLISH, R.font.dancing_script),
        FontDescriptor("playfair_display", "Playfair Display", "Shubh Vivah", FontCategory.ENGLISH, R.font.playfair_display),
        FontDescriptor("cinzel", "Cinzel", "CORDIALLY INVITES", FontCategory.ENGLISH, R.font.cinzel),
        FontDescriptor("cormorant_garamond", "Cormorant Garamond", "Reception & Dinner", FontCategory.ENGLISH, R.font.cormorant_garamond),
        FontDescriptor("montserrat", "Montserrat", "RSVP • FAMILY & FRIENDS", FontCategory.ENGLISH, R.font.montserrat),
    )

    private val customFontPaths = ConcurrentHashMap<String, String>()

    fun registerCustomFonts(list: List<CustomFontEntity>) {
        customFontPaths.clear()
        list.forEach { entity ->
            if (File(entity.filePath).exists()) {
                customFontPaths[entity.fontKey] = entity.filePath
            }
        }
    }

    fun getAllFonts(customFonts: List<CustomFontEntity>): List<FontDescriptor> {
        val custom = customFonts.map {
            FontDescriptor(
                key = it.fontKey,
                displayName = it.displayName,
                previewSample = if (it.isHindiLegacy) "Custom Legacy Font" else "आमंत्रण / Sample",
                category = FontCategory.CUSTOM,
                filePath = it.filePath
            )
        }
        return builtinFonts + custom
    }

    fun displayNameFor(fontKey: String, customFonts: List<CustomFontEntity>): String {
        return builtinFonts.firstOrNull { it.key == fontKey }?.displayName
            ?: customFonts.firstOrNull { it.fontKey == fontKey }?.displayName
            ?: "Rozha One"
    }

    fun resolveTypeface(context: Context, fontKey: String, weight: Int = 400): Typeface {
        val style = if (weight >= 650) Typeface.BOLD else Typeface.NORMAL
        val cacheKey = "${fontKey}_$style"
        typefaceCache[cacheKey]?.let { return it }

        val customPath = customFontPaths[fontKey]
        val base: Typeface = if (customPath != null && File(customPath).exists()) {
            runCatching { Typeface.createFromFile(customPath) }.getOrDefault(Typeface.SERIF)
        } else {
            val resId = builtinFonts.firstOrNull { it.key == fontKey }?.resId ?: R.font.noto_sans_devanagari
            runCatching {
                ResourcesCompat.getFont(context, resId)
            }.getOrNull() ?: Typeface.SERIF
        }

        val styled = if (style == Typeface.BOLD) {
            runCatching { Typeface.create(base, Typeface.BOLD) }.getOrDefault(base)
        } else base

        typefaceCache[cacheKey] = styled
        return styled
    }
}
