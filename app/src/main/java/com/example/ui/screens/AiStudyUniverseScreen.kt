package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DoNotDisturbOn
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SupervisorAccount
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.TrendingUp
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
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AiUniverseCatalog
import com.example.data.CalendarTask
import com.example.data.PdfLibraryDoc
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
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.ceil

enum class UniverseToolId(val title: String, val subtitleHindi: String, val icon: ImageVector) {
    WEAKNESS_DETECTOR("AI Weakness Detector", "कमज़ोर विषयों की स्वतः पहचान व सुधार", Icons.Default.TrackChanges),
    DEBATE_ROOM("AI Debate Room", "UPSC/इंटरव्यू हिंदी तर्क-वितर्क कक्ष", Icons.Default.Forum),
    PREDICTION_LAB("AI Exam Prediction Lab", "संभावित परीक्षा टॉपिक व प्रवृत्ति विश्लेषण", Icons.Default.TrendingUp),
    TIME_MACHINE("AI Study Time Machine", "2/4/6 घंटे में सिलेबस समाप्ति तिथि गणना", Icons.Default.Schedule),
    EXAM_AUTOPSY("Personal Exam Autopsy", "टेस्ट गलतियों का गहरा पोस्टमॉर्टम विश्लेषण", Icons.Default.Biotech),
    SMART_NOTES_PDF("Smart Notes (PDF से नोट्स)", "PDF या पाठ से अपने-आप हिंदी नोट्स", Icons.Default.PictureAsPdf),
    MIND_MAP("Mind Map Generator", "किसी भी टॉपिक का Visual Mind Map", Icons.Default.AccountTree),
    FORMULA_LAB("Formula Lab", "सूत्र एवं Step-by-Step हिंदी हल", Icons.Default.Calculate),
    CURRENT_AFFAIRS_AI("Current Affairs AI", "समाचार से परीक्षा उपयोगी हिंदी नोट्स", Icons.Default.Newspaper),
    DAILY_MISSION("Daily Mission", "रोज़ का व्यक्तिगत Target व चेकलिस्ट", Icons.Default.Flag),
    OFFLINE_LIBRARY("Offline Library", "डाउनलोड सामग्री बिना इंटरनेट पढ़ें", Icons.Default.CloudOff),
    DOUBT_HISTORY("AI Doubt History", "पुराने सभी Doubts व उत्तरों का रिकॉर्ड", Icons.Default.History),
    PROGRESS_CERTIFICATE("Progress Certificate", "विषय पूरा करने पर उपलब्धि प्रमाणपत्र", Icons.Default.EmojiEvents),
    PARENT_MENTOR("Parent/Mentor Dashboard", "अनुमति से अभिभावक/मेंटर प्रगति रिपोर्ट", Icons.Default.SupervisorAccount)
}

/**
 * Project: AI Study Universe — Complete Hindi-teaching AI Super Hub.
 * Labels clearly match every requested Universe feature while ALL instruction & output is in Hindi.
 */
