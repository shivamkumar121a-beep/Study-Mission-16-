package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AiUniverseCatalog
import com.example.data.AnswerEvaluationResult
import com.example.data.EvaluatedAnswerRecord
import com.example.data.MainsPracticeQuestion
import com.example.data.StudyNote
import com.example.ui.components.InfoBadge
import com.example.ui.theme.CosmicIndigo
import com.example.ui.theme.CosmicViolet
import com.example.ui.theme.GoldBright
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.StudySuccess

private data class AnswerDraftSlot(
    val id: Int,
    val title: String,
    val question: String,
    val answer: String,
    val hint: String = ""
)

@Composable
fun AnswerEvaluationScreen(
    isEvaluating: Boolean,
    evaluationResult: AnswerEvaluationResult?,
    evaluatedHistory: List<EvaluatedAnswerRecord>,
    isGeneratingQuestion: Boolean,
    generatedQuestions: List<MainsPracticeQuestion>,
    errorMessage: String?,
    onEvaluate: (examType: String, question: String, answer: String, wordLimit: Int, bitmap: Bitmap?) -> Unit,
    onGenerateAiQuestion: (examType: String, topic: String, wordLimit: Int, onReady: (MainsPracticeQuestion) -> Unit) -> Unit,
    onSaveFeedbackToNotes: (StudyNote) -> Unit,
    onStatusMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val examTypes = listOf("UPSC GS Mains", "UPSC भूगोल वैकल्पिक", "MA भूगोल", "UPSC निबंध", "UPPCS Mains")
    val wordLimits = listOf(150, 250, 500)

    // 0 = उत्तर लेखन (Multiple Answers), 1 = PYQ व AI प्रश्न बैंक, 2 = जाँचे गए उत्तर इतिहास
    var activeTab by remember { mutableIntStateOf(0) }
    var selectedExam by remember { mutableStateOf(examTypes.first()) }
    var selectedWordLimit by remember { mutableIntStateOf(250) }
    var aiTopicInput by remember { mutableStateOf("") }

    // Multi-Answer Draft Queue so the student can write & check MULTIPLE answers seamlessly
    val answerSlots = remember {
        mutableStateListOf(
            AnswerDraftSlot(
                id = 1,
                title = "उत्तर #1",
                question = AiUniverseCatalog.mainsPyqQuestions.first().questionHindi,
                answer = "",
                hint = AiUniverseCatalog.mainsPyqQuestions.first().keyDemandHints
            )
        )
    }
    var activeSlotIndex by remember { mutableIntStateOf(0) }
    val currentSlot = answerSlots.getOrElse(activeSlotIndex) { answerSlots.first() }
    var sheetBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val wordCount = remember(currentSlot.answer) {
        currentSlot.answer.trim().split(Regex("\\s+")).count { it.isNotBlank() }
    }

    fun updateCurrentSlot(question: String = currentSlot.question, answer: String = currentSlot.answer, hint: String = currentSlot.hint) {
        if (activeSlotIndex in answerSlots.indices) {
            answerSlots[activeSlotIndex] = currentSlot.copy(question = question, answer = answer, hint = hint)
        }
    }

    fun openQuestionInNewOrActiveSlot(q: MainsPracticeQuestion) {
        selectedExam = q.examType
        selectedWordLimit = q.wordLimit
        if (currentSlot.answer.isNotBlank()) {
            val nextNum = answerSlots.size + 1
            answerSlots.add(
                AnswerDraftSlot(
                    id = nextNum,
                    title = "उत्तर #$nextNum",
                    question = q.questionHindi,
                    answer = "",
                    hint = q.keyDemandHints
                )
            )
            activeSlotIndex = answerSlots.lastIndex
        } else {
            updateCurrentSlot(question = q.questionHindi, hint = q.keyDemandHints)
        }
        activeTab = 0
    }

    val sheetPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val bmp = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
                if (bmp != null) {
                    val maxDim = 1400
                    val scaled = if (bmp.width > maxDim || bmp.height > maxDim) {
                        val ratio = minOf(maxDim.toFloat() / bmp.width, maxDim.toFloat() / bmp.height)
                        Bitmap.createScaledBitmap(bmp, (bmp.width * ratio).toInt(), (bmp.height * ratio).toInt(), true)
                    } else bmp
                    sheetBitmap = scaled
                    onStatusMessage("हस्तलिखित उत्तर पुस्तिका चित्र संलग्न किया गया!")
                }
            } catch (_: Exception) {
                onStatusMessage("चित्र लोड नहीं हो सका।")
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("answer_evaluation_screen")
    ) {
        TabRow(selectedTabIndex = activeTab) {
            Tab(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                text = { Text("बहु-उत्तर लेखन (${answerSlots.size})", maxLines = 1, overflow = TextOverflow.Ellipsis) }
            )
            Tab(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                text = { Text("PYQ + AI प्रश्न", maxLines = 1, overflow = TextOverflow.Ellipsis) }
            )
            Tab(
                selected = activeTab == 2,
                onClick = { activeTab = 2 },
                text = { Text("इतिहास (${evaluatedHistory.size})", maxLines = 1, overflow = TextOverflow.Ellipsis) }
            )
        }

        when (activeTab) {
            0 -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Premium Gradient Header
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(Brush.linearGradient(listOf(CosmicIndigo, CosmicViolet)))
                            .padding(16.dp)
                    ) {
                        Column {
                            Text(
                                text = "AI Answer Writing Checker (बहु-उत्तर अभ्यास)",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "एक ही सत्र में कई प्रश्न-उत्तर लिखें, AI से नए प्रश्न बनवाएं या PYQ चुनें और हर उत्तर का सटीक हिंदी मूल्यांकन पाएं।",
                                style = MaterialTheme.typography.bodySmall,
                                color = GoldBright
                            )
                        }
                    }
                }

                // Multi-Answer Slot Switcher + Add New Answer Sheet Button
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "आपके उत्तर स्लॉट (${answerSlots.size}):",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedButton(
                            onClick = {
                                val nextNum = answerSlots.size + 1
                                val nextPyq = AiUniverseCatalog.mainsPyqQuestions[answerSlots.size % AiUniverseCatalog.mainsPyqQuestions.size]
                                answerSlots.add(
                                    AnswerDraftSlot(
                                        id = nextNum,
                                        title = "उत्तर #$nextNum",
                                        question = nextPyq.questionHindi,
                                        answer = "",
                                        hint = nextPyq.keyDemandHints
                                    )
                                )
                                activeSlotIndex = answerSlots.lastIndex
                                onStatusMessage("नया उत्तर स्लॉट #$nextNum जोड़ा गया!")
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("add_new_answer_slot_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("नया उत्तर जोड़ें")
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(answerSlots.indices.toList()) { idx ->
                            val slot = answerSlots[idx]
                            val hasContent = slot.answer.isNotBlank()
                            FilterChip(
                                selected = activeSlotIndex == idx,
                                onClick = { activeSlotIndex = idx },
                                label = {
                                    Text(if (hasContent) "${slot.title} ✓" else slot.title)
                                }
                            )
                        }
                    }
                }

                // Exam & Word Limit Selectors + Quick AI Question Generator
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(examTypes) { exam ->
                            FilterChip(
                                selected = selectedExam == exam,
                                onClick = { selectedExam = exam },
                                label = { Text(exam) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        wordLimits.forEach { limit ->
                            FilterChip(
                                selected = selectedWordLimit == limit,
                                onClick = { selectedWordLimit = limit },
                                label = { Text("$limit शब्द") }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { activeTab = 1 },
                            modifier = Modifier.weight(1f).testTag("open_pyq_bank_button")
                        ) {
                            Icon(Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("PYQ चुनें", style = MaterialTheme.typography.labelMedium)
                        }
                        Button(
                            onClick = {
                                onGenerateAiQuestion(selectedExam, aiTopicInput, selectedWordLimit) { q ->
                                    openQuestionInNewOrActiveSlot(q)
                                    onStatusMessage("AI ने नया मुख्य परीक्षा प्रश्न तैयार कर दिया!")
                                }
                            },
                            enabled = !isGeneratingQuestion,
                            colors = ButtonDefaults.buttonColors(containerColor = CosmicViolet, contentColor = Color.White),
                            modifier = Modifier.weight(1f).testTag("ai_generate_mains_question_button")
                        ) {
                            if (isGeneratingQuestion) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("प्रश्न बन रहा...")
                            } else {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("AI नया प्रश्न बनाए", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }

                // Question & Answer Input + Hints
                item {
                    OutlinedTextField(
                        value = currentSlot.question,
                        onValueChange = { updateCurrentSlot(question = it) },
                        label = { Text("${currentSlot.title} — मुख्य परीक्षा प्रश्न (Question)") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (currentSlot.hint.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "संकेत (मुख्य बिंदु): ${currentSlot.hint}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = currentSlot.answer,
                        onValueChange = { updateCurrentSlot(answer = it) },
                        label = { Text("अपना उत्तर लिखें (वर्तमान शब्द: $wordCount / $selectedWordLimit)") },
                        placeholder = { Text("भूमिका, मुख्य भाग, मानचित्र/आरेख संदर्भ और निष्कर्ष लिखें...") },
                        minLines = 6,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("answer_eval_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                sheetPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("कॉपी फ़ोटो")
                        }
                        Button(
                            onClick = {
                                if (currentSlot.answer.isBlank() && sheetBitmap == null) {
                                    onStatusMessage("कृपया उत्तर लिखें या हस्तलिखित पृष्ठ की फ़ोटो चुनें।")
                                } else {
                                    onEvaluate(selectedExam, currentSlot.question, currentSlot.answer, selectedWordLimit, sheetBitmap)
                                }
                            },
                            enabled = !isEvaluating,
                            colors = ButtonDefaults.buttonColors(containerColor = NavyDeep, contentColor = Color.White),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("evaluate_answer_button")
                        ) {
                            if (isEvaluating) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("जाँच जारी...")
                            } else {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("मूल्यांकन करें")
                            }
                        }
                    }
                }

                if (sheetBitmap != null) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("संलग्न हस्तलिखित उत्तर पुस्तिका", style = MaterialTheme.typography.labelMedium)
                                    IconButton(onClick = { sheetBitmap = null }) {
                                        Icon(Icons.Default.Close, contentDescription = "चित्र हटाएं")
                                    }
                                }
                                Image(
                                    bitmap = sheetBitmap!!.asImageBitmap(),
                                    contentDescription = "हस्तलिखित उत्तर",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(160.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                            }
                        }
                    }
                }

                if (!errorMessage.isNullOrBlank()) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMessage,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                evaluationResult?.let { res ->
                    item {
                        EvaluationReportCard(
                            examType = selectedExam,
                            questionText = currentSlot.question,
                            res = res,
                            onSaveFeedbackToNotes = onSaveFeedbackToNotes,
                            onStatusMessage = onStatusMessage
                        )
                    }
                }
            }

            // Tab 1: PYQ Bank + AI Custom Topic Question Generator
            1 -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "AI स्वयं नया मुख्य परीक्षा प्रश्न बनाए",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            OutlinedTextField(
                                value = aiTopicInput,
                                onValueChange = { aiTopicInput = it },
                                label = { Text("विषय लिखें (जैसे: भारतीय मानसून, नगरीकरण, संविधान)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    onGenerateAiQuestion(selectedExam, aiTopicInput, selectedWordLimit) { q ->
                                        openQuestionInNewOrActiveSlot(q)
                                        onStatusMessage("AI प्रश्न उत्तर लेखन स्लॉट में लोड हो गया!")
                                    }
                                },
                                enabled = !isGeneratingQuestion,
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                if (isGeneratingQuestion) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("AI प्रश्न बना रहा है...")
                                } else {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("AI से नया प्रश्न बनवाएं ($selectedExam)")
                                }
                            }
                        }
                    }
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("सभी") + examTypes) { exam ->
                            FilterChip(
                                selected = selectedExam == exam,
                                onClick = { selectedExam = if (exam == "सभी") examTypes.first() else exam },
                                label = { Text(exam) }
                            )
                        }
                    }
                }

                val combinedQuestions = generatedQuestions + AiUniverseCatalog.mainsPyqQuestions
                items(combinedQuestions, key = { it.id }) { q ->
                    Card(
                        onClick = { openQuestionInNewOrActiveSlot(q) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    InfoBadge(
                                        label = q.yearLabel,
                                        containerColor = if (q.isPyq) MaterialTheme.colorScheme.primaryContainer else CosmicViolet.copy(alpha = 0.16f),
                                        contentColor = if (q.isPyq) MaterialTheme.colorScheme.onPrimaryContainer else CosmicViolet
                                    )
                                    InfoBadge(
                                        label = q.paperTag,
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text("${q.wordLimit} शब्द", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                            Text(q.questionHindi, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                text = "संकेत: ${q.keyDemandHints}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "उत्तर लिखने के लिए टैप करें →",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Tab 2: History of All Evaluated Answers in Session
            2 -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (evaluatedHistory.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(36.dp), tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("अभी कोई जाँचा गया उत्तर नहीं है", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    "पहले टैब में एक या अनेक उत्तर लिखकर मूल्यांकन करें — सभी जाँचे गए उत्तर यहाँ सुरक्षित रहेंगे।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(evaluatedHistory, key = { it.id }) { rec ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, StudySuccess.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    InfoBadge(
                                        label = rec.examType,
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    InfoBadge(
                                        label = rec.evaluation.estimatedScore,
                                        containerColor = StudySuccess.copy(alpha = 0.14f),
                                        contentColor = StudySuccess,
                                        icon = Icons.Default.CheckCircle
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(13.dp), tint = MaterialTheme.colorScheme.primary)
                                    Text("${rec.timestampLabel} • ${rec.wordCount}/${rec.wordLimit} शब्द", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                }
                                Text(rec.question, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "आपका उत्तर: ${rec.studentAnswer.take(180)}...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "आदर्श रूपरेखा: ${rec.evaluation.modelOutline.take(220)}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                OutlinedButton(
                                    onClick = {
                                        onSaveFeedbackToNotes(
                                            StudyNote(
                                                title = "उत्तर मूल्यांकन: ${rec.question.take(65)}",
                                                content = "तिथि: ${rec.timestampLabel}\nपरीक्षा: ${rec.examType}\nस्कोर: ${rec.evaluation.estimatedScore}\n\nप्रश्न: ${rec.question}\n\nआपका उत्तर:\n${rec.studentAnswer}\n\nआदर्श रूपरेखा:\n${rec.evaluation.modelOutline}",
                                                folder = "सामान्य अध्ययन",
                                                topic = "उत्तर लेखन अभ्यास",
                                                importantPoints = rec.evaluation.improvementSuggestions,
                                                bookmarked = true
                                            )
                                        )
                                        onStatusMessage("उत्तर व रिपोर्ट नोटपैड में सेव हुई!")
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.NoteAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("नोटपैड में सेव करें")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EvaluationReportCard(
    examType: String,
    questionText: String,
    res: AnswerEvaluationResult,
    onSaveFeedbackToNotes: (StudyNote) -> Unit,
    onStatusMessage: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, StudySuccess.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("AI मूल्यांकन रिपोर्ट", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = StudySuccess.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = res.estimatedScore,
                        color = StudySuccess,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "अस्वीकरण: यह AI स्कोर केवल स्व-अभ्यास और सुधार फीडबैक है — यह UPSC, NTA या विश्वविद्यालय के आधिकारिक परीक्षक के अंक नहीं हैं।",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            RubricRow("1. भूमिका (Introduction)", res.introductionFeedback)
            RubricRow("2. अवधारणात्मक सटीकता", res.conceptualAccuracy)
            RubricRow("3. संरचना एवं प्रवाह", res.structureAndFlow)
            RubricRow("4. उदाहरण, मानचित्र व आरेख", res.examplesAndDiagrams)
            RubricRow("5. निष्कर्ष (Conclusion)", res.conclusionFeedback)
            RubricRow("6. शब्द सीमा व प्रस्तुति", res.wordLimitAnalysis)

            if (res.improvementSuggestions.isNotEmpty()) {
                Text("प्रमुख सुधार सुझाव:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                res.improvementSuggestions.forEach { tip ->
                    Text("• $tip", style = MaterialTheme.typography.bodySmall)
                }
            }

            if (res.modelOutline.isNotBlank()) {
                RubricRow("आदर्श उत्तर रूपरेखा (Model Outline)", res.modelOutline)
            }

            OutlinedButton(
                onClick = {
                    onSaveFeedbackToNotes(
                        StudyNote(
                            title = "उत्तर मूल्यांकन: ${questionText.take(65)}",
                            content = buildString {
                                append("परीक्षा: $examType | अनुमानित अभ्यास स्कोर: ${res.estimatedScore}\n\n")
                                append("भूमिका: ${res.introductionFeedback}\n")
                                append("सटीकता: ${res.conceptualAccuracy}\n")
                                append("संरचना: ${res.structureAndFlow}\n")
                                append("मानचित्र/उदाहरण: ${res.examplesAndDiagrams}\n")
                                append("निष्कर्ष: ${res.conclusionFeedback}\n\n")
                                append("आदर्श रूपरेखा:\n${res.modelOutline}")
                            },
                            folder = "सामान्य अध्ययन",
                            topic = "उत्तर लेखन अभ्यास",
                            importantPoints = res.improvementSuggestions,
                            bookmarked = true
                        )
                    )
                    onStatusMessage("मूल्यांकन रिपोर्ट नोटपैड में सेव हुई!")
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.NoteAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("मूल्यांकन रिपोर्ट नोट्स में सेव करें")
            }
        }
    }
}

@Composable
private fun RubricRow(label: String, body: String) {
    if (body.isBlank()) return
    Column {
        Text(text = label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text(text = body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
    }
}
