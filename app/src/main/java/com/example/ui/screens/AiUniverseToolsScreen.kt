package com.example.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.AiUniverseCatalog
import com.example.data.PdfLibraryDoc
import com.example.data.PdfNoteExporter
import com.example.data.RevisionCard
import com.example.data.SavedLearningItem
import com.example.data.StudyNote
import com.example.data.StudySession
import com.example.data.TestAttempt
import com.example.data.UserProfile
import com.example.data.YouTubeFeedService
import com.example.ui.components.InfoBadge
import com.example.ui.components.formatSecondsToHindiDuration
import com.example.ui.theme.AtlasTeal
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CosmicIndigo
import com.example.ui.theme.CosmicTeal
import com.example.ui.theme.CosmicViolet
import com.example.ui.theme.GoldBright
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.StudySuccess
import com.example.viewmodel.AiAssistantUiState

/**
 * Secondary interactive tools inside Project: AI Study Universe:
 * Smart Notes PDF, Mind Map Generator, Formula Lab, Current Affairs AI,
 * Daily Mission, Offline Library, AI Doubt History, Progress Certificate, Parent/Mentor Dashboard.
 */
@Composable
fun AiUniverseSecondaryToolHost(
    tool: UniverseToolId,
    profile: UserProfile?,
    aiUiState: AiAssistantUiState,
    sessions: List<StudySession>,
    attempts: List<TestAttempt>,
    notes: List<StudyNote>,
    savedItems: List<SavedLearningItem>,
    revisionCards: List<RevisionCard>,
    pdfDocs: List<PdfLibraryDoc>,
    todayDateKey: String,
    onRunUniverseTool: (toolTitle: String, prompt: String, bitmap: Bitmap?) -> Unit,
    onGenerateMindMap: (String) -> Unit,
    onSaveNote: (StudyNote) -> Unit,
    onExportOfflineBackup: () -> Unit,
    onOpenPersonalTeacher: () -> Unit,
    onStatusMessage: (String) -> Unit
) {
    when (tool) {
        UniverseToolId.SMART_NOTES_PDF -> SmartNotesPdfToolView(aiUiState, onRunUniverseTool, onSaveNote, onStatusMessage)
        UniverseToolId.MIND_MAP -> MindMapGeneratorToolView(aiUiState, onGenerateMindMap, onSaveNote, onStatusMessage)
        UniverseToolId.FORMULA_LAB -> FormulaLabToolView(aiUiState, onRunUniverseTool, onSaveNote, onStatusMessage)
        UniverseToolId.CURRENT_AFFAIRS_AI -> CurrentAffairsAiToolView(aiUiState, onRunUniverseTool, onSaveNote, onStatusMessage)
        UniverseToolId.DAILY_MISSION -> DailyMissionToolView(profile, sessions, revisionCards, todayDateKey)
        UniverseToolId.OFFLINE_LIBRARY -> OfflineLibraryToolView(notes, savedItems, revisionCards, pdfDocs, onExportOfflineBackup)
        UniverseToolId.DOUBT_HISTORY -> AiDoubtHistoryToolView(aiUiState, onSaveNote, onOpenPersonalTeacher, onStatusMessage)
        UniverseToolId.PROGRESS_CERTIFICATE -> ProgressCertificateToolView(profile, sessions, attempts, notes, todayDateKey, onStatusMessage)
        UniverseToolId.PARENT_MENTOR -> ParentMentorDashboardToolView(profile, sessions, attempts, revisionCards, todayDateKey, onStatusMessage)
        else -> Unit
    }
}

