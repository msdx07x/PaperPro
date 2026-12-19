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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AlignHorizontalCenter
import androidx.compose.material.icons.filled.AlignVerticalCenter
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.ChangeHistory
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.FitScreen
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.HorizontalRule
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.PanoramaFishEye
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Rotate90DegreesCw
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.VerticalSplit
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ActiveTool
import com.example.data.CardDocument
import com.example.data.ClipartElement
import com.example.data.CustomFontEntity
import com.example.data.DesignElement
import com.example.data.HindiInputMode
import com.example.data.LineElement
import com.example.data.LineStyle
import com.example.data.ShapeElement
import com.example.data.ShapeKind
import com.example.data.SnapGuide
import com.example.data.TextElement
import com.example.engine.WeddingSnippet
import com.example.ui.canvas.A4WorkspaceCanvas
import kotlin.math.roundToInt

// Authentic Classic Adobe PageMaker 7.0 Desktop Palette
private val PmChrome = Color(0xFFD4D0C8)
private val PmChromeLight = Color(0xFFFFFFFF)
private val PmChromeMid = Color(0xFFE4E0D8)
private val PmChromeShadow = Color(0xFF808080)
private val PmChromeDark = Color(0xFF404040)
private val PmTitleNavy = Color(0xFF0A246A)
private val PmTitleAccent = Color(0xFF3A6EA5)
private val PmInk = Color(0xFF111111)
private val PmInkMuted = Color(0xFF4A4A4A)
private val PmSelection = Color(0xFF0A246A)

private val pmColorSwatches = listOf(
    "[Black]" to 0xFF000000.toInt(),
    "[Paper]" to 0xFFFFFFFF.toInt(),
    "Maroon" to 0xFF7F1D1D.toInt(),
    "Sindoor" to 0xFFB91C1C.toInt(),
    "Gold" to 0xFF92400E.toInt(),
    "Royal Blue" to 0xFF1E3A8A.toInt(),
    "Emerald" to 0xFF065F46.toInt(),
    "Plum" to 0xFF581C87.toInt(),
)

/**
 * Authentic Adobe PageMaker 7.0 Laptop Mode Studio Shell:
 *  - Classic Silver Menu Bar (File, Edit, Layout, Type, Element, Utilities, View)
 *  - Classic Beveled Standard Icon Toolbar
 *  - Left Floating 2-Column Vertical Toolbox (navy titlebar + beveled tools)
 *  - Center Neutral Gray Pasteboard + White Beveled cm/mm Rulers + A4 Sheet
 *  - Right Stacked Palettes (Assets/Properties + Colors & Layers)
 *  - Signature Bottom Control Palette (Page 1 tab, X/Y/W/H mm, pt, Stroke, Rot°, 0.5mm Nudge)
 */
