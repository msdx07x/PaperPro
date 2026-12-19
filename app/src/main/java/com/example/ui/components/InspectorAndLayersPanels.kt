package com.example.ui.components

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatAlignLeft
import androidx.compose.material.icons.automirrored.filled.FormatAlignRight
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material.icons.filled.GroupWork
import androidx.compose.material.icons.filled.InvertColors
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Rotate90DegreesCw
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ClipartElement
import com.example.data.ClipartSource
import com.example.data.CustomFontEntity
import com.example.data.DesignElement
import com.example.data.LineElement
import com.example.data.LineStyle
import com.example.data.ShapeElement
import com.example.data.TextAlignMode
import com.example.data.TextElement
import com.example.engine.FontCategory
import com.example.engine.FontRegistry
import com.example.ui.theme.GuideCyan
import com.example.ui.theme.RestrictionRed
import com.example.ui.theme.SelectionBlue
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletBright
import com.example.ui.theme.VioletContainer
import com.example.ui.theme.VioletPrimary
import kotlin.math.roundToInt

private val swatchPalette = listOf(
    0xFF000000.toInt(), // Pure Tracing Black
    0xFFFFFFFF.toInt(), // Pure White
    0xFF7F1D1D.toInt(), // Royal Maroon
    0xFFB91C1C.toInt(), // Sindoor Red
    0xFF92400E.toInt(), // Gold Brown
    0xFF1E3A8A.toInt(), // Royal Blue
    0xFF065F46.toInt(), // Emerald
    0xFF581C87.toInt(), // Deep Purple
)

@Composable
fun InspectorAndLayersPanel(
    elements: List<DesignElement>,
    selectedIds: Set<String>,
    collidingIds: Set<String>,
    customFonts: List<CustomFontEntity>,
    initialTab: Int = 0,
    onSelectElement: (id: String, addToSelection: Boolean) -> Unit,
    onUpdateElement: (DesignElement) -> Unit,
    onEditText: (TextElement) -> Unit,
    onUploadCustomFont: () -> Unit,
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
    modifier: Modifier = Modifier
) {
    var tab by remember(initialTab) { mutableIntStateOf(initialTab) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(StudioSurface)
    ) {
        TabRow(selectedTabIndex = tab, containerColor = StudioSurface, contentColor = VioletBright) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Properties", fontSize = 12.sp) })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Layers (${elements.size})", fontSize = 12.sp) })
        }

        if (tab == 0) {
            val primary = selectedIds.firstOrNull()?.let { id -> elements.firstOrNull { it.id == id } }
            InspectorTabContent(
                primary = primary,
                selectedCount = selectedIds.size,
                customFonts = customFonts,
                onUpdateElement = onUpdateElement,
                onEditText = onEditText,
                onUploadCustomFont = onUploadCustomFont,
                onDuplicate = onDuplicate,
                onDelete = onDelete,
                onGroup = onGroup,
                onUngroup = onUngroup,
                onAlign = onAlign,
                onDistribute = onDistribute,
                onNudge = onNudge
            )
        } else {
            LayersTabContent(
                elements = elements,
                selectedIds = selectedIds,
                collidingIds = collidingIds,
                onSelect = onSelectElement,
                onUpdate = onUpdateElement,
                onBringForward = onBringForward,
                onSendBackward = onSendBackward,
                onDelete = onDeleteById
            )
        }
    }
}

