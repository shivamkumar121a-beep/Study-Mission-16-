package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CalendarTask
import com.example.data.CurrentAffairsItem
import com.example.data.EducationalCatalog
import com.example.data.LectureItem
import com.example.data.MockTest
import com.example.data.NewspaperArticleItem
import com.example.data.PreferencesRepository
import com.example.data.SavedLearningItem
import com.example.data.StudyNote
import com.example.data.StudyRepository
import com.example.data.StudySession
import com.example.data.TestAttempt
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.YouTubeFeedService
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private const val TAG = "StudyMissionVM"

enum class TimerMode { IDLE, FOCUSING, ON_BREAK, PAUSED }

data class LiveTimerState(
    val mode: TimerMode = TimerMode.IDLE,
    val subject: String = "भूगोल (Geography)",
    val focusSeconds: Long = 0L,
    val breakSeconds: Long = 0L,
    val focusModeActive: Boolean = false,
    val breakIntervalMinutes: Int = 50,
    val breakReminderTriggered: Boolean = false
)

class StudyMissionViewModel(
    private val repository: StudyRepository?,
    private val preferencesRepository: PreferencesRepository,
    private val youtubeFeedService: YouTubeFeedService,
    val currentUserId: String?,
    initialDisplayName: String,
    initialEmail: String,
    initialPhotoUrl: String?
) : ViewModel() {

    val isGuestMode: Boolean = repository == null || currentUserId == null

    // Local Guest Mode states (no unauthenticated Firestore calls)
    private val _guestProfile = MutableStateFlow<UserProfile?>(
        UserProfile(
            id = "guest",
            userId = "guest",
            displayName = initialDisplayName.ifBlank { "अतिथि विद्यार्थी" },
            email = "",
            examGoal = "UGC NET/JRF भूगोल + UPSC",
            dailyTargetHours = 16L,
            language = "hi"
        )
    )
    private val _guestNotes = MutableStateFlow<List<StudyNote>>(emptyList())
    private val _guestSessions = MutableStateFlow<List<StudySession>>(emptyList())
    private val _guestAttempts = MutableStateFlow<List<TestAttempt>>(emptyList())
    private val _guestTasks = MutableStateFlow<List<CalendarTask>>(emptyList())
    private val _guestSavedItems = MutableStateFlow<List<SavedLearningItem>>(emptyList())

    val profileState: StateFlow<UiState<UserProfile?>> =
        if (repository != null && currentUserId != null) {
            repository.observeProfile(currentUserId)
                .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
                .catch { error -> handleStreamError(error, "प्रोफ़ाइल लोड करने में त्रुटि") { emit(it) } }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)
        } else {
            _guestProfile.map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Success(_guestProfile.value))
        }

    val notesState: StateFlow<UiState<List<StudyNote>>> =
        if (repository != null && currentUserId != null) {
            repository.observeNotes(currentUserId)
                .map<List<StudyNote>, UiState<List<StudyNote>>> { UiState.Success(it) }
                .catch { error -> handleStreamError(error, "नोट्स लोड करने में त्रुटि") { emit(it) } }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)
        } else {
            _guestNotes.map<List<StudyNote>, UiState<List<StudyNote>>> { UiState.Success(it) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Success(emptyList()))
        }

    val sessionsState: StateFlow<UiState<List<StudySession>>> =
        if (repository != null && currentUserId != null) {
            repository.observeStudySessions(currentUserId)
                .map<List<StudySession>, UiState<List<StudySession>>> { UiState.Success(it) }
                .catch { error -> handleStreamError(error, "अध्ययन रिकॉर्ड लोड करने में त्रुटि") { emit(it) } }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)
        } else {
            _guestSessions.map<List<StudySession>, UiState<List<StudySession>>> { UiState.Success(it) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Success(emptyList()))
        }

    val testAttemptsState: StateFlow<UiState<List<TestAttempt>>> =
        if (repository != null && currentUserId != null) {
            repository.observeTestAttempts(currentUserId)
                .map<List<TestAttempt>, UiState<List<TestAttempt>>> { UiState.Success(it) }
                .catch { error -> handleStreamError(error, "टेस्ट इतिहास लोड करने में त्रुटि") { emit(it) } }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)
        } else {
            _guestAttempts.map<List<TestAttempt>, UiState<List<TestAttempt>>> { UiState.Success(it) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Success(emptyList()))
        }

    val calendarTasksState: StateFlow<UiState<List<CalendarTask>>> =
        if (repository != null && currentUserId != null) {
            repository.observeCalendarTasks(currentUserId)
                .map<List<CalendarTask>, UiState<List<CalendarTask>>> { UiState.Success(it) }
                .catch { error -> handleStreamError(error, "कैलेंडर कार्य लोड करने में त्रुटि") { emit(it) } }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)
        } else {
            _guestTasks.map<List<CalendarTask>, UiState<List<CalendarTask>>> { UiState.Success(it) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Success(emptyList()))
        }

    val savedItemsState: StateFlow<UiState<List<SavedLearningItem>>> =
        if (repository != null && currentUserId != null) {
            repository.observeSavedItems(currentUserId)
                .map<List<SavedLearningItem>, UiState<List<SavedLearningItem>>> { UiState.Success(it) }
                .catch { error -> handleStreamError(error, "सेव की गई सामग्री लोड करने में त्रुटि") { emit(it) } }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)
        } else {
            _guestSavedItems.map<List<SavedLearningItem>, UiState<List<SavedLearningItem>>> { UiState.Success(it) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Success(emptyList()))
        }

    val themeMode: StateFlow<String> = preferencesRepository.themeModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), "light")

    private val _liveLectures = MutableStateFlow<List<LectureItem>>(emptyList())
    val liveLectures: StateFlow<List<LectureItem>> = _liveLectures.asStateFlow()

    private val _liveCurrentAffairs = MutableStateFlow<List<CurrentAffairsItem>>(emptyList())
    val liveCurrentAffairs: StateFlow<List<CurrentAffairsItem>> = _liveCurrentAffairs.asStateFlow()

    private val _liveNewspaperItems = MutableStateFlow<List<NewspaperArticleItem>>(emptyList())
    val liveNewspaperItems: StateFlow<List<NewspaperArticleItem>> = _liveNewspaperItems.asStateFlow()

    private val _isFetchingFeeds = MutableStateFlow(false)
    val isFetchingFeeds: StateFlow<Boolean> = _isFetchingFeeds.asStateFlow()

    private val _lastSyncLabel = MutableStateFlow(YouTubeFeedService.formatCurrentIstDateTime())
    val lastSyncLabel: StateFlow<String> = _lastSyncLabel.asStateFlow()

    private var lastSyncedEpochMs: Long = 0L
    private var lastSyncedDateKey: String = ""

    private val _timerState = MutableStateFlow(LiveTimerState())
    val timerState: StateFlow<LiveTimerState> = _timerState.asStateFlow()

    private val _aiGeneratedTests = MutableStateFlow<List<MockTest>>(emptyList())
    val aiGeneratedTests: StateFlow<List<MockTest>> = _aiGeneratedTests.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private var timerJob: Job? = null

    init {
        if (repository != null && currentUserId != null) {
            viewModelScope.launch {
                repository.ensureUserProfile(
                    userId = currentUserId,
                    displayName = initialDisplayName,
                    email = initialEmail,
                    photoUrl = initialPhotoUrl
                )
            }
        }
        viewModelScope.launch {
            preferencesRepository.breakIntervalMinutesFlow.collect { mins ->
                _timerState.update { it.copy(breakIntervalMinutes = mins) }
            }
        }
        viewModelScope.launch {
            preferencesRepository.lastAutoSyncEpochFlow.collect { epoch ->
                if (epoch > 0L) {
                    lastSyncedEpochMs = epoch
                    _lastSyncLabel.value = YouTubeFeedService.formatIstDateTime(epoch)
                }
            }
        }
        viewModelScope.launch {
            preferencesRepository.lastAutoSyncDateFlow.collect { dateKey ->
                lastSyncedDateKey = dateKey
            }
        }

        // Immediate auto-sync on app open + periodic automatic daily refresh while active
        refreshDailyLiveContent(manualTrigger = false)
        viewModelScope.launch {
            while (true) {
                delay(30L * 60L * 1000L) // Automatic check every 30 minutes & daily midnight rollover
                checkAndAutoSyncDaily()
            }
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun showStatus(message: String) {
        _statusMessage.value = message
    }

    fun checkAndAutoSyncDaily() {
        val now = System.currentTimeMillis()
        val today = todayDateKey()
        val dateChanged = lastSyncedDateKey != today
        val staleWindow = (now - lastSyncedEpochMs) > 15L * 60L * 1000L
        if (dateChanged || staleWindow || _liveLectures.value.isEmpty() || _liveCurrentAffairs.value.isEmpty() || _liveNewspaperItems.value.isEmpty()) {
            refreshDailyLiveContent(manualTrigger = false)
        }
    }

    fun refreshOfficialYouTubeFeeds() {
        refreshDailyLiveContent(manualTrigger = true)
    }

    fun refreshDailyLiveContent(manualTrigger: Boolean = false) {
        if (_isFetchingFeeds.value) return
        viewModelScope.launch {
            _isFetchingFeeds.value = true
            try {
                val freshVideos = youtubeFeedService.fetchLiveOfficialUploads(EducationalCatalog.officialChannels)
                if (freshVideos.isNotEmpty()) {
                    _liveLectures.value = freshVideos
                }
                val freshNews = youtubeFeedService.fetchLiveDailyCurrentAffairs()
                if (freshNews.isNotEmpty()) {
                    _liveCurrentAffairs.value = freshNews
                }
                val freshPapers = youtubeFeedService.fetchLiveNewspapersAndGhatnaChakra()
                if (freshPapers.isNotEmpty()) {
                    _liveNewspaperItems.value = freshPapers
                }
                val now = System.currentTimeMillis()
                val today = todayDateKey()
                lastSyncedEpochMs = now
                lastSyncedDateKey = today
                val formattedNow = YouTubeFeedService.formatIstDateTime(now)
                _lastSyncLabel.value = formattedNow
                preferencesRepository.recordDailyAutoSync(now, today)
                if (manualTrigger) {
                    showStatus("दैनिक कक्षाएँ, अख़बार, घटना चक्र व करेंट अफेयर्स अपडेट हुए ($formattedNow)")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Daily live content refresh error: ${e.message}")
            } finally {
                _isFetchingFeeds.value = false
            }
        }
    }

    // 16-Hour Study Timer Controls
    fun selectTimerSubject(subject: String) {
        _timerState.update { it.copy(subject = subject) }
    }

    fun startFocusTimer(focusMode: Boolean = false) {
        _timerState.update {
            it.copy(
                mode = TimerMode.FOCUSING,
                focusModeActive = focusMode || it.focusModeActive,
                breakReminderTriggered = false
            )
        }
        ensureTickerRunning()
    }

    fun startBreakTimer() {
        _timerState.update {
            it.copy(
                mode = TimerMode.ON_BREAK,
                breakReminderTriggered = false
            )
        }
        ensureTickerRunning()
    }

    fun pauseTimer() {
        _timerState.update { it.copy(mode = TimerMode.PAUSED) }
        timerJob?.cancel()
        timerJob = null
    }

    fun dismissBreakReminder() {
        _timerState.update { it.copy(breakReminderTriggered = false) }
    }

    fun setBreakInterval(minutes: Int) {
        viewModelScope.launch {
            preferencesRepository.setBreakIntervalMinutes(minutes)
        }
    }

    fun stopAndSaveStudySession(summary: String = "") {
        val current = _timerState.value
        timerJob?.cancel()
        timerJob = null
        _timerState.value = LiveTimerState(
            subject = current.subject,
            breakIntervalMinutes = current.breakIntervalMinutes
        )

        if (current.focusSeconds < 10L && current.breakSeconds < 10L) {
            _statusMessage.value = "सेव करने के लिए कम से कम 10 सेकंड अध्ययन दर्ज करें।"
            return
        }

        if (repository == null || currentUserId == null) {
            val localSession = StudySession(
                id = "guest_s_${System.currentTimeMillis()}",
                userId = "guest",
                subject = current.subject,
                focusSeconds = current.focusSeconds,
                breakSeconds = current.breakSeconds,
                dateKey = todayDateKey(),
                focusModeUsed = current.focusModeActive,
                summary = summary
            )
            _guestSessions.update { listOf(localSession) + it }
            _statusMessage.value = "अतिथि सत्र में रिकॉर्ड हुआ (क्लाउड सिंक के लिए Google लॉगिन करें)।"
            return
        }

        viewModelScope.launch {
            val result = repository.recordStudySession(
                userId = currentUserId,
                subject = current.subject,
                focusSeconds = current.focusSeconds,
                breakSeconds = current.breakSeconds,
                focusModeUsed = current.focusModeActive,
                summary = summary
            )
            if (result.isSuccess) {
                updateStudyStreakIfNeeded()
                _statusMessage.value = "अध्ययन सत्र सफलतापूर्वक क्लाउड में सेव हुआ!"
            } else {
                _statusMessage.value = "सत्र सेव नहीं हो सका: ${result.exceptionOrNull()?.localizedMessage}"
            }
        }
    }

    fun logManualStudySession(subject: String, focusMinutes: Int, breakMinutes: Int, summary: String) {
        if (focusMinutes <= 0) {
            _statusMessage.value = "कृपया सही अध्ययन मिनट दर्ज करें।"
            return
        }
        if (repository == null || currentUserId == null) {
            val localSession = StudySession(
                id = "guest_ms_${System.currentTimeMillis()}",
                userId = "guest",
                subject = subject,
                focusSeconds = focusMinutes.toLong() * 60L,
                breakSeconds = breakMinutes.toLong().coerceAtLeast(0L) * 60L,
                dateKey = todayDateKey(),
                focusModeUsed = false,
                summary = summary
            )
            _guestSessions.update { listOf(localSession) + it }
            _statusMessage.value = "$focusMinutes मिनट का अध्ययन दर्ज किया गया।"
            return
        }
        viewModelScope.launch {
            val res = repository.recordStudySession(
                userId = currentUserId,
                subject = subject,
                focusSeconds = focusMinutes.toLong() * 60L,
                breakSeconds = breakMinutes.toLong().coerceAtLeast(0L) * 60L,
                focusModeUsed = false,
                summary = summary
            )
            if (res.isSuccess) {
                updateStudyStreakIfNeeded()
                _statusMessage.value = "$focusMinutes मिनट का अध्ययन दर्ज किया गया।"
            } else {
                _statusMessage.value = "सत्र सेव नहीं हो सका।"
            }
        }
    }

    private fun ensureTickerRunning() {
        if (timerJob?.isActive == true) return
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                _timerState.update { state ->
                    when (state.mode) {
                        TimerMode.FOCUSING -> {
                            val nextFocus = state.focusSeconds + 1L
                            val intervalSec = state.breakIntervalMinutes * 60L
                            val triggerBreak = intervalSec > 0 && nextFocus > 0 && nextFocus % intervalSec == 0L
                            state.copy(
                                focusSeconds = nextFocus,
                                breakReminderTriggered = state.breakReminderTriggered || triggerBreak
                            )
                        }
                        TimerMode.ON_BREAK -> state.copy(breakSeconds = state.breakSeconds + 1L)
                        else -> state
                    }
                }
            }
        }
    }

    private suspend fun updateStudyStreakIfNeeded() {
        if (repository == null || currentUserId == null) return
        val today = todayDateKey()
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        if (profile.lastStudyDate == today) return

        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val yesterday = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
        val nextStreak = if (profile.lastStudyDate == yesterday) profile.streakDays + 1L else 1L

        repository.updateProfile(
            userId = currentUserId,
            streakDays = nextStreak,
            lastStudyDate = today
        )
    }

    // Notes Operations
    fun saveNote(note: StudyNote, onSaved: (String) -> Unit = {}) {
        if (repository == null || currentUserId == null) {
            val id = note.id.ifBlank { "guest_n_${System.currentTimeMillis()}" }
            val saved = note.copy(id = id, userId = "guest", dateKey = note.dateKey.ifBlank { todayDateKey() })
            _guestNotes.update { list ->
                val exists = list.any { it.id == id }
                if (exists) list.map { if (it.id == id) saved else it } else listOf(saved) + list
            }
            onSaved(id)
            return
        }
        viewModelScope.launch {
            val res = repository.saveNote(currentUserId, note)
            res.onSuccess { id ->
                onSaved(id)
            }.onFailure { err ->
                _statusMessage.value = "नोट सेव करने में समस्या: ${err.localizedMessage}"
            }
        }
    }

    fun deleteNote(noteId: String) {
        if (repository == null || currentUserId == null) {
            _guestNotes.update { it.filterNot { n -> n.id == noteId } }
            _statusMessage.value = "नोट हटा दिया गया।"
            return
        }
        viewModelScope.launch {
            val res = repository.deleteNote(currentUserId, noteId)
            if (res.isSuccess) {
                _statusMessage.value = "नोट हटा दिया गया।"
            } else {
                _statusMessage.value = "नोट नहीं हटाया जा सका।"
            }
        }
    }

    // Test Operations
    fun addAiGeneratedTest(test: MockTest) {
        _aiGeneratedTests.update { listOf(test) + it }
    }

    fun saveTestAttempt(attempt: TestAttempt) {
        if (repository == null || currentUserId == null) {
            val saved = attempt.copy(id = "guest_t_${System.currentTimeMillis()}", userId = "guest")
            _guestAttempts.update { listOf(saved) + it }
            return
        }
        viewModelScope.launch {
            val res = repository.saveTestAttempt(currentUserId, attempt)
            if (res.isSuccess) {
                updateStudyStreakIfNeeded()
            } else {
                _statusMessage.value = "टेस्ट परिणाम सेव करने में त्रुटि।"
            }
        }
    }

    // Calendar Operations & Automatic Missed-Task Backlog Rescheduling
    fun addCalendarTask(task: CalendarTask) {
        if (repository == null || currentUserId == null) {
            val saved = task.copy(id = "guest_c_${System.currentTimeMillis()}", userId = "guest")
            _guestTasks.update { listOf(saved) + it }
            _statusMessage.value = "कैलेंडर लक्ष्य जोड़ा गया!"
            return
        }
        viewModelScope.launch {
            val res = repository.addCalendarTask(currentUserId, task)
            if (res.isSuccess) {
                _statusMessage.value = "कैलेंडर लक्ष्य जोड़ा गया!"
            } else {
                _statusMessage.value = "कैलेंडर कार्य सेव नहीं हुआ।"
            }
        }
    }

    fun toggleCalendarTask(taskId: String, completed: Boolean) {
        if (repository == null || currentUserId == null) {
            _guestTasks.update { list -> list.map { if (it.id == taskId) it.copy(completed = completed) else it } }
            return
        }
        viewModelScope.launch {
            repository.toggleCalendarTaskCompleted(currentUserId, taskId, completed)
        }
    }

    fun deleteCalendarTask(taskId: String) {
        if (repository == null || currentUserId == null) {
            _guestTasks.update { it.filterNot { t -> t.id == taskId } }
            return
        }
        viewModelScope.launch {
            repository.deleteCalendarTask(currentUserId, taskId)
        }
    }

    fun rescheduleMissedTasksToToday() {
        val today = todayDateKey()
        val allTasks = (calendarTasksState.value as? UiState.Success)?.data.orEmpty()
        val missed = allTasks.filter { !it.completed && it.dateKey.isNotBlank() && it.dateKey < today }
        if (missed.isEmpty()) {
            _statusMessage.value = "कोई पिछला छूटा हुआ कार्य नहीं है। बहुत बढ़िया!"
            return
        }
        missed.forEach { oldTask ->
            deleteCalendarTask(oldTask.id)
            addCalendarTask(
                oldTask.copy(
                    id = "",
                    dateKey = today,
                    notes = if (oldTask.notes.contains("बैकलॉग")) oldTask.notes else "बैकलॉग से समायोजित: ${oldTask.notes}".trim()
                )
            )
        }
        _statusMessage.value = "${missed.size} छूटे हुए कार्य आज के लक्ष्य में समायोजित कर दिए गए!"
    }

    // Saved Lectures & Bookmarked Current Affairs
    fun saveOrUpdateLearningItem(item: SavedLearningItem) {
        if (repository == null || currentUserId == null) {
            _guestSavedItems.update { list ->
                val filtered = list.filterNot { it.refId == item.refId }
                listOf(item.copy(id = item.refId, userId = "guest")) + filtered
            }
            return
        }
        viewModelScope.launch {
            val res = repository.upsertSavedItem(currentUserId, item)
            if (res.isFailure) {
                _statusMessage.value = "बुकमार्क सेव नहीं हो सका।"
            }
        }
    }

    // Profile & Theme Settings
    fun updateThemeMode(mode: String) {
        viewModelScope.launch {
            preferencesRepository.setThemeMode(mode)
            if (repository != null && currentUserId != null) {
                repository.updateProfile(userId = currentUserId, darkThemeMode = mode)
            }
        }
    }

    fun updateProfileSettings(
        displayName: String? = null,
        examGoal: String? = null,
        dailyTargetHours: Long? = null,
        language: String? = null,
        notificationsEnabled: Boolean? = null,
        focusDndEnabled: Boolean? = null
    ) {
        viewModelScope.launch {
            notificationsEnabled?.let { preferencesRepository.setNotificationsEnabled(it) }
            if (repository == null || currentUserId == null) {
                _guestProfile.update { current ->
                    (current ?: UserProfile()).copy(
                        displayName = displayName ?: current?.displayName ?: "अतिथि विद्यार्थी",
                        examGoal = examGoal ?: current?.examGoal ?: "UGC NET/JRF भूगोल + UPSC",
                        dailyTargetHours = dailyTargetHours ?: current?.dailyTargetHours ?: 16L,
                        language = language ?: current?.language ?: "hi",
                        notificationsEnabled = notificationsEnabled ?: current?.notificationsEnabled ?: true,
                        focusDndEnabled = focusDndEnabled ?: current?.focusDndEnabled ?: false
                    )
                }
                _statusMessage.value = "अतिथि सेटिंग्स अपडेट हो गईं।"
                return@launch
            }
            val res = repository.updateProfile(
                userId = currentUserId,
                displayName = displayName,
                examGoal = examGoal,
                dailyTargetHours = dailyTargetHours,
                language = language,
                notificationsEnabled = notificationsEnabled,
                focusDndEnabled = focusDndEnabled
            )
            if (res.isSuccess) {
                _statusMessage.value = "प्रोफ़ाइल और सेटिंग्स अपडेट हो गईं।"
            } else {
                _statusMessage.value = "सेटिंग्स अपडेट करने में त्रुटि।"
            }
        }
    }

    fun todayDateKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private suspend fun <T> handleStreamError(
        error: Throwable,
        fallbackMsg: String,
        emitError: suspend (UiState<T>) -> Unit
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val root = firestoreError ?: error
        Log.w(TAG, fallbackMsg, root)
        emitError(UiState.Error(root.message ?: fallbackMsg))
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