@Composable
private fun SmartNotesPdfToolView(
    aiUiState: AiAssistantUiState,
    onRunUniverseTool: (String, String, Bitmap?) -> Unit,
    onSaveNote: (StudyNote) -> Unit,
    onStatusMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var rawText by remember { mutableStateOf("") }
    var selectedPdfName by remember { mutableStateOf<String?>(null) }
    var renderedPageBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val pdfPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                    PdfRenderer(pfd).use { renderer ->
                        if (renderer.pageCount > 0) {
                            renderer.openPage(0).use { page ->
                                val bmp = Bitmap.createBitmap(
                                    (page.width * 1.5f).toInt().coerceAtMost(1400),
                                    (page.height * 1.5f).toInt().coerceAtMost(1800),
                                    Bitmap.Config.ARGB_8888
                                )
                                val canvas = Canvas(bmp)
                                canvas.drawColor(android.graphics.Color.WHITE)
                                page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                                renderedPageBitmap = bmp
                                selectedPdfName = "चयनित PDF (पृष्ठ 1/${renderer.pageCount})"
                                onStatusMessage("PDF पृष्ठ लोड हुआ! अब 'AI हिंदी स्मार्ट नोट्स बनाएं' दबाएं।")
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                onStatusMessage("PDF पढ़ने में त्रुटि: ${e.localizedMessage ?: "अमान्य फ़ाइल"}")
            }
        }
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
                    Text("Smart Notes: PDF से अपने-आप हिंदी नोट्स", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    OutlinedButton(
                        onClick = { pdfPicker.launch(arrayOf("application/pdf")) },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(selectedPdfName ?: "फ़ोन से PDF चुनें (NCERT / IGNOU / नोट्स)")
                    }
                    OutlinedTextField(
                        value = rawText,
                        onValueChange = { rawText = it },
                        label = { Text("या किसी अध्याय का पाठ यहाँ पेस्ट करें") },
                        minLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            if (renderedPageBitmap == null && rawText.isBlank()) {
                                onStatusMessage("कृपया PDF चुनें या पाठ लिखें।")
                            } else {
                                onRunUniverseTool(
                                    "Smart Notes (PDF से हिंदी नोट्स)",
                                    "संलग्न PDF पृष्ठ या पाठ से परीक्षा-उपयोगी संरचित हिंदी स्मार्ट नोट्स बनाएं:\n1. शीर्षक व मुख्य सार\n2. बुलेट पॉइंट मुख्य तथ्य\n3. महत्वपूर्ण परिभाषाएँ\n4. 3 संभावित परीक्षा प्रश्न व उत्तर\n\nपाठ: ${rawText.take(6000)}",
                                    renderedPageBitmap
                                )
                            }
                        },
                        enabled = !aiUiState.universeToolLoading,
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        if (aiUiState.universeToolLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("स्मार्ट नोट्स बन रहे हैं...")
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("AI हिंदी स्मार्ट नोट्स बनाएं")
                        }
                    }
                }
            }
        }
        item {
            UniverseAiOutputCard(aiUiState, "Smart Notes (PDF सारांश)", onSaveNote, onStatusMessage)
        }
    }
}