@Composable
private fun InspectorTabContent(
    primary: DesignElement?,
    selectedCount: Int,
    customFonts: List<CustomFontEntity>,
    onUpdateElement: (DesignElement) -> Unit,
    onEditText: (TextElement) -> Unit,
    onUploadCustomFont: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    onGroup: () -> Unit,
    onUngroup: () -> Unit,
    onAlign: (String) -> Unit,
    onDistribute: () -> Unit,
    onNudge: (Float, Float) -> Unit
) {
    if (primary == null) {
        Box(modifier = Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
            Text(
                "Tap any text, shape, line, or clipart on the A4 sheet to edit its exact mm position, size, font, stroke, or transform.",
                color = TextMuted,
                fontSize = 12.sp
            )
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Quick Action Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    if (selectedCount > 1) "$selectedCount layers selected" else primary.name,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "X:${fmt1(primary.xMm)}mm  Y:${fmt1(primary.yMm)}mm  ${fmt1(primary.widthMm)}×${fmt1(primary.heightMm)}mm",
                    color = GuideCyan,
                    fontSize = 10.sp
                )
            }
            IconButton(onClick = onDuplicate, modifier = Modifier.testTag("duplicate_button")) {
                Icon(Icons.Default.ContentCopy, contentDescription = "Duplicate", tint = VioletBright, modifier = Modifier.size(18.dp))
            }
            IconButton(onClick = { onUpdateElement(primary.withLocked(!primary.isLocked)) }) {
                Icon(
                    if (primary.isLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                    contentDescription = "Lock or Unlock layer",
                    tint = if (primary.isLocked) Color(0xFFF59E0B) else TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_element_button")) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = RestrictionRed, modifier = Modifier.size(18.dp))
            }
        }

        // Group / Ungroup & Smart Align
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MiniActionChip("Center H") { onAlign("CENTER_H") }
            MiniActionChip("Center V") { onAlign("CENTER_V") }
            MiniActionChip("Left") { onAlign("LEFT") }
            MiniActionChip("Right") { onAlign("RIGHT") }
            MiniActionChip("Top") { onAlign("TOP") }
            MiniActionChip("Bottom") { onAlign("BOTTOM") }
            if (selectedCount >= 3) MiniActionChip("Equal Space") { onDistribute() }
            if (selectedCount >= 2) {
                MiniActionChip("Group", Icons.Default.GroupWork) { onGroup() }
            }
            if (primary.groupId != null) {
                MiniActionChip("Ungroup") { onUngroup() }
            }
        }

        // Micro-Nudge Pad (0.5 mm precision!)
        Surface(
            color = StudioSurfaceElevated,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Nudge 0.5mm", color = TextSecondary, fontSize = 11.sp)
                Row {
                    IconButton(onClick = { onNudge(-0.5f, 0f) }) {
                        Icon(Icons.Default.KeyboardArrowLeft, contentDescription = "Nudge left", tint = TextPrimary)
                    }
                    IconButton(onClick = { onNudge(0f, -0.5f) }) {
                        Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Nudge up", tint = TextPrimary)
                    }
                    IconButton(onClick = { onNudge(0f, 0.5f) }) {
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Nudge down", tint = TextPrimary)
                    }
                    IconButton(onClick = { onNudge(0.5f, 0f) }) {
                        Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Nudge right", tint = TextPrimary)
                    }
                }
            }
        }

        // Type-specific rich controls
        when (primary) {
            is TextElement -> TextInspectorControls(primary, customFonts, onUpdateElement, onEditText, onUploadCustomFont)
            is ShapeElement -> ShapeInspectorControls(primary, onUpdateElement)
            is LineElement -> LineInspectorControls(primary, onUpdateElement)
            is ClipartElement -> ClipartInspectorControls(primary, onUpdateElement)
        }

        // Common Rotation & Opacity
        SliderRow(
            label = "Rotation",
            valueText = "${primary.rotationDeg.roundToInt()}°",
            value = primary.rotationDeg,
            range = 0f..360f,
            onChange = { onUpdateElement(primary.withRotation(it)) }
        )
        SliderRow(
            label = "Opacity",
            valueText = "${(primary.opacity * 100).roundToInt()}%",
            value = primary.opacity,
            range = 0.1f..1f,
            onChange = { onUpdateElement(primary.withOpacity(it)) }
        )
    }
}

