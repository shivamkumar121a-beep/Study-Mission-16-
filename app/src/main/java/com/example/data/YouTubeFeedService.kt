package com.example.data

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

private const val TAG = "YouTubeFeedService"

/**
 * Fetches live, publicly available Atom feeds from official educational YouTube channels
 * AND live daily public RSS Current Affairs feeds (PIB, NewsOnAIR Hindi, The Hindu)
 * with exact formatted Indian Date & Time (dd MMM yyyy • hh:mm a) for automatic daily updates.
 */
class YouTubeFeedService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    companion object {
        private val istTimeZone: TimeZone = TimeZone.getTimeZone("Asia/Kolkata")

        fun formatIstDateTime(epochMs: Long): String {
            if (epochMs <= 0L) return formatCurrentIstDateTime()
            val fmt = SimpleDateFormat("dd MMM yyyy • hh:mm a", Locale.ENGLISH).apply {
                timeZone = istTimeZone
            }
            return fmt.format(Date(epochMs))
        }

        fun formatCurrentIstDateTime(): String {
            val fmt = SimpleDateFormat("dd MMM yyyy • hh:mm a", Locale.ENGLISH).apply {
                timeZone = istTimeZone
            }
            return fmt.format(Date())
        }

        fun formatTodayShortDate(): String {
            val fmt = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).apply {
                timeZone = istTimeZone
            }
            return fmt.format(Date())
        }

        fun parseIso8601ToEpoch(raw: String): Long {
            val trimmed = raw.trim()
            if (trimmed.isBlank()) return 0L
            val patterns = listOf(
                "yyyy-MM-dd'T'HH:mm:ssXXX",
                "yyyy-MM-dd'T'HH:mm:ss'Z'",
                "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
                "yyyy-MM-dd'T'HH:mm:ssZ"
            )
            for (p in patterns) {
                try {
                    val sdf = SimpleDateFormat(p, Locale.US)
                    sdf.timeZone = TimeZone.getTimeZone("UTC")
                    val d = sdf.parse(trimmed)
                    if (d != null) return d.time
                } catch (_: Exception) { }
            }
            return 0L
        }

        fun parseRssPubDateToEpoch(raw: String): Long {
            val trimmed = raw.trim()
            if (trimmed.isBlank()) return 0L
            val patterns = listOf(
                "EEE, dd MMM yyyy HH:mm:ss Z",
                "EEE, dd MMM yyyy HH:mm:ss zzz",
                "dd MMM yyyy HH:mm:ss Z",
                "yyyy-MM-dd'T'HH:mm:ssXXX",
                "yyyy-MM-dd HH:mm:ss"
            )
            for (p in patterns) {
                try {
                    val sdf = SimpleDateFormat(p, Locale.US)
                    val d = sdf.parse(trimmed)
                    if (d != null) return d.time
                } catch (_: Exception) { }
            }
            return 0L
        }
    }

    suspend fun fetchLiveOfficialUploads(channels: List<OfficialChannel>): List<LectureItem> =
        withContext(Dispatchers.IO) {
            coroutineScope {
                channels.filter { it.channelId.isNotBlank() }
                    .map { channel ->
                        async { fetchChannelFeed(channel) }
                    }
                    .awaitAll()
                    .flatten()
                    .sortedByDescending { it.publishedEpochMs }
            }
        }

    suspend fun fetchLiveDailyCurrentAffairs(): List<CurrentAffairsItem> =
        withContext(Dispatchers.IO) {
            val feeds = listOf(
                Triple("https://www.newsonair.gov.in/hindi/feed/", "आकाशवाणी समाचार (AIR Hindi)", "राष्ट्रीय व दैनिक"),
                Triple("https://pib.gov.in/RssMain.aspx?ModId=6&Lang=1&Regid=3", "PIB भारत सरकार", "सरकारी योजनाएँ"),
                Triple("https://www.thehindu.com/news/national/feeder/default.rss", "The Hindu (राष्ट्रीय)", "UPSC करेंट अफेयर्स"),
                Triple("https://www.thehindu.com/opinion/editorial/feeder/default.rss", "The Hindu संपादकीय", "संपादकीय विश्लेषण")
            )
            coroutineScope {
                feeds.map { (url, source, defaultCat) ->
                    async { fetchRssCurrentAffairs(url, source, defaultCat) }
                }.awaitAll()
                    .flatten()
                    .distinctBy { it.title.lowercase() }
                    .sortedByDescending { it.publishedEpochMs }
            }
        }

    /**
     * Fetches daily live RSS updates for The Hindu, Amar Ujala, Dainik Jagran,
     * and daily Hindi exam pointers for Ghatna Chakra Hindi with exact IST Date & Time.
     */
    suspend fun fetchLiveNewspapersAndGhatnaChakra(): List<NewspaperArticleItem> =
        withContext(Dispatchers.IO) {
            val newspaperFeeds = listOf(
                Triple("https://www.thehindu.com/news/national/feeder/default.rss", "The Hindu", "राष्ट्रीय व UPSC"),
                Triple("https://www.thehindu.com/opinion/editorial/feeder/default.rss", "The Hindu", "संपादकीय विश्लेषण"),
                Triple("https://www.amarujala.com/rss/india-news.xml", "अमर उजाला", "देश-दुनिया (हिंदी)"),
                Triple("https://www.amarujala.com/rss/breaking-news.xml", "अमर उजाला", "ताज़ा समाचार"),
                Triple("https://www.jagran.com/rss/news/national.xml", "दैनिक जागरण", "राष्ट्रीय समाचार (हिंदी)"),
                Triple("https://www.newsonair.gov.in/hindi/feed/", "घटना चक्र हिंदी", "दैनिक करेंट पॉइंटर"),
                Triple("https://pib.gov.in/RssMain.aspx?ModId=6&Lang=1&Regid=3", "घटना चक्र हिंदी", "सरकारी तथ्य व योजनाएँ")
            )
            coroutineScope {
                newspaperFeeds.map { (url, paperName, cat) ->
                    async { fetchNewspaperRss(url, paperName, cat) }
                }.awaitAll()
                    .flatten()
                    .distinctBy { "${it.paperName}_${it.title.lowercase()}" }
                    .sortedByDescending { it.publishedEpochMs }
            }
        }

    private fun fetchNewspaperRss(
        rssUrl: String,
        paperName: String,
        defaultCategory: String
    ): List<NewspaperArticleItem> {
        return try {
            val request = Request.Builder()
                .url(rssUrl)
                .header("User-Agent", "StudyMission16Plus/2.5")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return emptyList()
                val xml = response.body?.string().orEmpty()
                if (xml.isBlank()) return emptyList()
                parseNewspaperRssXml(xml, paperName, defaultCategory)
            }
        } catch (e: Exception) {
            Log.w(TAG, "Newspaper RSS skipped for $paperName: ${e.message}")
            emptyList()
        }
    }

    private fun parseNewspaperRssXml(
        xml: String,
        paperName: String,
        defaultCategory: String
    ): List<NewspaperArticleItem> {
        val items = mutableListOf<NewspaperArticleItem>()
        val factory = XmlPullParserFactory.newInstance()
        val parser = factory.newPullParser()
        parser.setInput(StringReader(xml))

        var inItem = false
        var title = ""
        var desc = ""
        var encodedContent = ""
        var link = ""
        var pubDateRaw = ""

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT && items.size < 8) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    when (parser.name.lowercase()) {
                        "item" -> {
                            inItem = true
                            title = ""
                            desc = ""
                            encodedContent = ""
                            link = ""
                            pubDateRaw = ""
                        }
                        "title" -> if (inItem) title = stripHtml(parser.nextText())
                        "description" -> if (inItem) desc = stripHtml(parser.nextText())
                        "content:encoded", "encoded", "content" -> if (inItem) encodedContent = stripHtml(parser.nextText())
                        "link" -> if (inItem) link = parser.nextText().trim()
                        "pubdate" -> if (inItem) pubDateRaw = parser.nextText().trim()
                    }
                }
                XmlPullParser.END_TAG -> {
                    if (parser.name.equals("item", ignoreCase = true) && inItem) {
                        inItem = false
                        if (title.isNotBlank()) {
                            val epoch = parseRssPubDateToEpoch(pubDateRaw)
                            val dtLabel = if (epoch > 0L) formatIstDateTime(epoch) else formatCurrentIstDateTime()
                            val officialBaseUrl = when (paperName) {
                                "The Hindu" -> "https://www.thehindu.com/todays-paper/"
                                "अमर उजाला" -> "https://www.amarujala.com/"
                                "दैनिक जागरण" -> "https://www.jagran.com/"
                                else -> "https://www.samsamyikghatnachakra.com/"
                            }
                            val resolvedUrl = link.ifBlank { officialBaseUrl }
                            val rawBody = if (encodedContent.length > desc.length) encodedContent else desc
                            val fullBody = if (rawBody.length >= 180) {
                                rawBody
                            } else {
                                buildString {
                                    if (rawBody.isNotBlank()) append(rawBody).append("\n\n")
                                    append("यह समाचार आधिकारिक स्रोत ($paperName) की लाइव दैनिक न्यूज़ फ़ीड से सीधे लिया गया है। ")
                                    append("पूरा मूल समाचार और संपादकीय पृष्ठ पढ़ने के लिए नीचे 'पूरा अख़बार/लेख ऐप में पढ़ें' बटन दबाएं, या 'AI हिंदी नोट्स' से इस खबर का संपूर्ण परीक्षा-उपयोगी हिंदी विश्लेषण तैयार करें।")
                                }
                            }
                            items.add(
                                NewspaperArticleItem(
                                    id = "np_${paperName.hashCode()}_${title.hashCode()}",
                                    paperName = paperName,
                                    title = title,
                                    summary = fullBody.take(480),
                                    details = "$fullBody\n\nआधिकारिक समाचार स्रोत: $paperName\nमूल लिंक: $resolvedUrl",
                                    category = detectNewsCategory(title, defaultCategory),
                                    examPointsHindi = listOf(
                                        "आधिकारिक स्रोत: $paperName ($resolvedUrl)",
                                        "प्रकाशन तिथि व समय: $dtLabel",
                                        "पूरा मूल समाचार इसी ऐप के इन-ऐप अख़बार रीडर में पढ़ें या AI से UPSC/UPPCS हिंदी नोट्स बनाएं"
                                    ),
                                    sourceUrl = resolvedUrl,
                                    dateTimeLabel = dtLabel,
                                    publishedEpochMs = if (epoch > 0L) epoch else System.currentTimeMillis(),
                                    isLiveFeed = true
                                )
                            )
                        }
                    }
                }
            }
            eventType = parser.next()
        }
        return items
    }

    private fun fetchChannelFeed(channel: OfficialChannel): List<LectureItem> {
        val url = "https://www.youtube.com/feeds/videos.xml?channel_id=${channel.channelId}"
        return try {
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "StudyMission16Plus/2.0")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return emptyList()
                val xml = response.body?.string().orEmpty()
                if (xml.isBlank()) return emptyList()
                parseAtomFeed(xml, channel)
            }
        } catch (e: Exception) {
            Log.w(TAG, "Feed fetch skipped for ${channel.name}: ${e.message}")
            emptyList()
        }
    }

    private fun parseAtomFeed(xml: String, channel: OfficialChannel): List<LectureItem> {
        val results = mutableListOf<LectureItem>()
        val factory = XmlPullParserFactory.newInstance()
        factory.isNamespaceAware = true
        val parser = factory.newPullParser()
        parser.setInput(StringReader(xml))

        var inEntry = false
        var videoId = ""
        var title = ""
        var publishedRaw = ""
        var watchUrl = ""

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT && results.size < 6) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    when (parser.name) {
                        "entry" -> {
                            inEntry = true
                            videoId = ""
                            title = ""
                            publishedRaw = ""
                            watchUrl = ""
                        }
                        "videoId" -> if (inEntry) videoId = parser.nextText().trim()
                        "title" -> if (inEntry) title = parser.nextText().trim()
                        "published" -> if (inEntry) publishedRaw = parser.nextText().trim()
                        "link" -> if (inEntry) {
                            val href = parser.getAttributeValue(null, "href").orEmpty()
                            if (href.contains("youtube.com")) watchUrl = href
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    if (parser.name == "entry" && inEntry) {
                        inEntry = false
                        if (videoId.isNotBlank() && title.isNotBlank()) {
                            val epoch = parseIso8601ToEpoch(publishedRaw)
                            val formattedDateTime = if (epoch > 0L) {
                                formatIstDateTime(epoch)
                            } else {
                                formatCurrentIstDateTime()
                            }
                            val detectedSubject = detectSubjectFromTitle(title, channel.examFocus)
                            results.add(
                                LectureItem(
                                    id = "yt_${channel.id}_$videoId",
                                    videoId = videoId,
                                    title = title,
                                    teacherOrChannel = channel.name,
                                    examCategory = channel.examFocus,
                                    subject = detectedSubject,
                                    subTopic = "नवीनतम आधिकारिक कक्षा",
                                    language = "हिंदी",
                                    durationLabel = "इन-ऐप वीडियो",
                                    publishedLabel = formattedDateTime,
                                    officialWatchUrl = watchUrl.ifBlank { "https://m.youtube.com/watch?v=$videoId" },
                                    playlistUrl = channel.officialUrl,
                                    isLiveFeedItem = true,
                                    publishedEpochMs = if (epoch > 0L) epoch else System.currentTimeMillis()
                                )
                            )
                        }
                    }
                }
            }
            eventType = parser.next()
        }
        return results
    }

    private fun fetchRssCurrentAffairs(
        rssUrl: String,
        sourceName: String,
        defaultCategory: String
    ): List<CurrentAffairsItem> {
        return try {
            val request = Request.Builder()
                .url(rssUrl)
                .header("User-Agent", "StudyMission16Plus/2.0")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return emptyList()
                val xml = response.body?.string().orEmpty()
                if (xml.isBlank()) return emptyList()
                parseRssFeed(xml, sourceName, defaultCategory)
            }
        } catch (e: Exception) {
            Log.w(TAG, "RSS fetch skipped for $sourceName: ${e.message}")
            emptyList()
        }
    }

    private fun parseRssFeed(
        xml: String,
        sourceName: String,
        defaultCategory: String
    ): List<CurrentAffairsItem> {
        val items = mutableListOf<CurrentAffairsItem>()
        val factory = XmlPullParserFactory.newInstance()
        val parser = factory.newPullParser()
        parser.setInput(StringReader(xml))

        var inItem = false
        var title = ""
        var desc = ""
        var link = ""
        var pubDateRaw = ""

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT && items.size < 6) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    when (parser.name.lowercase()) {
                        "item" -> {
                            inItem = true
                            title = ""
                            desc = ""
                            link = ""
                            pubDateRaw = ""
                        }
                        "title" -> if (inItem) title = stripHtml(parser.nextText())
                        "description" -> if (inItem) desc = stripHtml(parser.nextText())
                        "link" -> if (inItem) link = parser.nextText().trim()
                        "pubdate" -> if (inItem) pubDateRaw = parser.nextText().trim()
                    }
                }
                XmlPullParser.END_TAG -> {
                    if (parser.name.equals("item", ignoreCase = true) && inItem) {
                        inItem = false
                        if (title.isNotBlank()) {
                            val epoch = parseRssPubDateToEpoch(pubDateRaw)
                            val dateTimeStr = if (epoch > 0L) formatIstDateTime(epoch) else formatCurrentIstDateTime()
                            val cleanSummary = desc.ifBlank { "$sourceName से दैनिक परीक्षा-उपयोगी समाचार अपडेट।" }.take(260)
                            items.add(
                                CurrentAffairsItem(
                                    id = "rss_${sourceName.hashCode()}_${title.hashCode()}",
                                    title = title,
                                    summary = cleanSummary,
                                    details = desc.ifBlank { cleanSummary },
                                    keyPoints = listOf(
                                        "स्रोत: $sourceName",
                                        "प्रकाशन तिथि व समय: $dateTimeStr",
                                        "UPSC / UPPCS / UGC NET दैनिक करेंट अफेयर्स रिवीजन हेतु महत्वपूर्ण"
                                    ),
                                    category = detectNewsCategory(title, defaultCategory),
                                    compilation = "दैनिक",
                                    sourceName = sourceName,
                                    sourceUrl = link.ifBlank { "https://pib.gov.in/" },
                                    dateLabel = dateTimeStr,
                                    examTags = listOf("UPSC", "UPPCS", "दैनिक लाइव"),
                                    publishedEpochMs = if (epoch > 0L) epoch else System.currentTimeMillis(),
                                    isLiveRss = true
                                )
                            )
                        }
                    }
                }
            }
            eventType = parser.next()
        }
        return items
    }

    private fun stripHtml(raw: String): String {
        return raw.replace(Regex("<[^>]*>"), " ")
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun detectNewsCategory(title: String, fallback: String): String {
        val lower = title.lowercase()
        return when {
            lower.contains("editorial") || lower.contains("संपादकीय") -> "संपादकीय विश्लेषण"
            lower.contains("economy") || lower.contains("rbi") || lower.contains("gdp") || lower.contains("अर्थ") -> "अर्थव्यवस्था"
            lower.contains("isro") || lower.contains("space") || lower.contains("ai") || lower.contains("विज्ञान") -> "विज्ञान एवं तकनीक"
            lower.contains("climate") || lower.contains("पर्यावरण") || lower.contains("monsoon") || lower.contains("वन") -> "पर्यावरण"
            lower.contains("scheme") || lower.contains("yojana") || lower.contains("योजना") || lower.contains("मंत्रालय") -> "सरकारी योजनाएँ"
            lower.contains("world") || lower.contains("un ") || lower.contains("अंतर्राष्ट्रीय") -> "अंतर्राष्ट्रीय"
            else -> fallback
        }
    }

    private fun detectSubjectFromTitle(title: String, fallbackExam: String): String {
        val lower = title.lowercase()
        return when {
            lower.contains("geography") || lower.contains("भूगोल") || lower.contains("मानसून") || lower.contains("हिमालय") -> "भूगोल (Geography)"
            lower.contains("current") || lower.contains("करेंट") || lower.contains("hindu") || lower.contains("editorial") || lower.contains("समाचार") -> "करेंट अफेयर्स"
            lower.contains("polity") || lower.contains("संविधान") || lower.contains("राजव्यवस्था") -> "राजव्यवस्था (Polity)"
            lower.contains("history") || lower.contains("इतिहास") -> "इतिहास (History)"
            lower.contains("economy") || lower.contains("अर्थव्यवस्था") -> "अर्थव्यवस्था (Economy)"
            lower.contains("environment") || lower.contains("पर्यावरण") -> "पर्यावरण (Environment)"
            lower.contains("reasoning") || lower.contains("रीजनिंग") -> "रीज़निंग (Reasoning)"
            lower.contains("science") || lower.contains("विज्ञान") -> "सामान्य विज्ञान"
            else -> fallbackExam
        }
    }
}
