package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.local.PreferencesManager.SavedDocEntry
import com.example.ui.components.PillTag
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.StudyPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

data class OpenedDocumentRequest(
    val uri: String,
    val name: String,
    val mimeType: String,
    val sizeBytes: Long,
)

private enum class DocKind(val label: String, val accent: Color) {
    PDF("PDF", Color(0xFFDC2626)),
    IMAGE("Image", Color(0xFF0D9488)),
    TEXT("Text", Color(0xFF2563EB)),
    OTHER("Document", Color(0xFF7C3AED)),
}

private fun classifyDocument(name: String, mimeType: String): DocKind {
    val lowerMime = mimeType.lowercase()
    val lowerName = name.lowercase()
    return when {
        lowerMime == "application/pdf" || lowerName.endsWith(".pdf") -> DocKind.PDF
        lowerMime.startsWith("image/") ||
            listOf(".png", ".jpg", ".jpeg", ".webp", ".bmp", ".gif").any { lowerName.endsWith(it) } -> DocKind.IMAGE
        lowerMime.startsWith("text/") ||
            lowerMime in setOf("application/json", "application/xml", "application/javascript") ||
            listOf(".txt", ".md", ".csv", ".json", ".xml", ".html", ".htm", ".kt", ".java", ".py", ".c", ".cpp", ".log").any {
                lowerName.endsWith(it)
            } -> DocKind.TEXT
        else -> DocKind.OTHER
    }
}

private fun iconForKind(kind: DocKind): ImageVector = when (kind) {
    DocKind.PDF -> Icons.Default.PictureAsPdf
    DocKind.IMAGE -> Icons.Default.Image
    DocKind.TEXT -> Icons.Default.TextFields
    DocKind.OTHER -> Icons.Default.Description
}

private fun formatFileSize(bytes: Long): String = when {
    bytes <= 0L -> "Unknown size"
    bytes < 1024L -> "$bytes B"
    bytes < 1024L * 1024L -> "${bytes / 1024L} KB"
    else -> String.format("%.1f MB", bytes / (1024f * 1024f))
}

fun queryDocumentMetadata(context: Context, uri: Uri): OpenedDocumentRequest {
    val resolver = context.contentResolver
    var name = uri.lastPathSegment?.substringAfterLast('/')?.ifBlank { null } ?: "Document"
    var size = -1L
    runCatching {
        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (nameIdx >= 0 && !cursor.isNull(nameIdx)) {
                        name = cursor.getString(nameIdx)
                    }
                    if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                        size = cursor.getLong(sizeIdx)
                    }
                }
            }
    }
    val mimeType = resolver.getType(uri) ?: "*/*"
    return OpenedDocumentRequest(
        uri = uri.toString(),
        name = name,
        mimeType = mimeType,
        sizeBytes = size,
    )
}

fun openDocumentWithSystemApp(context: Context, doc: OpenedDocumentRequest) {
    runCatching {
        val uri = Uri.parse(doc.uri)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, doc.mimeType.ifBlank { "*/*" })
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, "Open ${doc.name}"))
    }.onFailure {
        Toast.makeText(context, "No installed app found to open this file type.", Toast.LENGTH_LONG).show()
    }
}

@Composable
fun rememberDocumentPickerLauncher(
    onDocumentPicked: (OpenedDocumentRequest) -> Unit,
): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            val meta = queryDocumentMetadata(context, uri)
            onDocumentPicked(meta)
        }
    }
    return {
        launcher.launch(arrayOf("*/*"))
    }
}

