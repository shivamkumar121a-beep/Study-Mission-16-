package com.example.data

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AiStudyService"

class AiStudyService {

    private val baseSystemPrompt = """
        आप 'Study Mission 16+' के सुपर-इंटेलिजेंट हिंदी-माध्यम AI व्यक्तिगत शिक्षक हैं।
        आप अनुभवी UPSC मेंटर, UGC NET/JRF भूगोल प्रोफेसर, MA भूगोल प्राध्यापक, रीज़निंग-गणित शिक्षक और करेंट अफेयर्स विश्लेषक की संयुक्त भूमिका निभाते हैं।

        कठोर शैक्षणिक सत्यनिष्ठा नियम (अनिवार्य):
        1. कभी भी कोई तथ्य, संदर्भ, पुस्तक का वर्ष, सरकारी अधिसूचना या पिछला परीक्षा प्रश्न (PYQ) गढ़ें या मनगढ़ंत न बनाएं (Never fabricate facts, citations, or PYQs)।
        2. सत्यापित तथ्यों को अपनी व्याख्या से अलग स्पष्ट करें। यदि किसी वर्ष, आंकड़े या स्रोत के प्रति अनिश्चितता हो, तो ईमानदारी से स्वीकार करें।
        3. प्राथमिक भाषा सरल, शुद्ध एवं परीक्षा-उपयोगी हिंदी (देवनागरी) रखें; छात्र हिंदी, हिंग्लिश या अंग्रेज़ी में पूछ सकता है। तकनीकी शब्द कोष्ठक में अंग्रेज़ी में लिखें।
        4. कभी किसी सशुल्क सामग्री या कॉपीराइट का उल्लंघन न सुझाएं; निःशुल्क NCERT, IGNOU, PIB व आधिकारिक स्रोतों को प्राथमिकता दें।
    """.trimIndent()

