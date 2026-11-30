package com.example.ui.screens

import android.speech.tts.TextToSpeech
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import com.example.data.AiUniverseCatalog
import com.example.data.CalendarTask
import com.example.data.RevisionCard
import com.example.data.SavedLearningItem
import com.example.data.StudyNote
import com.example.ui.components.InfoBadge
import com.example.ui.theme.GoldBright
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.StudySuccess
import com.example.viewmodel.AiAssistantUiState
import java.util.Locale

@Composable
internal fun AiStudyOsPart2Host(
    module: StudyOsModuleId,
    notes: List<StudyNote>,
    revisionCards: List<RevisionCard>,
    savedItems: List<SavedLearningItem>,
    todayDateKey: String,
    aiUiState: AiAssistantUiState,
    onRunAi: (toolTitle: String, prompt: String) -> Unit,
    onAddTaskToCalendar: (CalendarTask) -> Unit,
    onAddRevisionCard: (title: String, content: String, subject: String) -> Unit,
    onSaveNote: (StudyNote) -> Unit,
    onStatusMessage: (String) -> Unit
) {
    when (module) {
        StudyOsModuleId.REALITY_TIMETABLE -> AiRealityBasedTimetableView(
            todayDateKey = todayDateKey,
            aiUiState = aiUiState,
            onRunAi = { prompt -> onRunAi("AI Reality-Based Timetable", prompt) },
            onAddTaskToCalendar = onAddTaskToCalendar,
            onSaveNote = onSaveNote,
            onStatusMessage = onStatusMessage
        )
        StudyOsModuleId.OFFLINE_STUDY_BRAIN -> AiOfflineStudyBrainView(
            notes = notes,
            revisionCards = revisionCards,
            savedItems = savedItems,
            onStatusMessage = onStatusMessage
        )
        StudyOsModuleId.DOUBT_TO_MASTERY -> AiDoubtToMasteryJourneyView(
            aiUiState = aiUiState,
            onRunAi = { prompt -> onRunAi("Doubt-to-Mastery Journey", prompt) },
            onAddRevisionCard = onAddRevisionCard,
            onSaveNote = onSaveNote,
            onStatusMessage = onStatusMessage
        )
        StudyOsModuleId.STUDENT_SOS -> StudentSosView(
            todayDateKey = todayDateKey,
            aiUiState = aiUiState,
            onRunAi = { prompt -> onRunAi("Student SOS", prompt) },
            onAddTaskToCalendar = onAddTaskToCalendar,
            onSaveNote = onSaveNote,
            onStatusMessage = onStatusMessage
        )
        else -> Unit
    }
}

/**
 * 5. AI Reality-Based Timetable (व्यावहारिक समय-सारिणी)
 * Adapts to real time slots, attention span, home noise level, internet condition, backlog & exam date.
 */
