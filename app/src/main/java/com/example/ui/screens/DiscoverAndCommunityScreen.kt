package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.AdminSubscriptionConfig
import com.example.data.CommunityPost
import com.example.data.ContentReport
import com.example.data.CuratedResource
import com.example.data.SuperAppCatalog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InfoBadge
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.GoldBright
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.StudyError
import com.example.ui.theme.StudySuccess

@Composable
fun DiscoverAndCommunityScreen(
    initialTab: Int = 0, // 0 = छात्रवृत्ति, 1 = समुदाय, 2 = एडमिन व स्थिति
    isGuest: Boolean,
    isAdmin: Boolean,
    currentUserId: String?,
    communityPosts: List<CommunityPost>,
    contentReports: List<ContentReport>,
    curatedResources: List<CuratedResource>,
    subscriptionConfig: AdminSubscriptionConfig,
    onRequestGoogleSignIn: () -> Unit,
    onCreatePost: (groupTag: String, title: String, body: String) -> Unit,
    onLikePost: (CommunityPost) -> Unit,
    onDeletePost: (String) -> Unit,
    onReportPost: (postId: String, reason: String) -> Unit,
    onAddAdminResource: (CuratedResource) -> Unit,
    onResolveReport: (reportId: String, status: String) -> Unit,
    onSaveSubscriptionConfig: (AdminSubscriptionConfig) -> Unit
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 2)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("discover_community_screen")
    ) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("छात्रवृत्ति व फ्री शिक्षा", fontWeight = FontWeight.SemiBold) })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("अध्ययन समुदाय", fontWeight = FontWeight.SemiBold) })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("स्थिति व एडमिन", fontWeight = FontWeight.SemiBold) })
        }

        when (selectedTab) {
            0 -> ScholarshipsDiscoveryTab(curatedResources = curatedResources)
            1 -> StudyCommunityTab(
                isGuest = isGuest,
                isAdmin = isAdmin,
                currentUserId = currentUserId,
                posts = communityPosts,
                onRequestGoogleSignIn = onRequestGoogleSignIn,
                onCreatePost = onCreatePost,
                onLikePost = onLikePost,
                onDeletePost = onDeletePost,
                onReportPost = onReportPost
            )
            else -> AdminAndFeatureStatusTab(
                isAdmin = isAdmin,
                reports = contentReports,
                curatedResources = curatedResources,
                subscriptionConfig = subscriptionConfig,
                onAddAdminResource = onAddAdminResource,
                onResolveReport = onResolveReport,
                onSaveSubscriptionConfig = onSaveSubscriptionConfig
            )
        }
    }
}

@Composable
private fun ScholarshipsDiscoveryTab(curatedResources: List<CuratedResource>) {
    val context = LocalContext.current
    val extraScholarships = curatedResources.filter { it.resourceType == "SCHOLARSHIP" || it.resourceType == "ANNOUNCEMENT" }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "पारदर्शिता सूचना: यहाँ केवल आधिकारिक सरकारी छात्रवृत्ति व निःशुल्क शिक्षा पोर्टल सूचीबद्ध हैं। हम किसी छात्रवृत्ति की गारंटी नहीं देते — पात्रता और अंतिम तिथि की पुष्टि सदैव आधिकारिक वेबसाइट पर करें।",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        if (extraScholarships.isNotEmpty()) {
            items(extraScholarships, key = { it.id }) { res ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        InfoBadge(label = "सत्यापित एडमिन घोषणा", containerColor = StudySuccess.copy(alpha = 0.14f), contentColor = StudySuccess)
                        Text(res.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(res.subtitle, style = MaterialTheme.typography.bodySmall)
                        if (res.url.isNotBlank()) {
                            OutlinedButton(onClick = { openExternalUrl(context, res.url) }) {
                                Text("आधिकारिक लिंक खोलें")
                            }
                        }
                    }
                }
            }
        }

        items(SuperAppCatalog.scholarshipDirectory, key = { it.id }) { item ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        InfoBadge(
                            label = item.category,
                            containerColor = StudySuccess.copy(alpha = 0.14f),
                            contentColor = StudySuccess,
                            icon = Icons.Default.School
                        )
                    }
                    Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(item.authority, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text("पात्रता: ${item.eligibility}", style = MaterialTheme.typography.bodySmall)
                    Text("लाभ: ${item.benefitSummary}", style = MaterialTheme.typography.bodySmall)
                    Text("अनुमानित समय-सीमा: ${item.typicalTimeline}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = { openExternalUrl(context, item.officialUrl) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("आधिकारिक पोर्टल पर आवेदन/जानकारी देखें")
                    }
                }
            }
        }
    }
}

