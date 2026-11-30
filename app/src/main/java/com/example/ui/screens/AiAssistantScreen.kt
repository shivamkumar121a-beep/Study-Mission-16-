package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color as AndroidColor
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.AiFlashcard
import com.example.data.AiTeachingMode
import com.example.data.StudyNote
import com.example.data.TestAttempt
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InfoBadge
import com.example.ui.theme.GoldBright
import com.example.ui.theme.NavyDeep
import com.example.viewmodel.AiAssistantUiState
import java.util.Locale

@Composable
fun AiAssistantScreen(
    uiState: AiAssistantUiState,
    savedNotes: List<StudyNote>,
    testAttempts: List<TestAttempt>,
    onAskPrompt: (String) -> Unit,
    onSelectTeachingMode: (AiTeachingMode) -> Unit,
    onToggle11PointStructure: (Boolean) -> Unit,
    onToggleSlowSpeech: (Boolean) -> Unit,
    onAttachContext: (label: String, textContext: String?, bitmap: Bitmap?) -> Unit,
    onClearAttachment: () -> Unit,
    onGenerateFlashcards: (String) -> Unit,
    onSaveAiAnswerToNotes: (StudyNote) -> Unit,
    onAddToRevision: (title: String, content: String, subject: String) -> Unit,
    onStatusMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = AI शिक्षक व वॉइस, 1 = फ्लैशकार्ड
    var promptText by remember { mutableStateOf("") }
    var showPickSavedNoteDialog by remember { mutableStateOf(false) }

    // Android Hindi TextToSpeech (Personal AI Voice Teacher)
    var ttsReady by remember { mutableStateOf(false) }
    var isSpeaking by remember { mutableStateOf(false) }
    var lastSpokenText by remember { mutableStateOf("") }

    val tts = remember(context) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val hiLocale = Locale.forLanguageTag("hi-IN")
                val res = engine?.setLanguage(hiLocale)
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    engine?.language = Locale.getDefault()
                }
                ttsReady = true
            }
        }
        engine
    }

    DisposableEffect(tts) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    fun speakHindiText(raw: String) {
        if (!ttsReady) {
            onStatusMessage("वॉइस शिक्षक तैयार हो रहा है, कृपया 1 सेकंड बाद पुनः टैप करें।")
            return
        }
        val clean = raw.replace("*", "").replace("#", "").take(3600)
        if (clean.isBlank()) return
        lastSpokenText = clean
        tts.setSpeechRate(if (uiState.slowSpeechMode) 0.75f else 1.0f)
        tts.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "sm16_tts_${System.currentTimeMillis()}")
        isSpeaking = true
    }

    fun stopSpeaking() {
        tts.stop()
        isSpeaking = false
    }

    // Hindi Speech-to-Text Launcher
    val voiceInputLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spoken = matches?.firstOrNull().orEmpty().trim()
            if (spoken.isNotBlank()) {
                promptText = if (promptText.isBlank()) spoken else "$promptText $spoken"
                onStatusMessage("आवाज़ दर्ज हुई: \"${spoken.take(50)}\"")
            }
        }
    }

    fun launchHindiVoiceRecognition() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "हिंदी में अपना अध्ययन प्रश्न बोलें...")
        }
        try {
            voiceInputLauncher.launch(intent)
        } catch (_: ActivityNotFoundException) {
            onStatusMessage("इस डिवाइस पर हिंदी वॉइस रिकग्निशन सेवा उपलब्ध नहीं है। कृपया टाइप कर प्रश्न पूछें।")
        }
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchHindiVoiceRecognition()
        } else {
            onStatusMessage("वॉइस प्रश्न पूछने हेतु माइक्रोफ़ोन अनुमति आवश्यक है।")
        }
    }

    // SAF PDF / Text Document Picker (zero storage permission!)
    val docPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val mime = context.contentResolver.getType(uri).orEmpty()
                if (mime.contains("pdf")) {
                    context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                        PdfRenderer(pfd).use { renderer ->
                            if (renderer.pageCount > 0) {
                                renderer.openPage(0).use { page ->
                                    val bmp = Bitmap.createBitmap(
                                        (page.width * 1.5f).toInt().coerceIn(600, 1400),
                                        (page.height * 1.5f).toInt().coerceIn(800, 1800),
                                        Bitmap.Config.ARGB_8888
                                    )
                                    bmp.eraseColor(AndroidColor.WHITE)
                                    page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                                    onAttachContext(
                                        "PDF संलग्न (${renderer.pageCount} पृष्ठ, पृष्ठ 1 विश्लेषण हेतु)",
                                        null,
                                        bmp
                                    )
                                }
                            }
                        }
                    }
                } else {
                    val text = context.contentResolver.openInputStream(uri)
                        ?.bufferedReader()
                        ?.use { it.readText() }
                        .orEmpty()
                    if (text.isNotBlank()) {
                        onAttachContext("दस्तावेज़ संलग्न", text.take(12000), null)
                    } else {
                        onStatusMessage("दस्तावेज़ से पाठ नहीं पढ़ा जा सका।")
                    }
                }
            } catch (e: Exception) {
                onStatusMessage("फ़ाइल पढ़ने में त्रुटि: ${e.localizedMessage}")
            }
        }
    }

    // Photo Picker for Image/Screenshot Q&A
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val bmp = context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
                if (bmp != null) {
                    val maxDim = 1280
                    val scaled = if (bmp.width > maxDim || bmp.height > maxDim) {
                        val ratio = minOf(maxDim.toFloat() / bmp.width, maxDim.toFloat() / bmp.height)
                        Bitmap.createScaledBitmap(bmp, (bmp.width * ratio).toInt(), (bmp.height * ratio).toInt(), true)
                    } else bmp
                    onAttachContext("चित्र / नोट फोटो संलग्न", null, scaled)
                }
            } catch (e: Exception) {
                onStatusMessage("चित्र लोड नहीं हो सका।")
            }
        }
    }

    val quickPrompts = remember(testAttempts) {
        val weakSummary = testAttempts.flatMap { it.weakTopics }.distinct().take(4).joinToString(", ")
        listOf(
            "विशेषज्ञ सोच" to "भारतीय मानसून की विफलता और शहरी बाढ़ के बीच भौगोलिक व जलवायु संबंधी कारण-प्रभाव का 'विशेषज्ञ की तरह सोचें' विश्लेषण दें।",
            "भूगोल तुलना" to "डेविस और पेंक के अपरदन चक्र के बीच तुलनात्मक अंतर सरल हिंदी में तालिका व बुलेट पॉइंट्स में समझाएं।",
            "NET/JRF अभ्यास" to "UGC NET/JRF भूगोल (भौगोलिक चिंतन और शोध प्रविधि) के 5 संभावित अभ्यास प्रश्न उत्तर व हिंदी व्याख्या सहित बनाएं।",
            "माइंड मैप" to "प्लेट विवर्तनिकी सिद्धांत (Plate Tectonics) का सरल हिंदी माइंड मैप और परीक्षा-उपयोगी सारांश बनाएं।",
            "मौखिक टेस्ट" to "मुझसे भारत की नदियों और हिमालय अपवाह तंत्र पर 1-1 करके मौखिक (Oral) अभ्यास प्रश्न पूछें।",
            "टेस्ट विश्लेषण" to if (weakSummary.isNotBlank()) {
                "मेरे पिछले टेस्ट में कमज़ोर विषय ये रहे: $weakSummary। इनके लिए सटीक रिवीजन नोट्स और अभ्यास रणनीति दें।"
            } else {
                "प्रतियोगी परीक्षा में नकारात्मक अंकन से बचने और MCQ सटीकता 85%+ करने की रणनीति हिंदी में बताएं।"
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("ai_assistant_screen")
    ) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("सुपर हिंदी AI शिक्षक", fontWeight = FontWeight.SemiBold) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("AI फ्लैशकार्ड", fontWeight = FontWeight.SemiBold) }
            )
        }

        if (selectedTab == 0) {
            val listState = rememberLazyListState()
            LaunchedEffect(uiState.messages.size, uiState.streamingText) {
                val total = uiState.messages.size + if (uiState.isStreaming) 1 else 0
                if (total > 0) listState.animateScrollToItem(total - 1)
            }

            // 9 Teaching Modes Selector (including Think Like an Expert)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(AiTeachingMode.entries) { mode ->
                    FilterChip(
                        selected = uiState.selectedMode == mode,
                        onClick = { onSelectTeachingMode(mode) },
                        label = { Text(mode.labelHindi) },
                        modifier = Modifier.testTag("ai_mode_${mode.name.lowercase()}")
                    )
                }
            }

            // 11-Point Structured Format + Voice Controls Bar
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = uiState.use11PointStructure,
                        onClick = { onToggle11PointStructure(!uiState.use11PointStructure) },
                        label = { Text("11-बिंदु संरचित उत्तर") },
                        modifier = Modifier.testTag("ai_11point_toggle")
                    )
                }
                item {
                    FilterChip(
                        selected = uiState.slowSpeechMode,
                        onClick = { onToggleSlowSpeech(!uiState.slowSpeechMode) },
                        label = { Text(if (uiState.slowSpeechMode) "धीमी आवाज़ (0.75x)" else "सामान्य आवाज़ (1x)") },
                        modifier = Modifier.testTag("ai_speech_speed_toggle")
                    )
                }
                if (isSpeaking) {
                    item {
                        AssistChip(
                            onClick = { stopSpeaking() },
                            label = { Text("आवाज़ रोकें") },
                            leadingIcon = { Icon(Icons.Default.StopCircle, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        )
                    }
                } else {
                    val lastAiText = uiState.messages.lastOrNull { !it.isUser }?.text.orEmpty()
                    if (lastAiText.isNotBlank()) {
                        item {
                            AssistChip(
                                onClick = { speakHindiText(lastSpokenText.ifBlank { lastAiText }) },
                                label = { Text("दोहराएं / सुनें") },
                                leadingIcon = { Icon(Icons.Default.Repeat, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            )
                        }
                    }
                }
            }

            // Quick Prompt Chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(quickPrompts) { (label, fullPrompt) ->
                    AssistChip(
                        onClick = { onAskPrompt(fullPrompt) },
                        label = { Text(label) },
                        leadingIcon = {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    )
                }
            }

            // Transparent Error / Offline Fallback Banner
            if (uiState.errorMessage != null) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = uiState.errorMessage,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            // Messages Stream
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(uiState.messages, key = { it.id }) { msg ->
                    ChatBubbleItem(
                        isUser = msg.isUser,
                        text = msg.text,
                        attachmentLabel = msg.attachmentLabel,
                        modeLabel = msg.modeLabel.orEmpty(),
                        onSpeak = if (!msg.isUser) {
                            { speakHindiText(msg.text) }
                        } else null,
                        onSaveAsNote = if (!msg.isUser && msg.id != "welcome_ai") {
                            {
                                onSaveAiAnswerToNotes(
                                    StudyNote(
                                        title = "AI नोट्स: ${msg.text.lineSequence().firstOrNull()?.take(70) ?: "अध्ययन उत्तर"}",
                                        content = msg.text,
                                        folder = "सामान्य अध्ययन",
                                        topic = msg.modeLabel.orEmpty().ifBlank { "AI शिक्षक" },
                                        bookmarked = true
                                    )
                                )
                                onStatusMessage("AI उत्तर आपके नोटपैड में सेव किया गया!")
                            }
                        } else null,
                        onAddToRevision = if (!msg.isUser && msg.id != "welcome_ai") {
                            {
                                onAddToRevision(
                                    msg.text.lineSequence().firstOrNull()?.take(65) ?: "AI रिवीजन बिंदु",
                                    msg.text.take(600),
                                    msg.modeLabel.orEmpty().ifBlank { "सामान्य अध्ययन" }
                                )
                            }
                        } else null
                    )
                }

                if (uiState.isStreaming) {
                    item {
                        ChatBubbleItem(
                            isUser = false,
                            text = uiState.streamingText.ifBlank { "विशेषज्ञ विश्लेषण एवं हिंदी उत्तर तैयार हो रहा है..." },
                            attachmentLabel = null,
                            modeLabel = uiState.selectedMode.labelHindi,
                            onSpeak = null,
                            onSaveAsNote = null,
                            onAddToRevision = null,
                            isLoading = uiState.streamingText.isBlank()
                        )
                    }
                }
            }

            // Attachment Preview Strip
            if (uiState.attachmentLabel != null) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "संलग्न: ${uiState.attachmentLabel}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        IconButton(onClick = onClearAttachment, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "संलग्नक हटाएं", modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            // Attachment Actions + Hindi Voice + Input Bar
            Surface(
                tonalElevation = 3.dp,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(
                            onClick = { docPickerLauncher.launch(arrayOf("application/pdf", "text/plain")) },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Icon(Icons.Default.AttachFile, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("PDF/फ़ाइल", style = MaterialTheme.typography.labelSmall)
                        }
                        TextButton(
                            onClick = {
                                imagePickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("चित्र/नोट्स", style = MaterialTheme.typography.labelSmall)
                        }
                        TextButton(
                            onClick = { showPickSavedNoteDialog = true },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("मेरे नोट्स", style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    launchHindiVoiceRecognition()
                                } else {
                                    audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("ai_voice_input_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = "हिंदी में बोलकर प्रश्न पूछें",
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        }
                        OutlinedTextField(
                            value = promptText,
                            onValueChange = { promptText = it },
                            placeholder = { Text("हिंदी में प्रश्न लिखें या बोलें...") },
                            maxLines = 3,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ai_prompt_input")
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        IconButton(
                            onClick = {
                                if (promptText.isNotBlank() && !uiState.isStreaming) {
                                    onAskPrompt(promptText)
                                    promptText = ""
                                }
                            },
                            enabled = promptText.isNotBlank() && !uiState.isStreaming,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("ai_send_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "प्रश्न भेजें",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        } else {
            // AI Flashcards Tab
            AiFlashcardsTab(
                flashcards = uiState.flashcards,
                isGenerating = uiState.isGeneratingFlashcards,
                errorMessage = uiState.errorMessage,
                onGenerate = onGenerateFlashcards
            )
        }
    }

    if (showPickSavedNoteDialog) {
        AlertDialog(
            onDismissRequest = { showPickSavedNoteDialog = false },
            title = { Text("प्रश्न पूछने हेतु सेव नोट चुनें") },
            text = {
                if (savedNotes.isEmpty()) {
                    Text("अभी कोई नोट सेव नहीं है। पहले नोटपैड में नोट बनाएं।")
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(savedNotes.take(10), key = { it.id.ifBlank { it.title } }) { note ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onAttachContext(
                                            "नोट: ${note.title.take(35)}",
                                            "शीर्षक: ${note.title}\nफ़ोल्डर: ${note.folder}\nविषय: ${note.topic}\nसामग्री:\n${note.content}",
                                            null
                                        )
                                        showPickSavedNoteDialog = false
                                    }
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(note.title, style = MaterialTheme.typography.titleSmall)
                                    Text(note.folder, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPickSavedNoteDialog = false }) { Text("बंद करें") }
            }
        )
    }
}

@Composable
private fun ChatBubbleItem(
    isUser: Boolean,
    text: String,
    attachmentLabel: String?,
    modeLabel: String,
    onSpeak: (() -> Unit)?,
    onSaveAsNote: (() -> Unit)?,
    onAddToRevision: (() -> Unit)?,
    isLoading: Boolean = false
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isUser) 18.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 18.dp
            ),
            color = if (isUser) NavyDeep else MaterialTheme.colorScheme.surface,
            border = if (isUser) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(0.94f)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                if (modeLabel.isNotBlank() && !isUser) {
                    InfoBadge(
                        label = modeLabel,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }
                if (!attachmentLabel.isNullOrBlank()) {
                    Text(
                        text = "📎 $attachmentLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isUser) GoldBright else MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }
                if (isLoading) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = text, style = MaterialTheme.typography.bodyMedium)
                    }
                } else {
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isUser) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                }
                if (onSpeak != null || onSaveAsNote != null || onAddToRevision != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (onSpeak != null) {
                            TextButton(
                                onClick = onSpeak,
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "उत्तर सुनें", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("सुनें", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        if (onSaveAsNote != null) {
                            TextButton(
                                onClick = onSaveAsNote,
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Icon(Icons.Default.NoteAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("नोट सेव", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        if (onAddToRevision != null) {
                            TextButton(
                                onClick = onAddToRevision,
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("+ रिवीजन", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AiFlashcardsTab(
    flashcards: List<AiFlashcard>,
    isGenerating: Boolean,
    errorMessage: String?,
    onGenerate: (String) -> Unit
) {
    var topicInput by remember { mutableStateOf("भू-आकृति विज्ञान एवं प्लेट विवर्तनिकी") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedTextField(
                value = topicInput,
                onValueChange = { topicInput = it },
                label = { Text("फ्लैशकार्ड का विषय लिखें (हिंदी / अंग्रेज़ी)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { onGenerate(topicInput) },
                enabled = !isGenerating && topicInput.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("generate_flashcards_button")
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("फ्लैशकार्ड बन रहे हैं...")
                } else {
                    Icon(Icons.Default.Style, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("AI रिवीजन फ्लैशकार्ड बनाएं")
                }
            }
            if (!errorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(errorMessage, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        }

        if (flashcards.isEmpty() && !isGenerating) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.Style,
                    title = "त्वरित रिवीजन फ्लैशकार्ड",
                    description = "किसी भी भूगोल, UPSC या NET/JRF विषय का नाम लिखें और कार्ड पर टैप करके उत्तर देखें।"
                )
            }
        } else {
            items(flashcards.size) { index ->
                val card = flashcards[index]
                var flipped by remember(card.front) { mutableStateOf(false) }
                Card(
                    onClick = { flipped = !flipped },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (flipped) NavyDeep else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = if (flipped) "उत्तर • ${card.topic}" else "प्रश्न ${index + 1} • ${card.topic} (उत्तर हेतु टैप करें)",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (flipped) GoldBright else MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (flipped) card.back else card.front,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (flipped) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}