@Composable
fun PageMakerLaptopShell(
    doc: CardDocument,
    selectedIds: Set<String>,
    collidingIds: Set<String>,
    snapGuides: List<SnapGuide>,
    canUndo: Boolean,
    canRedo: Boolean,
    undoCount: Int,
    tracingBwMode: Boolean,
    hindiMode: HindiInputMode,
    activeTool: ActiveTool,
    multiSelectMode: Boolean,
    zoomResetVersion: Int,
    customFonts: List<CustomFontEntity>,
    onSelectElement: (id: String?, addToSelection: Boolean) -> Unit,
    onDoubleTapText: (TextElement) -> Unit,
    onPlaceTextAt: (xMm: Float, yMm: Float) -> Unit,
    onBeginDrag: () -> Unit,
    onDragSelectedBy: (dxMm: Float, dyMm: Float) -> Unit,
    onEndDrag: () -> Unit,
    onResizeElement: (id: String, newW: Float, newH: Float) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onSetActiveTool: (ActiveTool) -> Unit,
    onToggleMultiSelect: () -> Unit,
    onCycleHindiMode: () -> Unit,
    onToggleTracingBw: () -> Unit,
    onSwitchToPhoneMode: () -> Unit,
    onResetZoom: () -> Unit,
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
    onUploadCustomFont: () -> Unit,
    onUpdateElement: (DesignElement) -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    onDeleteById: (String) -> Unit,
    onGroup: () -> Unit,
    onUngroup: () -> Unit,
    onAlign: (String) -> Unit,
    onDistribute: () -> Unit,
    onNudge: (Float, Float) -> Unit,
    onBringForward: (String) -> Unit,
    onSendBackward: (String) -> Unit,
    onNewBlank: () -> Unit,
    onLoadSample: () -> Unit,
    onSaveNow: () -> Unit,
    onSavePreset: () -> Unit,
    onOpenProjects: () -> Unit,
    onImportEditablePdf: () -> Unit,
    onExportPdf: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showToolbox by remember { mutableStateOf(true) }
    var showRightPalettes by remember { mutableStateOf(true) }
    // 0 = Assets/Snippets/Clipart, 1 = Inspector/Properties
    var rightPaletteMode by remember { mutableIntStateOf(0) }

    val primary = selectedIds.firstOrNull()?.let { id -> doc.elements.firstOrNull { it.id == id } }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PmChrome)
            .statusBarsPadding()
    ) {
        // 1. Classic Title + Menu Bar
        PageMakerMenuBar(
            title = doc.title,
            canUndo = canUndo,
            canRedo = canRedo,
            tracingBwMode = tracingBwMode,
            hindiMode = hindiMode,
            multiSelectMode = multiSelectMode,
            hasSelection = selectedIds.isNotEmpty(),
            primary = primary,
            showToolbox = showToolbox,
            showRightPalettes = showRightPalettes,
            onNewBlank = onNewBlank,
            onLoadSample = onLoadSample,
            onOpenProjects = onOpenProjects,
            onImportEditablePdf = onImportEditablePdf,
            onSaveNow = onSaveNow,
            onSavePreset = onSavePreset,
            onExportPdf = onExportPdf,
            onUndo = onUndo,
            onRedo = onRedo,
            onDuplicate = onDuplicate,
            onDelete = onDelete,
            onToggleMultiSelect = onToggleMultiSelect,
            onToggleOrientation = onToggleOrientation,
            onOpenCardSize = onOpenCardSize,
            onOpenFoldSetup = onOpenFoldSetup,
            onOpenNoPrint = onOpenNoPrint,
            onAddText = onAddText,
            onEditPrimaryText = { if (primary is TextElement) onDoubleTapText(primary) else onAddText() },
            onCycleHindiMode = onCycleHindiMode,
            onAlign = onAlign,
            onDistribute = onDistribute,
            onGroup = onGroup,
            onUngroup = onUngroup,
            onBringForward = { primary?.let { onBringForward(it.id) } },
            onSendBackward = { primary?.let { onSendBackward(it.id) } },
            onOpenAssetsDrawer = { showRightPalettes = true; rightPaletteMode = 0 },
            onOpenInspector = { showRightPalettes = true; rightPaletteMode = 1 },
            onToggleTracingBw = onToggleTracingBw,
            onToggleToolbox = { showToolbox = !showToolbox },
            onToggleRightPalettes = { showRightPalettes = !showRightPalettes },
            onResetZoom = onResetZoom,
            onSwitchToPhoneMode = onSwitchToPhoneMode
        )

        // 2. Classic Standard Beveled Icon Toolbar
        PageMakerToolbar(
            canUndo = canUndo,
            canRedo = canRedo,
            tracingBwMode = tracingBwMode,
            hindiMode = hindiMode,
            onNewBlank = onNewBlank,
            onOpenProjects = onOpenProjects,
            onImportEditablePdf = onImportEditablePdf,
            onSaveNow = onSaveNow,
            onExportPdf = onExportPdf,
            onUndo = onUndo,
            onRedo = onRedo,
            onOpenCardSize = onOpenCardSize,
            onToggleOrientation = onToggleOrientation,
            onOpenNoPrint = onOpenNoPrint,
            onOpenFoldSetup = onOpenFoldSetup,
            onCycleHindiMode = onCycleHindiMode,
            onToggleTracingBw = onToggleTracingBw,
            onAlignH = { onAlign("CENTER_H") },
            onAlignV = { onAlign("CENTER_V") },
            onResetZoom = onResetZoom
        )

        // 3. Classic Workspace Body: Left Floating Toolbox | Center Pasteboard | Right Floating Palettes
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (showToolbox) {
                PageMakerToolbox(
                    activeTool = activeTool,
                    onSelectPointer = { onSetActiveTool(ActiveTool.SELECT) },
                    onSelectText = {
                        onSetActiveTool(if (activeTool == ActiveTool.TEXT) ActiveTool.SELECT else ActiveTool.TEXT)
                    },
                    onRotatePrimary = {
                        primary?.let { if (!it.isLocked) onUpdateElement(it.withRotation(it.rotationDeg + 90f)) }
                    },
                    onAddLine = onAddLine,
                    onAddShape = onAddShape,
                    onOpenNoPrint = onOpenNoPrint,
                    onOpenFoldSetup = onOpenFoldSetup,
                    onOpenSnippets = { showRightPalettes = true; rightPaletteMode = 0 },
                    onOpenClipart = { showRightPalettes = true; rightPaletteMode = 0 },
                    onFitZoom = onResetZoom,
                    onOpenInspector = { showRightPalettes = true; rightPaletteMode = 1 }
                )
            }

            // Center Authentic Gray Pasteboard + White Beveled Rulers + A4 Sheet
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .bevelSunken()
            ) {
                A4WorkspaceCanvas(
                    doc = doc,
                    selectedIds = selectedIds,
                    collidingIds = collidingIds,
                    snapGuides = snapGuides,
                    tracingBwMode = tracingBwMode,
                    activeTool = activeTool,
                    multiSelectMode = multiSelectMode,
                    zoomRequestVersion = zoomResetVersion,
                    classicPageMakerTheme = true,
                    modifier = Modifier.fillMaxSize(),
                    onSelectElement = onSelectElement,
                    onDoubleTapText = onDoubleTapText,
                    onPlaceTextAt = onPlaceTextAt,
                    onBeginDrag = onBeginDrag,
                    onDragSelectedBy = onDragSelectedBy,
                    onEndDrag = onEndDrag,
                    onResizeElement = onResizeElement
                )
            }

            // Right Classic Floating Stacked Palettes
            if (showRightPalettes) {
                Column(
                    modifier = Modifier
                        .width(256.dp)
                        .fillMaxHeight()
                        .background(PmChrome)
                        .padding(start = 3.dp, end = 3.dp, top = 2.dp, bottom = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Palette 1: Assets / Styles / Properties
                    Column(
                        modifier = Modifier
                            .weight(0.58f)
                            .fillMaxWidth()
                            .bevelRaised()
                            .background(PmChrome)
                    ) {
                        PmPaletteTitleBar(
                            title = if (rightPaletteMode == 0) "Library • Tools & Assets" else "Inspector • Properties",
                            actionLabel = if (rightPaletteMode == 0) "Props" else "Assets",
                            onAction = { rightPaletteMode = if (rightPaletteMode == 0) 1 else 0 }
                        )
                        if (rightPaletteMode == 0) {
                            ToolsAndAssetsPanel(
                                doc = doc,
                                onOpenCardSize = onOpenCardSize,
                                onToggleOrientation = onToggleOrientation,
                                onOpenNoPrint = onOpenNoPrint,
                                onRemoveNoPrint = onRemoveNoPrint,
                                onOpenFoldSetup = onOpenFoldSetup,
                                onAddText = onAddText,
                                onAddShape = onAddShape,
                                onAddLine = onAddLine,
                                onInsertSnippet = onInsertSnippet,
                                onAddClipart = onAddClipart,
                                onUploadCustomClipart = onUploadCustomClipart,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            InspectorAndLayersPanel(
                                elements = doc.elements,
                                selectedIds = selectedIds,
                                collidingIds = collidingIds,
                                customFonts = customFonts,
                                initialTab = 0,
                                onSelectElement = onSelectElement,
                                onUpdateElement = onUpdateElement,
                                onEditText = onDoubleTapText,
                                onUploadCustomFont = onUploadCustomFont,
                                onDuplicate = onDuplicate,
                                onDelete = onDelete,
                                onDeleteById = onDeleteById,
                                onGroup = onGroup,
                                onUngroup = onUngroup,
                                onAlign = onAlign,
                                onDistribute = onDistribute,
                                onNudge = onNudge,
                                onBringForward = onBringForward,
                                onSendBackward = onSendBackward,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    // Palette 2: Classic Stacked Colors Swatch Window + Layers Window
                    Column(
                        modifier = Modifier
                            .weight(0.42f)
                            .fillMaxWidth()
                            .bevelRaised()
                            .background(PmChrome)
                    ) {
                        PmPaletteTitleBar(
                            title = "Colors & Layers (${doc.elements.size})",
                            actionLabel = if (primary != null) "Dup" else null,
                            onAction = onDuplicate
                        )
                        // Classic PageMaker Swatch Strip
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White)
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 4.dp, vertical = 3.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            pmColorSwatches.forEach { (name, argb) ->
                                Box(
                                    modifier = Modifier
                                        .size(width = 22.dp, height = 18.dp)
                                        .background(Color(argb))
                                        .border(1.dp, Color(0xFF333333))
                                        .clickable {
                                            val sel = primary ?: return@clickable
                                            if (sel.isLocked) return@clickable
                                            val updated = when (sel) {
                                                is TextElement -> sel.copy(colorArgb = argb)
                                                is ShapeElement -> sel.copy(fillArgb = argb, isFillTransparent = false)
                                                is LineElement -> sel.copy(colorArgb = argb)
                                                is ClipartElement -> sel.copy(tintArgb = argb)
                                            }
                                            onUpdateElement(updated)
                                        }
                                )
                            }
                        }
                        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(PmChromeShadow))
                        // Compact Classic Layers List
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .background(Color.White)
                                .verticalScroll(rememberScrollState())
                        ) {
                            doc.elements.asReversed().forEach { el ->
                                val isSel = el.id in selectedIds
                                val isWarn = el.id in collidingIds
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            when {
                                                isSel -> PmSelection
                                                isWarn -> Color(0xFFFEE2E2)
                                                else -> Color.White
                                            }
                                        )
                                        .clickable { onSelectElement(el.id, multiSelectMode) }
                                        .padding(horizontal = 4.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (el.isVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = "Visible",
                                        tint = if (isSel) Color.White else if (el.isVisible) PmInk else PmChromeShadow,
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clickable { onUpdateElement(el.withVisible(!el.isVisible)) }
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Icon(
                                        imageVector = if (el.isLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                                        contentDescription = "Lock",
                                        tint = if (isSel) Color(0xFFFDE68A) else if (el.isLocked) Color(0xFFB45309) else PmChromeShadow,
                                        modifier = Modifier
                                            .size(15.dp)
                                            .clickable { onUpdateElement(el.withLocked(!el.isLocked)) }
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = el.name,
                                        color = if (isSel) Color.White else if (isWarn) Color(0xFFB91C1C) else PmInk,
                                        fontSize = 10.sp,
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowUp,
                                        contentDescription = "Up",
                                        tint = if (isSel) Color.White else PmInkMuted,
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clickable { onBringForward(el.id) }
                                    )
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowDown,
                                        contentDescription = "Down",
                                        tint = if (isSel) Color.White else PmInkMuted,
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clickable { onSendBackward(el.id) }
                                    )
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete",
                                        tint = if (isSel) Color(0xFFFCA5A5) else Color(0xFF991B1B),
                                        modifier = Modifier
                                            .size(15.dp)
                                            .clickable { onDeleteById(el.id) }
                                    )
                                }
                                Box(modifier = Modifier.fillMaxWidth().height(0.5.dp).background(Color(0xFFE5E5E5)))
                            }
                        }
                    }
                }
            }
        }

        // 4. Signature Adobe PageMaker 7.0 Bottom Control Palette
        PageMakerControlPalette(
            doc = doc,
            primary = primary,
            selectedCount = selectedIds.size,
            collidingCount = collidingIds.size,
            tracingBwMode = tracingBwMode,
            undoCount = undoCount,
            onUpdateElement = onUpdateElement,
            onEditText = onDoubleTapText,
            onNudge = onNudge,
            onAlign = onAlign,
            onDuplicate = onDuplicate,
            onDelete = onDelete,
            onOpenCardSize = onOpenCardSize
        )
    }
}

