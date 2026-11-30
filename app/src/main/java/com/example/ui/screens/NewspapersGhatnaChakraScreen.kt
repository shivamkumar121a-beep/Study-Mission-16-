package com.example.ui.screens

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MenuBook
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.AiUniverseCatalog
import com.example.data.NewspaperArticleItem
import com.example.data.SavedLearningItem
import com.example.data.StudyNote
import com.example.data.YouTubeFeedService
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InfoBadge
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.CosmicIndigo
import com.example.ui.theme.CosmicTeal
import com.example.ui.theme.GoldBright
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.StudySuccess

private data class LiveNewspaperEdition(
    val paperName: String,
    val subtitleHindi: String,
    val homeUrl: String,
    val sourceCredit: String
)

private val liveNewspaperEditions = listOf(
    LiveNewspaperEdition(
        paperName = "अमर उजाला",
        subtitleHindi = "अमर उजाला दैनिक हिंदी संस्करण (देश-प्रदेश)",
        homeUrl = "https://www.amarujala.com/",
        sourceCredit = "आधिकारिक स्रोत: amarujala.com"
    ),
    LiveNewspaperEdition(
        paperName = "दैनिक जागरण",
        subtitleHindi = "दैनिक जागरण राष्ट्रीय संस्करण (हिंदी)",
        homeUrl = "https://www.jagran.com/",
        sourceCredit = "आधिकारिक स्रोत: jagran.com"
    ),
    LiveNewspaperEdition(
        paperName = "The Hindu",
        subtitleHindi = "The Hindu Today's Paper & Editorial (UPSC)",
        homeUrl = "https://www.thehindu.com/todays-paper/",
        sourceCredit = "आधिकारिक स्रोत: thehindu.com"
    ),
    LiveNewspaperEdition(
        paperName = "घटना चक्र हिंदी",
        subtitleHindi = "समसामयिक घटना चक्र हिंदी पोर्टल",
        homeUrl = "https://www.samsamyikghatnachakra.com/",
        sourceCredit = "आधिकारिक स्रोत: samsamyikghatnachakra.com"
    )
)

/**
 * Full Daily Newspapers (The Hindu, Amar Ujala, Dainik Jagran) & Ghatna Chakra Hindi hub:
 * - Tab 0: Full Live In-App Newspaper Reader (reads entire real newspaper inside the app, zero forced redirect)
 * - Tab 1: Complete Multi-Paragraph News & Ghatna Chakra Hindi Digest with explicit Source Name + URL + IST Date & Time
 *          and one-tap "पूरा लेख ऐप में पढ़ें", Bookmark Save, Notepad Save, and AI Hindi Notes.
 */
