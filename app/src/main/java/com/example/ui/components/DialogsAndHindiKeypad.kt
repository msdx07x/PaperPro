package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.CardDocument
import com.example.data.DraftEntity
import com.example.data.FoldDirection
import com.example.data.FoldType
import com.example.data.HindiInputMode
import com.example.data.PageOrientation
import com.example.data.TextElement
import com.example.engine.HindiTransliterator
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.GuideCyan
import com.example.ui.theme.RestrictionRed
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletBright
import com.example.ui.theme.VioletContainer
import com.example.ui.theme.VioletPrimary

/**
 * Module 2: Card Size Setup in cm (with A4 overflow detection & one-click orientation switch)
 */
@Composable
fun CardSizeSetupDialog(
    doc: CardDocument,
    onDismiss: () -> Unit,
    onConfirm: (title: String, orientation: PageOrientation, wCm: Float, hCm: Float, printOuterBorder: Boolean, printScaleBar: Boolean) -> Unit
) {
    var title by remember { mutableStateOf(doc.title) }
    var orientation by remember { mutableStateOf(doc.orientation) }
    var wText by remember { mutableStateOf(fmtCm(doc.cardWidthMm / 10f)) }
    var hText by remember { mutableStateOf(fmtCm(doc.cardHeightMm / 10f)) }
    var printBorder by remember { mutableStateOf(doc.printCardOuterBorder) }
    var printScale by remember { mutableStateOf(doc.printCalibrationBar) }

    val wCm = wText.toFloatOrNull() ?: 0f
    val hCm = hText.toFloatOrNull() ?: 0f
    val overflow = wCm * 10f > orientation.widthMm || hCm * 10f > orientation.heightMm

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StudioSurface,
        title = { Text("Card Size & A4 Setup", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Card Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PageOrientation.entries.forEach { o ->
                        val active = orientation == o
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) VioletContainer else StudioSurfaceElevated)
                                .border(1.dp, if (active) VioletPrimary else StudioBorder, RoundedCornerShape(8.dp))
                                .clickable { orientation = o }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(if (o == PageOrientation.PORTRAIT) "Portrait A4" else "Landscape A4", color = if (active) VioletBright else TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = wText,
                        onValueChange = { wText = it },
                        label = { Text("Width (cm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("card_width_input")
                    )
                    OutlinedTextField(
                        value = hText,
                        onValueChange = { hText = it },
                        label = { Text("Height (cm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("card_height_input")
                    )
                }

                // Quick Indian Card Presets
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("20×14" to (20f to 14f), "21.8×14.5" to (21.8f to 14.5f), "18×12" to (18f to 12f), "15×21" to (15f to 21f)).forEach { (lbl, dims) ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(StudioSurfaceElevated)
                                .clickable { wText = fmtCm(dims.first); hText = fmtCm(dims.second) }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) { Text("$lbl cm", color = GuideCyan, fontSize = 10.sp) }
                    }
                }

                if (overflow) {
                    Surface(color = AmberWarn.copy(alpha = 0.16f), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = AmberWarn, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Card exceeds A4 ${orientation.name.lowercase()} (${orientation.widthMm / 10}×${orientation.heightMm / 10} cm).", color = AmberWarn, fontSize = 11.sp)
                            }
                            TextButton(onClick = {
                                orientation = if (orientation == PageOrientation.PORTRAIT) PageOrientation.LANDSCAPE else PageOrientation.PORTRAIT
                            }) {
                                Text("Switch to ${if (orientation == PageOrientation.PORTRAIT) "Landscape" else "Portrait"} A4", color = GuideCyan, fontSize = 11.sp)
                            }
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Print Card Outer Border", color = TextSecondary, fontSize = 12.sp)
                    Switch(checked = printBorder, onCheckedChange = { printBorder = it })
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Print 5 cm Scale Check Bar", color = TextSecondary, fontSize = 12.sp)
                    Switch(checked = printScale, onCheckedChange = { printScale = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (wCm >= 2f && hCm >= 2f) {
                        onConfirm(title, orientation, wCm, hCm, printBorder, printScale)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary),
                modifier = Modifier.testTag("confirm_card_size_button")
            ) { Text("Apply Exact mm") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) } }
    )
}

/**
 * Module 3: 4-Edge Measured "No-Print / Restriction Area" (a, b, c, d exact cm formula!)
 */
@Composable
fun NoPrintZoneDialog(
    doc: CardDocument,
    onDismiss: () -> Unit,
    onAddZone: (aLeft: Float, bRight: Float, cTop: Float, dBottom: Float, label: String) -> String?
) {
    var aText by remember { mutableStateOf("7") } // Left
    var bText by remember { mutableStateOf("8") } // Right
    var cText by remember { mutableStateOf("2") } // Top
    var dText by remember { mutableStateOf("9") } // Bottom
    var label by remember { mutableStateOf("Ganesh Foil Sticker") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val cardW = doc.cardWidthMm / 10f
    val cardH = doc.cardHeightMm / 10f
    val a = aText.toFloatOrNull() ?: 0f
    val b = bText.toFloatOrNull() ?: 0f
    val c = cText.toFloatOrNull() ?: 0f
    val d = dText.toFloatOrNull() ?: 0f
    val zw = cardW - (a + b)
    val zh = cardH - (c + d)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StudioSurface,
        title = { Text("Add No-Print Zone (a, b, c, d)", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text("Measure distance in cm from each edge of your ${fmtCm(cardW)}×${fmtCm(cardH)} cm card to the sticker/emboss:", color = TextSecondary, fontSize = 11.sp)

                // Live visual mini-diagram of Card & Restricted Box
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(92.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White)
                        .border(1.dp, StudioBorder, RoundedCornerShape(8.dp))
                ) {
                    val pad = 12f
                    val drawW = size.width - pad * 2
                    val drawH = size.height - pad * 2
                    drawRect(Color(0xFF1E293B), Offset(pad, pad), Size(drawW, drawH), style = Stroke(2f))
                    if (zw > 0f && zh > 0f && a >= 0f && b >= 0f && c >= 0f && d >= 0f) {
                        val zx = pad + (a / cardW) * drawW
                        val zy = pad + (c / cardH) * drawH
                        val rw = (zw / cardW) * drawW
                        val rh = (zh / cardH) * drawH
                        drawRect(RestrictionRed.copy(alpha = 0.25f), Offset(zx, zy), Size(rw, rh))
                        drawRect(RestrictionRed, Offset(zx, zy), Size(rw, rh), style = Stroke(2.5f))
                    }
                }

                Text(
                    if (zw > 0f && zh > 0f) "Computed Box: ${fmtCm(zw)} cm (W) × ${fmtCm(zh)} cm (H)"
                    else "Invalid dimensions — exceeds card width/height!",
                    color = if (zw > 0f && zh > 0f) SuccessEmerald else RestrictionRed,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )

                OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Zone Label (e.g. Foil Ganesh)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = aText, onValueChange = { aText = it; errorMsg = null }, label = { Text("a = Left cm") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f).testTag("noprint_a"))
                    OutlinedTextField(value = bText, onValueChange = { bText = it; errorMsg = null }, label = { Text("b = Right cm") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f).testTag("noprint_b"))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = cText, onValueChange = { cText = it; errorMsg = null }, label = { Text("c = Top cm") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f).testTag("noprint_c"))
                    OutlinedTextField(value = dText, onValueChange = { dText = it; errorMsg = null }, label = { Text("d = Bottom cm") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f).testTag("noprint_d"))
                }
                errorMsg?.let { Text(it, color = RestrictionRed, fontSize = 11.sp, fontWeight = FontWeight.Medium) }
            }
        },
        confirmButton = {
            Button(
                onClick = { errorMsg = onAddZone(a, b, c, d, label) },
                colors = ButtonDefaults.buttonColors(containerColor = RestrictionRed),
                modifier = Modifier.testTag("confirm_noprint_button")
            ) { Text("Lock No-Print Zone") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) } }
    )
}

