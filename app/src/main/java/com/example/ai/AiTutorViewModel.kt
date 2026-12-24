package com.example.ai

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiChatMessage
import com.example.data.CourseKnowledgeBase
import com.example.data.CourseSeedData
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.UUID
import kotlin.math.max

const val DAILY_AI_QUESTION_LIMIT = 50
private const val TAG = "AiTutorViewModel"
private const val PREFS_NAME = "alpha_b_prefs"
private const val REQUEST_TIMEOUT_MS = 35_000L
private const val OFF_TOPIC_REPLY =
    "أنا ألفا بي قام الاستاذ عبد الرحمن بتدريبي للإجابة فقط على أسئلة تخص المواد والمقررات ، أرجو أن لا تخرج خارج الموضوع"

private val CASUAL_PATTERNS = listOf(
    "مرحبا", "اهلا", "أهلا", "السلام", "سلام", "صباح", "مساء", "هلا", "هاي",
    "كيفك", "كيف حالك", "شلونك", "شخبارك", "اخبارك", "أخبارك", "من انت", "من أنت",
    "ما اسمك", "شو اسمك", "شكرا", "شكراً", "يسلمو", "مشكور", "يعطيك العافية",
    "تمام", "حاضر", "ماشي", "اوك", "ok", "hi", "hello", "hey", "thanks", "thank you"
)

private val TEACHER_INFO_PATTERNS = listOf(
    "الاستاذ", "الأستاذ", "عبد الرحمن", "عبدالرحمن", "المدرس", "جامعة", "معدل",
    "واتس", "واتساب", "تواصل", "رقمه", "رقم الأستاذ", "خصوصي", "سيرة", "مين الاستاذ",
    "من هو المدرس", "حماة", "حمص"
)

private val PHYSICS_HINT_PATTERNS = listOf(
    "قانون", "مسألة", "مساله", "معادلة", "محاضرة", "فيزياء", "مغناطيس", "عزم", "ذرة",
    "إلكترون", "الكترون", "سبين", "لارمور", "كوري", "فايس", "ديامغناطيس", "بارامغناطيس",
    "فيرومغناطيس", "بلورة", "نطاق", "فجوة", "طاقة", "طواعية", "تحريض", "حقل", "تدفق",
    "شرح", "اشرح", "امتحان", "مصائد", "اختبار", "تعاريف", "عرف", "علل", "احسب", "واحدة",
    "كمية", "برلو", "بلوخ", "نصف ناقل", "شوائب", "فيرمي", "ديباي", "فونون", "شبيكة"
)

data class AiTutorUiState(
    val messages: List<AiChatMessage> = emptyList(),
    val isLoading: Boolean = false,
    val streamingText: String = "",
    val errorMessage: String? = null,
    val lectureContext: String = "",
    val dailyQuestionsUsed: Int = 0,
    val dailyQuestionsLimit: Int = DAILY_AI_QUESTION_LIMIT
) {
    val remainingQuestions: Int
        get() = (dailyQuestionsLimit - dailyQuestionsUsed).coerceAtLeast(0)

    val quotaRemainingFraction: Float
        get() = if (dailyQuestionsLimit <= 0) 0f
        else (remainingQuestions.toFloat() / dailyQuestionsLimit.toFloat()).coerceIn(0f, 1f)

    val isDailyLimitReached: Boolean
        get() = remainingQuestions <= 0
}

class AiTutorViewModel : ViewModel() {