@Composable
private fun PageMakerMenuBar(
    title: String,
    canUndo: Boolean,
    canRedo: Boolean,
    tracingBwMode: Boolean,
    hindiMode: HindiInputMode,
    multiSelectMode: Boolean,
    hasSelection: Boolean,
    primary: DesignElement?,
    showToolbox: Boolean,
    showRightPalettes: Boolean,
    onNewBlank: () -> Unit,
    onLoadSample: () -> Unit,
    onOpenProjects: () -> Unit,
    onImportEditablePdf: () -> Unit,
    onSaveNow: () -> Unit,
    onSavePreset: () -> Unit,
    onExportPdf: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    onToggleMultiSelect: () -> Unit,
    onToggleOrientation: () -> Unit,
    onOpenCardSize: () -> Unit,
    onOpenFoldSetup: () -> Unit,
    onOpenNoPrint: () -> Unit,
    onAddText: () -> Unit,
    onEditPrimaryText: () -> Unit,
    onCycleHindiMode: () -> Unit,
    onAlign: (String) -> Unit,
    onDistribute: () -> Unit,
    onGroup: () -> Unit,
    onUngroup: () -> Unit,
    onBringForward: () -> Unit,
    onSendBackward: () -> Unit,
    onOpenAssetsDrawer: () -> Unit,
    onOpenInspector: () -> Unit,
    onToggleTracingBw: () -> Unit,
    onToggleToolbox: () -> Unit,
    onToggleRightPalettes: () -> Unit,
    onResetZoom: () -> Unit,
    onSwitchToPhoneMode: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        // Classic Windows/Adobe PageMaker 7.0 Navy Title Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp)
                .background(PmTitleNavy)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "PagePro 7.0 — $title  [A4 Shadi Card & Tracing Studio]",
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            // Classic mode toggle button to jump back to Phone Mode anytime
            Row(
                modifier = Modifier
                    .background(PmChrome)
                    .bevelRaised()
                    .clickable(onClick = onSwitchToPhoneMode)
                    .padding(horizontal = 7.dp, vertical = 1.dp)
                    .testTag("workspace_mode_toggle"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(Icons.Default.Smartphone, contentDescription = "Switch to Phone Mode", tint = PmInk, modifier = Modifier.size(12.dp))
                Text("Phone Mode", color = PmInk, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Classic Horizontal Silver Menu Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(26.dp)
                .background(PmChrome)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PmMenuDropdown("File") { close ->
                PmMenuItem("New Shadi Card...") { close(); onNewBlank() }
                PmMenuItem("Open Any PDF (Edit / Trace)...") { close(); onImportEditablePdf() }
                PmMenuItem("Drafts & Presets...") { close(); onOpenProjects() }
                PmMenuItem("Load Royal Sample") { close(); onLoadSample() }
                HorizontalDivider()
                PmMenuItem("Save Draft Offline") { close(); onSaveNow() }
                PmMenuItem("Save As Preset...") { close(); onSavePreset() }
                HorizontalDivider()
                PmMenuItem("Export HD Vector PDF...") { close(); onExportPdf() }
                HorizontalDivider()
                PmMenuItem("Switch to Phone UI") { close(); onSwitchToPhoneMode() }
            }
            PmMenuDropdown("Edit") { close ->
                PmMenuItem("Undo  (Ctrl+Z)", enabled = canUndo) { close(); onUndo() }
                PmMenuItem("Redo  (Ctrl+Y)", enabled = canRedo) { close(); onRedo() }
                HorizontalDivider()
                PmMenuItem("Duplicate Selected", enabled = hasSelection) { close(); onDuplicate() }
                PmMenuItem("Delete Selected  (Del)", enabled = hasSelection) { close(); onDelete() }
                PmMenuItem(if (multiSelectMode) "✓ Multi-Select Mode" else "Multi-Select Mode") { close(); onToggleMultiSelect() }
            }
            PmMenuDropdown("Layout") { close ->
                PmMenuItem("Card Size Setup (cm)...") { close(); onOpenCardSize() }
                PmMenuItem("Toggle A4 Orientation") { close(); onToggleOrientation() }
                PmMenuItem("Fold Divider & Gap Guide...") { close(); onOpenFoldSetup() }
                PmMenuItem("No-Print Restriction Zone (a,b,c,d)...") { close(); onOpenNoPrint() }
                HorizontalDivider()
                PmMenuItem("Fit A4 Page in Window") { close(); onResetZoom() }
            }
            PmMenuDropdown("Type") { close ->
                PmMenuItem("Place New Floating Text") { close(); onAddText() }
                PmMenuItem("Edit Selected Text (Hindi 3-Mode)...") { close(); onEditPrimaryText() }
                PmMenuItem("Cycle Hindi Mode (${hindiMode.shortLabel})") { close(); onCycleHindiMode() }
            }
            PmMenuDropdown("Element") { close ->
                PmMenuItem("Center Horizontally in Card") { close(); onAlign("CENTER_H") }
                PmMenuItem("Center Vertically in Card") { close(); onAlign("CENTER_V") }
                PmMenuItem("Align Left") { close(); onAlign("LEFT") }
                PmMenuItem("Align Right") { close(); onAlign("RIGHT") }
                PmMenuItem("Distribute Equal Spacing") { close(); onDistribute() }
                HorizontalDivider()
                PmMenuItem("Group Selected") { close(); onGroup() }
                PmMenuItem("Ungroup") { close(); onUngroup() }
                HorizontalDivider()
                PmMenuItem("Bring Forward", enabled = primary != null) { close(); onBringForward() }
                PmMenuItem("Send Backward", enabled = primary != null) { close(); onSendBackward() }
            }
            PmMenuDropdown("Utilities") { close ->
                PmMenuItem("Hindi Wedding Snippets") { close(); onOpenAssetsDrawer() }
                PmMenuItem("Clipart Catalog & Upload") { close(); onOpenAssetsDrawer() }
                PmMenuItem("Open Properties Inspector") { close(); onOpenInspector() }
                PmMenuItem("Save Style Preset...") { close(); onSavePreset() }
            }
            PmMenuDropdown("View") { close ->
                PmMenuItem(if (tracingBwMode) "✓ Tracing Paper B&W" else "Tracing Paper B&W") { close(); onToggleTracingBw() }
                PmMenuItem("Fit A4 Sheet in Window") { close(); onResetZoom() }
                HorizontalDivider()
                PmMenuItem(if (showToolbox) "✓ Show Toolbox" else "Show Toolbox") { close(); onToggleToolbox() }
                PmMenuItem(if (showRightPalettes) "✓ Show Right Palettes" else "Show Right Palettes") { close(); onToggleRightPalettes() }
            }
        }
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(PmChromeShadow))
    }
}

