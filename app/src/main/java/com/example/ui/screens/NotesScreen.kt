package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.EducationalCatalog
import com.example.data.PdfNoteExporter
import com.example.data.StudyNote
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InfoBadge
import com.example.ui.theme.StudySuccess
import kotlinx.coroutines.delay

@Composable
fun NotesScreen(
    notes: List<StudyNote>,
    todayDateKey: String,
    onSaveNote: (StudyNote, (String) -> Unit) -> Unit,
    onDeleteNote: (String) -> Unit,
    onStatusMessage: (String) -> Unit,
    onSendNoteToAi: (StudyNote) -> Unit
) {
    var editingNote by remember { mutableStateOf<StudyNote?>(null) }

    if (editingNote != null) {
        NoteEditorView(
            initialNote = editingNote!!,
            todayDateKey = todayDateKey,
            onBack = { editingNote = null },
            onSaveNote = onSaveNote,
            onDeleteNote = { id ->
                if (id.isNotBlank()) onDeleteNote(id)
                editingNote = null
            },
            onStatusMessage = onStatusMessage,
            onSendNoteToAi = onSendNoteToAi
        )
        return
    }

    var searchQuery by remember { mutableStateOf("") }
    var selectedFolder by remember { mutableStateOf("सभी फ़ोल्डर") }
    var filterMode by remember { mutableStateOf("ALL") } // ALL, BOOKMARKS, DIARY

    val folders = remember { listOf("सभी फ़ोल्डर") + EducationalCatalog.noteFolders }
    val filteredNotes = remember(notes, searchQuery, selectedFolder, filterMode) {
        notes.filter { n ->
            val matchFolder = selectedFolder == "सभी फ़ोल्डर" || n.folder == selectedFolder
            val matchMode = when (filterMode) {
                "BOOKMARKS" -> n.bookmarked
                "DIARY" -> n.diaryEntry || n.folder == "दैनिक डायरी"
                else -> true
            }
            val q = searchQuery.trim()
            val matchQuery = q.isBlank() ||
                n.title.contains(q, ignoreCase = true) ||
                n.content.contains(q, ignoreCase = true) ||
                n.topic.contains(q, ignoreCase = true) ||
                n.folder.contains(q, ignoreCase = true)
            matchFolder && matchMode && matchQuery
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("notes_screen")
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("नोट्स, विषय या डायरी खोजें...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("notes_search_input")
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = filterMode == "ALL",
                        onClick = { filterMode = "ALL" },
                        label = { Text("सभी (${notes.size})") }
                    )
                    FilterChip(
                        selected = filterMode == "BOOKMARKS",
                        onClick = { filterMode = "BOOKMARKS" },
                        label = { Text("रिवीजन बुकमार्क") }
                    )
                    FilterChip(
                        selected = filterMode == "DIARY",
                        onClick = { filterMode = "DIARY" },
                        label = { Text("दैनिक डायरी") }
                    )
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(folders) { folder ->
                        FilterChip(
                            selected = selectedFolder == folder,
                            onClick = { selectedFolder = folder },
                            label = { Text(folder) }
                        )
                    }
                }
            }

            if (filteredNotes.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.EditNote,
                        title = "अभी कोई नोट्स नहीं हैं",
                        description = "नीचे '+' बटन दबाकर नया हिंदी नोट या दैनिक अध्ययन डायरी लिखें। सभी नोट्स स्वतः क्लाउड व ऑफ़लाइन कैश में सुरक्षित रहते हैं।"
                    )
                }
            } else {
                items(filteredNotes, key = { it.id.ifBlank { "${it.title}_${it.dateKey}" } }) { note ->
                    Card(
                        onClick = { editingNote = note },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("note_card_${note.id}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    InfoBadge(
                                        label = note.folder,
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    if (note.diaryEntry) {
                                        InfoBadge(
                                            label = "डायरी",
                                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                                        )
                                    }
                                }
                                if (note.bookmarked) {
                                    Icon(
                                        imageVector = Icons.Default.Bookmark,
                                        contentDescription = "रिवीजन बुकमार्क",
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = note.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = note.content.ifBlank { "(विवरण जोड़ें)" },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${note.dateKey} • ${note.importantPoints.size} मुख्य बिंदु • ${note.imageUris.size} चित्र",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                editingNote = StudyNote(
                    folder = if (selectedFolder == "सभी फ़ोल्डर") "भूगोल (Geography)" else selectedFolder,
                    diaryEntry = filterMode == "DIARY",
                    dateKey = todayDateKey
                )
            },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .testTag("add_note_fab")
        ) {
            Icon(Icons.Default.Add, contentDescription = "नया नोट लिखें")
        }
    }
}

