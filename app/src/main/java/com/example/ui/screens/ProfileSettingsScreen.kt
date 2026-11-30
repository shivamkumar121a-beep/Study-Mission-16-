package com.example.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.NotificationAndDndHelper
import com.example.data.UserProfile
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.GoldBright
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.StudyError
import com.example.ui.theme.StudySuccess
import com.example.ui.theme.WhatsAppGreen

@Composable
fun ProfileSettingsScreen(
    profile: UserProfile?,
    isGuest: Boolean,
    currentThemeMode: String,
    notesCount: Int,
    sessionsCount: Int,
    testsCount: Int,
    onUpdateProfile: (
        displayName: String?,
        examGoal: String?,
        dailyTargetHours: Long?,
        language: String?,
        notificationsEnabled: Boolean?,
        focusDndEnabled: Boolean?
    ) -> Unit,
    onUpdateThemeMode: (String) -> Unit,
    onRequestGoogleSignIn: () -> Unit,
    onExportPersonalBackup: () -> Unit,
    onDeleteAccountAndData: () -> Unit,
    onLogout: () -> Unit,
    onStatusMessage: (String) -> Unit
) {
    val context = LocalContext.current

    var displayName by remember(profile?.displayName) { mutableStateOf(profile?.displayName ?: "") }
    var examGoal by remember(profile?.examGoal) { mutableStateOf(profile?.examGoal ?: "UGC NET/JRF भूगोल + UPSC") }
    var targetHours by remember(profile?.dailyTargetHours) { mutableFloatStateOf((profile?.dailyTargetHours ?: 16L).toFloat()) }
    var language by remember(profile?.language) { mutableStateOf(profile?.language ?: "hi") }
    var notificationsEnabled by remember(profile?.notificationsEnabled) { mutableStateOf(profile?.notificationsEnabled ?: true) }
    var focusDndEnabled by remember(profile?.focusDndEnabled) { mutableStateOf(profile?.focusDndEnabled ?: false) }
    var showPrivacyTermsDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            notificationsEnabled = true
            onUpdateProfile(null, null, null, null, true, null)
            NotificationAndDndHelper.sendStudyNotification(
                context,
                "Study Mission 16+ अलर्ट सक्रिय",
                "अब आपको अध्ययन लक्ष्य और लाइव कक्षा रिमाइंडर प्राप्त होंगे।"
            )
        } else {
            onStatusMessage("नोटिफिकेशन अनुमति अस्वीकृत की गई। आप Android सेटिंग्स से इसे चालू कर सकते हैं।")
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("profile_settings_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Profile Header Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = NavyDeep,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!profile?.photoUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = profile?.photoUrl,
                            contentDescription = "प्रोफ़ाइल फ़ोटो",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(GoldBright.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = "प्रोफ़ाइल आइकन",
                                tint = GoldBright,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile?.displayName?.ifBlank { "विद्यार्थी" } ?: "विद्यार्थी",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = profile?.email ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "नोट्स: $notesCount • सत्र: $sessionsCount • टेस्ट: $testsCount",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldBright
                        )
                    }
                }
            }
        }

        // Guest Mode Upgrade CTA
        if (isGuest) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "अतिथि मोड (ऑन-डिवाइस सत्र)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "अपने नोट्स, 16-घंटे ट्रैकर, रिवीजन कार्ड और टेस्ट स्कोर को क्लाउड में सिंक करने एवं समुदाय से जुड़ने के लिए Google से साइन इन करें।",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Button(
                            onClick = onRequestGoogleSignIn,
                            modifier = Modifier.fillMaxWidth().testTag("profile_guest_signin_button")
                        ) {
                            Text("Google से साइन इन करें (क्लाउड सिंक)")
                        }
                    }
                }
            }
        }

        // Personal Details & Exam Preparation Goal
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("व्यक्तिगत विवरण व परीक्षा लक्ष्य", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { displayName = it },
                        label = { Text("आपका नाम") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = examGoal,
                        onValueChange = { examGoal = it },
                        label = { Text("परीक्षा तैयारी लक्ष्य (Exam Goal)") },
                        placeholder = { Text("उदा. MA भूगोल, UGC NET/JRF, UPSC, UPPCS") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "दैनिक अध्ययन लक्ष्य: ${targetHours.toInt()} घंटे प्रतिदिन",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Slider(
                        value = targetHours,
                        onValueChange = { targetHours = it },
                        valueRange = 4f..18f,
                        steps = 13
                    )
                    Button(
                        onClick = {
                            onUpdateProfile(
                                displayName.trim().ifBlank { null },
                                examGoal.trim().ifBlank { null },
                                targetHours.toLong(),
                                language,
                                notificationsEnabled,
                                focusDndEnabled
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("save_profile_button")
                    ) {
                        Text("प्रोफ़ाइल सहेजें")
                    }
                }
            }
        }

        // Theme (Light / Dark / System) & Language Settings
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("थीम और भाषा सेटिंग्स", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("ऐप थीम (नेवी ब्लू और सफ़ेद / डार्क मोड):", style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("light" to "लाइट मोड", "dark" to "डार्क मोड", "system" to "सिस्टम").forEach { (mode, label) ->
                            FilterChip(
                                selected = currentThemeMode == mode,
                                onClick = { onUpdateThemeMode(mode) },
                                label = { Text(label) },
                                modifier = Modifier.testTag("theme_chip_$mode")
                            )
                        }
                    }

                    Text("अध्ययन भाषा (Multi-language — हिंदी प्राथमिक):", style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = language == "hi",
                            onClick = {
                                language = "hi"
                                onUpdateProfile(null, null, null, "hi", null, null)
                            },
                            label = { Text("हिंदी (प्राथमिक)") }
                        )
                        FilterChip(
                            selected = language == "hi-en",
                            onClick = {
                                language = "hi-en"
                                onUpdateProfile(null, null, null, "hi-en", null, null)
                            },
                            label = { Text("हिंदी + English") }
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = language == "en",
                            onClick = {
                                language = "en"
                                onUpdateProfile(null, null, null, "en", null, null)
                            },
                            label = { Text("English (Hindi Support)") }
                        )
                        FilterChip(
                            selected = language == "regional",
                            onClick = {
                                language = "regional"
                                onUpdateProfile(null, null, null, "regional", null, null)
                            },
                            label = { Text("अन्य भारतीय भाषाएँ") }
                        )
                    }
                }
            }
        }

        // Notifications, Cloud Backup & Privacy
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("नोटिफिकेशन, बैकअप और गोपनीयता", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("अध्ययन व लाइव क्लास रिमाइंडर", style = MaterialTheme.typography.titleSmall)
                                Text("दैनिक लक्ष्य व ब्रेक अलर्ट", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Switch(
                            checked = notificationsEnabled,
                            onCheckedChange = { wantEnable ->
                                if (wantEnable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    notificationsEnabled = wantEnable
                                    onUpdateProfile(null, null, null, null, wantEnable, null)
                                }
                            }
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CloudDone, contentDescription = null, tint = StudySuccess)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("क्लाउड सिंक्रोनाइज़ेशन व ऑफ़लाइन बैकअप सक्रिय", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "आपके सभी नोट्स, टेस्ट स्कोर और 16-घंटे अध्ययन रिकॉर्ड Firebase क्लाउड में सुरक्षित व ऑफ़लाइन उपलब्ध हैं।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("गोपनीयता सुरक्षा (Zero-Trust)", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "आपका डेटा केवल आपके खाते के लिए निजी रूप से सुरक्षित है। कोई विज्ञापन या तृतीय-पक्ष ट्रैकिंग नहीं।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = onExportPersonalBackup,
                            modifier = Modifier.weight(1f).testTag("export_backup_button")
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("डेटा निर्यात", style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = { showPrivacyTermsDialog = true },
                            modifier = Modifier.weight(1f).testTag("privacy_terms_button")
                        ) {
                            Icon(Icons.Default.Policy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("नीति व शर्तें", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        // Developer Support & Official Contact Card (WhatsApp + Instagram)
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("developer_support_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.SupportAgent,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "संपर्क एवं सहायता (Developer Support)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "किसी भी सुझाव, तकनीकी सहायता या अध्ययन सामग्री के अनुरोध के लिए सीधे WhatsApp या Instagram पर जुड़ें:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = WhatsAppGreen.copy(alpha = 0.10f),
                        border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Chat,
                                    contentDescription = "WhatsApp",
                                    tint = WhatsAppGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "WhatsApp सहायता",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = WhatsAppGreen,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "+91 6392438263",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        openExternalUrl(
                                            context,
                                            "https://wa.me/916392438263?text=Namaste%2C%20Study%20Mission%2016%2B%20App%20se%20sahayata%20chahiye."
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = WhatsAppGreen,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("profile_whatsapp_chat_button")
                                ) {
                                    Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("WhatsApp चैट", fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                        clipboard?.setPrimaryClip(ClipData.newPlainText("WhatsApp Number", "6392438263"))
                                        onStatusMessage("WhatsApp नंबर 6392438263 कॉपी हो गया!")
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("profile_copy_whatsapp_button")
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "नंबर कॉपी करें", modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("कॉपी")
                                }
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = { openExternalUrl(context, "https://www.instagram.com/dakshshiivam/") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("profile_instagram_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Instagram",
                            tint = Color(0xFFE1306C),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("My Instagram • @dakshshiivam", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Logout / Exit Guest & Delete Account Controls
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onLogout,
                    border = BorderStroke(1.dp, StudyError),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = StudyError),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("logout_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isGuest) "अतिथि सत्र से बाहर निकलें" else "लॉगआउट करें (Sign Out)",
                        fontWeight = FontWeight.Bold
                    )
                }

                if (!isGuest) {
                    TextButton(
                        onClick = { showDeleteAccountDialog = true },
                        colors = ButtonDefaults.textButtonColors(contentColor = StudyError),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("delete_account_button")
                    ) {
                        Icon(Icons.Default.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("मेरा खाता और सारा क्लाउड डेटा स्थायी रूप से हटाएं")
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    if (showPrivacyTermsDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyTermsDialog = false },
            title = { Text("गोपनीयता नीति व सेवा की शर्तें") },
            text = {
                Text(
                    text = "1. Study Mission 16+ विद्यार्थियों का कोई भी डेटा तृतीय-पक्ष को नहीं बेचता।\n" +
                        "2. आपके नोट्स, टेस्ट स्कोर, स्टडी सत्र, रिवीजन कार्ड और PDF लाइब्रेरी Firebase Firestore में केवल आपकी User ID के अंतर्गत निजी रूप से सुरक्षित हैं।\n" +
                        "3. आप ऊपर दिए 'डेटा निर्यात' बटन से कभी भी अपने डेटा की बैकअप कॉपी डाउनलोड कर सकते हैं।\n" +
                        "4. आप नीचे दिए विकल्प से अपना खाता और सारा क्लाउड डेटा स्थायी रूप से हटा सकते हैं।\n" +
                        "5. सभी YouTube, NCERT, IGNOU और छात्रवृत्ति लिंक आधिकारिक स्रोतों के हैं; किसी भी सशुल्क या कॉपीराइट सामग्री को बायपास नहीं किया जाता।",
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyTermsDialog = false }) { Text("बंद करें") }
            }
        )
    }

    if (showDeleteAccountDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAccountDialog = false },
            title = { Text("खाता स्थायी रूप से हटाएं?") },
            text = {
                Text(
                    text = "चेतावनी: इस क्रिया से आपके सभी क्लाउड नोट्स, 16-घंटे स्टडी सत्र, टेस्ट इतिहास, रिवीजन कार्ड और खाता स्थायी रूप से हट जाएंगे। क्या आप आगे बढ़ना चाहते हैं?",
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteAccountDialog = false
                        onDeleteAccountAndData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StudyError, contentColor = Color.White)
                ) {
                    Text("हाँ, स्थायी रूप से हटाएं")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAccountDialog = false }) { Text("रद्द करें") }
            }
        )
    }
}