@Composable
private fun PmMenuDropdown(label: String, content: @Composable (close: () -> Unit) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        Text(
            text = label,
            color = if (expanded) Color.White else PmInk,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .background(if (expanded) PmTitleNavy else Color.Transparent)
                .clickable { expanded = true }
                .padding(horizontal = 8.dp, vertical = 4.dp)
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = PmChromeMid
        ) {
            content { expanded = false }
        }
    }
}

@Composable
private fun PmMenuItem(label: String, enabled: Boolean = true, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(label, color = if (enabled) PmInk else PmChromeShadow, fontSize = 12.sp) },
        enabled = enabled,
        onClick = onClick
    )
}

@Composable
private fun PageMakerToolbar(
    canUndo: Boolean,
    canRedo: Boolean,
    tracingBwMode: Boolean,
    hindiMode: HindiInputMode,
    onNewBlank: () -> Unit,
    onOpenProjects: () -> Unit,
    onImportEditablePdf: () -> Unit,
    onSaveNow: () -> Unit,
    onExportPdf: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onOpenCardSize: () -> Unit,
    onToggleOrientation: () -> Unit,
    onOpenNoPrint: () -> Unit,
    onOpenFoldSetup: () -> Unit,
    onCycleHindiMode: () -> Unit,
    onToggleTracingBw: () -> Unit,
    onAlignH: () -> Unit,
    onAlignV: () -> Unit,
    onResetZoom: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp)
            .background(PmChrome)
            .bevelRaised()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        PmToolBtn(Icons.Default.NoteAdd, "New", onNewBlank)
        PmToolBtn(Icons.Default.FolderOpen, "Drafts", onOpenProjects)
        PmToolBtn(Icons.Default.FileOpen, "Open PDF", onImportEditablePdf)
        PmToolBtn(Icons.Default.Save, "Save", onSaveNow)
        PmToolBtn(Icons.Default.PictureAsPdf, "Export PDF", onExportPdf, tint = Color(0xFF991B1B), testTag = "export_pdf_button")
        PmToolbarSep()
        PmToolBtn(Icons.AutoMirrored.Filled.Undo, "Undo", onUndo, enabled = canUndo, testTag = "undo_button")
        PmToolBtn(Icons.AutoMirrored.Filled.Redo, "Redo", onRedo, enabled = canRedo, testTag = "redo_button")
        PmToolbarSep()
        PmToolBtn(Icons.Default.AspectRatio, "Card Size", onOpenCardSize)
        PmToolBtn(Icons.Default.ScreenRotation, "Rotate A4", onToggleOrientation)
        PmToolBtn(Icons.Default.Block, "No-Print", onOpenNoPrint, tint = Color(0xFFB91C1C))
        PmToolBtn(Icons.Default.VerticalSplit, "Fold", onOpenFoldSetup, tint = Color(0xFF0E7490))
        PmToolbarSep()
        PmToolBtn(Icons.Default.AlignHorizontalCenter, "Center H", onAlignH)
        PmToolBtn(Icons.Default.AlignVerticalCenter, "Center V", onAlignV)
        PmToolBtn(Icons.Default.FitScreen, "Fit Page", onResetZoom)
        PmToolbarSep()
        // Compact Hindi Mode Pill
        Row(
            modifier = Modifier
                .background(if (hindiMode != HindiInputMode.DIRECT) Color(0xFFD8D0E8) else PmChromeMid)
                .bevelRaised()
                .clickable(onClick = onCycleHindiMode)
                .padding(horizontal = 6.dp, vertical = 3.dp)
                .testTag("hindi_mode_button"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(Icons.Default.Translate, contentDescription = "Hindi Mode", tint = PmTitleNavy, modifier = Modifier.size(14.dp))
            Text(hindiMode.shortLabel, color = PmInk, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.width(3.dp))
        // Tracing Paper B&W / Color Toggle
        Row(
            modifier = Modifier
                .background(if (tracingBwMode) Color.Black else Color.White)
                .bevelRaised()
                .clickable(onClick = onToggleTracingBw)
                .padding(horizontal = 6.dp, vertical = 3.dp)
                .testTag("bw_toggle_button"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                Icons.Default.Contrast,
                contentDescription = "Tracing B&W",
                tint = if (tracingBwMode) Color.White else Color.Black,
                modifier = Modifier.size(14.dp)
            )
            Text(
                if (tracingBwMode) "B&W TRACE" else "COLOR",
                color = if (tracingBwMode) Color.White else Color.Black,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun PmToolBtn(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    tint: Color = PmInk,
    testTag: String? = null
) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .let { if (testTag != null) it.testTag(testTag) else it }
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (enabled) tint else PmChromeShadow,
            modifier = Modifier.size(17.dp)
        )
    }
}

@Composable
private fun PmToolbarSep() {
    Row(modifier = Modifier.padding(horizontal = 3.dp)) {
        Box(modifier = Modifier.width(1.dp).height(20.dp).background(PmChromeShadow))
        Box(modifier = Modifier.width(1.dp).height(20.dp).background(PmChromeLight))
    }
}

/**
 * Classic Floating 2-Column Adobe PageMaker 7.0 Vertical Toolbox
 */
@Composable
private fun PageMakerToolbox(
    activeTool: ActiveTool,
    onSelectPointer: () -> Unit,
    onSelectText: () -> Unit,
    onRotatePrimary: () -> Unit,
    onAddLine: (LineStyle) -> Unit,
    onAddShape: (ShapeKind) -> Unit,
    onOpenNoPrint: () -> Unit,
    onOpenFoldSetup: () -> Unit,
    onOpenSnippets: () -> Unit,
    onOpenClipart: () -> Unit,
    onFitZoom: () -> Unit,
    onOpenInspector: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(66.dp)
            .fillMaxHeight()
            .background(PmChrome)
            .padding(2.dp)
            .bevelRaised()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Iconic Navy Toolbox Header Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(16.dp)
                .background(PmTitleNavy),
            contentAlignment = Alignment.Center
        ) {
            Text("Tools", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(2.dp))

        // Row 1: Pointer | Text (T)
        Row {
            PmToolboxCell(Icons.Default.NearMe, "Pointer", active = activeTool == ActiveTool.SELECT, onClick = onSelectPointer)
            PmToolboxCell(Icons.Default.TextFields, "Text Tool", active = activeTool == ActiveTool.TEXT, onClick = onSelectText, testTag = "text_tool_button")
        }
        // Row 2: Rotate | Crop/Inspector
        Row {
            PmToolboxCell(Icons.Default.Rotate90DegreesCw, "Rotate 90°", onClick = onRotatePrimary)
            PmToolboxCell(Icons.Default.Edit, "Properties", onClick = onOpenInspector)
        }
        // Row 3: Line | Double Line
        Row {
            PmToolboxCell(Icons.Default.HorizontalRule, "Solid Line", onClick = { onAddLine(LineStyle.SOLID) })
            PmToolboxCell(Icons.Default.ViewAgenda, "Double Line", onClick = { onAddLine(LineStyle.DOUBLE) })
        }
        // Row 4: Rectangle | Pill Banner
        Row {
            PmToolboxCell(Icons.Default.CropSquare, "Rectangle", onClick = { onAddShape(ShapeKind.RECTANGLE) })
            PmToolboxCell(Icons.Default.PanoramaFishEye, "Pill Banner", onClick = { onAddShape(ShapeKind.ROUNDED_PILL) })
        }
        // Row 5: Circle | Diamond
        Row {
            PmToolboxCell(Icons.Default.RadioButtonUnchecked, "Circle", onClick = { onAddShape(ShapeKind.CIRCLE) })
            PmToolboxCell(Icons.Default.ChangeHistory, "Diamond", onClick = { onAddShape(ShapeKind.DIAMOND) })
        }
        // Row 6: No-Print Zone | Fold Guide
        Row {
            PmToolboxCell(Icons.Default.Block, "No-Print", onClick = onOpenNoPrint, tint = Color(0xFFB91C1C))
            PmToolboxCell(Icons.Default.VerticalSplit, "Fold Guide", onClick = onOpenFoldSetup, tint = Color(0xFF0E7490))
        }
        // Row 7: Snippets | Clipart
        Row {
            PmToolboxCell(Icons.Default.AutoAwesome, "Snippets", onClick = onOpenSnippets, tint = Color(0xFF6D28D9))
            PmToolboxCell(Icons.Default.Image, "Clipart", onClick = onOpenClipart, tint = Color(0xFF0F766E))
        }
        // Row 8: Oval | Fit Zoom
        Row {
            PmToolboxCell(Icons.Default.Circle, "Oval", onClick = { onAddShape(ShapeKind.OVAL) })
            PmToolboxCell(Icons.Default.FitScreen, "Fit Page", onClick = onFitZoom)
        }
    }
}