@Composable
private fun MindMapGeneratorToolView(
    aiUiState: AiAssistantUiState,
    onGenerateMindMap: (String) -> Unit,
    onSaveNote: (StudyNote) -> Unit,
    onStatusMessage: (String) -> Unit
) {
    var topicInput by remember { mutableStateOf("भारतीय मानसून तंत्र") }
    val branchColors = listOf(CosmicIndigo, AtlasTeal, CosmicViolet, StudySuccess, NavyDeep, Color(0xFFB45309))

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
                    Text("Mind Map Generator (टॉपिक का Visual Map)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("भारतीय मानसून तंत्र", "प्लेट विवर्तनिकी", "मौलिक अधिकार", "हिमालय का विभाजन", "हरित क्रांति")) { p ->
                            FilterChip(selected = topicInput == p, onClick = { topicInput = p }, label = { Text(p) })
                        }
                    }
                    OutlinedTextField(
                        value = topicInput,
                        onValueChange = { topicInput = it },
                        label = { Text("माइंड मैप टॉपिक (हिंदी में)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { onGenerateMindMap(topicInput) },
                        enabled = !aiUiState.isGeneratingMindMap,
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        if (aiUiState.isGeneratingMindMap) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Visual Mind Map बन रहा...")
                        } else {
                            Icon(Icons.Default.AccountTree, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Visual Mind Map बनाएं")
                        }
                    }
                }
            }
        }

        if (!aiUiState.mindMapError.isNullOrBlank()) {
            item {
                Text(aiUiState.mindMapError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        }

        aiUiState.visualMindMap?.let { map ->
            // Visual Root Node
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.linearGradient(listOf(CosmicIndigo, CosmicViolet)))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("केंद्रीय विषय (Visual Root)", style = MaterialTheme.typography.labelSmall, color = GoldBright)
                        Text(map.centerTopic, style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        if (map.summaryHindi.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(map.summaryHindi, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.9f), textAlign = TextAlign.Center)
                        }
                    }
                }
            }

            // Visual Colored Branch Nodes
            items(map.branches.indices.toList()) { idx ->
                val branch = map.branches[idx]
                val accent = branchColors[idx % branchColors.size]
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.5.dp, accent.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = accent.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "${idx + 1}. ${branch.title}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                        branch.subPoints.forEach { sp ->
                            Row(verticalAlignment = Alignment.Top) {
                                Text("↳ ", color = accent, fontWeight = FontWeight.Bold)
                                Text(sp, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = {
                        val content = buildString {
                            append("सारांश: ${map.summaryHindi}\n\n")
                            map.branches.forEachIndexed { idx, b ->
                                append("${idx + 1}. ${b.title}\n")
                                b.subPoints.forEach { append("   • $it\n") }
                                append("\n")
                            }
                        }
                        onSaveNote(
                            StudyNote(
                                title = "Mind Map: ${map.centerTopic}",
                                content = content,
                                folder = "माइंड मैप",
                                topic = map.centerTopic,
                                bookmarked = true
                            )
                        )
                        onStatusMessage("माइंड मैप नोटपैड में सेव हो गया!")
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.NoteAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("माइंड मैप नोटपैड में सेव करें")
                }
            }
        }
    }
}

