package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Verified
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CalendarTask
import com.example.data.RevisionCard
import com.example.data.SavedLearningItem
import com.example.data.StudyNote
import com.example.data.StudySession
import com.example.data.TestAttempt
import com.example.data.UserProfile
import com.example.ui.components.InfoBadge
import com.example.ui.theme.AtlasTeal
import com.example.ui.theme.CosmicIndigo
import com.example.ui.theme.CosmicTeal
import com.example.ui.theme.CosmicViolet
import com.example.ui.theme.GoldBright
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.StudySuccess
import com.example.viewmodel.AiAssistantUiState

enum class StudyOsModuleId(val title: String, val subtitleHindi: String, val icon: ImageVector) {
    STUDY_SHADOW("AI Study Shadow", "पढ़ाई का दैनिक डिजिटल साथी व सुबह का प्लान", Icons.Default.Psychology),
    STUCK_DETECTOR("AI Stuck Detector", "विद्यार्थी कहाँ फँस गया — 4 कारणों से तुरंत हल", Icons.Default.HelpOutline),
    STUDY_RESCUE("AI Study Rescue", "पढ़ाई छूट गई? बिना तनाव दोबारा शुरुआत", Icons.Default.HealthAndSafety),
    PROOF_OF_LEARNING("AI Proof of Learning", "सच में सीखा या सिर्फ देखा? 3-चरण जांच", Icons.Default.FactCheck),
    REALITY_TIMETABLE("AI Reality-Based Timetable", "असल समय, शोर, ध्यान व इंटरनेट के अनुसार टाइमटेबल", Icons.Default.Schedule),
    OFFLINE_STUDY_BRAIN("AI Offline Study Brain", "बिना इंटरनेट नोट्स, पाठ व कम डेटा हिंदी ऑडियो", Icons.Default.CloudOff),
    DOUBT_TO_MASTERY("Doubt-to-Mastery Journey", "7-चरण यात्रा: संदेह से पूर्ण निपुणता तक", Icons.Default.Route),
    STUDENT_SOS("Student SOS", "मन न लगे या Backlog बढ़े तो 30-मिनट शांत एक्शन प्लान", Icons.Default.SupportAgent)
}

/**
 * AI Study Operating System (Complete Learning Loop + 8 Flagship Innovations + Student SOS).
 * Solves real student study failures — all teaching, guidance, and micro-lessons in pure simple Hindi.
 */
