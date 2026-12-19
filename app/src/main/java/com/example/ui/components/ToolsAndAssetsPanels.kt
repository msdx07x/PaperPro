package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.HorizontalRule
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.VerticalSplit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CardDocument
import com.example.data.DraftEntity
import com.example.data.LineStyle
import com.example.data.PresetEntity
import com.example.data.ShapeKind
import com.example.engine.ClipartCategory
import com.example.engine.ClipartLibrary
import com.example.engine.WeddingSnippet
import com.example.engine.WeddingSnippets
import com.example.ui.theme.GuideCyan
import com.example.ui.theme.RestrictionRed
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioSurfaceHighest
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletBright
import com.example.ui.theme.VioletContainer
import com.example.ui.theme.VioletPrimary

@Composable
fun ToolsAndAssetsPanel(
    doc: CardDocument,
    onOpenCardSize: () -> Unit,
    onToggleOrientation: () -> Unit,
    onOpenNoPrint: () -> Unit,
    onRemoveNoPrint: (String) -> Unit,
    onOpenFoldSetup: () -> Unit,
    onAddText: () -> Unit,
    onAddShape: (ShapeKind) -> Unit,
    onAddLine: (LineStyle) -> Unit,
    onInsertSnippet: (WeddingSnippet) -> Unit,
    onAddClipart: (key: String, name: String, wMm: Float, hMm: Float) -> Unit,
    onUploadCustomClipart: () -> Unit,
    modifier: Modifier = Modifier,
    onAddWhiteOutPatch: () -> Unit = {}
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Setup", "Shapes", "Snippets", "Clipart")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(StudioSurface)
    ) {
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = StudioSurface,
            contentColor = VioletBright,
            edgePadding = 8.dp
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = {
                        Text(
                            label,
                            fontSize = 12.sp,
                            fontWeight = if (selectedTab == idx) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selectedTab == idx) VioletBright else TextSecondary
                        )
                    }
                )
            }
        }

        when (selectedTab) {
            0 -> SetupTabContent(doc, onOpenCardSize, onToggleOrientation, onOpenNoPrint, onRemoveNoPrint, onOpenFoldSetup, onAddText)
            1 -> ShapesAndLinesTab(onAddShape, onAddWhiteOutPatch, onAddLine)
            2 -> SnippetsTab(onInsertSnippet)
            3 -> ClipartTab(onAddClipart, onUploadCustomClipart)
        }
    }
}