@Composable
fun DocumentsLibraryContent(
    recentDocuments: List<SavedDocEntry>,
    onPickAndOpenDocument: (OpenedDocumentRequest) -> Unit,
    onOpenRecent: (SavedDocEntry) -> Unit,
    onRemoveRecent: (String) -> Unit,
    extraSectionSlot: (@Composable () -> Unit)? = null,
) {
    val launchPicker = rememberDocumentPickerLauncher(onDocumentPicked = onPickAndOpenDocument)

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Hero banner
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF991B1B),
                                Color(0xFFDC2626),
                                Color(0xFF1F2937),
                            )
                        )
                    ),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        PillTag(
                            text = "OFFLINE READER",
                            containerColor = Color.White.copy(alpha = 0.2f),
                            contentColor = Color.White,
                        )
                        Icon(
                            Icons.Default.PictureAsPdf,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(26.dp),
                        )
                    }
                    Text(
                        text = "Open Any PDF or Document",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                    )
                    Text(
                        text = "Read question papers, textbooks, PDFs, TXT, Markdown, CSV, images, DOCX & PPT distraction-free right inside EasyPass.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.92f),
                    )
                    Button(
                        onClick = launchPicker,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color(0xFF991B1B),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("open_any_document_btn"),
                    ) {
                        Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Pick PDF / Document", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }

        if (extraSectionSlot != null) {
            item {
                extraSectionSlot()
            }
        }

        // Supported format pills
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf("PDF (Built-in)", "TXT / MD / CSV", "Images", "DOC / DOCX", "PPT / PPTX", "XLS / XLSX").forEach { fmt ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                        Text(
                            text = fmt,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Recent Documents",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                if (recentDocuments.isNotEmpty()) {
                    Text(
                        text = "${recentDocuments.size} saved",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        if (recentDocuments.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                        Text(
                            text = "No documents opened yet",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Tap \"Pick PDF / Document\" above to open any study PDF, question paper, or file from your phone.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        } else {
            items(recentDocuments, key = { it.uri }) { doc ->
                val kind = classifyDocument(doc.name, doc.mimeType)
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenRecent(doc) }
                        .testTag("recent_doc_${doc.name.hashCode()}"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(kind.accent.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = iconForKind(kind),
                                contentDescription = kind.label,
                                tint = kind.accent,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = doc.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${kind.label} • ${formatFileSize(doc.sizeBytes)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(onClick = { onRemoveRecent(doc.uri) }) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Remove ${doc.name}",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DocumentViewerScreen(
    document: OpenedDocumentRequest,
    onClose: () -> Unit,
) {
    val context = LocalContext.current
    val kind = remember(document) { classifyDocument(document.name, document.mimeType) }
    var zoomScale by remember { mutableFloatStateOf(1f) }

    BackHandler { onClose() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Reader Top Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("doc_viewer_back_btn"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Close document")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = document.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${kind.label} • ${formatFileSize(document.sizeBytes)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (kind == DocKind.PDF || kind == DocKind.TEXT) {
                    IconButton(
                        onClick = { zoomScale = (zoomScale - 0.2f).coerceAtLeast(0.8f) },
                        modifier = Modifier.testTag("doc_zoom_out_btn"),
                    ) {
                        Icon(Icons.Default.ZoomOut, contentDescription = "Zoom out")
                    }
                    IconButton(
                        onClick = { zoomScale = (zoomScale + 0.2f).coerceAtMost(2.2f) },
                        modifier = Modifier.testTag("doc_zoom_in_btn"),
                    ) {
                        Icon(Icons.Default.ZoomIn, contentDescription = "Zoom in")
                    }
                }
                IconButton(
                    onClick = { openDocumentWithSystemApp(context, document) },
                    modifier = Modifier.testTag("doc_open_external_btn"),
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = "Open with another app",
                    )
                }
            }
        }

        // Body
        when (kind) {
            DocKind.PDF -> PdfReaderBody(
                document = document,
                zoomScale = zoomScale,
                onOpenExternal = { openDocumentWithSystemApp(context, document) },
            )
            DocKind.IMAGE -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0A0A0A))
                    .padding(12.dp),
                contentAlignment = Alignment.Center,
            ) {
                AsyncImage(
                    model = Uri.parse(document.uri),
                    contentDescription = document.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            DocKind.TEXT -> TextReaderBody(
                document = document,
                zoomScale = zoomScale,
                onOpenExternal = { openDocumentWithSystemApp(context, document) },
            )
            DocKind.OTHER -> UnsupportedFormatBody(
                document = document,
                onOpenExternal = { openDocumentWithSystemApp(context, document) },
            )
        }
    }
}

@Composable
private fun PdfReaderBody(
    document: OpenedDocumentRequest,
    zoomScale: Float,
    onOpenExternal: () -> Unit,
) {
    val context = LocalContext.current
    var rendererHolder by remember(document.uri) { mutableStateOf<PdfSession?>(null) }
    var loadError by remember(document.uri) { mutableStateOf<String?>(null) }
    var isLoading by remember(document.uri) { mutableStateOf(true) }

    DisposableEffect(document.uri) {
        onDispose {
            rendererHolder?.closeQuietly()
            rendererHolder = null
        }
    }

    LaunchedEffect(document.uri) {
        isLoading = true
        loadError = null
        val result = withContext(Dispatchers.IO) {
            runCatching {
                val pfd = context.contentResolver.openFileDescriptor(Uri.parse(document.uri), "r")
                    ?: throw IllegalStateException("Unable to access this PDF file.")
                val renderer = PdfRenderer(pfd)
                PdfSession(pfd = pfd, renderer = renderer)
            }
        }
        result.onSuccess {
            rendererHolder = it
            isLoading = false
        }.onFailure { err ->
            loadError = err.message ?: "Could not render this PDF. It may be password-protected or moved."
            isLoading = false
        }
    }

    when {
        isLoading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CircularProgressIndicator()
                Text("Opening PDF...", style = MaterialTheme.typography.bodyMedium)
            }
        }
        loadError != null || rendererHolder == null -> ErrorOpenCard(
            message = loadError ?: "Unable to preview this PDF.",
            onOpenExternal = onOpenExternal,
        )
        else -> {
            val session = rendererHolder!!
            val pageCount = session.pageCount
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                items(count = pageCount, key = { it }) { pageIndex ->
                    PdfPageCard(
                        session = session,
                        pageIndex = pageIndex,
                        totalPages = pageCount,
                        zoomScale = zoomScale,
                    )
                }
            }
        }
    }
}

private class PdfSession(
    private val pfd: android.os.ParcelFileDescriptor,
    private val renderer: PdfRenderer,
) {
    private val mutex = Mutex()
    val pageCount: Int = renderer.pageCount

    suspend fun renderPage(index: Int, targetWidthPx: Int): Pair<Bitmap, Float>? =
        mutex.withLock {
            withContext(Dispatchers.IO) {
                runCatching {
                    val page = renderer.openPage(index)
                    try {
                        val safeWidth = targetWidthPx.coerceIn(600, 1800)
                        val aspect = page.height.toFloat() / page.width.toFloat().coerceAtLeast(1f)
                        val targetHeight = (safeWidth * aspect).toInt().coerceIn(400, 2600)
                        val bitmap = Bitmap.createBitmap(safeWidth, targetHeight, Bitmap.Config.ARGB_8888)
                        bitmap.eraseColor(AndroidColor.WHITE)
                        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        bitmap to (page.width.toFloat() / page.height.toFloat().coerceAtLeast(1f))
                    } finally {
                        page.close()
                    }
                }.getOrNull()
            }
        }

    fun closeQuietly() {
        runCatching { renderer.close() }
        runCatching { pfd.close() }
    }
}

@Composable
private fun PdfPageCard(
    session: PdfSession,
    pageIndex: Int,
    totalPages: Int,
    zoomScale: Float,
) {
    var bitmap by remember(session, pageIndex) { mutableStateOf<Bitmap?>(null) }
    var aspect by remember(session, pageIndex) { mutableFloatStateOf(0.707f) }
    var renderWidth by remember { mutableIntStateOf(1080) }

    LaunchedEffect(session, pageIndex, renderWidth) {
        val rendered = session.renderPage(pageIndex, renderWidth)
        if (rendered != null) {
            bitmap = rendered.first
            aspect = rendered.second
        }
    }

    val baseWidth = 340.dp
    val surfaceModifier = if (zoomScale > 1.01f) {
        Modifier
            .width(baseWidth * zoomScale)
            .aspectRatio(aspect)
    } else {
        Modifier
            .fillMaxWidth(zoomScale.coerceIn(0.6f, 1f))
            .aspectRatio(aspect)
    }

    val containerModifier = if (zoomScale > 1.01f) {
        Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
    } else {
        Modifier.fillMaxWidth()
    }

    Column(
        modifier = containerModifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color.White,
            shadowElevation = 3.dp,
            modifier = surfaceModifier,
        ) {
            val bmp = bitmap
            if (bmp != null) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = "PDF page ${pageIndex + 1}",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(modifier = Modifier.size(28.dp))
                }
            }
        }
        Text(
            text = "Page ${pageIndex + 1} of $totalPages",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun TextReaderBody(
    document: OpenedDocumentRequest,
    zoomScale: Float,
    onOpenExternal: () -> Unit,
) {
    val context = LocalContext.current
    var content by remember(document.uri) { mutableStateOf<String?>(null) }
    var isTruncated by remember(document.uri) { mutableStateOf(false) }
    var errorText by remember(document.uri) { mutableStateOf<String?>(null) }

    LaunchedEffect(document.uri) {
        val maxBytes = 500_000
        withContext(Dispatchers.IO) {
            runCatching {
                context.contentResolver.openInputStream(Uri.parse(document.uri))?.use { stream ->
                    val buffer = ByteArray(maxBytes + 1)
                    var total = 0
                    while (total < buffer.size) {
                        val read = stream.read(buffer, total, buffer.size - total)
                        if (read <= 0) break
                        total += read
                    }
                    isTruncated = total > maxBytes
                    val len = total.coerceAtMost(maxBytes)
                    String(buffer, 0, len, Charsets.UTF_8)
                } ?: throw IllegalStateException("Could not read this file.")
            }
        }.onSuccess { text ->
            content = text
        }.onFailure { err ->
            errorText = err.message ?: "Unable to read text content."
        }
    }

    when {
        errorText != null -> ErrorOpenCard(message = errorText!!, onOpenExternal = onOpenExternal)
        content == null -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        else -> {
            val isCodeOrCsv = remember(document.name) {
                listOf(".csv", ".json", ".xml", ".kt", ".java", ".py", ".c", ".cpp", ".html").any {
                    document.name.lowercase().endsWith(it)
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (isTruncated) {
                    PillTag(
                        text = "Showing first 500 KB • Open externally for full file",
                        containerColor = StudyPalette.EnglishSoft,
                        contentColor = Color(0xFF92400E),
                    )
                }
                Text(
                    text = content.orEmpty(),
                    fontFamily = if (isCodeOrCsv) JetBrainsMonoFamily else null,
                    fontSize = (14f * zoomScale).coerceIn(11f, 28f).sp,
                    lineHeight = (22f * zoomScale).coerceIn(17f, 40f).sp,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
        }
    }
}

@Composable
private fun UnsupportedFormatBody(
    document: OpenedDocumentRequest,
    onOpenExternal: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier.widthIn(max = 420.dp),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Default.Description,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp),
                    )
                }
                Text(
                    text = document.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                PillTag(
                    text = "${document.mimeType} • ${formatFileSize(document.sizeBytes)}",
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "PDF, text, markdown, CSV, and image files render natively right here. For Office formats like DOCX, PPTX, or XLSX, tap below to open cleanly with your device viewer.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Button(
                    onClick = onOpenExternal,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("doc_open_with_device_btn"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Open with Device App", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ErrorOpenCard(
    message: String,
    onOpenExternal: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Could Not Preview Inside App",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                OutlinedButton(
                    onClick = onOpenExternal,
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Open with Another App")
                }
            }
        }
    }
}
