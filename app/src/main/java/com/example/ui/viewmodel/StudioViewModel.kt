package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ActiveTool
import com.example.data.AppDatabase
import com.example.data.CardDocument
import com.example.data.ClipartElement
import com.example.data.ClipartSource
import com.example.data.CustomFontEntity
import com.example.data.DesignElement
import com.example.data.DocumentJsonCodec
import com.example.data.DraftEntity
import com.example.data.FoldConfig
import com.example.data.FoldDirection
import com.example.data.FoldType
import com.example.data.HindiInputMode
import com.example.data.LineElement
import com.example.data.LineStyle
import com.example.data.NoPrintZone
import com.example.data.PageOrientation
import com.example.data.PresetEntity
import com.example.data.ShapeElement
import com.example.data.ShapeKind
import com.example.data.SnapGuide
import com.example.data.StudioRepository
import com.example.data.TextAlignMode
import com.example.data.TextElement
import com.example.data.UndoStack
import com.example.data.WorkspaceMode
import com.example.engine.FontRegistry
import com.example.engine.PdfVectorEngine
import com.example.engine.WeddingSnippet
import com.example.engine.WeddingSnippets
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlin.math.abs

enum class ActiveSheet {
    NONE,
    TOOLS_AND_ASSETS,
    INSPECTOR,
    LAYERS,
    PROJECTS_AND_PRESETS
}

data class PendingExternalPdf(
    val uri: Uri,
    val fileName: String,
    val pageCount: Int,
    val firstPageWidthMm: Float,
    val firstPageHeightMm: Float
)

data class StudioUiState(
    val showSplash: Boolean = true,
    val document: CardDocument = WeddingSnippets.createStarterDocument(),
    val selectedIds: Set<String> = emptySet(),
    val collidingIds: Set<String> = emptySet(),
    val snapGuides: List<SnapGuide> = emptyList(),
    val undoStack: UndoStack<CardDocument> = UndoStack(),
    val tracingBwMode: Boolean = false,
    val hindiMode: HindiInputMode = HindiInputMode.HINGLISH,
    val workspaceMode: WorkspaceMode = WorkspaceMode.PHONE,
    val userOverrodeMode: Boolean = false,
    val activeTool: ActiveTool = ActiveTool.SELECT,
    val multiSelectMode: Boolean = false,
    val activeSheet: ActiveSheet = ActiveSheet.NONE,
    val zoomResetVersion: Int = 0,
    // Dialog states
    val showCardSizeDialog: Boolean = false,
    val showNoPrintDialog: Boolean = false,
    val showFoldDialog: Boolean = false,
    val showExportDialog: Boolean = false,
    val showSavePresetDialog: Boolean = false,
    val editingTextElement: TextElement? = null,
    val resumeDraftCandidate: DraftEntity? = null,
    val statusToast: String? = null,
    val isExporting: Boolean = false,
    val lastExportedPdf: File? = null,
    val pendingExternalPdf: PendingExternalPdf? = null
) {
    val primarySelected: DesignElement?
        get() = selectedIds.firstOrNull()?.let { id -> document.elements.firstOrNull { it.id == id } }
}

class StudioViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = StudioRepository(AppDatabase.getInstance(application).studioDao())

    private val _uiState = MutableStateFlow(StudioUiState())
    val uiState: StateFlow<StudioUiState> = _uiState.asStateFlow()

    val drafts: StateFlow<List<DraftEntity>> = repo.drafts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val presets: StateFlow<List<PresetEntity>> = repo.presets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customFonts: StateFlow<List<CustomFontEntity>> = repo.customFonts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var autoSaveJob: Job? = null
    private var dragSnapshotTaken = false

    init {
        viewModelScope.launch {
            repo.customFonts.collect { list ->
                FontRegistry.registerCustomFonts(list)
            }
        }
        viewModelScope.launch {
            val last = repo.getLastDraft()
            if (last != null) {
                _uiState.update { it.copy(resumeDraftCandidate = last) }
            }
        }
    }

    fun dismissSplash() {
        _uiState.update { it.copy(showSplash = false) }
    }

    fun applyAutoWorkspaceMode(isExpandedWidth: Boolean) {
        _uiState.update { state ->
            if (state.userOverrodeMode) state
            else state.copy(workspaceMode = if (isExpandedWidth) WorkspaceMode.LAPTOP else WorkspaceMode.PHONE)
        }
    }

    fun toggleWorkspaceMode() {
        _uiState.update {
            val next = if (it.workspaceMode == WorkspaceMode.PHONE) WorkspaceMode.LAPTOP else WorkspaceMode.PHONE
            it.copy(workspaceMode = next, userOverrodeMode = true, activeSheet = ActiveSheet.NONE)
        }
    }

    fun setWorkspaceMode(mode: WorkspaceMode) {
        _uiState.update { it.copy(workspaceMode = mode, userOverrodeMode = true, activeSheet = ActiveSheet.NONE) }
    }

    fun setActiveSheet(sheet: ActiveSheet) {
        _uiState.update { it.copy(activeSheet = if (it.activeSheet == sheet) ActiveSheet.NONE else sheet) }
    }

    fun closeSheets() {
        _uiState.update { it.copy(activeSheet = ActiveSheet.NONE) }
    }

    fun toggleTracingBwMode() {
        _uiState.update {
            it.copy(
                tracingBwMode = !it.tracingBwMode,
                statusToast = if (!it.tracingBwMode) "Tracing Paper B&W Mode ON" else "Color Preview Mode ON"
            )
        }
    }

    fun cycleHindiMode() {
        val next = when (_uiState.value.hindiMode) {
            HindiInputMode.HINGLISH -> HindiInputMode.KEYPAD
            HindiInputMode.KEYPAD -> HindiInputMode.DIRECT
            HindiInputMode.DIRECT -> HindiInputMode.HINGLISH
        }
        _uiState.update { it.copy(hindiMode = next, statusToast = "Typing: ${next.fullLabel}") }
    }

    fun setHindiMode(mode: HindiInputMode) {
        _uiState.update { it.copy(hindiMode = mode) }
    }

    fun setActiveTool(tool: ActiveTool) {
        _uiState.update { it.copy(activeTool = tool) }
    }

    fun toggleMultiSelectMode() {
        _uiState.update {
            it.copy(
                multiSelectMode = !it.multiSelectMode,
                statusToast = if (!it.multiSelectMode) "Multi-Select ON" else "Multi-Select OFF"
            )
        }
    }

    fun resetZoom() {
        _uiState.update { it.copy(zoomResetVersion = it.zoomResetVersion + 1) }
    }

    fun clearToast() {
        _uiState.update { it.copy(statusToast = null) }
    }

    // Dialog toggles
    fun setShowCardSizeDialog(show: Boolean) = _uiState.update { it.copy(showCardSizeDialog = show) }
    fun setShowNoPrintDialog(show: Boolean) = _uiState.update { it.copy(showNoPrintDialog = show) }
    fun setShowFoldDialog(show: Boolean) = _uiState.update { it.copy(showFoldDialog = show) }
    fun setShowExportDialog(show: Boolean) = _uiState.update { it.copy(showExportDialog = show) }
    fun setShowSavePresetDialog(show: Boolean) = _uiState.update { it.copy(showSavePresetDialog = show) }
    fun openTextEditor(el: TextElement) = _uiState.update { it.copy(editingTextElement = el) }
    fun closeTextEditor() = _uiState.update { it.copy(editingTextElement = null) }

    fun resumeLastDraft() {
        val cand = _uiState.value.resumeDraftCandidate ?: return
        val decoded = DocumentJsonCodec.decodeDocument(cand.jsonPayload)
        if (decoded != null) {
            _uiState.update {
                it.copy(
                    document = decoded,
                    selectedIds = emptySet(),
                    collidingIds = decoded.collidingElementIds(),
                    undoStack = it.undoStack.clear(),
                    resumeDraftCandidate = null,
                    zoomResetVersion = it.zoomResetVersion + 1,
                    statusToast = "Resumed: ${decoded.title}"
                )
            }
        } else {
            _uiState.update { it.copy(resumeDraftCandidate = null) }
        }
    }

    fun dismissResumePrompt() = _uiState.update { it.copy(resumeDraftCandidate = null) }

    fun loadDraft(draft: DraftEntity) {
        val decoded = DocumentJsonCodec.decodeDocument(draft.jsonPayload) ?: return
        _uiState.update {
            it.copy(
                document = decoded,
                selectedIds = emptySet(),
                collidingIds = decoded.collidingElementIds(),
                undoStack = it.undoStack.clear(),
                activeSheet = ActiveSheet.NONE,
                zoomResetVersion = it.zoomResetVersion + 1,
                statusToast = "Opened: ${decoded.title}"
            )
        }
    }

    fun deleteDraft(id: String) {
        viewModelScope.launch { repo.deleteDraft(id) }
    }

    fun createNewBlankCard() {
        val blank = CardDocument(
            title = "New Shadi Card",
            orientation = PageOrientation.LANDSCAPE,
            cardWidthMm = 200f,
            cardHeightMm = 140f,
            elements = emptyList()
        )
        _uiState.update {
            it.copy(
                document = blank,
                selectedIds = emptySet(),
                collidingIds = emptySet(),
                undoStack = it.undoStack.clear(),
                showCardSizeDialog = true,
                activeSheet = ActiveSheet.NONE,
                zoomResetVersion = it.zoomResetVersion + 1
            )
        }
        scheduleAutoSave()
    }

    fun loadStarterSample() {
        val sample = WeddingSnippets.createStarterDocument()
        commitDocumentChange(sample, "Loaded Royal Sample")
        _uiState.update { it.copy(activeSheet = ActiveSheet.NONE, zoomResetVersion = it.zoomResetVersion + 1) }
    }

    // Core Undo/Redo & Document Mutation Engine
    private fun commitDocumentChange(newDoc: CardDocument, toast: String? = null) {
        _uiState.update { state ->
            state.copy(
                undoStack = state.undoStack.push(state.document),
                document = newDoc.copy(updatedAtMs = System.currentTimeMillis()),
                collidingIds = newDoc.collidingElementIds(),
                statusToast = toast ?: state.statusToast
            )
        }
        scheduleAutoSave()
    }

    private fun scheduleAutoSave() {
        autoSaveJob?.cancel()
        autoSaveJob = viewModelScope.launch {
            delay(1800L) // Debounced 1.8s auto-save to Room
            repo.saveDraft(_uiState.value.document)
        }
    }

    fun saveDraftNow() {
        viewModelScope.launch {
            repo.saveDraft(_uiState.value.document)
            _uiState.update { it.copy(statusToast = "Draft saved offline") }
        }
    }

    fun undo() {
        _uiState.update { state ->
            val popped = state.undoStack.undo(state.document) ?: return@update state
            val (prevDoc, nextStack) = popped
            state.copy(
                document = prevDoc,
                undoStack = nextStack,
                collidingIds = prevDoc.collidingElementIds(),
                selectedIds = state.selectedIds.filter { id -> prevDoc.elements.any { it.id == id } }.toSet(),
                statusToast = "Undo"
            )
        }
        scheduleAutoSave()
    }

    fun redo() {
        _uiState.update { state ->
            val popped = state.undoStack.redo(state.document) ?: return@update state
            val (nextDoc, nextStack) = popped
            state.copy(
                document = nextDoc,
                undoStack = nextStack,
                collidingIds = nextDoc.collidingElementIds(),
                statusToast = "Redo"
            )
        }
        scheduleAutoSave()
    }

    // Page & Card Geometry (Modules 1, 2, 3, 4)
    fun updateCardSetup(
        title: String,
        orientation: PageOrientation,
        widthCm: Float,
        heightCm: Float,
        printOuterBorder: Boolean,
        printCalibrationBar: Boolean
    ) {
        val doc = _uiState.value.document
        val next = doc.copy(
            title = title.trim().ifBlank { doc.title },
            orientation = orientation,
            cardWidthMm = (widthCm * 10f).coerceIn(20f, 350f),
            cardHeightMm = (heightCm * 10f).coerceIn(20f, 350f),
            cardOffsetXMm = null, // Re-center on A4
            cardOffsetYMm = null,
            printCardOuterBorder = printOuterBorder,
            printCalibrationBar = printCalibrationBar
        )
        commitDocumentChange(next, "Card set to ${widthCm} × ${heightCm} cm")
        _uiState.update { it.copy(showCardSizeDialog = false, zoomResetVersion = it.zoomResetVersion + 1) }
    }

    fun toggleOrientation() {
        val doc = _uiState.value.document
        val nextOrient = if (doc.orientation == PageOrientation.PORTRAIT) PageOrientation.LANDSCAPE else PageOrientation.PORTRAIT
        commitDocumentChange(
            doc.copy(orientation = nextOrient, cardOffsetXMm = null, cardOffsetYMm = null),
            "A4 ${nextOrient.name.lowercase().replaceFirstChar { it.uppercase() }}"
        )
        _uiState.update { it.copy(zoomResetVersion = it.zoomResetVersion + 1) }
    }

    fun addNoPrintZone(aLeftCm: Float, bRightCm: Float, cTopCm: Float, dBottomCm: Float, label: String): String? {
        val doc = _uiState.value.document
        if (aLeftCm < 0f || bRightCm < 0f || cTopCm < 0f || dBottomCm < 0f) {
            return "Distances cannot be negative (a, b, c, d ≥ 0)."
        }
        val cardWCm = doc.cardWidthMm / 10f
        val cardHCm = doc.cardHeightMm / 10f
        if (aLeftCm + bRightCm >= cardWCm) {
            return "Left + Right (${aLeftCm + bRightCm} cm) exceeds Card Width ($cardWCm cm)!"
        }
        if (cTopCm + dBottomCm >= cardHCm) {
            return "Top + Bottom (${cTopCm + dBottomCm} cm) exceeds Card Height ($cardHCm cm)!"
        }
        val zone = NoPrintZone(
            leftCm = aLeftCm,
            rightCm = bRightCm,
            topCm = cTopCm,
            bottomCm = dBottomCm,
            label = label.trim()
        )
        commitDocumentChange(
            doc.copy(noPrintZones = doc.noPrintZones + zone),
            "Added ${zone.displayTag}"
        )
        _uiState.update { it.copy(showNoPrintDialog = false) }
        return null
    }

    fun removeNoPrintZone(zoneId: String) {
        val doc = _uiState.value.document
        commitDocumentChange(
            doc.copy(noPrintZones = doc.noPrintZones.filterNot { it.id == zoneId }),
            "Removed No-Print Zone"
        )
    }

    fun updateFoldConfig(type: FoldType, direction: FoldDirection, gapCm: Float) {
        val doc = _uiState.value.document
        commitDocumentChange(
            doc.copy(foldConfig = FoldConfig(type = type, direction = direction, gapMm = (gapCm * 10f).coerceIn(0f, 50f))),
            if (type == FoldType.NONE) "Fold guide cleared" else "Fold guide updated"
        )
        _uiState.update { it.copy(showFoldDialog = false) }
    }

    // Selection & Group Logic
    fun selectElement(id: String?, addToSelection: Boolean) {
        _uiState.update { state ->
            if (id == null) return@update state.copy(selectedIds = emptySet())
            val tapped = state.document.elements.firstOrNull { it.id == id } ?: return@update state
            val groupMembers = if (tapped.groupId != null) {
                state.document.elements.filter { it.groupId == tapped.groupId }.map { it.id }.toSet()
            } else setOf(id)

            val nextSel = if (addToSelection) {
                if (id in state.selectedIds) state.selectedIds - groupMembers else state.selectedIds + groupMembers
            } else {
                groupMembers
            }
            state.copy(selectedIds = nextSel)
        }
    }

    fun groupSelected() {
        val ids = _uiState.value.selectedIds
        if (ids.size < 2) return
        val newGroupId = UUID.randomUUID().toString()
        val doc = _uiState.value.document
        val next = doc.copy(
            elements = doc.elements.map { if (it.id in ids) it.withGroupId(newGroupId) else it }
        )
        commitDocumentChange(next, "Grouped ${ids.size} layers")
    }

    fun ungroupSelected() {
        val ids = _uiState.value.selectedIds
        if (ids.isEmpty()) return
        val doc = _uiState.value.document
        val next = doc.copy(
            elements = doc.elements.map { if (it.id in ids) it.withGroupId(null) else it }
        )
        commitDocumentChange(next, "Ungrouped layers")
    }

    // Drag, Resize & Live Smart Snapping
    fun beginDrag() {
        if (!dragSnapshotTaken) {
            _uiState.update { it.copy(undoStack = it.undoStack.push(it.document)) }
            dragSnapshotTaken = true
        }
    }

    fun dragSelectedBy(dxMm: Float, dyMm: Float) {
        val state = _uiState.value
        if (state.selectedIds.isEmpty()) return
        val doc = state.document
        val moved = doc.elements.map { el ->
            if (el.id in state.selectedIds && !el.isLocked) {
                el.withPosition(el.xMm + dxMm, el.yMm + dyMm)
            } else el
        }

        // Smart snapping on primary selected element
        val guides = mutableListOf<SnapGuide>()
        val snapThreshold = 1.6f
        val primary = moved.firstOrNull { it.id in state.selectedIds && !it.isLocked }
        var snapDx = 0f
        var snapDy = 0f

        if (primary != null) {
            val targetXs = mutableListOf(doc.cardXMm, doc.cardXMm + doc.cardWidthMm / 2f, doc.cardXMm + doc.cardWidthMm)
            val targetYs = mutableListOf(doc.cardYMm, doc.cardYMm + doc.cardHeightMm / 2f, doc.cardYMm + doc.cardHeightMm)
            doc.foldGuidePositionsMm().forEach { pos ->
                if (doc.foldConfig.direction == FoldDirection.VERTICAL) targetXs.add(pos)
                else targetYs.add(pos)
            }
            for (other in moved) {
                if (other.id in state.selectedIds || !other.isVisible) continue
                targetXs.add(other.xMm + other.widthMm / 2f)
                targetYs.add(other.yMm + other.heightMm / 2f)
            }

            val pCx = primary.xMm + primary.widthMm / 2f
            val pCy = primary.yMm + primary.heightMm / 2f
            for (tx in targetXs) {
                if (abs(pCx - tx) < snapThreshold) {
                    snapDx = tx - pCx
                    guides.add(SnapGuide(isVertical = true, positionMm = tx))
                    break
                }
            }
            for (ty in targetYs) {
                if (abs(pCy - ty) < snapThreshold) {
                    snapDy = ty - pCy
                    guides.add(SnapGuide(isVertical = false, positionMm = ty))
                    break
                }
            }
        }

        val finalEls = if (abs(snapDx) > 0.01f || abs(snapDy) > 0.01f) {
            moved.map { el ->
                if (el.id in state.selectedIds && !el.isLocked) el.withPosition(el.xMm + snapDx, el.yMm + snapDy) else el
            }
        } else moved

        val nextDoc = doc.copy(elements = finalEls)
        _uiState.update {
            it.copy(
                document = nextDoc,
                snapGuides = guides,
                collidingIds = nextDoc.collidingElementIds()
            )
        }
    }

    fun endDrag() {
        dragSnapshotTaken = false
        _uiState.update { it.copy(snapGuides = emptyList()) }
        scheduleAutoSave()
    }

    fun resizeElement(id: String, newWidthMm: Float, newHeightMm: Float) {
        val doc = _uiState.value.document
        val next = doc.copy(
            elements = doc.elements.map { if (it.id == id && !it.isLocked) it.withSize(newWidthMm, newHeightMm) else it }
        )
        _uiState.update {
            it.copy(document = next, collidingIds = next.collidingElementIds())
        }
    }

    fun nudgeSelected(dxMm: Float, dyMm: Float) {
        val ids = _uiState.value.selectedIds
        if (ids.isEmpty()) return
        val doc = _uiState.value.document
        val next = doc.copy(
            elements = doc.elements.map { el ->
                if (el.id in ids && !el.isLocked) el.withPosition(el.xMm + dxMm, el.yMm + dyMm) else el
            }
        )
        commitDocumentChange(next)
    }

    // Add Tools
    fun addTextAt(xMm: Float, yMm: Float, initialText: String = "नया टेक्स्ट") {
        val el = TextElement(
            name = "Text Layer",
            xMm = (xMm - 32f).coerceIn(0f, _uiState.value.document.pageWidthMm - 64f),
            yMm = (yMm - 6f).coerceIn(0f, _uiState.value.document.pageHeightMm - 14f),
            widthMm = 64f,
            heightMm = 14f,
            text = initialText,
            fontKey = "rozha_one",
            fontSizePt = 16f,
            fontWeight = 700
        )
        commitDocumentChange(
            _uiState.value.document.copy(elements = _uiState.value.document.elements + el),
            "Text added — double-tap to edit"
        )
        _uiState.update {
            it.copy(selectedIds = setOf(el.id), activeTool = ActiveTool.SELECT, editingTextElement = el)
        }
    }

    fun addCenteredText() {
        val doc = _uiState.value.document
        addTextAt(doc.cardXMm + doc.cardWidthMm / 2f, doc.cardYMm + doc.cardHeightMm / 2f, "॥ शुभ विवाह ॥")
    }

    fun addShape(kind: ShapeKind) {
        val doc = _uiState.value.document
        val cx = doc.cardXMm + doc.cardWidthMm / 2f
        val cy = doc.cardYMm + doc.cardHeightMm / 2f
        val (w, h, fill, transp) = when (kind) {
            ShapeKind.ROUNDED_PILL -> listOf(64f, 11f, 0xFF000000.toInt(), false)
            ShapeKind.RECTANGLE -> listOf(52f, 26f, 0xFFFFFFFF.toInt(), true)
            ShapeKind.CIRCLE -> listOf(24f, 24f, 0xFFFFFFFF.toInt(), true)
            ShapeKind.OVAL -> listOf(48f, 22f, 0xFFFFFFFF.toInt(), true)
            ShapeKind.DIAMOND -> listOf(26f, 26f, 0xFF000000.toInt(), false)
        }
        val el = ShapeElement(
            name = kind.label,
            xMm = cx - (w as Float) / 2f,
            yMm = cy - (h as Float) / 2f,
            widthMm = w,
            heightMm = h,
            kind = kind,
            fillArgb = fill as Int,
            isFillTransparent = transp as Boolean,
            borderArgb = 0xFF000000.toInt(),
            borderThicknessPt = 1.0f,
            cornerRadiusMm = if (kind == ShapeKind.ROUNDED_PILL) 5.5f else 1.5f
        )
        commitDocumentChange(doc.copy(elements = doc.elements + el), "${kind.label} added")
        _uiState.update { it.copy(selectedIds = setOf(el.id)) }
    }

    fun addWhiteOutPatch() {
        val doc = _uiState.value.document
        val cx = doc.cardXMm + doc.cardWidthMm / 2f
        val cy = doc.cardYMm + doc.cardHeightMm / 2f
        val el = ShapeElement(
            name = "White-Out Patch",
            xMm = cx - 26f,
            yMm = cy - 5f,
            widthMm = 52f,
            heightMm = 10f,
            kind = ShapeKind.RECTANGLE,
            fillArgb = 0xFFFFFFFF.toInt(),
            isFillTransparent = false,
            borderArgb = 0xFF94A3B8.toInt(),
            borderThicknessPt = 0f,
            cornerRadiusMm = 0.5f
        )
        commitDocumentChange(doc.copy(elements = doc.elements + el), "White-Out Patch added (drag over old PDF text)")
        _uiState.update { it.copy(selectedIds = setOf(el.id)) }
    }

    fun addLine(style: LineStyle) {
        val doc = _uiState.value.document
        val cx = doc.cardXMm + doc.cardWidthMm / 2f
        val cy = doc.cardYMm + doc.cardHeightMm / 2f
        val el = LineElement(
            name = "${style.label} Line",
            xMm = cx - 40f,
            yMm = cy - 1.5f,
            widthMm = 80f,
            heightMm = 3f,
            style = style,
            thicknessPt = if (style == LineStyle.DOUBLE) 1.0f else 1.4f
        )
        commitDocumentChange(doc.copy(elements = doc.elements + el), "${style.label} line added")
        _uiState.update { it.copy(selectedIds = setOf(el.id)) }
    }

    fun addBuiltinClipart(key: String, name: String, wMm: Float, hMm: Float) {
        val doc = _uiState.value.document
        val cx = doc.cardXMm + doc.cardWidthMm / 2f
        val cy = doc.cardYMm + doc.cardHeightMm / 2f
        val el = ClipartElement(
            name = name,
            xMm = cx - wMm / 2f,
            yMm = cy - hMm / 2f,
            widthMm = wMm,
            heightMm = hMm,
            source = ClipartSource.BUILTIN,
            assetKey = key
        )
        commitDocumentChange(doc.copy(elements = doc.elements + el), "$name added")
        _uiState.update { it.copy(selectedIds = setOf(el.id)) }
    }

    fun insertSnippet(snippet: WeddingSnippet) {
        val doc = _uiState.value.document
        val newEls = snippet.buildElements(doc)
        commitDocumentChange(doc.copy(elements = doc.elements + newEls), "Inserted: ${snippet.title}")
        _uiState.update { it.copy(selectedIds = newEls.map { e -> e.id }.toSet()) }
    }

    // Element Updates
    fun updateElement(updated: DesignElement) {
        val doc = _uiState.value.document
        val next = doc.copy(elements = doc.elements.map { if (it.id == updated.id) updated else it })
        commitDocumentChange(next)
        if (_uiState.value.editingTextElement?.id == updated.id && updated is TextElement) {
            _uiState.update { it.copy(editingTextElement = updated) }
        }
    }

    fun duplicateSelected() {
        val ids = _uiState.value.selectedIds
        if (ids.isEmpty()) return
        val doc = _uiState.value.document
        val copies = doc.elements.filter { it.id in ids }.map { it.duplicateWithOffset(5f) }
        commitDocumentChange(doc.copy(elements = doc.elements + copies), "Duplicated ${copies.size} layer(s)")
        _uiState.update { it.copy(selectedIds = copies.map { c -> c.id }.toSet()) }
    }

    fun deleteSelected() {
        val ids = _uiState.value.selectedIds
        if (ids.isEmpty()) return
        val doc = _uiState.value.document
        val next = doc.copy(elements = doc.elements.filterNot { it.id in ids && !it.isLocked })
        commitDocumentChange(next, "Deleted selected layer(s)")
        _uiState.update { it.copy(selectedIds = emptySet()) }
    }

    fun deleteElementById(id: String) {
        val doc = _uiState.value.document
        commitDocumentChange(doc.copy(elements = doc.elements.filterNot { it.id == id }), "Layer deleted")
        _uiState.update { it.copy(selectedIds = it.selectedIds - id) }
    }

    fun bringForward(id: String) {
        val list = _uiState.value.document.elements.toMutableList()
        val idx = list.indexOfFirst { it.id == id }
        if (idx >= 0 && idx < list.lastIndex) {
            val item = list.removeAt(idx)
            list.add(idx + 1, item)
            commitDocumentChange(_uiState.value.document.copy(elements = list))
        }
    }

    fun sendBackward(id: String) {
        val list = _uiState.value.document.elements.toMutableList()
        val idx = list.indexOfFirst { it.id == id }
        if (idx > 0) {
            val item = list.removeAt(idx)
            list.add(idx - 1, item)
            commitDocumentChange(_uiState.value.document.copy(elements = list))
        }
    }

    // Smart Align & Distribute
    fun alignSelectedToCard(alignment: String) {
        val ids = _uiState.value.selectedIds
        if (ids.isEmpty()) return
        val doc = _uiState.value.document
        val next = doc.elements.map { el ->
            if (el.id !in ids || el.isLocked) el
            else when (alignment) {
                "CENTER_H" -> el.withPosition(doc.cardXMm + (doc.cardWidthMm - el.widthMm) / 2f, el.yMm)
                "CENTER_V" -> el.withPosition(el.xMm, doc.cardYMm + (doc.cardHeightMm - el.heightMm) / 2f)
                "LEFT" -> el.withPosition(doc.cardXMm + 4f, el.yMm)
                "RIGHT" -> el.withPosition(doc.cardXMm + doc.cardWidthMm - el.widthMm - 4f, el.yMm)
                "TOP" -> el.withPosition(el.xMm, doc.cardYMm + 4f)
                "BOTTOM" -> el.withPosition(el.xMm, doc.cardYMm + doc.cardHeightMm - el.heightMm - 4f)
                else -> el
            }
        }
        commitDocumentChange(doc.copy(elements = next), "Aligned $alignment")
    }

    fun distributeSelectedHorizontally() {
        val ids = _uiState.value.selectedIds
        val doc = _uiState.value.document
        val items = doc.elements.filter { it.id in ids && !it.isLocked }.sortedBy { it.xMm }
        if (items.size < 3) {
            _uiState.update { it.copy(statusToast = "Select 3+ items to distribute evenly") }
            return
        }
        val minX = items.first().xMm
        val maxRight = items.last().xMm + items.last().widthMm
        val totalW = items.sumOf { it.widthMm.toDouble() }.toFloat()
        val gap = ((maxRight - minX) - totalW) / (items.size - 1)
        var cursor = minX
        val mapped = mutableMapOf<String, DesignElement>()
        items.forEach { el ->
            mapped[el.id] = el.withPosition(cursor, el.yMm)
            cursor += el.widthMm + gap
        }
        commitDocumentChange(doc.copy(elements = doc.elements.map { mapped[it.id] ?: it }), "Equal horizontal spacing applied")
    }

    // Presets & JSON sharing
    fun savePreset(name: String, fullCard: Boolean) {
        viewModelScope.launch {
            val state = _uiState.value
            val payload = if (fullCard) {
                DocumentJsonCodec.encodeDocument(state.document)
            } else {
                val chosen = state.document.elements.filter { it.id in state.selectedIds }
                if (chosen.isEmpty()) {
                    _uiState.update { it.copy(statusToast = "Select a layer first for block preset") }
                    return@launch
                }
                DocumentJsonCodec.encodeElements(chosen)
            }
            repo.savePreset(name, fullCard, payload)
            _uiState.update { it.copy(showSavePresetDialog = false, statusToast = "Preset saved: $name") }
        }
    }

    fun applyPreset(preset: PresetEntity) {
        if (preset.isFullCard) {
            val doc = DocumentJsonCodec.decodeDocument(preset.jsonPayload) ?: return
            commitDocumentChange(doc.copy(id = UUID.randomUUID().toString()), "Loaded preset: ${preset.name}")
        } else {
            val els = DocumentJsonCodec.decodeElements(preset.jsonPayload).map { it.duplicateWithOffset(2f) }
            if (els.isNotEmpty()) {
                val doc = _uiState.value.document
                commitDocumentChange(doc.copy(elements = doc.elements + els), "Inserted preset block: ${preset.name}")
            }
        }
        _uiState.update { it.copy(activeSheet = ActiveSheet.NONE) }
    }

    fun deletePreset(id: String) {
        viewModelScope.launch { repo.deletePreset(id) }
    }

    fun sharePresetJson(context: Context, preset: PresetEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                val dir = File(context.cacheDir, "exports").apply { mkdirs() }
                val safe = preset.name.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(24).ifBlank { "preset" }
                val file = File(dir, "$safe.json")
                file.writeText(preset.jsonPayload)
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/json"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                withContext(Dispatchers.Main) {
                    context.startActivity(Intent.createChooser(intent, "Share PagePro Preset"))
                }
            }
        }
    }

    fun importPresetJson(context: Context, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val text = runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.getOrNull() ?: return@launch
            val isFull = text.contains("\"cardWidthMm\"")
            repo.savePreset("Imported Preset", isFull, text)
            _uiState.update { it.copy(statusToast = "Preset imported!") }
        }
    }

    // Custom Font & Clipart Import (zero-permission SAF/PhotoPicker)
    fun importCustomFont(context: Context, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val displayName = queryFileName(context, uri) ?: "Custom Font"
            val ext = displayName.substringAfterLast('.', "ttf").lowercase()
            if (ext !in listOf("ttf", "otf")) {
                _uiState.update { it.copy(statusToast = "Please select a .ttf or .otf font file") }
                return@launch
            }
            val dir = File(context.filesDir, "custom_fonts").apply { mkdirs() }
            val key = "custom_${System.currentTimeMillis()}"
            val dest = File(dir, "$key.$ext")
            val ok = runCatching {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(dest).use { output -> input.copyTo(output) }
                }
                true
            }.getOrDefault(false)

            if (ok && dest.exists()) {
                val cleanName = displayName.substringBeforeLast('.')
                val isLegacy = cleanName.contains("kruti", true) || cleanName.contains("devlys", true)
                repo.addCustomFont(key, cleanName, dest.absolutePath, isLegacy)
                _uiState.update { it.copy(statusToast = "Font installed: $cleanName") }
            }
        }
    }

    fun importCustomImageClipart(context: Context, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val name = (queryFileName(context, uri) ?: "Custom Graphic").substringBeforeLast('.')
            val dir = File(context.filesDir, "custom_cliparts").apply { mkdirs() }
            val dest = File(dir, "clip_${System.currentTimeMillis()}.png")
            val ok = runCatching {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(dest).use { output -> input.copyTo(output) }
                }
                true
            }.getOrDefault(false)
            if (ok && dest.exists()) {
                val doc = _uiState.value.document
                val el = ClipartElement(
                    name = name,
                    xMm = doc.cardXMm + doc.cardWidthMm / 2f - 18f,
                    yMm = doc.cardYMm + doc.cardHeightMm / 2f - 18f,
                    widthMm = 36f,
                    heightMm = 36f,
                    source = ClipartSource.CUSTOM_RASTER,
                    assetKey = dest.absolutePath,
                    bwThreshold = 140
                )
                withContext(Dispatchers.Main) {
                    commitDocumentChange(doc.copy(elements = doc.elements + el), "Added clipart: $name")
                    _uiState.update { it.copy(selectedIds = setOf(el.id)) }
                }
            }
        }
    }

    // HD Vector PDF Export & Round-Trip Re-Import
    fun exportAndSharePdf(context: Context, exportBw: Boolean, includeCalibrationBar: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(isExporting = true) }
            val docToExport = _uiState.value.document.copy(printCalibrationBar = includeCalibrationBar)
            val result = withContext(Dispatchers.IO) {
                PdfVectorEngine.exportEditablePdf(context, docToExport, exportBw)
            }
            result.onSuccess { file ->
                _uiState.update {
                    it.copy(
                        isExporting = false,
                        lastExportedPdf = file,
                        showExportDialog = false,
                        statusToast = "PDF Ready (100% Scale, Editable Layers Embedded)"
                    )
                }
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                val share = Intent(Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_TITLE, file.name)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(share, "Share / Print PagePro PDF"))
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isExporting = false, statusToast = "Export failed: ${err.message}")
                }
            }
        }
    }

    fun dismissPendingExternalPdf() {
        _uiState.update { it.copy(pendingExternalPdf = null) }
    }

    fun importEditablePdf(context: Context, uri: Uri) {
        viewModelScope.launch {
            val res = withContext(Dispatchers.IO) {
                PdfVectorEngine.importProjectFromPdf(context, uri)
            }
            if (res.isSuccess) {
                val importedDoc = res.getOrThrow()
                commitDocumentChange(importedDoc, "Opened editable PDF: ${importedDoc.title}")
                _uiState.update { it.copy(activeSheet = ActiveSheet.NONE, zoomResetVersion = it.zoomResetVersion + 1) }
                return@launch
            }

            // Not a PagePro-embedded PDF -> open ANY ready-made PDF offline with PdfRenderer!
            val fileName = queryFileName(context, uri) ?: "ReadyMade_Card.pdf"
            val inspect = withContext(Dispatchers.IO) {
                PdfVectorEngine.inspectExternalPdf(context, uri)
            }
            inspect.onSuccess { info ->
                if (info.pageCount == 1) {
                    importExternalPdfPage(context, uri, fileName, pageIndex = 0, replaceCard = true)
                } else {
                    _uiState.update {
                        it.copy(
                            activeSheet = ActiveSheet.NONE,
                            pendingExternalPdf = PendingExternalPdf(
                                uri = uri,
                                fileName = fileName,
                                pageCount = info.pageCount,
                                firstPageWidthMm = info.firstPageWidthMm,
                                firstPageHeightMm = info.firstPageHeightMm
                            )
                        )
                    }
                }
            }.onFailure { err ->
                _uiState.update { it.copy(statusToast = "Could not open PDF: ${err.message}") }
            }
        }
    }

    fun importExternalPdfPage(
        context: Context,
        uri: Uri,
        fileName: String,
        pageIndex: Int,
        replaceCard: Boolean
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(pendingExternalPdf = null, isExporting = true) }
            val rendered = withContext(Dispatchers.IO) {
                PdfVectorEngine.renderExternalPdfPage(context, uri, pageIndex)
            }
            rendered.onSuccess { page ->
                val orient = if (page.widthMm > page.heightMm) PageOrientation.LANDSCAPE else PageOrientation.PORTRAIT
                val fitScale = minOf(1f, orient.widthMm / page.widthMm, orient.heightMm / page.heightMm)
                val drawW = (page.widthMm * fitScale).coerceAtLeast(20f)
                val drawH = (page.heightMm * fitScale).coerceAtLeast(20f)
                val ox = (orient.widthMm - drawW) / 2f
                val oy = (orient.heightMm - drawH) / 2f

                val bgEl = ClipartElement(
                    name = "PDF Page ${page.pageIndex + 1} (Base)",
                    xMm = ox,
                    yMm = oy,
                    widthMm = drawW,
                    heightMm = drawH,
                    source = ClipartSource.CUSTOM_RASTER,
                    assetKey = page.imageFile.absolutePath,
                    bwThreshold = 255, // Keep full crisp original color until user enables B&W Trace
                    lockAspectRatio = true
                )

                val current = _uiState.value.document
                val updatedDoc = if (replaceCard) {
                    CardDocument(
                        title = fileName.removeSuffix(".pdf").removeSuffix(".PDF"),
                        orientation = orient,
                        cardWidthMm = drawW,
                        cardHeightMm = drawH,
                        printCardOuterBorder = false,
                        printCalibrationBar = current.printCalibrationBar,
                        elements = listOf(bgEl)
                    )
                } else {
                    current.copy(elements = current.elements + bgEl)
                }

                commitDocumentChange(
                    updatedDoc,
                    "Opened PDF Page ${page.pageIndex + 1}/${page.pageCount} — add White-Out Patch & Hindi text!"
                )
                _uiState.update {
                    it.copy(
                        isExporting = false,
                        activeSheet = ActiveSheet.NONE,
                        selectedIds = setOf(bgEl.id),
                        zoomResetVersion = it.zoomResetVersion + 1
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isExporting = false, statusToast = "PDF render failed: ${err.message}")
                }
            }
        }
    }

    private fun queryFileName(context: Context, uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(uri, null, null, null, null)?.use { c ->
                val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (c.moveToFirst() && idx >= 0) c.getString(idx) else null
            }
        }.getOrNull()
    }
}
