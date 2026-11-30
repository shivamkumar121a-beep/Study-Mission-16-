package com.example.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiChatMessage
import com.example.data.AiFlashcard
import com.example.data.AiStudyService
import com.example.data.AiTeachingMode
import com.example.data.AnswerEvaluationResult
import com.example.data.DebateMessage
import com.example.data.EvaluatedAnswerRecord
import com.example.data.MainsPracticeQuestion
import com.example.data.MockTest
import com.example.data.VisualMindMap
import com.example.data.YouTubeFeedService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "AiAssistantVM"

data class AiAssistantUiState(
    val messages: List<AiChatMessage> = listOf(
        AiChatMessage(
            id = "welcome_ai",
            isUser = false,
            text = "नमस्ते! मैं आपका Study Mission 16+ सुपर हिंदी AI व्यक्तिगत शिक्षक हूँ।\n\nआप ऊपर से अपना शिक्षण मोड चुन सकते हैं (UPSC विशेषज्ञ, NET/JRF प्रोफेसर, शुरुआती, उन्नत, तर्कशक्ति या 'विशेषज्ञ की तरह सोचें') और हिंदी वॉइस से भी प्रश्न पूछ सकते हैं!\n\n• 11-चरणीय संरचित व्याख्या • PDF/चित्र प्रश्नोत्तर • मुख्य परीक्षा उत्तर मूल्यांकन • माइंड मैप व मौखिक अभ्यास"
        )
    ),
    val selectedMode: AiTeachingMode = AiTeachingMode.STANDARD,
    val use11PointStructure: Boolean = false,
    val slowSpeechMode: Boolean = false,
    val isStreaming: Boolean = false,
    val streamingText: String = "",
    val errorMessage: String? = null,
    val attachedTextContext: String? = null,
    val attachedBitmap: Bitmap? = null,
    val attachmentLabel: String? = null,
    val flashcards: List<AiFlashcard> = emptyList(),
    val isGeneratingFlashcards: Boolean = false,
    val isGeneratingQuiz: Boolean = false,
    val isEvaluatingAnswer: Boolean = false,
    val answerEvalResult: AnswerEvaluationResult? = null,
    val answerEvalError: String? = null,
    val evaluatedAnswersHistory: List<EvaluatedAnswerRecord> = emptyList(),
    val isGeneratingMainsQuestion: Boolean = false,
    val generatedMainsQuestions: List<MainsPracticeQuestion> = emptyList(),
    val isGeneratingPlan: Boolean = false,
    val generatedStudyPlan: String? = null,
    val studyPlanError: String? = null,
    val isGeneratingMindMap: Boolean = false,
    val visualMindMap: VisualMindMap? = null,
    val mindMapError: String? = null,
    val debateTopic: String = "",
    val debateStance: String = "पक्ष में (For)",
    val debateMessages: List<DebateMessage> = emptyList(),
    val isDebating: Boolean = false,
    val universeToolLoading: Boolean = false,
    val universeToolTitle: String = "",
    val universeToolOutput: String? = null,
    val universeToolError: String? = null
)