@Composable
private fun SetupTabContent(
    doc: CardDocument,
    onOpenCardSize: () -> Unit,
    onToggleOrientation: () -> Unit,
    onOpenNoPrint: () -> Unit,
    onRemoveNoPrint: (String) -> Unit,
    onOpenFoldSetup: () -> Unit,
    onAddText: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ActionRowCard(
            icon = Icons.Default.Add,
            title = "Add Floating Text",
            subtitle = "Click anywhere or drop centered Hindi text",
            accent = VioletBright,
            testTag = "add_text_card",
            onClick = onAddText
        )
        ActionRowCard(
            icon = Icons.Default.AspectRatio,
            title = "Card Size Setup (cm)",
            subtitle = "${fmtCm(doc.cardWidthMm / 10f)} × ${fmtCm(doc.cardHeightMm / 10f)} cm on A4",
            accent = VioletBright,
            testTag = "card_size_button",
            onClick = onOpenCardSize
        )
        ActionRowCard(
            icon = Icons.Default.ScreenRotation,
            title = "A4 Orientation",
            subtitle = doc.orientation.label,
            accent = GuideCyan,
            testTag = "orientation_button",
            onClick = onToggleOrientation
        )
        ActionRowCard(
            icon = Icons.Default.VerticalSplit,
            title = "Fold Divider & Gap Guide",
            subtitle = "${doc.foldConfig.type.label} • Gap ${fmtCm(doc.foldConfig.gapMm / 10f)} cm",
            accent = GuideCyan,
            testTag = "fold_setup_button",
            onClick = onOpenFoldSetup
        )
        ActionRowCard(
            icon = Icons.Default.Block,
            title = "Add No-Print Restriction Zone",
            subtitle = "4-Edge (a, b, c, d cm) sticker / foil mask",
            accent = RestrictionRed,
            testTag = "add_noprint_button",
            onClick = onOpenNoPrint
        )

        if (doc.noPrintZones.isNotEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text("Active No-Print Zones", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            doc.noPrintZones.forEach { zone ->
                Surface(
                    color = RestrictionRed.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                zone.label.ifBlank { "Sticker / Foil Area" },
                                color = TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                "L:${fmtCm(zone.leftCm)} R:${fmtCm(zone.rightCm)} T:${fmtCm(zone.topCm)} B:${fmtCm(zone.bottomCm)} cm",
                                color = Color(0xFFFCA5A5),
                                fontSize = 10.sp
                            )
                        }
                        IconButton(onClick = { onRemoveNoPrint(zone.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Remove No-Print zone", tint = RestrictionRed, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShapesAndLinesTab(
    onAddShape: (ShapeKind) -> Unit,
    onAddWhiteOutPatch: () -> Unit,
    onAddLine: (LineStyle) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ActionRowCard(
            icon = Icons.Default.Add,
            title = "White-Out Erase Patch",
            subtitle = "Cover old names/dates on any ready-made PDF",
            accent = GuideCyan,
            testTag = "add_whiteout_patch_button",
            onClick = onAddWhiteOutPatch
        )
        Text("Shapes & Heading Strips", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        ShapeKind.entries.forEach { kind ->
            ActionRowCard(
                icon = Icons.Default.Add,
                title = kind.label,
                subtitle = when (kind) {
                    ShapeKind.ROUNDED_PILL -> "Ideal black pill banner for वैवाहिक कार्यक्रम"
                    ShapeKind.RECTANGLE -> "Border frame or solid box"
                    ShapeKind.DIAMOND -> "Ornamental diamond badge"
                    else -> "Scalable vector shape in mm"
                },
                accent = VioletBright,
                testTag = "add_shape_${kind.name.lowercase()}",
                onClick = { onAddShape(kind) }
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text("Precision Lines", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        LineStyle.entries.forEach { style ->
            ActionRowCard(
                icon = Icons.Default.HorizontalRule,
                title = "${style.label} Line",
                subtitle = "Editable length (cm) & stroke (pt)",
                accent = GuideCyan,
                testTag = "add_line_${style.name.lowercase()}",
                onClick = { onAddLine(style) }
            )
        }
    }
}

@Composable
private fun SnippetsTab(
    onInsertSnippet: (WeddingSnippet) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            "One-tap editable wedding matter blocks. Every item stays unlocked & independent.",
            color = TextMuted,
            fontSize = 11.sp
        )
        WeddingSnippets.all.forEach { snippet ->
            Surface(
                color = StudioSurfaceElevated,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
                    .clickable { onInsertSnippet(snippet) }
                    .testTag("snippet_${snippet.id}")
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = VioletBright, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(snippet.title, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }
                    Text(snippet.previewDevanagari, color = GuideCyan, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Text(snippet.subtitle, color = TextSecondary, fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
private fun ClipartTab(
    onAddClipart: (key: String, name: String, wMm: Float, hMm: Float) -> Unit,
    onUploadCustomClipart: () -> Unit
) {
    var cat by remember { mutableStateOf(ClipartCategory.ALL) }
    val filtered = remember(cat) {
        if (cat == ClipartCategory.ALL) ClipartLibrary.builtins
        else ClipartLibrary.builtins.filter { it.category == cat }
    }

    Column(modifier = Modifier.fillMaxSize().padding(10.dp)) {
        OutlinedButton(
            onClick = onUploadCustomClipart,
            modifier = Modifier.fillMaxWidth().testTag("upload_clipart_button"),
            shape = RoundedCornerShape(10.dp)
        ) {
            Icon(Icons.Default.UploadFile, contentDescription = null, tint = VioletBright, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Upload PNG / JPG Motif (B&W Trace)", color = VioletBright, fontSize = 12.sp)
        }
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ClipartCategory.entries.filter { it != ClipartCategory.CUSTOM }.forEach { c ->
                val active = cat == c
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (active) VioletContainer else StudioSurfaceElevated)
                        .border(1.dp, if (active) VioletPrimary else StudioBorder, RoundedCornerShape(8.dp))
                        .clickable { cat = c }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        c.label,
                        color = if (active) VioletBright else TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(filtered, key = { it.key }) { item ->
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White)
                        .border(1.dp, StudioBorder, RoundedCornerShape(10.dp))
                        .clickable { onAddClipart(item.key, item.name, item.defaultWidthMm, item.defaultHeightMm) }
                        .padding(6.dp)
                        .testTag("clipart_${item.key}"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Canvas(modifier = Modifier.size(54.dp)) {
                        drawIntoCanvas { c ->
                            ClipartLibrary.drawBuiltinClipart(
                                canvas = c.nativeCanvas,
                                assetKey = item.key,
                                w = size.width,
                                h = size.height,
                                inkColor = android.graphics.Color.BLACK
                            )
                        }
                    }
                    Text(
                        item.name,
                        color = Color(0xFF0F172A),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun ProjectsAndPresetsPanel(
    drafts: List<DraftEntity>,
    presets: List<PresetEntity>,
    onNewBlank: () -> Unit,
    onLoadSample: () -> Unit,
    onSaveNow: () -> Unit,
    onOpenSavePreset: () -> Unit,
    onImportEditablePdf: () -> Unit,
    onImportPresetJson: () -> Unit,
    onLoadDraft: (DraftEntity) -> Unit,
    onDeleteDraft: (String) -> Unit,
    onApplyPreset: (PresetEntity) -> Unit,
    onSharePreset: (PresetEntity) -> Unit,
    onDeletePreset: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Drafts, Presets & Editable PDF", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onNewBlank,
                modifier = Modifier.weight(1f).testTag("new_card_button"),
                colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.NoteAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("New Card", fontSize = 12.sp)
            }
            OutlinedButton(
                onClick = onImportEditablePdf,
                modifier = Modifier.weight(1f).testTag("import_pdf_button"),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.FileOpen, contentDescription = null, tint = GuideCyan, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Open PDF", color = GuideCyan, fontSize = 12.sp)
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = onSaveNow,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Save Draft", color = TextPrimary, fontSize = 11.sp)
            }
            OutlinedButton(
                onClick = onOpenSavePreset,
                modifier = Modifier.weight(1f).testTag("save_preset_button"),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.BookmarkAdd, contentDescription = null, tint = VioletBright, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Save Preset", color = VioletBright, fontSize = 11.sp)
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onLoadSample, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
                Text("Load Sample", color = TextSecondary, fontSize = 11.sp)
            }
            OutlinedButton(onClick = onImportPresetJson, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
                Text("Import .json", color = TextSecondary, fontSize = 11.sp)
            }
        }

        Text("Auto-Saved Offline Drafts", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        if (drafts.isEmpty()) {
            Text("Edits auto-save offline every 2 seconds.", color = TextMuted, fontSize = 11.sp)
        } else {
            drafts.forEach { d ->
                Surface(
                    color = StudioSurfaceElevated,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().clickable { onLoadDraft(d) }
                ) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.FolderOpen, contentDescription = null, tint = VioletBright, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(d.title, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            Text(d.cardSizeLabel, color = TextSecondary, fontSize = 10.sp)
                        }
                        IconButton(onClick = { onDeleteDraft(d.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete draft", tint = TextMuted, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        Text("Saved Presets (Full Card & Blocks)", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        if (presets.isEmpty()) {
            Text("Save a style preset to reuse or share as .json.", color = TextMuted, fontSize = 11.sp)
        } else {
            presets.forEach { p ->
                Surface(
                    color = StudioSurfaceHighest,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().clickable { onApplyPreset(p) }
                ) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(p.name, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            Text(if (p.isFullCard) "Full Card Template" else "Block / Layer Preset", color = GuideCyan, fontSize = 10.sp)
                        }
                        IconButton(onClick = { onSharePreset(p) }) {
                            Icon(Icons.Default.Share, contentDescription = "Share Preset JSON", tint = VioletBright, modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = { onDeletePreset(p.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete Preset", tint = TextMuted, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActionRowCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        color = StudioSurfaceElevated,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Text(subtitle, color = TextSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

private fun fmtCm(v: Float): String =
    if (v == v.toInt().toFloat()) v.toInt().toString() else String.format("%.1f", v)
