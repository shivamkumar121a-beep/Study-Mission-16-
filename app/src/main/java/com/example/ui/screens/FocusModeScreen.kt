package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.DoNotDisturbOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.EducationalCatalog
import com.example.data.NotificationAndDndHelper
import com.example.data.StudyNote
import com.example.ui.components.formatSecondsToHms
import com.example.ui.theme.GoldBright
import com.example.ui.theme.MonoTimerFontFamily
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.StudyError
import com.example.viewmodel.LiveTimerState
import com.example.viewmodel.TimerMode

@Composable
fun FocusModeScreen(
    timerState: LiveTimerState,
    savedNotes: List<StudyNote>,
    onExitFocusMode: () -> Unit,
    onSelectSubject: (String) -> Unit,
    onStartFocus: () -> Unit,
    onStartBreak: () -> Unit,
    onPause: () -> Unit,
    onStopAndSave: () -> Unit,
    onDismissBreakReminder: () -> Unit,
    onSetBreakInterval: (Int) -> Unit,
    onStatusMessage: (String) -> Unit
) {
    BackHandler { onExitFocusMode() }
    val context = LocalContext.current

    var dndSilenceEnabled by remember { mutableStateOf(false) }
    var showStudyOnlyNotes by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose {
            if (dndSilenceEnabled) {
                NotificationAndDndHelper.setFocusSilenceEnabled(context, false)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF06101F), NavyDeep, Color(0xFF0A1D38))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("focus_mode_screen")
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = {
                            if (dndSilenceEnabled) {
                                NotificationAndDndHelper.setFocusSilenceEnabled(context, false)
                            }
                            onExitFocusMode()
                        },
                        modifier = Modifier.testTag("exit_focus_mode_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "फोकस मोड से बाहर निकलें",
                            tint = Color.White
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.DoNotDisturbOn,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "ध्यान-भंग मुक्त फोकस मोड",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = { showStudyOnlyNotes = !showStudyOnlyNotes }) {
                        Icon(
                            Icons.Default.MenuBook,
                            contentDescription = "केवल सेव नोट्स देखें",
                            tint = GoldBright
                        )
                    }
                }
            }

            // Break Reminder Alert
            if (timerState.breakReminderTriggered) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = GoldBright,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "ब्रेक रिमाइंडर (${timerState.breakIntervalMinutes} मिनट पूर्ण)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = NavyDeep,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "आँखों को आराम दें और 5-10 मिनट का लघु विश्राम लें।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NavyDeep
                                )
                            }
                            Button(
                                onClick = {
                                    onDismissBreakReminder()
                                    onStartBreak()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NavyDeep,
                                    contentColor = Color.White
                                )
                            ) {
                                Text("ब्रेक लें")
                            }
                        }
                    }
                }
            }

            // Focused Study Sanctuary Timer
            item {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = Color.White.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "कोई सोशल फ़ीड नहीं • कोई विज्ञापन नहीं • केवल अध्ययन",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldBright,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = formatSecondsToHms(timerState.focusSeconds),
                            fontFamily = MonoTimerFontFamily,
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "विषय: ${timerState.subject}  •  ब्रेक: ${formatSecondsToHms(timerState.breakSeconds)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (timerState.mode != TimerMode.FOCUSING) {
                                Button(
                                    onClick = onStartFocus,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = GoldBright,
                                        contentColor = NavyDeep
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp)
                                        .testTag("focus_mode_start_button")
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("एकाग्र सत्र शुरू करें", fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Button(
                                    onClick = onPause,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White.copy(alpha = 0.2f),
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp)
                                ) {
                                    Icon(Icons.Default.Pause, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("रोकें")
                                }
                            }

                            if (timerState.focusSeconds > 0) {
                                Button(
                                    onClick = onStopAndSave,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = StudyError,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.height(52.dp)
                                ) {
                                    Icon(Icons.Default.Stop, contentDescription = "समाप्त करें")
                                }
                            }
                        }
                    }
                }
            }

            // Subject Selector & Break Interval
            item {
                Text("अध्ययन विषय:", style = MaterialTheme.typography.labelLarge, color = Color.White)
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(EducationalCatalog.studySubjects) { sub ->
                        FilterChip(
                            selected = timerState.subject == sub,
                            onClick = { onSelectSubject(sub) },
                            label = { Text(sub) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldBright,
                                selectedLabelColor = NavyDeep,
                                labelColor = Color.White
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text("ब्रेक रिमाइंडर अंतराल:", style = MaterialTheme.typography.labelLarge, color = Color.White)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(25, 50, 75, 90).forEach { mins ->
                        FilterChip(
                            selected = timerState.breakIntervalMinutes == mins,
                            onClick = { onSetBreakInterval(mins) },
                            label = { Text("$mins मि") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldBright,
                                selectedLabelColor = NavyDeep,
                                labelColor = Color.White
                            )
                        )
                    }
                }
            }

            // Distraction Shield: Notification Silence (DND) & System App Blocking
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.NotificationsOff, contentDescription = null, tint = GoldBright)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "नोटिफिकेशन मौन करें (Do Not Disturb)",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "अध्ययन सत्र के दौरान अनावश्यक अलर्ट रोकें",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.75f)
                                    )
                                }
                            }
                            Switch(
                                checked = dndSilenceEnabled,
                                onCheckedChange = { wantEnable ->
                                    if (NotificationAndDndHelper.isDndAccessGranted(context)) {
                                        val ok = NotificationAndDndHelper.setFocusSilenceEnabled(context, wantEnable)
                                        dndSilenceEnabled = if (ok) wantEnable else false
                                        onStatusMessage(
                                            if (dndSilenceEnabled) "फोकस मौन (DND) सक्रिय किया गया।"
                                            else "सामान्य नोटिफिकेशन बहाल किए गए।"
                                        )
                                    } else {
                                        onStatusMessage("कृपया Android सेटिंग्स में Study Mission 16+ को DND अनुमति दें।")
                                        NotificationAndDndHelper.openDndAccessSettings(context)
                                    }
                                }
                            )
                        }

                        OutlinedButton(
                            onClick = { NotificationAndDndHelper.openDigitalWellbeingOrFocusSettings(context) },
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Android ऐप-ब्लॉकिंग / Digital Wellbeing खोलें")
                        }
                    }
                }
            }

            // Optional Study-Only Quick Saved Notes Viewer
            if (showStudyOnlyNotes) {
                item {
                    Text(
                        text = "केवल आपके सेव किए गए रिवीजन नोट्स (${savedNotes.size})",
                        style = MaterialTheme.typography.titleSmall,
                        color = GoldBright
                    )
                }
                items(savedNotes.take(5), key = { it.id.ifBlank { it.title } }) { note ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.1f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(note.title, style = MaterialTheme.typography.titleSmall, color = Color.White)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = note.content.take(240),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }
}