@Composable
private fun FormulaLabToolView(
    aiUiState: AiAssistantUiState,
    onRunUniverseTool: (String, String, Bitmap?) -> Unit,
    onSaveNote: (StudyNote) -> Unit,
    onStatusMessage: (String) -> Unit
) {
    var problemInput by remember { mutableStateOf("") }
    var selectedSubject by remember { mutableStateOf("सभी") }
    val subjects = listOf("सभी", "भूगोल (मानचित्रकला)", "भूगोल (जलवायु विज्ञान)", "भूगोल (सांख्यिकी / NET-JRF)", "CSAT गणित / RRB", "सामान्य विज्ञान")

    LazyColumn(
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
                    Text("AI Formula Lab: Step-by-Step हिंदी हल", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = problemInput,
                        onValueChange = { problemInput = it },
                        label = { Text("कोई भी गणित / भूगोल सांख्यिकी / विज्ञान प्रश्न लिखें") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            if (problemInput.isBlank()) {
                                onStatusMessage("कृपया कोई प्रश्न या सूत्र लिखें।")
                            } else {
                                onRunUniverseTool(
                                    "Formula Lab (Step-by-Step हल)",
                                    "निम्नलिखित प्रश्न को शुद्ध हिंदी में 1) प्रयुक्त सूत्र, 2) चरण-दर-चरण हल (Step-by-Step), और 3) परीक्षा शॉर्टकट के साथ समझाएं:\n$problemInput",
                                    null
                                )
                            }
                        },
                        enabled = !aiUiState.universeToolLoading,
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        if (aiUiState.universeToolLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("हल तैयार हो रहा...")
                        } else {
                            Icon(Icons.Default.Calculate, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Step-by-Step हल पाएं")
                        }
                    }
                }
            }
        }

        item {
            UniverseAiOutputCard(aiUiState, "Formula Lab हल", onSaveNote, onStatusMessage)
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(subjects) { s ->
                    FilterChip(selected = selectedSubject == s, onClick = { selectedSubject = s }, label = { Text(s) })
                }
            }
        }

        val list = if (selectedSubject == "सभी") AiUniverseCatalog.formulaLabItems
        else AiUniverseCatalog.formulaLabItems.filter { it.subject == selectedSubject }

        items(list, key = { it.id }) { f ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    InfoBadge(label = f.subject, containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text(f.titleHindi, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Surface(shape = RoundedCornerShape(10.dp), color = CosmicIndigo.copy(alpha = 0.08f), modifier = Modifier.fillMaxWidth()) {
                        Text(f.formulaExpression, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(10.dp))
                    }
                    Text(f.meaningHindi, style = MaterialTheme.typography.bodySmall)
                    Text(f.solvedExampleHindi, style = MaterialTheme.typography.bodySmall, color = StudySuccess, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
private fun CurrentAffairsAiToolView(
    aiUiState: AiAssistantUiState,
    onRunUniverseTool: (String, String, Bitmap?) -> Unit,
    onSaveNote: (StudyNote) -> Unit,
    onStatusMessage: (String) -> Unit
) {
    var newsInput by remember { mutableStateOf("") }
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
                    Text("Current Affairs AI: समाचार से परीक्षा उपयोगी नोट्स", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("The Hindu, अमर उजाला, दैनिक जागरण या किसी भी समाचार को यहाँ पेस्ट करें — AI तुरंत UPSC/UPPCS/NET हिंदी नोट्स तैयार करेगा।", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedTextField(
                        value = newsInput,
                        onValueChange = { newsInput = it },
                        label = { Text("समाचार या संपादकीय यहाँ लिखें / पेस्ट करें") },
                        minLines = 5,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            if (newsInput.isBlank()) {
                                onStatusMessage("कृपया समाचार का शीर्षक या विवरण लिखें।")
                            } else {
                                onRunUniverseTool(
                                    "Current Affairs AI परीक्षा नोट्स",
                                    "इस समाचार से UPSC/UPPCS/UGC NET हेतु शुद्ध हिंदी में परीक्षा-उपयोगी नोट्स बनाएं:\n1. GS पेपर जुड़ाव\n2. प्रीलिम्स के प्रमुख तथ्य\n3. मेन्स के पक्ष-विपक्ष व आगे की राह\n4. 2 अभ्यास MCQ\n\nसमाचार:\n$newsInput",
                                    null
                                )
                            }
                        },
                        enabled = !aiUiState.universeToolLoading,
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        if (aiUiState.universeToolLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("परीक्षा नोट्स बन रहे...")
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("परीक्षा उपयोगी हिंदी नोट्स बनाएं")
                        }
                    }
                }
            }
        }
        item {
            UniverseAiOutputCard(aiUiState, "Current Affairs AI नोट्स", onSaveNote, onStatusMessage)
        }
    }
}

@Composable
private fun DailyMissionToolView(
    profile: UserProfile?,
    sessions: List<StudySession>,
    revisionCards: List<RevisionCard>,
    todayDateKey: String
) {
    val todayFocusSec = sessions.filter { it.dateKey == todayDateKey }.sumOf { it.focusSeconds }
    val dueRevisions = revisionCards.count { it.nextReviewDateKey <= todayDateKey }

    val missionChecks = remember {
        mutableStateListOf(
            "दैनिक अख़बार (The Hindu / अमर उजाला / दैनिक जागरण) व घटना चक्र पढ़ें" to false,
            "आज के $dueRevisions Spaced Repetition / Active Recall कार्ड दोहराएं" to false,
            "कम से कम 1 मुख्य परीक्षा उत्तर लेखन अभ्यास व AI मूल्यांकन पूरा करें" to false,
            "1 दैनिक मॉक टेस्ट / PYQ अभ्यास सेट हल करें" to false,
            "आज का एकाग्र अध्ययन लक्ष्य (${profile?.dailyTargetHours ?: 16} घंटे तक) ट्रैक करें" to (todayFocusSec >= 3600L)
        )
    }
    val completedCount = missionChecks.count { it.second }
    val percent = ((completedCount.toFloat() / missionChecks.size.toFloat()) * 100f).toInt()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Surface(shape = RoundedCornerShape(18.dp), color = CosmicIndigo, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Daily Mission — आज का व्यक्तिगत लक्ष्य ($todayDateKey)", style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
                    Text("पूर्णता: $percent% ($completedCount/${missionChecks.size}) • आज का दर्ज समय: ${formatSecondsToHindiDuration(todayFocusSec)}", style = MaterialTheme.typography.bodySmall, color = GoldBright)
                    LinearProgressIndicator(
                        progress = { percent / 100f },
                        color = GoldBright,
                        trackColor = Color.White.copy(alpha = 0.2f),
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp))
                    )
                }
            }
        }
        items(missionChecks.indices.toList()) { idx ->
            val (label, checked) = missionChecks[idx]
            Surface(
                onClick = { missionChecks[idx] = label to !checked },
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (checked) StudySuccess else MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = checked, onCheckedChange = { missionChecks[idx] = label to it })
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = if (checked) FontWeight.Bold else FontWeight.Normal)
                }
            }
        }
    }
}