@Composable
private fun AiRealityBasedTimetableView(
    todayDateKey: String,
    aiUiState: AiAssistantUiState,
    onRunAi: (String) -> Unit,
    onAddTaskToCalendar: (CalendarTask) -> Unit,
    onSaveNote: (StudyNote) -> Unit,
    onStatusMessage: (String) -> Unit
) {
    val timeSlots = listOf("सुबह (5–9 बजे)", "दोपहर (12–4 बजे)", "रात (8–12 बजे)", "मिश्रित स्लॉट")
    val focusSpans = listOf("25 मिनट", "45 मिनट", "60 मिनट")
    val noiseLevels = listOf("शांत कमरा", "मध्यम घरेलू शोर", "अधिक शोर (घर/हॉस्टल)")
    val netModes = listOf("हमेशा इंटरनेट", "सीमित डेटा (1.5GB)", "अधिकांश समय ऑफ़लाइन")

    var selectedSlot by remember { mutableStateOf(timeSlots.first()) }
    var selectedFocus by remember { mutableStateOf(focusSpans[1]) }
    var selectedNoise by remember { mutableStateOf(noiseLevels[1]) }
    var selectedNet by remember { mutableStateOf(netModes[1]) }
    var backlogDays by remember { mutableStateOf("5 दिन का Backlog") }
    var examDate by remember { mutableStateOf("जून 2026 (UGC NET / UPSC)") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("अपनी वास्तविक जीवन परिस्थितियाँ चुनें:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)

                    Text("1. असली उपलब्ध समय:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(timeSlots) { s -> FilterChip(selected = selectedSlot == s, onClick = { selectedSlot = s }, label = { Text(s) }) }
                    }

                    Text("2. लगातार ध्यान अवधि (Focus Span):", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        focusSpans.forEach { f -> FilterChip(selected = selectedFocus == f, onClick = { selectedFocus = f }, label = { Text(f) }) }
                    }

                    Text("3. घर/कमरे में शोर स्तर:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(noiseLevels) { n -> FilterChip(selected = selectedNoise == n, onClick = { selectedNoise = n }, label = { Text(n) }) }
                    }

                    Text("4. इंटरनेट व डेटा स्थिति:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(netModes) { net -> FilterChip(selected = selectedNet == net, onClick = { selectedNet = net }, label = { Text(net) }) }
                    }

                    OutlinedTextField(value = backlogDays, onValueChange = { backlogDays = it }, label = { Text("5. वर्तमान Backlog कितना है?") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = examDate, onValueChange = { examDate = it }, label = { Text("6. अगली परीक्षा व लक्ष्य तिथि") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                onRunAi(
                                    "तुम 'AI Reality-Based Timetable' निर्माता हो। हवा-हवाई 18 घंटे का नहीं, बल्कि 100% व्यावहारिक (Practical & Doable) हिंदी टाइमटेबल बनाओ:\n" +
                                        "- असली उपलब्ध समय: $selectedSlot\n" +
                                        "- लगातार ध्यान अवधि: $selectedFocus\n" +
                                        "- घर में शोर स्तर: $selectedNoise (शोर वाले समय में हल्का अभ्यास/MCQ और शांत समय में कठिन विषय रखो)\n" +
                                        "- इंटरनेट स्थिति: $selectedNet (सीमित डेटा पर ऑफ़लाइन नोट्स व छोटे ऑडियो पाठ रखो)\n" +
                                        "- Backlog: $backlogDays\n" +
                                        "- अगली परीक्षा: $examDate\n\n" +
                                        "कृपया समय-ब्लॉक, ब्रेक, दैनिक 15-मिनट रिवीजन और साप्ताहिक Backlog सफाई स्लॉट के साथ पूरा हिंदी टाइमटेबल दें।"
                                )
                            },
                            enabled = !aiUiState.universeToolLoading,
                            modifier = Modifier.weight(1.3f).height(48.dp)
                        ) {
                            Text(if (aiUiState.universeToolLoading) "टाइमटेबल बन रहा है..." else "व्यावहारिक टाइमटेबल बनाएं")
                        }
                        OutlinedButton(
                            onClick = {
                                onAddTaskToCalendar(
                                    CalendarTask(
                                        title = "व्यावहारिक स्लॉट ($selectedSlot • $selectedFocus फोकस)",
                                        category = "TARGET",
                                        subject = "रियलिटी टाइमटेबल",
                                        dateKey = todayDateKey,
                                        timeLabel = selectedSlot,
                                        notes = "शोर: $selectedNoise | इंटरनेट: $selectedNet | Backlog: $backlogDays"
                                    )
                                )
                                onStatusMessage("व्यावहारिक टाइमटेबल स्लॉट कैलेंडर में जोड़ा गया!")
                            },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("कैलेंडर")
                        }
                    }
                }
            }
        }

        item {
            UniverseAiOutputCard(
                aiUiState = aiUiState,
                defaultNoteTitle = "AI Reality-Based Timetable",
                onSaveNote = onSaveNote,
                onStatusMessage = onStatusMessage
            )
        }
    }
}

/**
 * 6. AI Offline Study Brain
 * Works with zero internet: pre-bundled Hindi micro-lessons, offline notes, offline flashcards,
 * and on-device zero-data Hindi Audio playback via Android TextToSpeech.
 */