@Composable
private fun PmToolboxCell(
    icon: ImageVector,
    label: String,
    active: Boolean = false,
    tint: Color = PmInk,
    testTag: String? = null,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .background(if (active) Color.White else PmChrome)
            .let { if (active) it.bevelSunken() else it.bevelRaised() }
            .let { if (testTag != null) it.testTag(testTag) else it }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = label, tint = if (active) PmTitleNavy else tint, modifier = Modifier.size(16.dp))
    }
}

/**
 * Signature Adobe PageMaker 7.0 Bottom Control Palette:
 * Exact X/Y/W/H mm metrics, Font pt / Stroke / Rotation steppers, 0.5mm micro-nudge pad, and single-page tab!
 */
@Composable
private fun PageMakerControlPalette(
    doc: CardDocument,
    primary: DesignElement?,
    selectedCount: Int,
    collidingCount: Int,
    tracingBwMode: Boolean,
    undoCount: Int,
    onUpdateElement: (DesignElement) -> Unit,
    onEditText: (TextElement) -> Unit,
    onNudge: (Float, Float) -> Unit,
    onAlign: (String) -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    onOpenCardSize: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .background(PmChrome)
            .bevelRaised()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Classic dog-eared single page tab [ 1 ] (strictly 1 card per A4 sheet!)
        Row(
            modifier = Modifier
                .background(Color.White)
                .border(1.dp, PmChromeDark)
                .clickable(onClick = onOpenCardSize)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(14.dp, 16.dp)
                    .background(PmTitleNavy),
                contentAlignment = Alignment.Center
            ) {
                Text("1", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
            Text("A4 ${fmt1(doc.cardWidthMm / 10f)}×${fmt1(doc.cardHeightMm / 10f)}cm", color = PmInk, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }

        PmToolbarSep()

        if (primary != null) {
            PmReadoutBox("X", "${fmt1(primary.xMm)} mm")
            PmReadoutBox("Y", "${fmt1(primary.yMm)} mm")
            PmReadoutBox("W", "${fmt1(primary.widthMm)} mm")
            PmReadoutBox("H", "${fmt1(primary.heightMm)} mm")

            if (primary is TextElement) {
                PmStepperControl("pt", fmt1(primary.fontSizePt),
                    onMinus = { onUpdateElement(primary.copy(fontSizePt = (primary.fontSizePt - 1f).coerceAtLeast(6f))) },
                    onPlus = { onUpdateElement(primary.copy(fontSizePt = (primary.fontSizePt + 1f).coerceAtMost(72f))) }
                )
                PmStepperControl("Stk", String.format("%+.1f", primary.syntheticStrokePt),
                    onMinus = { onUpdateElement(primary.copy(syntheticStrokePt = (primary.syntheticStrokePt - 0.1f).coerceAtLeast(-0.3f))) },
                    onPlus = { onUpdateElement(primary.copy(syntheticStrokePt = (primary.syntheticStrokePt + 0.1f).coerceAtMost(2.0f))) }
                )
                Box(
                    modifier = Modifier
                        .background(PmChromeMid)
                        .bevelRaised()
                        .clickable { onEditText(primary) }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("Edit Hindi", color = PmTitleNavy, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            PmStepperControl("Rot", "${primary.rotationDeg.roundToInt()}°",
                onMinus = { onUpdateElement(primary.withRotation(primary.rotationDeg - 5f)) },
                onPlus = { onUpdateElement(primary.withRotation(primary.rotationDeg + 5f)) }
            )

            PmToolbarSep()

            // Micro-nudge pad (0.5 mm precision!)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("0.5mm", color = PmInkMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                PmMiniBtn(Icons.Default.KeyboardArrowLeft, "Left") { onNudge(-0.5f, 0f) }
                PmMiniBtn(Icons.Default.KeyboardArrowUp, "Up") { onNudge(0f, -0.5f) }
                PmMiniBtn(Icons.Default.KeyboardArrowDown, "Down") { onNudge(0f, 0.5f) }
                PmMiniBtn(Icons.Default.KeyboardArrowRight, "Right") { onNudge(0.5f, 0f) }
            }
            PmMiniBtn(Icons.Default.ContentCopy, "Duplicate") { onDuplicate() }
            PmMiniBtn(Icons.Default.Delete, "Delete", tint = Color(0xFFB91C1C)) { onDelete() }
        } else {
            Text(
                text = "Select any object on the pasteboard to inspect exact mm coordinates, font size, stroke & rotation.",
                color = PmInkMuted,
                fontSize = 10.sp
            )
        }

        PmToolbarSep()

        Text(
            text = if (collidingCount > 0) "⚠ $collidingCount No-Print Overlap!"
            else "${if (tracingBwMode) "B&W TRACE" else "COLOR"} • Undo:$undoCount • Sel:$selectedCount",
            color = if (collidingCount > 0) Color(0xFFB91C1C) else PmInkMuted,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun PmReadoutBox(label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        Text("$label:", color = PmInk, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Box(
            modifier = Modifier
                .background(Color.White)
                .bevelSunken()
                .padding(horizontal = 5.dp, vertical = 2.dp)
        ) {
            Text(value, color = PmInk, fontSize = 10.sp)
        }
    }
}

@Composable
private fun PmStepperControl(label: String, value: String, onMinus: () -> Unit, onPlus: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        Text("$label:", color = PmInk, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Box(
            modifier = Modifier
                .size(20.dp)
                .background(PmChromeMid)
                .bevelRaised()
                .clickable(onClick = onMinus),
            contentAlignment = Alignment.Center
        ) { Text("-", color = PmInk, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
        Box(
            modifier = Modifier
                .background(Color.White)
                .bevelSunken()
                .padding(horizontal = 5.dp, vertical = 2.dp)
        ) { Text(value, color = PmInk, fontSize = 10.sp) }
        Box(
            modifier = Modifier
                .size(20.dp)
                .background(PmChromeMid)
                .bevelRaised()
                .clickable(onClick = onPlus),
            contentAlignment = Alignment.Center
        ) { Text("+", color = PmInk, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
    }
}

@Composable
private fun PmMiniBtn(icon: ImageVector, desc: String, tint: Color = PmInk, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(24.dp)
            .background(PmChromeMid)
            .bevelRaised()
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = desc, tint = tint, modifier = Modifier.size(14.dp))
    }
}

@Composable
private fun PmPaletteTitleBar(
    title: String,
    actionLabel: String? = null,
    onAction: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(20.dp)
            .background(PmTitleNavy)
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (actionLabel != null) {
            Text(
                text = actionLabel,
                color = Color.White,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .background(PmTitleAccent)
                    .clickable(onClick = onAction)
                    .padding(horizontal = 6.dp, vertical = 1.dp)
            )
        }
    }
}

// Classic 3D Windows 98 / Adobe PageMaker 7.0 Bevel Draw Modifiers
private fun Modifier.bevelRaised(): Modifier = this.drawBehind {
    val w = size.width
    val h = size.height
    drawLine(PmChromeLight, Offset(0f, 0f), Offset(w, 0f), 1.5f)
    drawLine(PmChromeLight, Offset(0f, 0f), Offset(0f, h), 1.5f)
    drawLine(PmChromeDark, Offset(0f, h - 1f), Offset(w, h - 1f), 1.5f)
    drawLine(PmChromeDark, Offset(w - 1f, 0f), Offset(w - 1f, h), 1.5f)
}

private fun Modifier.bevelSunken(): Modifier = this.drawBehind {
    val w = size.width
    val h = size.height
    drawLine(PmChromeDark, Offset(0f, 0f), Offset(w, 0f), 1.5f)
    drawLine(PmChromeDark, Offset(0f, 0f), Offset(0f, h), 1.5f)
    drawLine(PmChromeLight, Offset(0f, h - 1f), Offset(w, h - 1f), 1.5f)
    drawLine(PmChromeLight, Offset(w - 1f, 0f), Offset(w - 1f, h), 1.5f)
}

private fun fmt1(v: Float): String =
    if (v == v.toInt().toFloat()) v.toInt().toString() else String.format("%.1f", v)
