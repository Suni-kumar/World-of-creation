package com.sepfol.app.ui.viewer

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.util.Base64
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Create
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FitScreen
import androidx.compose.material.icons.rounded.NoteAlt
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sepfol.app.domain.model.VaultItem
import com.sepfol.app.ui.theme.RadiusL
import com.sepfol.app.ui.theme.RadiusM
import com.sepfol.app.ui.theme.SepFolTheme
import com.sepfol.app.ui.theme.SpacingL
import com.sepfol.app.ui.theme.SpacingM
import com.sepfol.app.ui.theme.SpacingS
import com.sepfol.app.ui.theme.SpacingXS
import com.sepfol.app.ui.viewmodel.InternalPdfViewerViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

@Composable
fun InternalPdfViewerScreen(
    vaultItem: VaultItem,
    viewModel: InternalPdfViewerViewModel,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var renderedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isRendering by remember { mutableStateOf(true) }
    var totalPages by remember { mutableIntStateOf(1) }

    // Transformation states
    var scale by remember { mutableFloatStateOf(1.0f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    // Setup file in ViewModel
    LaunchedEffect(vaultItem.id) {
        viewModel.loadFile(vaultItem)
    }

    // PDF Renderer manager
    LaunchedEffect(vaultItem.id, uiState.currentPage) {
        isRendering = true
        withContext(Dispatchers.IO) {
            try {
                val pdfFile = File(context.cacheDir, "preview_${vaultItem.id}.pdf")
                if (vaultItem.contentData != null) {
                    val bytes = Base64.decode(vaultItem.contentData, Base64.DEFAULT)
                    FileOutputStream(pdfFile).use { it.write(bytes) }
                }

                if (pdfFile.exists() && pdfFile.length() > 0) {
                    val pfd = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY)
                    val renderer = PdfRenderer(pfd)
                    totalPages = renderer.pageCount
                    viewModel.setTotalPageCount(totalPages)

                    val pageIndex = (uiState.currentPage - 1).coerceIn(0, totalPages - 1)
                    val page = renderer.openPage(pageIndex)

                    val width = page.width * 2
                    val height = page.height * 2
                    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                    val canvas = android.graphics.Canvas(bitmap)
                    canvas.drawColor(AndroidColor.WHITE)
                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    page.close()
                    renderer.close()
                    pfd.close()

                    withContext(Dispatchers.Main) {
                        renderedBitmap = bitmap
                        isRendering = false
                    }
                } else {
                    // Fallback synthetic page generation for sample notes / documents
                    val bitmap = Bitmap.createBitmap(1200, 1600, Bitmap.Config.ARGB_8888)
                    val canvas = android.graphics.Canvas(bitmap)
                    canvas.drawColor(AndroidColor.WHITE)

                    val paint = Paint().apply {
                        color = AndroidColor.DKGRAY
                        textSize = 42f
                        isAntiAlias = true
                    }
                    canvas.drawText("SepFol Study OS Document Viewer", 100f, 150f, paint)

                    paint.textSize = 28f
                    paint.color = AndroidColor.GRAY
                    canvas.drawText("Document: ${vaultItem.name}", 100f, 220f, paint)
                    canvas.drawText("Page: ${uiState.currentPage}", 100f, 260f, paint)

                    paint.color = AndroidColor.BLACK
                    paint.textSize = 32f
                    val lines = (vaultItem.contentData ?: "Content preview for ${vaultItem.name}").lines()
                    var y = 340f
                    for (line in lines) {
                        canvas.drawText(line, 100f, y, paint)
                        y += 45f
                        if (y > 1500f) break
                    }

                    withContext(Dispatchers.Main) {
                        renderedBitmap = bitmap
                        totalPages = 3
                        viewModel.setTotalPageCount(3)
                        isRendering = false
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    isRendering = false
                }
            }
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("internal_pdf_viewer_screen"),
        containerColor = Color(0xFF0F172A), // Dark slate viewport
        topBar = {
            // Sticky Top Bar
            Surface(
                color = SepFolTheme.colors.surface.copy(alpha = 0.96f),
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = SpacingM, vertical = SpacingS),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.testTag("close_pdf_viewer_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = SepFolTheme.colors.textPrimary
                            )
                        }

                        Spacer(modifier = Modifier.width(SpacingS))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = vaultItem.name,
                                color = SepFolTheme.colors.textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Page ${uiState.currentPage} of ${uiState.totalPageCount}",
                                color = SepFolTheme.colors.textMuted,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Annotation Pen Mode Toggle
                        IconButton(
                            onClick = { viewModel.onToggleAnnotationMode() },
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = if (uiState.isAnnotationMode) SepFolTheme.colors.primary.copy(alpha = 0.2f) else Color.Transparent
                            ),
                            modifier = Modifier.testTag("toggle_annotation_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Create,
                                contentDescription = "Annotation Pen",
                                tint = if (uiState.isAnnotationMode) SepFolTheme.colors.primary else SepFolTheme.colors.textMuted
                            )
                        }

                        // Page Notes Drawer Trigger
                        IconButton(
                            onClick = { viewModel.setNotesSheetOpen(true) },
                            modifier = Modifier.testTag("open_notes_sheet_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NoteAlt,
                                contentDescription = "Page Notes",
                                tint = Color(0xFFF59E0B)
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            // Bottom Pagination & Zoom Bar
            Surface(
                color = SepFolTheme.colors.surface.copy(alpha = 0.96f),
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = SpacingM, vertical = SpacingS),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Zoom Controls
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                scale = (scale - 0.25f).coerceIn(0.5f, 3.0f)
                                viewModel.onZoomChange(scale)
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Rounded.ZoomOut, contentDescription = "Zoom Out", tint = SepFolTheme.colors.textMuted)
                        }

                        IconButton(
                            onClick = {
                                scale = 1.0f
                                offset = Offset.Zero
                                viewModel.onResetZoom()
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Rounded.FitScreen, contentDescription = "Reset Zoom", tint = SepFolTheme.colors.textMuted)
                        }

                        IconButton(
                            onClick = {
                                scale = (scale + 0.25f).coerceIn(0.5f, 3.0f)
                                viewModel.onZoomChange(scale)
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Rounded.ZoomIn, contentDescription = "Zoom In", tint = SepFolTheme.colors.textMuted)
                        }
                    }

                    // Page Navigation
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(SpacingS)
                    ) {
                        IconButton(
                            onClick = { viewModel.onPreviousPage() },
                            enabled = uiState.currentPage > 1,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("prev_page_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ChevronLeft,
                                contentDescription = "Previous Page",
                                tint = if (uiState.currentPage > 1) SepFolTheme.colors.textPrimary else SepFolTheme.colors.textMuted.copy(alpha = 0.3f)
                            )
                        }

                        Text(
                            text = "${uiState.currentPage} / ${uiState.totalPageCount}",
                            color = SepFolTheme.colors.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )

                        IconButton(
                            onClick = { viewModel.onNextPage() },
                            enabled = uiState.currentPage < uiState.totalPageCount,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("next_page_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = "Next Page",
                                tint = if (uiState.currentPage < uiState.totalPageCount) SepFolTheme.colors.textPrimary else SepFolTheme.colors.textMuted.copy(alpha = 0.3f)
                            )
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            if (isRendering) {
                CircularProgressIndicator(
                    color = SepFolTheme.colors.primary,
                    modifier = Modifier.size(48.dp)
                )
            } else {
                val currentBitmap = renderedBitmap
                if (currentBitmap != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(uiState.isAnnotationMode) {
                                if (!uiState.isAnnotationMode) {
                                    detectTransformGestures { _, pan, zoom, _ ->
                                        scale = (scale * zoom).coerceIn(0.5f, 3.0f)
                                        offset = Offset(offset.x + pan.x, offset.y + pan.y)
                                    }
                                }
                            }
                            .pointerInput(Unit) {
                                detectTapGestures(
                                    onDoubleTap = {
                                        scale = if (scale > 1.0f) 1.0f else 2.0f
                                        offset = Offset.Zero
                                    }
                                )
                            }
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                translationX = offset.x
                                translationY = offset.y
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        // Rendered Document Page
                        Image(
                            bitmap = currentBitmap.asImageBitmap(),
                            contentDescription = "PDF Page ${uiState.currentPage}",
                            modifier = Modifier
                                .fillMaxWidth(0.92f)
                                .clip(RoundedCornerShape(RadiusM)),
                            contentScale = ContentScale.FillWidth
                        )

                        // Annotation Overlay Canvas
                        val pageHighlights = remember(uiState.highlights, uiState.currentPage) {
                            uiState.highlights.filter { it.pageNumber == uiState.currentPage }
                        }

                        PdfAnnotationCanvas(
                            pageHighlights = pageHighlights,
                            isAnnotationMode = uiState.isAnnotationMode,
                            activeColorHex = uiState.activeColorHex,
                            onAddHighlight = { nLeft, nTop, nWidth, nHeight, _ ->
                                viewModel.onAddHighlight(
                                    page = uiState.currentPage,
                                    x = nLeft,
                                    y = nTop,
                                    width = nWidth,
                                    height = nHeight
                                )
                            },
                            onDeleteHighlight = { highlightId ->
                                viewModel.onDeleteHighlight(highlightId)
                            },
                            modifier = Modifier.fillMaxWidth(0.92f)
                        )
                    }
                }
            }

            // Floating Annotation Color Palette
            AnimatedVisibility(
                visible = uiState.isAnnotationMode,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = SpacingL)
            ) {
                AnnotationPaletteStrip(
                    activeColorHex = uiState.activeColorHex,
                    onColorSelected = { colorHex ->
                        viewModel.onSelectColor(colorHex)
                    }
                )
            }
        }
    }

    // Modal: Sticky Page Notes Drawer
    if (uiState.isNotesSheetOpen) {
        PdfPageNotesSheet(
            currentPage = uiState.currentPage,
            notes = uiState.pageNotes,
            onDismiss = { viewModel.setNotesSheetOpen(false) },
            onAddNote = { content ->
                viewModel.onSavePageNote(
                    page = uiState.currentPage,
                    noteText = content
                )
            },
            onDeleteNote = { noteId ->
                viewModel.onDeletePageNote(noteId)
            }
        )
    }
}
