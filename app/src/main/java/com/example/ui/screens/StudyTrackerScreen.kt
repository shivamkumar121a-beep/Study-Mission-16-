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
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.EducationalCatalog
import com.example.data.StudySession
import com.example.ui.components.SectionHeader
import com.example.ui.components.formatSecondsToHindiDuration
import com.example.ui.components.formatSecondsToHms
import com.example.ui.theme.GoldBright
import com.example.ui.theme.MonoTimerFontFamily
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.StudyError
import com.example.ui.theme.StudySuccess
import com.example.viewmodel.LiveTimerState
import com.example.viewmodel.TimerMode
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun StudyTrackerScreen(
    timerState: LiveTimerState,
    sessions: List<StudySession>,
    dailyTargetHours: Long,
    streakDays: Long,
    todayDateKey: String,
    onSelectSubject: (String) -> Unit,
    onStartFocus: () -> Unit,
    onStartBreak: () -> Unit,
    onPause: () -> Unit,
    onStopAndSave: (String) -> Unit,
    onManualLog: (subject: String, focusMin: Int, breakMin: Int, summary: String) -> Unit
) {
    var showStopDialog by remember { mutableStateOf(false) }
    var showManualDialog by remember { mutableStateOf(false) }

    val todayFocusSec = sessions.filter { it.dateKey == todayDateKey }.sumOf { it.focusSeconds } + timerState.focusSeconds
    val todayBreakSec = sessions.filter { it.dateKey == todayDateKey }.sumOf { it.breakSeconds } + timerState.breakSeconds
    val targetSec = dailyTargetHours.coerceAtLeast(1L) * 3600L
    val progress = (todayFocusSec.toFloat() / targetSec.toFloat()).coerceIn(0f, 1f)

    // Weekly 7-day breakdown & Monthly stats
    val last7Days = remember(sessions, todayFocusSec) {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dayFmt = SimpleDateFormat("dd", Locale.US)
        (6 downTo 0).map { offset ->
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -offset) }
            val key = sdf.format(cal.time)
            val label = dayFmt.format(cal.time)
            val secs = sessions.filter { it.dateKey == key }.sumOf { it.focusSeconds } +
                if (offset == 0) timerState.focusSeconds else 0L
            Triple(label, secs / 3600f, key == todayDateKey)
        }
    }
    val weeklyTotalSec = remember(last7Days) { (last7Days.sumOf { (it.second * 3600f).toLong() }) }
    val monthlyTotalSec = remember(sessions, todayDateKey) {
        val monthPrefix = todayDateKey.take(7)
        sessions.filter { it.dateKey.startsWith(monthPrefix) }.sumOf { it.focusSeconds } + timerState.focusSeconds
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("study_tracker_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Live 16-Hour Focus & Break Stopwatch Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = NavyDeep,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "16-घंटे स्टडी ट्रैकर",
                            style = MaterialTheme.typography.titleMedium,
                            color = GoldBright,
                            fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.LocalFireDepartment,
                                contentDescription = null,
                                tint = GoldBright,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "$streakDays दिन स्ट्रीक",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = when (timerState.mode) {
                            TimerMode.FOCUSING -> "केंद्रित अध्ययन जारी है — ${timerState.subject}"
                            TimerMode.ON_BREAK -> "ब्रेक समय चालू है"
                            TimerMode.PAUSED -> "टाइमर रुका हुआ है"
                            TimerMode.IDLE -> "विषय चुनें और सत्र शुरू करें"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White.copy(alpha = 0.85f)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Focused Study Time
                    Text(
                        text = formatSecondsToHms(timerState.focusSeconds),
                        fontFamily = MonoTimerFontFamily,
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.testTag("tracker_focus_timer_text")
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Separate Break Time Display
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White.copy(alpha = 0.12f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Coffee,
                                contentDescription = "ब्रेक समय",
                                tint = GoldBright,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "ब्रेक समय: ${formatSecondsToHms(timerState.breakSeconds)}",
                                fontFamily = MonoTimerFontFamily,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Controls: Start/Resume, Break, Pause, Stop & Save
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (timerState.mode != TimerMode.FOCUSING) {
                            Button(
                                onClick = onStartFocus,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GoldBright,
                                    contentColor = NavyDeep
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("tracker_start_button")
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (timerState.focusSeconds > 0) "जारी रखें" else "शुरू करें",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else {
                            Button(
                                onClick = onPause,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White.copy(alpha = 0.2f),
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("tracker_pause_button")
                            ) {
                                Icon(Icons.Default.Pause, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("रोकें")
                            }
                        }

                        if (timerState.mode != TimerMode.ON_BREAK && timerState.focusSeconds > 0) {
                            OutlinedButton(
                                onClick = onStartBreak,
                                border = BorderStroke(1.dp, GoldBright),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldBright),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.Default.Coffee, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("ब्रेक")
                            }
                        }

                        if (timerState.focusSeconds > 0 || timerState.breakSeconds > 0) {
                            Button(
                                onClick = { showStopDialog = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = StudyError,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("tracker_stop_save_button")
                            ) {
                                Icon(Icons.Default.Stop, contentDescription = "समाप्त और सेव करें")
                            }
                        }
                    }
                }
            }
        }

        // Subject-Wise Selector
        item {
            SectionHeader(
                title = "विषय चुनें (Subject-wise Timer)",
                actionLabel = "+ मैनुअल जोड़ें",
                onActionClick = { showManualDialog = true }
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(EducationalCatalog.studySubjects) { subject ->
                    FilterChip(
                        selected = timerState.subject == subject,
                        onClick = { onSelectSubject(subject) },
                        label = { Text(subject) }
                    )
                }
            }
        }

        // Daily Target Completion Card
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "आज की प्रगति (${(progress * 100).toInt()}%)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "लक्ष्य: $dailyTargetHours घंटे",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "केंद्रित समय: ${formatSecondsToHindiDuration(todayFocusSec)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = StudySuccess,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "ब्रेक समय: ${formatSecondsToHindiDuration(todayBreakSec)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Weekly & Monthly Progress Chart (Compose Canvas)
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("साप्ताहिक अध्ययन चार्ट (पिछले 7 दिन)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                text = "सप्ताह: ${formatSecondsToHindiDuration(weeklyTotalSec)}  •  माह: ${formatSecondsToHindiDuration(monthlyTotalSec)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    val primaryBar = MaterialTheme.colorScheme.primary
                    val activeBar = MaterialTheme.colorScheme.secondary
                    val trackColor = MaterialTheme.colorScheme.surfaceVariant
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                    ) {
                        val barCount = last7Days.size.coerceAtLeast(1)
                        val slotWidth = size.width / barCount
                        val barWidth = (slotWidth * 0.52f).coerceAtMost(36.dp.toPx())
                        val maxHours = dailyTargetHours.toFloat().coerceAtLeast(4f)

                        last7Days.forEachIndexed { index, (_, hours, isToday) ->
                            val x = index * slotWidth + (slotWidth - barWidth) / 2f
                            drawRoundRect(
                                color = trackColor,
                                topLeft = Offset(x, 0f),
                                size = Size(barWidth, size.height),
                                cornerRadius = CornerRadius(10f, 10f)
                            )
                            val fillFrac = (hours / maxHours).coerceIn(0f, 1f)
                            val fillHeight = (size.height * fillFrac).coerceAtLeast(if (hours > 0f) 8f else 0f)
                            if (fillHeight > 0f) {
                                drawRoundRect(
                                    color = if (isToday) activeBar else primaryBar,
                                    topLeft = Offset(x, size.height - fillHeight),
                                    size = Size(barWidth, fillHeight),
                                    cornerRadius = CornerRadius(10f, 10f)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        last7Days.forEach { (dayLabel, hours, isToday) ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${String.format(Locale.US, "%.1f", hours)}h",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isToday) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = dayLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }
        }

        // Session History
        item {
            SectionHeader(title = "अध्ययन सत्र इतिहास (${sessions.size})")
        }
        items(sessions.take(20), key = { it.id.ifBlank { "${it.subject}_${it.dateKey}_${it.focusSeconds}" } }) { session ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = session.subject,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        if (session.summary.isNotBlank()) {
                            Text(
                                text = session.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "${session.dateKey} • ब्रेक: ${formatSecondsToHindiDuration(session.breakSeconds)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = formatSecondsToHindiDuration(session.focusSeconds),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }

    if (showStopDialog) {
        var summaryInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showStopDialog = false },
            title = { Text("अध्ययन सत्र सेव करें") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "केंद्रित समय: ${formatSecondsToHindiDuration(timerState.focusSeconds)} | ब्रेक: ${formatSecondsToHindiDuration(timerState.breakSeconds)}"
                    )
                    OutlinedTextField(
                        value = summaryInput,
                        onValueChange = { summaryInput = it },
                        label = { Text("क्या पढ़ा? (वैकल्पिक विवरण)") },
                        placeholder = { Text("उदा. जलवायु विज्ञान व कोपेन मॉडल") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showStopDialog = false
                        onStopAndSave(summaryInput)
                    }
                ) {
                    Text("सेव करें")
                }
            },
            dismissButton = {
                TextButton(onClick = { showStopDialog = false }) { Text("रद्द करें") }
            }
        )
    }

    if (showManualDialog) {
        var manualSubject by remember { mutableStateOf(timerState.subject) }
        var focusMinStr by remember { mutableStateOf("60") }
        var breakMinStr by remember { mutableStateOf("10") }
        var summaryStr by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showManualDialog = false },
            title = { Text("मैनुअल अध्ययन सत्र जोड़ें") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(EducationalCatalog.studySubjects) { sub ->
                            FilterChip(
                                selected = manualSubject == sub,
                                onClick = { manualSubject = sub },
                                label = { Text(sub) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = focusMinStr,
                        onValueChange = { focusMinStr = it.filter { c -> c.isDigit() } },
                        label = { Text("केंद्रित अध्ययन (मिनट)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = breakMinStr,
                        onValueChange = { breakMinStr = it.filter { c -> c.isDigit() } },
                        label = { Text("ब्रेक समय (मिनट)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = summaryStr,
                        onValueChange = { summaryStr = it },
                        label = { Text("विवरण") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showManualDialog = false
                        onManualLog(
                            manualSubject,
                            focusMinStr.toIntOrNull() ?: 60,
                            breakMinStr.toIntOrNull() ?: 0,
                            summaryStr
                        )
                    }
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("दर्ज करें")
                }
            },
            dismissButton = {
                TextButton(onClick = { showManualDialog = false }) { Text("रद्द करें") }
            }
        )
    }
}