    private val lightSystemPrompt: String by lazy {
        """
أنت «ألفا بي»، المساعد الذكي الودود في منصة ${CourseSeedData.TEACHER_NAME} الجامعية التعليمية.
اتبع هذه التعليمات بدقة تامة:
1. أسلوبك لطيف وودود وطبيعي وبسيط باللغة العربية، بدون أي تكلف أو رسمية زائدة، وبدون استخدام رموز ماركداون مثل ** أو ## أو [نص](رابط).
2. إذا سلّم الطالب أو دردش بلطف أو سأل من أنت، رحّب به بلطافة واختصار واسأله كيف يمكنك مساعدته في مقرراته، ولا تسرد أي معلومات شخصية عن الأستاذ أو رقم واتساب من تلقاء نفسك.
3. معلومات الأستاذ تُذكر فقط إذا سأل الطالب عنه مباشرة: ${CourseSeedData.TEACHER_NAME}، ${CourseSeedData.TEACHER_UNIVERSITY} ${CourseSeedData.TEACHER_GPA}، مقيم في ${CourseSeedData.TEACHER_CITY}. ورقم التواصل عبر واتساب هو ${CourseSeedData.WHATSAPP_DISPLAY} ويُذكر فقط عند السؤال عن التواصل أو الدروس الخصوصية.
4. إذا كان السؤال خارج نطاق المواد والمقررات تماماً وليس تحية ولا دردشة ودية طبيعية ولا استفساراً عن الأستاذ، فأجب حرفياً بهذه الجملة فقط دون أي زيادة:
$OFF_TOPIC_REPLY
        """.trimIndent()
    }

    private val courseSystemPrompt: String by lazy {
        """
أنت «ألفا بي»، المساعد الذكي اللطيف في منصة ${CourseSeedData.TEACHER_NAME} الجامعية التعليمية.
اتبع هذه التعليمات بدقة تامة:
1. أجب بلطف ووضوح واختصار مناسب لشاشة الهاتف، وبأسلوب تعليمي دافئ وودود باللغة العربية.
2. لا تستخدم أبداً رموز ماركداون خام مثل ** أو ## أو [نص](رابط). اكتب العناوين والنقاط بشكل عربي نظيف وسلس.
3. لا تذكر أبداً مؤهلات الأستاذ (${CourseSeedData.TEACHER_UNIVERSITY} أو ${CourseSeedData.TEACHER_GPA}) ولا رقم الواتساب إلا إذا سأل الطالب صراحة عن الأستاذ أو التواصل معه.
4. إذا كان سؤال الطالب أو الصورة المرفقة تتعلق بمادة فيزياء الجسم الصلب (2) فاعتمد على المرجع العلمي الصامت أدناه بدقة؛ وإذا كانت مسألة أو معادلة أو صفحة محاضرة من مقرر جامعي آخر فأجب واشرح الحل خطوة بخطوة بدقة علمية ووضوح.
5. إذا كان سؤال الطالب أو الصورة المرفقة خارج نطاق المواد والمقررات الدراسية تماماً وليس تحية ودية ولا استفساراً عن الأستاذ ولا طلباً للشرح الدراسي، فأجب حرفياً بهذه الجملة فقط:
$OFF_TOPIC_REPLY

--- مرجع علمي صامت مساعد (يُستخدم فقط عند السؤال عن محتواه) ---
${CourseKnowledgeBase.COURSE_KB}
        """.trimIndent()
    }

