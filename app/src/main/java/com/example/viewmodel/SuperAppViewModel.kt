package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdminSubscriptionConfig
import com.example.data.CommunityPost
import com.example.data.ContentReport
import com.example.data.CuratedResource
import com.example.data.McqQuestion
import com.example.data.PdfLibraryDoc
import com.example.data.PreferencesRepository
import com.example.data.QuestionBookmark
import com.example.data.RevisionCard
import com.example.data.SuperAppCatalog
import com.example.data.SuperAppRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private const val TAG = "SuperAppVM"

class SuperAppViewModel(
    private val repository: SuperAppRepository?,
    private val preferencesRepository: PreferencesRepository,
    private val currentUserId: String?,
    private val currentUserName: String,
    val currentUserEmail: String
) : ViewModel() {

    val isGuest: Boolean = currentUserId == null || repository == null
    val isAdmin: Boolean = !isGuest && currentUserEmail.equals(SuperAppCatalog.ADMIN_EMAIL, ignoreCase = true)

    // Local guest fallback states (zero unauthenticated Firestore calls!)
    private val _guestRevisionCards = MutableStateFlow<List<RevisionCard>>(emptyList())
    private val _guestQuestionBookmarks = MutableStateFlow<List<QuestionBookmark>>(emptyList())
    private val _guestPdfDocs = MutableStateFlow<List<PdfLibraryDoc>>(emptyList())

    val revisionCards: StateFlow<List<RevisionCard>> =
        if (repository != null && currentUserId != null) {
            repository.observeRevisionCards(currentUserId)
                .catch { logError("revision_cards", it); emit(emptyList()) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        } else {
            _guestRevisionCards.asStateFlow()
        }

    val questionBookmarks: StateFlow<List<QuestionBookmark>> =
        if (repository != null && currentUserId != null) {
            repository.observeQuestionBookmarks(currentUserId)
                .catch { logError("question_bookmarks", it); emit(emptyList()) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        } else {
            _guestQuestionBookmarks.asStateFlow()
        }

    val pdfLibraryDocs: StateFlow<List<PdfLibraryDoc>> =
        if (repository != null && currentUserId != null) {
            repository.observePdfLibrary(currentUserId)
                .catch { logError("pdf_library", it); emit(emptyList()) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        } else {
            _guestPdfDocs.asStateFlow()
        }

    val communityPosts: StateFlow<List<CommunityPost>> =
        if (repository != null && currentUserId != null) {
            repository.observeCommunityPosts()
                .catch { logError("community_posts", it); emit(emptyList()) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        } else {
            flowOf(emptyList<CommunityPost>()).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        }

    val contentReports: StateFlow<List<ContentReport>> =
        if (repository != null && currentUserId != null) {
            repository.observeReports(isAdmin, currentUserId)
                .catch { logError("content_reports", it); emit(emptyList()) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        } else {
            flowOf(emptyList<ContentReport>()).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        }

    val curatedResources: StateFlow<List<CuratedResource>> =
        if (repository != null && currentUserId != null) {
            repository.observeCuratedResources()
                .catch { logError("curated_resources", it); emit(emptyList()) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        } else {
            flowOf(emptyList<CuratedResource>()).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        }

    // Remote Firestore (when signed in) + local DataStore fallback for Admin Subscription Control
    val subscriptionConfig: StateFlow<AdminSubscriptionConfig> =
        if (repository != null && currentUserId != null) {
            combine(
                repository.observeSubscriptionConfig().catch { logError("subscription_config", it); emit(null) },
                preferencesRepository.adminSubscriptionConfigFlow
            ) { remote, local ->
                remote ?: local
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AdminSubscriptionConfig())
        } else {
            preferencesRepository.adminSubscriptionConfigFlow
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AdminSubscriptionConfig())
        }

    // Spaced Repetition Operations
    fun addRevisionCard(
        title: String,
        content: String,
        subject: String,
        sourceType: String = "MANUAL",
        onResult: (String) -> Unit
    ) {
        val nextDate = addDaysToToday(1)
        val card = RevisionCard(
            id = if (isGuest) "guest_rev_${System.currentTimeMillis()}" else "",
            userId = currentUserId ?: "guest",
            title = title,
            content = content,
            subject = subject,
            sourceType = sourceType,
            intervalDays = 1L,
            repetitions = 0L,
            nextReviewDateKey = nextDate
        )
        if (repository == null || currentUserId == null) {
            _guestRevisionCards.update { listOf(card) + it }
            onResult("रिवीजन कार्ड (अतिथि सत्र) में जोड़ा गया।")
            return
        }
        viewModelScope.launch {
            repository.saveRevisionCard(currentUserId, card)
                .onSuccess { onResult("स्पैस्ड रिवीजन कतार में जोड़ा गया!") }
                .onFailure { onResult("सेव करने में त्रुटि: ${it.localizedMessage}") }
        }
    }

    fun markRevisionReviewed(card: RevisionCard, quality: String, onResult: (String) -> Unit) {
        val schedule = listOf(1L, 3L, 7L, 15L, 30L)
        val nextReps = if (quality == "HARD") 0L else card.repetitions + 1L
        val nextInterval = when (quality) {
            "HARD" -> 1L
            "EASY" -> schedule.getOrElse((nextReps + 1).toInt().coerceAtMost(schedule.lastIndex)) { 30L }
            else -> schedule.getOrElse(nextReps.toInt().coerceAtMost(schedule.lastIndex)) { 30L }
        }
        val updated = card.copy(
            intervalDays = nextInterval,
            repetitions = nextReps,
            nextReviewDateKey = addDaysToToday(nextInterval.toInt())
        )
        if (repository == null || currentUserId == null) {
            _guestRevisionCards.update { list -> list.map { if (it.id == card.id) updated else it } }
            onResult("अगला रिवीजन $nextInterval दिन बाद निर्धारित।")
            return
        }
        viewModelScope.launch {
            repository.saveRevisionCard(currentUserId, updated)
                .onSuccess { onResult("अगला रिवीजन $nextInterval दिन बाद (${updated.nextReviewDateKey}) निर्धारित!") }
                .onFailure { onResult("रिवीजन अपडेट नहीं हो सका।") }
        }
    }

    fun deleteRevisionCard(cardId: String) {
        if (repository == null || currentUserId == null) {
            _guestRevisionCards.update { it.filterNot { c -> c.id == cardId } }
            return
        }
        viewModelScope.launch { repository.deleteRevisionCard(currentUserId, cardId) }
    }

    // Question Bookmarks & Wrong-Answer Notebook
    fun saveQuestionToNotebook(
        question: McqQuestion,
        examTag: String,
        wrongAnswer: Boolean,
        bookmarked: Boolean,
        onResult: (String) -> Unit = {}
    ) {
        val record = QuestionBookmark(
            id = question.id,
            userId = currentUserId ?: "guest",
            questionId = question.id,
            question = question.question,
            options = question.options,
            correctIndex = question.correctIndex.toLong(),
            explanation = question.explanation,
            topic = question.topic,
            examTag = examTag,
            wrongAnswer = wrongAnswer,
            bookmarked = bookmarked
        )
        if (repository == null || currentUserId == null) {
            _guestQuestionBookmarks.update { list ->
                val filtered = list.filterNot { it.questionId == record.questionId }
                listOf(record) + filtered
            }
            onResult("प्रश्न अभ्यास नोटबुक में सहेजा गया।")
            return
        }
        viewModelScope.launch {
            repository.upsertQuestionBookmark(currentUserId, record)
                .onSuccess { onResult("प्रश्न क्लाउड नोटबुक में सेव हुआ!") }
                .onFailure { onResult("प्रश्न सेव नहीं हो सका।") }
        }
    }

    // PDF University Docs
    fun savePdfDoc(doc: PdfLibraryDoc, onSaved: (String) -> Unit = {}, onError: (String) -> Unit = {}) {
        if (repository == null || currentUserId == null) {
            val id = doc.id.ifBlank { "guest_pdf_${System.currentTimeMillis()}" }
            val updated = doc.copy(id = id)
            _guestPdfDocs.update { list ->
                val exists = list.any { it.id == id }
                if (exists) list.map { if (it.id == id) updated else it } else listOf(updated) + list
            }
            onSaved(id)
            return
        }
        viewModelScope.launch {
            repository.savePdfDoc(currentUserId, doc)
                .onSuccess { id -> onSaved(id) }
                .onFailure { err -> onError(err.localizedMessage ?: "PDF सेव नहीं हो सकी।") }
        }
    }

    fun deletePdfDoc(pdfId: String) {
        if (repository == null || currentUserId == null) {
            _guestPdfDocs.update { it.filterNot { d -> d.id == pdfId } }
            return
        }
        viewModelScope.launch { repository.deletePdfDoc(currentUserId, pdfId) }
    }

    // Study Community & Reporting
    fun createCommunityPost(groupTag: String, title: String, body: String, onResult: (String) -> Unit) {
        if (repository == null || currentUserId == null) {
            onResult("समुदाय में पोस्ट करने के लिए कृपया Google से साइन इन करें।")
            return
        }
        viewModelScope.launch {
            repository.createCommunityPost(currentUserId, currentUserName, groupTag, title, body)
                .onSuccess { onResult("आपकी चर्चा समुदाय में प्रकाशित हो गई!") }
                .onFailure { onResult("पोस्ट प्रकाशित नहीं हो सकी: ${it.localizedMessage}") }
        }
    }

    fun likeCommunityPost(post: CommunityPost) {
        if (repository == null || currentUserId == null) return
        viewModelScope.launch { repository.likeCommunityPost(post.id, post.likesCount) }
    }

    fun deleteCommunityPost(postId: String, onResult: (String) -> Unit) {
        if (repository == null || currentUserId == null) return
        viewModelScope.launch {
            repository.deleteCommunityPost(postId)
                .onSuccess { onResult("पोस्ट हटा दी गई।") }
                .onFailure { onResult("पोस्ट नहीं हटाई जा सकी।") }
        }
    }

    fun submitReport(targetType: String, targetRef: String, reason: String, onResult: (String) -> Unit) {
        if (repository == null || currentUserId == null) {
            onResult("रिपोर्ट भेजने के लिए Google साइन-इन आवश्यक है।")
            return
        }
        viewModelScope.launch {
            repository.submitContentReport(currentUserId, targetType, targetRef, reason)
                .onSuccess { onResult("धन्यवाद! आपकी रिपोर्ट समीक्षा हेतु दर्ज कर ली गई है।") }
                .onFailure { onResult("रिपोर्ट भेजने में त्रुटि।") }
        }
    }

    fun resolveReport(reportId: String, status: String, onResult: (String) -> Unit) {
        if (!isAdmin || repository == null) {
            onResult("केवल अधिकृत एडमिन ही रिपोर्ट स्थिति बदल सकते हैं।")
            return
        }
        viewModelScope.launch {
            repository.resolveReportAsAdmin(reportId, status)
                .onSuccess { onResult("रिपोर्ट स्थिति '$status' अपडेट हुई।") }
                .onFailure { onResult("अपडेट त्रुटि: ${it.localizedMessage}") }
        }
    }

    fun addCuratedResource(resource: CuratedResource, onResult: (String) -> Unit) {
        if (!isAdmin || repository == null || currentUserId == null) {
            onResult("केवल अधिकृत एडमिन ही नए संसाधन जोड़ सकते हैं।")
            return
        }
        viewModelScope.launch {
            repository.addCuratedResourceAsAdmin(currentUserId, resource)
                .onSuccess { onResult("सत्यापित शैक्षणिक संसाधन जोड़ा गया!") }
                .onFailure { onResult("संसाधन नहीं जोड़ा जा सका: ${it.localizedMessage}") }
        }
    }

    fun saveAdminSubscriptionConfig(config: AdminSubscriptionConfig, onResult: (String) -> Unit) {
        if (!isAdmin) {
            onResult("केवल अधिकृत एडमिन (${SuperAppCatalog.ADMIN_EMAIL}) ही सब्सक्रिप्शन सेटिंग बदल सकते हैं।")
            return
        }
        viewModelScope.launch {
            preferencesRepository.saveAdminSubscriptionConfig(config)
            if (repository != null && currentUserId != null) {
                repository.updateSubscriptionConfigAsAdmin(currentUserId, config)
                    .onSuccess {
                        val modeMsg = if (config.subscriptionEnabled) "सदस्यता मोड सक्रिय" else "100% निःशुल्क मोड सक्रिय"
                        onResult("एडमिन सब्सक्रिप्शन सेटिंग क्लाउड में सेव हुई! ($modeMsg)")
                    }
                    .onFailure { err ->
                        onResult("स्थानीय सेव सफल, क्लाउड सिंक त्रुटि: ${err.localizedMessage}")
                    }
            } else {
                onResult("एडमिन सब्सक्रिप्शन सेटिंग सेव हुई।")
            }
        }
    }

    fun deleteAccountAndData(onSuccess: () -> Unit, onError: (String) -> Unit) {
        if (repository == null || currentUserId == null) {
            onError("अतिथि सत्र में कोई क्लाउड खाता नहीं है।")
            return
        }
        viewModelScope.launch {
            repository.deleteAccountAndData(currentUserId)
                .onSuccess { onSuccess() }
                .onFailure { err ->
                    onError(
                        err.localizedMessage
                            ?: "खाता हटाने के लिए हालिया Google साइन-इन आवश्यक है। कृपया लॉगआउट कर पुनः लॉगिन करें।"
                    )
                }
        }
    }

    private fun addDaysToToday(days: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, days)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    private fun logError(tag: String, error: Throwable) {
        val fs = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
        if (fs == null && error is CancellationException) throw error
        Log.w(TAG, "Stream error ($tag): ${error.message}")
    }
}
