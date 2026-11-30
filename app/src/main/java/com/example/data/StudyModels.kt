package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val examGoal: String = "UGC NET/JRF भूगोल + UPSC",
    val dailyTargetHours: Long = 16L,
    val language: String = "hi",
    val darkThemeMode: String = "system",
    val notificationsEnabled: Boolean = true,
    val focusDndEnabled: Boolean = false,
    val streakDays: Long = 0L,
    val lastStudyDate: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudyNote(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val content: String = "",
    val folder: String = "भूगोल (Geography)",
    val topic: String = "",
    val importantPoints: List<String> = emptyList(),
    val imageUris: List<String> = emptyList(),
    val bookmarked: Boolean = false,
    val diaryEntry: Boolean = false,
    val dateKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudySession(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subject: String = "भूगोल (Geography)",
    val focusSeconds: Long = 0L,
    val breakSeconds: Long = 0L,
    val dateKey: String = "",
    val focusModeUsed: Boolean = false,
    val summary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TestAttempt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val testId: String = "",
    val testTitle: String = "",
    val category: String = "",
    val subject: String = "",
    val totalQuestions: Long = 0L,
    val correctCount: Long = 0L,
    val incorrectCount: Long = 0L,
    val unansweredCount: Long = 0L,
    val negativeMarking: Double = 0.33,
    val score: Double = 0.0,
    val accuracyPercent: Long = 0L,
    val durationSeconds: Long = 0L,
    val weakTopics: List<String> = emptyList(),
    val dateKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CalendarTask(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val category: String = "TARGET",
    val subject: String = "",
    val dateKey: String = "",
    val timeLabel: String = "",
    val completed: Boolean = false,
    val reminderEnabled: Boolean = true,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedLearningItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val itemType: String = "LECTURE",
    val refId: String = "",
    val title: String = "",
    val subtitle: String = "",
    val category: String = "",
    val externalUrl: String = "",
    val favorite: Boolean = false,
    val progressPercent: Long = 0L,
    val videoNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RevisionCard(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val content: String = "",
    val subject: String = "भूगोल (Geography)",
    val sourceType: String = "NOTE", // NOTE, MCQ, PDF, FLASHCARD, MANUAL
    val intervalDays: Long = 1L,
    val repetitions: Long = 0L,
    val nextReviewDateKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuestionBookmark(
    @DocumentId val id: String = "",
    val userId: String = "",
    val questionId: String = "",
    val question: String = "",
    val options: List<String> = emptyList(),
    val correctIndex: Long = 0L,
    val explanation: String = "",
    val topic: String = "",
    val examTag: String = "",
    val wrongAnswer: Boolean = false,
    val bookmarked: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PdfLibraryDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val uriString: String = "",
    val category: String = "भूगोल (Geography)",
    val totalPages: Long = 0L,
    val lastPage: Long = 0L,
    val bookmarkedPages: List<String> = emptyList(),
    val annotations: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CommunityPost(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val groupTag: String = "भूगोल (Geography)",
    val title: String = "",
    val body: String = "",
    val likesCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ContentReport(
    @DocumentId val id: String = "",
    val reporterId: String = "",
    val targetType: String = "BROKEN_LINK", // BROKEN_LINK, COMMUNITY_POST, QUESTION_ISSUE
    val targetRef: String = "",
    val reason: String = "",
    val status: String = "OPEN", // OPEN, REVIEWED, RESOLVED
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CuratedResource(
    @DocumentId val id: String = "",
    val createdBy: String = "",
    val resourceType: String = "TEACHER", // TEACHER, CHANNEL, PDF, ANNOUNCEMENT, SCHOLARSHIP
    val title: String = "",
    val subtitle: String = "",
    val category: String = "",
    val url: String = "",
    val pricingType: String = "FREE", // FREE, FREEMIUM, PAID, SCHOLARSHIP
    val verified: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null
)

// Domain models for curated official educational resources, labs, planner, and AI

data class OfficialChannel(
    val id: String,
    val name: String,
    val hindiLabel: String,
    val channelId: String,
    val examFocus: String,
    val officialUrl: String,
    val isPaidAppPartner: Boolean = false,
    val appDeepLink: String? = null,
    val credentials: String = "आधिकारिक हिंदी माध्यम शैक्षणिक चैनल",
    val pricingLabel: String = "निःशुल्क YouTube"
)

data class LectureItem(
    val id: String,
    val videoId: String,
    val title: String,
    val teacherOrChannel: String,
    val examCategory: String,
    val subject: String,
    val subTopic: String,
    val language: String = "हिंदी",
    val durationLabel: String,
    val publishedLabel: String,
    val officialWatchUrl: String,
    val playlistUrl: String? = null,
    val isLiveFeedItem: Boolean = false,
    val requiresOfficialPurchase: Boolean = false,
    val officialPurchaseUrl: String? = null,
    val freeAlternativeTitle: String? = null,
    val freeAlternativeUrl: String? = null,
    val publishedEpochMs: Long = 0L,
    val thumbnailUrl: String = if (videoId.isNotBlank()) "https://i.ytimg.com/vi/$videoId/hqdefault.jpg" else ""
)

data class CurrentAffairsItem(
    val id: String,
    val title: String,
    val summary: String,
    val details: String,
    val keyPoints: List<String>,
    val category: String,
    val compilation: String, // "दैनिक", "साप्ताहिक", "मासिक"
    val sourceName: String,
    val sourceUrl: String,
    val dateLabel: String,
    val examTags: List<String>,
    val publishedEpochMs: Long = 0L,
    val isLiveRss: Boolean = false
)

data class McqQuestion(
    val id: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val topic: String,
    val examYear: String = "",
    val sourceLabel: String = "अभ्यास प्रश्न",
    val difficulty: String = "मध्यम",
    val isVerifiedPyq: Boolean = false
)

data class MockTest(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val subject: String,
    val durationMinutes: Int,
    val defaultNegativeMarking: Double,
    val questions: List<McqQuestion>,
    val isAiGenerated: Boolean = false,
    val isPyqPaper: Boolean = false
)

enum class AiTeachingMode(
    val labelHindi: String,
    val shortDesc: String,
    val instruction: String
) {
    STANDARD(
        "मानक शिक्षक",
        "स्पष्ट व परीक्षा-उपयोगी हिंदी व्याख्या",
        "मानक हिंदी शिक्षक के रूप में सरल, संतुलित और परीक्षा-केंद्रित व्याख्या दें।"
    ),
    BEGINNER(
        "शुरुआती मोड",
        "शून्य से बुनियादी सरल समझ",
        "बिल्कुल शुरुआती छात्र के लिए दैनिक जीवन के सरल उदाहरणों से बुनियादी अवधारणा समझाएं।"
    ),
    ADVANCED(
        "उन्नत मोड",
        "गहन विश्लेषणात्मक व सिद्धांतपरक",
        "उन्नत स्नातकोत्तर स्तर की गहन व्याख्या, सिद्धांतों की तुलना और समालोचना प्रस्तुत करें।"
    ),
    UPSC_EXPERT(
        "UPSC विशेषज्ञ",
        "प्रीलिम्स + मेन्स + इंटरव्यू दृष्टिकोण",
        "अनुभवी UPSC मेंटर की तरह GS-1/2/3/4, प्रीलिम्स तथ्य, मेन्स उत्तर संरचना और करंट अफेयर्स जुड़ाव बताएं।"
    ),
    NET_JRF_PROF(
        "NET/JRF प्रोफेसर",
        "विद्वान, पुस्तकें, मॉडल व शोध दृष्टिकोण",
        "UGC NET/JRF भूगोल प्रोफेसर के रूप में प्रमुख भूगोलवेत्ताओं, कालानुक्रम, मॉडलों और अवधारणात्मक बारीकियों पर ज़ोर दें।"
    ),
    RESEARCH_SCHOLAR(
        "शोध छात्र मोड",
        "शोध प्रविधि, परिकल्पना व सांख्यिकी",
        "शोध विद्वान के रूप में शोध प्रविधि (Research Methodology), सांख्यिकीय परीक्षण, GIS व अकादमिक विश्लेषण दें।"
    ),
    REASONING_PRACTICE(
        "तर्कशक्ति व गणित",
        "चरण-दर-चरण हल व शॉर्टकट",
        "रीज़निंग व गणित शिक्षक के रूप में हर प्रश्न को चरण-दर-चरण (Step-by-step) हल करें और तार्किक त्रुटियाँ पकड़ें।"
    ),
    QUICK_REVISION(
        "त्वरित रिवीजन",
        "अंतिम समय के संक्षिप्त बुलेट नोट्स",
        "केवल मुख्य तथ्य, सूत्र, सारणी और 1-मिनट रिवीजन बिंदु संक्षिप्त रूप में दें।"
    ),
    THINK_LIKE_EXPERT(
        "विशेषज्ञ की तरह सोचें",
        "विकल्प उन्मूलन व तार्किक विश्लेषण",
        "THINK LIKE AN EXPERT मोड: छात्र को सिखाएं कि कठिन प्रश्न कैसे तोड़ें, गलत विकल्पों को तर्क से कैसे हटाएं (Option Elimination), छिपी हुई गलत मान्यताओं को कैसे पहचानें और प्रमाण-आधारित निष्कर्ष पर कैसे पहुंचें।"
    )
}

data class AiChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val attachmentLabel: String? = null,
    val modeLabel: String? = null,
    val timestampMs: Long = System.currentTimeMillis()
)

data class AiFlashcard(
    val front: String,
    val back: String,
    val topic: String
)

data class AnswerEvaluationResult(
    val estimatedScore: String,
    val introductionFeedback: String,
    val conceptualAccuracy: String,
    val structureAndFlow: String,
    val examplesAndDiagrams: String,
    val conclusionFeedback: String,
    val wordLimitAnalysis: String,
    val improvementSuggestions: List<String>,
    val modelOutline: String
)

data class OpenPdfResource(
    val id: String,
    val title: String,
    val provider: String,
    val category: String,
    val language: String,
    val licenseLabel: String,
    val description: String,
    val officialUrl: String
)

data class ScholarshipItem(
    val id: String,
    val title: String,
    val authority: String,
    val category: String,
    val eligibility: String,
    val typicalTimeline: String,
    val benefitSummary: String,
    val officialUrl: String
)

data class GeographyMapPin(
    val id: String,
    val nameHindi: String,
    val nameEnglish: String,
    val mapLayer: String, // INDIA_PHYSICAL, INDIA_RESOURCES, WORLD_PHYSICAL
    val xFraction: Float,
    val yFraction: Float,
    val category: String,
    val factsHindi: String,
    val examRelevance: String
)

data class GeographyDiagramModel(
    val id: String,
    val titleHindi: String,
    val subtitleEnglish: String,
    val category: String,
    val keyConcepts: List<String>,
    val hindiExplanation: String,
    val practiceQuestion: String,
    val practiceAnswer: String
)

data class ExamDashboardInfo(
    val id: String,
    val title: String,
    val subtitle: String,
    val classFilterKey: String,
    val testFilterKey: String,
    val syllabusUnits: List<String>,
    val freeStrategyTips: String
)

data class FeatureStatusEntry(
    val moduleName: String,
    val statusTag: String, // "पूर्ण (Completed)", "अनुमति आवश्यक", "लॉगिन/क्लाउड", "ऑफ़लाइन समर्थित"
    val details: String
)

data class MainsPracticeQuestion(
    val id: String,
    val examType: String,
    val paperTag: String,
    val yearLabel: String,
    val wordLimit: Int,
    val questionHindi: String,
    val keyDemandHints: String,
    val isPyq: Boolean = true
)

data class EvaluatedAnswerRecord(
    val id: String,
    val examType: String,
    val question: String,
    val studentAnswer: String,
    val wordLimit: Int,
    val wordCount: Int,
    val timestampLabel: String,
    val evaluation: AnswerEvaluationResult
)

data class NewspaperArticleItem(
    val id: String,
    val paperName: String, // "The Hindu", "अमर उजाला", "दैनिक जागरण", "घटना चक्र हिंदी"
    val title: String,
    val summary: String,
    val details: String,
    val category: String,
    val examPointsHindi: List<String>,
    val sourceUrl: String,
    val dateTimeLabel: String,
    val publishedEpochMs: Long = 0L,
    val isLiveFeed: Boolean = false
)

data class MindMapBranch(
    val title: String,
    val subPoints: List<String>
)

data class VisualMindMap(
    val centerTopic: String,
    val summaryHindi: String,
    val branches: List<MindMapBranch>
)

data class FormulaItem(
    val id: String,
    val subject: String,
    val titleHindi: String,
    val formulaExpression: String,
    val meaningHindi: String,
    val solvedExampleHindi: String
)

data class DebateMessage(
    val id: String,
    val speaker: String, // "छात्र" या "AI प्रतिपक्षी/निर्णायक"
    val isUser: Boolean,
    val text: String,
    val timestampLabel: String
)

/**
 * Admin-controlled Future Subscription & Monetization Configuration.
 * Default is 100% Free Mode (subscriptionEnabled = false) so Admin can enable
 * subscriptions 1-2 months later remotely without rebuilding the app.
 */
data class AdminSubscriptionConfig(
    val subscriptionEnabled: Boolean = false,
    val plannedLaunchLabel: String = "वर्तमान में 100% निःशुल्क • भविष्य योजना: 2 महीने बाद",
    val monthlyPriceInr: Long = 99L,
    val quarterlyPriceInr: Long = 249L,
    val yearlyPriceInr: Long = 799L,
    val freeTrialDays: Long = 7L,
    val scholarshipPassCode: String = "MISSION16FREE",
    val ewsScholarshipAlwaysFree: Boolean = true,
    val proModules: List<String> = listOf(
        "AI Study Universe Pro",
        "असीमित Mains उत्तर मूल्यांकन",
        "AI Exam Prediction Lab"
    ),
    val announcementBanner: String = "",
    val updatedBy: String = ""
)

data class OfflineMicroLesson(
    val id: String,
    val subject: String,
    val titleHindi: String,
    val readMinutes: Int,
    val bodyHindi: String,
    val quickRecallQuestion: String,
    val quickRecallAnswer: String
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