@Composable
private fun StudyCommunityTab(
    isGuest: Boolean,
    isAdmin: Boolean,
    currentUserId: String?,
    posts: List<CommunityPost>,
    onRequestGoogleSignIn: () -> Unit,
    onCreatePost: (String, String, String) -> Unit,
    onLikePost: (CommunityPost) -> Unit,
    onDeletePost: (String) -> Unit,
    onReportPost: (String, String) -> Unit
) {
    if (isGuest) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            EmptyStateCard(
                icon = Icons.Default.Forum,
                title = "अध्ययन समुदाय के लिए Google साइन-इन करें",
                description = "सुरक्षित, स्पैम-मुक्त भूगोल, UPSC और NET/JRF चर्चा समूहों में भाग लेने, संदेह पूछने और पोस्ट करने के लिए Google खाता साइन-इन आवश्यक है।"
            )
            Spacer(modifier = Modifier.height(14.dp))
            Button(onClick = onRequestGoogleSignIn, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                Text("Google से साइन इन करें")
            }
        }
        return
    }

    var selectedGroup by remember { mutableStateOf("सभी चर्चा") }
    var showCreateDialog by remember { mutableStateOf(false) }
    var reportingPostId by remember { mutableStateOf<String?>(null) }

    val filteredPosts = remember(posts, selectedGroup) {
        if (selectedGroup == "सभी चर्चा") posts else posts.filter { it.groupTag == selectedGroup }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("अध्ययन समूह व संदेह मंच", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Button(onClick = { showCreateDialog = true }, modifier = Modifier.testTag("create_community_post_button")) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("नई चर्चा")
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SuperAppCatalog.communityGroups) { grp ->
                    FilterChip(selected = selectedGroup == grp, onClick = { selectedGroup = grp }, label = { Text(grp) })
                }
            }
        }

        if (filteredPosts.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.Forum,
                    title = "अभी इस समूह में कोई पोस्ट नहीं है",
                    description = "ऊपर 'नई चर्चा' दबाकर पहला भूगोल/UPSC प्रश्न, संदेह या दैनिक 16-घंटे अध्ययन लक्ष्य साझा करें।"
                )
            }
        } else {
            items(filteredPosts, key = { it.id.ifBlank { it.title } }) { post ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            InfoBadge(
                                label = post.groupTag,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(post.authorName, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        Text(post.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(post.body, style = MaterialTheme.typography.bodySmall)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(onClick = { onLikePost(post) }) {
                                Icon(Icons.Default.ThumbUp, contentDescription = "समर्थन", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("उपयोगी (${post.likesCount})")
                            }
                            Row {
                                IconButton(onClick = { reportingPostId = post.id }) {
                                    Icon(Icons.Default.Flag, contentDescription = "रिपोर्ट करें", modifier = Modifier.size(18.dp))
                                }
                                if (post.authorId == currentUserId || isAdmin) {
                                    IconButton(onClick = { onDeletePost(post.id) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "हटाएं", tint = StudyError, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var groupTag by remember { mutableStateOf("भूगोल (Geography)") }
        var title by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("समुदाय में नई चर्चा / संदेह पोस्ट करें") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(SuperAppCatalog.communityGroups.drop(1)) { g ->
                            FilterChip(selected = groupTag == g, onClick = { groupTag = g }, label = { Text(g) })
                        }
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("शीर्षक / प्रश्न") }, singleLine = true)
                    OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("विवरण (कृपया व्यक्तिगत फोन/ईमेल न लिखें)") }, minLines = 3)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank() && body.isNotBlank()) {
                        onCreatePost(groupTag, title.trim(), body.trim())
                        showCreateDialog = false
                    }
                }) { Text("प्रकाशित करें") }
            },
            dismissButton = { TextButton(onClick = { showCreateDialog = false }) { Text("रद्द करें") } }
        )
    }

    reportingPostId?.let { pid ->
        var reason by remember { mutableStateOf("स्पैम / अनुपयुक्त शैक्षणिक सामग्री") }
        AlertDialog(
            onDismissRequest = { reportingPostId = null },
            title = { Text("पोस्ट रिपोर्ट करें (मॉडरेशन)") },
            text = {
                OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("रिपोर्ट का कारण") })
            },
            confirmButton = {
                Button(onClick = {
                    onReportPost(pid, reason)
                    reportingPostId = null
                }) { Text("रिपोर्ट भेजें") }
            },
            dismissButton = { TextButton(onClick = { reportingPostId = null }) { Text("रद्द करें") } }
        )
    }
}

