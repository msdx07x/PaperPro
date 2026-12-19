package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.FitScreen
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ActiveTool
import com.example.data.HindiInputMode
import com.example.data.WorkspaceMode
import com.example.ui.theme.GuideCyan
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletBright
import com.example.ui.theme.VioletContainer
import com.example.ui.theme.VioletPrimary

@Composable
fun StudioTopBar(
    canUndo: Boolean,
    canRedo: Boolean,
    tracingBwMode: Boolean,
    hindiMode: HindiInputMode,
    workspaceMode: WorkspaceMode,
    activeTool: ActiveTool,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onToggleTextTool: () -> Unit,
    onCycleHindiMode: () -> Unit,
    onToggleTracingBw: () -> Unit,
    onToggleWorkspaceMode: () -> Unit,
    onResetZoom: () -> Unit,
    onOpenProjects: () -> Unit,
    onExportPdf: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = StudioSurface,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            // App Mini Brand Badge
            Image(
                painter = painterResource(id = R.drawable.pagepro_icon_src),
                contentDescription = "PagePro Logo",
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "PagePro",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.width(6.dp))

            // Undo / Redo (50+ step immutable history)
            IconButton(
                onClick = onUndo,
                enabled = canUndo,
                modifier = Modifier.testTag("undo_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Undo,
                    contentDescription = "Undo",
                    tint = if (canUndo) TextPrimary else TextMuted,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(
                onClick = onRedo,
                enabled = canRedo,
                modifier = Modifier.testTag("redo_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Redo,
                    contentDescription = "Redo",
                    tint = if (canRedo) TextPrimary else TextMuted,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Free Text Placement Tool toggle
            TopPillChip(
                active = activeTool == ActiveTool.TEXT,
                activeColor = GuideCyan,
                label = "Text",
                icon = Icons.Default.TextFields,
                testTag = "text_tool_button",
                onClick = onToggleTextTool
            )

            // 3-Mode Hindi Typing Toggle
            TopPillChip(
                active = hindiMode != HindiInputMode.DIRECT,
                activeColor = VioletPrimary,
                label = hindiMode.shortLabel,
                icon = Icons.Default.Translate,
                testTag = "hindi_mode_button",
                onClick = onCycleHindiMode
            )

            // Tracing Paper B&W vs Color Preview Toggle
            TopPillChip(
                active = tracingBwMode,
                activeColor = Color.White,
                activeTextColor = Color.Black,
                label = if (tracingBwMode) "B&W" else "Color",
                icon = Icons.Default.Contrast,
                testTag = "bw_toggle_button",
                onClick = onToggleTracingBw
            )

            // Phone / Laptop Mode Switch (Module 13)
            TopPillChip(
                active = workspaceMode == WorkspaceMode.LAPTOP,
                activeColor = VioletContainer,
                activeTextColor = VioletBright,
                label = workspaceMode.label,
                icon = if (workspaceMode == WorkspaceMode.LAPTOP) Icons.Default.Computer else Icons.Default.Smartphone,
                testTag = "workspace_mode_toggle",
                onClick = onToggleWorkspaceMode
            )

            IconButton(onClick = onResetZoom, modifier = Modifier.testTag("fit_zoom_button")) {
                Icon(
                    imageVector = Icons.Default.FitScreen,
                    contentDescription = "Fit A4 to screen",
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }

            IconButton(onClick = onOpenProjects, modifier = Modifier.testTag("projects_button")) {
                Icon(
                    imageVector = Icons.Default.FolderOpen,
                    contentDescription = "Drafts & Presets",
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            // Primary Export PDF CTA
            Button(
                onClick = onExportPdf,
                colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .height(38.dp)
                    .testTag("export_pdf_button")
            ) {
                Icon(
                    imageVector = Icons.Default.PictureAsPdf,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text("PDF", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(StudioBorder)
        )
    }
}

@Composable
private fun TopPillChip(
    active: Boolean,
    activeColor: Color,
    activeTextColor: Color = Color.White,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    testTag: String,
    onClick: () -> Unit
) {
    val bg = if (active) activeColor else StudioSurfaceElevated
    val fg = if (active) activeTextColor else TextSecondary
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .padding(horizontal = 2.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .border(1.dp, if (active) activeColor else StudioBorder, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(imageVector = icon, contentDescription = label, tint = fg, modifier = Modifier.size(15.dp))
            Text(text = label, color = fg, fontSize = 11.sp, fontWeight = FontWeight.Medium)
        }
    }
}
