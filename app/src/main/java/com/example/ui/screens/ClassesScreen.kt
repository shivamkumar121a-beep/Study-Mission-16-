package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.EducationalCatalog
import com.example.data.LectureItem
import com.example.data.SavedLearningItem
import com.example.data.StudyNote
import com.example.data.YouTubeFeedService
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InAppYouTubeWebView
import com.example.ui.components.InfoBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.buildInAppYouTubeSearchUrl
import com.example.ui.components.openExternalUrl
import com.example.ui.components.toInAppYouTubeUrl
import com.example.ui.theme.GoldBright
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.StudySuccess

@Composable
fun ClassesScreen(
    initialCategoryFilter: String = "सभी",
    liveLectures: List<LectureItem>,
    isFetchingFeeds: Boolean,
    lastSyncLabel: String,
    savedItems: List<SavedLearningItem>,
    selectedLecture: LectureItem?,
    onSelectLecture: (LectureItem?) -> Unit,
    onRefreshFeeds: () -> Unit,
    onSaveLearningItem: (SavedLearningItem) -> Unit,
    onSaveVideoNoteToNotepad: (StudyNote) -> Unit,
    onAskAiAboutLecture: (String) -> Unit,
    onReportBrokenLink: (ref: String, reason: String) -> Unit
) {
    // 0 = आधिकारिक कक्षाएँ, 1 = इन-ऐप YouTube सर्च प्लेयर
    var activeTab by remember { mutableIntStateOf(0) }
    var inAppSearchQuery by remember { mutableStateOf("UPSC Geography Hindi Drishti IAS") }
    var activeInAppUrl by remember { mutableStateOf(buildInAppYouTubeSearchUrl("UPSC Geography Hindi Drishti IAS")) }
    var activeInAppLabel by remember { mutableStateOf("इन-ऐप YouTube अध्ययन खोज") }

    if (selectedLecture != null) {
        val savedMatch = savedItems.firstOrNull { it.refId == selectedLecture.id }
        LecturePlayerDetailView(
            lecture = selectedLecture,
            savedItem = savedMatch,
            onBack = { onSelectLecture(null) },
            onSaveItem = onSaveLearningItem,
            onSaveToNotepad = onSaveVideoNoteToNotepad,
            onAskAi = onAskAiAboutLecture,
            onReportBrokenLink = onReportBrokenLink
        )
        return
    }

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember(initialCategoryFilter) { mutableStateOf(initialCategoryFilter) }
    var selectedGeoTopic by remember { mutableStateOf("सभी भूगोल विषय") }
    var hindiOnly by remember { mutableStateOf(true) }
    var showFavouritesOnly by remember { mutableStateOf(false) }

    val favoriteIds = remember(savedItems) {
        savedItems.filter { it.favorite }.map { it.refId }.toSet()
    }

    val allLectures = remember(liveLectures, lastSyncLabel) {
        val datedPlaylists = EducationalCatalog.curatedOfficialPlaylists.map { item ->
            if (item.publishedEpochMs > 0L) item
            else item.copy(publishedLabel = "अपडेट: $lastSyncLabel")
        }
        liveLectures + datedPlaylists
    }

    val filteredLectures = remember(
        allLectures,
        searchQuery,
        selectedCategory,
        selectedGeoTopic,
        hindiOnly,
        showFavouritesOnly,
        favoriteIds
    ) {
        allLectures.filter { lec ->
            val matchFav = !showFavouritesOnly || lec.id in favoriteIds
            val matchHindi = !hindiOnly || lec.language.contains("हिंदी", ignoreCase = true)
            val matchCategory = when (selectedCategory) {
                "सभी" -> true
                "भूगोल (Geography)" -> lec.subject.contains("भूगोल") || lec.examCategory.contains("भूगोल") || lec.examCategory.contains("NET")
                else -> lec.examCategory.contains(selectedCategory, ignoreCase = true) ||
                    lec.subject.contains(selectedCategory, ignoreCase = true) ||
                    lec.title.contains(selectedCategory, ignoreCase = true)
            }
            val matchGeoSub = selectedGeoTopic == "सभी भूगोल विषय" ||
                lec.subTopic.contains(selectedGeoTopic.substringBefore(" ("), ignoreCase = true) ||
                lec.title.contains(selectedGeoTopic.substringBefore(" ("), ignoreCase = true)
            val q = searchQuery.trim()
            val matchQuery = q.isBlank() ||
                lec.title.contains(q, ignoreCase = true) ||
                lec.teacherOrChannel.contains(q, ignoreCase = true) ||
                lec.subject.contains(q, ignoreCase = true) ||
                lec.subTopic.contains(q, ignoreCase = true)
            matchFav && matchHindi && matchCategory && matchGeoSub && matchQuery
        }
    }

    fun openUrlInApp(url: String, label: String) {
        activeInAppUrl = toInAppYouTubeUrl(url)
        activeInAppLabel = label
        activeTab = 1
    }

    fun searchYouTubeInApp(query: String) {
        val clean = query.trim().ifBlank { "UPSC Geography Hindi" }
        inAppSearchQuery = clean
        activeInAppUrl = buildInAppYouTubeSearchUrl(clean)
        activeInAppLabel = "खोज: $clean"
        activeTab = 1
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("classes_screen_root")
    ) {
        val ytRed = Color(0xFFFF0000)
        val ytDarkSurface = Color(0xFF0F0F0F)
        Surface(color = ytDarkSurface, modifier = Modifier.fillMaxWidth()) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = ytRed,
                            modifier = Modifier.size(width = 34.dp, height = 24.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.PlayCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                        Column {
                            Text(
                                text = "StudyTube • इन-ऐप YouTube कक्षाएँ",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "ऑटो दैनिक अपडेट: $lastSyncLabel",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.72f)
                            )
                        }
                    }
                    IconButton(onClick = onRefreshFeeds) {
                        if (isFetchingFeeds) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = ytRed, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.Refresh, contentDescription = "ताज़ा वीडियो लोड करें", tint = Color.White)
                        }
                    }
                }
                TabRow(
                    selectedTabIndex = activeTab,
                    containerColor = ytDarkSurface,
                    contentColor = Color.White
                ) {
                    Tab(
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 },
                        selectedContentColor = Color.White,
                        unselectedContentColor = Color.White.copy(alpha = 0.65f),
                        text = { Text("होम वीडियो फ़ीड", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("classes_tab_catalog")
                    )
                    Tab(
                        selected = activeTab == 1,
                        onClick = { activeTab = 1 },
                        selectedContentColor = Color.White,
                        unselectedContentColor = Color.White.copy(alpha = 0.65f),
                        text = { Text("इन-ऐप YouTube सर्च", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("classes_tab_in_app_search")
                    )
                }
            }
        }

        if (activeTab == 1) {
            InAppYouTubeSearchTab(
                query = inAppSearchQuery,
                onQueryChange = { inAppSearchQuery = it },
                targetUrl = activeInAppUrl,
                headerLabel = activeInAppLabel,
                onRunSearch = { searchYouTubeInApp(inAppSearchQuery) },
                onQuickTopicClick = { searchYouTubeInApp(it) }
            )
            return
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("classes_screen_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Distraction-Free In-App Video Banner + Live Daily Auto-Update Date & Time
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(134.dp)
                        .clip(RoundedCornerShape(20.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_geography_header),
                        contentDescription = "भूगोल एवं लाइव कक्षाएँ",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(NavyDeep.copy(alpha = 0.94f), NavyDeep.copy(alpha = 0.62f))
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "100% इन-ऐप YouTube कक्षाएँ व सर्च",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "सभी वीडियो व खोज इसी ऐप के अंदर चलते हैं — बाहर YouTube पर रीडायरेक्ट नहीं होगा।",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = null,
                                    tint = GoldBright,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "ऑटो दैनिक अपडेट: $lastSyncLabel",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GoldBright,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        IconButton(
                            onClick = onRefreshFeeds,
                            modifier = Modifier.testTag("refresh_youtube_feeds_button")
                        ) {
                            if (isFetchingFeeds) {
                                CircularProgressIndicator(
                                    color = GoldBright,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(22.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "ताज़ा कक्षाएँ लोड करें",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }
            }

            // Search bar (filters local classes AND lets user search directly inside in-app YouTube!)
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("कोई भी विषय या शिक्षक खोजें (इसी ऐप में वीडियो चलाएं)...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("classes_search_input")
                )
                if (searchQuery.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { searchYouTubeInApp(searchQuery) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_youtube_in_app_cta")
                    ) {
                        Icon(Icons.Default.PlayCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("YouTube पर \"${searchQuery.trim()}\" इसी ऐप में खोजें व चलाएं")
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = hindiOnly,
                        onClick = { hindiOnly = !hindiOnly },
                        label = { Text("केवल हिंदी माध्यम") },
                        modifier = Modifier.testTag("classes_hindi_filter")
                    )
                    FilterChip(
                        selected = showFavouritesOnly,
                        onClick = { showFavouritesOnly = !showFavouritesOnly },
                        label = { Text("पसंदीदा (${favoriteIds.size})") },
                        modifier = Modifier.testTag("classes_favorites_filter")
                    )
                }
            }

            // Official Educational Channels Strip (opens IN-APP!)
            item {
                SectionHeader(
                    title = "आधिकारिक शैक्षणिक चैनल (ऐप के अंदर खुलेंगे)",
                    subtitle = "किसी भी चैनल पर टैप करें और बिना भटकाव यहीं वीडियो देखें"
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(EducationalCatalog.officialChannels, key = { it.id }) { channel ->
                        Card(
                            onClick = {
                                openUrlInApp("${channel.officialUrl.trimEnd('/')}/videos", channel.name)
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.width(190.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Verified,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = channel.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = channel.hindiLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (channel.credentials.isNotBlank()) {
                                    Text(
                                        text = channel.credentials,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                InfoBadge(
                                    label = "ऐप में देखें • ${channel.pricingLabel}",
                                    containerColor = StudySuccess.copy(alpha = 0.14f),
                                    contentColor = StudySuccess
                                )
                            }
                        }
                    }
                }
            }

            // Exam Categories Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(EducationalCatalog.examCategories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }
            }

            // Geography Sub-disciplines Strip
            if (selectedCategory == "भूगोल (Geography)" || selectedCategory == "UGC NET/JRF" || selectedCategory == "MA भूगोल") {
                item {
                    Text(
                        text = "भूगोल उप-विषय (MA एवं UGC NET/JRF)",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(EducationalCatalog.geographySubTopics) { sub ->
                            FilterChip(
                                selected = selectedGeoTopic == sub,
                                onClick = { selectedGeoTopic = sub },
                                label = { Text(sub) }
                            )
                        }
                    }
                }
            }

            // Lectures List
            if (filteredLectures.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.PlayCircle,
                        title = "स्थानीय सूची में कक्षा नहीं मिली",
                        description = "ऊपर 'इन-ऐप YouTube सर्च' बटन दबाएं और किसी भी विषय का वीडियो सीधे इसी ऐप में चलाएं।"
                    )
                }
            } else {
                items(filteredLectures, key = { it.id }) { lecture ->
                    val isFav = lecture.id in favoriteIds
                    LectureCardItem(
                        lecture = lecture,
                        isFavorite = isFav,
                        onOpenLecture = { onSelectLecture(lecture) },
                        onToggleFavorite = {
                            val existing = savedItems.firstOrNull { it.refId == lecture.id }
                            onSaveLearningItem(
                                SavedLearningItem(
                                    refId = lecture.id,
                                    itemType = "LECTURE",
                                    title = lecture.title,
                                    subtitle = lecture.teacherOrChannel,
                                    category = lecture.subject,
                                    externalUrl = lecture.officialWatchUrl,
                                    favorite = !isFav,
                                    progressPercent = existing?.progressPercent ?: 0L,
                                    videoNote = existing?.videoNote ?: ""
                                )
                            )
                        }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun InAppYouTubeSearchTab(
    query: String,
    onQueryChange: (String) -> Unit,
    targetUrl: String,
    headerLabel: String,
    onRunSearch: () -> Unit,
    onQuickTopicClick: (String) -> Unit
) {
    val quickTopics = listOf(
        "UPSC Geography Hindi",
        "Today Current Affairs Hindi Utkarsh",
        "Drishti IAS Daily News Analysis Hindi",
        "Khan Sir Indian Geography",
        "UGC NET Geography Paper 2 Hindi",
        "MA Geography Geomorphology Hindi",
        "UPPCS Previous Year Paper Hindi",
        "RRB Reasoning & GS Hindi"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag("in_app_youtube_search_tab")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text("कोई भी YouTube वीडियो/शिक्षक खोजें...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("in_app_yt_search_input")
            )
            Button(
                onClick = onRunSearch,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(52.dp)
                    .testTag("in_app_yt_search_go")
            ) {
                Text("खोजें", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(quickTopics) { topic ->
                AssistChip(
                    onClick = { onQuickTopicClick(topic) },
                    label = { Text(topic, style = MaterialTheme.typography.labelSmall) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        InAppYouTubeWebView(
            targetUrl = targetUrl,
            headerLabel = headerLabel,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )
    }
}

@Composable
private fun LectureCardItem(
    lecture: LectureItem,
    isFavorite: Boolean,
    onOpenLecture: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val ytRed = Color(0xFFFF0000)
    val ytTheaterBg = Color(0xFF121212)
    val channelInitial = lecture.teacherOrChannel.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "S"
    val avatarColor = remember(lecture.teacherOrChannel) {
        val palette = listOf(Color(0xFFD32F2F), Color(0xFF1976D2), Color(0xFF00796B), Color(0xFF512DA8), Color(0xFFE65100))
        palette[kotlin.math.abs(lecture.teacherOrChannel.hashCode()) % palette.size]
    }

    Card(
        onClick = onOpenLecture,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("lecture_card_${lecture.id}")
    ) {
        Column {
            // YouTube-Style Full-Bleed 16:9 Video Thumbnail Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(192.dp)
                    .background(
                        Brush.linearGradient(
                            listOf(ytTheaterBg, NavyDeep, Color(0xFF2B1018))
                        )
                    )
            ) {
                if (lecture.thumbnailUrl.isNotBlank()) {
                    AsyncImage(
                        model = lecture.thumbnailUrl,
                        contentDescription = lecture.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ytRed.copy(alpha = 0.92f),
                            modifier = Modifier.size(width = 58.dp, height = 40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.PlayCircle,
                                    contentDescription = "वीडियो चलाएं",
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = lecture.teacherOrChannel,
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${lecture.subject} • ${lecture.examCategory}",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldBright,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Subtle bottom scrim for crisp badge legibility
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f)))
                        )
                )

                // Top-left YouTube LIVE / Category Badge
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (lecture.isLiveFeedItem) ytRed else Color.Black.copy(alpha = 0.78f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = if (lecture.isLiveFeedItem) "● LIVE / ताज़ा अपलोड" else lecture.examCategory,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                // Bottom-right YouTube Duration / IST Timestamp Pill
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color.Black.copy(alpha = 0.86f),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                ) {
                    Text(
                        text = lecture.publishedLabel.ifBlank { YouTubeFeedService.formatCurrentIstDateTime() },
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }

            // YouTube-Style Channel Avatar + Title + Metadata Row below thumbnail
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    shape = CircleShape,
                    color = avatarColor,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = channelInitial,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = lecture.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "${lecture.teacherOrChannel} • ${lecture.subject} • ${lecture.subTopic}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (lecture.requiresOfficialPurchase) "सशुल्क बैच (निःशुल्क विकल्प)" else "इन-ऐप निःशुल्क • हिंदी",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (lecture.requiresOfficialPurchase) MaterialTheme.colorScheme.secondary else StudySuccess,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (lecture.requiresOfficialPurchase && !lecture.freeAlternativeTitle.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "निःशुल्क विकल्प: ${lecture.freeAlternativeTitle}",
                            style = MaterialTheme.typography.labelSmall,
                            color = StudySuccess,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = if (isFavorite) "पसंदीदा से हटाएं" else "पसंदीदा में जोड़ें",
                        tint = if (isFavorite) ytRed else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun LecturePlayerDetailView(
    lecture: LectureItem,
    savedItem: SavedLearningItem?,
    onBack: () -> Unit,
    onSaveItem: (SavedLearningItem) -> Unit,
    onSaveToNotepad: (StudyNote) -> Unit,
    onAskAi: (String) -> Unit,
    onReportBrokenLink: (ref: String, reason: String) -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    var videoNote by remember(savedItem?.videoNote, lecture.id) {
        mutableStateOf(savedItem?.videoNote ?: "")
    }
    var progressSlider by remember(savedItem?.progressPercent, lecture.id) {
        mutableFloatStateOf((savedItem?.progressPercent ?: 25L).toFloat())
    }
    var isFav by remember(savedItem?.favorite, lecture.id) {
        mutableStateOf(savedItem?.favorite ?: false)
    }
    var showBrokenLinkDialog by remember { mutableStateOf(false) }

    val initialPlayerUrl = remember(lecture.id, lecture.videoId, lecture.officialWatchUrl, lecture.freeAlternativeUrl) {
        when {
            lecture.requiresOfficialPurchase && !lecture.freeAlternativeUrl.isNullOrBlank() ->
                toInAppYouTubeUrl(lecture.freeAlternativeUrl)
            lecture.videoId.isNotBlank() ->
                "https://m.youtube.com/watch?v=${lecture.videoId}"
            else ->
                toInAppYouTubeUrl(lecture.officialWatchUrl)
        }
    }
    var activePlayerUrl by remember(initialPlayerUrl) { mutableStateOf(initialPlayerUrl) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("lecture_player_detail"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("lecture_player_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "वापस जाएं")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "इन-ऐप वीडियो प्लेयर (बिना रीडायरेक्ट)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = lecture.publishedLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                IconButton(
                    onClick = {
                        isFav = !isFav
                        onSaveItem(
                            SavedLearningItem(
                                refId = lecture.id,
                                itemType = "LECTURE",
                                title = lecture.title,
                                subtitle = lecture.teacherOrChannel,
                                category = lecture.subject,
                                externalUrl = lecture.officialWatchUrl,
                                favorite = isFav,
                                progressPercent = progressSlider.toLong(),
                                videoNote = videoNote
                            )
                        )
                    }
                ) {
                    Icon(
                        imageVector = if (isFav) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "बुकमार्क करें",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // 100% In-App YouTube Theater Frame (Dark Cinema Chrome)
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF0F0F0F),
                modifier = Modifier.fillMaxWidth()
            ) {
                InAppYouTubeWebView(
                    targetUrl = activePlayerUrl,
                    headerLabel = lecture.teacherOrChannel,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (lecture.videoId.isNotBlank()) 320.dp else 440.dp)
                )
            }
        }

        item {
            Text(
                text = lecture.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${lecture.teacherOrChannel} • ${lecture.subject} • ${lecture.examCategory}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (lecture.requiresOfficialPurchase) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = StudySuccess.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, StudySuccess.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "निःशुल्क हिंदी विकल्प इसी ऐप में चल रहा है",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = StudySuccess
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = lecture.freeAlternativeTitle
                                ?: "सशुल्क बैच के स्थान पर आधिकारिक निःशुल्क हिंदी लेक्चर ऊपर प्लेयर में उपलब्ध है।",
                            style = MaterialTheme.typography.bodySmall
                        )
                        if (!lecture.officialPurchaseUrl.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { openExternalUrl(context, lecture.officialPurchaseUrl) },
                                modifier = Modifier.testTag("open_official_paid_app_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("सशुल्क आधिकारिक ऐप देखें")
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        activePlayerUrl = buildInAppYouTubeSearchUrl("${lecture.subject} ${lecture.subTopic} Hindi")
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("समान कक्षाएँ खोजें")
                }
                Button(
                    onClick = {
                        onAskAi("इस कक्षा के विषय '${lecture.title}' (${lecture.subject}) के मुख्य बिंदु, परीक्षा-उपयोगी तथ्य और संभावित प्रश्न हिंदी में समझाएं।")
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("AI से सार लें")
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            TextButton(
                onClick = { showBrokenLinkDialog = true },
                modifier = Modifier.testTag("report_broken_link_button")
            ) {
                Icon(Icons.Default.Flag, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("टूटा लिंक या समस्या रिपोर्ट करें")
            }
        }

        // Continue Watching Progress + Video Bookmark Notes
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "कक्षा प्रगति: ${progressSlider.toInt()}% पूर्ण",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Slider(
                        value = progressSlider,
                        onValueChange = { progressSlider = it },
                        valueRange = 0f..100f
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = videoNote,
                        onValueChange = { videoNote = it },
                        label = { Text("वीडियो बुकमार्क व मुख्य नोट्स (हिंदी में)") },
                        placeholder = { Text("उदा. 12:40 पर डेविस के अपरदन चक्र की अवस्थाएँ...") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                onSaveItem(
                                    SavedLearningItem(
                                        refId = lecture.id,
                                        itemType = "LECTURE",
                                        title = lecture.title,
                                        subtitle = lecture.teacherOrChannel,
                                        category = lecture.subject,
                                        externalUrl = lecture.officialWatchUrl,
                                        favorite = isFav,
                                        progressPercent = progressSlider.toLong(),
                                        videoNote = videoNote
                                    )
                                )
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("प्रगति व बुकमार्क सेव करें")
                        }
                        OutlinedButton(
                            onClick = {
                                onSaveToNotepad(
                                    StudyNote(
                                        title = "वीडियो नोट्स: ${lecture.title.take(80)}",
                                        content = videoNote.ifBlank { "कक्षा: ${lecture.title}\nचैनल: ${lecture.teacherOrChannel}\nदिनांक: ${lecture.publishedLabel}" },
                                        folder = "वीडियो नोट्स",
                                        topic = lecture.subTopic,
                                        bookmarked = true
                                    )
                                )
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("नोटपैड में भेजें")
                        }
                    }
                }
            }
        }
    }

    if (showBrokenLinkDialog) {
        var reason by remember { mutableStateOf("वीडियो या प्लेलिस्ट लिंक खुल नहीं रहा है।") }
        AlertDialog(
            onDismissRequest = { showBrokenLinkDialog = false },
            title = { Text("टूटा लिंक रिपोर्ट करें") },
            text = {
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("समस्या का विवरण") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (reason.isNotBlank()) {
                            onReportBrokenLink("${lecture.title} (${lecture.officialWatchUrl})", reason.trim())
                            showBrokenLinkDialog = false
                        }
                    }
                ) { Text("रिपोर्ट भेजें") }
            },
            dismissButton = {
                TextButton(onClick = { showBrokenLinkDialog = false }) { Text("रद्द करें") }
            }
        )
    }
}