/**
 * Module 4: Fold Divider & Gap Guide Setup
 */
@Composable
fun FoldSetupDialog(
    doc: CardDocument,
    onDismiss: () -> Unit,
    onApply: (FoldType, FoldDirection, Float) -> Unit
) {
    var type by remember { mutableStateOf(doc.foldConfig.type) }
    var dir by remember { mutableStateOf(doc.foldConfig.direction) }
    var gapText by remember { mutableStateOf(String.format("%.2f", doc.foldConfig.gapMm / 10f)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StudioSurface,
        title = { Text("Fold Divider & Gap Guide", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FoldType.entries.forEach { ft ->
                        val active = type == ft
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) VioletContainer else StudioSurfaceElevated)
                                .border(1.dp, if (active) VioletPrimary else StudioBorder, RoundedCornerShape(8.dp))
                                .clickable { type = ft }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) { Text(ft.label, color = if (active) VioletBright else TextSecondary, fontSize = 11.sp) }
                    }
                }
                if (type != FoldType.NONE) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FoldDirection.entries.forEach { fd ->
                            val active = dir == fd
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (active) VioletContainer else StudioSurfaceElevated)
                                    .border(1.dp, if (active) GuideCyan else StudioBorder, RoundedCornerShape(8.dp))
                                    .clickable { dir = fd }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) { Text(fd.label, color = if (active) GuideCyan else TextSecondary, fontSize = 11.sp) }
                        }
                    }
                    OutlinedTextField(
                        value = gapText,
                        onValueChange = { gapText = it },
                        label = { Text("Central Fold Gap (cm) — 1.27 = 0.5\"") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onApply(type, dir, gapText.toFloatOrNull() ?: 1.27f) },
                colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary)
            ) { Text("Apply Guide") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) } }
    )
}

