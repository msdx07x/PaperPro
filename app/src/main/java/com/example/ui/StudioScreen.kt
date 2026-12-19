package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ActiveTool
import com.example.data.WorkspaceMode
import com.example.ui.canvas.A4WorkspaceCanvas
import com.example.ui.components.CardSizeSetupDialog
import com.example.ui.components.ExportPdfDialog
import com.example.ui.components.FoldSetupDialog
import com.example.ui.components.HindiTextEditorDialog
import com.example.ui.components.ImportExternalPdfDialog
import com.example.ui.components.InspectorAndLayersPanel
import com.example.ui.components.NoPrintZoneDialog
import com.example.ui.components.PageMakerLaptopShell
import com.example.ui.components.PageProSplashScreen
import com.example.ui.components.ProjectsAndPresetsPanel
import com.example.ui.components.ResumeDraftPromptDialog
import com.example.ui.components.SavePresetDialog
import com.example.ui.components.StudioTopBar
import com.example.ui.components.ToolsAndAssetsPanel
import com.example.ui.theme.GuideCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletBright
import com.example.ui.theme.VioletContainer
import com.example.ui.theme.VioletPrimary
import com.example.ui.viewmodel.ActiveSheet
import com.example.ui.viewmodel.StudioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudioScreen(
    viewModel: StudioViewModel
) {
    val context = LocalContext.current
    val ui by viewModel.uiState.collectAsStateWithLifecycle()
    val drafts by viewModel.drafts.collectAsStateWithLifecycle()
    val presets by viewModel.presets.collectAsStateWithLifecycle()
    val customFonts by viewModel.customFonts.collectAsStateWithLifecycle()
    val snackbarHost = remember { SnackbarHostState() }

    // Zero-permission Pickers & SAF Document Launchers (Play Policy compliant!)
    val clipartPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> uri?.let { viewModel.importCustomImageClipart(context, it) } }

    val fontPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let { viewModel.importCustomFont(context, it) } }

    val pdfImportPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let { viewModel.importEditablePdf(context, it) } }

    val presetImportPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let { viewModel.importPresetJson(context, it) } }

    // Toast feedback
    LaunchedEffect(ui.statusToast) {
        val msg = ui.statusToast
        if (msg != null) {
            snackbarHost.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    // Back gesture closes bottom sheets first
    BackHandler(enabled = ui.activeSheet != ActiveSheet.NONE) {
        viewModel.closeSheets()
    }

    Box(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpanded = maxWidth >= 820.dp
            LaunchedEffect(isExpanded) {
                viewModel.applyAutoWorkspaceMode(isExpanded)
            }

            Scaffold(
                containerColor = ObsidianBg,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = { SnackbarHost(snackbarHost) },
                topBar = {
                    if (ui.workspaceMode == WorkspaceMode.PHONE) {
                        StudioTopBar(
                            canUndo = ui.undoStack.canUndo,
                            canRedo = ui.undoStack.canRedo,
                            tracingBwMode = ui.tracingBwMode,
                            hindiMode = ui.hindiMode,
                            workspaceMode = ui.workspaceMode,
                            activeTool = ui.activeTool,
                            onUndo = viewModel::undo,
                            onRedo = viewModel::redo,
                            onToggleTextTool = {
                                viewModel.setActiveTool(
                                    if (ui.activeTool == ActiveTool.TEXT) ActiveTool.SELECT else ActiveTool.TEXT
                                )
                            },
                            onCycleHindiMode = viewModel::cycleHindiMode,
                            onToggleTracingBw = viewModel::toggleTracingBwMode,
                            onToggleWorkspaceMode = viewModel::toggleWorkspaceMode,
                            onResetZoom = viewModel::resetZoom,
                            onOpenProjects = { viewModel.setActiveSheet(ActiveSheet.PROJECTS_AND_PRESETS) },
                            onExportPdf = { viewModel.setShowExportDialog(true) },
                            modifier = Modifier.statusBarsPadding()
                        )
                    }
                },
                bottomBar = {
                    if (ui.workspaceMode == WorkspaceMode.PHONE) {
                        PhoneBottomDock(
                            activeSheet = ui.activeSheet,
                            multiSelectMode = ui.multiSelectMode,
                            hasSelection = ui.selectedIds.isNotEmpty(),
                            onTools = { viewModel.setActiveSheet(ActiveSheet.TOOLS_AND_ASSETS) },
                            onProperties = { viewModel.setActiveSheet(ActiveSheet.INSPECTOR) },
                            onLayers = { viewModel.setActiveSheet(ActiveSheet.LAYERS) },
                            onToggleMultiSelect = viewModel::toggleMultiSelectMode,
                            modifier = Modifier.navigationBarsPadding()
                        )
                    }
                }
            ) { innerPadding ->
                if (ui.workspaceMode == WorkspaceMode.LAPTOP) {
                    // Authentic Classic Adobe PageMaker 7.0 Desktop UI
                    PageMakerLaptopShell(
                        doc = ui.document,
                        selectedIds = ui.selectedIds,
                        collidingIds = ui.collidingIds,
                        snapGuides = ui.snapGuides,
                        canUndo = ui.undoStack.canUndo,
                        canRedo = ui.undoStack.canRedo,
                        undoCount = ui.undoStack.undoCount,
                        tracingBwMode = ui.tracingBwMode,
                        hindiMode = ui.hindiMode,
                        activeTool = ui.activeTool,
                        multiSelectMode = ui.multiSelectMode,
                        zoomResetVersion = ui.zoomResetVersion,
                        customFonts = customFonts,
                        onSelectElement = viewModel::selectElement,
                        onDoubleTapText = viewModel::openTextEditor,
                        onPlaceTextAt = { x, y -> viewModel.addTextAt(x, y) },
                        onBeginDrag = viewModel::beginDrag,
                        onDragSelectedBy = viewModel::dragSelectedBy,
                        onEndDrag = viewModel::endDrag,
                        onResizeElement = viewModel::resizeElement,
                        onUndo = viewModel::undo,
                        onRedo = viewModel::redo,
                        onSetActiveTool = viewModel::setActiveTool,
                        onToggleMultiSelect = viewModel::toggleMultiSelectMode,
                        onCycleHindiMode = viewModel::cycleHindiMode,
                        onToggleTracingBw = viewModel::toggleTracingBwMode,
                        onSwitchToPhoneMode = viewModel::toggleWorkspaceMode,
                        onResetZoom = viewModel::resetZoom,
                        onOpenCardSize = { viewModel.setShowCardSizeDialog(true) },
                        onToggleOrientation = viewModel::toggleOrientation,
                        onOpenNoPrint = { viewModel.setShowNoPrintDialog(true) },
                        onRemoveNoPrint = viewModel::removeNoPrintZone,
                        onOpenFoldSetup = { viewModel.setShowFoldDialog(true) },
                        onAddText = viewModel::addCenteredText,
                        onAddShape = viewModel::addShape,
                        onAddLine = viewModel::addLine,
                        onInsertSnippet = viewModel::insertSnippet,
                        onAddClipart = viewModel::addBuiltinClipart,
                        onUploadCustomClipart = {
                            clipartPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        onUploadCustomFont = { fontPicker.launch(arrayOf("*/*")) },
                        onUpdateElement = viewModel::updateElement,
                        onDuplicate = viewModel::duplicateSelected,
                        onDelete = viewModel::deleteSelected,
                        onDeleteById = viewModel::deleteElementById,
                        onGroup = viewModel::groupSelected,
                        onUngroup = viewModel::ungroupSelected,
                        onAlign = viewModel::alignSelectedToCard,
                        onDistribute = viewModel::distributeSelectedHorizontally,
                        onNudge = viewModel::nudgeSelected,
                        onBringForward = viewModel::bringForward,
                        onSendBackward = viewModel::sendBackward,
                        onNewBlank = viewModel::createNewBlankCard,
                        onLoadSample = viewModel::loadStarterSample,
                        onSaveNow = viewModel::saveDraftNow,
                        onSavePreset = { viewModel.setShowSavePresetDialog(true) },
                        onOpenProjects = { viewModel.setActiveSheet(ActiveSheet.PROJECTS_AND_PRESETS) },
                        onImportEditablePdf = { pdfImportPicker.launch(arrayOf("application/pdf")) },
                        onExportPdf = { viewModel.setShowExportDialog(true) },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .navigationBarsPadding()
                    )
                } else {
                    // Phone Mode: Maximum A4 Canvas Screen Space + Collapsible Bottom Sheets
                    A4WorkspaceCanvas(
                        doc = ui.document,
                        selectedIds = ui.selectedIds,
                        collidingIds = ui.collidingIds,
                        snapGuides = ui.snapGuides,
                        tracingBwMode = ui.tracingBwMode,
                        activeTool = ui.activeTool,
                        multiSelectMode = ui.multiSelectMode,
                        zoomRequestVersion = ui.zoomResetVersion,
                        classicPageMakerTheme = false,
                        modifier = Modifier.fillMaxSize().padding(innerPadding),
                        onSelectElement = viewModel::selectElement,
                        onDoubleTapText = viewModel::openTextEditor,
                        onPlaceTextAt = { x, y -> viewModel.addTextAt(x, y) },
                        onBeginDrag = viewModel::beginDrag,
                        onDragSelectedBy = viewModel::dragSelectedBy,
                        onEndDrag = viewModel::endDrag,
                        onResizeElement = viewModel::resizeElement
                    )
                }
            }
        }

        // Bottom Sheet Drawers (Phone Mode + Projects panel for both modes)
        if (ui.activeSheet != ActiveSheet.NONE) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = viewModel::closeSheets,
                sheetState = sheetState,
                containerColor = StudioSurface
            ) {
                Box(modifier = Modifier.fillMaxWidth().height(490.dp)) {
                    when (ui.activeSheet) {
                        ActiveSheet.TOOLS_AND_ASSETS -> ToolsAndAssetsPanel(
                            doc = ui.document,
                            onOpenCardSize = { viewModel.closeSheets(); viewModel.setShowCardSizeDialog(true) },
                            onToggleOrientation = viewModel::toggleOrientation,
                            onOpenNoPrint = { viewModel.closeSheets(); viewModel.setShowNoPrintDialog(true) },
                            onRemoveNoPrint = viewModel::removeNoPrintZone,
                            onOpenFoldSetup = { viewModel.closeSheets(); viewModel.setShowFoldDialog(true) },
                            onAddText = { viewModel.closeSheets(); viewModel.addCenteredText() },
                            onAddShape = { viewModel.addShape(it); viewModel.closeSheets() },
                            onAddWhiteOutPatch = { viewModel.addWhiteOutPatch(); viewModel.closeSheets() },
                            onAddLine = { viewModel.addLine(it); viewModel.closeSheets() },
                            onInsertSnippet = { viewModel.insertSnippet(it); viewModel.closeSheets() },
                            onAddClipart = { k, n, w, h -> viewModel.addBuiltinClipart(k, n, w, h); viewModel.closeSheets() },
                            onUploadCustomClipart = {
                                clipartPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                viewModel.closeSheets()
                            }
                        )
                        ActiveSheet.INSPECTOR, ActiveSheet.LAYERS -> InspectorAndLayersPanel(
                            elements = ui.document.elements,
                            selectedIds = ui.selectedIds,
                            collidingIds = ui.collidingIds,
                            customFonts = customFonts,
                            initialTab = if (ui.activeSheet == ActiveSheet.LAYERS) 1 else 0,
                            onSelectElement = viewModel::selectElement,
                            onUpdateElement = viewModel::updateElement,
                            onEditText = { viewModel.closeSheets(); viewModel.openTextEditor(it) },
                            onUploadCustomFont = { fontPicker.launch(arrayOf("*/*")) },
                            onDuplicate = viewModel::duplicateSelected,
                            onDelete = viewModel::deleteSelected,
                            onDeleteById = viewModel::deleteElementById,
                            onGroup = viewModel::groupSelected,
                            onUngroup = viewModel::ungroupSelected,
                            onAlign = viewModel::alignSelectedToCard,
                            onDistribute = viewModel::distributeSelectedHorizontally,
                            onNudge = viewModel::nudgeSelected,
                            onBringForward = viewModel::bringForward,
                            onSendBackward = viewModel::sendBackward
                        )
                        ActiveSheet.PROJECTS_AND_PRESETS -> ProjectsAndPresetsPanel(
                            drafts = drafts,
                            presets = presets,
                            onNewBlank = viewModel::createNewBlankCard,
                            onLoadSample = viewModel::loadStarterSample,
                            onSaveNow = viewModel::saveDraftNow,
                            onOpenSavePreset = { viewModel.closeSheets(); viewModel.setShowSavePresetDialog(true) },
                            onImportEditablePdf = { pdfImportPicker.launch(arrayOf("application/pdf")) },
                            onImportPresetJson = { presetImportPicker.launch(arrayOf("application/json", "*/*")) },
                            onLoadDraft = viewModel::loadDraft,
                            onDeleteDraft = viewModel::deleteDraft,
                            onApplyPreset = viewModel::applyPreset,
                            onSharePreset = { viewModel.sharePresetJson(context, it) },
                            onDeletePreset = viewModel::deletePreset
                        )
                        ActiveSheet.NONE -> {}
                    }
                }
            }
        }

        // Precision Modals
        if (ui.showCardSizeDialog) {
            CardSizeSetupDialog(
                doc = ui.document,
                onDismiss = { viewModel.setShowCardSizeDialog(false) },
                onConfirm = viewModel::updateCardSetup
            )
        }
        if (ui.showNoPrintDialog) {
            NoPrintZoneDialog(
                doc = ui.document,
                onDismiss = { viewModel.setShowNoPrintDialog(false) },
                onAddZone = viewModel::addNoPrintZone
            )
        }
        if (ui.showFoldDialog) {
            FoldSetupDialog(
                doc = ui.document,
                onDismiss = { viewModel.setShowFoldDialog(false) },
                onApply = viewModel::updateFoldConfig
            )
        }
        ui.editingTextElement?.let { el ->
            HindiTextEditorDialog(
                element = el,
                mode = ui.hindiMode,
                onChangeMode = viewModel::setHindiMode,
                onDismiss = viewModel::closeTextEditor,
                onSaveText = { newTxt ->
                    viewModel.updateElement(el.copy(text = newTxt, name = newTxt.lineSequence().firstOrNull()?.take(20) ?: el.name))
                    viewModel.closeTextEditor()
                }
            )
        }
        if (ui.showExportDialog) {
            ExportPdfDialog(
                doc = ui.document,
                defaultBw = ui.tracingBwMode,
                isExporting = ui.isExporting,
                onDismiss = { viewModel.setShowExportDialog(false) },
                onExport = { bw, scaleBar -> viewModel.exportAndSharePdf(context, bw, scaleBar) }
            )
        }
        if (ui.showSavePresetDialog) {
            SavePresetDialog(
                hasSelection = ui.selectedIds.isNotEmpty(),
                onDismiss = { viewModel.setShowSavePresetDialog(false) },
                onSave = viewModel::savePreset
            )
        }
        // Auto-save Resume Last Card prompt (only after splash dismisses)
        if (!ui.showSplash && ui.resumeDraftCandidate != null) {
            ResumeDraftPromptDialog(
                draft = ui.resumeDraftCandidate!!,
                onResume = viewModel::resumeLastDraft,
                onDismiss = viewModel::dismissResumePrompt
            )
        }
        // Ready-made multi-page PDF picker dialog
        ui.pendingExternalPdf?.let { pdf ->
            ImportExternalPdfDialog(
                fileName = pdf.fileName,
                pageCount = pdf.pageCount,
                widthMm = pdf.firstPageWidthMm,
                heightMm = pdf.firstPageHeightMm,
                onDismiss = viewModel::dismissPendingExternalPdf,
                onImport = { pageIdx, replace ->
                    viewModel.importExternalPdfPage(context, pdf.uri, pdf.fileName, pageIdx, replace)
                }
            )
        }

        // Branded PagePro Splash Screen (uses user-provided portrait & landscape artwork!)
        AnimatedVisibility(
            visible = ui.showSplash,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            PageProSplashScreen(onFinished = viewModel::dismissSplash)
        }
    }
}

