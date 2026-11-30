package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.CalendarTask
import com.example.data.EducationalCatalog
import com.example.data.NotificationAndDndHelper
import com.example.data.StudySession
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InfoBadge
import com.example.ui.theme.StudyError
import com.example.ui.theme.StudySuccess
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun StudyCalendarScreen(
    tasks: List<CalendarTask>,
    sessions: List<StudySession>,
    todayDateKey: String,
    onAddTask: (CalendarTask) -> Unit,
    onToggleTask: (String, Boolean) -> Unit,
    onDeleteTask: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedDateKey by remember { mutableStateOf(todayDateKey) }
    var weeklyViewOnly by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }

    val studiedDates = remember(sessions) { sessions.map { it.dateKey }.toSet() }
    val taskDates = remember(tasks) { tasks.map { it.dateKey }.toSet() }

    val monthInfo = remember {
        val cal = Calendar.getInstance()
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH)
        val monthTitle = SimpleDateFormat("MMMM yyyy", Locale("hi", "IN")).format(cal.time)
        val maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        cal.set(Calendar.DAY_OF_MONTH, 1)
        val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1 // 0=Sun..6=Sat
        Triple(monthTitle, maxDays, Pair(year, month to firstDayOfWeek))
    }

    val year = monthInfo.third.first
    val monthZeroBased = monthInfo.third.second.first
    val firstOffset = monthInfo.third.second.second
    val maxDays = monthInfo.second

    val selectedTasks = remember(tasks, selectedDateKey) {
        tasks.filter { it.dateKey == selectedDateKey }
    }
    val completedCount = tasks.count { it.completed }
    val missedCount = tasks.count { !it.completed && it.dateKey < todayDateKey }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("study_calendar_screen")
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Summary Row: Completed, Missed, View Toggle
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        InfoBadge(
                            label = "पूर्ण: $completedCount",
                            containerColor = StudySuccess.copy(alpha = 0.14f),
                            contentColor = StudySuccess
                        )
                        InfoBadge(
                            label = "छूटे कार्य: $missedCount",
                            containerColor = StudyError.copy(alpha = 0.14f),
                            contentColor = StudyError
                        )
                    }
                    FilterChip(
                        selected = weeklyViewOnly,
                        onClick = { weeklyViewOnly = !weeklyViewOnly },
                        label = { Text(if (weeklyViewOnly) "साप्ताहिक" else "मासिक") }
                    )
                }
            }

            // Monthly / Weekly Calendar Grid
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = monthInfo.first,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        if (weeklyViewOnly) {
                            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                            val dayNameFmt = SimpleDateFormat("EEE", Locale("hi", "IN"))
                            val dayNumFmt = SimpleDateFormat("dd", Locale.US)
                            val weekDays = (-2..4).map { offset ->
                                val c = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, offset) }
                                Triple(sdf.format(c.time), dayNameFmt.format(c.time), dayNumFmt.format(c.time))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                weekDays.forEach { (key, dName, dNum) ->
                                    val isSelected = key == selectedDateKey
                                    val hasStreak = key in studiedDates
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                                            .clickable { selectedDateKey = key }
                                            .padding(horizontal = 8.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = dName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = dNum,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                        if (hasStreak) {
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isSelected) Color.White else StudySuccess)
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                listOf("रवि", "सोम", "मंगल", "बुध", "गुरु", "शुक्र", "शनि").forEach { d ->
                                    Text(
                                        text = d,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            val totalCells = firstOffset + maxDays
                            val rows = (totalCells + 6) / 7
                            for (r in 0 until rows) {
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    for (c in 0 until 7) {
                                        val dayNum = r * 7 + c - firstOffset + 1
                                        if (dayNum in 1..maxDays) {
                                            val key = String.format(Locale.US, "%04d-%02d-%02d", year, monthZeroBased + 1, dayNum)
                                            val isSelected = key == selectedDateKey
                                            val isToday = key == todayDateKey
                                            val hasStreak = key in studiedDates
                                            val hasTask = key in taskDates
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .padding(2.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(
                                                        when {
                                                            isSelected -> MaterialTheme.colorScheme.primary
                                                            isToday -> MaterialTheme.colorScheme.primaryContainer
                                                            else -> Color.Transparent
                                                        }
                                                    )
                                                    .clickable { selectedDateKey = key }
                                                    .padding(vertical = 6.dp)
                                            ) {
                                                Text(
                                                    text = "$dayNum",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                                                    color = when {
                                                        isSelected -> Color.White
                                                        isToday -> MaterialTheme.colorScheme.onPrimaryContainer
                                                        else -> MaterialTheme.colorScheme.onSurface
                                                    }
                                                )
                                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                    if (hasStreak) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(5.dp)
                                                                .clip(CircleShape)
                                                                .background(if (isSelected) Color.White else StudySuccess)
                                                        )
                                                    }
                                                    if (hasTask) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(5.dp)
                                                                .clip(CircleShape)
                                                                .background(if (isSelected) Color.White else MaterialTheme.colorScheme.secondary)
                                                        )
                                                    }
                                                }
                                            }
                                        } else {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "दिनांक $selectedDateKey के लक्ष्य व कार्यक्रम (${selectedTasks.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (selectedTasks.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.CalendarMonth,
                        title = "इस तिथि पर कोई कार्य निर्धारित नहीं है",
                        description = "दैनिक लक्ष्य, परीक्षा तिथि, लाइव क्लास या रिवीजन रिमाइंडर जोड़ने के लिए '+' दबाएं।"
                    )
                }
            } else {
                items(selectedTasks, key = { it.id.ifBlank { "${it.title}_${it.dateKey}" } }) { task ->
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
                            IconButton(onClick = { onToggleTask(task.id, !task.completed) }) {
                                Icon(
                                    imageVector = if (task.completed) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                    contentDescription = "पूर्ण स्थिति बदलें",
                                    tint = if (task.completed) StudySuccess else MaterialTheme.colorScheme.outline
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                InfoBadge(
                                    label = categoryHindiLabel(task.category),
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = task.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${task.timeLabel.ifBlank { "पूर्ण दिन" }} • ${task.subject.ifBlank { "सामान्य" }}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (task.reminderEnabled) {
                                IconButton(
                                    onClick = {
                                        NotificationAndDndHelper.sendStudyNotification(
                                            context = context,
                                            title = "अध्ययन रिमाइंडर: ${categoryHindiLabel(task.category)}",
                                            body = "${task.title} (${task.dateKey} ${task.timeLabel})"
                                        )
                                    }
                                ) {
                                    Icon(
                                        Icons.Default.NotificationsActive,
                                        contentDescription = "रिमाइंडर भेजें",
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                            IconButton(onClick = { onDeleteTask(task.id) }) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "कार्य हटाएं",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .testTag("add_calendar_task_fab")
        ) {
            Icon(Icons.Default.Add, contentDescription = "नया कैलेंडर लक्ष्य जोड़ें")
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("TARGET") }
        var subject by remember { mutableStateOf("भूगोल (Geography)") }
        var timeLabel by remember { mutableStateOf("07:00 AM") }
        var notes by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("कैलेंडर लक्ष्य जोड़ें ($selectedDateKey)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("लक्ष्य / परीक्षा / कक्षा का नाम") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("TARGET", "EXAM", "LIVE_CLASS", "TEST", "REVISION")) { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(categoryHindiLabel(cat)) }
                            )
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(EducationalCatalog.studySubjects) { sub ->
                            FilterChip(
                                selected = subject == sub,
                                onClick = { subject = sub },
                                label = { Text(sub) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = timeLabel,
                        onValueChange = { timeLabel = it },
                        label = { Text("समय (उदा. 08:00 AM)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("टिप्पणी (वैकल्पिक)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            onAddTask(
                                CalendarTask(
                                    title = title.trim(),
                                    category = category,
                                    subject = subject,
                                    dateKey = selectedDateKey,
                                    timeLabel = timeLabel,
                                    completed = false,
                                    reminderEnabled = true,
                                    notes = notes
                                )
                            )
                            showAddDialog = false
                        }
                    }
                ) {
                    Text("जोड़ें")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("रद्द करें") }
            }
        )
    }
}

private fun categoryHindiLabel(cat: String): String = when (cat) {
    "EXAM" -> "परीक्षा तिथि"
    "LIVE_CLASS" -> "लाइव कक्षा"
    "TEST" -> "टेस्ट शेड्यूल"
    "REVISION" -> "रिवीजन रिमाइंडर"
    else -> "दैनिक लक्ष्य"
}
