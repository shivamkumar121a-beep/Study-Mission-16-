package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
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
import com.example.data.EducationalCatalog
import com.example.data.McqQuestion
import com.example.data.MockTest
import com.example.data.PdfNoteExporter
import com.example.data.QuestionBookmark
import com.example.data.SuperAppCatalog
import com.example.data.TestAttempt
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InfoBadge
import com.example.ui.components.formatSecondsToHms
import com.example.ui.theme.GoldBright
import com.example.ui.theme.MonoTimerFontFamily
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.StudyError
import com.example.ui.theme.StudySuccess
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun TestsScreen(
    aiGeneratedTests: List<MockTest>,
    testAttempts: List<TestAttempt>,
    questionBookmarks: List<QuestionBookmark>,
    isGeneratingAiTest: Boolean,
    todayDateKey: String,
    onGenerateAiTest: (subject: String, examLevel: String, onReady: (MockTest) -> Unit) -> Unit,
    onSaveAttempt: (TestAttempt) -> Unit,
    onSaveQuestionBookmark: (question: McqQuestion, examTag: String, wrongAnswer: Boolean, bookmarked: Boolean) -> Unit,
    onAskAiForWeakTopics: (String) -> Unit,
    onStatusMessage: (String) -> Unit
) {
    var activeTest by remember { mutableStateOf<MockTest?>(null) }
    var activeNegMarking by remember { mutableDoubleStateOf(0.33) }
    var completedResult by remember { mutableStateOf<Pair<MockTest, TestResultSummary>?>(null) }

    val bookmarkedQuestionIds = remember(questionBookmarks) {
        questionBookmarks.filter { it.bookmarked }.map { it.questionId }.toSet()
    }

    if (activeTest != null) {
        TestRunnerScreen(
            test = activeTest!!,
            negativeMarking = activeNegMarking,
            bookmarkedIds = bookmarkedQuestionIds,
            onToggleBookmark = { q, nowBookmarked ->
                onSaveQuestionBookmark(q, activeTest!!.category, false, nowBookmarked)
            },
            onExit = { activeTest = null },
            onSubmit = { answers, elapsedSec ->
                val test = activeTest!!
                var correct = 0
                var incorrect = 0
                var unanswered = 0
                val weakTopics = mutableListOf<String>()
                test.questions.forEachIndexed { idx, q ->
                    val chosen = answers[idx]
                    when {
                        chosen == null -> unanswered++
                        chosen == q.correctIndex -> correct++
                        else -> {
                            incorrect++
                            weakTopics.add(q.topic)
                            onSaveQuestionBookmark(q, test.category, true, q.id in bookmarkedQuestionIds)
                        }
                    }
                }
                val rawScore = correct.toDouble() - (incorrect.toDouble() * activeNegMarking)
                val attempted = correct + incorrect
                val accuracy = if (attempted > 0) ((correct * 100) / attempted) else 0

                val attempt = TestAttempt(
                    testId = test.id,
                    testTitle = test.title,
                    category = test.category,
                    subject = test.subject,
                    totalQuestions = test.questions.size.toLong(),
                    correctCount = correct.toLong(),
                    incorrectCount = incorrect.toLong(),
                    unansweredCount = unanswered.toLong(),
                    negativeMarking = activeNegMarking,
                    score = String.format(Locale.US, "%.2f", rawScore).toDouble(),
                    accuracyPercent = accuracy.toLong(),
                    durationSeconds = elapsedSec,
                    weakTopics = weakTopics.distinct(),
                    dateKey = todayDateKey
                )
                onSaveAttempt(attempt)
                completedResult = test to TestResultSummary(attempt, answers)
                activeTest = null
            }
        )
        return
    }

    if (completedResult != null) {
        val (test, summary) = completedResult!!
        TestResultDetailScreen(
            test = test,
            summary = summary,
            onBack = { completedResult = null },
            onAskAi = onAskAiForWeakTopics,
            onStatusMessage = onStatusMessage
        )
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) } // 0=टेस्ट सीरीज़, 1=गलत/बुकमार्क, 2=इतिहास
    var selectedCategory by remember { mutableStateOf("सभी") }
    var pyqOnly by remember { mutableStateOf(false) }
    var showNegSettingDialog by remember { mutableStateOf<MockTest?>(null) }
    var showAiGeneratorDialog by remember { mutableStateOf(false) }

    val allTests = remember(aiGeneratedTests) {
        aiGeneratedTests + SuperAppCatalog.additionalMockTests + EducationalCatalog.mockTests
    }
    val filteredTests = remember(allTests, selectedCategory, pyqOnly) {
        allTests.filter { test ->
            val matchCat = selectedCategory == "सभी" ||
                test.category.contains(selectedCategory, ignoreCase = true) ||
                test.subject.contains(selectedCategory, ignoreCase = true) ||
                test.title.contains(selectedCategory, ignoreCase = true)
            val matchPyq = !pyqOnly || test.isPyqPaper || test.questions.any { it.isVerifiedPyq }
            matchCat && matchPyq
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("tests_screen")
    ) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("टेस्ट (${allTests.size})", fontWeight = FontWeight.SemiBold) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("नोटबुक (${questionBookmarks.size})", fontWeight = FontWeight.SemiBold) }
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("इतिहास (${testAttempts.size})", fontWeight = FontWeight.SemiBold) }
            )
        }

        if (selectedTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // AI Custom Practice Test Card
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = NavyDeep,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "AI कस्टम मॉक टेस्ट बनाएं",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "भूगोल, UPSC, NET/JRF या UPPCS के किसी भी अध्याय पर तुरंत नए हिंदी MCQ प्रश्न तैयार करें।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Button(
                                onClick = { showAiGeneratorDialog = true },
                                enabled = !isGeneratingAiTest,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GoldBright,
                                    contentColor = NavyDeep
                                ),
                                modifier = Modifier.testTag("generate_ai_test_button")
                            ) {
                                if (isGeneratingAiTest) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = NavyDeep,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("बनाएं", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Category Chips + Verified PYQ Only Filter
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = pyqOnly,
                                onClick = { pyqOnly = !pyqOnly },
                                label = { Text("केवल PYQ") },
                                modifier = Modifier.testTag("pyq_only_filter")
                            )
                        }
                        items(EducationalCatalog.testCategories) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat) }
                            )
                        }
                    }
                }

                // Test List
                items(filteredTests, key = { it.id }) { test ->
                    Card(
                        onClick = {
                            activeNegMarking = test.defaultNegativeMarking
                            showNegSettingDialog = test
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("test_card_${test.id}")
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                InfoBadge(
                                    label = test.category,
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                InfoBadge(
                                    label = "${test.questions.size} प्रश्न • ${test.durationMinutes} मिनट",
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                val sourceBadge = when {
                                    test.isAiGenerated -> "AI अभ्यास (PYQ नहीं)"
                                    test.isPyqPaper -> "आधिकारिक PYQ"
                                    else -> "अभ्यास प्रश्न"
                                }
                                InfoBadge(
                                    label = sourceBadge,
                                    containerColor = if (test.isPyqPaper) StudySuccess.copy(alpha = 0.14f)
                                    else MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = if (test.isPyqPaper) StudySuccess
                                    else MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = test.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = test.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "विषय: ${test.subject}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Button(
                                    onClick = {
                                        activeNegMarking = test.defaultNegativeMarking
                                        showNegSettingDialog = test
                                    },
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("टेस्ट शुरू करें")
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        } else if (selectedTab == 1) {
            WrongAnswerAndBookmarkNotebookView(
                bookmarks = questionBookmarks,
                onReattemptWrongQuestions = { wrongList ->
                    val questions = wrongList.map { b ->
                        McqQuestion(
                            id = b.questionId.ifBlank { b.id },
                            question = b.question,
                            options = b.options,
                            correctIndex = b.correctIndex.toInt(),
                            explanation = b.explanation,
                            topic = b.topic,
                            sourceLabel = "पुनः अभ्यास (${b.examTag})"
                        )
                    }
                    activeNegMarking = 0.0
                    activeTest = MockTest(
                        id = "wrong_reattempt_${System.currentTimeMillis()}",
                        title = "गलत प्रश्नों का पुनः अभ्यास टेस्ट",
                        subtitle = "आपकी Wrong-Answer Notebook से स्वचालित संकलित प्रश्न",
                        category = "पुनः अभ्यास",
                        subject = "कमज़ोर विषय सुधार",
                        durationMinutes = (questions.size * 2).coerceAtLeast(5),
                        defaultNegativeMarking = 0.0,
                        questions = questions,
                        isPyqPaper = false
                    )
                }
            )
        } else {
            // Test Performance History & Weak Topic Identification
            TestHistoryAndAnalysisView(
                attempts = testAttempts,
                onAskAiForWeakTopics = onAskAiForWeakTopics
            )
        }
    }

    // Negative Marking Pre-Start Dialog
    showNegSettingDialog?.let { testToStart ->
        AlertDialog(
            onDismissRequest = { showNegSettingDialog = null },
            title = { Text("टेस्ट सेटिंग्स (ऋणात्मक अंकन)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = testToStart.title,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "गलत उत्तर पर नेगेटिव मार्किंग चुनें:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0.0 to "कोई नहीं", 0.25 to "-0.25", 0.33 to "-1/3", 0.50 to "-0.50").forEach { (value, label) ->
                            FilterChip(
                                selected = activeNegMarking == value,
                                onClick = { activeNegMarking = value },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        activeTest = testToStart
                        showNegSettingDialog = null
                    },
                    modifier = Modifier.testTag("confirm_start_test_button")
                ) {
                    Text("प्रारंभ करें")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNegSettingDialog = null }) {
                    Text("रद्द करें")
                }
            }
        )
    }

    // AI Custom Test Generator Dialog
    if (showAiGeneratorDialog) {
        var topicInput by remember { mutableStateOf("भू-आकृति विज्ञान (Geomorphology)") }
        var examLevel by remember { mutableStateOf("UGC NET/JRF भूगोल") }
        AlertDialog(
            onDismissRequest = { showAiGeneratorDialog = false },
            title = { Text("AI अभ्यास टेस्ट तैयार करें") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = topicInput,
                        onValueChange = { topicInput = it },
                        label = { Text("अध्याय / विषय का नाम") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("परीक्षा स्तर:", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("UGC NET/JRF भूगोल", "UPSC Prelims", "MA भूगोल", "UPPCS", "RRB")) { lvl ->
                            FilterChip(
                                selected = examLevel == lvl,
                                onClick = { examLevel = lvl },
                                label = { Text(lvl) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showAiGeneratorDialog = false
                        onGenerateAiTest(topicInput.ifBlank { "भारत का भूगोल" }, examLevel) { generated ->
                            activeNegMarking = generated.defaultNegativeMarking
                            activeTest = generated
                        }
                    }
                ) {
                    Text("AI से टेस्ट बनाएं")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAiGeneratorDialog = false }) { Text("रद्द करें") }
            }
        )
    }
}

private data class TestResultSummary(
    val attempt: TestAttempt,
    val selectedAnswers: Map<Int, Int>
)

@Composable
private fun TestRunnerScreen(
    test: MockTest,
    negativeMarking: Double,
    bookmarkedIds: Set<String>,
    onToggleBookmark: (McqQuestion, Boolean) -> Unit,
    onExit: () -> Unit,
    onSubmit: (Map<Int, Int>, Long) -> Unit
) {
    BackHandler { onExit() }
    val totalSec = test.durationMinutes * 60L
    var remainingSec by remember(test.id) { mutableLongStateOf(totalSec) }
    var currentIdx by remember(test.id) { mutableIntStateOf(0) }
    val selectedAnswers = remember(test.id) { mutableStateMapOf<Int, Int>() }
    var showSubmitConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(test.id) {
        while (remainingSec > 0) {
            delay(1000L)
            remainingSec--
        }
        onSubmit(selectedAnswers.toMap(), totalSec)
    }

    val question = test.questions[currentIdx]
    val isBookmarked = question.id in bookmarkedIds

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("test_runner_screen")
    ) {
        // Header with Countdown Timer
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onExit) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "टेस्ट छोड़ें")
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (remainingSec < 60) StudyError.copy(alpha = 0.14f)
                else MaterialTheme.colorScheme.primaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Timer,
                        contentDescription = "शेष समय",
                        tint = if (remainingSec < 60) StudyError else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = formatSecondsToHms(remainingSec),
                        fontFamily = MonoTimerFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = if (remainingSec < 60) StudyError else MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { onToggleBookmark(question, !isBookmarked) },
                    modifier = Modifier.testTag("bookmark_question_button")
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "प्रश्न बुकमार्क करें",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
                Button(
                    onClick = { showSubmitConfirm = true },
                    modifier = Modifier.testTag("submit_test_button")
                ) {
                    Text("जमा करें")
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { (currentIdx + 1).toFloat() / test.questions.size.toFloat() },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "प्रश्न ${currentIdx + 1}/${test.questions.size} • ${question.topic} • -$negativeMarking",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            InfoBadge(
                label = question.sourceLabel,
                containerColor = if (question.isVerifiedPyq) StudySuccess.copy(alpha = 0.14f)
                else MaterialTheme.colorScheme.surfaceVariant,
                contentColor = if (question.isVerifiedPyq) StudySuccess
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = question.question,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            items(question.options.size) { optIdx ->
                val isSelected = selectedAnswers[currentIdx] == optIdx
                val prefix = listOf("A", "B", "C", "D").getOrElse(optIdx) { "${optIdx + 1}" }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedAnswers[currentIdx] = optIdx }
                        .testTag("mcq_option_$optIdx")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.size(30.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = prefix,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = question.options[optIdx],
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(
                onClick = { if (currentIdx > 0) currentIdx-- },
                enabled = currentIdx > 0
            ) {
                Text("पिछला")
            }
            TextButton(onClick = { selectedAnswers.remove(currentIdx) }) {
                Text("उत्तर हटाएं")
            }
            Button(
                onClick = {
                    if (currentIdx < test.questions.lastIndex) currentIdx++
                    else showSubmitConfirm = true
                }
            ) {
                Text(if (currentIdx < test.questions.lastIndex) "अगला" else "समाप्त करें")
            }
        }
    }

    if (showSubmitConfirm) {
        AlertDialog(
            onDismissRequest = { showSubmitConfirm = false },
            title = { Text("टेस्ट जमा करें?") },
            text = {
                Text("आपने ${selectedAnswers.size} / ${test.questions.size} प्रश्नों के उत्तर दिए हैं। क्या आप परिणाम देखना चाहते हैं?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSubmitConfirm = false
                        onSubmit(selectedAnswers.toMap(), (totalSec - remainingSec).coerceAtLeast(1L))
                    }
                ) {
                    Text("हाँ, जमा करें")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSubmitConfirm = false }) { Text("जारी रखें") }
            }
        )
    }
}

