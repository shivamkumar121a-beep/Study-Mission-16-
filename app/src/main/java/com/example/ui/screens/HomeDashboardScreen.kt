package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DoNotDisturbOn
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AdminSubscriptionConfig
import com.example.data.CalendarTask
import com.example.data.CurrentAffairsItem
import com.example.data.EducationalCatalog
import com.example.data.ExamDashboardInfo
import com.example.data.LectureItem
import com.example.data.RevisionCard
import com.example.data.SavedLearningItem
import com.example.data.StudySession
import com.example.data.SuperAppCatalog
import com.example.data.TestAttempt
import com.example.data.UserProfile
import com.example.data.YouTubeFeedService
import com.example.ui.components.InfoBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.formatSecondsToHindiDuration
import com.example.ui.theme.CosmicIndigo
import com.example.ui.theme.CosmicTeal
import com.example.ui.theme.CosmicViolet
import com.example.ui.theme.GoldBright
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.MonoTimerFontFamily
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyLight
import com.example.ui.theme.StudySuccess
import com.example.viewmodel.LiveTimerState
import com.example.viewmodel.TimerMode

@Composable
fun HomeDashboardScreen(
    profile: UserProfile?,
    isGuest: Boolean,
    sessions: List<StudySession>,
    tasks: List<CalendarTask>,
    savedItems: List<SavedLearningItem>,
    liveLectures: List<LectureItem>,
    liveCurrentAffairs: List<CurrentAffairsItem>,
    lastSyncLabel: String,
    attempts: List<TestAttempt>,
    revisionCards: List<RevisionCard>,
    subscriptionConfig: AdminSubscriptionConfig,
    timerState: LiveTimerState,
    todayDateKey: String,
    onOpenAiAssistant: () -> Unit,
    onOpenAiStudyOs: () -> Unit,
    onOpenStudentSos: () -> Unit,
    onOpenAiUniverse: () -> Unit,
    onOpenNeverForget: () -> Unit,
    onOpenNewspapersGhatna: () -> Unit,
    onOpenFocusMode: () -> Unit,
    onOpenStudyTracker: () -> Unit,
    onOpenDailyTest: () -> Unit,
    onOpenClasses: () -> Unit,
    onOpenExamClasses: (String) -> Unit,
    onOpenCurrentAffairs: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenPdfLibrary: () -> Unit,
    onOpenGeoLab: () -> Unit,
    onOpenAnswerEval: () -> Unit,
    onOpenPlannerAnalytics: () -> Unit,
    onOpenCommunityScholarships: () -> Unit,
    onRequestGoogleSignIn: () -> Unit,
    onSelectLecture: (LectureItem) -> Unit,
    onToggleCalendarTask: (String, Boolean) -> Unit
) {
    var selectedExamModal by remember { mutableStateOf<ExamDashboardInfo?>(null) }
    val targetHours = (profile?.dailyTargetHours ?: 16L).coerceAtLeast(1L)
    val todaySavedFocusSec = sessions
        .filter { it.dateKey == todayDateKey }
        .sumOf { it.focusSeconds }
    val todaySavedBreakSec = sessions
        .filter { it.dateKey == todayDateKey }
        .sumOf { it.breakSeconds }

    val totalFocusSecToday = todaySavedFocusSec + timerState.focusSeconds
    val totalBreakSecToday = todaySavedBreakSec + timerState.breakSeconds
    val targetSec = targetHours * 3600L
    val progressFraction = (totalFocusSecToday.toFloat() / targetSec.toFloat()).coerceIn(0f, 1f)
    val progressPercent = (progressFraction * 100).toInt()
    val streakDays = profile?.streakDays ?: 0L

    val upcomingLectures = remember(liveLectures, lastSyncLabel) {
        val stampedCurated = EducationalCatalog.curatedOfficialPlaylists.take(4).map { lec ->
            if (lec.publishedEpochMs > 0L) lec
            else lec.copy(publishedLabel = lastSyncLabel)
        }
        (liveLectures.take(4) + stampedCurated).take(6)
    }
    val todayAffairs = remember(liveCurrentAffairs, lastSyncLabel) {
        val stampedCatalog = EducationalCatalog.currentAffairsList.map { item ->
            if (item.publishedEpochMs > 0L) item
            else item.copy(dateLabel = "${item.dateLabel} • $lastSyncLabel")
        }
        (liveCurrentAffairs + stampedCatalog).take(4)
    }
    val continueItems = savedItems.filter { it.itemType == "LECTURE" }.take(4)
    val todayTasks = tasks.filter { it.dateKey == todayDateKey }.ifEmpty { tasks.take(3) }
    val currentIstClock = remember(lastSyncLabel) { YouTubeFeedService.formatCurrentIstDateTime() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_dashboard_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 0. Live Date, Time & Automatic Daily Sync Bar
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_date_time_sync_bar")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "आज: $currentIstClock",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Sync,
                                contentDescription = null,
                                tint = StudySuccess,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "ऑटो दैनिक अपडेट: $lastSyncLabel",
                                style = MaterialTheme.typography.labelSmall,
                                color = StudySuccess,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 1. Navy Hero Mission Card: Today's 16h Target + Study Hours + Progress Ring + Streak
        item {
            HeroMissionCard(
                studentName = profile?.displayName?.ifBlank { "विद्यार्थी" } ?: "विद्यार्थी",
                examGoal = profile?.examGoal ?: "UGC NET/JRF भूगोल + UPSC",
                targetHours = targetHours,
                focusSeconds = totalFocusSecToday,
                breakSeconds = totalBreakSecToday,
                progressFraction = progressFraction,
                progressPercent = progressPercent,
                streakDays = streakDays,
                isTimerRunning = timerState.mode == TimerMode.FOCUSING,
                onStartTracker = onOpenStudyTracker,
                onStartFocus = onOpenFocusMode
            )
        }

        // Guest Mode Quick Cloud-Sync Banner
        if (isGuest) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "अतिथि मोड सक्रिय (निःशुल्क अध्ययन)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "क्लाउड बैकअप व समुदाय हेतु Google से साइन इन करें।",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Button(
                            onClick = onRequestGoogleSignIn,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("साइन इन")
                        }
                    }
                }
            }
        }

        // 2. Dedicated Prominent Ask AI Study Assistant Button
        item {
            AskAiBannerCard(onClick = onOpenAiAssistant)
        }

        // 2A-0. Optional Admin Live Announcement Banner (synced from Admin Subscription Control)
        if (subscriptionConfig.announcementBanner.isNotBlank()) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "आधिकारिक एडमिन सूचना",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = subscriptionConfig.announcementBanner,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }

        // 2A-1. AI Study Operating System (AI Study Shadow + Student SOS Quick Card)
        item {
            val nextIncomplete = tasks.firstOrNull { !it.completed }?.title ?: "आज का मुख्य अध्याय पूरा करें"
            val dueCardsNow = revisionCards.count { it.nextReviewDateKey <= todayDateKey }
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, CosmicIndigo.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_ai_study_os_card")
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        InfoBadge(
                            label = "AI STUDY OS • डिजिटल साथी",
                            containerColor = CosmicIndigo.copy(alpha = 0.14f),
                            contentColor = CosmicIndigo,
                            icon = Icons.Default.Psychology
                        )
                        Text(
                            text = "8 स्मार्ट सिस्टम →",
                            style = MaterialTheme.typography.labelSmall,
                            color = CosmicIndigo,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { onOpenAiStudyOs() }
                        )
                    }
                    Text(
                        text = "AI Study Shadow — आज का व्यक्तिगत संकेत",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "• अधूरा लक्ष्य: $nextIncomplete\n• 15-मिनट देय रिवीजन: $dueCardsNow कार्ड • Stuck Detector, Study Rescue, Proof of Learning व Offline Brain तैयार हैं।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = onOpenAiStudyOs,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1.2f).testTag("home_open_ai_study_os_btn")
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("AI Study OS खोलें", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = onOpenStudentSos,
                            colors = ButtonDefaults.buttonColors(containerColor = LiveCrimson, contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1f).testTag("home_student_sos_btn")
                        ) {
                            Icon(Icons.Default.SupportAgent, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Student SOS", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 2A. Premium Project: AI Study Universe + AI Never Forget + Daily Newspapers Strip
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(CosmicIndigo, CosmicViolet, CosmicTeal)))
                    .clickable { onOpenAiUniverse() }
                    .padding(16.dp)
                    .testTag("home_ai_study_universe_banner")
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        InfoBadge(
                            label = "PROJECT: AI STUDY UNIVERSE",
                            containerColor = GoldBright.copy(alpha = 0.22f),
                            contentColor = GoldBright,
                            icon = Icons.Default.AutoAwesome
                        )
                        Text(
                            text = "23+ AI टूल्स →",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldBright,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "AI Study Universe & Never Forget System (संपूर्ण हिंदी में)",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "AI Time Machine • Debate Room • Exam Autopsy • Mind Map • Formula Lab • Weakness Detector • Progress Certificate",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = onOpenNeverForget,
                            colors = ButtonDefaults.buttonColors(containerColor = GoldBright, contentColor = NavyDeep),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1f).testTag("home_never_forget_button")
                        ) {
                            Icon(Icons.Default.Psychology, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Never Forget", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                        }
                        Button(
                            onClick = onOpenNewspapersGhatna,
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.18f), contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1f).testTag("home_newspapers_button")
                        ) {
                            Icon(Icons.Default.Newspaper, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("अख़बार व घटना चक्र", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        // 2B. Super App Digital University Modules Strip
        item {
            SectionHeader(
                title = "डिजिटल विश्वविद्यालय टूल्स (Super App)",
                subtitle = "PDF लाइब्रेरी • भूगोल मानचित्र • उत्तर मूल्यांकन • प्लानर व छात्रवृत्ति"
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    SuperModuleTile(
                        icon = Icons.Default.PictureAsPdf,
                        title = "PDF लाइब्रेरी",
                        subtitle = "NCERT, IGNOU, रीडर",
                        accent = MaterialTheme.colorScheme.primary,
                        tag = "home_pdf_library_tile",
                        onClick = onOpenPdfLibrary
                    )
                }
                item {
                    SuperModuleTile(
                        icon = Icons.Default.Map,
                        title = "भूगोल मानचित्र",
                        subtitle = "एटलस व आरेख लैब",
                        accent = StudySuccess,
                        tag = "home_geo_lab_tile",
                        onClick = onOpenGeoLab
                    )
                }
                item {
                    SuperModuleTile(
                        icon = Icons.Default.RateReview,
                        title = "उत्तर मूल्यांकन",
                        subtitle = "Mains & MA जांच",
                        accent = MaterialTheme.colorScheme.secondary,
                        tag = "home_answer_eval_tile",
                        onClick = onOpenAnswerEval
                    )
                }
                item {
                    SuperModuleTile(
                        icon = Icons.Default.Analytics,
                        title = "प्लानर व रिवीजन",
                        subtitle = "विश्लेषण व 1-3-7 दिन",
                        accent = MaterialTheme.colorScheme.tertiary,
                        tag = "home_planner_tile",
                        onClick = onOpenPlannerAnalytics
                    )
                }
                item {
                    SuperModuleTile(
                        icon = Icons.Default.Groups,
                        title = "छात्रवृत्ति व समुदाय",
                        subtitle = "निःशुल्क कोचिंग पोर्टल",
                        accent = NavyLight,
                        tag = "home_community_tile",
                        onClick = onOpenCommunityScholarships
                    )
                }
            }
        }

        // 2C. Dedicated Exam Dashboards Strip (UPSC, UGC NET/JRF, MA Geo, UPPCS, RRB)
        item {
            SectionHeader(
                title = "परीक्षा डैशबोर्ड (पाठ्यक्रम व रणनीति)",
                subtitle = "किसी भी परीक्षा पर टैप कर पाठ्यक्रम व सीधे संसाधन खोलें"
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(SuperAppCatalog.examDashboards, key = { it.id }) { exam ->
                    Card(
                        onClick = { selectedExamModal = exam },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .width(210.dp)
                            .testTag("exam_dashboard_${exam.id}")
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.School, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(exam.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(exam.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        // Revision & Weak Topics Reminder Card
        val dueRevisions = revisionCards.count { it.nextReviewDateKey <= todayDateKey }
        val weakTopicsList = attempts.flatMap { it.weakTopics }.distinct().take(3)
        if (dueRevisions > 0 || weakTopicsList.isNotEmpty()) {
            item {
                Surface(
                    onClick = onOpenPlannerAnalytics,
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "स्मार्ट रिवीजन व कमज़ोर विषय रिमाइंडर",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        if (dueRevisions > 0) {
                            Text(
                                text = "• आज $dueRevisions रिवीजन कार्ड देय हैं (1-3-7-15-30 दिन नियम)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        if (weakTopicsList.isNotEmpty()) {
                            Text(
                                text = "• ध्यान देने योग्य विषय: ${weakTopicsList.joinToString(", ")}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
        }

        // 3. Core Quick Shortcuts (Daily Test, Focus Mode, 16h Tracker, Study Calendar)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickShortcutTile(
                    icon = Icons.Default.Quiz,
                    title = "दैनिक टेस्ट",
                    subtitle = "MCQ अभ्यास",
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_daily_test_shortcut"),
                    onClick = onOpenDailyTest
                )
                QuickShortcutTile(
                    icon = Icons.Default.DoNotDisturbOn,
                    title = "फोकस मोड",
                    subtitle = "ध्यान भंग मुक्त",
                    accent = StudySuccess,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_focus_mode_shortcut"),
                    onClick = onOpenFocusMode
                )
                QuickShortcutTile(
                    icon = Icons.Default.Timer,
                    title = "16h ट्रैकर",
                    subtitle = "विषयवार समय",
                    accent = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_tracker_shortcut"),
                    onClick = onOpenStudyTracker
                )
                QuickShortcutTile(
                    icon = Icons.Default.CalendarMonth,
                    title = "कैलेंडर",
                    subtitle = "लक्ष्य व रिमाइंडर",
                    accent = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_calendar_shortcut"),
                    onClick = onOpenCalendar
                )
            }
        }

        // 4. Continue Learning Section
        if (continueItems.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "अध्ययन जारी रखें (Continue Learning)",
                    subtitle = "आपकी हालिया कक्षाएँ व सेव किए गए वीडियो",
                    actionLabel = "सभी देखें",
                    onActionClick = onOpenClasses
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(continueItems, key = { it.id.ifBlank { it.refId } }) { item ->
                        Card(
                            onClick = { onOpenClasses() },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.width(240.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                InfoBadge(
                                    label = item.category,
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${item.subtitle} • ${item.progressPercent}% पूर्ण",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. Upcoming & Latest Official Live Classes
        item {
            SectionHeader(
                title = "आगामी व नवीनतम आधिकारिक कक्षाएँ",
                subtitle = "Drishti, Khan Sir, Sanskriti, StudyIQ, Utkarsh — बिना भटकाव",
                actionLabel = "कक्षाएँ खोलें",
                onActionClick = onOpenClasses
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(upcomingLectures, key = { it.id }) { lecture ->
                    Card(
                        onClick = { onSelectLecture(lecture) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.width(260.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                InfoBadge(
                                    label = if (lecture.isLiveFeedItem) "ताज़ा अपलोड" else lecture.examCategory,
                                    containerColor = if (lecture.isLiveFeedItem) LiveCrimson.copy(alpha = 0.14f)
                                    else MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = if (lecture.isLiveFeedItem) LiveCrimson
                                    else MaterialTheme.colorScheme.onPrimaryContainer,
                                    icon = Icons.Default.PlayCircle
                                )
                                Text(
                                    text = lecture.language,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = lecture.title,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${lecture.teacherOrChannel} • ${lecture.subject}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = "दिनांक व समय",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = lecture.publishedLabel.ifBlank { lastSyncLabel },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // 6. Today's Current Affairs
        item {
            SectionHeader(
                title = "आज का करेंट अफेयर्स (हिंदी)",
                subtitle = "द हिंदू विश्लेषण, संपादकीय, Utkarsh व UPSC संकलन",
                actionLabel = "पूरा पढ़ें",
                onActionClick = onOpenCurrentAffairs
            )
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                todayAffairs.forEach { item ->
                    CurrentAffairsHomeCard(item = item, onClick = onOpenCurrentAffairs)
                }
            }
        }

        // 7. Personal Study Calendar Preview
        item {
            SectionHeader(
                title = "व्यक्तिगत स्टडी कैलेंडर (आज के लक्ष्य)",
                subtitle = "दैनिक कार्य, परीक्षा तिथियाँ व रिवीजन रिमाइंडर",
                actionLabel = "कैलेंडर खोलें",
                onActionClick = onOpenCalendar
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (todayTasks.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenCalendar() }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "आज का अध्ययन लक्ष्य जोड़ें",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "परीक्षा तिथि, लाइव क्लास समय या रिवीजन रिमाइंडर निर्धारित करें।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    todayTasks.forEach { task ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleCalendarTask(task.id, !task.completed) }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "पूर्ण स्थिति बदलें",
                                    tint = if (task.completed) StudySuccess
                                    else MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${task.dateKey} • ${task.timeLabel.ifBlank { task.subject }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    selectedExamModal?.let { exam ->
        AlertDialog(
            onDismissRequest = { selectedExamModal = null },
            title = { Text(exam.title, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(exam.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    Text("प्रमुख पाठ्यक्रम इकाइयाँ:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    exam.syllabusUnits.forEach { u ->
                        Text("• $u", style = MaterialTheme.typography.bodySmall)
                    }
                    Text("प्रमुख रणनीति: ${exam.freeStrategyTips}", style = MaterialTheme.typography.bodySmall, color = StudySuccess)
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {
                        selectedExamModal = null
                        onOpenDailyTest()
                    }) { Text("मॉक टेस्ट") }
                    Button(onClick = {
                        val filter = exam.classFilterKey
                        selectedExamModal = null
                        onOpenExamClasses(filter)
                    }) { Text("कक्षाएँ खोलें") }
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedExamModal = null }) { Text("बंद करें") }
            }
        )
    }
}

@Composable
private fun SuperModuleTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .width(142.dp)
            .testTag(tag)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = accent.copy(alpha = 0.14f),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun HeroMissionCard(
    studentName: String,
    examGoal: String,
    targetHours: Long,
    focusSeconds: Long,
    breakSeconds: Long,
    progressFraction: Float,
    progressPercent: Int,
    streakDays: Long,
    isTimerRunning: Boolean,
    onStartTracker: () -> Unit,
    onStartFocus: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(NavyDeep, NavyLight)
                )
            )
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_hero_study_banner),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.22f,
            modifier = Modifier.matchParentSize()
        )
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "नमस्ते, $studentName",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    Text(
                        text = "लक्ष्य: $examGoal",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = GoldBright.copy(alpha = 0.22f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = "अध्ययन स्ट्रीक",
                            tint = GoldBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "$streakDays दिन स्ट्रीक",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = GoldBright
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(92.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = 9.dp.toPx()
                        drawArc(
                            color = Color.White.copy(alpha = 0.2f),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = GoldBright,
                            startAngle = -90f,
                            sweepAngle = 360f * progressFraction,
                            useCenter = false,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$progressPercent%",
                            fontFamily = MonoTimerFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color.White
                        )
                        Text(
                            text = "दैनिक लक्ष्य",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "आज का लक्ष्य: $targetHours घंटे एकाग्र अध्ययन",
                        style = MaterialTheme.typography.labelLarge,
                        color = GoldBright
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "केंद्रित अध्ययन: ${formatSecondsToHindiDuration(focusSeconds)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "ब्रेक समय: ${formatSecondsToHindiDuration(breakSeconds)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onStartTracker,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldBright,
                        contentColor = NavyDeep
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("hero_start_tracker_button")
                ) {
                    Text(
                        text = if (isTimerRunning) "टाइमर चालू है" else "अध्ययन शुरू करें",
                        fontWeight = FontWeight.Bold
                    )
                }
                Button(
                    onClick = onStartFocus,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White.copy(alpha = 0.16f),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("hero_focus_mode_button")
                ) {
                    Text(text = "फोकस मोड", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun AskAiBannerCard(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_ask_ai_button")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = NavyDeep,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "AI स्टडी असिस्टेंट",
                        tint = GoldBright,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "AI स्टडी असिस्टेंट से पूछें (हिंदी में)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Text(
                    text = "भूगोल अवधारणा, NET/JRF MCQ, PDF प्रश्नोत्तर, नोट्स व रिवीजन प्लान",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                    maxLines = 2
                )
            }
        }
    }
}

@Composable
private fun QuickShortcutTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = accent.copy(alpha = 0.14f),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CurrentAffairsHomeCard(
    item: CurrentAffairsItem,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Newspaper,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    InfoBadge(
                        label = item.category,
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    InfoBadge(
                        label = item.compilation,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = item.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = "दिनांक व समय",
                        tint = if (item.isLiveRss) LiveCrimson else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "${item.dateLabel} • ${item.sourceName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (item.isLiveRss) LiveCrimson else MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