@Composable
fun AiStudyOsScreen(
    initialModule: StudyOsModuleId? = null,
    profile: UserProfile?,
    aiUiState: AiAssistantUiState,
    sessions: List<StudySession>,
    tasks: List<CalendarTask>,
    attempts: List<TestAttempt>,
    revisionCards: List<RevisionCard>,
    notes: List<StudyNote>,
    savedItems: List<SavedLearningItem>,
    todayDateKey: String,
    onRunAiOsTool: (toolTitle: String, prompt: String, bitmap: Bitmap?) -> Unit,
    onClearAiOutput: () -> Unit,
    onAddTaskToCalendar: (CalendarTask) -> Unit,
    onAddRevisionCard: (title: String, content: String, subject: String) -> Unit,
    onSaveNote: (StudyNote) -> Unit,
    onStatusMessage: (String) -> Unit
) {
    var activeModule by remember(initialModule) { mutableStateOf(initialModule) }

    BackHandler(enabled = activeModule != null) {
        onClearAiOutput()
        activeModule = null
    }

    if (activeModule != null) {
        val mod = activeModule!!
        Column(modifier = Modifier.fillMaxSize()) {
            Surface(color = CosmicIndigo, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        onClearAiOutput()
                        activeModule = null
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "वापस जाएं", tint = Color.White)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(mod.title, style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
                        Text(mod.subtitleHindi, style = MaterialTheme.typography.labelSmall, color = GoldBright)
                    }
                }
            }

            when (mod) {
                StudyOsModuleId.STUDY_SHADOW -> AiStudyShadowView(
                    profile = profile,
                    sessions = sessions,
                    tasks = tasks,
                    attempts = attempts,
                    revisionCards = revisionCards,
                    todayDateKey = todayDateKey,
                    aiUiState = aiUiState,
                    onRunAi = { prompt -> onRunAiOsTool("AI Study Shadow", prompt, null) },
                    onSaveNote = onSaveNote,
                    onStatusMessage = onStatusMessage
                )
                StudyOsModuleId.STUCK_DETECTOR -> AiStuckDetectorView(
                    aiUiState = aiUiState,
                    onRunAi = { prompt -> onRunAiOsTool("AI Stuck Detector", prompt, null) },
                    onSaveNote = onSaveNote,
                    onStatusMessage = onStatusMessage
                )
                StudyOsModuleId.STUDY_RESCUE -> AiStudyRescueView(
                    tasks = tasks,
                    todayDateKey = todayDateKey,
                    aiUiState = aiUiState,
                    onRunAi = { prompt -> onRunAiOsTool("AI Study Rescue", prompt, null) },
                    onAddTaskToCalendar = onAddTaskToCalendar,
                    onSaveNote = onSaveNote,
                    onStatusMessage = onStatusMessage
                )
                StudyOsModuleId.PROOF_OF_LEARNING -> AiProofOfLearningView(
                    aiUiState = aiUiState,
                    onRunAi = { prompt -> onRunAiOsTool("AI Proof of Learning", prompt, null) },
                    onAddRevisionCard = onAddRevisionCard,
                    onSaveNote = onSaveNote,
                    onStatusMessage = onStatusMessage
                )
                else -> AiStudyOsPart2Host(
                    module = mod,
                    notes = notes,
                    revisionCards = revisionCards,
                    savedItems = savedItems,
                    todayDateKey = todayDateKey,
                    aiUiState = aiUiState,
                    onRunAi = { title, prompt -> onRunAiOsTool(title, prompt, null) },
                    onAddTaskToCalendar = onAddTaskToCalendar,
                    onAddRevisionCard = onAddRevisionCard,
                    onSaveNote = onSaveNote,
                    onStatusMessage = onStatusMessage
                )
            }
        }
        return
    }

    // Main AI Study OS Hub
    val learningLoopSteps = listOf(
        "1. Understand" to "समझें",
        "2. Practice" to "अभ्यास",
        "3. Detect" to "पकड़ें",
        "4. Repair" to "सुधारें",
        "5. Remember" to "याद रखें",
        "6. Prove" to "प्रमाणित करें",
        "7. Improve" to "बेहतर बनें"
    )
    val dueRevCount = revisionCards.count { it.nextReviewDateKey <= todayDateKey }
    val pendingTasksCount = tasks.count { !it.completed }
    val weakTopicsCount = attempts.flatMap { it.weakTopics }.distinct().size

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("ai_study_os_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(NavyDeep, CosmicIndigo, CosmicTeal)))
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    InfoBadge(
                        label = "AI STUDY OPERATING SYSTEM",
                        containerColor = GoldBright.copy(alpha = 0.22f),
                        contentColor = GoldBright,
                        icon = Icons.Default.AutoAwesome
                    )
                    Text(
                        text = "विद्यार्थी की हर पढ़ाई समस्या का स्मार्ट सिस्टम",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "सिर्फ वीडियो या PDF नहीं — यह सिस्टम पहचानता है कि आप कहाँ फँसे, क्या भूलने वाले हैं, पढ़ाई छूटने पर वापसी कैसे करें और क्या आपने सच में सीखा।",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }

        // The Complete Learning Loop Strip
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "The Complete Learning Loop (7-चरणीय वैज्ञानिक चक्र)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(learningLoopSteps) { (eng, hin) ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(eng, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                    Text(hin, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                    Text(
                        text = "आज का लाइव संकेत: $pendingTasksCount अधूरे लक्ष्य • $dueRevCount देय रिवीजन • $weakTopicsCount सुधार योग्य टॉपिक",
                        style = MaterialTheme.typography.labelSmall,
                        color = StudySuccess,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Prominent Student SOS Emergency Strip
        item {
            Card(
                onClick = { activeModule = StudyOsModuleId.STUDENT_SOS },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = LiveCrimson.copy(alpha = 0.10f)),
                border = BorderStroke(1.5.dp, LiveCrimson),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_os_student_sos_card")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = LiveCrimson,
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.SupportAgent, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Student SOS — तुरंत शांत एक्शन प्लान",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = LiveCrimson
                        )
                        Text(
                            text = "पढ़ाई में मन नहीं लग रहा, बहुत Backlog हो गया, या परीक्षा पास है? टैप करें — 30 मिनट में दोबारा शुरुआत करें।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // 8 Flagship Innovations 2-Column Grid
        item {
            Text(
                text = "8 प्रमुख AI Study OS मॉड्यूल (सभी हिंदी में)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            val moduleList = StudyOsModuleId.entries.toList()
            val accentPalette = listOf(CosmicIndigo, LiveCrimson, StudySuccess, CosmicViolet, AtlasTeal, NavyDeep, CosmicTeal, LiveCrimson)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                moduleList.chunked(2).forEachIndexed { rowIdx, pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEachIndexed { colIdx, mod ->
                            val accent = accentPalette[(rowIdx * 2 + colIdx) % accentPalette.size]
                            Card(
                                onClick = { activeModule = mod },
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("study_os_tile_${mod.name.lowercase()}")
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = accent.copy(alpha = 0.14f),
                                        modifier = Modifier.size(38.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(mod.icon, contentDescription = mod.title, tint = accent, modifier = Modifier.size(20.dp))
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = mod.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = mod.subtitleHindi,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

/**
 * 1. AI Study Shadow (पढ़ाई का डिजिटल साथी)
 * Builds a live daily briefing from real study sessions, tasks, revision cards & past test mistakes.
 */
@Composable
private fun AiStudyShadowView(
    profile: UserProfile?,
    sessions: List<StudySession>,
    tasks: List<CalendarTask>,
    attempts: List<TestAttempt>,
    revisionCards: List<RevisionCard>,
    todayDateKey: String,
    aiUiState: AiAssistantUiState,
    onRunAi: (String) -> Unit,
    onSaveNote: (StudyNote) -> Unit,
    onStatusMessage: (String) -> Unit
) {
    val incompleteTask = tasks.firstOrNull { !it.completed }?.title ?: "भूगोल या सामान्य अध्ययन का एक मुख्य अध्याय"
    val dueCard = revisionCards.firstOrNull { it.nextReviewDateKey <= todayDateKey }?.title ?: "कल पढ़े गए मुख्य बिंदुओं का 15 मिनट रिवीजन"
    val topWeakTopics = attempts.flatMap { it.weakTopics }.distinct().take(2)
    val recentSubject = sessions.firstOrNull()?.subject ?: "भारतीय भूगोल"
    val weakLabel = if (topWeakTopics.isNotEmpty()) topWeakTopics.joinToString(", ") else "मानसून प्रणाली व संविधान संशोधन"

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
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "सुप्रभात ${profile?.displayName?.ifBlank { "विद्यार्थी" } ?: "विद्यार्थी"} — आज का AI Study Shadow प्लान:",
                        style = MaterialTheme.typography.titleSmall,
                        color = GoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Text("• 1. अधूरा लक्ष्य पूरा करें: $incompleteTask", style = MaterialTheme.typography.bodySmall, color = Color.White)
                    Text("• 2. 15 मिनट अनिवार्य रिवीजन: $dueCard", style = MaterialTheme.typography.bodySmall, color = Color.White)
                    Text("• 3. 20 अभ्यास MCQ का त्वरित ड्रिल ($recentSubject)", style = MaterialTheme.typography.bodySmall, color = Color.White)
                    Text("• 4. पिछले टेस्ट की 2 प्रमुख कमज़ोरियाँ सुधारें: $weakLabel", style = MaterialTheme.typography.bodySmall, color = Color.White)
                }
            }
        }

        item {
            Button(
                onClick = {
                    onRunAi(
                        "तुम मेरे 'AI Study Shadow (पढ़ाई के डिजिटल साथी)' हो। मेरे आज के वास्तविक डेटा के आधार पर सरल व प्रेरक हिंदी में आज का पूरा 'सुबह से रात तक का व्यक्तिगत स्मार्ट प्लान' बनाओ:\n" +
                            "- परीक्षा लक्ष्य: ${profile?.examGoal ?: "UPSC / UGC NET भूगोल"}\n" +
                            "- अधूरा कार्य: $incompleteTask\n" +
                            "- आज का देय रिवीजन: $dueCard\n" +
                            "- कमज़ोर टॉपिक: $weakLabel\n" +
                            "- हालिया विषय: $recentSubject\n" +
                            "कृपया बताएं: 1) अभी पहले 45 मिनट क्या करूँ, 2) 15 मिनट का एक्टिव रिवीजन कैसे करूँ, 3) इन कमज़ोरियों को सुधारने का सटीक तरीका, 4) शाम को खुद की जाँच कैसे करूँ।"
                    )
                },
                enabled = !aiUiState.universeToolLoading,
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                if (aiUiState.universeToolLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("डिजिटल साथी प्लान बना रहा है...")
                } else {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("AI Study Shadow से आज का पूरा गाइड पाएं")
                }
            }
        }

        item {
            UniverseAiOutputCard(
                aiUiState = aiUiState,
                defaultNoteTitle = "AI Study Shadow दैनिक प्लान",
                onSaveNote = onSaveNote,
                onStatusMessage = onStatusMessage
            )
        }
    }
}

/**
 * 2. AI Stuck Detector (विद्यार्थी कहाँ फँस गया?)
 * Consent-based helper identifying the exact friction reason and delivering an instant Hindi micro-lesson.
 */
@Composable
private fun AiStuckDetectorView(
    aiUiState: AiAssistantUiState,
    onRunAi: (String) -> Unit,
    onSaveNote: (StudyNote) -> Unit,
    onStatusMessage: (String) -> Unit
) {
    val stuckReasons = listOf(
        "Concept समझ नहीं आया",
        "Formula में परेशानी",
        "भाषा / शब्दावली समझने में समस्या",
        "सवाल का तरीका समझ नहीं आ रहा"
    )
    var selectedReason by remember { mutableStateOf(stuckReasons.first()) }
    var topicOrQuestion by remember { mutableStateOf("") }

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
                    Text(
                        text = "आप किस टॉपिक या सवाल पर अटक गए हैं?",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = topicOrQuestion,
                        onValueChange = { topicOrQuestion = it },
                        label = { Text("टॉपिक, प्रश्न या कठिन पैराग्राफ लिखें") },
                        placeholder = { Text("उदा. कोरिओलिस बल और फेरल का नियम / CSAT चक्रवृद्धि ब्याज / अनुच्छेद 356...") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("आपको वास्तव में क्या परेशानी आ रही है? चुनें:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        stuckReasons.forEach { reason ->
                            FilterChip(
                                selected = selectedReason == reason,
                                onClick = { selectedReason = reason },
                                label = { Text(reason) }
                            )
                        }
                    }
                    Button(
                        onClick = {
                            if (topicOrQuestion.isNotBlank()) {
                                onRunAi(
                                    "मैं पढ़ाई में यहाँ फँस गया हूँ (AI Stuck Detector):\n" +
                                        "विषय/प्रश्न: ${topicOrQuestion.trim()}\n" +
                                        "अटकने का मुख्य कारण: $selectedReason\n\n" +
                                        "कृपया सरल, शुद्ध हिंदी में तुरंत एक 3-मिनट का माइक्रो-लेसन (Micro-Lesson) दें:\n" +
                                        "1. बिल्कुल बुनियादी भाषा में स्पष्टीकरण (बिना कठिन शब्दों के)\n" +
                                        "2. दैनिक जीवन का 1 आसान उदाहरण\n" +
                                        "3. यदि फॉर्मूला/तरीका है तो Step-by-Step हल\n" +
                                        "4. 1 छोटा जाँच प्रश्न (उत्तर सहित) ताकि मेरी अड़चन 100% दूर हो जाए।"
                                )
                            } else {
                                onStatusMessage("कृपया वह टॉपिक या सवाल लिखें जहाँ आप फँस गए हैं।")
                            }
                        },
                        enabled = !aiUiState.universeToolLoading,
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text(if (aiUiState.universeToolLoading) "माइक्रो-लेसन तैयार हो रहा है..." else "तुरंत हिंदी माइक्रो-लेसन पाएं")
                    }
                }
            }
        }

        item {
            UniverseAiOutputCard(
                aiUiState = aiUiState,
                defaultNoteTitle = "AI Stuck Detector: ${topicOrQuestion.take(40)}",
                onSaveNote = onSaveNote,
                onStatusMessage = onStatusMessage
            )
        }
    }
}

/**
 * 3. AI Study Rescue (पढ़ाई छूट गई तो?)
 * Guilt-free comeback planner after 3/7/14+ missed days.
 */
@Composable
private fun AiStudyRescueView(
    tasks: List<CalendarTask>,
    todayDateKey: String,
    aiUiState: AiAssistantUiState,
    onRunAi: (String) -> Unit,
    onAddTaskToCalendar: (CalendarTask) -> Unit,
    onSaveNote: (StudyNote) -> Unit,
    onStatusMessage: (String) -> Unit
) {
    val gapOptions = listOf("3 दिन", "7 दिन", "14 दिन", "1 महीने से अधिक")
    var selectedGap by remember { mutableStateOf(gapOptions[1]) }
    var backlogTopics by remember { mutableStateOf("भू-आकृति विज्ञान, भारतीय राजव्यवस्था के 4 अध्याय, 15 दिन का करेंट अफेयर्स") }
    var nextExamLabel by remember { mutableStateOf("अगले 90 दिनों में") }
    var dailyCapacityHrs by remember { mutableIntStateOf(4) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = StudySuccess.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, StudySuccess.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "\"कोई बात नहीं, तुम्हारी तैयारी दोबारा व्यवस्थित करते हैं।\"",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = StudySuccess
                    )
                    Text(
                        text = "पढ़ाई छूट जाने पर गिल्ट (अपराधबोध) छोड़ें। हम आपके Backlog को छोटे-छोटे आसान हिस्सों में बाँटकर फिर से ट्रैक पर लाएंगे।",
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
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("पढ़ाई कितने दिन छूटी?", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(gapOptions) { g ->
                            FilterChip(selected = selectedGap == g, onClick = { selectedGap = g }, label = { Text(g) })
                        }
                    }

                    Text("अभी रोज़ कितने घंटे आराम से पढ़ सकते हैं?", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(2, 4, 6, 8).forEach { hrs ->
                            FilterChip(selected = dailyCapacityHrs == hrs, onClick = { dailyCapacityHrs = hrs }, label = { Text("$hrs घंटे") })
                        }
                    }

                    OutlinedTextField(
                        value = backlogTopics,
                        onValueChange = { backlogTopics = it },
                        label = { Text("छूटे हुए विषय / Backlog लिखें") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = nextExamLabel,
                        onValueChange = { nextExamLabel = it },
                        label = { Text("अगली परीक्षा कब है?") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                onRunAi(
                                    "तुम 'AI Study Rescue' हो। मेरी पढ़ाई $selectedGap से छूट गई थी। बिना किसी डांट या अपराधबोध के, अत्यंत सहानुभूतिपूर्ण व व्यावहारिक हिंदी में मेरा 7-दिवसीय 'कमबैक प्लान (Comeback Timetable)' बनाओ:\n" +
                                        "- छूटा हुआ Backlog: $backlogTopics\n" +
                                        "- लंबित कैलेंडर कार्य: ${tasks.count { !it.completed }}\n" +
                                        "- रोज़ उपलब्ध समय: $dailyCapacityHrs घंटे\n" +
                                        "- अगली परीक्षा: $nextExamLabel\n\n" +
                                        "कृपया दें: 1) सबसे पहले कौन-से High-Weightage टॉपिक उठाएं (80/20 नियम), 2) कम जरूरी क्या छोड़ा जा सकता है, 3) दिन-1 से दिन-7 के छोटे-छोटे 45-मिनट के स्लॉट्स, 4) आज केवल 20 मिनट में शुरुआत करने का पहला कदम।"
                                )
                            },
                            enabled = !aiUiState.universeToolLoading,
                            modifier = Modifier.weight(1.3f).height(48.dp)
                        ) {
                            Text(if (aiUiState.universeToolLoading) "प्लान बन रहा है..." else "कमबैक प्लान बनाएं")
                        }
                        OutlinedButton(
                            onClick = {
                                onAddTaskToCalendar(
                                    CalendarTask(
                                        title = "Study Rescue दिन-1: $backlogTopics".take(100),
                                        category = "TARGET",
                                        subject = "कमबैक प्लान",
                                        dateKey = todayDateKey,
                                        timeLabel = "आज • 45 मिनट आसान शुरुआत",
                                        notes = "AI Study Rescue द्वारा जोड़ा गया Backlog रिकवरी लक्ष्य।"
                                    )
                                )
                                onStatusMessage("Study Rescue दिन-1 का लक्ष्य आपके कैलेंडर में जुड़ गया!")
                            },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("कैलेंडर जोड़ें")
                        }
                    }
                }
            }
        }

        item {
            UniverseAiOutputCard(
                aiUiState = aiUiState,
                defaultNoteTitle = "AI Study Rescue कमबैक प्लान",
                onSaveNote = onSaveNote,
                onStatusMessage = onStatusMessage
            )
        }
    }
}