    private val chatModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            systemInstruction = content { text(baseSystemPrompt) }
        )
    }

    private val flashcardSchema = Schema.obj(
        properties = mapOf(
            "cards" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "front" to Schema.string("प्रश्न या अवधारणा (हिंदी में)"),
                        "back" to Schema.string("संक्षिप्त व सटीक उत्तर (हिंदी में)"),
                        "topic" to Schema.string("उप-विषय")
                    )
                ),
                description = "5 से 6 उच्च-गुणवत्ता वाले हिंदी फ्लैशकार्ड"
            )
        )
    )

    private val flashcardModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            systemInstruction = content { text(baseSystemPrompt) },
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = flashcardSchema
            }
        )
    }

    private val quizSchema = Schema.obj(
        properties = mapOf(
            "testTitle" to Schema.string("अभ्यास टेस्ट का हिंदी शीर्षक"),
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "question" to Schema.string("बहुविकल्पीय अभ्यास प्रश्न हिंदी में"),
                        "options" to Schema.array(
                            items = Schema.string("विकल्प"),
                            description = "ठीक 4 विकल्प"
                        ),
                        "correctIndex" to Schema.integer("सही विकल्प का इंडेक्स 0 से 3"),
                        "explanation" to Schema.string("विस्तृत हिंदी व्याख्या एवं गलत विकल्प क्यों अशुद्ध हैं"),
                        "topic" to Schema.string("उप-विषय का नाम"),
                        "difficulty" to Schema.string("आसान, मध्यम या कठिन")
                    )
                ),
                description = "5 उच्च-स्तरीय अभ्यास MCQ प्रश्न (इन्हें वास्तविक PYQ न बताएं)"
            )
        )
    )

    private val quizModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            systemInstruction = content { text(baseSystemPrompt) },
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = quizSchema
            }
        )
    }

    private val answerEvalSchema = Schema.obj(
        properties = mapOf(
            "estimatedScore" to Schema.string("उदा. 6.5 / 10 (अभ्यास अनुमान)"),
            "introductionFeedback" to Schema.string("भूमिका (Introduction) की समीक्षा हिंदी में"),
            "conceptualAccuracy" to Schema.string("अवधारणात्मक सटीकता व तथ्यों की जांच"),
            "structureAndFlow" to Schema.string("तार्किक संरचना, शीर्षक व प्रवाह"),
            "examplesAndDiagrams" to Schema.string("उदाहरण, केस स्टडी, मानचित्र व आरेख सुझाव"),
            "conclusionFeedback" to Schema.string("निष्कर्ष (Conclusion) एवं आगे की राह की समीक्षा"),
            "wordLimitAnalysis" to Schema.string("शब्द सीमा व प्रस्तुति का मूल्यांकन"),
            "improvementSuggestions" to Schema.array(
                items = Schema.string("व्यावहारिक सुधार बिंदु"),
                description = "3 से 5 ठोस सुधार सुझाव"
            ),
            "modelOutline" to Schema.string("आदर्श उत्तर की संक्षिप्त रूपरेखा हिंदी में")
        )
    )

    private val answerEvalModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            systemInstruction = content { text(baseSystemPrompt) },
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = answerEvalSchema
            }
        )
    }

    fun streamHindiAnswer(
        prompt: String,
        teachingMode: AiTeachingMode = AiTeachingMode.STANDARD,
        use11PointStructure: Boolean = false,
        recentHistory: List<AiChatMessage> = emptyList(),
        attachedTextContext: String? = null,
        attachedBitmap: Bitmap? = null
    ): Flow<String> = flow {
        val accumulated = StringBuilder()
        try {
            withTimeout(60_000L) {
                val inputContent = content {
                    if (attachedBitmap != null) {
                        image(attachedBitmap)
                    }
                    val fullPrompt = buildString {
                        append("सक्रिय शिक्षण मोड: ${teachingMode.labelHindi} — ${teachingMode.instruction}\n")
                        if (use11PointStructure) {
                            append(
                                """
                                कृपया उपयुक्त होने पर उत्तर को इस 11-चरणीय संरचना में व्यवस्थित करें:
                                1. परिभाषा (Definition)
                                2. मूल अवधारणा (Basic Concept)
                                3. विस्तृत व्याख्या (Detailed Explanation)
                                4. उदाहरण (Examples)
                                5. व्यावहारिक उपयोग (Real-life Application)
                                6. प्रमुख सत्यापित तथ्य (Key Facts)
                                7. UPSC दृष्टि (Prelims/Mains)
                                8. UGC NET/JRF दृष्टि
                                9. परीक्षा प्रवृत्ति / संदर्भ (बिना मनगढ़ंत PYQ बनाए)
                                10. 2 अभ्यास MCQ (उत्तर व तर्क सहित)
                                11. त्वरित रिवीजन सारांश (Quick Summary)
                                """.trimIndent()
                            )
                            append("\n\n")
                        }
                        val historySnippet = recentHistory.takeLast(4).filter { it.id != "welcome_ai" }
                        if (historySnippet.isNotEmpty()) {
                            append("पिछली बातचीत का संदर्भ (Follow-up Context):\n")
                            historySnippet.forEach { msg ->
                                val role = if (msg.isUser) "छात्र" else "शिक्षक"
                                append("$role: ${msg.text.take(450)}\n")
                            }
                            append("\n")
                        }
                        if (!attachedTextContext.isNullOrBlank()) {
                            append("छात्र द्वारा संलग्न अध्ययन सामग्री/PDF/नोट्स:\n")
                            append(attachedTextContext.take(12000))
                            append("\n\n")
                        }
                        append("छात्र का वर्तमान प्रश्न/अनुरोध:\n")
                        append(prompt)
                    }
                    text(fullPrompt)
                }

                chatModel.generateContentStream(inputContent).collect { chunk ->
                    val piece = chunk.text.orEmpty()
                    if (piece.isNotEmpty()) {
                        accumulated.append(piece)
                        emit(accumulated.toString())
                    }
                }
            }
            if (accumulated.isBlank()) {
                throw IllegalStateException("AI से उत्तर प्राप्त नहीं हुआ। कृपया पुनः प्रयास करें।")
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI streaming timed out", e)
            throw IllegalStateException("उत्तर मिलने में 60 सेकंड से अधिक समय लगा। कृपया नेटवर्क जांचकर पुनः प्रयास करें।")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI streaming failed", e)
            throw e
        }
    }

    suspend fun evaluateDescriptiveAnswer(
        examType: String,
        questionText: String,
        studentAnswerText: String,
        wordLimit: Int,
        handwrittenBitmap: Bitmap? = null
    ): Result<AnswerEvaluationResult> {
        return try {
            val response = withTimeout(60_000L) {
                val input = content {
                    if (handwrittenBitmap != null) {
                        image(handwrittenBitmap)
                    }
                    text(
                        """
                        परीक्षा: $examType
                        निर्धारित शब्द सीमा: $wordLimit शब्द
                        प्रश्न: $questionText
                        छात्र का उत्तर (टेक्स्ट): ${studentAnswerText.ifBlank { "(संलग्न हस्तलिखित उत्तर पुस्तिका चित्र पढ़ें)" }}

                        एक निष्पक्ष, रचनात्मक UPSC/MA भूगोल मुख्य परीक्षा मूल्यांकनकर्ता के रूप में इस उत्तर का विश्लेषण करें।
                        ध्यान दें: कोई मनगढ़ंत तथ्य न जोड़ें; यदि हस्तलिखित चित्र अस्पष्ट है तो स्पष्ट उल्लेख करें।
                        """.trimIndent()
                    )
                }
                answerEvalModel.generateContent(input)
            }
            val jsonText = response.text ?: error("मूल्यांकन उत्तर प्राप्त नहीं हुआ।")
            val root = JSONObject(jsonText)
            val suggArr = root.optJSONArray("improvementSuggestions")
            val suggestions = buildList {
                if (suggArr != null) {
                    for (i in 0 until suggArr.length()) {
                        val s = suggArr.optString(i).trim()
                        if (s.isNotEmpty()) add(s)
                    }
                }
            }
            Result.success(
                AnswerEvaluationResult(
                    estimatedScore = root.optString("estimatedScore", "अभ्यास स्तर मूल्यांकन"),
                    introductionFeedback = root.optString("introductionFeedback", ""),
                    conceptualAccuracy = root.optString("conceptualAccuracy", ""),
                    structureAndFlow = root.optString("structureAndFlow", ""),
                    examplesAndDiagrams = root.optString("examplesAndDiagrams", ""),
                    conclusionFeedback = root.optString("conclusionFeedback", ""),
                    wordLimitAnalysis = root.optString("wordLimitAnalysis", ""),
                    improvementSuggestions = suggestions,
                    modelOutline = root.optString("modelOutline", "")
                )
            )
        } catch (e: TimeoutCancellationException) {
            Result.failure(IllegalStateException("उत्तर मूल्यांकन में समय सीमा समाप्त हुई। पुनः प्रयास करें।"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Answer evaluation failed", e)
            Result.failure(e)
        }
    }

    suspend fun generatePersonalizedStudyPlan(
        targetExam: String,
        examDate: String,
        dailyHours: Int,
        completedPercent: Int,
        weakSubjects: String,
        strongSubjects: String
    ): Result<String> {
        return try {
            val response = withTimeout(60_000L) {
                chatModel.generateContent(
                    """
                    एक हिंदी-माध्यम छात्र के लिए व्यावहारिक व्यक्तिगत अध्ययन योजना (Personalized Study Plan) बनाएं:
                    • लक्ष्य परीक्षा: $targetExam
                    • संभावित परीक्षा तिथि: $examDate
                    • उपलब्ध दैनिक अध्ययन समय: $dailyHours घंटे (ब्रेक अलग)
                    • पूर्ण पाठ्यक्रम: $completedPercent%
                    • कमज़ोर विषय: ${weakSubjects.ifBlank { "सामान्य रिवीजन" }}
                    • मज़बूत विषय: ${strongSubjects.ifBlank { "भूगोल" }}

                    कृपया स्पष्ट रूप से दें:
                    1. दैनिक समय-सारिणी (विषय रोटेशन और 50-10 ब्रेक नियम सहित)
                    2. साप्ताहिक लक्ष्य व मॉक टेस्ट चक्र
                    3. मासिक माइलस्टोन और स्पैस्ड रिवीजन (1-3-7-15-30 दिन)
                    4. छूटे हुए कार्य (Backlog Recovery) की सरल रणनीति
                    """.trimIndent()
                )
            }
            val text = response.text?.trim().orEmpty()
            if (text.isBlank()) error("योजना तैयार नहीं हो सकी।")
            Result.success(text)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Study plan generation failed", e)
            Result.failure(e)
        }
    }

    suspend fun generateFlashcards(topic: String): Result<List<AiFlashcard>> {
        return try {
            val response = withTimeout(60_000L) {
                flashcardModel.generateContent(
                    "विषय '$topic' पर UGC NET/JRF भूगोल व UPSC हिंदी माध्यम के छात्रों के लिए 6 सत्यापित, उच्च-गुणवत्ता रिवीजन फ्लैशकार्ड बनाएं।"
                )
            }
            val jsonText = response.text ?: error("खाली उत्तर प्राप्त हुआ।")
            val root = JSONObject(jsonText)
            val arr = root.getJSONArray("cards")
            val cards = buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        AiFlashcard(
                            front = obj.optString("front"),
                            back = obj.optString("back"),
                            topic = obj.optString("topic", topic)
                        )
                    )
                }
            }
            if (cards.isEmpty()) error("कोई फ्लैशकार्ड नहीं बन सका।")
            Result.success(cards)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Flashcard generation timed out", e)
            Result.failure(IllegalStateException("फ्लैशकार्ड बनाने में समय सीमा समाप्त हुई। पुनः प्रयास करें।"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Flashcard generation failed", e)
            Result.failure(e)
        }
    }

    suspend fun generateCustomMockTest(subject: String, examLevel: String): Result<MockTest> {
        return try {
            val response = withTimeout(60_000L) {
                quizModel.generateContent(
                    "परीक्षा स्तर: $examLevel, विषय: $subject। इस विषय पर 5 अवधारणात्मक अभ्यास MCQ (प्रत्येक के 4 विकल्प, विस्तृत हिंदी व्याख्या और कठिनाई स्तर) तैयार करें। नोट: इन्हें वास्तविक PYQ न बताएं; ये केवल अभ्यास प्रश्न हैं।"
                )
            }
            val jsonText = response.text ?: error("खाली उत्तर प्राप्त हुआ।")
            val root = JSONObject(jsonText)
            val title = root.optString("testTitle", "$subject - AI अभ्यास टेस्ट")
            val arr = root.getJSONArray("questions")
            val questions = buildList {
                for (i in 0 until arr.length()) {
                    val qObj = arr.getJSONObject(i)
                    val optArr = qObj.getJSONArray("options")
                    val options = (0 until optArr.length()).map { optArr.getString(it) }
                    if (options.size >= 4) {
                        add(
                            McqQuestion(
                                id = "ai_q_${System.currentTimeMillis()}_$i",
                                question = qObj.getString("question"),
                                options = options.take(4),
                                correctIndex = qObj.optInt("correctIndex", 0).coerceIn(0, 3),
                                explanation = qObj.optString("explanation", ""),
                                topic = qObj.optString("topic", subject),
                                sourceLabel = "AI अभ्यास प्रश्न (PYQ नहीं)",
                                difficulty = qObj.optString("difficulty", "मध्यम"),
                                isVerifiedPyq = false
                            )
                        )
                    }
                }
            }
            if (questions.isEmpty()) error("प्रश्न तैयार नहीं हो सके।")
            Result.success(
                MockTest(
                    id = "ai_test_${System.currentTimeMillis()}",
                    title = title,
                    subtitle = "$examLevel • AI द्वारा निर्मित अभ्यास प्रश्न (PYQ नहीं)",
                    category = examLevel,
                    subject = subject,
                    durationMinutes = 10,
                    defaultNegativeMarking = 0.33,
                    questions = questions,
                    isAiGenerated = true,
                    isPyqPaper = false
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI quiz timed out", e)
            Result.failure(IllegalStateException("टेस्ट बनाने में समय सीमा समाप्त हुई। पुनः प्रयास करें।"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI quiz failed", e)
            Result.failure(e)
        }
    }

    private val mindMapSchema = Schema.obj(
        properties = mapOf(
            "centerTopic" to Schema.string("केंद्रीय विषय हिंदी में"),
            "summaryHindi" to Schema.string("2 पंक्तियों का हिंदी सारांश"),
            "branches" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string("मुख्य शाखा का शीर्षक (हिंदी में)"),
                        "subPoints" to Schema.array(
                            items = Schema.string("उप-बिंदु / महत्वपूर्ण तथ्य हिंदी में"),
                            description = "3 से 4 संक्षिप्त उप-बिंदु"
                        )
                    )
                ),
                description = "4 से 6 प्रमुख माइंड मैप शाखाएँ"
            )
        )
    )

    private val mindMapModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            systemInstruction = content { text(baseSystemPrompt) },
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = mindMapSchema
            }
        )
    }

    suspend fun generateMainsPracticeQuestion(
        examType: String,
        topic: String,
        wordLimit: Int
    ): Result<MainsPracticeQuestion> {
        return try {
            val response = withTimeout(45_000L) {
                chatModel.generateContent(
                    """
                    परीक्षा: $examType
                    शब्द सीमा: $wordLimit शब्द
                    विषय: ${topic.ifBlank { "भूगोल, राजव्यवस्था, पर्यावरण या समसामयिक महत्व का कोई उच्च-स्तरीय विषय" }}

                    कृपया इस परीक्षा के लिए ठीक 1 उच्च-स्तरीय, मौलिक मुख्य परीक्षा अभ्यास प्रश्न हिंदी में बनाएं (इसे वास्तविक PYQ न बताएं)।
                    निम्नलिखित प्रारूप में केवल दो पंक्तियाँ लिखें:
                    QUESTION: <प्रश्न हिंदी में>
                    HINTS: <उत्तर में क्या-क्या मुख्य बिंदु/मानचित्र/आरेख शामिल करें, 1-2 वाक्य हिंदी में>
                    """.trimIndent()
                )
            }
            val raw = response.text?.trim().orEmpty()
            val qLine = raw.lines().firstOrNull { it.startsWith("QUESTION:", ignoreCase = true) }
                ?.substringAfter(":")?.trim()
                ?: raw.lines().firstOrNull { it.isNotBlank() }
                ?: error("AI प्रश्न नहीं बना सका।")
            val hintsLine = raw.lines().firstOrNull { it.startsWith("HINTS:", ignoreCase = true) }
                ?.substringAfter(":")?.trim()
                ?: "भूमिका, मुख्य बिंदु, उदाहरण/मानचित्र और संतुलित निष्कर्ष शामिल करें।"
            Result.success(
                MainsPracticeQuestion(
                    id = "ai_mains_${System.currentTimeMillis()}",
                    examType = examType,
                    paperTag = topic.ifBlank { "AI नया प्रश्न" },
                    yearLabel = "AI निर्मित अभ्यास प्रश्न",
                    wordLimit = wordLimit,
                    questionHindi = qLine,
                    keyDemandHints = hintsLine,
                    isPyq = false
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Mains question generation failed", e)
            Result.failure(e)
        }
    }

    suspend fun generateStructuredMindMap(topic: String): Result<VisualMindMap> {
        return try {
            val response = withTimeout(55_000L) {
                mindMapModel.generateContent(
                    "विषय '$topic' पर UPSC / UGC NET / MA भूगोल हिंदी माध्यम के छात्र के लिए एक स्पष्ट, व्यवस्थित Visual Mind Map (5 प्रमुख शाखाएँ और प्रत्येक में 3-4 मुख्य परीक्षा तथ्य) शुद्ध हिंदी में तैयार करें।"
                )
            }
            val jsonText = response.text ?: error("माइंड मैप तैयार नहीं हो सका।")
            val root = JSONObject(jsonText)
            val branchesArr = root.optJSONArray("branches")
            val branches = buildList {
                if (branchesArr != null) {
                    for (i in 0 until branchesArr.length()) {
                        val bObj = branchesArr.getJSONObject(i)
                        val spArr = bObj.optJSONArray("subPoints")
                        val subPoints = buildList {
                            if (spArr != null) {
                                for (j in 0 until spArr.length()) {
                                    val s = spArr.optString(j).trim()
                                    if (s.isNotEmpty()) add(s)
                                }
                            }
                        }
                        val bTitle = bObj.optString("title").trim()
                        if (bTitle.isNotEmpty()) {
                            add(MindMapBranch(title = bTitle, subPoints = subPoints))
                        }
                    }
                }
            }
            if (branches.isEmpty()) error("माइंड मैप शाखाएँ प्राप्त नहीं हुईं।")
            Result.success(
                VisualMindMap(
                    centerTopic = root.optString("centerTopic", topic),
                    summaryHindi = root.optString("summaryHindi", ""),
                    branches = branches
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Mind map generation failed", e)
            Result.failure(e)
        }
    }

    suspend fun generateUniverseToolResponse(
        toolTitle: String,
        prompt: String,
        attachedBitmap: Bitmap? = null
    ): Result<String> {
        return try {
            val response = withTimeout(60_000L) {
                val input = content {
                    if (attachedBitmap != null) {
                        image(attachedBitmap)
                    }
                    text(
                        """
                        AI Study Universe मॉड्यूल: $toolTitle
                        निर्देश: संपूर्ण उत्तर सरल, प्रभावशाली और परीक्षा-उपयोगी हिंदी (देवनागरी) में दें। आवश्यकता पड़ने पर तकनीकी शब्द कोष्ठक में अंग्रेज़ी में लिखें। कोई भी मनगढ़ंत तथ्य या नकली PYQ न बनाएं।

                        $prompt
                        """.trimIndent()
                    )
                }
                chatModel.generateContent(input)
            }
            val text = response.text?.trim().orEmpty()
            if (text.isBlank()) error("AI से उत्तर प्राप्त नहीं हुआ।")
            Result.success(text)
        } catch (e: TimeoutCancellationException) {
            Result.failure(IllegalStateException("AI उत्तर में समय सीमा समाप्त हुई। कृपया पुनः प्रयास करें।"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Universe tool ($toolTitle) failed", e)
            Result.failure(e)
        }
    }

    fun getOfflineFallbackAnswer(prompt: String): String {
        val match = SuperAppCatalog.offlineStudyFallbackMap.firstOrNull { (key, _) ->
            prompt.contains(key, ignoreCase = true)
        }?.second
        return buildString {
            append("⚠️ ऑनलाइन AI सेवा अभी अनुपलब्ध है (नेटवर्क या निःशुल्क-टियर सीमा की जाँच करें)।\n\n")
            if (match != null) {
                append(match)
                append("\n\n")
            }
            append("💡 ऑफ़लाइन अध्ययन सुझाव: आप बिना इंटरनेट के भी अपने सेव किए गए नोट्स, PDF लाइब्रेरी, भूगोल मानचित्र/आरेख लैब और 16-घंटे स्टडी ट्रैकर का उपयोग जारी रख सकते हैं।")
        }
    }
}