@Composable
private fun OfflineLibraryToolView(
    notes: List<StudyNote>,
    savedItems: List<SavedLearningItem>,
    revisionCards: List<RevisionCard>,
    pdfDocs: List<PdfLibraryDoc>,
    onExportOfflineBackup: () -> Unit
) {
    val savedPapers = savedItems.filter { it.itemType == "NEWSPAPER" || it.itemType == "GHATNA_CHAKRA" || it.itemType == "CURRENT_AFFAIRS" }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CloudOff, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Offline Library (बिना इंटरनेट अध्ययन केंद्र)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    Text("सेव किए गए नोट्स (${notes.size}), अख़बार व घटना चक्र (${savedPapers.size}), रिवीजन कार्ड (${revisionCards.size}) और PDF (${pdfDocs.size}) ऑफ़लाइन उपलब्ध हैं।", style = MaterialTheme.typography.bodySmall)
                    Button(onClick = onExportOfflineBackup, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                        Icon(Icons.Default.Download, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("संपूर्ण ऑफ़लाइन पैक डाउनलोड/सेव करें")
                    }
                }
            }
        }
        items(savedPapers, key = { it.id.ifBlank { it.refId } }) { item ->
            Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    InfoBadge(label = item.subtitle.ifBlank { item.category }, containerColor = StudySuccess.copy(alpha = 0.14f), contentColor = StudySuccess)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    if (item.videoNote.isNotBlank()) {
                        Text(item.videoNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 3)
                    }
                }
            }
        }
        items(notes.take(10), key = { it.id.ifBlank { it.title } }) { n ->
            Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("नोट: ${n.title}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(n.content, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 3)
                }
            }
        }
    }
}