/**
 * 4. AI Proof of Learning (सच में सीखा या सिर्फ देखा?)
 * 3-Stage Verification: Stage 1 (Explain) -> Stage 2 (Apply) -> Stage 3 (Recall) -> Learning Proof Score!
 */
@Composable
private fun AiProofOfLearningView(
    aiUiState: AiAssistantUiState,
    onRunAi: (String) -> Unit,
    onAddRevisionCard: (String, String, String) -> Unit,
    onSaveNote: (StudyNote) -> Unit,
    onStatusMessage: (String) -> Unit
) {
    var topic by remember { mutableStateOf("") }
    var stage1Explain by remember { mutableStateOf("") }
    var stage2Apply by remember { mutableStateOf("") }
    var stage3Recall by remember { mutableStateOf("") }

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
                    Text("AI Proof of Learning — 3-चरणीय वास्तविक समझ जाँच", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(
                        "वीडियो देखने का अर्थ सीखना नहीं होता। किसी भी पढ़े गए टॉपिक के लिए नीचे 3 छोटे चरण भरें और अपना 'Learning Proof Score (0–100%)' पाएं:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = topic,
                        onValueChange = { topic = it },
                        label = { Text("आज आपने कौन-सा टॉपिक पढ़ा?") },
                        placeholder = { Text("उदा. प्लेट विवर्तनिकी / मौलिक अधिकार / मानसून तंत्र") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = stage1Explain,
                        onValueChange = { stage1Explain = it },
                        label = { Text("चरण 1 (Explain): इसे अपने सरल हिंदी शब्दों में समझाएं") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = stage2Apply,
                        onValueChange = { stage2Apply = it },
                        label = { Text("चरण 2 (Apply): इसका 1 वास्तविक उदाहरण या परीक्षा अनुप्रयोग लिखें") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = stage3Recall,
                        onValueChange = { stage3Recall = it },
                        label = { Text("चरण 3 (Recall): बिना नोट्स देखे 3 प्रमुख तथ्य/तारीख/सूत्र लिखें") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                if (topic.isNotBlank() && stage1Explain.isNotBlank()) {
                                    onRunAi(
                                        "तुम 'AI Proof of Learning' परीक्षक हो। छात्र ने '$topic' पढ़ा है और 3-चरणीय प्रमाण दिया है:\n" +
                                            "चरण 1 (Explain - अपने शब्दों में): $stage1Explain\n" +
                                            "चरण 2 (Apply - अनुप्रयोग/उदाहरण): ${stage2Apply.ifBlank { "नहीं लिखा" }}\n" +
                                            "चरण 3 (Recall - बिना नोट्स प्रमुख तथ्य): ${stage3Recall.ifBlank { "नहीं लिखा" }}\n\n" +
                                            "कृपया शुद्ध हिंदी में मूल्यांकन करें:\n" +
                                            "1. आधिकारिक 'Learning Proof Score': X/100% और स्तर (शुरुआती / अच्छा / पूर्ण निपुण)\n" +
                                            "2. तीनों चरणों में क्या सही रहा और क्या छूट गया या गलत था\n" +
                                            "3. इस टॉपिक को 100% पक्का करने के लिए 1 नया चुनौतीपूर्ण परीक्षा प्रश्न (Apply Test)!"
                                    )
                                } else {
                                    onStatusMessage("कृपया टॉपिक का नाम और चरण-1 की व्याख्या अवश्य लिखें।")
                                }
                            },
                            enabled = !aiUiState.universeToolLoading,
                            modifier = Modifier.weight(1.4f).height(48.dp)
                        ) {
                            Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (aiUiState.universeToolLoading) "जाँच जारी..." else "Learning Proof Score जाँचें")
                        }
                        OutlinedButton(
                            onClick = {
                                if (topic.isNotBlank()) {
                                    onAddRevisionCard(
                                        "Proof Card: $topic",
                                        "व्याख्या: $stage1Explain\nअनुप्रयोग: $stage2Apply\nमुख्य तथ्य: $stage3Recall",
                                        topic
                                    )
                                }
                            },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("रिवीजन कार्ड")
                        }
                    }
                }
            }
        }

        item {
            UniverseAiOutputCard(
                aiUiState = aiUiState,
                defaultNoteTitle = "Proof of Learning: ${topic.take(40)}",
                onSaveNote = onSaveNote,
                onStatusMessage = onStatusMessage
            )
        }
    }
}