@Composable
fun AiStudyUniverseScreen(
    profile: UserProfile?,
    aiUiState: AiAssistantUiState,
    sessions: List<StudySession>,
    attempts: List<TestAttempt>,
    notes: List<StudyNote>,
    savedItems: List<SavedLearningItem>,
    revisionCards: List<RevisionCard>,
    pdfDocs: List<PdfLibraryDoc>,
    tasks: List<CalendarTask>,
    todayDateKey: String,
    onRunUniverseTool: (toolTitle: String, prompt: String, bitmap: Bitmap?) -> Unit,
    onClearUniverseOutput: () -> Unit,
    onGenerateMindMap: (String) -> Unit,
    onStartDebate: (topic: String, stance: String) -> Unit,
    onSubmitDebateTurn: (String) -> Unit,
    onSaveNote: (StudyNote) -> Unit,
    onExportOfflineBackup: () -> Unit,
    onOpenNeverForget: () -> Unit,
    onOpenAiStudyOs: () -> Unit,
    onOpenPersonalTeacher: () -> Unit,
    onOpenPdfLibrary: () -> Unit,
    onOpenAnswerWriting: () -> Unit,
    onOpenExamSimulator: () -> Unit,
    onOpenMapPractice: () -> Unit,
    onOpenStudyLock: () -> Unit,
    onOpenNewspapers: () -> Unit,
    onOpenLanguageSettings: () -> Unit,
    onStatusMessage: (String) -> Unit
) {
    var activeTool by remember { mutableStateOf<UniverseToolId?>(null) }

    BackHandler(enabled = activeTool != null) {
        onClearUniverseOutput()
        activeTool = null
    }

    if (activeTool != null) {
        val tool = activeTool!!
        Column(modifier = Modifier.fillMaxSize()) {
            Surface(
                color = CosmicIndigo,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        onClearUniverseOutput()
                        activeTool = null
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "वापस जाएं", tint = Color.White)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tool.title, style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
                        Text(tool.subtitleHindi, style = MaterialTheme.typography.labelSmall, color = GoldBright)
                    }
                }
            }

            when (tool) {
                UniverseToolId.WEAKNESS_DETECTOR -> WeaknessDetectorToolView(
                    attempts = attempts,
                    sessions = sessions,
                    aiUiState = aiUiState,
                    onRunTool = { prompt -> onRunUniverseTool("AI Weakness Detector", prompt, null) },
                    onSaveNote = onSaveNote,
                    onStatusMessage = onStatusMessage
                )
                UniverseToolId.DEBATE_ROOM -> AiDebateRoomToolView(
                    aiUiState = aiUiState,
                    onStartDebate = onStartDebate,
                    onSubmitTurn = onSubmitDebateTurn
                )
                UniverseToolId.PREDICTION_LAB -> ExamPredictionLabToolView(
                    aiUiState = aiUiState,
                    onRunTool = { prompt -> onRunUniverseTool("AI Exam Prediction Lab", prompt, null) },
                    onSaveNote = onSaveNote,
                    onStatusMessage = onStatusMessage
                )
                UniverseToolId.TIME_MACHINE -> StudyTimeMachineToolView(
                    profile = profile,
                    sessions = sessions,
                    attempts = attempts,
                    tasks = tasks,
                    aiUiState = aiUiState,
                    onRunTool = { prompt -> onRunUniverseTool("AI Study Time Machine", prompt, null) }
                )
                UniverseToolId.EXAM_AUTOPSY -> ExamAutopsyToolView(
                    attempts = attempts,
                    aiUiState = aiUiState,
                    onRunTool = { prompt -> onRunUniverseTool("Personal Exam Autopsy", prompt, null) },
                    onSaveNote = onSaveNote,
                    onStatusMessage = onStatusMessage
                )
                else -> AiUniverseSecondaryToolHost(
                    tool = tool,
                    profile = profile,
                    aiUiState = aiUiState,
                    sessions = sessions,
                    attempts = attempts,
                    notes = notes,
                    savedItems = savedItems,
                    revisionCards = revisionCards,
                    pdfDocs = pdfDocs,
                    todayDateKey = todayDateKey,
                    onRunUniverseTool = onRunUniverseTool,
                    onGenerateMindMap = onGenerateMindMap,
                    onSaveNote = onSaveNote,
                    onExportOfflineBackup = onExportOfflineBackup,
                    onOpenPersonalTeacher = onOpenPersonalTeacher,
                    onStatusMessage = onStatusMessage
                )
            }
        }
        return
    }

    // Main Project: AI Study Universe Hub
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("ai_study_universe_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Luxury Cosmic Hero Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(CosmicIndigo, CosmicViolet, CosmicTeal)))
                    .padding(18.dp)
            ) {
                Column {
                    InfoBadge(
                        label = "PROJECT: AI STUDY UNIVERSE",
                        containerColor = GoldBright.copy(alpha = 0.22f),
                        contentColor = GoldBright,
                        icon = Icons.Default.AutoAwesome
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "संपूर्ण हिंदी AI अध्ययन ब्रह्मांड",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "सभी प्रीमियम टूल्स अंग्रेज़ी/हिंदी नामों के साथ — परंतु संपूर्ण शिक्षण, नोट्स, हल, डिबेट और मार्गदर्शन शुद्ध हिंदी में।",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }

        // Flagship Highlight 1: AI Study Operating System (8 Innovations + Student SOS)
        item {
            Card(
                onClick = onOpenAiStudyOs,
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = NavyDeep),
                border = BorderStroke(1.5.dp, GoldBright),
                modifier = Modifier.fillMaxWidth().testTag("universe_ai_study_os_card")
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    InfoBadge(
                        label = "NEW • AI STUDY OPERATING SYSTEM",
                        containerColor = GoldBright.copy(alpha = 0.2f),
                        contentColor = GoldBright,
                        icon = Icons.Default.AutoAwesome
                    )
                    Text(
                        text = "AI Study OS: Shadow • Stuck Detector • Study Rescue • Proof of Learning",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Reality Timetable • Offline Study Brain (0 MB ऑडियो) • 7-चरण Doubt-to-Mastery • Student SOS",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }

        // Flagship Highlight: AI Never Forget Learning System
        item {
            Card(
                onClick = onOpenNeverForget,
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                border = BorderStroke(1.5.dp, GoldBright),
                modifier = Modifier.fillMaxWidth().testTag("universe_never_forget_card")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CosmicIndigo,
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Psychology, contentDescription = null, tint = GoldBright, modifier = Modifier.size(28.dp))
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "AI Never Forget Learning System",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = "AI Memory System • Spaced Repetition • Active Recall • Auto Flashcards • भूलने से पहले रिमाइंडर • कमज़ोर टॉपिक अभ्यास",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        // Section 1: Core AI Engines
        item {
            UniverseSectionTitle("1. कोर AI शिक्षक, लाइब्रेरी व परीक्षा सिम्युलेटर")
        }
        item {
            UniverseTwoColumnGrid(
                items = listOf(
                    UniverseCardSpec("AI Personal Teacher", "हिंदी में 24×7 AI शिक्षक व वॉइस", Icons.Default.AutoAwesome, CosmicViolet, onOpenPersonalTeacher),
                    UniverseCardSpec("Ask Your Book – AI Library", "PDF पुस्तक अपलोड कर प्रश्न पूछें", Icons.Default.MenuBook, NavyDeep, onOpenPdfLibrary),
                    UniverseCardSpec("AI Answer Writing Checker", "बहु-उत्तर + PYQ + AI प्रश्न निर्माता", Icons.Default.RateReview, StudySuccess, onOpenAnswerWriting),
                    UniverseCardSpec("Real Exam Simulator", "निगेटिव मार्किंग व टाइमर मॉक टेस्ट", Icons.Default.Quiz, LiveCrimson, onOpenExamSimulator),
                    UniverseCardSpec("AI Weakness Detector", "कमज़ोर विषयों की स्वतः पहचान", Icons.Default.TrackChanges, CosmicTeal) { activeTool = UniverseToolId.WEAKNESS_DETECTOR },
                    UniverseCardSpec("Personal Exam Autopsy", "परीक्षा गलतियों का पोस्टमॉर्टम", Icons.Default.Biotech, NavyDeep) { activeTool = UniverseToolId.EXAM_AUTOPSY }
                )
            )
        }

        // Section 2: Next-Gen AI Study Labs
        item {
            UniverseSectionTitle("2. AI प्रयोगशालाएँ (Time Machine, Debate, Prediction, Mind Map)")
        }
        item {
            UniverseTwoColumnGrid(
                items = listOf(
                    UniverseCardSpec("AI Study Time Machine", "2/4/6 घंटे में सिलेबस तिथि + Backlog", Icons.Default.Schedule, CosmicIndigo) { activeTool = UniverseToolId.TIME_MACHINE },
                    UniverseCardSpec("AI Debate Room", "UPSC/इंटरव्यू हिंदी डिबेट अभ्यास", Icons.Default.Forum, CosmicViolet) { activeTool = UniverseToolId.DEBATE_ROOM },
                    UniverseCardSpec("AI Exam Prediction Lab", "संभावित टॉपिक व परीक्षा प्रवृत्ति", Icons.Default.TrendingUp, AtlasTeal) { activeTool = UniverseToolId.PREDICTION_LAB },
                    UniverseCardSpec("Mind Map Generator", "टॉपिक का Visual Mind Map (हिंदी)", Icons.Default.AccountTree, StudySuccess) { activeTool = UniverseToolId.MIND_MAP },
                    UniverseCardSpec("Smart Notes (PDF से)", "PDF/पाठ से अपने-आप हिंदी नोट्स", Icons.Default.PictureAsPdf, NavyDeep) { activeTool = UniverseToolId.SMART_NOTES_PDF },
                    UniverseCardSpec("Formula Lab", "फॉर्मूला व Step-by-Step हिंदी हल", Icons.Default.Calculate, CosmicTeal) { activeTool = UniverseToolId.FORMULA_LAB }
                )
            )
        }

        // Section 3: Geography, Newspapers, Mission & Productivity
        item {
            UniverseSectionTitle("3. मानचित्र, अख़बार AI, फोकस लॉक व प्रमाणपत्र")
        }
        item {
            UniverseTwoColumnGrid(
                items = listOf(
                    UniverseCardSpec("Map Practice", "भूगोल के लिए Interactive Maps", Icons.Default.Map, StudySuccess, onOpenMapPractice),
                    UniverseCardSpec("Current Affairs AI", "समाचार से परीक्षा उपयोगी हिंदी नोट्स", Icons.Default.Newspaper, CosmicIndigo) { activeTool = UniverseToolId.CURRENT_AFFAIRS_AI },
                    UniverseCardSpec("दैनिक अख़बार व घटना चक्र", "The Hindu, अमर उजाला, जागरण, घटना चक्र", Icons.Default.Newspaper, LiveCrimson, onOpenNewspapers),
                    UniverseCardSpec("Daily Mission", "रोज़ का व्यक्तिगत अध्ययन Target", Icons.Default.Flag, AtlasTeal) { activeTool = UniverseToolId.DAILY_MISSION },
                    UniverseCardSpec("Study Lock", "Focus Mode और Distraction Control", Icons.Default.DoNotDisturbOn, CosmicViolet, onOpenStudyLock),
                    UniverseCardSpec("Offline Library", "डाउनलोड सामग्री बिना इंटरनेट पढ़ें", Icons.Default.CloudOff, NavyDeep) { activeTool = UniverseToolId.OFFLINE_LIBRARY },
                    UniverseCardSpec("AI Doubt History", "पुराने सभी Doubts का रिकॉर्ड", Icons.Default.History, CosmicTeal) { activeTool = UniverseToolId.DOUBT_HISTORY },
                    UniverseCardSpec("Progress Certificate", "विषय पूरा करने पर प्रमाणपत्र", Icons.Default.EmojiEvents, GoldBright) { activeTool = UniverseToolId.PROGRESS_CERTIFICATE },
                    UniverseCardSpec("Multi-language", "हिंदी, English व अन्य भाषा सेटिंग्स", Icons.Default.Language, NavyDeep, onOpenLanguageSettings),
                    UniverseCardSpec("Parent/Mentor Dashboard", "अनुमति से अभिभावक प्रगति रिपोर्ट", Icons.Default.SupervisorAccount, StudySuccess) { activeTool = UniverseToolId.PARENT_MENTOR }
                )
            )
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

private data class UniverseCardSpec(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val onClick: () -> Unit
)

@Composable
private fun UniverseSectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
private fun UniverseTwoColumnGrid(items: List<UniverseCardSpec>) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowItems.forEach { spec ->
                    Card(
                        onClick = spec.onClick,
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("universe_tile_${spec.title.lowercase().replace(" ", "_")}")
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = spec.accent.copy(alpha = 0.14f),
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(spec.icon, contentDescription = spec.title, tint = spec.accent, modifier = Modifier.size(20.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = spec.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = spec.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun WeaknessDetectorToolView(
    attempts: List<TestAttempt>,
    sessions: List<StudySession>,
    aiUiState: AiAssistantUiState,
    onRunTool: (String) -> Unit,
    onSaveNote: (StudyNote) -> Unit,
    onStatusMessage: (String) -> Unit
) {
    val weakTopics = attempts.flatMap { it.weakTopics }.groupingBy { it }.eachCount().entries.sortedByDescending { it.value }
    val avgAccuracy = if (attempts.isEmpty()) 0 else attempts.map { it.accuracyPercent }.average().toInt()
    val subjectMinutes = sessions.groupBy { it.subject }.mapValues { (_, list) -> list.sumOf { it.focusSeconds } / 60L }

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
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("डेटा आधारित कमज़ोरी रिपोर्ट", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("कुल टेस्ट: ${attempts.size} • औसत शुद्धता: $avgAccuracy% • अध्ययन सत्र: ${sessions.size}", style = MaterialTheme.typography.bodySmall)
                    if (weakTopics.isNotEmpty()) {
                        Text("सबसे कमज़ोर टॉपिक: ${weakTopics.take(5).joinToString { "${it.key} (${it.value})" }}", style = MaterialTheme.typography.bodySmall, color = LiveCrimson)
                    } else {
                        Text("टेस्ट दें ताकि सिस्टम आपके कमज़ोर टॉपिक स्वतः पकड़ सके, या नीचे AI गहन विश्लेषण चलाएं।", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Button(
                        onClick = {
                            onRunTool(
                                "मेरे अध्ययन प्रदर्शन का AI Weakness Detector विश्लेषण हिंदी में करें:\n" +
                                    "कुल मॉक टेस्ट: ${attempts.size}, औसत सटीकता: $avgAccuracy%\n" +
                                    "कमज़ोर टॉपिक: ${weakTopics.take(6).joinToString { it.key }.ifBlank { "भूगोल मॉडल, संविधान अनुच्छेद, CSAT" }}\n" +
                                    "विषयवार समय (मिनट): ${subjectMinutes.entries.joinToString { "${it.key}: ${it.value}m" }.ifBlank { "अभी शुरुआती सत्र" }}\n" +
                                    "कृपया बताएं: 1) शीर्ष 3 कमज़ोर क्षेत्र, 2) 7-दिवसीय सुधार कार्ययोजना, 3) किन विषयों पर रोज़ 15 मिनट Active Recall करना चाहिए।"
                            )
                        },
                        enabled = !aiUiState.universeToolLoading,
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        if (aiUiState.universeToolLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("AI विश्लेषण जारी...")
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("AI कमज़ोरी व सुधार रिपोर्ट बनाएं")
                        }
                    }
                }
            }
        }
        item {
            UniverseAiOutputCard(
                aiUiState = aiUiState,
                defaultNoteTitle = "AI Weakness Detector रिपोर्ट",
                onSaveNote = onSaveNote,
                onStatusMessage = onStatusMessage
            )
        }
    }
}

@Composable
private fun AiDebateRoomToolView(
    aiUiState: AiAssistantUiState,
    onStartDebate: (String, String) -> Unit,
    onSubmitTurn: (String) -> Unit
) {
    var selectedMotion by remember { mutableStateOf(AiUniverseCatalog.debateRoomMotions.first()) }
    var customMotion by remember { mutableStateOf("") }
    var selectedStance by remember { mutableStateOf("पक्ष में (For)") }
    var argumentInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("UPSC / इंटरव्यू हिंदी डिबेट विषय चुनें:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(AiUniverseCatalog.debateRoomMotions) { m ->
                            FilterChip(
                                selected = selectedMotion == m,
                                onClick = { selectedMotion = m },
                                label = { Text(m.take(36) + "...") }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = customMotion,
                        onValueChange = { customMotion = it },
                        label = { Text("या अपना कस्टम डिबेट विषय लिखें (हिंदी में)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("पक्ष में (For)", "विपक्ष में (Against)", "संतुलित (UPSC इंटरव्यू)").forEach { st ->
                            FilterChip(
                                selected = selectedStance == st,
                                onClick = { selectedStance = st },
                                label = { Text(st) }
                            )
                        }
                    }
                    Button(
                        onClick = {
                            val finalTopic = customMotion.trim().ifBlank { selectedMotion }
                            onStartDebate(finalTopic, selectedStance)
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("नई हिंदी डिबेट शुरू करें")
                    }
                }
            }
        }

        items(aiUiState.debateMessages, key = { it.id }) { msg ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (msg.isUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "${msg.speaker} • ${msg.timestampLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(msg.text, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        if (aiUiState.debateMessages.isNotEmpty()) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = argumentInput,
                        onValueChange = { argumentInput = it },
                        label = { Text("अपना तर्क हिंदी में लिखें...") },
                        minLines = 2,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            if (argumentInput.isNotBlank()) {
                                onSubmitTurn(argumentInput)
                                argumentInput = ""
                            }
                        },
                        enabled = !aiUiState.isDebating,
                        modifier = Modifier.height(52.dp)
                    ) {
                        if (aiUiState.isDebating) CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                        else Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "तर्क भेजें")
                    }
                }
            }
        }
    }
}

@Composable
private fun ExamPredictionLabToolView(
    aiUiState: AiAssistantUiState,
    onRunTool: (String) -> Unit,
    onSaveNote: (StudyNote) -> Unit,
    onStatusMessage: (String) -> Unit
) {
    val exams = listOf("UPSC Prelims", "UPSC Mains", "UGC NET/JRF भूगोल", "MA भूगोल", "UPPCS", "RRB")
    var selectedExam by remember { mutableStateOf(exams.first()) }
    var focusSubject by remember { mutableStateOf("भूगोल, पर्यावरण एवं करेंट अफेयर्स") }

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
                    Text("AI Exam Prediction Lab (परीक्षा प्रवृत्ति व संभावित प्रश्न)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(exams) { ex ->
                            FilterChip(selected = selectedExam == ex, onClick = { selectedExam = ex }, label = { Text(ex) })
                        }
                    }
                    OutlinedTextField(
                        value = focusSubject,
                        onValueChange = { focusSubject = it },
                        label = { Text("विषय / पेपर चुनें") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onRunTool(
                                "परीक्षा: $selectedExam, विषय: $focusSubject के लिए AI Exam Prediction Lab विश्लेषण शुद्ध हिंदी में तैयार करें:\n" +
                                    "1. आगामी परीक्षा हेतु उच्च-संभावना (High-Weightage) वाले 8 प्रमुख टॉपिक और उनका कारण\n" +
                                    "2. समसामयिक घटनाओं से जुड़े 4 संभावित विषय\n" +
                                    "3. 5 उच्च-स्तरीय संभावित अभ्यास प्रश्न (स्पष्ट नोट सहित कि ये AI अभ्यास प्रश्न हैं, लीक या वास्तविक पेपर नहीं)"
                            )
                        },
                        enabled = !aiUiState.universeToolLoading,
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        if (aiUiState.universeToolLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("प्रवृत्ति विश्लेषण जारी...")
                        } else {
                            Icon(Icons.Default.TrendingUp, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("संभावित टॉपिक व प्रश्न तैयार करें")
                        }
                    }
                }
            }
        }
        item {
            UniverseAiOutputCard(
                aiUiState = aiUiState,
                defaultNoteTitle = "AI Prediction Lab: $selectedExam",
                onSaveNote = onSaveNote,
                onStatusMessage = onStatusMessage
            )
        }
    }
}