@Composable
private fun AiDoubtHistoryToolView(
    aiUiState: AiAssistantUiState,
    onSaveNote: (StudyNote) -> Unit,
    onOpenPersonalTeacher: () -> Unit,
    onStatusMessage: (String) -> Unit
) {
    var search by remember { mutableStateOf("") }
    val historyMsgs = aiUiState.messages.filter { it.id != "welcome_ai" && (search.isBlank() || it.text.contains(search, ignoreCase = true)) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                label = { Text("पुराने AI Doubts खोजें...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (historyMsgs.isEmpty()) {
            item {
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("अभी कोई AI Doubt इतिहास दर्ज नहीं है", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = onOpenPersonalTeacher) { Text("AI Personal Teacher से प्रश्न पूछें") }
                    }
                }
            }
        } else {
            items(historyMsgs.reversed(), key = { it.id }) { m ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (m.isUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${if (m.isUser) "आपका प्रश्न" else "AI शिक्षक उत्तर"} • ${YouTubeFeedService.formatIstDateTime(m.timestampMs)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(m.text, style = MaterialTheme.typography.bodySmall)
                        if (!m.isUser) {
                            OutlinedButton(
                                onClick = {
                                    onSaveNote(StudyNote(title = "AI Doubt: ${m.text.take(60)}", content = m.text, folder = "AI Doubts", topic = "Doubt History", bookmarked = true))
                                    onStatusMessage("AI उत्तर नोटपैड में सेव हो गया!")
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) { Text("नोट्स में सेव करें", style = MaterialTheme.typography.labelSmall) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressCertificateToolView(
    profile: UserProfile?,
    sessions: List<StudySession>,
    attempts: List<TestAttempt>,
    notes: List<StudyNote>,
    todayDateKey: String,
    onStatusMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val studentName = profile?.displayName?.ifBlank { "विद्यार्थी" } ?: "विद्यार्थी"
    val subjects = listOf("संपूर्ण भूगोल (MA / UGC NET)", "UPSC सामान्य अध्ययन (GS)", "करेंट अफेयर्स व उत्तर लेखन", "UPPCS एवं राज्य परीक्षा")
    var selectedSubject by remember { mutableStateOf(subjects.first()) }
    val totalFocusSec = sessions.sumOf { it.focusSeconds }
    val certId = remember(studentName, selectedSubject) { "SM16-${(studentName + selectedSubject).hashCode().toUInt().toString(16).uppercase().take(6)}" }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(subjects) { s ->
                    FilterChip(selected = selectedSubject == s, onClick = { selectedSubject = s }, label = { Text(s) })
                }
            }
        }
        item {
            // Luxury Gold-Bordered Certificate Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(CosmicIndigo, NavyDeep)))
                    .padding(4.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFFFFFDF7),
                    border = BorderStroke(2.5.dp, ChampagneGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(44.dp))
                        Text("STUDY MISSION 16+ • AI STUDY UNIVERSE", style = MaterialTheme.typography.labelMedium, color = NavyDeep, fontWeight = FontWeight.Bold)
                        Text("उपलब्धि एवं प्रगति प्रमाणपत्र", style = MaterialTheme.typography.titleLarge, color = CosmicIndigo, fontWeight = FontWeight.Bold)
                        Text("यह प्रमाणित किया जाता है कि", style = MaterialTheme.typography.bodySmall, color = Color(0xFF475569))
                        Text(studentName, style = MaterialTheme.typography.headlineSmall, color = NavyDeep, fontWeight = FontWeight.ExtraBold)
                        Text(
                            text = "ने '$selectedSubject' मॉड्यूल में निरंतर एकाग्र अध्ययन, मॉक टेस्ट (${attempts.size}), नोट्स (${notes.size}) एवं कुल ${formatSecondsToHindiDuration(totalFocusSec)} अभ्यास के साथ उत्कृष्ट प्रगति प्राप्त की है।",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF334155),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Default.Verified, contentDescription = null, tint = StudySuccess, modifier = Modifier.size(16.dp))
                            Text("दिनांक: $todayDateKey • प्रमाणपत्र आईडी: $certId", style = MaterialTheme.typography.labelSmall, color = StudySuccess, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        item {
            Button(
                onClick = {
                    val certText = "STUDY MISSION 16+ — उपलब्धि प्रमाणपत्र\nविद्यार्थी: $studentName\nविषय: $selectedSubject\nकुल अध्ययन समय: ${formatSecondsToHindiDuration(totalFocusSec)}\nमॉक टेस्ट: ${attempts.size} | नोट्स: ${notes.size}\nदिनांक: $todayDateKey | आईडी: $certId"
                    PdfNoteExporter.exportTextBackupFile(context, "certificate_${certId}.txt", certText)
                        .onSuccess { onStatusMessage("प्रमाणपत्र साझा/डाउनलोड हेतु तैयार है!") }
                        .onFailure { onStatusMessage("निर्यात त्रुटि: ${it.localizedMessage}") }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CosmicIndigo, contentColor = Color.White),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Icon(Icons.Default.Share, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("प्रमाणपत्र डाउनलोड / साझा करें")
            }
        }
    }
}

@Composable
private fun ParentMentorDashboardToolView(
    profile: UserProfile?,
    sessions: List<StudySession>,
    attempts: List<TestAttempt>,
    revisionCards: List<RevisionCard>,
    todayDateKey: String,
    onStatusMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var consentEnabled by remember { mutableStateOf(false) }
    var mentorName by remember { mutableStateOf("") }
    val totalHours = sessions.sumOf { it.focusSeconds } / 3600.0
    val avgAcc = if (attempts.isEmpty()) 0 else attempts.map { it.accuracyPercent }.average().toInt()
    val streak = profile?.streakDays ?: 0L

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("अभिभावक / मेंटर प्रगति साझाकरण अनुमति", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("केवल आपकी स्पष्ट अनुमति से ही प्रगति रिपोर्ट साझा की जाएगी।", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = consentEnabled, onCheckedChange = { consentEnabled = it })
                    }
                    OutlinedTextField(
                        value = mentorName,
                        onValueChange = { mentorName = it },
                        label = { Text("अभिभावक / मेंटर का नाम (वैकल्पिक)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        item {
            Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("प्रगति रिपोर्ट सारांश ($todayDateKey)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("विद्यार्थी: ${profile?.displayName?.ifBlank { "विद्यार्थी" } ?: "विद्यार्थी"} • लक्ष्य: ${profile?.examGoal ?: "UPSC / NET"}", style = MaterialTheme.typography.bodySmall)
                    Text("• कुल एकाग्र अध्ययन: ${String.format(java.util.Locale.US, "%.1f", totalHours)} घंटे (${sessions.size} सत्र)", style = MaterialTheme.typography.bodySmall)
                    Text("• अध्ययन स्ट्रीक: $streak दिन • औसत टेस्ट शुद्धता: $avgAcc% (${attempts.size} टेस्ट)", style = MaterialTheme.typography.bodySmall)
                    Text("• सक्रिय रिवीजन कार्ड (Never Forget): ${revisionCards.size}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        item {
            Button(
                onClick = {
                    if (!consentEnabled) {
                        onStatusMessage("कृपया पहले ऊपर अभिभावक/मेंटर अनुमति स्विच चालू करें।")
                    } else {
                        val report = buildString {
                            append("STUDY MISSION 16+ — अभिभावक/मेंटर प्रगति रिपोर्ट ($todayDateKey)\n")
                            if (mentorName.isNotBlank()) append("प्रति: $mentorName\n")
                            append("विद्यार्थी: ${profile?.displayName ?: "विद्यार्थी"} | लक्ष्य: ${profile?.examGoal ?: "UPSC / NET"}\n")
                            append("कुल अध्ययन: ${String.format(java.util.Locale.US, "%.1f", totalHours)} घंटे | स्ट्रीक: $streak दिन\n")
                            append("मॉक टेस्ट: ${attempts.size} | औसत शुद्धता: $avgAcc%\n")
                            append("Never Forget रिवीजन कार्ड: ${revisionCards.size}")
                        }
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "Study Mission 16+ प्रगति रिपोर्ट")
                            putExtra(Intent.EXTRA_TEXT, report)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "प्रगति रिपोर्ट साझा करें"))
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Icon(Icons.Default.Share, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("अनुमति से अभिभावक / मेंटर को रिपोर्ट भेजें")
            }
        }
    }
}