/**
 * Module 8: Built-In 3-Mode Hindi Typing Modal
 *  1) Hinglish -> हिंदी Phonetic Suggestion Strip (160+ wedding dictionary)
 *  2) On-Screen Hindi Varnamala, Matras & Conjuncts Keypad
 *  3) Direct Keyboard Mode (English / OS IME / Kruti Dev)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HindiTextEditorDialog(
    element: TextElement,
    mode: HindiInputMode,
    onChangeMode: (HindiInputMode) -> Unit,
    onDismiss: () -> Unit,
    onSaveText: (String) -> Unit
) {
    var text by remember(element.id) { mutableStateOf(element.text) }
    var romanWord by remember { mutableStateOf("") }
    val suggestions = remember(romanWord) { HindiTransliterator.suggestions(romanWord) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = StudioSurface,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .border(1.dp, StudioBorder, RoundedCornerShape(16.dp))
                .padding(14.dp)
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Edit Layer Text — ${element.name}", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)

                // 3-Mode Tabs
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    HindiInputMode.entries.forEach { m ->
                        val active = mode == m
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) VioletPrimary else StudioSurfaceElevated)
                                .clickable { onChangeMode(m) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) { Text(m.shortLabel, color = if (active) Color.White else TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.SemiBold) }
                    }
                }

                // Final text box
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Card Text (Devanagari / English / Kruti Dev)") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth().testTag("hindi_editor_textfield")
                )

                // Mode 1: Hinglish Phonetic Transliteration Bar
                if (mode == HindiInputMode.HINGLISH) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = romanWord,
                            onValueChange = { typed ->
                                if (typed.endsWith(" ")) {
                                    val w = typed.trim()
                                    val top = HindiTransliterator.suggestions(w).firstOrNull() ?: w
                                    text = if (text.isEmpty() || text.endsWith("\n") || text.endsWith(" ")) "$text$top " else "$text $top "
                                    romanWord = ""
                                } else {
                                    romanWord = typed
                                }
                            },
                            label = { Text("Type Hinglish (Space to commit)") },
                            placeholder = { Text("shree ganeshay vivah...") },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("hinglish_input")
                        )
                    }
                    if (suggestions.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            suggestions.forEach { cand ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(VioletContainer)
                                        .border(1.dp, VioletPrimary, RoundedCornerShape(8.dp))
                                        .clickable {
                                            text = if (text.isEmpty() || text.endsWith("\n") || text.endsWith(" ")) "$text$cand " else "$text $cand "
                                            romanWord = ""
                                        }
                                        .padding(horizontal = 12.dp, vertical = 7.dp)
                                ) {
                                    Text(cand, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }

                // Mode 2: On-Screen Hindi Varnamala, Matras & Conjuncts Keypad
                if (mode == HindiInputMode.KEYPAD) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        KeypadSection("Matras (मात्राएं)", HindiTransliterator.matraKeys) { k -> text += k }
                        KeypadSection("Conjuncts & Sacred Symbols", HindiTransliterator.conjuncts) { k -> text += k }
                        KeypadSection("Swars (स्वर)", HindiTransliterator.swars) { k -> text += k }
                        KeypadSection("Vyanjans (व्यंजन)", HindiTransliterator.vyanjans) { k -> text += k }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { text += " " }, modifier = Modifier.weight(1f)) { Text("Space", fontSize = 11.sp) }
                            OutlinedButton(onClick = { text += "\n" }, modifier = Modifier.weight(1f)) { Text("New Line", fontSize = 11.sp) }
                            OutlinedButton(
                                onClick = { if (text.isNotEmpty()) text = text.dropLast(1) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Backspace, contentDescription = "Backspace", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onSaveText(text) },
                        colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary),
                        modifier = Modifier.testTag("save_hindi_text_button")
                    ) { Text("Update Text") }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KeypadSection(title: String, keys: List<String>, onKey: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, color = TextMuted, fontSize = 10.sp)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            keys.forEach { k ->
                Box(
                    modifier = Modifier
                        .size(width = 36.dp, height = 36.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(StudioSurfaceElevated)
                        .border(1.dp, StudioBorder, RoundedCornerShape(6.dp))
                        .clickable { onKey(k) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(k, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

/**
 * Module 14: Export HD Editable Vector PDF Dialog with 100% Actual Size checklist & 5 cm scale check bar
 */