@Composable
private fun AiOfflineStudyBrainView(
    notes: List<StudyNote>,
    revisionCards: List<RevisionCard>,
    savedItems: List<SavedLearningItem>,
    onStatusMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var ttsReady by remember { mutableStateOf(false) }
    var speakingLessonId by remember { mutableStateOf<String?>(null) }
    var revealedAnswerIds by remember { mutableStateOf(setOf<String>()) }

    val tts = remember(context) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val res = engine?.setLanguage(Locale("hi", "IN"))
                engine?.setSpeechRate(0.92f)
                ttsReady = res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED
            }
        }
        engine
    }

    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("offline_study_brain_view"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = NavyDeep,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.CloudOff, contentDescription = null, tint = GoldBright)
                        Text("AI Offline Study Brain (0 MB डेटा मोड)", style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        "गाँव या कम नेटवर्क वाले छात्रों के लिए: बिना इंटरनेट नोट्स, फ्लैशकार्ड्स, छोटे हिंदी पाठ और 0-डेटा ऑडियो लर्निंग। इंटरनेट आने पर सभी प्रगति स्वतः क्लाउड में सिंक होती है।",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        InfoBadge("नोट्स: ${notes.size}", GoldBright.copy(alpha = 0.2f), GoldBright)
                        InfoBadge("फ्लैशकार्ड: ${revisionCards.size}", StudySuccess.copy(alpha = 0.22f), Color.White)
                        InfoBadge("सेव सामग्री: ${savedItems.size}", Color.White.copy(alpha = 0.16f), Color.White, Icons.Default.CloudDone)
                    }
                }
            }
        }

        item {
            Text(
                text = "ऑफ़लाइन हिंदी माइक्रो-पाठ एवं शून्य-डेटा ऑडियो लर्निंग",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        items(AiUniverseCatalog.offlineMicroLessons, key = { it.id }) { lesson ->
            val isSpeaking = speakingLessonId == lesson.id
            val answerVisible = lesson.id in revealedAnswerIds
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        InfoBadge(
                            label = "${lesson.subject} • ${lesson.readMinutes} मिनट",
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        OutlinedButton(
                            onClick = {
                                if (isSpeaking) {
                                    tts.stop()
                                    speakingLessonId = null
                                } else {
                                    tts.stop()
                                    val speechText = "${lesson.titleHindi}. ${lesson.bodyHindi}"
                                    tts.speak(speechText, TextToSpeech.QUEUE_FLUSH, null, lesson.id)
                                    speakingLessonId = lesson.id
                                    if (!ttsReady) {
                                        onStatusMessage("डिवाइस हिंदी आवाज़ से पाठ पढ़ा जा रहा है (0 MB इंटरनेट)।")
                                    }
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Icon(
                                imageVector = if (isSpeaking) Icons.Default.Stop else Icons.Default.VolumeUp,
                                contentDescription = "ऑफ़लाइन ऑडियो सुनें",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isSpeaking) "रोकें" else "ऑडियो सुनें", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    Text(lesson.titleHindi, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(lesson.bodyHindi, style = MaterialTheme.typography.bodySmall)

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("त्वरित ऑफ़लाइन जाँच: ${lesson.quickRecallQuestion}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            if (answerVisible) {
                                Text("उत्तर: ${lesson.quickRecallAnswer}", style = MaterialTheme.typography.bodySmall, color = StudySuccess, fontWeight = FontWeight.SemiBold)
                            } else {
                                OutlinedButton(
                                    onClick = { revealedAnswerIds = revealedAnswerIds + lesson.id },
                                    modifier = Modifier.height(34.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                                ) {
                                    Text("उत्तर देखें", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 7. AI Personal Doubt-to-Mastery Journey (7-Stage Interactive Pipeline)
 * 1. Doubt -> 2. Basic Concept -> 3. Easy Example -> 4. Practice MCQ -> 5. Advanced Question -> 6. Revision Card -> 7. Mastery Test
 */
@Composable
private fun AiDoubtToMasteryJourneyView(
    aiUiState: AiAssistantUiState,
    onRunAi: (String) -> Unit,
    onAddRevisionCard: (String, String, String) -> Unit,
    onSaveNote: (StudyNote) -> Unit,
    onStatusMessage: (String) -> Unit
) {
    val stages = listOf(
        "1. Doubt दर्ज करें",
        "2. Basic Concept",
        "3. Easy Example",
        "4. Practice MCQ",
        "5. Advanced Question",
        "6. Revision Card",
        "7. Mastery Test"
    )
    var currentStage by remember { mutableIntStateOf(0) }
    var doubtText by remember { mutableStateOf("") }
    var subjectTag by remember { mutableStateOf("भूगोल / सामान्य अध्ययन") }

    fun triggerStageAi(stageIdx: Int) {
        if (doubtText.isBlank()) {
            onStatusMessage("कृपया पहले अपना संदेह (Doubt) लिखें।")
            return
        }
        currentStage = stageIdx
        val instruction = when (stageIdx) {
            1 -> "चरण 2 (Basic Concept): छात्र के इस संदेह '$doubtText' ($subjectTag) की बिल्कुल बुनियादी अवधारणा सरल हिंदी में 5 छोटे बिंदुओं में समझाएं।"
            2 -> "चरण 3 (Easy Example): '$doubtText' को समझाने के लिए दैनिक जीवन और भारत के संदर्भ में 2 बेहद आसान, याद रहने वाले उदाहरण हिंदी में दें।"
            3 -> "चरण 4 (Practice Question): '$doubtText' पर आधारित 3 मध्यम स्तर के अभ्यास MCQ (विकल्प A/B/C/D व सही उत्तर की व्याख्या सहित) हिंदी में दें।"
            4 -> "चरण 5 (Advanced Question): '$doubtText' पर आधारित 1 कठिन UPSC/UGC NET स्तर का विश्लेषणात्मक प्रश्न और उसका मॉडल उत्तर ढांचा हिंदी में दें।"
            5 -> "चरण 6 (Revision Card): '$doubtText' के लिए 1-मिनट रिवीजन कार्ड (मुख्य सूत्र/तथ्य/ट्रिक) संक्षिप्त हिंदी बुलेट्स में तैयार करें।"
            6 -> "चरण 7 (Mastery Test): '$doubtText' पर 3 कठिन सत्य-असत्य / कथन-कारण Mastery प्रश्न दें ताकि छात्र की 100% निपुणता प्रमाणित हो सके।"
            else -> "छात्र के संदेह '$doubtText' ($subjectTag) का संक्षिप्त निदान हिंदी में करें और बताएं कि इसमें क्या सीखना आवश्यक है।"
        }
        onRunAi(instruction)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Doubt-to-Mastery 7-चरणीय यात्रा", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = doubtText,
                        onValueChange = { doubtText = it },
                        label = { Text("चरण 1: अपना संदेह / कठिन टॉपिक लिखें") },
                        placeholder = { Text("उदा. एल नीनो और ला नीना में अंतर / डेविस का अपरदन चक्र / संवैधानिक रिट") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = subjectTag,
                        onValueChange = { subjectTag = it },
                        label = { Text("विषय") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("किसी भी चरण पर टैप कर आगे बढ़ें:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(stages.indices.toList()) { idx ->
                            FilterChip(
                                selected = currentStage == idx,
                                onClick = { triggerStageAi(idx) },
                                label = { Text(stages[idx]) }
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                val next = (currentStage + 1).coerceAtMost(stages.lastIndex)
                                triggerStageAi(next)
                            },
                            enabled = !aiUiState.universeToolLoading,
                            modifier = Modifier.weight(1.3f).height(46.dp)
                        ) {
                            Text(if (aiUiState.universeToolLoading) "तैयार हो रहा है..." else "अगला चरण चलाएं →")
                        }
                        OutlinedButton(
                            onClick = {
                                val cardContent = aiUiState.universeToolOutput.orEmpty().ifBlank { doubtText }
                                if (doubtText.isNotBlank()) {
                                    onAddRevisionCard(
                                        "Mastery: ${doubtText.take(60)}",
                                        cardContent.take(1500),
                                        subjectTag.ifBlank { "सामान्य अध्ययन" }
                                    )
                                } else {
                                    onStatusMessage("पहले अपना संदेह दर्ज करें।")
                                }
                            },
                            modifier = Modifier.weight(1f).height(46.dp)
                        ) {
                            Icon(Icons.Default.Psychology, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("रिवीजन सेव")
                        }
                    }
                }
            }
        }

        item {
            UniverseAiOutputCard(
                aiUiState = aiUiState,
                defaultNoteTitle = "Doubt-to-Mastery: ${doubtText.take(40)}",
                onSaveNote = onSaveNote,
                onStatusMessage = onStatusMessage
            )
        }
    }
}

/**
 * 8. Student SOS (आपातकालीन अध्ययन सहायता)
 * Calm, practical 30-minute study reorganization helper with mandatory non-medical disclaimer.
 */
@Composable
private fun StudentSosView(
    todayDateKey: String,
    aiUiState: AiAssistantUiState,
    onRunAi: (String) -> Unit,
    onAddTaskToCalendar: (CalendarTask) -> Unit,
    onSaveNote: (StudyNote) -> Unit,
    onStatusMessage: (String) -> Unit
) {
    val sosTriggers = listOf(
        "पढ़ाई में बिल्कुल मन नहीं लग रहा",
        "बहुत ज़्यादा Backlog हो गया है, समझ नहीं आ रहा कहाँ से शुरू करूँ",
        "परीक्षा बहुत नजदीक है और घबराहट हो रही है",
        "कोई विषय बिल्कुल समझ नहीं आ रहा",
        "पूरी तैयारी में बहुत Confusion है"
    )
    var selectedTrigger by remember { mutableStateOf(sosTriggers.first()) }
    var extraContext by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("student_sos_view"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Explicit Mandatory Non-Medical Disclaimer Banner
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Student SOS — शांत अध्ययन पुनर्गठन सहायक",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "महत्वपूर्ण स्पष्टीकरण: यह फीचर कोई Medical या Mental Health Diagnosis नहीं है। यह केवल पढ़ाई के तनाव, Backlog या Confusion की स्थिति में आपकी पढ़ाई को शांत, छोटे और आसान कदमों में दोबारा व्यवस्थित करने में मदद करता है।",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("अभी आपको कैसी पढ़ाई-संबंधी परेशानी हो रही है?", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    sosTriggers.forEach { trigger ->
                        FilterChip(
                            selected = selectedTrigger == trigger,
                            onClick = { selectedTrigger = trigger },
                            label = { Text(trigger) }
                        )
                    }
                    OutlinedTextField(
                        value = extraContext,
                        onValueChange = { extraContext = it },
                        label = { Text("कुछ और बताना चाहें (वैकल्पिक — विषय या परीक्षा का नाम)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                onRunAi(
                                    "तुम 'Student SOS' शांत अध्ययन मेंटर हो। ध्यान रहे: कोई मेडिकल या मानसिक रोग निदान नहीं करना है; केवल शांत, भरोसेमंद और बेहद आसान हिंदी में छात्र की पढ़ाई को दोबारा व्यवस्थित करना है।\n" +
                                        "छात्र की स्थिति: $selectedTrigger\n" +
                                        "अतिरिक्त संदर्भ: ${extraContext.ifBlank { "सामान्य प्रतियोगी परीक्षा तैयारी" }}\n\n" +
                                        "कृपया तुरंत दें:\n" +
                                        "1. शांत व सकारात्मक प्रोत्साहन (2 पंक्तियाँ)\n" +
                                        "2. अगले 30 मिनट का अति-सरल 'माइक्रो एक्शन प्लान' (मिनट 0-5, 5-20, 20-30)\n" +
                                        "3. आज बाकी दिन के लिए केवल 2 सबसे आसान लक्ष्य ताकि आत्मविश्वास लौट आए\n" +
                                        "4. इस उलझन से बाहर निकलने का 1 सरल नियम।"
                                )
                            },
                            enabled = !aiUiState.universeToolLoading,
                            colors = ButtonDefaults.buttonColors(containerColor = LiveCrimson, contentColor = Color.White),
                            modifier = Modifier.weight(1.4f).height(48.dp)
                        ) {
                            Icon(Icons.Default.SupportAgent, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (aiUiState.universeToolLoading) "शांत प्लान बन रहा है..." else "तुरंत 30-मिनट एक्शन प्लान पाएं")
                        }
                        OutlinedButton(
                            onClick = {
                                onAddTaskToCalendar(
                                    CalendarTask(
                                        title = "SOS आसान शुरुआत: 20 मिनट शांत रिवीजन",
                                        category = "TARGET",
                                        subject = "Student SOS",
                                        dateKey = todayDateKey,
                                        timeLabel = "अभी • 20 मिनट",
                                        notes = selectedTrigger
                                    )
                                )
                                onStatusMessage("20-मिनट का आसान SOS लक्ष्य कैलेंडर में जोड़ा गया!")
                            },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("20m लक्ष्य")
                        }
                    }
                }
            }
        }

        item {
            UniverseAiOutputCard(
                aiUiState = aiUiState,
                defaultNoteTitle = "Student SOS एक्शन प्लान",
                onSaveNote = onSaveNote,
                onStatusMessage = onStatusMessage
            )
        }
    }
}