@Composable
private fun AdminAndFeatureStatusTab(
    isAdmin: Boolean,
    reports: List<ContentReport>,
    curatedResources: List<CuratedResource>,
    subscriptionConfig: AdminSubscriptionConfig,
    onAddAdminResource: (CuratedResource) -> Unit,
    onResolveReport: (String, String) -> Unit,
    onSaveSubscriptionConfig: (AdminSubscriptionConfig) -> Unit
) {
    val context = LocalContext.current
    var resType by remember { mutableStateOf("TEACHER") }
    var resTitle by remember { mutableStateOf("") }
    var resSub by remember { mutableStateOf("") }
    var resCategory by remember { mutableStateOf("भूगोल (Geography)") }
    var resUrl by remember { mutableStateOf("https://") }
    var resPricing by remember { mutableStateOf("FREE") }

    // Editable Admin Future Subscription Config state
    var subEnabled by remember(subscriptionConfig) { mutableStateOf(subscriptionConfig.subscriptionEnabled) }
    var launchLabel by remember(subscriptionConfig) { mutableStateOf(subscriptionConfig.plannedLaunchLabel) }
    var monthlyStr by remember(subscriptionConfig) { mutableStateOf(subscriptionConfig.monthlyPriceInr.toString()) }
    var quarterlyStr by remember(subscriptionConfig) { mutableStateOf(subscriptionConfig.quarterlyPriceInr.toString()) }
    var yearlyStr by remember(subscriptionConfig) { mutableStateOf(subscriptionConfig.yearlyPriceInr.toString()) }
    var trialDaysStr by remember(subscriptionConfig) { mutableStateOf(subscriptionConfig.freeTrialDays.toString()) }
    var passCode by remember(subscriptionConfig) { mutableStateOf(subscriptionConfig.scholarshipPassCode) }
    var ewsAlwaysFree by remember(subscriptionConfig) { mutableStateOf(subscriptionConfig.ewsScholarshipAlwaysFree) }
    var bannerText by remember(subscriptionConfig) { mutableStateOf(subscriptionConfig.announcementBanner) }
    var selectedProModules by remember(subscriptionConfig) { mutableStateOf(subscriptionConfig.proModules.toSet()) }

    val allToggleableModules = listOf(
        "AI Study Universe Pro",
        "असीमित Mains उत्तर मूल्यांकन",
        "AI Exam Prediction Lab",
        "AI Study OS Pro",
        "AI Debate Room",
        "विस्तृत मॉक टेस्ट सीरीज़"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Admin Content Management Panel (Strictly Role-Gated)
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = NavyDeep,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = GoldBright)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isAdmin) "अधिकृत एडमिन प्रबंधन पैनल (सक्रिय)" else "एडमिन नियंत्रण (केवल अधिकृत व्यवस्थापक हेतु)",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = if (isAdmin) {
                            "आप भविष्य का Subscription सिस्टम (Free → Paid स्विच, कीमत, स्कॉलरशिप फ्री-पास कोड, घोषणा बैनर), सत्यापित शिक्षक/चैनल और रिपोर्ट यहीं से नियंत्रित कर सकते हैं।"
                        } else {
                            "सामग्री प्रबंधन और भविष्य की सदस्यता सेटिंग केवल सत्यापित एडमिन (${SuperAppCatalog.ADMIN_EMAIL}) के लिए सुरक्षित हैं। वर्तमान स्थिति: ${if (subscriptionConfig.subscriptionEnabled) "सदस्यता मोड सक्रिय" else "100% निःशुल्क अध्ययन मोड"}।"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }

        // Admin Future Subscription Control Panel (Free Now -> Enable in 1-2 Months Without Rebuild)
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, if (subEnabled) MaterialTheme.colorScheme.secondary else StudySuccess),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_subscription_control_card")
            ) {
                Column(modifier = Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Subscription कंट्रोल (भविष्य मोनेटाइजेशन)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (subEnabled) "सदस्यता मोड: सक्रिय (Pro मॉड्यूल पेड)" else "वर्तमान स्थिति: 100% निःशुल्क (सभी छात्रों के लिए फ्री)",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (subEnabled) MaterialTheme.colorScheme.secondary else StudySuccess,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        if (isAdmin) {
                            Switch(
                                checked = subEnabled,
                                onCheckedChange = { subEnabled = it },
                                modifier = Modifier.testTag("admin_subscription_master_switch")
                            )
                        } else {
                            InfoBadge(
                                label = if (subscriptionConfig.subscriptionEnabled) "PRO प्लान" else "100% फ्री",
                                containerColor = StudySuccess.copy(alpha = 0.14f),
                                contentColor = StudySuccess
                            )
                        }
                    }

                    if (isAdmin) {
                        OutlinedTextField(
                            value = launchLabel,
                            onValueChange = { launchLabel = it },
                            label = { Text("संभावित लॉन्च तिथि / योजना संदेश") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = monthlyStr,
                                onValueChange = { monthlyStr = it.filter(Char::isDigit).take(4) },
                                label = { Text("मासिक (₹)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = quarterlyStr,
                                onValueChange = { quarterlyStr = it.filter(Char::isDigit).take(5) },
                                label = { Text("3 माह (₹)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = yearlyStr,
                                onValueChange = { yearlyStr = it.filter(Char::isDigit).take(5) },
                                label = { Text("वार्षिक (₹)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = trialDaysStr,
                                onValueChange = { trialDaysStr = it.filter(Char::isDigit).take(2) },
                                label = { Text("फ्री ट्रायल (दिन)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = passCode,
                                onValueChange = { passCode = it.uppercase().take(24) },
                                label = { Text("गरीब छात्र फ्री-पास कोड") },
                                singleLine = true,
                                modifier = Modifier.weight(1.4f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "आर्थिक रूप से कमजोर (EWS/Scholarship) छात्रों हेतु हमेशा 100% निःशुल्क रखें",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                            Switch(checked = ewsAlwaysFree, onCheckedChange = { ewsAlwaysFree = it })
                        }

                        Text(
                            text = "भविष्य में Pro श्रेणी में रखने योग्य मॉड्यूल चुनें (बाकी कक्षाएँ, अख़बार व नोट्स हमेशा निःशुल्क रहेंगे):",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(allToggleableModules) { mod ->
                                val isPro = mod in selectedProModules
                                FilterChip(
                                    selected = isPro,
                                    onClick = {
                                        selectedProModules = if (isPro) selectedProModules - mod else selectedProModules + mod
                                    },
                                    label = { Text(mod) }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = bannerText,
                            onValueChange = { bannerText = it },
                            label = { Text("छात्रों के लिए लाइव सूचना बैनर (वैकल्पिक — 15 दिन पूर्व सूचना हेतु)") },
                            placeholder = { Text("उदा. 1 महीने तक सभी फीचर्स 100% निःशुल्क हैं...") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = {
                                onSaveSubscriptionConfig(
                                    AdminSubscriptionConfig(
                                        subscriptionEnabled = subEnabled,
                                        plannedLaunchLabel = launchLabel.trim(),
                                        monthlyPriceInr = monthlyStr.toLongOrNull() ?: 99L,
                                        quarterlyPriceInr = quarterlyStr.toLongOrNull() ?: 249L,
                                        yearlyPriceInr = yearlyStr.toLongOrNull() ?: 799L,
                                        freeTrialDays = trialDaysStr.toLongOrNull() ?: 7L,
                                        scholarshipPassCode = passCode.trim().ifBlank { "MISSION16FREE" },
                                        ewsScholarshipAlwaysFree = ewsAlwaysFree,
                                        proModules = selectedProModules.toList(),
                                        announcementBanner = bannerText.trim()
                                    )
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("save_admin_subscription_config_btn")
                        ) {
                            Text("क्लाउड में सब्सक्रिप्शन सेटिंग सेव करें", fontWeight = FontWeight.Bold)
                        }
                    }

                    // Practical 1-2 Month Admin Launch Readiness Guide
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "1–2 महीने बाद Subscription चालू करने के लिए Admin के पास क्या होना चाहिए?",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text("1. रिमोट मास्टर स्विच (ऊपर तैयार है): बिना नया APK बनाए Firestore `app_config/subscription` से सीधे Free → Paid स्विच।", style = MaterialTheme.typography.bodySmall)
                            Text("2. Google Play Console Billing: ₹${subscriptionConfig.monthlyPriceInr}/माह, ₹${subscriptionConfig.quarterlyPriceInr}/3 माह व ₹${subscriptionConfig.yearlyPriceInr}/वर्ष के Subscription Product ID और Base Plan।", style = MaterialTheme.typography.bodySmall)
                            Text("3. सर्वर-साइड रसीद सत्यापन (Cloud Functions): भुगतान की पुष्टि कर Firestore में `isPro` व वैधता तिथि अपडेट करना।", style = MaterialTheme.typography.bodySmall)
                            Text("4. 15-दिन पूर्व सूचना + ${subscriptionConfig.freeTrialDays}-दिन फ्री ट्रायल + स्कॉलरशिप पास कोड (${subscriptionConfig.scholarshipPassCode}) ताकि गरीब छात्र हमेशा निःशुल्क पढ़ सकें।", style = MaterialTheme.typography.bodySmall)
                            Text("5. कोर फ्री-फॉरएवर वादा: लाइव कक्षाएँ, दैनिक अख़बार, NCERT PDF व नोटपैड हमेशा मुफ्त रखकर भरोसा बनाए रखना।", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        if (isAdmin) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("नया सत्यापित संसाधन जोड़ें", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(listOf("TEACHER", "CHANNEL", "PDF", "SCHOLARSHIP", "ANNOUNCEMENT")) { t ->
                                FilterChip(selected = resType == t, onClick = { resType = t }, label = { Text(t) })
                            }
                        }
                        OutlinedTextField(value = resTitle, onValueChange = { resTitle = it }, label = { Text("शीर्षक / शिक्षक / चैनल का नाम") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = resSub, onValueChange = { resSub = it }, label = { Text("विवरण व योग्यता") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = resCategory, onValueChange = { resCategory = it }, label = { Text("विषय / परीक्षा श्रेणी") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = resUrl, onValueChange = { resUrl = it }, label = { Text("आधिकारिक HTTPS लिंक") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("FREE", "FREEMIUM", "PAID", "SCHOLARSHIP").forEach { p ->
                                FilterChip(selected = resPricing == p, onClick = { resPricing = p }, label = { Text(p) })
                            }
                        }
                        Button(
                            onClick = {
                                if (resTitle.isNotBlank()) {
                                    onAddAdminResource(
                                        CuratedResource(
                                            resourceType = resType,
                                            title = resTitle.trim(),
                                            subtitle = resSub.trim(),
                                            category = resCategory.trim(),
                                            url = resUrl.trim(),
                                            pricingType = resPricing,
                                            verified = true
                                        )
                                    )
                                    resTitle = ""
                                    resSub = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("सत्यापित संसाधन प्रकाशित करें") }
                    }
                }
            }

            if (reports.isNotEmpty()) {
                item {
                    Text("प्राप्त रिपोर्ट व टूटे लिंक (${reports.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
                items(reports, key = { it.id.ifBlank { it.targetRef } }) { rep ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("${rep.targetType} • स्थिति: ${rep.status}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            Text("संदर्भ: ${rep.targetRef}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            Text("कारण: ${rep.reason}", style = MaterialTheme.typography.bodySmall)
                            if (rep.status != "RESOLVED") {
                                OutlinedButton(onClick = { onResolveReport(rep.id, "RESOLVED") }) {
                                    Text("सुलझाया चिह्नित करें (Resolve)")
                                }
                            }
                        }
                    }
                }
            }
        }

        if (curatedResources.isNotEmpty()) {
            item {
                Text("एडमिन द्वारा सत्यापित अतिरिक्त संसाधन (${curatedResources.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
            items(curatedResources, key = { it.id }) { r ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Verified, contentDescription = null, tint = StudySuccess)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${r.title} (${r.pricingType})", style = MaterialTheme.typography.titleSmall)
                            Text("${r.category} • ${r.subtitle}", style = MaterialTheme.typography.bodySmall)
                        }
                        if (r.url.startsWith("http")) {
                            IconButton(onClick = { openExternalUrl(context, r.url) }) {
                                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "खोलें")
                            }
                        }
                    }
                }
            }
        }

        // Transparent Feature Status Dashboard (Section 32)
        item {
            Text("ऐप मॉड्यूल एवं फीचर स्थिति डैशबोर्ड", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        items(SuperAppCatalog.featureStatusDashboard) { entry ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(entry.moduleName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        InfoBadge(
                            label = entry.statusTag,
                            containerColor = StudySuccess.copy(alpha = 0.14f),
                            contentColor = StudySuccess
                        )
                    }
                    Text(entry.details, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