class AiAssistantViewModel(
    private val aiStudyService: AiStudyService = AiStudyService()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AiAssistantUiState())
    val uiState: StateFlow<AiAssistantUiState> = _uiState.asStateFlow()

    private var streamJob: Job? = null

    fun selectTeachingMode(mode: AiTeachingMode) {
        _uiState.update { it.copy(selectedMode = mode) }
    }

    fun toggle11PointStructure(enabled: Boolean) {
        _uiState.update { it.copy(use11PointStructure = enabled) }
    }

    fun toggleSlowSpeechMode(enabled: Boolean) {
        _uiState.update { it.copy(slowSpeechMode = enabled) }
    }

    fun attachStudyContext(label: String, textContext: String?, bitmap: Bitmap? = null) {
        _uiState.update {
            it.copy(
                attachmentLabel = label,
                attachedTextContext = textContext,
                attachedBitmap = bitmap,
                errorMessage = null
            )
        }
    }

    fun clearAttachment() {
        _uiState.update {
            it.copy(
                attachmentLabel = null,
                attachedTextContext = null,
                attachedBitmap = null
            )
        }
    }

    fun askHindiAssistant(prompt: String, overrideMode: AiTeachingMode? = null) {
        val cleanPrompt = prompt.trim()
        if (cleanPrompt.isBlank() || _uiState.value.isStreaming) return

        val stateSnapshot = _uiState.value
        val activeMode = overrideMode ?: stateSnapshot.selectedMode
        val currentAttachmentLabel = stateSnapshot.attachmentLabel
        val currentTextCtx = stateSnapshot.attachedTextContext
        val currentBitmap = stateSnapshot.attachedBitmap

        val userMsg = AiChatMessage(
            id = "u_${System.currentTimeMillis()}",
            isUser = true,
            text = cleanPrompt,
            attachmentLabel = currentAttachmentLabel,
            modeLabel = activeMode.labelHindi
        )

        _uiState.update {
            it.copy(
                selectedMode = activeMode,
                messages = it.messages + userMsg,
                isStreaming = true,
                streamingText = "",
                errorMessage = null
            )
        }

        streamJob?.cancel()
        streamJob = viewModelScope.launch {
            var latestText = ""
            try {
                aiStudyService.streamHindiAnswer(
                    prompt = cleanPrompt,
                    teachingMode = activeMode,
                    use11PointStructure = stateSnapshot.use11PointStructure,
                    recentHistory = stateSnapshot.messages,
                    attachedTextContext = currentTextCtx,
                    attachedBitmap = currentBitmap
                ).collect { accumulated ->
                    latestText = accumulated
                    _uiState.update { it.copy(streamingText = accumulated) }
                }
                val aiMsg = AiChatMessage(
                    id = "a_${System.currentTimeMillis()}",
                    isUser = false,
                    text = latestText,
                    modeLabel = activeMode.labelHindi
                )
                _uiState.update {
                    it.copy(
                        messages = it.messages + aiMsg,
                        isStreaming = false,
                        streamingText = "",
                        attachmentLabel = null,
                        attachedTextContext = null,
                        attachedBitmap = null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI request error", e)
                val fallback = aiStudyService.getOfflineFallbackAnswer(cleanPrompt)
                val fallbackMsg = AiChatMessage(
                    id = "fb_${System.currentTimeMillis()}",
                    isUser = false,
                    text = fallback,
                    modeLabel = "ऑफ़लाइन फ़ॉलबैक"
                )
                _uiState.update {
                    it.copy(
                        messages = it.messages + fallbackMsg,
                        isStreaming = false,
                        streamingText = "",
                        errorMessage = e.localizedMessage
                            ?: "ऑनलाइन AI अभी उपलब्ध नहीं है — नीचे ऑफ़लाइन अध्ययन संदर्भ दिखाया गया है।"
                    )
                }
            }
        }
    }

    fun evaluateAnswerWriting(
        examType: String,
        questionText: String,
        studentAnswerText: String,
        wordLimit: Int,
        handwrittenBitmap: Bitmap? = null
    ) {
        if (_uiState.value.isEvaluatingAnswer) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isEvaluatingAnswer = true,
                    answerEvalResult = null,
                    answerEvalError = null
                )
            }
            val result = aiStudyService.evaluateDescriptiveAnswer(
                examType = examType,
                questionText = questionText,
                studentAnswerText = studentAnswerText,
                wordLimit = wordLimit,
                handwrittenBitmap = handwrittenBitmap
            )
            result.onSuccess { eval ->
                val count = studentAnswerText.trim().split(Regex("\\s+")).count { it.isNotBlank() }
                val record = EvaluatedAnswerRecord(
                    id = "eval_${System.currentTimeMillis()}",
                    examType = examType,
                    question = questionText,
                    studentAnswer = studentAnswerText.ifBlank { "[हस्तलिखित कॉपी फ़ोटो]" },
                    wordLimit = wordLimit,
                    wordCount = count,
                    timestampLabel = YouTubeFeedService.formatCurrentIstDateTime(),
                    evaluation = eval
                )
                _uiState.update {
                    it.copy(
                        isEvaluatingAnswer = false,
                        answerEvalResult = eval,
                        evaluatedAnswersHistory = listOf(record) + it.evaluatedAnswersHistory
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isEvaluatingAnswer = false,
                        answerEvalError = err.localizedMessage
                            ?: "उत्तर मूल्यांकन अभी उपलब्ध नहीं है। इंटरनेट जांचकर पुनः प्रयास करें।"
                    )
                }
            }
        }
    }

    fun generateAiMainsQuestion(
        examType: String,
        topic: String,
        wordLimit: Int,
        onGenerated: (MainsPracticeQuestion) -> Unit,
        onError: (String) -> Unit
    ) {
        if (_uiState.value.isGeneratingMainsQuestion) return
        viewModelScope.launch {
            _uiState.update { it.copy(isGeneratingMainsQuestion = true, answerEvalError = null) }
            val result = aiStudyService.generateMainsPracticeQuestion(examType, topic, wordLimit)
            _uiState.update { it.copy(isGeneratingMainsQuestion = false) }
            result.onSuccess { q ->
                _uiState.update {
                    it.copy(generatedMainsQuestions = listOf(q) + it.generatedMainsQuestions)
                }
                onGenerated(q)
            }.onFailure { err ->
                val msg = err.localizedMessage ?: "नया प्रश्न तैयार करने में त्रुटि।"
                _uiState.update { it.copy(answerEvalError = msg) }
                onError(msg)
            }
        }
    }

    fun generateVisualMindMap(topic: String) {
        val clean = topic.trim()
        if (clean.isBlank() || _uiState.value.isGeneratingMindMap) return
        viewModelScope.launch {
            _uiState.update { it.copy(isGeneratingMindMap = true, mindMapError = null) }
            val res = aiStudyService.generateStructuredMindMap(clean)
            res.onSuccess { map ->
                _uiState.update { it.copy(isGeneratingMindMap = false, visualMindMap = map) }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isGeneratingMindMap = false,
                        mindMapError = err.localizedMessage ?: "माइंड मैप बनाने में त्रुटि।"
                    )
                }
            }
        }
    }

    fun startOrResetDebate(topic: String, stance: String) {
        _uiState.update {
            it.copy(
                debateTopic = topic,
                debateStance = stance,
                debateMessages = listOf(
                    DebateMessage(
                        id = "deb_init_${System.currentTimeMillis()}",
                        speaker = "AI डिबेट मॉडरेटर",
                        isUser = false,
                        text = "विषय: \"$topic\"\nआपका पक्ष: $stance\n\nअपना पहला तर्क हिंदी में प्रस्तुत करें। मैं प्रतिपक्ष से तार्किक प्रश्न पूछूँगा और हर चरण में आपके तर्क की मज़बूती का स्कोर (10 में से) व UPSC इंटरव्यू सुधार सुझाव दूँगा।",
                        timestampLabel = YouTubeFeedService.formatCurrentIstDateTime()
                    )
                )
            )
        }
    }

    fun submitDebateArgument(argumentText: String) {
        val clean = argumentText.trim()
        if (clean.isBlank() || _uiState.value.isDebating) return
        val snapshot = _uiState.value
        val userTurn = DebateMessage(
            id = "deb_u_${System.currentTimeMillis()}",
            speaker = "आप (${snapshot.debateStance})",
            isUser = true,
            text = clean,
            timestampLabel = YouTubeFeedService.formatCurrentIstDateTime()
        )
        _uiState.update {
            it.copy(
                debateMessages = it.debateMessages + userTurn,
                isDebating = true
            )
        }
        viewModelScope.launch {
            val prompt = buildString {
                append("UPSC/इंटरव्यू हिंदी डिबेट रूम।\n")
                append("विषय: ${snapshot.debateTopic}\n")
                append("छात्र का पक्ष: ${snapshot.debateStance}\n")
                append("छात्र का ताज़ा तर्क: $clean\n\n")
                append("कृपया हिंदी में 3 भागों में उत्तर दें:\n")
                append("1. प्रतिपक्ष का तीखा किंतु शालीन प्रति-तर्क (Counter-argument)\n")
                append("2. छात्र के तर्क का मूल्यांकन स्कोर (उदा. 7.5/10) और सुधार टिप\n")
                append("3. छात्र के लिए अगला क्रॉस-क्वेश्चन")
            }
            val res = aiStudyService.generateUniverseToolResponse("AI Debate Room", prompt)
            val replyText = res.getOrElse {
                "नेटवर्क त्रुटि के कारण AI प्रति-तर्क लोड नहीं हो सका: ${it.localizedMessage ?: "पुनः प्रयास करें।"}"
            }
            val aiTurn = DebateMessage(
                id = "deb_ai_${System.currentTimeMillis()}",
                speaker = "AI प्रतिपक्षी व निर्णायक",
                isUser = false,
                text = replyText,
                timestampLabel = YouTubeFeedService.formatCurrentIstDateTime()
            )
            _uiState.update {
                it.copy(
                    debateMessages = it.debateMessages + aiTurn,
                    isDebating = false
                )
            }
        }
    }

    fun runUniverseAiTool(toolTitle: String, prompt: String, attachedBitmap: Bitmap? = null) {
        if (_uiState.value.universeToolLoading) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    universeToolLoading = true,
                    universeToolTitle = toolTitle,
                    universeToolOutput = null,
                    universeToolError = null
                )
            }
            val res = aiStudyService.generateUniverseToolResponse(toolTitle, prompt, attachedBitmap)
            res.onSuccess { text ->
                _uiState.update {
                    it.copy(
                        universeToolLoading = false,
                        universeToolOutput = text
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        universeToolLoading = false,
                        universeToolError = err.localizedMessage ?: "AI विश्लेषण में त्रुटि।"
                    )
                }
            }
        }
    }

    fun clearUniverseToolOutput() {
        _uiState.update {
            it.copy(
                universeToolOutput = null,
                universeToolError = null,
                universeToolTitle = ""
            )
        }
    }

    fun generateStudyPlan(
        targetExam: String,
        examDate: String,
        dailyHours: Int,
        completedPercent: Int,
        weakSubjects: String,
        strongSubjects: String
    ) {
        if (_uiState.value.isGeneratingPlan) return
        viewModelScope.launch {
            _uiState.update { it.copy(isGeneratingPlan = true, studyPlanError = null) }
            val result = aiStudyService.generatePersonalizedStudyPlan(
                targetExam = targetExam,
                examDate = examDate,
                dailyHours = dailyHours,
                completedPercent = completedPercent,
                weakSubjects = weakSubjects,
                strongSubjects = strongSubjects
            )
            result.onSuccess { plan ->
                _uiState.update { it.copy(isGeneratingPlan = false, generatedStudyPlan = plan) }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isGeneratingPlan = false,
                        studyPlanError = err.localizedMessage ?: "अध्ययन योजना तैयार करने में त्रुटि।"
                    )
                }
            }
        }
    }

    fun generateFlashcards(topic: String) {
        val cleanTopic = topic.trim()
        if (cleanTopic.isBlank() || _uiState.value.isGeneratingFlashcards) return

        viewModelScope.launch {
            _uiState.update { it.copy(isGeneratingFlashcards = true, errorMessage = null) }
            val result = aiStudyService.generateFlashcards(cleanTopic)
            result.onSuccess { cards ->
                _uiState.update {
                    it.copy(
                        flashcards = cards,
                        isGeneratingFlashcards = false
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isGeneratingFlashcards = false,
                        errorMessage = err.localizedMessage ?: "फ्लैशकार्ड बनाने में त्रुटि।"
                    )
                }
            }
        }
    }

    fun generateCustomQuiz(
        subject: String,
        examLevel: String,
        onTestReady: (MockTest) -> Unit,
        onError: (String) -> Unit
    ) {
        if (_uiState.value.isGeneratingQuiz) return
        viewModelScope.launch {
            _uiState.update { it.copy(isGeneratingQuiz = true, errorMessage = null) }
            val result = aiStudyService.generateCustomMockTest(subject, examLevel)
            _uiState.update { it.copy(isGeneratingQuiz = false) }
            result.onSuccess { test ->
                onTestReady(test)
            }.onFailure { err ->
                val msg = err.localizedMessage ?: "AI टेस्ट तैयार करने में त्रुटि।"
                _uiState.update { it.copy(errorMessage = msg) }
                onError(msg)
            }
        }
    }
}