@Composable
private fun StudyTimeMachineToolView(
    profile: UserProfile?,
    sessions: List<StudySession>,
    attempts: List<TestAttempt>,
    tasks: List<CalendarTask>,
    aiUiState: AiAssistantUiState,
    onRunTool: (String) -> Unit
) {
    var completedPercent by remember { mutableFloatStateOf(30f) }
    var totalSyllabusHours by remember { mutableFloatStateOf(420f) }
    var revisionCycles by remember { mutableIntStateOf(2) }
    var plannedMocks by remember { mutableIntStateOf(20) }
    var backlogChapters by remember { mutableIntStateOf(tasks.count { !it.completed }.coerceAtLeast(5)) }

    val avgAccuracy = if (attempts.isEmpty()) 65 else attempts.map { it.accuracyPercent }.average().toInt()
    val speedFactor = when {
        avgAccuracy >= 75 -> 0.92
        avgAccuracy >= 55 -> 1.0
        else -> 1.15
    }

    val remainingCoreHours = totalSyllabusHours * ((100f - completedPercent) / 100f) * speedFactor
    val revisionHours = totalSyllabusHours * 0.22 * revisionCycles
    val mockTestHours = plannedMocks * 3.0 // 2h test + 1h analysis
    val backlogHours = backlogChapters * 2.0
    val grandTotalHours = (remainingCoreHours + revisionHours + mockTestHours + backlogHours).coerceAtLeast(10.0)

    fun projectDateForDailyHours(dailyHrs: Int): Pair<Int, String> {
        val days = ceil(grandTotalHours / dailyHrs.toDouble()).toInt().coerceAtLeast(1)
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, days)
        val fmt = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)
        return days to fmt.format(cal.time)
    }

    val scenarios = listOf(2, 4, 6, 8, (profile?.dailyTargetHours?.toInt() ?: 12).coerceIn(10, 16))
        .distinct()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("AI Study Time Machine (सिलेबस पूर्णता भविष्यवाणी)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(
                        "आपके वर्तमान प्रदर्शन (औसत शुद्धता: $avgAccuracy%), शेष सिलेबस, Revision, Mock Test और Backlog के आधार पर देखें कि रोज़ 2, 4 या 6 घंटे पढ़ने पर सिलेबस किस तारीख को पूरा होगा:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text("पूर्ण पाठ्यक्रम: ${completedPercent.toInt()}% (कुल सिलेबस भार: ${totalSyllabusHours.toInt()} घंटे)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Slider(value = completedPercent, onValueChange = { completedPercent = it }, valueRange = 0f..90f)

                    Text("Revision चक्र: $revisionCycles बार (${revisionHours.toInt()} घं) • Mock Tests: $plannedMocks (${mockTestHours.toInt()} घं) • Backlog अध्याय: $backlogChapters (${backlogHours.toInt()} घं)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = revisionCycles == 1, onClick = { revisionCycles = 1 }, label = { Text("1x रिवीजन") })
                        FilterChip(selected = revisionCycles == 2, onClick = { revisionCycles = 2 }, label = { Text("2x रिवीजन") })
                        FilterChip(selected = revisionCycles == 3, onClick = { revisionCycles = 3 }, label = { Text("3x रिवीजन") })
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = plannedMocks == 10, onClick = { plannedMocks = 10 }, label = { Text("10 मॉक") })
                        FilterChip(selected = plannedMocks == 20, onClick = { plannedMocks = 20 }, label = { Text("20 मॉक") })
                        FilterChip(selected = plannedMocks == 40, onClick = { plannedMocks = 40 }, label = { Text("40 मॉक") })
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { if (backlogChapters > 0) backlogChapters-- }) { Text("- Backlog") }
                        OutlinedButton(onClick = { backlogChapters++ }) { Text("+ Backlog ($backlogChapters)") }
                    }
                }
            }
        }

        // Side-by-side 2h, 4h, 6h, 8h, Target Hours Projection Cards
        items(scenarios) { hrs ->
            val (daysNeeded, targetDateStr) = projectDateForDailyHours(hrs)
            val isRecommended = hrs == 6 || hrs >= 8
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isRecommended) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(1.dp, if (isRecommended) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "यदि रोज़ $hrs घंटे पढ़ें",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "कुल आवश्यक समय: ${grandTotalHours.toInt()} घंटे ($daysNeeded दिन) — सिलेबस + रिवीजन + मॉक + बैकलॉग सहित",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isRecommended) StudySuccess else NavyDeep
                    ) {
                        Text(
                            text = targetDateStr,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        item {
            Button(
                onClick = {
                    val (d2, dt2) = projectDateForDailyHours(2)
                    val (d4, dt4) = projectDateForDailyHours(4)
                    val (d6, dt6) = projectDateForDailyHours(6)
                    onRunTool(
                        "AI Study Time Machine रणनीति (हिंदी में):\n" +
                            "लक्ष्य परीक्षा: ${profile?.examGoal ?: "UPSC / UGC NET भूगोल"}\n" +
                            "पूर्ण पाठ्यक्रम: ${completedPercent.toInt()}%, शेष भार (रिवीजन+मॉक+बैकलॉग सहित): ${grandTotalHours.toInt()} घंटे\n" +
                            "• 2 घंटे/दिन → $dt2 ($d2 दिन)\n• 4 घंटे/दिन → $dt4 ($d4 दिन)\n• 6 घंटे/दिन → $dt6 ($d6 दिन)\n" +
                            "• वर्तमान बैक-लॉग अध्याय: $backlogChapters, मॉक टेस्ट: $plannedMocks, रिवीजन चक्र: $revisionCycles\n" +
                            "कृपया इस छात्र के लिए बैक-लॉग समाप्ति, रिवीजन समायोजन और समय बचाने की सटीक हिंदी रणनीति बताएं।"
                    )
                },
                enabled = !aiUiState.universeToolLoading,
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                if (aiUiState.universeToolLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("AI रणनीति तैयार हो रही...")
                } else {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("AI समय-बचत व Backlog रोडमैप पाएं")
                }
            }
        }

        item {
            UniverseAiOutputCard(
                aiUiState = aiUiState,
                defaultNoteTitle = "AI Study Time Machine रोडमैप",
                onSaveNote = {},
                onStatusMessage = {}
            )
        }
    }
}

