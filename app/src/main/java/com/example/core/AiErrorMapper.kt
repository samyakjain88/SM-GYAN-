package com.example.core

import com.example.data.AppLanguage
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseStoppedException
import com.google.firebase.ai.type.ServerException
import kotlinx.coroutines.TimeoutCancellationException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class AiErrorKind {
    OFFLINE,
    TIMEOUT,
    QUOTA,
    APP_CHECK_OR_AUTH,
    INVALID_REQUEST,
    SAFETY_BLOCK,
    EMPTY_REPLY,
    SERVER_BUSY,
    UNKNOWN
}

data class MappedAiError(
    val kind: AiErrorKind,
    val message: String,
    val isRetryable: Boolean = true,
    val shouldRefundQuota: Boolean = true
)

object AiErrorMapper {
    private val QUOTA_REGEX = Regex("\\b429\\b|quota|rate limit|resource[_ ]exhausted|too many requests")
    private val AUTH_APPCHECK_REGEX = Regex("\\b401\\b|\\b403\\b|app ?check|permission[_ ]denied|unauthenticated|forbidden|attestation")
    private val INVALID_REGEX = Regex("\\b400\\b|invalid[_ ]argument|malformed|bad request")
    private val BUSY_REGEX = Regex("\\b50[0234]\\b|unavailable|overloaded|high demand|deadline exceeded|temporarily")
    private val SAFETY_REGEX = Regex("safety|blocked|recitation|prohibited|harm")

    fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun offlineError(language: AppLanguage): MappedAiError = MappedAiError(
        kind = AiErrorKind.OFFLINE,
        message = if (language == AppLanguage.HI) {
            "इंटरनेट कनेक्शन नहीं है। लाइव AI उत्तर के लिए नेटवर्क चालू करें और फिर प्रयास करें।"
        } else {
            "No internet connection. Please connect to the internet and retry."
        },
        isRetryable = true,
        shouldRefundQuota = true
    )

    fun emptyReplyError(language: AppLanguage): MappedAiError = MappedAiError(
        kind = AiErrorKind.EMPTY_REPLY,
        message = if (language == AppLanguage.HI) {
            "AI शिक्षक से खाली उत्तर मिला। कृपया प्रश्न थोड़ा स्पष्ट लिखकर पुनः प्रयास करें।"
        } else {
            "The AI Teacher returned an empty reply. Please rephrase slightly and retry."
        },
        isRetryable = true,
        shouldRefundQuota = true
    )

    fun fromThrowable(error: Throwable, language: AppLanguage): MappedAiError {
        val raw = error.message.orEmpty().lowercase(Locale.ROOT)
        val hi = language == AppLanguage.HI

        return when {
            error is TimeoutCancellationException ||
                error is RequestTimeoutException ||
                error is SocketTimeoutException ||
                "timeout" in raw || "timed out" in raw -> MappedAiError(
                kind = AiErrorKind.TIMEOUT,
                message = if (hi) {
                    "उत्तर बनने में अधिक समय लगा (Timeout)। कृपया नेटवर्क जाँचें और पुनः प्रयास करें।"
                } else {
                    "The AI request timed out. Please check your connection and tap Retry."
                }
            )

            error is UnknownHostException || error is IOException || "unable to resolve host" in raw -> MappedAiError(
                kind = AiErrorKind.OFFLINE,
                message = if (hi) {
                    "नेटवर्क त्रुटि: सर्वर से संपर्क नहीं हो सका। इंटरनेट जाँचें और पुनः प्रयास करें।"
                } else {
                    "Network error: Could not reach Gemini AI. Check your connection and retry."
                }
            )

            error is QuotaExceededException || QUOTA_REGEX.containsMatchIn(raw) -> MappedAiError(
                kind = AiErrorKind.QUOTA,
                message = if (hi) {
                    "अभी AI सेवा पर अधिक अनुरोध या कोटा सीमा (429) पहुँच गई है। कृपया 1 मिनट बाद पुनः प्रयास करें।"
                } else {
                    "AI rate limit or quota reached (429). Please wait a moment and tap Retry."
                }
            )

            AUTH_APPCHECK_REGEX.containsMatchIn(raw) -> MappedAiError(
                kind = AiErrorKind.APP_CHECK_OR_AUTH,
                message = if (hi) {
                    "Firebase App Check या अनुमति त्रुटि (403)। ऐप को नवीनतम बिल्ड में पुनः चलाएँ या बैकएंड सेटअप जाँचें।"
                } else {
                    "Firebase App Check / authorization error (403). Please verify app provisioning and retry."
                },
                isRetryable = true
            )

            error is ResponseStoppedException || SAFETY_REGEX.containsMatchIn(raw) -> MappedAiError(
                kind = AiErrorKind.SAFETY_BLOCK,
                message = if (hi) {
                    "सुरक्षा नीति या टोकन सीमा के कारण उत्तर पूरा नहीं हो सका। प्रश्न को संक्षिप्त या स्पष्ट लिखकर पुनः प्रयास करें।"
                } else {
                    "Response stopped due to safety policy or output limit. Try simplifying your question and retry."
                }
            )

            INVALID_REGEX.containsMatchIn(raw) -> MappedAiError(
                kind = AiErrorKind.INVALID_REQUEST,
                message = if (hi) {
                    "अनुरोध प्रारूप में त्रुटि (400)। नई चैट शुरू करें या प्रश्न को फिर से लिखें।"
                } else {
                    "Invalid request format (400). Try starting a new chat or rephrasing your question."
                },
                isRetryable = false
            )

            error is ServerException || BUSY_REGEX.containsMatchIn(raw) -> MappedAiError(
                kind = AiErrorKind.SERVER_BUSY,
                message = if (hi) {
                    "AI सर्वर अभी व्यस्त है। कृपया कुछ सेकंड बाद पुनः प्रयास करें।"
                } else {
                    "AI server is temporarily busy. Please tap Retry in a few seconds."
                }
            )

            else -> MappedAiError(
                kind = AiErrorKind.UNKNOWN,
                message = if (hi) {
                    "AI उत्तर प्राप्त नहीं हो सका। कृपया इंटरनेट जाँचें और पुनः प्रयास करें।"
                } else {
                    "Could not get an AI reply right now. Please tap Retry."
                }
            )
        }
    }
}
