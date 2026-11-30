package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CalendarTask
import com.example.data.EducationalCatalog
import com.example.data.RevisionCard
import com.example.data.StudySession
import com.example.data.TestAttempt
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InfoBadge
import com.example.ui.components.formatSecondsToHindiDuration
import com.example.ui.theme.GoldBright
import com.example.ui.theme.MonoTimerFontFamily
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.StudyError
import com.example.ui.theme.StudySuccess
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

@Composable
fun PlannerAndAnalyticsScreen(
    sessions: List<StudySession>,
    attempts: List<TestAttempt>,
    tasks: List<CalendarTask>,
    revisionCards: List<RevisionCard>,
    streakDays: Long,
    todayDateKey: String,
    isGeneratingPlan: Boolean,
    generatedPlan: String?,
    planError: String?,
    onGeneratePlan: (exam: String, examDate: String, hours: Int, completedPct: Int, weak: String, strong: String) -> Unit,
    onRescheduleMissedTasks: () -> Unit,
    onAddPlanTaskToCalendar: (CalendarTask) -> Unit,
    onAddRevisionCard: (title: String, content: String, subject: String) -> Unit,
    onReviewCard: (RevisionCard, String) -> Unit,
    onDeleteRevisionCard: (String) -> Unit,
    onAskAiCoach: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = प्लानर, 1 = स्पैस्ड रिवीजन, 2 = प्रदर्शन विश्लेषण

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("planner_analytics_screen")
    ) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("स्टडी प्लानर", fontWeight = FontWeight.SemiBold) })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("स्मार्ट रिवीजन", fontWeight = FontWeight.SemiBold) })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("प्रदर्शन विश्लेषण", fontWeight = FontWeight.SemiBold) })
        }

        when (selectedTab) {
            0 -> PersonalizedStudyPlannerTab(
                tasks = tasks,
                todayDateKey = todayDateKey,
                isGeneratingPlan = isGeneratingPlan,
                generatedPlan = generatedPlan,
                planError = planError,
                onGeneratePlan = onGeneratePlan,
                onRescheduleMissedTasks = onRescheduleMissedTasks,
                onAddPlanTaskToCalendar = onAddPlanTaskToCalendar
            )
            1 -> SpacedRevisionTab(
                revisionCards = revisionCards,
                todayDateKey = todayDateKey,
                onAddRevisionCard = onAddRevisionCard,
                onReviewCard = onReviewCard,
                onDeleteRevisionCard = onDeleteRevisionCard
            )
            else -> PerformanceAnalyticsTab(
                sessions = sessions,
                attempts = attempts,
                tasks = tasks,
                revisionCards = revisionCards,
                streakDays = streakDays,
                onAskAiCoach = onAskAiCoach
            )
        }
    }
}

