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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CurrentAffairsItem
import com.example.data.EducationalCatalog
import com.example.data.SavedLearningItem
import com.example.data.StudyNote
import com.example.data.YouTubeFeedService
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InfoBadge
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.StudySuccess

@Composable
fun CurrentAffairsScreen(
    liveCurrentAffairs: List<CurrentAffairsItem>,
    lastSyncLabel: String,
    isFetchingFeeds: Boolean,
    savedItems: List<SavedLearningItem>,
    onRefreshDailyContent: () -> Unit,
    onOpenNewspapers: () -> Unit,
    onToggleSaveAffair: (CurrentAffairsItem, Boolean) -> Unit,
    onCreateRevisionNote: (StudyNote) -> Unit,
    onAskAiEditorial: (String) -> Unit
) {
    val context = LocalContext.current
    var compilationTab by remember { mutableIntStateOf(0) } // 0=दैनिक, 1=साप्ताहिक, 2=मासिक
    var selectedCategory by remember { mutableStateOf("सभी") }
    var showSavedOnly by remember { mutableStateOf(false) }

    val compilations = EducationalCatalog.currentAffairsCompilations
    val savedRefIds = remember(savedItems) {
        savedItems.filter { it.itemType == "CURRENT_AFFAIRS" && it.favorite }.map { it.refId }.toSet()
    }

    // Merge automatic daily live RSS news on top of curated Hindi UPSC/UPPCS compilations with exact Date & Time
    val combinedAffairs = remember(liveCurrentAffairs, lastSyncLabel) {
        val todayStampedCatalog = EducationalCatalog.currentAffairsList.map { item ->
            if (item.publishedEpochMs > 0L) item
            else item.copy(dateLabel = "${item.dateLabel} • $lastSyncLabel")
        }
        liveCurrentAffairs + todayStampedCatalog
    }

    val filteredItems = remember(combinedAffairs, compilationTab, selectedCategory, showSavedOnly, savedRefIds) {
        combinedAffairs.filter { item ->
            val matchComp = showSavedOnly || item.compilation == compilations[compilationTab]
            val matchCat = selectedCategory == "सभी" ||
                item.category.equals(selectedCategory, ignoreCase = true) ||
                item.examTags.any { it.contains(selectedCategory, ignoreCase = true) }
            val matchSaved = !showSavedOnly || item.id in savedRefIds
            matchComp && matchCat && matchSaved
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("current_affairs_screen")
    ) {
        // Automatic Daily Update + Live IST Date & Time Strip
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = "तिथि व समय",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = "दैनिक ऑटो अपडेट सक्रिय (PIB, आकाशवाणी, The Hindu)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "अंतिम अपडेट: $lastSyncLabel • लाइव समाचार: ${liveCurrentAffairs.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                    }
                }
                IconButton(
                    onClick = onRefreshDailyContent,
                    modifier = Modifier.testTag("refresh_current_affairs_button")
                ) {
                    if (isFetchingFeeds) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "ताज़ा करेंट अफेयर्स लोड करें",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        TabRow(selectedTabIndex = compilationTab) {
            compilations.forEachIndexed { index, label ->
                Tab(
                    selected = compilationTab == index,
                    onClick = {
                        compilationTab = index
                        showSavedOnly = false
                    },
                    text = { Text("$label संकलन", fontWeight = FontWeight.SemiBold) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    onClick = onOpenNewspapers,
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth().testTag("ca_open_newspapers_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Newspaper, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("दैनिक अख़बार व घटना चक्र हिंदी खोलें", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("The Hindu • अमर उजाला • दैनिक जागरण • घटना चक्र (रोज़ अपडेट व सेव)", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        Text("खोलें →", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = showSavedOnly,
                            onClick = { showSavedOnly = !showSavedOnly },
                            label = { Text("सेव समाचार (${savedRefIds.size})") }
                        )
                    }
                    items(EducationalCatalog.currentAffairsCategories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }
            }

            if (filteredItems.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.Newspaper,
                        title = "इस श्रेणी में समाचार नहीं मिले",
                        description = "कृपया अन्य श्रेणी चुनें या ऊपर रीफ़्रेश बटन दबाएं।"
                    )
                }
            } else {
                items(filteredItems, key = { it.id }) { item ->
                    val isSaved = item.id in savedRefIds
                    CurrentAffairsDetailCard(
                        item = item,
                        isSaved = isSaved,
                        onToggleSave = { onToggleSaveAffair(item, !isSaved) },
                        onSaveAsNote = {
                            onCreateRevisionNote(
                                StudyNote(
                                    title = "करेंट अफेयर्स: ${item.title.take(90)}",
                                    content = "तिथि व समय: ${item.dateLabel}\n\n${item.summary}\n\nविस्तृत विश्लेषण:\n${item.details}\n\nस्रोत: ${item.sourceName}",
                                    folder = "करेंट अफेयर्स",
                                    topic = item.category,
                                    importantPoints = item.keyPoints,
                                    bookmarked = true
                                )
                            )
                        },
                        onAskAi = {
                            onAskAiEditorial(
                                "निम्नलिखित करेंट अफेयर्स / संपादकीय का UPSC, UPPCS और UGC NET भूगोल के दृष्टिकोण से गहराई से हिंदी विश्लेषण करें और 3 संभावित प्रारंभिक व 1 मुख्य परीक्षा प्रश्न बनाएं:\n\nशीर्षक: ${item.title}\nतिथि: ${item.dateLabel}\nविवरण: ${item.details}"
                            )
                        },
                        onOpenSource = { openExternalUrl(context, item.sourceUrl) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun CurrentAffairsDetailCard(
    item: CurrentAffairsItem,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onSaveAsNote: () -> Unit,
    onAskAi: () -> Unit,
    onOpenSource: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        onClick = { expanded = !expanded },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ca_card_${item.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (item.isLiveRss) {
                        InfoBadge(
                            label = "दैनिक लाइव",
                            containerColor = LiveCrimson.copy(alpha = 0.14f),
                            contentColor = LiveCrimson
                        )
                    }
                    InfoBadge(
                        label = item.category,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                IconButton(onClick = onToggleSave) {
                    Icon(
                        imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = if (isSaved) "बुकमार्क हटाएं" else "समाचार सेव करें",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Explicit Date & Time Row on EVERY Current Affairs Card
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = "दिनांक व समय",
                    tint = StudySuccess,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${item.dateLabel.ifBlank { YouTubeFeedService.formatCurrentIstDateTime() }} • ${item.sourceName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = StudySuccess,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = item.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (expanded) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = item.details,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "परीक्षा उपयोगी मुख्य बिंदु:",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                item.keyPoints.forEach { pt ->
                    Text(
                        text = "• $pt",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onSaveAsNote,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.NoteAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("नोट बनाएं", style = MaterialTheme.typography.labelMedium)
                }
                Button(
                    onClick = onAskAi,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("AI विश्लेषण", style = MaterialTheme.typography.labelMedium)
                }
                IconButton(onClick = onOpenSource) {
                    Icon(
                        Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = "आधिकारिक स्रोत खोलें",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
