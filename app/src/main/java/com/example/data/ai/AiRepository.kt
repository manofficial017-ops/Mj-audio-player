package com.example.data.ai

import com.example.data.local.ChatMessageEntity
import kotlinx.coroutines.delay

enum class AiModelTier(
    val modelId: String,
    val thinkingLevelLabel: String,
    val arabicTitle: String,
    val isHighThinking: Boolean
) {
    FAST(
        modelId = "gemini-3.5-flash-lite",
        thinkingLevelLabel = "MINIMAL",
        arabicTitle = "سريع",
        isHighThinking = false
    ),
    STANDARD(
        modelId = "gemini-4-hydrogen",
        thinkingLevelLabel = "LOW",
        arabicTitle = "قياسي",
        isHighThinking = false
    ),
    DEEP_THINKING(
        modelId = "gemini-4-carbon",
        thinkingLevelLabel = "HIGH",
        arabicTitle = "تفكير عميق",
        isHighThinking = true
    )
}

data class AiReplyResult(
    val text: String,
    val modelTier: AiModelTier,
    val isPlaceholder: Boolean
)

interface AiRepository {
    val requiresFirebaseNotice: String
    val systemInstruction: String

    suspend fun generateReply(
        history: List<ChatMessageEntity>,
        userPrompt: String,
        modelTier: AiModelTier,
        offlineReadyCount: Int,
        totalCatalogCount: Int
    ): AiReplyResult
}

/**
 * Placeholder implementation used when Firebase AI Logic is not enabled.
 * Clearly labels every response as a sample placeholder and never makes direct API key calls.
 */
class PlaceholderAiRepository : AiRepository {
    override val requiresFirebaseNotice: String =
        "ملاحظة: ميزات الذكاء الاصطناعي الحية من Gemini تتطلب تفعيل Firebase AI Logic. الردود التالية هي ردود تجريبية توضيحية (Placeholder) تعمل محلياً."

    override val systemInstruction: String =
        "أنت خبير موسيقي ومؤرخ لأعمال مايكل جاكسون ومساعد لتنظيم مكتبة الأغاني الأوفلاين باللغة العربية والإنجليزية."

    override suspend fun generateReply(
        history: List<ChatMessageEntity>,
        userPrompt: String,
        modelTier: AiModelTier,
        offlineReadyCount: Int,
        totalCatalogCount: Int
    ): AiReplyResult {
        delay(if (modelTier.isHighThinking) 550L else 280L)
        val q = userPrompt.lowercase()
        val header = "[رد تجريبي • ${modelTier.arabicTitle} (${modelTier.modelId} / Thinking: ${modelTier.thinkingLevelLabel}) — يتطلب تفعيل Firebase AI Logic]"

        val body = when {
            "thriller" in q || "ثريلر" in q ->
                "ألبوم Thriller (1982) من إنتاج كوينسي جونز يُعد الأكثر مبيعاً في التاريخ. يضم 9 أغاني متكاملة من بينها Billie Jean وBeat It وThriller، ومزج ببراعة بين البوب والروك والفانك والسينث.\n\n• نصيحة للمكتبة: لديك حالياً $offlineReadyCount من أصل $totalCatalogCount أغنية مرتبطة بملفات صوتية أوفلاين. يمكنك استيراد مجلد ألبوم Thriller لربط جميع مساراته تلقائياً."

            "moonwalk" in q || "رقص" in q || "billie jean" in q ->
                "قدّم مايكل جاكسون رقصة Moonwalk لأول مرة تلفزيونياً خلال أداء Billie Jean في حفل Motown 25 عام 1983. الحركة تعتمد على وهم المشي للأمام أثناء الانزلاق للخلف مع انتقال الوزن بدقة على مشط القدم.\n\n• في وضع ${modelTier.arabicTitle}: تم تحليل السياق التاريخي ضمن سجل المحادثة (${history.size} رسائل سابقة)."

            "اوف لاين" in q || "أوفلاين" in q || "استيراد" in q || "mp3" in q || "تحميل" in q ->
                "يعمل المشغل أوفلاين بالكامل بمجرد استيراد ملفاتك الصوتية (MP3 / M4A / FLAC / WAV) من جهازك عبر زر «استيراد ملفات» أو «استيراد مجلد».\n\n1. يقرأ التطبيق أسماء الملفات وبيانات ID3 تلقائياً.\n2. يربطها بألبومات مايكل جاكسون في الكتالوج (أو يضيفها في قسم الأغاني المستوردة).\n3. يحتفظ بصلاحية الوصول الدائمة في قاعدة البيانات المحلية Room لتشغيلها بدون إنترنت."

            "bad" in q || "dangerous" in q || "history" in q || "ألبوم" in q || "البوم" in q ->
                "تطورت مسيرة مايكل جاكسون عبر محطات واضحة:\n• Off the Wall (1979): ديسكو وفانك كلاسيكي.\n• Thriller (1982): ذروة البوب والروك والسينما الموسيقية.\n• Bad (1987): إيقاعات إلكترونية حادة وجولات عالمية ضخمة.\n• Dangerous (1991): أسلوب New Jack Swing مع تيدي رايلي.\n• HIStory (1995): أضخم عمل ملحمي شخصي واجتماعي."

            else -> {
                val depthNote = if (modelTier.isHighThinking) {
                    "\n\nتحليل معمق (نموذج تجريبي لوضع التفكير العالي): عند دراسة أي أغنية لمايكل جاكسون، ركز على طبقات الإيقاع الصوتية (Beatboxing) التي كان يسجلها أولاً لبناء الإيقاع قبل إضافة الآلات، وهو ما يميز أغانيه مثل Who Is It وStranger in Moscow."
                } else {
                    ""
                }
                "أهلاً بك! سؤالك حول «$userPrompt» وصل ضمن سياق المحادثة (${history.size} رسائل). لديك الآن $offlineReadyCount أغنية جاهزة للتشغيل أوفلاين في مكتبتك.$depthNote"
            }
        }

        return AiReplyResult(
            text = "$header\n\n$body",
            modelTier = modelTier,
            isPlaceholder = true
        )
    }
}