@Composable
private fun TestResultDetailScreen(
    test: MockTest,
    summary: TestResultSummary,
    onBack: () -> Unit,
    onAskAi: (String) -> Unit,
    onStatusMessage: (String) -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val attempt = summary.attempt

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("test_result_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "वापस जाएं")
                }
                Text(
                    text = "टेस्ट परिणाम एवं विस्तृत व्याख्या",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        PdfNoteExporter.exportTestResultPdf(context, test, attempt)
                            .onSuccess { onStatusMessage("PDF परिणाम रिपोर्ट तैयार हुई!") }
                            .onFailure { onStatusMessage("PDF निर्यात त्रुटि: ${it.localizedMessage}") }
                    },
                    modifier = Modifier.testTag("export_test_result_pdf_button")
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = "PDF रिपोर्ट डाउनलोड करें", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = NavyDeep,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = test.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = GoldBright
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ResultStatCol("अंक (Score)", "${attempt.score}/${attempt.totalQuestions}")
                        ResultStatCol("सटीकता", "${attempt.accuracyPercent}%")
                        ResultStatCol("सही", "${attempt.correctCount}")
                        ResultStatCol("गलत", "${attempt.incorrectCount}")
                    }
                    if (attempt.incorrectCount > 0) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "गलत हुए ${attempt.incorrectCount} प्रश्न स्वतः आपकी Wrong-Answer Notebook में सहेज लिए गए हैं।",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldBright
                        )
                    }
                    if (attempt.weakTopics.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "कमज़ोर विषय (Weak Topics): ${attempt.weakTopics.joinToString(", ")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                onAskAi("मेरे मॉक टेस्ट '${test.title}' में सटीकता ${attempt.accuracyPercent}% रही और कमज़ोर विषय ये रहे: ${attempt.weakTopics.joinToString(", ")}। कृपया इन कमज़ोर विषयों को मजबूत करने के लिए सरल हिंदी नोट्स और 7-दिन की रिवीजन योजना बनाएं।")
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldBright,
                                contentColor = NavyDeep
                            )
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("AI से कमज़ोर विषय सुधारें", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        items(test.questions.size) { idx ->
            val q = test.questions[idx]
            val userChoice = summary.selectedAnswers[idx]
            val isCorrect = userChoice == q.correctIndex
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    when {
                        userChoice == null -> MaterialTheme.colorScheme.outlineVariant
                        isCorrect -> StudySuccess.copy(alpha = 0.5f)
                        else -> StudyError.copy(alpha = 0.5f)
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Close,
                            contentDescription = null,
                            tint = if (isCorrect) StudySuccess else StudyError,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "प्रश्न ${idx + 1} • ${q.topic}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = q.question, style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "सही उत्तर: ${q.options[q.correctIndex]}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = StudySuccess
                    )
                    if (userChoice != null && !isCorrect) {
                        Text(
                            text = "आपका उत्तर: ${q.options[userChoice]}",
                            style = MaterialTheme.typography.bodySmall,
                            color = StudyError
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "व्याख्या: ${q.explanation}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun ResultStatCol(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontFamily = MonoTimerFontFamily,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.8f)
        )
    }
}

@Composable
private fun TestHistoryAndAnalysisView(
    attempts: List<TestAttempt>,
    onAskAiForWeakTopics: (String) -> Unit
) {
    val avgAccuracy = if (attempts.isEmpty()) 0 else attempts.map { it.accuracyPercent }.average().toInt()
    val frequentWeakTopics = remember(attempts) {
        attempts.flatMap { it.weakTopics }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(5)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (attempts.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.History,
                    title = "अभी कोई टेस्ट रिकॉर्ड नहीं है",
                    description = "पहला मॉक टेस्ट दें — आपकी सटीकता, स्कोर और कमज़ोर विषयों का विश्लेषण यहाँ क्लाउड में सहेजा जाएगा।"
                )
            }
        } else {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "समग्र प्रदर्शन विश्लेषण",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "कुल टेस्ट: ${attempts.size}  •  औसत सटीकता: $avgAccuracy%",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        if (frequentWeakTopics.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "सर्वाधिक ध्यान देने योग्य विषय: ${frequentWeakTopics.joinToString(", ") { "${it.key} (${it.value}×)" }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    val topics = frequentWeakTopics.joinToString(", ") { it.key }
                                    onAskAiForWeakTopics("मेरे पिछले ${attempts.size} मॉक टेस्ट में औसत सटीकता $avgAccuracy% है और मुख्य कमज़ोर विषय $topics हैं। कृपया एक विस्तृत सुधार रणनीति और रिवीजन प्लान हिंदी में दें।")
                                }
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("AI प्रदर्शन विश्लेषण")
                            }
                        }
                    }
                }
            }

            items(attempts, key = { it.id.ifBlank { "${it.testId}_${it.dateKey}_${it.durationSeconds}" } }) { att ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = att.testTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            InfoBadge(
                                label = "${att.accuracyPercent}% सटीकता",
                                containerColor = if (att.accuracyPercent >= 70) StudySuccess.copy(alpha = 0.14f)
                                else MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = if (att.accuracyPercent >= 70) StudySuccess
                                else MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "स्कोर: ${att.score}/${att.totalQuestions} • सही: ${att.correctCount} • गलत: ${att.incorrectCount} • दिनांक: ${att.dateKey}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WrongAnswerAndBookmarkNotebookView(
    bookmarks: List<QuestionBookmark>,
    onReattemptWrongQuestions: (List<QuestionBookmark>) -> Unit
) {
    var filterMode by remember { mutableStateOf("ALL") } // ALL, WRONG, BOOKMARKED
    val wrongOnly = remember(bookmarks) { bookmarks.filter { it.wrongAnswer } }
    val filtered = remember(bookmarks, filterMode) {
        when (filterMode) {
            "WRONG" -> bookmarks.filter { it.wrongAnswer }
            "BOOKMARKED" -> bookmarks.filter { it.bookmarked }
            else -> bookmarks
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = filterMode == "ALL",
                    onClick = { filterMode = "ALL" },
                    label = { Text("सभी (${bookmarks.size})") }
                )
                FilterChip(
                    selected = filterMode == "WRONG",
                    onClick = { filterMode = "WRONG" },
                    label = { Text("गलत प्रश्न (${wrongOnly.size})") }
                )
                FilterChip(
                    selected = filterMode == "BOOKMARKED",
                    onClick = { filterMode = "BOOKMARKED" },
                    label = { Text("बुकमार्क") }
                )
            }
        }

        if (wrongOnly.isNotEmpty()) {
            item {
                Button(
                    onClick = { onReattemptWrongQuestions(wrongOnly) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("reattempt_wrong_questions_button")
                ) {
                    Icon(Icons.Default.Replay, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("गलत प्रश्नों (${wrongOnly.size}) का पुनः अभ्यास टेस्ट शुरू करें", fontWeight = FontWeight.Bold)
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.Bookmark,
                    title = "गलत-उत्तर व बुकमार्क नोटबुक खाली है",
                    description = "मॉक टेस्ट के दौरान कठिन प्रश्न बुकमार्क करें या कोई उत्तर गलत होने पर वह स्वतः यहाँ रिवीजन हेतु सहेजा जाएगा।"
                )
            }
        } else {
            items(filtered, key = { it.id.ifBlank { it.questionId } }) { item ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (item.wrongAnswer) {
                                InfoBadge("गलत हुआ प्रश्न", StudyError.copy(alpha = 0.14f), StudyError)
                            }
                            if (item.bookmarked) {
                                InfoBadge("बुकमार्क", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                            }
                            InfoBadge(item.topic, MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(item.question, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(6.dp))
                        val ansText = item.options.getOrElse(item.correctIndex.toInt()) { "" }
                        Text("सही उत्तर: $ansText", style = MaterialTheme.typography.bodySmall, color = StudySuccess, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("व्याख्या: ${item.explanation}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