@Composable
private fun TextInspectorControls(
    el: TextElement,
    customFonts: List<CustomFontEntity>,
    onUpdate: (DesignElement) -> Unit,
    onEditText: (TextElement) -> Unit,
    onUploadCustomFont: () -> Unit
) {
    Button(
        onClick = { onEditText(el) },
        colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth().testTag("edit_text_content_button")
    ) {
        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Edit Hindi / English Text", fontSize = 12.sp)
    }

    SliderRow("Font Size", "${fmt1(el.fontSizePt)} pt", el.fontSizePt, 6f..56f) {
        onUpdate(el.copy(fontSizePt = it))
    }
    SliderRow("Font Weight", "${el.fontWeight}", el.fontWeight.toFloat(), 100f..900f) {
        onUpdate(el.copy(fontWeight = (it / 100f).roundToInt() * 100))
    }
    SliderRow(
        label = "Thickness / Stroke",
        valueText = String.format("%+.2f pt", el.syntheticStrokePt),
        value = el.syntheticStrokePt,
        range = -0.3f..2.0f
    ) {
        onUpdate(el.copy(syntheticStrokePt = it))
    }
    SliderRow("Letter Spacing", String.format("%.2f em", el.letterSpacingEm), el.letterSpacingEm, -0.05f..0.4f) {
        onUpdate(el.copy(letterSpacingEm = it))
    }
    SliderRow("Line Height", String.format("%.2f×", el.lineHeightMult), el.lineHeightMult, 0.9f..2.2f) {
        onUpdate(el.copy(lineHeightMult = it))
    }

    // Alignment + Text Color
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Align", color = TextSecondary, fontSize = 11.sp)
        listOf(
            TextAlignMode.LEFT to Icons.AutoMirrored.Filled.FormatAlignLeft,
            TextAlignMode.CENTER to Icons.Default.FormatAlignCenter,
            TextAlignMode.RIGHT to Icons.AutoMirrored.Filled.FormatAlignRight
        ).forEach { (m, ic) ->
            IconButton(
                onClick = { onUpdate(el.copy(align = m)) },
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (el.align == m) VioletContainer else StudioSurfaceElevated)
            ) {
                Icon(ic, contentDescription = m.label, tint = if (el.align == m) VioletBright else TextSecondary, modifier = Modifier.size(18.dp))
            }
        }
    }

    ColorSwatchRow("Text Color", el.colorArgb) { onUpdate(el.copy(colorArgb = it)) }

    // Categorized Font Picker (Hindi Royal, Hindi Body, English, Custom .ttf)
    var fontCat by remember { mutableStateOf(FontCategory.HINDI_HEADING) }
    val allFonts = remember(customFonts) { FontRegistry.getAllFonts(customFonts) }
    val list = allFonts.filter { it.category == fontCat }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Font Family", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        OutlinedButton(onClick = onUploadCustomFont, modifier = Modifier.testTag("upload_font_button")) {
            Icon(Icons.Default.UploadFile, contentDescription = null, tint = GuideCyan, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(".ttf/.otf", color = GuideCyan, fontSize = 10.sp)
        }
    }
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        FontCategory.entries.forEach { c ->
            MiniActionChip(c.label, active = fontCat == c) { fontCat = c }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        if (list.isEmpty()) {
            Text("No custom fonts yet. Tap .ttf/.otf to load Kruti Dev, DevLys, or calligraphy fonts.", color = TextMuted, fontSize = 10.sp)
        }
        list.forEach { f ->
            val selected = el.fontKey == f.key
            Surface(
                color = if (selected) VioletContainer else StudioSurfaceElevated,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, if (selected) VioletPrimary else StudioBorder, RoundedCornerShape(8.dp))
                    .clickable { onUpdate(el.copy(fontKey = f.key)) }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(f.displayName, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Text(f.previewSample, color = if (selected) VioletBright else TextSecondary, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun ShapeInspectorControls(el: ShapeElement, onUpdate: (DesignElement) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
        Text("Transparent Fill", color = TextSecondary, fontSize = 12.sp)
        Switch(checked = el.isFillTransparent, onCheckedChange = { onUpdate(el.copy(isFillTransparent = it)) })
    }
    if (!el.isFillTransparent) {
        ColorSwatchRow("Fill Color", el.fillArgb) { onUpdate(el.copy(fillArgb = it)) }
    }
    ColorSwatchRow("Border Color", el.borderArgb) { onUpdate(el.copy(borderArgb = it)) }
    SliderRow("Border Thickness", "${fmt1(el.borderThicknessPt)} pt", el.borderThicknessPt, 0f..8f) {
        onUpdate(el.copy(borderThicknessPt = it))
    }
    SliderRow("Corner Radius", "${fmt1(el.cornerRadiusMm)} mm", el.cornerRadiusMm, 0f..14f) {
        onUpdate(el.copy(cornerRadiusMm = it))
    }
    SliderRow("Width", "${fmt1(el.widthMm / 10f)} cm", el.widthMm, 6f..260f) {
        onUpdate(el.copy(widthMm = it))
    }
    SliderRow("Height", "${fmt1(el.heightMm / 10f)} cm", el.heightMm, 4f..220f) {
        onUpdate(el.copy(heightMm = it))
    }
}

@Composable
private fun LineInspectorControls(el: LineElement, onUpdate: (DesignElement) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        LineStyle.entries.forEach { st ->
            MiniActionChip(st.label, active = el.style == st) { onUpdate(el.copy(style = st)) }
        }
    }
    SliderRow("Length", "${fmt1(el.widthMm / 10f)} cm", el.widthMm, 5f..270f) {
        onUpdate(el.copy(widthMm = it))
    }
    SliderRow("Thickness", "${fmt1(el.thicknessPt)} pt", el.thicknessPt, 0.3f..6f) {
        onUpdate(el.copy(thicknessPt = it))
    }
    ColorSwatchRow("Line Color", el.colorArgb) { onUpdate(el.copy(colorArgb = it)) }
}

@Composable
private fun ClipartInspectorControls(el: ClipartElement, onUpdate: (DesignElement) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        MiniActionChip("+90°", Icons.Default.Rotate90DegreesCw) { onUpdate(el.withRotation(el.rotationDeg + 90f)) }
        MiniActionChip("Flip H", Icons.Default.Flip, active = el.flipHorizontal) { onUpdate(el.copy(flipHorizontal = !el.flipHorizontal)) }
        MiniActionChip("Flip V", Icons.Default.Flip, active = el.flipVertical) { onUpdate(el.copy(flipVertical = !el.flipVertical)) }
        MiniActionChip("Invert B/W", Icons.Default.InvertColors, active = el.invertColors) { onUpdate(el.copy(invertColors = !el.invertColors)) }
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
        Text("Lock Aspect Ratio", color = TextSecondary, fontSize = 12.sp)
        Switch(checked = el.lockAspectRatio, onCheckedChange = { onUpdate(el.copy(lockAspectRatio = it)) })
    }
    SliderRow("Repeat / Tile Count", "${el.tileCount}×", el.tileCount.toFloat(), 1f..10f) {
        onUpdate(el.copy(tileCount = it.roundToInt()))
    }
    if (el.tileCount > 1) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text("Tile Direction: ${if (el.tileVertical) "Vertical" else "Horizontal"}", color = TextSecondary, fontSize = 11.sp)
            Switch(checked = el.tileVertical, onCheckedChange = { onUpdate(el.copy(tileVertical = it)) })
        }
    }
    if (el.source == ClipartSource.CUSTOM_RASTER) {
        SliderRow("B&W Trace Threshold", "${el.bwThreshold}", el.bwThreshold.toFloat(), 10f..245f) {
            onUpdate(el.copy(bwThreshold = it.roundToInt()))
        }
    }
    ColorSwatchRow("Ink Color", el.tintArgb) { onUpdate(el.copy(tintArgb = it)) }
}