@Composable
private fun NoteEditorView(
    initialNote: StudyNote,
    todayDateKey: String,
    onBack: () -> Unit,
    onSaveNote: (StudyNote, (String) -> Unit) -> Unit,
    onDeleteNote: (String) -> Unit,
    onStatusMessage: (String) -> Unit,
    onSendNoteToAi: (StudyNote) -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current

    var noteId by remember(initialNote.id) { mutableStateOf(initialNote.id) }
    var title by remember(initialNote.id) { mutableStateOf(initialNote.title) }
    var content by remember(initialNote.id) { mutableStateOf(initialNote.content) }
    var folder by remember(initialNote.id) { mutableStateOf(initialNote.folder.ifBlank { "भूगोल (Geography)" }) }
    var topic by remember(initialNote.id) { mutableStateOf(initialNote.topic) }
    var importantPoints by remember(initialNote.id) { mutableStateOf(initialNote.importantPoints) }
    var newPointText by remember { mutableStateOf("") }
    var imageUris by remember(initialNote.id) { mutableStateOf(initialNote.imageUris) }
    var bookmarked by remember(initialNote.id) { mutableStateOf(initialNote.bookmarked) }
    var diaryEntry by remember(initialNote.id) { mutableStateOf(initialNote.diaryEntry) }
    var autoSaveLabel by remember { mutableStateOf("ऑटो-सेव सक्रिय") }

    // Zero-permission Android Photo Picker (Google Play Policy Compliant)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null && imageUris.size < 10) {
            imageUris = imageUris + uri.toString()
        }
    }

    // SAF PDF Attachment Picker
    val pdfAttachLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null && importantPoints.size < 20) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: Exception) { }
            importantPoints = importantPoints + "संलग्न PDF: ${uri.lastPathSegment ?: uri}"
            onStatusMessage("PDF संदर्भ इस नोट के मुख्य बिंदुओं में जोड़ा गया!")
        }
    }

    // Hindi Voice-to-Text Dictation
    val voiceDictationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty().trim()
            if (spoken.isNotBlank()) {
                content = if (content.isBlank()) spoken else "$content\n$spoken"
                onStatusMessage("हिंदी वॉइस नोट जोड़ा गया!")
            }
        }
    }

    fun startHindiDictation() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "हिंदी नोट्स बोलें...")
        }
        try {
            voiceDictationLauncher.launch(intent)
        } catch (_: ActivityNotFoundException) {
            onStatusMessage("इस डिवाइस पर वॉइस टाइपिंग सेवा उपलब्ध नहीं है।")
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startHindiDictation()
        else onStatusMessage("वॉइस नोट्स लिखने हेतु माइक्रोफ़ोन अनुमति आवश्यक है।")
    }

    fun buildCurrentNote(): StudyNote = StudyNote(
        id = noteId,
        title = title.trim().ifBlank { "अध्ययन नोट ($todayDateKey)" },
        content = content,
        folder = folder,
        topic = topic,
        importantPoints = importantPoints,
        imageUris = imageUris,
        bookmarked = bookmarked,
        diaryEntry = diaryEntry,
        dateKey = initialNote.dateKey.ifBlank { todayDateKey }
    )

    // Automatic debounced saving (1.5 seconds after typing stops)
    LaunchedEffect(title, content, folder, topic, importantPoints, imageUris, bookmarked, diaryEntry) {
        if (title.isBlank() && content.isBlank()) return@LaunchedEffect
        autoSaveLabel = "सेव हो रहा है..."
        delay(1500L)
        onSaveNote(buildCurrentNote()) { savedId ->
            if (noteId.isBlank()) noteId = savedId
            autoSaveLabel = "क्लाउड व ऑफ़लाइन में सेव ✓"
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("note_editor_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("note_editor_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "वापस जाएं")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (noteId.isBlank()) "नया नोट" else "नोट संपादित करें",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = autoSaveLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = StudySuccess
                    )
                }
                IconButton(onClick = { bookmarked = !bookmarked }) {
                    Icon(
                        imageVector = if (bookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "रिवीजन बुकमार्क",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
                IconButton(
                    onClick = {
                        val res = PdfNoteExporter.exportAndShareNotePdf(context, buildCurrentNote())
                        res.onSuccess {
                            onStatusMessage("PDF तैयार हो गई है। साझा या सेव करें।")
                        }.onFailure {
                            onStatusMessage("PDF निर्यात में त्रुटि: ${it.localizedMessage}")
                        }
                    },
                    modifier = Modifier.testTag("export_note_pdf_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.PictureAsPdf,
                        contentDescription = "PDF में निर्यात करें",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                if (noteId.isNotBlank()) {
                    IconButton(onClick = { onDeleteNote(noteId) }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "नोट हटाएं",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }

        // Folder Selector
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(EducationalCatalog.noteFolders) { f ->
                    FilterChip(
                        selected = folder == f,
                        onClick = { folder = f },
                        label = { Text(f) }
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("शीर्षक (Title)") },
                placeholder = { Text("उदा. डेविस का भौगोलिक अपरदन चक्र") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("note_title_input")
            )
        }

        item {
            OutlinedTextField(
                value = topic,
                onValueChange = { topic = it },
                label = { Text("उप-विषय / अध्याय (Topic)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("दैनिक अध्ययन डायरी के रूप में चिह्नित करें", style = MaterialTheme.typography.bodyMedium)
                Switch(checked = diaryEntry, onCheckedChange = { diaryEntry = it })
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("विस्तृत हिंदी नोट्स", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) startHindiDictation()
                            else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("note_voice_dictate_button")
                    ) {
                        Icon(Icons.Default.Mic, contentDescription = "बोलकर लिखें", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("वॉइस नोट", style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(
                        onClick = { pdfAttachLauncher.launch(arrayOf("application/pdf")) },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("note_attach_pdf_button")
                    ) {
                        Icon(Icons.Default.AttachFile, contentDescription = "PDF जोड़ें", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("PDF जोड़ें", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("विस्तृत हिंदी नोट्स लिखें") },
                placeholder = { Text("यहाँ अपने अध्ययन नोट्स, मानचित्र तथ्य या दैनिक डायरी लिखें...") },
                minLines = 7,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("note_content_input")
            )
        }

        // Important Points Section
        item {
            Text(
                text = "महत्वपूर्ण रिवीजन बिंदु (${importantPoints.size})",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = newPointText,
                    onValueChange = { newPointText = it },
                    placeholder = { Text("मुख्य बिंदु जोड़ें...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        if (newPointText.isNotBlank() && importantPoints.size < 20) {
                            importantPoints = importantPoints + newPointText.trim()
                            newPointText = ""
                        }
                    }
                ) {
                    Text("जोड़ें")
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            importantPoints.forEachIndexed { idx, pt ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "• $pt",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = {
                        importantPoints = importantPoints.filterIndexed { i, _ -> i != idx }
                    }) {
                        Icon(Icons.Default.Delete, contentDescription = "बिंदु हटाएं", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Screenshots / Images via Android Photo Picker
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "संलग्न चित्र / स्क्रीनशॉट (${imageUris.size}/10)",
                    style = MaterialTheme.typography.titleSmall
                )
                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.testTag("pick_note_image_button")
                ) {
                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("चित्र जोड़ें")
                }
            }
            if (imageUris.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(imageUris) { uriStr ->
                        AsyncImage(
                            model = uriStr,
                            contentDescription = "नोट चित्र",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(110.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    }
                }
            }
        }

        // Manual Save + Ask AI from Note
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        onSaveNote(buildCurrentNote()) { savedId ->
                            if (noteId.isBlank()) noteId = savedId
                            autoSaveLabel = "क्लाउड में सुरक्षित ✓"
                            onStatusMessage("नोट सफलतापूर्वक सेव हुआ!")
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("save_note_button")
                ) {
                    Text("सेव करें")
                }
                OutlinedButton(
                    onClick = { onSendNoteToAi(buildCurrentNote()) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("AI से पूछें")
                }
            }
        }
    }
}
