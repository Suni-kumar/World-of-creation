package com.sepfol.app.ui.viewer

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sepfol.app.domain.model.PdfHighlight
import com.sepfol.app.ui.components.parseColorSafe
import com.sepfol.app.ui.theme.RadiusL
import com.sepfol.app.ui.theme.RadiusM
import com.sepfol.app.ui.theme.SepFolTheme
import com.sepfol.app.ui.theme.SpacingM
import com.sepfol.app.ui.theme.SpacingS
import com.sepfol.app.ui.theme.SpacingXS
import kotlin.math.max
import kotlin.math.min

val PDF_ANNOTATION_PALETTE = listOf(
    "#FFE600", // Yellow
    "#10B981", // Emerald
    "#F43F5E", // Rose
    "#06B6D4"  // Cyan
)

@Composable
fun PdfAnnotationCanvas(
    pageHighlights: List<PdfHighlight>,
    isAnnotationMode: Boolean,
    activeColorHex: String,
    onAddHighlight: (normLeft: Float, normTop: Float, normWidth: Float, normHeight: Float, colorHex: String) -> Unit,
    onDeleteHighlight: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var dragStart by remember { mutableStateOf<Offset?>(null) }
    var dragCurrent by remember { mutableStateOf<Offset?>(null) }
    var selectedHighlightToDelete by remember { mutableStateOf<PdfHighlight?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag("pdf_annotation_canvas")
                .pointerInput(isAnnotationMode, pageHighlights) {
                    if (isAnnotationMode) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                dragStart = offset
                                dragCurrent = offset
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                dragCurrent = change.position
                            },
                            onDragEnd = {
                                val start = dragStart
                                val current = dragCurrent
                                if (start != null && current != null && size.width > 0 && size.height > 0) {
                                    val left = min(start.x, current.x)
                                    val top = min(start.y, current.y)
                                    val width = (start.x - current.x).let { if (it < 0) -it else it }
                                    val height = (start.y - current.y).let { if (it < 0) -it else it }

                                    // Only record if reasonable drag size (at least 10px)
                                    if (width > 10f && height > 10f) {
                                        val normLeft = left / size.width
                                        val normTop = top / size.height
                                        val normWidth = width / size.width
                                        val normHeight = height / size.height

                                        onAddHighlight(normLeft, normTop, normWidth, normHeight, activeColorHex)
                                    }
                                }
                                dragStart = null
                                dragCurrent = null
                            },
                            onDragCancel = {
                                dragStart = null
                                dragCurrent = null
                            }
                        )
                    } else {
                        detectTapGestures { tapOffset ->
                            if (size.width > 0 && size.height > 0) {
                                val normTapX = tapOffset.x / size.width
                                val normTapY = tapOffset.y / size.height

                                val hit = pageHighlights.firstOrNull { h ->
                                    normTapX >= h.x &&
                                            normTapX <= (h.x + h.width) &&
                                            normTapY >= h.y &&
                                            normTapY <= (h.y + h.height)
                                }
                                if (hit != null) {
                                    selectedHighlightToDelete = hit
                                }
                            }
                        }
                    }
                }
        ) {
            val canvasWidth = size.width
            val canvasHeight = size.height

            // 1. Draw saved highlights
            pageHighlights.forEach { highlight ->
                val left = highlight.x * canvasWidth
                val top = highlight.y * canvasHeight
                val width = highlight.width * canvasWidth
                val height = highlight.height * canvasHeight

                val color = parseColorSafe(highlight.color, Color.Yellow)

                drawRect(
                    color = color.copy(alpha = 0.35f),
                    topLeft = Offset(left, top),
                    size = Size(width, height),
                    style = Fill
                )
                drawRect(
                    color = color.copy(alpha = 0.75f),
                    topLeft = Offset(left, top),
                    size = Size(width, height),
                    style = Stroke(width = 2.dp.toPx())
                )
            }

            // 2. Draw currently active in-progress drag highlight
            val start = dragStart
            val current = dragCurrent
            if (isAnnotationMode && start != null && current != null) {
                val left = min(start.x, current.x)
                val top = min(start.y, current.y)
                val width = (start.x - current.x).let { if (it < 0) -it else it }
                val height = (start.y - current.y).let { if (it < 0) -it else it }

                val activeColor = parseColorSafe(activeColorHex, Color.Yellow)

                drawRect(
                    color = activeColor.copy(alpha = 0.40f),
                    topLeft = Offset(left, top),
                    size = Size(width, height),
                    style = Fill
                )
                drawRect(
                    color = activeColor,
                    topLeft = Offset(left, top),
                    size = Size(width, height),
                    style = Stroke(width = 2.dp.toPx())
                )
            }
        }
    }

    // Modal to delete highlight on tap
    selectedHighlightToDelete?.let { highlight ->
        AlertDialog(
            onDismissRequest = { selectedHighlightToDelete = null },
            modifier = Modifier.testTag("delete_highlight_dialog"),
            shape = RoundedCornerShape(RadiusL),
            containerColor = SepFolTheme.colors.surface,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = "Delete",
                    tint = Color(0xFFF43F5E),
                    modifier = Modifier.padding(top = SpacingS)
                )
            },
            title = {
                Text(
                    text = "Delete Highlight?",
                    color = SepFolTheme.colors.textPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Do you want to remove this highlight annotation from the page?",
                    color = SepFolTheme.colors.textMuted,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteHighlight(highlight.id)
                        selectedHighlightToDelete = null
                    },
                    shape = RoundedCornerShape(RadiusM),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFF43F5E),
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("confirm_delete_highlight_btn")
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { selectedHighlightToDelete = null },
                    shape = RoundedCornerShape(RadiusM)
                ) {
                    Text("Keep", color = SepFolTheme.colors.textMuted)
                }
            }
        )
    }
}

@Composable
fun AnnotationPaletteStrip(
    activeColorHex: String,
    onColorSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(RadiusM),
        color = SepFolTheme.colors.surface.copy(alpha = 0.95f),
        shadowElevation = 6.dp,
        modifier = modifier.testTag("annotation_palette_strip")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = SpacingM, vertical = SpacingS),
            horizontalArrangement = Arrangement.spacedBy(SpacingS),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PDF_ANNOTATION_PALETTE.forEach { colorHex ->
                val color = parseColorSafe(colorHex, Color.Yellow)
                val isSelected = activeColorHex.equals(colorHex, ignoreCase = true)

                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(color)
                        .border(
                            width = if (isSelected) 3.dp else 1.dp,
                            color = if (isSelected) SepFolTheme.colors.textPrimary else Color.Transparent,
                            shape = CircleShape
                        )
                        .clickable { onColorSelected(colorHex) }
                )
            }
        }
    }
}