@Composable
fun ExportPdfDialog(
    doc: CardDocument,
    defaultBw: Boolean,
    isExporting: Boolean,
    onDismiss: () -> Unit,
    onExport: (bwMode: Boolean, includeScaleBar: Boolean) -> Unit
) {
    var bwMode by remember { mutableStateOf(defaultBw) }
    var includeScaleBar by remember { mutableStateOf(doc.printCalibrationBar) }

    AlertDialog(
        onDismissRequest = { if (!isExporting) onDismiss() },
        containerColor = StudioSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = VioletBright)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Export HD Editable PDF", color = TextPrimary, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Exact A4 vector output (${if (doc.orientation == PageOrientation.PORTRAIT) "595.28 × 841.89 pt" else "841.89 × 595.28 pt"}) with embedded PagePro editable layers so you can re-open and edit anytime.",
                    color = TextSecondary,
                    fontSize = 11.sp
                )
                Surface(color = GuideCyan.copy(alpha = 0.14f), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = GuideCyan, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Print Checklist: /PrintScaling /None is embedded. In your printer dialog, select \"Actual Size / 100% Scale\" (never Fit to Page).",
                            color = TextPrimary,
                            fontSize = 11.sp
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Pure B&W Tracing Paper Ink", color = TextPrimary, fontSize = 12.sp)
                    Switch(checked = bwMode, onCheckedChange = { bwMode = it })
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Print 5.0 cm Scale Check Bar", color = TextPrimary, fontSize = 12.sp)
                    Switch(checked = includeScaleBar, onCheckedChange = { includeScaleBar = it })
                }
                if (isExporting) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = VioletBright, strokeWidth = 2.dp)
                        Text("Generating vector PDF...", color = VioletBright, fontSize = 12.sp)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onExport(bwMode, includeScaleBar) },
                enabled = !isExporting,
                colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary),
                modifier = Modifier.testTag("confirm_export_pdf_button")
            ) { Text("Generate & Share PDF") }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !isExporting) { Text("Cancel", color = TextSecondary) } }
    )
}