@Composable
private fun ExamAutopsyToolView(
    attempts: List<TestAttempt>,
    aiUiState: AiAssistantUiState,
    onRunTool: (String) -> Unit,
    onSaveNote: (StudyNote) -> Unit,
    onStatusMessage: (String) -> Unit
) {
    val totalCorrect = attempts.sumOf { it.correctCount }
    val totalWrong = attempts.sumOf { it.incorrectCount }
    val totalSkipped = attempts.sumOf { it.unansweredCount }
    val negLoss = attempts.sumOf { it.incorrectCount * it.negativeMarking }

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
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Personal Exam Autopsy (परीक्षा पोस्टमॉर्टम)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("सही उत्तर: $totalCorrect • गलत उत्तर: $totalWrong • छोड़े गए: $totalSkipped", style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = "निगेटिव मार्किंग से कुल अंक नुकसान: -${String.format(Locale.US, "%.2f", negLoss)} अंक",
                        style = MaterialTheme.typography.labelLarge,
                        color = LiveCrimson,
                        fontWeight = FontWeight.Bold
                    )
                    Button(
                        onClick = {
                            val recent = attempts.take(5).joinToString("\n") {
                                "- ${it.testTitle}: सही ${it.correctCount}, गलत ${it.incorrectCount}, शुद्धता ${it.accuracyPercent}%, कमज़ोर: ${it.weakTopics.joinToString()}"
                            }
                            onRunTool(
                                "मेरे मॉक टेस्ट इतिहास का गहरा 'Personal Exam Autopsy' हिंदी में करें:\n" +
                                    "कुल सही: $totalCorrect, कुल गलत: $totalWrong, निगेटिव मार्किंग हानि: ${String.format(Locale.US, "%.2f", negLoss)} अंक\n" +
                                    "हालिया टेस्ट:\n${recent.ifBlank { "अभी शुरुआती चरण — UPSC/NET प्रारंभिक परीक्षा में सामान्य त्रुटियों पर मार्गदर्शन दें" }}\n" +
                                    "कृपया स्पष्ट करें: 1) निगेटिव मार्किंग कैसे आधी करें, 2) तुक्का बनाम तार्किक विकल्प उन्मूलन नियम, 3) समय प्रबंधन सुधार।"
                            )
                        },
                        enabled = !aiUiState.universeToolLoading,
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        if (aiUiState.universeToolLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("पोस्टमॉर्टम जारी...")
                        } else {
                            Icon(Icons.Default.Biotech, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("AI Exam Autopsy रिपोर्ट बनाएं")
                        }
                    }
                }
            }
        }
        item {
            UniverseAiOutputCard(
                aiUiState = aiUiState,
                defaultNoteTitle = "Personal Exam Autopsy रिपोर्ट",
                onSaveNote = onSaveNote,
                onStatusMessage = onStatusMessage
            )
        }
    }
}

@Composable
internal fun UniverseAiOutputCard(
    aiUiState: AiAssistantUiState,
    defaultNoteTitle: String,
    onSaveNote: (StudyNote) -> Unit,
    onStatusMessage: (String) -> Unit
) {
    if (!aiUiState.universeToolError.isNullOrBlank()) {
        Surface(
            color = MaterialTheme.colorScheme.errorContainer,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = aiUiState.universeToolError,
                color = MaterialTheme.colorScheme.onErrorContainer,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(12.dp)
            )
        }
    }

    val output = aiUiState.universeToolOutput
    if (!output.isNullOrBlank()) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, StudySuccess.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = aiUiState.universeToolTitle.ifBlank { defaultNoteTitle },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(text = output, style = MaterialTheme.typography.bodyMedium)
                OutlinedButton(
                    onClick = {
                        onSaveNote(
                            StudyNote(
                                title = defaultNoteTitle,
                                content = output,
                                folder = "AI Study Universe",
                                topic = aiUiState.universeToolTitle.ifBlank { "AI विश्लेषण" },
                                bookmarked = true
                            )
                        )
                        onStatusMessage("AI रिपोर्ट नोटपैड में सेव हो गई!")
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
