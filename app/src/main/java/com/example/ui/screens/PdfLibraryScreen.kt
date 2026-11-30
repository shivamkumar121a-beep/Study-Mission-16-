package com.example.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.EducationalCatalog
import com.example.data.PdfLibraryDoc
import com.example.data.PdfNoteExporter
import com.example.data.StudyNote
import com.example.data.SuperAppCatalog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InfoBadge
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.GoldBright
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.StudySuccess

@Composable
fun PdfLibraryScreen(
    savedPdfDocs: List<PdfLibraryDoc>,
    onSavePdfDoc: (PdfLibraryDoc, (String) -> Unit, (String) -> Unit) -> Unit,
    onDeletePdfDoc: (String) -> Unit,
    onAskAiFromPdfPage: (label: String, prompt: String, pageBitmap: Bitmap) -> Unit,
    onSaveAnnotationsToNotes: (StudyNote) -> Unit,
    onAddPageToRevision: (title: String, content: String, subject: String) -> Unit,
    onStatusMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var activeReaderDoc by remember { mutableStateOf<PdfLibraryDoc?>(null) }

    if (activeReaderDoc != null) {
        BuiltInPdfReaderView(
            doc = activeReaderDoc!!,
            onBack = { activeReaderDoc = null },
            onUpdateDoc = { updated ->
                activeReaderDoc = updated
                onSavePdfDoc(updated, {}, onStatusMessage)
            },
            onAskAiWithPage = onAskAiFromPdfPage,
            onSaveAnnotationsToNotes = onSaveAnnotationsToNotes,
            onAddPageToRevision = onAddPageToRevision,
            onStatusMessage = onStatusMessage
        )
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = मेरी PDF लाइब्रेरी, 1 = निःशुल्क OER विश्वविद्यालय
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("सभी") }
    val categories = remember { listOf("सभी", "भूगोल (Geography)", "MA भूगोल", "UGC NET/JRF", "UPSC", "करेंट अफेयर्स") }

    // SAF OpenDocument Picker (Zero broad storage permissions - Google Play Compliant)
    val openPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                try {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: SecurityException) {
                    // Best-effort persistable permission
                }
                var displayName = "अध्ययन पुस्तक.pdf"
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0 && cursor.moveToFirst()) {
                        displayName = cursor.getString(idx) ?: displayName
                    }
                }
                var pageCount = 0L
                context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                    PdfRenderer(pfd).use { renderer ->
                        pageCount = renderer.pageCount.toLong()
                    }
                }
                val newDoc = PdfLibraryDoc(
                    title = displayName.removeSuffix(".pdf"),
                    uriString = uri.toString(),
                    category = if (selectedCategory == "सभी") "भूगोल (Geography)" else selectedCategory,
                    totalPages = pageCount,
                    lastPage = 0L
                )
                onSavePdfDoc(
                    newDoc,
                    { id ->
                        val withId = newDoc.copy(id = id)
                        activeReaderDoc = withId
                        onStatusMessage("PDF ऑफ़लाइन लाइब्रेरी में जोड़ी गई ($pageCount पृष्ठ)!")
                    },
                    onStatusMessage
                )
            } catch (e: Exception) {
                onStatusMessage("PDF खोलने में त्रुटि: ${e.localizedMessage}")
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("pdf_library_screen")
    ) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("मेरी PDF लाइब्रेरी (${savedPdfDocs.size})", fontWeight = FontWeight.SemiBold) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("निःशुल्क OER व NCERT", fontWeight = FontWeight.SemiBold) }
            )
        }

        if (selectedTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = NavyDeep,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "संपूर्ण PDF विश्वविद्यालय (ऑफ़लाइन रीडर)",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "अपनी NCERT, IGNOU, नोट्स या पुस्तक PDF जोड़ें — पृष्ठ बुकमार्क, हाइलाइट नोट्स और AI सारांश सीधे ऐप में प्राप्त करें।",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { openPdfLauncher.launch(arrayOf("application/pdf")) },
                                colors = ButtonDefaults.buttonColors(containerColor = GoldBright, contentColor = NavyDeep),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("import_pdf_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("डिवाइस से PDF जोड़ें व पढ़ें", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("PDF या एनोटेशन खोजें...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                val filteredDocs = savedPdfDocs.filter { doc ->
                    val q = searchQuery.trim()
                    q.isBlank() ||
                        doc.title.contains(q, ignoreCase = true) ||
                        doc.category.contains(q, ignoreCase = true) ||
                        doc.annotations.any { it.contains(q, ignoreCase = true) }
                }

                if (filteredDocs.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Default.PictureAsPdf,
                            title = "कोई PDF जोड़ी नहीं गई है",
                            description = "ऊपर 'डिवाइस से PDF जोड़ें व पढ़ें' बटन दबाकर अपनी अध्ययन PDF खोलें, या 'निःशुल्क OER व NCERT' टैब से प्रामाणिक सरकारी PDF डाउनलोड करें।"
                        )
                    }
                } else {
                    items(filteredDocs, key = { it.id.ifBlank { it.uriString } }) { doc ->
                        Card(
                            onClick = { activeReaderDoc = doc },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(46.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            Icons.Default.PictureAsPdf,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = doc.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${doc.category} • पृष्ठ ${doc.lastPage + 1}/${doc.totalPages.coerceAtLeast(1)} • बुकमार्क: ${doc.bookmarkedPages.size} • नोट्स: ${doc.annotations.size}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onDeletePdfDoc(doc.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "PDF हटाएं", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Verified Open Educational Resources (OER) Directory
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(categories) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat) }
                            )
                        }
                    }
                }
                val filteredOer = SuperAppCatalog.openPdfResources.filter {
                    selectedCategory == "सभी" || it.category.contains(selectedCategory, ignoreCase = true)
                }
                items(filteredOer, key = { it.id }) { res ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(15.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                InfoBadge(
                                    label = res.licenseLabel,
                                    containerColor = StudySuccess.copy(alpha = 0.14f),
                                    contentColor = StudySuccess
                                )
                                InfoBadge(
                                    label = res.category,
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(res.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                text = "${res.provider} • ${res.language}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = res.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = { openExternalUrl(context, res.officialUrl) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("आधिकारिक निःशुल्क पोर्टल खोलें")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BuiltInPdfReaderView(
    doc: PdfLibraryDoc,
    onBack: () -> Unit,
    onUpdateDoc: (PdfLibraryDoc) -> Unit,
    onAskAiWithPage: (label: String, prompt: String, pageBitmap: Bitmap) -> Unit,
    onSaveAnnotationsToNotes: (StudyNote) -> Unit,
    onAddPageToRevision: (title: String, content: String, subject: String) -> Unit,
    onStatusMessage: (String) -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current

    var currentPage by remember(doc.id) { mutableIntStateOf(doc.lastPage.toInt().coerceAtLeast(0)) }
    var totalPages by remember(doc.id) { mutableIntStateOf(doc.totalPages.toInt().coerceAtLeast(1)) }
    var renderedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var renderError by remember { mutableStateOf<String?>(null) }
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var annotationInput by remember { mutableStateOf("") }
    var annotationSearch by remember { mutableStateOf("") }

    val pageKey = (currentPage + 1).toString()
    val isBookmarked = pageKey in doc.bookmarkedPages

    LaunchedEffect(doc.uriString, currentPage) {
        renderError = null
        try {
            val uri = Uri.parse(doc.uriString)
            context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    totalPages = renderer.pageCount.coerceAtLeast(1)
                    val safePage = currentPage.coerceIn(0, totalPages - 1)
                    if (safePage != currentPage) currentPage = safePage
                    renderer.openPage(safePage).use { page ->
                        val width = (page.width * 1.8f).toInt().coerceIn(720, 1600)
                        val height = (page.height * 1.8f).toInt().coerceIn(900, 2200)
                        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                        bmp.eraseColor(AndroidColor.WHITE)
                        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        renderedBitmap = bmp
                    }
                }
            } ?: run {
                renderError = "PDF फ़ाइल तक पहुँच नहीं मिल सकी। कृपया इसे पुनः चुनें।"
            }
        } catch (e: Exception) {
            renderError = "PDF पृष्ठ लोड नहीं हो सका (${e.localizedMessage})। कृपया फ़ाइल पुनः जोड़ें।"
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("built_in_pdf_reader"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Reader Top Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "वापस जाएं")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = doc.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "पृष्ठ ${currentPage + 1} / $totalPages • ज़ूम ${(zoomScale * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(
                    onClick = {
                        val updatedBookmarks = if (isBookmarked) {
                            doc.bookmarkedPages - pageKey
                        } else {
                            doc.bookmarkedPages + pageKey
                        }
                        onUpdateDoc(doc.copy(lastPage = currentPage.toLong(), totalPages = totalPages.toLong(), bookmarkedPages = updatedBookmarks))
                        onStatusMessage(if (isBookmarked) "पृष्ठ बुकमार्क हटाया गया।" else "पृष्ठ $pageKey बुकमार्क किया गया!")
                    }
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "पृष्ठ बुकमार्क करें",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }

        // Page Controls + Zoom + AI Actions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        if (currentPage > 0) {
                            currentPage--
                            onUpdateDoc(doc.copy(lastPage = currentPage.toLong(), totalPages = totalPages.toLong()))
                        }
                    },
                    enabled = currentPage > 0
                ) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = null)
                    Text("पिछला")
                }
                Row {
                    IconButton(onClick = { zoomScale = (zoomScale - 0.25f).coerceAtLeast(1f) }) {
                        Icon(Icons.Default.ZoomOut, contentDescription = "ज़ूम आउट")
                    }
                    IconButton(onClick = { zoomScale = (zoomScale + 0.25f).coerceAtMost(2.25f) }) {
                        Icon(Icons.Default.ZoomIn, contentDescription = "ज़ूम इन")
                    }
                }
                Button(
                    onClick = {
                        if (currentPage < totalPages - 1) {
                            currentPage++
                            onUpdateDoc(doc.copy(lastPage = currentPage.toLong(), totalPages = totalPages.toLong()))
                        }
                    },
                    enabled = currentPage < totalPages - 1
                ) {
                    Text("अगला")
                    Icon(Icons.Default.ChevronRight, contentDescription = null)
                }
            }
        }

        // Rendered PDF Page Canvas
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                when {
                    renderError != null -> {
                        Text(
                            text = renderError ?: "",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                    renderedBitmap != null -> {
                        Image(
                            bitmap = renderedBitmap!!.asImageBitmap(),
                            contentDescription = "${doc.title} पृष्ठ ${currentPage + 1}",
                            contentScale = ContentScale.FillWidth,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height((460 * zoomScale).dp)
                        )
                    }
                    else -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(300.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("पृष्ठ रेंडर हो रहा है...")
                        }
                    }
                }
            }
        }

        // AI Summarize Page / Ask AI Question / Add to Spaced Revision
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        val bmp = renderedBitmap
                        if (bmp != null) {
                            onAskAiWithPage(
                                "${doc.title.take(25)} (पृष्ठ ${currentPage + 1})",
                                "संलग्न PDF पृष्ठ (${doc.title}, पृष्ठ ${currentPage + 1}) का सरल हिंदी में मुख्य बिंदुओं सहित सारांश और 2 संभावित परीक्षा प्रश्न बनाएं।",
                                bmp
                            )
                        } else {
                            onStatusMessage("पहले PDF पृष्ठ लोड होने दें।")
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("AI पृष्ठ सारांश")
                }
                OutlinedButton(
                    onClick = {
                        onAddPageToRevision(
                            "${doc.title} — पृष्ठ ${currentPage + 1}",
                            doc.annotations.filter { it.startsWith("पृष्ठ ${currentPage + 1}:") }
                                .joinToString("\n")
                                .ifBlank { "महत्वपूर्ण PDF पृष्ठ ${currentPage + 1} का रिवीजन करें।" },
                            doc.category
                        )
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("रिवीजन में जोड़ें")
                }
            }
        }

        // Bookmarked Pages Jump Chips
        if (doc.bookmarkedPages.isNotEmpty()) {
            item {
                Text("बुकमार्क किए गए पृष्ठ:", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(doc.bookmarkedPages) { pg ->
                        FilterChip(
                            selected = pg == pageKey,
                            onClick = {
                                val target = (pg.toIntOrNull() ?: 1) - 1
                                currentPage = target.coerceIn(0, totalPages - 1)
                            },
                            label = { Text("पृष्ठ $pg") }
                        )
                    }
                }
            }
        }

        // Highlights & Personal Annotations for this PDF
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "पृष्ठ हाइलाइट व व्यक्तिगत एनोटेशन (${doc.annotations.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = annotationInput,
                            onValueChange = { annotationInput = it },
                            placeholder = { Text("पृष्ठ ${currentPage + 1} का मुख्य बिंदु या हाइलाइट लिखें...") },
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (annotationInput.isNotBlank()) {
                                    val entry = "पृष्ठ ${currentPage + 1}: ${annotationInput.trim()}"
                                    onUpdateDoc(doc.copy(annotations = doc.annotations + entry))
                                    annotationInput = ""
                                    onStatusMessage("एनोटेशन सेव किया गया!")
                                }
                            }
                        ) {
                            Text("जोड़ें")
                        }
                    }

                    if (doc.annotations.isNotEmpty()) {
                        OutlinedTextField(
                            value = annotationSearch,
                            onValueChange = { annotationSearch = it },
                            placeholder = { Text("एनोटेशन के भीतर खोजें...") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        val visibleNotes = doc.annotations.filter {
                            annotationSearch.isBlank() || it.contains(annotationSearch, ignoreCase = true)
                        }
                        visibleNotes.forEach { noteLine ->
                            Text("• $noteLine", style = MaterialTheme.typography.bodySmall)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    onSaveAnnotationsToNotes(
                                        StudyNote(
                                            title = "PDF नोट्स: ${doc.title}",
                                            content = doc.annotations.joinToString("\n\n"),
                                            folder = if (doc.category in EducationalCatalog.noteFolders) doc.category else "भूगोल (Geography)",
                                            topic = "PDF हाइलाइट्स",
                                            bookmarked = true
                                        )
                                    )
                                    onStatusMessage("PDF एनोटेशन नोटपैड में सेव हुए!")
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.NoteAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("नोटपैड में भेजें")
                            }
                            OutlinedButton(
                                onClick = {
                                    PdfNoteExporter.exportAndShareNotePdf(
                                        context,
                                        StudyNote(
                                            title = "रिवीजन नोट्स: ${doc.title}",
                                            content = doc.annotations.joinToString("\n\n"),
                                            folder = doc.category,
                                            topic = "PDF हाइलाइट्स"
                                        )
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("PDF निर्यात")
                            }
                        }
                    }
                }
            }
        }
    }
}