@Composable
fun SavePresetDialog(
    hasSelection: Boolean,
    onDismiss: () -> Unit,
    onSave: (name: String, fullCard: Boolean) -> Unit
) {
    var name by remember { mutableStateOf("My Royal Card Style") }
    var fullCard by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StudioSurface,
        title = { Text("Save Preset Style", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Preset Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (fullCard) VioletContainer else StudioSurfaceElevated)
                            .border(1.dp, if (fullCard) VioletPrimary else StudioBorder, RoundedCornerShape(8.dp))
                            .clickable { fullCard = true }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) { Text("Full Card", color = if (fullCard) VioletBright else TextSecondary, fontSize = 11.sp) }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (!fullCard) VioletContainer else StudioSurfaceElevated)
                            .border(1.dp, if (!fullCard) VioletPrimary else StudioBorder, RoundedCornerShape(8.dp))
                            .clickable(enabled = hasSelection) { fullCard = false }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) { Text("Selected Block", color = if (!fullCard) VioletBright else TextMuted, fontSize = 11.sp) }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(name, fullCard) }, colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary)) {
                Text("Save Offline")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) } }
    )
}

@Composable
fun ResumeDraftPromptDialog(
    draft: DraftEntity,
    onResume: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StudioSurface,
        title = { Text("Resume Last Card?", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Text(
                "Auto-saved draft found: \"${draft.title}\" (${draft.cardSizeLabel}). Would you like to continue editing where you left off?",
                color = TextSecondary,
                fontSize = 13.sp
            )
        },
        confirmButton = {
            Button(onClick = onResume, colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary)) {
                Text("Resume Last Card")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Start Sample", color = TextSecondary) }
        }
    )
}

@Composable
fun ImportExternalPdfDialog(
    fileName: String,
    pageCount: Int,
    widthMm: Float,
    heightMm: Float,
    onDismiss: () -> Unit,
    onImport: (pageIndex: Int, replaceCard: Boolean) -> Unit
) {
    var selectedPage by remember { mutableStateOf(0) }
    var replaceCard by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StudioSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = GuideCyan)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Open Ready-Made PDF", color = TextPrimary, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "$fileName\nDetected: ${fmtCm(widthMm / 10f)} × ${fmtCm(heightMm / 10f)} cm • $pageCount pages",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
                Text("Select Page to Edit:", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { if (selectedPage > 0) selectedPage-- },
                        enabled = selectedPage > 0
                    ) { Text("Prev") }
                    Text(
                        "Page ${selectedPage + 1} / $pageCount",
                        color = VioletBright,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = { if (selectedPage < pageCount - 1) selectedPage++ },
                        enabled = selectedPage < pageCount - 1
                    ) { Text("Next") }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Replace Current Card", color = TextPrimary, fontSize = 12.sp)
                    Switch(checked = replaceCard, onCheckedChange = { replaceCard = it })
                }
                Text(
                    "Tip: Use the White-Out Patch to cover old names/dates and type new Hindi text on top.",
                    color = TextMuted,
                    fontSize = 11.sp
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onImport(selectedPage, replaceCard) },
                colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary),
                modifier = Modifier.testTag("confirm_import_external_pdf_button")
            ) { Text("Open Page ${selectedPage + 1}") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

private fun fmtCm(v: Float): String =
    if (v == v.toInt().toFloat()) v.toInt().toString() else String.format("%.1f", v)