@Composable
private fun PhoneBottomDock(
    activeSheet: ActiveSheet,
    multiSelectMode: Boolean,
    hasSelection: Boolean,
    onTools: () -> Unit,
    onProperties: () -> Unit,
    onLayers: () -> Unit,
    onToggleMultiSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(color = StudioSurface, modifier = modifier.fillMaxWidth()) {
        Column {
            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(StudioBorder))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                DockItem(
                    icon = Icons.Default.AddBox,
                    label = "Add & Setup",
                    active = activeSheet == ActiveSheet.TOOLS_AND_ASSETS,
                    testTag = "dock_tools_button",
                    onClick = onTools
                )
                DockItem(
                    icon = Icons.Default.Tune,
                    label = "Properties",
                    active = activeSheet == ActiveSheet.INSPECTOR,
                    highlightDot = hasSelection,
                    testTag = "dock_properties_button",
                    onClick = onProperties
                )
                DockItem(
                    icon = Icons.Default.Layers,
                    label = "Layers",
                    active = activeSheet == ActiveSheet.LAYERS,
                    testTag = "dock_layers_button",
                    onClick = onLayers
                )
                DockItem(
                    icon = Icons.Default.SelectAll,
                    label = if (multiSelectMode) "Multi ON" else "Multi",
                    active = multiSelectMode,
                    accent = GuideCyan,
                    testTag = "dock_multiselect_button",
                    onClick = onToggleMultiSelect
                )
            }
        }
    }
}

@Composable
private fun DockItem(
    icon: ImageVector,
    label: String,
    active: Boolean,
    accent: Color = VioletPrimary,
    highlightDot: Boolean = false,
    testTag: String,
    onClick: () -> Unit
) {
    val bg = if (active) VioletContainer else StudioSurfaceElevated
    val fg = if (active) VioletBright else TextSecondary
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(1.dp, if (active) accent else Color.Transparent, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box {
                Icon(icon, contentDescription = label, tint = fg, modifier = Modifier.size(20.dp))
                if (highlightDot && !active) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .align(Alignment.TopEnd)
                            .clip(RoundedCornerShape(4.dp))
                            .background(GuideCyan)
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(label, color = fg, fontSize = 10.sp, fontWeight = FontWeight.Medium)
        }
    }
}