@Composable
private fun LayersTabContent(
    elements: List<DesignElement>,
    selectedIds: Set<String>,
    collidingIds: Set<String>,
    onSelect: (String, Boolean) -> Unit,
    onUpdate: (DesignElement) -> Unit,
    onBringForward: (String) -> Unit,
    onSendBackward: (String) -> Unit,
    onDelete: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            "Top layers render above lower layers. All layers stay permanently editable.",
            color = TextMuted,
            fontSize = 10.sp
        )
        elements.asReversed().forEach { el ->
            val selected = el.id in selectedIds
            val colliding = el.id in collidingIds
            Surface(
                color = if (selected) VioletContainer else StudioSurfaceElevated,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        when {
                            colliding -> RestrictionRed
                            selected -> SelectionBlue
                            else -> StudioBorder
                        },
                        RoundedCornerShape(10.dp)
                    )
                    .clickable { onSelect(el.id, false) }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(el.name, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            if (colliding) "Overlaps No-Print Zone!" else "${el.javaClass.simpleName.removeSuffix("Element")} • ${fmt1(el.widthMm)}×${fmt1(el.heightMm)}mm",
                            color = if (colliding) RestrictionRed else TextMuted,
                            fontSize = 9.sp
                        )
                    }
                    IconButton(onClick = { onBringForward(el.id) }) {
                        Icon(Icons.Default.ArrowUpward, contentDescription = "Bring forward", tint = TextSecondary, modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = { onSendBackward(el.id) }) {
                        Icon(Icons.Default.ArrowDownward, contentDescription = "Send backward", tint = TextSecondary, modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = { onUpdate(el.withVisible(!el.isVisible)) }) {
                        Icon(
                            if (el.isVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = "Toggle visibility",
                            tint = if (el.isVisible) GuideCyan else TextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(onClick = { onUpdate(el.withLocked(!el.isLocked)) }) {
                        Icon(
                            if (el.isLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                            contentDescription = "Lock or Unlock",
                            tint = if (el.isLocked) Color(0xFFF59E0B) else TextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(onClick = { onDelete(el.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete layer", tint = RestrictionRed.copy(alpha = 0.85f), modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun SliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = TextSecondary, fontSize = 11.sp)
            Text(valueText, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = VioletBright,
                activeTrackColor = VioletPrimary,
                inactiveTrackColor = StudioBorder
            )
        )
    }
}

@Composable
private fun ColorSwatchRow(label: String, currentArgb: Int, onPick: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(label, color = TextSecondary, fontSize = 11.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            swatchPalette.forEach { argb ->
                val active = argb == currentArgb
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(argb))
                        .border(if (active) 2.5.dp else 1.dp, if (active) VioletBright else StudioBorder, CircleShape)
                        .clickable { onPick(argb) }
                )
            }
        }
    }
}

@Composable
private fun MiniActionChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    active: Boolean = false,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (active) VioletContainer else StudioSurfaceElevated)
            .border(1.dp, if (active) VioletPrimary else StudioBorder, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            if (icon != null) Icon(icon, contentDescription = null, tint = if (active) VioletBright else TextSecondary, modifier = Modifier.size(14.dp))
            Text(label, color = if (active) VioletBright else TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Medium)
        }
    }
}

private fun fmt1(v: Float): String =
    if (v == v.toInt().toFloat()) v.toInt().toString() else String.format("%.1f", v)