@Composable
private fun PersonalizedStudyPlannerTab(
    tasks: List<CalendarTask>,
    todayDateKey: String,
    isGeneratingPlan: Boolean,
    generatedPlan: String?,
    planError: String?,
    onGeneratePlan: (String, String, Int, Int, String, String) -> Unit,
    onRescheduleMissedTasks: () -> Unit,
    onAddPlanTaskToCalendar: (CalendarTask) -> Unit
) {
    val exams = listOf("UGC NET/JRF भूगोल", "UPSC CSE", "MA भूगोल", "UPPCS / राज्य PCS", "RRB / रेलवे")
    var targetExam by remember { mutableStateOf(exams.first()) }
    var examDate by remember { mutableStateOf("2027-06-15") }
    var dailyHours by remember { mutableFloatStateOf(12f) }
    var completedPct by remember { mutableFloatStateOf(30f) }
    var weakSubjects by remember { mutableStateOf("भौगोलिक चिंतन, शोध प्रविधि, मानचित्रकला") }
    var strongSubjects by remember { mutableStateOf("भारत का भूगोल, राजव्यवस्था") }

    val daysRemaining = remember(examDate) {
        try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val target = sdf.parse(examDate) ?: return@remember null
            val diff = target.time - Date().time
            TimeUnit.MILLISECONDS.toDays(diff).coerceAtLeast(0L)
        } catch (_: Exception) {
            null
        }
    }
    val missedCount = remember(tasks, todayDateKey) {
        tasks.count { !it.completed && it.dateKey.isNotBlank() && it.dateKey < todayDateKey }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Exam Countdown + Backlog Recovery Banner
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = NavyDeep,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("परीक्षा काउंटडाउन व बैकलॉग इंजन", style = MaterialTheme.typography.titleSmall, color = GoldBright)
                            Text(
                                text = if (daysRemaining != null) "$targetExam में $daysRemaining दिन शेष" else targetExam,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = GoldBright, modifier = Modifier.size(30.dp))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "छूटे हुए कार्य (Backlog): $missedCount",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        OutlinedButton(
                            onClick = onRescheduleMissedTasks,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldBright),
                            border = BorderStroke(1.dp, GoldBright)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("बैकलॉग आज समायोजित करें", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        // Planner Form
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("व्यक्तिगत AI टाइमटेबल जनरेटर", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(exams) { ex ->
                            FilterChip(selected = targetExam == ex, onClick = { targetExam = ex }, label = { Text(ex) })
                        }
                    }
                    OutlinedTextField(
                        value = examDate,
                        onValueChange = { examDate = it },
                        label = { Text("संभावित परीक्षा तिथि (YYYY-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("दैनिक अध्ययन समय: ${dailyHours.toInt()} घंटे | पूर्ण सिलेबस: ${completedPct.toInt()}%", style = MaterialTheme.typography.labelLarge)
                    Slider(value = dailyHours, onValueChange = { dailyHours = it }, valueRange = 4f..16f, steps = 11)
                    Slider(value = completedPct, onValueChange = { completedPct = it }, valueRange = 0f..100f)

                    OutlinedTextField(
                        value = weakSubjects,
                        onValueChange = { weakSubjects = it },
                        label = { Text("कमज़ोर विषय / इकाइयाँ") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = strongSubjects,
                        onValueChange = { strongSubjects = it },
                        label = { Text("मज़बूत विषय") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onGeneratePlan(targetExam, examDate, dailyHours.toInt(), completedPct.toInt(), weakSubjects, strongSubjects)
                        },
                        enabled = !isGeneratingPlan,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("generate_study_plan_button")
                    ) {
                        if (isGeneratingPlan) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("योजना तैयार हो रही है...")
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("AI व्यक्तिगत अध्ययन योजना बनाएं")
                        }
                    }
                }
            }
        }

        if (!planError.isNullOrBlank()) {
            item {
                Text(planError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        }

        if (!generatedPlan.isNullOrBlank()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("आपकी व्यक्तिगत अध्ययन योजना", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(generatedPlan, style = MaterialTheme.typography.bodyMedium)
                        OutlinedButton(
                            onClick = {
                                onAddPlanTaskToCalendar(
                                    CalendarTask(
                                        title = "$targetExam: कमज़ोर विषय रिवीजन (${weakSubjects.take(35)})",
                                        category = "REVISION",
                                        subject = targetExam,
                                        dateKey = todayDateKey,
                                        timeLabel = "06:00 AM",
                                        notes = generatedPlan.take(300)
                                    )
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("आज के स्टडी कैलेंडर में लक्ष्य जोड़ें")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpacedRevisionTab(
    revisionCards: List<RevisionCard>,
    todayDateKey: String,
    onAddRevisionCard: (String, String, String) -> Unit,
    onReviewCard: (RevisionCard, String) -> Unit,
    onDeleteRevisionCard: (String) -> Unit
) {
    var titleInput by remember { mutableStateOf("") }
    var contentInput by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf(EducationalCatalog.studySubjects.first()) }
    var showOnlyDue by remember { mutableStateOf(true) }

    val dueCards = remember(revisionCards, todayDateKey) {
        revisionCards.filter { it.nextReviewDateKey.isBlank() || it.nextReviewDateKey <= todayDateKey }
    }
    val visibleCards = if (showOnlyDue) dueCards else revisionCards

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
                    Text(
                        text = "स्पैस्ड रिपीटिशन (1 → 3 → 7 → 15 → 30 दिन)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    OutlinedTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it },
                        label = { Text("रिवीजन तथ्य / सूत्र / विषय") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = contentInput,
                        onValueChange = { contentInput = it },
                        label = { Text("संक्षिप्त उत्तर / मुख्य बिंदु") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(EducationalCatalog.studySubjects.take(6)) { sub ->
                            FilterChip(selected = subject == sub, onClick = { subject = sub }, label = { Text(sub) })
                        }
                    }
                    Button(
                        onClick = {
                            if (titleInput.isNotBlank() && contentInput.isNotBlank()) {
                                onAddRevisionCard(titleInput.trim(), contentInput.trim(), subject)
                                titleInput = ""
                                contentInput = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("रिवीजन कतार में जोड़ें")
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = showOnlyDue, onClick = { showOnlyDue = true }, label = { Text("आज देय (${dueCards.size})") })
                FilterChip(selected = !showOnlyDue, onClick = { showOnlyDue = false }, label = { Text("सभी कार्ड (${revisionCards.size})") })
            }
        }

        if (visibleCards.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.CheckCircle,
                    title = if (showOnlyDue) "आज का सारा रिवीजन पूर्ण!" else "कोई रिवीजन कार्ड नहीं है",
                    description = "ऊपर नया तथ्य जोड़ें या भूगोल लैब, PDF रीडर और टेस्ट परिणाम से रिवीजन कार्ड जोड़ें।"
                )
            }
        } else {
            items(visibleCards, key = { it.id.ifBlank { it.title } }) { card ->
                var revealed by remember(card.id) { mutableStateOf(false) }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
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
                                label = "${card.subject} • अंतराल ${card.intervalDays} दिन",
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            IconButton(onClick = { onDeleteRevisionCard(card.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "हटाएं", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                            }
                        }
                        Text(card.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        if (revealed) {
                            Text(card.content, style = MaterialTheme.typography.bodySmall)
                            Text("अपनी स्मरण क्षमता चुनें (अगली तिथि स्वतः तय होगी):", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(onClick = { onReviewCard(card, "HARD"); revealed = false }, modifier = Modifier.weight(1f)) {
                                    Text("कठिन (1 दिन)", style = MaterialTheme.typography.labelSmall)
                                }
                                Button(onClick = { onReviewCard(card, "GOOD"); revealed = false }, modifier = Modifier.weight(1f)) {
                                    Text("ठीक याद", style = MaterialTheme.typography.labelSmall)
                                }
                                OutlinedButton(onClick = { onReviewCard(card, "EASY"); revealed = false }, modifier = Modifier.weight(1f)) {
                                    Text("आसान", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        } else {
                            OutlinedButton(onClick = { revealed = true }, modifier = Modifier.fillMaxWidth()) {
                                Text("उत्तर देखें और रिवीजन चिह्नित करें")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PerformanceAnalyticsTab(
    sessions: List<StudySession>,
    attempts: List<TestAttempt>,
    tasks: List<CalendarTask>,
    revisionCards: List<RevisionCard>,
    streakDays: Long,
    onAskAiCoach: (String) -> Unit
) {
    val totalFocusSec = sessions.sumOf { it.focusSeconds }
    val avgAccuracy = if (attempts.isEmpty()) 0 else attempts.map { it.accuracyPercent }.average().toInt()
    val avgScore = if (attempts.isEmpty()) 0.0 else attempts.map { it.score }.average()
    val completedTasksPct = if (tasks.isEmpty()) 0 else (tasks.count { it.completed } * 100 / tasks.size)
    val distinctStudyDays = sessions.map { it.dateKey }.filter { it.isNotBlank() }.distinct().size
    val subjectMinutes = remember(sessions) {
        sessions.groupBy { it.subject }
            .mapValues { (_, list) -> list.sumOf { it.focusSeconds } / 60L }
            .entries
            .sortedByDescending { it.value }
            .take(6)
    }
    val weakTopics = remember(attempts) {
        attempts.flatMap { it.weakTopics }.groupingBy { it }.eachCount().entries.sortedByDescending { it.value }.take(4)
    }
    val strongSubjects = remember(attempts) {
        attempts.filter { it.accuracyPercent >= 70 }.map { it.subject }.distinct().take(4)
    }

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
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("समग्र प्रदर्शन विश्लेषण डैशबोर्ड", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        AnalyticsKpi("कुल अध्ययन", formatSecondsToHindiDuration(totalFocusSec))
                        AnalyticsKpi("औसत सटीकता", "$avgAccuracy%")
                        AnalyticsKpi("स्ट्रीक", "$streakDays दिन")
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        AnalyticsKpi("औसत स्कोर", String.format(Locale.US, "%.1f", avgScore))
                        AnalyticsKpi("लक्ष्य पूर्णता", "$completedTasksPct%")
                        AnalyticsKpi("सक्रिय दिन", "$distinctStudyDays")
                    }
                    Button(
                        onClick = {
                            onAskAiCoach(
                                "मेरे प्रदर्शन का विश्लेषण करें: कुल एकाग्र अध्ययन ${formatSecondsToHindiDuration(totalFocusSec)}, औसत टेस्ट सटीकता $avgAccuracy%, स्ट्रीक $streakDays दिन, कमज़ोर अध्याय: ${weakTopics.joinToString { it.key }.ifBlank { "अभी कोई नहीं" }}, रिवीजन कार्ड: ${revisionCards.size}। कृपया व्यावहारिक 7-दिवसीय सुधार सुझाव हिंदी में दें।"
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldBright, contentColor = NavyDeep),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("AI प्रदर्शन कोच विश्लेषण प्राप्त करें", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Subject-Wise Study Distribution Chart (Compose Canvas)
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("विषयवार एकाग्र अध्ययन समय", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    if (subjectMinutes.isEmpty()) {
                        Text("अभी कोई अध्ययन सत्र दर्ज नहीं है। 16-घंटे स्टडी ट्रैकर से सत्र रिकॉर्ड करें।", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        val maxMins = subjectMinutes.maxOf { it.value }.coerceAtLeast(1L)
                        subjectMinutes.forEach { (sub, mins) ->
                            val frac = (mins.toFloat() / maxMins.toFloat()).coerceIn(0.05f, 1f)
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(sub, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                                    Text("$mins मिनट", style = MaterialTheme.typography.labelSmall, fontFamily = MonoTimerFontFamily)
                                }
                                Canvas(modifier = Modifier.fillMaxWidth().height(10.dp)) {
                                    drawRoundRect(
                                        color = Color(0xFFE2E8F0),
                                        topLeft = Offset.Zero,
                                        size = size,
                                        cornerRadius = CornerRadius(8f, 8f)
                                    )
                                    drawRoundRect(
                                        color = NavyDeep,
                                        topLeft = Offset.Zero,
                                        size = Size(size.width * frac, size.height),
                                        cornerRadius = CornerRadius(8f, 8f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Weak vs Strong Chapters
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("मज़बूत बनाम कमज़ोर अध्याय", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(
                        text = "कमज़ोर अध्याय: ${if (weakTopics.isEmpty()) "अभी कोई कमज़ोर विषय नहीं चिह्नित" else weakTopics.joinToString(", ") { "${it.key} (${it.value}×)" }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = StudyError
                    )
                    Text(
                        text = "मज़बूत विषय (70%+ सटीकता): ${if (strongSubjects.isEmpty()) "मॉक टेस्ट देने पर यहाँ दिखेगा" else strongSubjects.joinToString(", ")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = StudySuccess
                    )
                }
            }
        }
    }
}

@Composable
private fun AnalyticsKpi(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = GoldBright, fontFamily = MonoTimerFontFamily)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
    }
}
