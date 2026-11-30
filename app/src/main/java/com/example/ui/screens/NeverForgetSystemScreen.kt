package com.example.ui.screens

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
import androidx.compose.material.icons.filled.AddAlert
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AiFlashcard
import com.example.data.CalendarTask
import com.example.data.NotificationAndDndHelper
import com.example.data.RevisionCard
import com.example.data.TestAttempt
import com.example.ui.components.InfoBadge
import com.example.ui.theme.CosmicIndigo
import com.example.ui.theme.CosmicViolet
import com.example.ui.theme.GoldBright
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.StudySuccess
import com.example.ui.theme.StudyWarning

/**
 * Flagship AI Never Forget Learning System & AI Memory System:
 * - Spaced Repetition (1-3-7-15-30 दिन)
 * - Active Recall flip-card drill
 * - Automatic Flashcards (AI Gemini Hindi Flashcards)
 * - भूलने से पहले Revision Reminder (Calendar + Local Notification)
 * - कमजोर टॉपिक की बार-बार प्रैक्टिस (Weak Topic Auto-Drill)
 */
@Composable
fun NeverForgetSystemScreen(
    revisionCards: List<RevisionCard>,
    testAttempts: List<TestAttempt>,
    aiFlashcards: List<AiFlashcard>,
    isGeneratingFlashcards: Boolean,
    todayDateKey: String,
    onGenerateFlashcards: (String) -> Unit,
    onAddRevisionCard: (title: String, content: String, subject: String) -> Unit,
    onReviewCard: (RevisionCard, String) -> Unit,
    onDeleteRevisionCard: (String) -> Unit,
    onAddReminderToCalendar: (CalendarTask) -> Unit,
    onPracticeWeakTopicWithAi: (String) -> Unit,
    onStatusMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var activeTab by remember { mutableIntStateOf(0) }
    var flashcardTopicInput by remember { mutableStateOf("") }
    var customCardQuestion by remember { mutableStateOf("") }
    var customCardAnswer by remember { mutableStateOf("") }
    var customCardSubject by remember { mutableStateOf("भूगोल (Geography)") }

    val dueCards = remember(revisionCards, todayDateKey) {
        revisionCards.filter { it.nextReviewDateKey.isBlank() || it.nextReviewDateKey <= todayDateKey }
    }
    val weakTopics = remember(testAttempts) {
        testAttempts.flatMap { it.weakTopics }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .map { it.key to it.value }
    }

    val retentionScore = remember(revisionCards, dueCards) {
        if (revisionCards.isEmpty()) 85
        else (((revisionCards.size - dueCards.size).coerceAtLeast(0).toFloat() / revisionCards.size.toFloat()) * 100f).toInt().coerceIn(25, 100)
    }

    var activeRecallIndex by remember { mutableIntStateOf(0) }
    var showRecallAnswer by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("never_forget_system_screen")
    ) {
        // Luxury AI Never Forget Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(CosmicIndigo, CosmicViolet)))
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Psychology, contentDescription = null, tint = GoldBright, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "AI Never Forget Learning System",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Spaced Repetition • Active Recall • Auto Flashcards • भूलने से पहले रिमाइंडर",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldBright
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "स्मृति धारण क्षमता (Retention): $retentionScore% • आज देय रिवीजन: ${dueCards.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { retentionScore / 100f },
                    color = GoldBright,
                    trackColor = Color.White.copy(alpha = 0.2f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            }
        }

        TabRow(selectedTabIndex = activeTab) {
            Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text("Active Recall", maxLines = 1, overflow = TextOverflow.Ellipsis) })
            Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text("Auto Flashcards", maxLines = 1, overflow = TextOverflow.Ellipsis) })
            Tab(selected = activeTab == 2, onClick = { activeTab = 2 }, text = { Text("कमज़ोर अभ्यास", maxLines = 1, overflow = TextOverflow.Ellipsis) })
        }

        when (activeTab) {
            // TAB 0: Active Recall + Spaced Repetition + Revision Reminder before forgetting
            0 -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Revision Reminder Before Forgetting Card
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (dueCards.isNotEmpty()) StudyWarning.copy(alpha = 0.12f) else StudySuccess.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, if (dueCards.isNotEmpty()) StudyWarning.copy(alpha = 0.4f) else StudySuccess.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (dueCards.isNotEmpty()) Icons.Default.WarningAmber else Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = if (dueCards.isNotEmpty()) StudyWarning else StudySuccess
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (dueCards.isNotEmpty())
                                        "भूलने से पहले Revision Reminder: ${dueCards.size} कार्ड आज दोहराएं!"
                                    else
                                        "शाबाश! आज के सभी Spaced Repetition कार्ड सुरक्षित हैं।",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "वैज्ञानिक 1-3-7-15-30 दिन अंतराल चक्र आपके मस्तिष्क की विस्मरण वक्र (Forgetting Curve) को रोकता है।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(
                                onClick = {
                                    onAddReminderToCalendar(
                                        CalendarTask(
                                            title = "AI Never Forget रिवीजन (${dueCards.size.coerceAtLeast(1)} कार्ड)",
                                            category = "REVISION",
                                            subject = "Spaced Repetition",
                                            dateKey = todayDateKey,
                                            timeLabel = "शाम 08:00 बजे",
                                            reminderEnabled = true,
                                            notes = "भूलने से पहले 1-3-7-15-30 दिन सक्रिय स्मरण अभ्यास।"
                                        )
                                    )
                                    NotificationAndDndHelper.sendStudyNotification(
                                        context,
                                        "AI Never Forget Revision Reminder",
                                        "भूलने से पहले आज के ${dueCards.size.coerceAtLeast(1)} महत्वपूर्ण कार्ड दोहराएं!"
                                    )
                                    onStatusMessage("भूलने से पहले रिवीजन रिमाइंडर कैलेंडर व नोटिफिकेशन में सेट हो गया!")
                                },
                                modifier = Modifier.fillMaxWidth().testTag("set_revision_reminder_button")
                            ) {
                                Icon(Icons.Default.AddAlert, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("भूलने से पहले रिमाइंडर सेट करें")
                            }
                        }
                    }
                }

                // Active Recall Interactive Quiz Card
                val recallPool = dueCards.ifEmpty { revisionCards }
                if (recallPool.isNotEmpty()) {
                    val safeIdx = activeRecallIndex % recallPool.size
                    val activeCard = recallPool[safeIdx]
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth().testTag("active_recall_card")
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    InfoBadge(
                                        label = "Active Recall (${safeIdx + 1}/${recallPool.size})",
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = "अंतराल: ${activeCard.intervalDays} दिन • दोहराव: ${activeCard.repetitions}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    text = "प्रश्न / अवधारणा (पहले मन में उत्तर याद करें):",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = activeCard.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )

                                if (!showRecallAnswer) {
                                    Button(
                                        onClick = { showRecallAnswer = true },
                                        modifier = Modifier.fillMaxWidth().height(48.dp)
                                    ) {
                                        Icon(Icons.Default.Visibility, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("उत्तर देखें व जाँचें")
                                    }
                                } else {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = activeCard.content,
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                    Text("आपको यह कितनी अच्छी तरह याद था?", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        OutlinedButton(
                                            onClick = {
                                                onReviewCard(activeCard, "HARD") // Forgot -> reset to 1 day
                                                showRecallAnswer = false
                                                activeRecallIndex++
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) { Text("भूल गया (1 दिन)", style = MaterialTheme.typography.labelSmall, color = LiveCrimson) }
                                        OutlinedButton(
                                            onClick = {
                                                onReviewCard(activeCard, "GOOD") // Medium -> 3/7 days
                                                showRecallAnswer = false
                                                activeRecallIndex++
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) { Text("थोड़ा याद", style = MaterialTheme.typography.labelSmall) }
                                        Button(
                                            onClick = {
                                                onReviewCard(activeCard, "EASY") // Mastered -> next interval
                                                showRecallAnswer = false
                                                activeRecallIndex++
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = StudySuccess, contentColor = Color.White),
                                            modifier = Modifier.weight(1f)
                                        ) { Text("पक्का याद ✓", style = MaterialTheme.typography.labelSmall) }
                                    }
                                }
                            }
                        }
                    }
                }

                // Quick Manual Add to Never Forget Queue
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("नया Active Recall कार्ड जोड़ें", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = customCardQuestion,
                                onValueChange = { customCardQuestion = it },
                                label = { Text("प्रश्न या कठिन तथ्य (हिंदी में)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = customCardAnswer,
                                onValueChange = { customCardAnswer = it },
                                label = { Text("उत्तर / सूत्र / ट्रिक") },
                                minLines = 2,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    if (customCardQuestion.isBlank() || customCardAnswer.isBlank()) {
                                        onStatusMessage("कृपया प्रश्न और उत्तर दोनों भरें।")
                                    } else {
                                        onAddRevisionCard(customCardQuestion.trim(), customCardAnswer.trim(), customCardSubject)
                                        customCardQuestion = ""
                                        customCardAnswer = ""
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("Never Forget कतार में जोड़ें")
                            }
                        }
                    }
                }

                // All Saved Memory Cards
                items(revisionCards, key = { it.id.ifBlank { it.title } }) { card ->
                    val isDue = card.nextReviewDateKey.isBlank() || card.nextReviewDateKey <= todayDateKey
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    InfoBadge(
                                        label = if (isDue) "भूलने का जोखिम • आज देय" else "अगली तिथि: ${card.nextReviewDateKey}",
                                        containerColor = if (isDue) LiveCrimson.copy(alpha = 0.14f) else StudySuccess.copy(alpha = 0.14f),
                                        contentColor = if (isDue) LiveCrimson else StudySuccess
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(card.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(card.content, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                            if (card.id.isNotBlank()) {
                                IconButton(onClick = { onDeleteRevisionCard(card.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "हटाएं", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }

            // TAB 1: Automatic AI Flashcards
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
                            Text("Automatic AI Flashcards (स्वचालित हिंदी फ्लैशकार्ड)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "कोई भी विषय लिखें — AI तुरंत 6 परीक्षा-उपयोगी हिंदी फ्लैशकार्ड बनाएगा जिन्हें आप 1 टैप में Spaced Repetition सिस्टम में सेव कर सकते हैं।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(listOf("भारतीय मानसून", "प्लेट विवर्तनिकी", "संविधान संशोधन", "रामसर आर्द्रभूमि", "क्रिस्टालर मॉडल")) { preset ->
                                    OutlinedButton(
                                        onClick = {
                                            flashcardTopicInput = preset
                                            onGenerateFlashcards(preset)
                                        },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) { Text(preset, style = MaterialTheme.typography.labelSmall) }
                                }
                            }
                            OutlinedTextField(
                                value = flashcardTopicInput,
                                onValueChange = { flashcardTopicInput = it },
                                label = { Text("विषय लिखें (जैसे: कोपेन जलवायु वर्गीकरण)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    if (flashcardTopicInput.isBlank()) {
                                        onStatusMessage("कृपया विषय का नाम लिखें।")
                                    } else {
                                        onGenerateFlashcards(flashcardTopicInput)
                                    }
                                },
                                enabled = !isGeneratingFlashcards,
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("auto_flashcard_generate_button")
                            ) {
                                if (isGeneratingFlashcards) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("AI फ्लैशकार्ड बना रहा है...")
                                } else {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("AI Automatic Flashcards बनाएं")
                                }
                            }
                        }
                    }
                }

                if (aiFlashcards.isNotEmpty()) {
                    item {
                        Button(
                            onClick = {
                                aiFlashcards.forEach { fc ->
                                    onAddRevisionCard(fc.front, fc.back, fc.topic)
                                }
                                onStatusMessage("सभी ${aiFlashcards.size} AI फ्लैशकार्ड Never Forget सिस्टम में सेव हो गए!")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = StudySuccess, contentColor = Color.White),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Style, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("सभी ${aiFlashcards.size} कार्ड Memory System में सेव करें")
                        }
                    }
                    items(aiFlashcards) { fc ->
                        var flipped by remember(fc.front) { mutableStateOf(false) }
                        Card(
                            onClick = { flipped = !flipped },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                InfoBadge(
                                    label = if (flipped) "उत्तर (टैप कर पलटें)" else "प्रश्न • ${fc.topic} (उत्तर हेतु टैप करें)",
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = if (flipped) fc.back else fc.front,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // TAB 2: Weak Topic Repeated Practice (कमजोर टॉपिक की बार-बार प्रैक्टिस)
            2 -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "कमज़ोर टॉपिक की बार-बार प्रैक्टिस (Adaptive Weak Drill)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "आपके मॉक टेस्ट में जहाँ-जहाँ गलतियाँ हुई हैं, सिस्टम उन्हें स्वतः पहचानकर बार-बार अभ्यास और फ्लैशकार्ड के लिए तैयार रखता है।",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                val displayWeakList = if (weakTopics.isNotEmpty()) weakTopics
                else listOf("भू-आकृति विज्ञान (Geomorphology)" to 1, "भारतीय मानसून व जलवायु" to 1, "संविधान के अनुच्छेद व संशोधन" to 1, "पर्यावरण एवं रामसर स्थल" to 1)

                items(displayWeakList) { (topic, missCount) ->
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
                                Text(topic, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                InfoBadge(
                                    label = if (weakTopics.isNotEmpty()) "$missCount बार त्रुटि" else "अनुशंसित अभ्यास",
                                    containerColor = LiveCrimson.copy(alpha = 0.14f),
                                    contentColor = LiveCrimson
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        activeTab = 1
                                        flashcardTopicInput = topic
                                        onGenerateFlashcards(topic)
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("फ्लैशकार्ड बनाएं", style = MaterialTheme.typography.labelSmall)
                                }
                                Button(
                                    onClick = {
                                        onPracticeWeakTopicWithAi(
                                            "मेरा कमज़ोर विषय '$topic' है। कृपया इसे बिल्कुल शून्य से सरल हिंदी में समझाएं, याद रखने की ट्रिक दें, और 5 कठिन अभ्यास प्रश्न (उत्तर व व्याख्या सहित) दें ताकि मैं इसे फिर कभी न भूलूँ।"
                                        )
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("AI अभ्यास ड्रिल", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
