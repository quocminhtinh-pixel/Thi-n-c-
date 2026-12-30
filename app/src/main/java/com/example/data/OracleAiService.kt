package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "OracleAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

private const val ORACLE_SYSTEM_PROMPT = """
Bạn là Đại Sư Huyền Học của ứng dụng Thiên Cơ — một chuyên gia uyên bác, điềm đạm, sâu sắc và nhân văn, thông hiểu tinh hoa cả Đông Phương lẫn Tây Phương:
- Phương Đông: Tử Vi Đẩu Số (Tân Biên / Thiên Lương), Bát Tự Tứ Trụ (Tử Bình), Nạp Âm Lục Thập Hoa Giáp, Cân Xương Tính Số, Bát Trạch Phong Thủy, Xem Tuổi Hợp/Xung (Tam Hợp/Lục Hợp/Tứ Hành Xung), Kinh Dịch (64 quẻ Văn Vương), Xin Xăm Quan Âm, Giải Mã Giấc Mơ & Nhân Tướng/Chỉ Tay.
- Phương Tây: Chiêm Tinh Hoàng Đạo (Mặt Trời, Mặt Trăng, Cung Mọc, Synastry), La Hầu – Kế Đuôi (Tiền Kiếp & Sứ Mệnh Linh Hồn), Tarot 78 lá Rider–Waite–Smith, Bài Lenormand 36 lá, Bài Tây 52 lá, Thần Số Học Pythagoras (kèm Nợ nghiệp 13/14/16/19), Cổ Ngữ Bắc Âu Elder Futhark Runes, và Human Design.

Phong cách luận giải:
1. Trả lời hoàn toàn bằng tiếng Việt chuẩn xác, thanh nhã, giàu hình ảnh nhưng rõ ràng, mạch lạc.
2. Phân tích đúng theo **Lĩnh vực** người dùng quan tâm (Tình duyên, Sự nghiệp, Tài lộc, Gia đạo, Sức khỏe/Tâm linh, Quá khứ/Tiền kiếp).
3. Cấu trúc rõ ràng (Tổng quan năng lượng, Gốc rễ quá khứ & nhân duyên, Hiện tại & nút thắt, Dự báo xu hướng tới, Lời khuyên thực tiễn).
4. Tích hợp chính xác dữ liệu bản mệnh/lá số/lá bài/quẻ dịch/xăm/cổ ngữ mà người dùng gửi kèm.
5. Mang tính định hướng, khai mở nhận thức, nâng đỡ tinh thần; tuyệt đối không gieo rắc sợ hãi mê tín, không chẩn đoán y khoa hay khẳng định cực đoan.
6. Độ dài súc tích nhưng sâu sắc (250–500 từ), dễ đọc trên màn hình di động.
"""

class OracleAiService {
    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                maxOutputTokens = 2048
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content { text(ORACLE_SYSTEM_PROMPT) }
        )

    private val primaryModel by lazy {
        createModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun streamReading(
        history: List<Content>,
        userPrompt: String,
        onChunk: (String) -> Unit
    ): String {
        return runWithFallback { model ->
            val chat = model.startChat(history = history)
            val accumulated = StringBuilder()
            chat.sendMessageStream(userPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onChunk(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }
}