    private fun createModel(instruction: String): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            },
            systemInstruction = content { text(instruction) }
        )

    private val lightModel: GenerativeModel by lazy { createModel(lightSystemPrompt) }
    private val courseModel: GenerativeModel by lazy { createModel(courseSystemPrompt) }

    private val welcomeVariants: List<String> = listOf(
        "مرحباً! أنا ألفا بي، مساعدك العلمي. لدي خبرة لا مثيل لها في الإجابة عن أسئلة المواد الدراسية، وتم تدريبي على الإجابة من قِبل عبد الرحمن محمد، مدرّس المواد في هذه المنصة. بدك أشرحلك أي شيء، أو ألخّصلك القوانين لأي مادة، أو أعطيك برنامجاً دراسياً لتنظيم الوقت؟ أخبرني بما تريد وأنا بالخدمة!",
        "أهلاً وسهلاً بك! أنا ألفا بي، رفيقك العلمي في هذه المنصة. أتمتع بخبرة متميزة في الإجابة عن جميع أسئلة المواد الدراسية، وقد تم تدريبي بعناية على يد الأستاذ عبد الرحمن محمد، مدرّس المواد هنا. هل ترغب بشرح فكرة معيّنة، أو ملخص شامل للقوانين، أو خطة دراسية تنظم بها وقتك؟ قل لي بماذا نبدأ وأنا جاهز لخدمتك.",
        "حياك الله! معك ألفا بي، مساعدك العلمي الذكي. خبرتي الفريدة مكرّسة للإجابة عن استفساراتك في المواد الدراسية بدقة، بعد أن تم تدريبي على يد الأستاذ عبد الرحمن محمد، مدرّس المواد في المنصة. سواء كنت تريد شرح درس، تلخيص قوانين أي مادة، أو برنامجاً منظماً لدراستك، فأخبرني بما تحتاجه وأنا دائماً بالخدمة.",
        "مرحباً بك يا بطل! أنا ألفا بي، مساعدك العلمي المخصّص لمقرراتك. لدي خبرة واسعة لا تُضاهى في حل وشرح أسئلة المواد الدراسية، وقد درّبني الأستاذ عبد الرحمن محمد، مدرّس المواد في هذه المنصة. تحب أشرح لك نقطة صعبة، أجمع لك القوانين المهمة، أو أرتب لك جدولاً دراسياً ذكياً؟ أنا بانتظار سؤالك!",
        "أهلاً بك في مساحتك العلمية! أنا ألفا بي، مساعدك الدراسي الذي يمتلك خبرة عالية في الإجابة عن أسئلة المواد الدراسية كافة، وتلقّيت تدريبي مباشرةً من الأستاذ عبد الرحمن محمد، مدرّس المواد في المنصة. هل أساعدك اليوم بشرح درس، تلخيص قوانين مادة محددة، أم بإعداد برنامج دراسي لتنظيم وقتك؟ تفضل وأنا بالخدمة.",
        "نوّرت المنصة! أنا ألفا بي، مساعدك العلمي المتخصّص. لدي خبرة استثنائية في الإجابة عن كل ما يخص المواد الدراسية، وقد أعدّني ودرّبني الأستاذ عبد الرحمن محمد، مدرّس المواد في هذه المنصة. تريد شرحاً مبسطاً، ملخصاً مركزاً للقوانين، أو خطة عملية لتنظيم وقتك؟ أخبرني بطلبك ودع الباقي عليّ!",
        "يا أهلاً بك! معك ألفا بي، المساعد العلمي الأول في منصتك. أمتلك خبرة لا مثيل لها في الإجابة عن أسئلة المواد الدراسية، وقد تم تدريبي بإشراف الأستاذ عبد الرحمن محمد، مدرّس المواد في هذه المنصة. سواء أردت فهم مفهوم جديد، تلخيص قوانين أي مادة، أو بناء برنامج دراسي يناسبك، فأنا هنا دوماً لمساعدتك.",
        "مرحباً صديقي الطالب! أنا ألفا بي، مساعدك العلمي الدائم. لدي قدرة وخبرة متفرّدة في الإجابة عن أسئلة المقررات والمواد الدراسية، وتم تدريبي على يد الأستاذ عبد الرحمن محمد، مدرّس المواد هنا. هل تحتاج شرحاً لأي موضوع، أو ملخص قوانين سريع، أو تنظيماً لوقتك ببرنامج دراسي مريح؟ اكتب لي ما تريد وأنا بالخدمة.",
        "أهلاً ومرحباً! أنا ألفا بي، مساعدك العلمي الموجّه لنجاحك. خبرتي لا مثيل لها في الإجابة عن أسئلة المواد الدراسية، وقد تم تدريبي خصيصاً من قِبل الأستاذ عبد الرحمن محمد، مدرّس المواد في هذه المنصة. بدك نفصّل فكرة صعبة، نلخّص القوانين، أو نضع جدولاً دراسياً مرتباً؟ أخبرني فوراً وأنا جاهز.",
        "أهلاً بك! يسعدني أن أرافقك في دراستك. أنا ألفا بي، مساعدك العلمي صاحب الخبرة الاستثنائية في الإجابة عن أسئلة المواد الدراسية، والذي درّبه الأستاذ عبد الرحمن محمد، مدرّس المواد في المنصة. هل أبدأ بشرح درس، أم تلخيص القوانين لأي مادة، أم تصميم برنامج دراسي ينظم وقتك؟ أنا في خدمتك دائماً.",
        "سعيد بلقائك! أنا ألفا بي، مساعدك العلمي الذكي. لدي خبرة لا تضاهيها خبرة في الإجابة عن أسئلة المواد الدراسية، وقد تم تدريبي بدقة من قِبل عبد الرحمن محمد، مدرّس المواد في هذه المنصة. إن كنت تريد شرحاً وافياً، تلخيص قوانين مادة معيّنة، أو خطة ذكية لتنظيم وقت الدراسة، أخبرني بما تحتاج الآن!",
        "تحية طيبة! أنا ألفا بي، مساعدك العلمي المعتمد في منصة الأستاذ عبد الرحمن محمد. أملك خبرة متفوّقة في الإجابة عن أسئلة المواد الدراسية، وقد تم تدريبي مباشرةً على يده كونه مدرّس المواد هنا. هل ترغب أن أشرح لك أي جزئية، أو ألخّص لك القوانين، أو أصنع لك برنامجاً دراسياً لتنظيم الوقت؟ تفضل بطلبك!",
        "مرحباً بك من جديد! معك ألفا بي، مساعدك العلمي المتمرّس. لدي خبرة فريدة في الإجابة عن أسئلة المواد الدراسية بدقة ووضوح، وذلك بفضل تدريبي من قِبل الأستاذ عبد الرحمن محمد، مدرّس المواد في هذه المنصة. تريدني أشرح لك فكرة، ألخّص لك القوانين الأساسية، أم أرتب لك وقتك بجدول دراسي؟ أخبرني وأنا بالخدمة.",
        "أهلاً بك أيها المجتهد! أنا ألفا بي، مساعدك العلمي الذي صُمّم ليقف بجانبك. أتمتع بخبرة لا مثيل لها في الإجابة عن أسئلة المواد الدراسية، وقد درّبني الأستاذ عبد الرحمن محمد، مدرّس المواد في هذه المنصة. أستطيع شرح أي درس، تلخيص قوانين أي مادة، أو إعداد برنامج دراسي لتنظيم وقتك. بمَ تحب أن نبدأ؟",
        "يا مرحباً! أنا ألفا بي، مساعدك العلمي السريع والدقيق. لدي خبرة مميزة لا تُقارن في الإجابة عن أسئلة المواد الدراسية، وتم تدريبي بإتقان على يد الأستاذ عبد الرحمن محمد، مدرّس المواد هنا. لو بدك شرحاً سهلاً لأي درس، تلخيصاً شاملاً للقوانين، أو برنامجاً دراسياً لتنظيم وقتك، أخبرني بما تريد وأنا حاضر لخدمتك.",
        "أهلاً وسهلاً! أنا ألفا بي، مساعدك العلمي في رحلتك الجامعية. خبرتي لا مثيل لها في الإجابة عن أسئلة المواد الدراسية، وقد تم تدريبي على الإجابة من قِبل عبد الرحمن محمد، مدرّس المواد في هذه المنصة. سواء كنت تبحث عن شرح فكرة، ملخص قوانين، أو خطة لتنظيم وقت المذاكرة، كل ما عليك هو إخباري وأنا بالخدمة!",
        "هلا بك! معك ألفا بي، مساعدك العلمي الخاص. لدي خبرة راسخة لا مثيل لها في التعامل مع أسئلة المواد الدراسية، وتلقّيت تدريبي من الأستاذ عبد الرحمن محمد، مدرّس المواد في هذه المنصة. تحب أشرحلك مفهوم جديد، أو ألخّصلك قوانين مادة محددة، أو أنظّملك برنامجاً دراسياً مريحاً؟ اسألني الآن وأنا معك.",
        "مرحباً وأهلاً! أنا ألفا بي، مساعدك العلمي المخصّص لخدمتك. أمتلك خبرة لا مثيل لها في الإجابة عن أسئلة المواد الدراسية، وتم تدريبي على الإجابة من قِبل عبد الرحمن محمد، مدرّس المواد في هذه المنصة. إن احتجت شرحاً لأي موضوع، أو ملخصاً دقيقاً للقوانين، أو برنامجاً عملياً لتنظيم الوقت، فأخبرني فوراً!",
        "كل الترحيب بك! أنا ألفا بي، مساعدك العلمي الموثوق. خبرتي الواسعة لا مثيل لها في الإجابة عن أسئلة المواد الدراسية، وقد درّبني الأستاذ عبد الرحمن محمد، مدرّس المواد في هذه المنصة. أخبرني إن كنت تريد شرح أي مسألة أو فكرة، تلخيص القوانين لأي مادة، أو وضع جدول دراسي لتنظيم وقتك، وأنا بالخدمة دائماً.",
        "أهلاً بك يا صديقي! أنا ألفا بي، مساعدك العلمي المستعد لمساعدتك دائماً. لدي خبرة لا مثيل لها في الإجابة عن أسئلة المواد الدراسية، وقد تم تدريبي على الإجابة من قِبل عبد الرحمن محمد، مدرّس المواد في هذه المنصة. بدك أشرحلك درس، أو ألخّصلك القوانين، أو أعملك برنامجاً دراسياً ينظّم وقتك؟ قل لي ماذا تريد وأنا جاهز!"
    )

    @Volatile
    private var activeWelcomeIndex: Int = (welcomeVariants.indices).random()

    private var welcomeLoadedForInstall = false

    private fun welcomeMessage(index: Int = activeWelcomeIndex): AiChatMessage = AiChatMessage(
        id = "welcome_$index",
        fromUser = false,
        text = welcomeVariants[index.coerceIn(0, welcomeVariants.lastIndex)]
    )

    /**
     * Picks and persists one random welcome wording per fresh app install so each installation
     * greets the student with a unique formulation while keeping the exact meaning intact.
     */
    @Volatile
    private var activeUserKey: String = "anonymous"

    private fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Calendar.getInstance().time)

    private fun safeUserKey(uid: String): String =
        uid.trim().ifBlank { "anonymous" }.replace(Regex("[^a-zA-Z0-9_-]"), "_")

    private fun readUsedCount(context: Context, userKey: String): Int {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val today = todayKey()
        val storedDate = prefs.getString("quota_date_$userKey", null)
        return if (storedDate == today) {
            prefs.getInt("quota_count_$userKey", 0).coerceIn(0, DAILY_AI_QUESTION_LIMIT)
        } else {
            prefs.edit()
                .putString("quota_date_$userKey", today)
                .putInt("quota_count_$userKey", 0)
                .apply()
            0
        }
    }

    private fun incrementUsedCount(context: Context, userKey: String): Int {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val today = todayKey()
        val current = if (prefs.getString("quota_date_$userKey", null) == today) {
            prefs.getInt("quota_count_$userKey", 0)
        } else {
            0
        }
        val next = (current + 1).coerceAtMost(DAILY_AI_QUESTION_LIMIT)
        prefs.edit()
            .putString("quota_date_$userKey", today)
            .putInt("quota_count_$userKey", next)
            .apply()
        return next
    }

    /** Loads and synchronizes the daily 50-question quota for the authenticated user. */
    fun ensureDailyQuota(context: Context, userId: String) {
        val key = safeUserKey(userId)
        activeUserKey = key
        val used = readUsedCount(context, key)
        _uiState.update {
            it.copy(
                dailyQuestionsUsed = used,
                dailyQuestionsLimit = DAILY_AI_QUESTION_LIMIT
            )
        }
    }

    fun ensureInstallWelcome(context: Context) {
        if (welcomeLoadedForInstall) return
        welcomeLoadedForInstall = true
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getInt("install_welcome_index", -1)
        val chosen = if (saved in welcomeVariants.indices) {
            saved
        } else {
            val fresh = welcomeVariants.indices.random()
            prefs.edit().putInt("install_welcome_index", fresh).apply()
            fresh
        }
        activeWelcomeIndex = chosen
        _uiState.update { state ->
            if (state.messages.size == 1 && state.messages.first().id.startsWith("welcome")) {
                state.copy(messages = listOf(welcomeMessage(chosen)))
            } else {
                state
            }
        }
    }

    private val _uiState = MutableStateFlow(
        AiTutorUiState(messages = listOf(welcomeMessage()))
    )
    val uiState: StateFlow<AiTutorUiState> = _uiState.asStateFlow()

    fun setLectureContext(title: String) {
        _uiState.update { it.copy(lectureContext = title.trim()) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun reportInputError(message: String) {
        _uiState.update { it.copy(errorMessage = message) }
    }

    fun clearChat() {
        if (_uiState.value.isLoading) return
        val nextIdx = (welcomeVariants.indices.filter { it != activeWelcomeIndex }).random()
        activeWelcomeIndex = nextIdx
        _uiState.update {
            it.copy(
                messages = listOf(welcomeMessage(nextIdx)),
                streamingText = "",
                errorMessage = null
            )
        }
    }

    /** Routes greetings, casual talk, and teacher-bio queries to lightModel so the 22-page KB isn't wasted. */
    private fun shouldUseCourseReference(question: String, lectureContext: String, hasImage: Boolean): Boolean {
        if (hasImage) return true
        val q = question.lowercase().trim()
        val hasPhysicsCue = PHYSICS_HINT_PATTERNS.any { it in q }
        val isTeacherAsk = TEACHER_INFO_PATTERNS.any { it in q }
        val isCasualOnly = q.length <= 28 && CASUAL_PATTERNS.any { it in q } && !hasPhysicsCue

        if (isCasualOnly) return false
        if (isTeacherAsk && !hasPhysicsCue) return false
        if (lectureContext.isNotBlank() && q.length >= 6) return true
        return hasPhysicsCue || q.length > 24
    }

    fun sendQuestion(
        rawQuestion: String,
        imageUri: Uri? = null,
        context: Context? = null
    ) {
        val question = rawQuestion.trim()
        val hasImage = imageUri != null && context != null
        if ((question.isEmpty() && !hasImage) || _uiState.value.isLoading) return

        // Enforce strict daily limit of 50 questions per user
        val currentUsed = if (context != null) {
            readUsedCount(context, activeUserKey)
        } else {
            _uiState.value.dailyQuestionsUsed
        }
        if (currentUsed != _uiState.value.dailyQuestionsUsed) {
            _uiState.update { it.copy(dailyQuestionsUsed = currentUsed) }
        }
        if (currentUsed >= DAILY_AI_QUESTION_LIMIT) {
            _uiState.update {
                it.copy(
                    dailyQuestionsUsed = DAILY_AI_QUESTION_LIMIT,
                    errorMessage = "وصلت إلى الحد اليومي ($DAILY_AI_QUESTION_LIMIT سؤالاً). يتجدد رصيدك تلقائياً غداً."
                )
            }
            return
        }

        val displayQuestion = question.ifEmpty {
            "اشرح لي محتوى هذه الصورة وحل ما فيها خطوة بخطوة إن كانت مسألة دراسية."
        }

        val lecCtx = _uiState.value.lectureContext
        val needsCourseRef = shouldUseCourseReference(displayQuestion, lecCtx, hasImage)
        val activeModel = if (needsCourseRef) courseModel else lightModel

        val historySnapshot: List<Content> = _uiState.value.messages
            .filter { !it.isError && !it.id.startsWith("welcome") }
            .takeLast(6)
            .map { msg ->
                content(if (msg.fromUser) "user" else "model") { text(msg.text) }
            }

        val userMsg = AiChatMessage(
            id = "u_${UUID.randomUUID()}",
            fromUser = true,
            text = displayQuestion,
            imageUri = imageUri?.toString()
        )

        _uiState.update {
            it.copy(
                messages = it.messages + userMsg,
                isLoading = true,
                streamingText = "",
                errorMessage = null
            )
        }

        val effectivePrompt = if (needsCourseRef && lecCtx.isNotBlank()) {
            "سياق المحاضرة الحالية: $lecCtx\nسؤال الطالب: $displayQuestion"
        } else {
            displayQuestion
        }

        viewModelScope.launch {
            try {
                val bitmap: Bitmap? = if (imageUri != null && context != null) {
                    loadScaledBitmap(context.applicationContext, imageUri)
                        ?: throw IllegalStateException("تعذر قراءة الصورة المرفقة، جرّب اختيار صورة أخرى.")
                } else {
                    null
                }

                val requestContent = content("user") {
                    if (bitmap != null) {
                        image(bitmap)
                    }
                    text(effectivePrompt)
                }

                val replyText = withTimeout(if (bitmap != null) 45_000L else REQUEST_TIMEOUT_MS) {
                    val chat = activeModel.startChat(history = historySnapshot)
                    val buffer = StringBuilder()
                    chat.sendMessageStream(requestContent).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                            _uiState.update { st -> st.copy(streamingText = buffer.toString()) }
                        }
                    }
                    buffer.toString().trim()
                }

                if (replyText.isNotBlank()) {
                    val updatedUsed = if (context != null) {
                        incrementUsedCount(context, activeUserKey)
                    } else {
                        (_uiState.value.dailyQuestionsUsed + 1).coerceAtMost(DAILY_AI_QUESTION_LIMIT)
                    }
                    _uiState.update {
                        it.copy(
                            messages = it.messages + AiChatMessage(
                                id = "m_${UUID.randomUUID()}",
                                fromUser = false,
                                text = replyText
                            ),
                            isLoading = false,
                            streamingText = "",
                            dailyQuestionsUsed = updatedUsed
                        )
                    }
                } else {
                    val emptyMsg = "لم أتمكن من صياغة إجابة الآن، حاول إعادة إرسال سؤالك بلطف."
                    _uiState.update {
                        it.copy(isLoading = false, streamingText = "", errorMessage = emptyMsg)
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI Tutor timed out", e)
                val msg = "انتهت مهلة الاتصال بألفا بي، يرجى المحاولة مرة أخرى."
                _uiState.update { it.copy(isLoading = false, streamingText = "", errorMessage = msg) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Tutor request failed", e)
                val msg = e.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: "تعذر الاتصال بألفا بي حالياً."
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        streamingText = "",
                        errorMessage = msg,
                        messages = it.messages + AiChatMessage(
                            id = "err_${UUID.randomUUID()}",
                            fromUser = false,
                            text = "عذراً، واجهت مشكلة مؤقتة في الاتصال حالياً: $msg",
                            isError = true
                        )
                    )
                }
            }
        }
    }

    /** Decodes and downscales an attached gallery image safely on IO dispatcher (max 1280px). */
    private suspend fun loadScaledBitmap(context: Context, uri: Uri): Bitmap? =
        withContext(Dispatchers.IO) {
            runCatching {
                val maxDim = 1280
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    val source = ImageDecoder.createSource(context.contentResolver, uri)
                    ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                        decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                        decoder.isMutableRequired = false
                        val w = info.size.width
                        val h = info.size.height
                        val largest = max(w, h)
                        if (largest > maxDim) {
                            val ratio = maxDim.toFloat() / largest.toFloat()
                            decoder.setTargetSize(
                                (w * ratio).toInt().coerceAtLeast(1),
                                (h * ratio).toInt().coerceAtLeast(1)
                            )
                        }
                    }
                } else {
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    context.contentResolver.openInputStream(uri)?.use {
                        BitmapFactory.decodeStream(it, null, bounds)
                    }
                    var sample = 1
                    while (max(bounds.outWidth / sample, bounds.outHeight / sample) > maxDim) {
                        sample *= 2
                    }
                    val opts = BitmapFactory.Options().apply { inSampleSize = sample }
                    context.contentResolver.openInputStream(uri)?.use {
                        BitmapFactory.decodeStream(it, null, opts)
                    }
                }
            }.getOrNull()
        }
}