@Composable
fun NewspapersGhatnaChakraScreen(
    liveNewspaperItems: List<NewspaperArticleItem>,
    lastSyncLabel: String,
    isFetchingFeeds: Boolean,
    savedItems: List<SavedLearningItem>,
    onRefreshDailyFeeds: () -> Unit,
    onToggleSaveArticle: (NewspaperArticleItem, Boolean) -> Unit,
    onSaveArticleToNotes: (StudyNote) -> Unit,
    onGenerateAiHindiNotes: (String) -> Unit
) {
    val context = LocalContext.current
    // 0 = पूरा अख़बार पढ़ें (Live Full Newspaper), 1 = विस्तृत समाचार व घटना चक्र हिंदी
    var activeModeTab by remember { mutableIntStateOf(0) }
    var selectedEdition by remember { mutableStateOf(liveNewspaperEditions.first()) }
    var readerUrl by remember { mutableStateOf(liveNewspaperEditions.first().homeUrl) }
    var readerTitle by remember { mutableStateOf(liveNewspaperEditions.first().paperName) }
    var readerSourceLabel by remember { mutableStateOf(liveNewspaperEditions.first().sourceCredit) }

    val sourceTabs = listOf("सभी", "The Hindu", "अमर उजाला", "दैनिक जागरण", "घटना चक्र हिंदी", "सेव किए गए")
    var selectedSource by remember { mutableStateOf("सभी") }

    val savedRefIds = remember(savedItems) {
        savedItems.filter {
            (it.itemType == "NEWSPAPER" || it.itemType == "GHATNA_CHAKRA" || it.itemType == "CURRENT_AFFAIRS") && it.favorite
        }.map { it.refId }.toSet()
    }

    val allItems = remember(liveNewspaperItems, lastSyncLabel) {
        val stampedGhatna = AiUniverseCatalog.ghatnaChakraDailyDigests.map { digest ->
            digest.copy(dateTimeLabel = "दैनिक अपडेट • $lastSyncLabel")
        }
        val curatedFullEditions = buildList {
            if (liveNewspaperItems.none { it.paperName == "The Hindu" }) {
                add(
                    NewspaperArticleItem(
                        id = "full_the_hindu_editorial",
                        paperName = "The Hindu",
                        title = "The Hindu राष्ट्रीय एवं संपादकीय विशेषांक: भारत की अर्थव्यवस्था, राजव्यवस्था और पर्यावरण नीतियाँ",
                        summary = "UPSC प्रारंभिक एवं मुख्य परीक्षा (GS-2, GS-3) के लिए The Hindu के दैनिक राष्ट्रीय समाचार और संपादकीय का संपूर्ण हिंदी संदर्भ। ऊपर 'पूरा अख़बार पढ़ें' टैब में आज का पूरा The Hindu संस्करण सीधे ऐप में पढ़ा जा सकता है।",
                        details = "1. संपादकीय व नीति विश्लेषण का महत्व:\nThe Hindu का राष्ट्रीय एवं संपादकीय पृष्ठ UPSC सिविल सेवा और UPPCS मुख्य परीक्षा में संतुलित दृष्टिकोण (Balanced Arguments), संवैधानिक संदर्भ, सर्वोच्च न्यायालय के प्रमुख निर्णयों और सरकारी आँकड़ों के लिए सर्वाधिक विश्वसनीय स्रोत माना जाता है।\n\n2. आज के अध्ययन के प्रमुख आयाम:\n• भारतीय राजव्यवस्था (GS-2): संघवाद, संसदीय समितियाँ, चुनाव सुधार और न्यायिक समीक्षा से जुड़े दैनिक लेख।\n• भारतीय अर्थव्यवस्था (GS-3): RBI मौद्रिक नीति, मुद्रास्फीति, कृषि MSP, बुनियादी ढांचा निवेश और डिजिटल पब्लिक इंफ्रास्ट्रक्चर (DPI)।\n• पर्यावरण एवं भूगोल (GS-1/3): मानसून परिवर्तनशीलता, जलवायु वित्त, नवीकरणीय ऊर्जा और आपदा प्रबंधन।\n\n3. पूरा लाइव अख़बार कैसे पढ़ें:\nनीचे 'पूरा लेख ऐप में पढ़ें' बटन दबाकर The Hindu Today's Paper सीधे इसी ऐप में खोलें और किसी भी कठिन अंग्रेज़ी संपादकीय के लिए 'AI हिंदी नोट्स' दबाकर सरल हिंदी बुलेट नोट्स पाएं।\n\nस्रोत: The Hindu (Today's Paper & Editorial Edition)\nआधिकारिक लिंक: https://www.thehindu.com/todays-paper/",
                        category = "राष्ट्रीय व संपादकीय",
                        examPointsHindi = listOf(
                            "आधिकारिक स्रोत: The Hindu — https://www.thehindu.com/todays-paper/",
                            "GS-2 (राजव्यवस्था व अंतर्राष्ट्रीय संबंध) तथा GS-3 (अर्थव्यवस्था व पर्यावरण) के लिए अनिवार्य दैनिक पठन",
                            "अद्यतन तिथि व समय: $lastSyncLabel"
                        ),
                        sourceUrl = "https://www.thehindu.com/todays-paper/",
                        dateTimeLabel = lastSyncLabel
                    )
                )
            }
            if (liveNewspaperItems.none { it.paperName == "अमर उजाला" }) {
                add(
                    NewspaperArticleItem(
                        id = "full_amar_ujala_edition",
                        paperName = "अमर उजाला",
                        title = "अमर उजाला दैनिक हिंदी संस्करण: उत्तर प्रदेश विशेष (UPPCS), राष्ट्रीय योजनाएँ एवं शिक्षा समाचार",
                        summary = "उत्तर प्रदेश व हिंदी भाषी राज्यों के विद्यार्थियों के लिए अमर उजाला के देश-प्रदेश, कृषि, बुनियादी ढांचा, सरकारी भर्ती और बजट समाचारों का पूर्ण हिंदी कवरेज।",
                        details = "1. उत्तर प्रदेश एवं राज्य स्तरीय परीक्षाओं (UPPCS / RO-ARO / पुलिस / TET) के लिए महत्व:\nअमर उजाला उत्तर प्रदेश और उत्तर भारत के जनपदों, राज्य सरकार की नई नीतियों, एक्सप्रेस-वे परियोजनाओं, वन डिस्ट्रिक्ट वन प्रोडक्ट (ODOP), सिंचाई व कृषि योजनाओं की सबसे विस्तृत हिंदी रिपोर्टिंग प्रदान करता है।\n\n2. मुख्य पठन खंड:\n• देश-दुनिया: केंद्रीय मंत्रिमंडल के निर्णय, संसद सत्र, रक्षा और अंतर्राष्ट्रीय समझौते।\n• उत्तर प्रदेश विशेष: राज्य बजट आवंटन, जनपद स्तरीय विकास कार्य, नई छात्रवृत्तियाँ और शैक्षणिक अपडेट।\n• संपादकीय व विचार: हिंदी निबंध लेखन (UPSC/UPPCS Essay) हेतु शुद्ध हिंदी शब्दावली व समसामयिक उदाहरण।\n\n3. पूरा लाइव अख़बार पढ़ने हेतु:\nनीचे 'पूरा लेख ऐप में पढ़ें' या ऊपर 'पूरा अख़बार पढ़ें' टैब में अमर उजाला चुनकर पूरा दैनिक अख़बार इसी ऐप में पढ़ें और महत्वपूर्ण खबरें सेव करें।\n\nस्रोत: अमर उजाला हिंदी दैनिक\nआधिकारिक लिंक: https://www.amarujala.com/",
                        category = "देश-प्रदेश (हिंदी)",
                        examPointsHindi = listOf(
                            "आधिकारिक स्रोत: अमर उजाला — https://www.amarujala.com/",
                            "UPPCS GS Paper-5 व Paper-6 (उत्तर प्रदेश विशेष) के समसामयिक उदाहरणों हेतु श्रेष्ठ",
                            "अद्यतन तिथि व समय: $lastSyncLabel"
                        ),
                        sourceUrl = "https://www.amarujala.com/",
                        dateTimeLabel = lastSyncLabel
                    )
                )
            }
            if (liveNewspaperItems.none { it.paperName == "दैनिक जागरण" }) {
                add(
                    NewspaperArticleItem(
                        id = "full_dainik_jagran_edition",
                        paperName = "दैनिक जागरण",
                        title = "दैनिक जागरण राष्ट्रीय संस्करण: संपादकीय विश्लेषण, अर्थव्यवस्था व संसदीय समाचार (हिंदी)",
                        summary = "दैनिक जागरण का राष्ट्रीय संस्करण हिंदी माध्यम UPSC व राज्य PCS अभ्यर्थियों के लिए संपादकीय पृष्ठ, आर्थिक नीति, विज्ञान-प्रौद्योगिकी और अंतर्राष्ट्रीय घटनाक्रम का विश्वसनीय माध्यम है।",
                        details = "1. दैनिक जागरण राष्ट्रीय संस्करण क्यों पढ़ें:\nहिंदी माध्यम के सफल UPSC टॉपर नियमित रूप से दैनिक जागरण के राष्ट्रीय संस्करण (विशेषकर संपादकीय, अर्थव्यवस्था और अंतर्राष्ट्रीय पृष्ठ) से मुख्य परीक्षा और निबंध के लिए तथ्य व उद्धरण संकलित करते हैं।\n\n2. दैनिक नोट्स बनाने की विधि:\n• संपादकीय पृष्ठ: किसी भी नीति के पक्ष-विपक्ष के 3-3 बिंदु नोट करें।\n• राष्ट्रीय व आर्थिक पृष्ठ: GDP, निर्यात, ISRO मिशन, और भारत की विदेश नीति से जुड़े आँकड़े सेव करें।\n• पर्यावरण व भूगोल: बाढ़, सूखा, चक्रवात, नदी जोड़ो परियोजना और राष्ट्रीय उद्यान से जुड़े समाचारों को मानचित्र से जोड़कर पढ़ें।\n\n3. पूरा लाइव अख़बार:\nनीचे 'पूरा लेख ऐप में पढ़ें' दबाएं और पूरा दैनिक जागरण सीधे ऐप के अंदर पढ़ें — बिना किसी बाहरी ब्राउज़र में जाए।\n\nस्रोत: दैनिक जागरण राष्ट्रीय संस्करण\nआधिकारिक लिंक: https://www.jagran.com/",
                        category = "राष्ट्रीय संस्करण (हिंदी)",
                        examPointsHindi = listOf(
                            "आधिकारिक स्रोत: दैनिक जागरण — https://www.jagran.com/",
                            "हिंदी माध्यम मुख्य परीक्षा व निबंध हेतु प्रामाणिक भाषा व संपादकीय दृष्टिकोण",
                            "अद्यतन तिथि व समय: $lastSyncLabel"
                        ),
                        sourceUrl = "https://www.jagran.com/",
                        dateTimeLabel = lastSyncLabel
                    )
                )
            }
        }
        liveNewspaperItems + stampedGhatna + curatedFullEditions
    }

    val filtered = remember(allItems, selectedSource, savedRefIds) {
        when (selectedSource) {
            "सभी" -> allItems
            "सेव किए गए" -> allItems.filter { it.id in savedRefIds }
            else -> allItems.filter { it.paperName == selectedSource }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("newspapers_ghatna_chakra_screen")
    ) {
        // Top 2-Mode Switcher: Full Live Newspaper Reader vs Detailed Digest & Ghatna Chakra
        TabRow(selectedTabIndex = activeModeTab) {
            Tab(
                selected = activeModeTab == 0,
                onClick = { activeModeTab = 0 },
                text = { Text("पूरा अख़बार पढ़ें (लाइव)", fontWeight = FontWeight.Bold) },
                modifier = Modifier.testTag("newspaper_tab_full_live")
            )
            Tab(
                selected = activeModeTab == 1,
                onClick = { activeModeTab = 1 },
                text = { Text("विस्तृत समाचार व घटना चक्र", fontWeight = FontWeight.Bold) },
                modifier = Modifier.testTag("newspaper_tab_detailed_digest")
            )
        }

        if (activeModeTab == 0) {
            // MODE 0: Full Live In-App Newspaper Reader (The Hindu, Amar Ujala, Dainik Jagran, Ghatna Chakra)
            FullLiveNewspaperReaderPane(
                selectedEdition = selectedEdition,
                activeUrl = readerUrl,
                activeTitle = readerTitle,
                sourceLabel = readerSourceLabel,
                lastSyncLabel = lastSyncLabel,
                onSelectEdition = { edition ->
                    selectedEdition = edition
                    readerUrl = edition.homeUrl
                    readerTitle = edition.paperName
                    readerSourceLabel = edition.sourceCredit
                },
                onSaveCurrentPage = { currentUrl, pageTitle ->
                    val cleanTitle = pageTitle.ifBlank { "${selectedEdition.paperName} — $lastSyncLabel" }
                    onToggleSaveArticle(
                        NewspaperArticleItem(
                            id = "saved_page_${currentUrl.hashCode()}",
                            paperName = selectedEdition.paperName,
                            title = cleanTitle,
                            summary = "पूरा अख़बार पृष्ठ सेव किया गया। स्रोत: $currentUrl",
                            details = "स्रोत: ${selectedEdition.paperName}\nआधिकारिक लिंक: $currentUrl\nतिथि: $lastSyncLabel",
                            category = "सेव किया गया अख़बार",
                            examPointsHindi = listOf("स्रोत: $currentUrl"),
                            sourceUrl = currentUrl,
                            dateTimeLabel = lastSyncLabel
                        ),
                        true
                    )
                    onSaveArticleToNotes(
                        StudyNote(
                            title = "[${selectedEdition.paperName}] ${cleanTitle.take(75)}",
                            content = "अख़बार: ${selectedEdition.paperName}\nदिनांक व समय: $lastSyncLabel\nआधिकारिक स्रोत लिंक: $currentUrl\n\n(इसे इन-ऐप अख़बार रीडर से सेव किया गया है।)",
                            folder = "करेंट अफेयर्स",
                            topic = selectedEdition.paperName,
                            bookmarked = true
                        )
                    )
                },
                onAiNotesForCurrentPaper = { currentUrl, pageTitle ->
                    onGenerateAiHindiNotes(
                        "मैं अभी ${selectedEdition.paperName} अख़बार का यह पृष्ठ पढ़ रहा हूँ:\nशीर्षक: $pageTitle\nस्रोत लिंक: $currentUrl\nदिनांक: $lastSyncLabel\n\nकृपया इस विषय/समाचार के संदर्भ में UPSC, UPPCS व UGC NET के लिए सरल हिंदी में विस्तृत परीक्षा नोट्स, मुख्य तथ्य, और 2 संभावित अभ्यास प्रश्न तैयार करें।"
                    )
                },
                onOpenExternal = { url -> openExternalUrl(context, url) }
            )
        } else {
            // MODE 1: Detailed Multi-Paragraph News, Live RSS & Ghatna Chakra Hindi Digest
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(Brush.linearGradient(listOf(CosmicIndigo, CosmicTeal)))
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "विस्तृत समाचार व घटना चक्र हिंदी",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "हर समाचार के साथ पूरा विवरण, आधिकारिक स्रोत (URL), सटीक तिथि-समय और इन-ऐप पूरा लेख पढ़ने की सुविधा",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GoldBright
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Default.Schedule, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = "ऑटो दैनिक अपडेट: $lastSyncLabel • सेव: ${savedRefIds.size}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                }
                            }
                            IconButton(
                                onClick = onRefreshDailyFeeds,
                                modifier = Modifier.testTag("refresh_newspapers_button")
                            ) {
                                if (isFetchingFeeds) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = GoldBright, strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Default.Refresh, contentDescription = "ताज़ा अख़बार लोड करें", tint = GoldBright)
                                }
                            }
                        }
                    }
                }

                // Source Filter Chips
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(sourceTabs) { tab ->
                            val countSuffix = if (tab == "सेव किए गए") " (${savedRefIds.size})" else ""
                            FilterChip(
                                selected = selectedSource == tab,
                                onClick = { selectedSource = tab },
                                label = { Text("$tab$countSuffix") },
                                modifier = Modifier.testTag("newspaper_filter_$tab")
                            )
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Default.Newspaper,
                            title = if (selectedSource == "सेव किए गए") "अभी कोई समाचार या घटना चक्र सेव नहीं है" else "इस श्रेणी में समाचार लोड हो रहे हैं",
                            description = "किसी भी समाचार पर बुकमार्क आइकन दबाकर उसे स्थायी रूप से सेव करें या ऊपर रीफ़्रेश बटन दबाएं।"
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { article ->
                        val isSaved = article.id in savedRefIds
                        NewspaperArticleCard(
                            article = article,
                            isSaved = isSaved,
                            onToggleSave = { onToggleSaveArticle(article, !isSaved) },
                            onReadFullInApp = {
                                val matchingEdition = liveNewspaperEditions.firstOrNull { it.paperName == article.paperName }
                                    ?: liveNewspaperEditions.first()
                                selectedEdition = matchingEdition
                                readerUrl = article.sourceUrl.ifBlank { matchingEdition.homeUrl }
                                readerTitle = article.title
                                readerSourceLabel = "स्रोत: ${article.paperName} (${article.sourceUrl})"
                                activeModeTab = 0
                            },
                            onSaveToNotes = {
                                onSaveArticleToNotes(
                                    StudyNote(
                                        title = "[${article.paperName}] ${article.title.take(80)}",
                                        content = "स्रोत: ${article.paperName}\nआधिकारिक लिंक: ${article.sourceUrl}\nदिनांक व समय: ${article.dateTimeLabel}\n\n${article.summary}\n\nसंपूर्ण विवरण:\n${article.details}",
                                        folder = "करेंट अफेयर्स",
                                        topic = article.paperName,
                                        importantPoints = article.examPointsHindi,
                                        bookmarked = true
                                    )
                                )
                            },
                            onAiHindiNotes = {
                                onGenerateAiHindiNotes(
                                    "निम्नलिखित ${article.paperName} समाचार को सरल, शुद्ध हिंदी में पूर्ण विस्तृत UPSC / UPPCS / UGC NET नोट्स में बदलें (1. पृष्ठभूमि व मुख्य तथ्य, 2. प्रीलिम्स पॉइंटर, 3. मेन्स विश्लेषण, 4. आधिकारिक स्रोत उल्लेख, 5. 2 अभ्यास MCQ):\n\nशीर्षक: ${article.title}\nस्रोत: ${article.paperName} (${article.sourceUrl})\nतिथि: ${article.dateTimeLabel}\nविवरण: ${article.details}"
                                )
                            },
                            onOpenExternal = { openExternalUrl(context, article.sourceUrl) }
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun FullLiveNewspaperReaderPane(
    selectedEdition: LiveNewspaperEdition,
    activeUrl: String,
    activeTitle: String,
    sourceLabel: String,
    lastSyncLabel: String,
    onSelectEdition: (LiveNewspaperEdition) -> Unit,
    onSaveCurrentPage: (url: String, title: String) -> Unit,
    onAiNotesForCurrentPaper: (url: String, title: String) -> Unit,
    onOpenExternal: (String) -> Unit
) {
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var currentLoadedUrl by remember(activeUrl) { mutableStateOf(activeUrl) }
    var currentPageTitle by remember(activeTitle) { mutableStateOf(activeTitle) }
    var isLoading by remember { mutableStateOf(true) }
    var canGoBack by remember { mutableStateOf(false) }
    var canGoForward by remember { mutableStateOf(false) }

    BackHandler(enabled = canGoBack) {
        webViewRef?.goBack()
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.stopLoading()
            webViewRef?.destroy()
            webViewRef = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("full_newspaper_webview_pane")
    ) {
        // Quick Newspaper Switcher Pills (Amar Ujala, Dainik Jagran, The Hindu, Ghatna Chakra)
        Surface(color = NavyDeep, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(liveNewspaperEditions) { edition ->
                        val isSelected = edition.paperName == selectedEdition.paperName
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectEdition(edition) },
                            label = {
                                Text(
                                    text = edition.paperName,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            modifier = Modifier.testTag("live_paper_chip_${edition.paperName}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Source Attribution + Controls Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = currentPageTitle.ifBlank { selectedEdition.paperName },
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Default.Link, contentDescription = null, tint = GoldBright, modifier = Modifier.size(13.dp))
                            Text(
                                text = "स्रोत: $currentLoadedUrl • $lastSyncLabel",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldBright,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { webViewRef?.goBack() },
                            enabled = canGoBack,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "पीछे जाएं",
                                tint = if (canGoBack) Color.White else Color.White.copy(alpha = 0.35f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = { webViewRef?.goForward() },
                            enabled = canGoForward,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "आगे जाएं",
                                tint = if (canGoForward) Color.White else Color.White.copy(alpha = 0.35f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = { webViewRef?.loadUrl(selectedEdition.homeUrl) },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Default.Home, contentDescription = "अख़बार मुखपृष्ठ", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                        IconButton(
                            onClick = { webViewRef?.reload() },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "रीलोड", tint = GoldBright, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Quick Save & AI Hindi Notes Action Strip for the Current Live Newspaper Page
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onSaveCurrentPage(currentLoadedUrl, currentPageTitle) },
                        border = BorderStroke(1.dp, GoldBright),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.weight(1f).height(38.dp)
                    ) {
                        Icon(Icons.Default.Bookmark, contentDescription = null, tint = GoldBright, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("पृष्ठ सेव करें", color = GoldBright, style = MaterialTheme.typography.labelMedium)
                    }
                    Button(
                        onClick = { onAiNotesForCurrentPaper(currentLoadedUrl, currentPageTitle) },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.weight(1f).height(38.dp)
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("AI हिंदी नोट्स", style = MaterialTheme.typography.labelMedium)
                    }
                    IconButton(
                        onClick = { onOpenExternal(currentLoadedUrl) },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "ब्राउज़र में खोलें", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        if (isLoading) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = GoldBright
            )
        }

        // Full-Screen In-App Live Newspaper WebView
        Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.loadWithOverviewMode = true
                        settings.useWideViewPort = true
                        settings.builtInZoomControls = true
                        settings.displayZoomControls = false
                        settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                        webChromeClient = object : WebChromeClient() {
                            override fun onReceivedTitle(view: WebView?, title: String?) {
                                if (!title.isNullOrBlank()) currentPageTitle = title
                            }
                        }
                        webViewClient = object : WebViewClient() {
                            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                isLoading = true
                                if (!url.isNullOrBlank()) currentLoadedUrl = url
                                canGoBack = view?.canGoBack() == true
                                canGoForward = view?.canGoForward() == true
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                isLoading = false
                                if (!url.isNullOrBlank()) currentLoadedUrl = url
                                canGoBack = view?.canGoBack() == true
                                canGoForward = view?.canGoForward() == true
                            }

                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                val nextUrl = request?.url?.toString().orEmpty()
                                return if (nextUrl.startsWith("http://") || nextUrl.startsWith("https://")) {
                                    // Keep all newspaper links inside the app WebView!
                                    false
                                } else {
                                    true
                                }
                            }
                        }
                        loadUrl(activeUrl)
                        webViewRef = this
                    }
                },
                update = { wv ->
                    if (wv.tag != activeUrl) {
                        wv.tag = activeUrl
                        wv.loadUrl(activeUrl)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun NewspaperArticleCard(
    article: NewspaperArticleItem,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onReadFullInApp: () -> Unit,
    onSaveToNotes: () -> Unit,
    onAiHindiNotes: () -> Unit,
    onOpenExternal: () -> Unit
) {
    var expanded by remember { mutableStateOf(true) }

    Card(
        onClick = { expanded = !expanded },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("newspaper_card_${article.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    InfoBadge(
                        label = article.paperName,
                        containerColor = if (article.paperName == "घटना चक्र हिंदी") MaterialTheme.colorScheme.secondaryContainer
                        else MaterialTheme.colorScheme.primaryContainer,
                        contentColor = if (article.paperName == "घटना चक्र हिंदी") MaterialTheme.colorScheme.onSecondaryContainer
                        else MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    if (article.isLiveFeed) {
                        InfoBadge(
                            label = "दैनिक लाइव RSS",
                            containerColor = LiveCrimson.copy(alpha = 0.14f),
                            contentColor = LiveCrimson
                        )
                    }
                }
                IconButton(onClick = onToggleSave) {
                    Icon(
                        imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = if (isSaved) "सेव हटाएं" else "सेव करें",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Explicit Source & Date/Time Attribution Box (Requested by user!)
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Default.Schedule, contentDescription = null, tint = StudySuccess, modifier = Modifier.size(14.dp))
                        Text(
                            text = "${article.dateTimeLabel.ifBlank { YouTubeFeedService.formatCurrentIstDateTime() }} • ${article.category}",
                            style = MaterialTheme.typography.labelSmall,
                            color = StudySuccess,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Default.Link, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                        Text(
                            text = "समाचार स्रोत: ${article.paperName} (${article.sourceUrl})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = article.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = article.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (expanded) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = article.details,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (article.examPointsHindi.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("परीक्षा उपयोगी मुख्य बिंदु:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    article.examPointsHindi.forEach { pt ->
                        Text("• $pt", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 2.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            // Primary Action: Read Full Article/Newspaper Directly Inside App
            Button(
                onClick = onReadFullInApp,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .testTag("read_full_in_app_${article.id}")
            ) {
                Icon(Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("पूरा समाचार / अख़बार इसी ऐप में पढ़ें", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onSaveToNotes,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.NoteAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("नोट्स में सेव", style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = onAiHindiNotes,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("AI हिंदी नोट्स", style = MaterialTheme.typography.labelMedium)
                }
                IconButton(onClick = onOpenExternal) {
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "बाहरी ब्राउज़र में खोलें", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
