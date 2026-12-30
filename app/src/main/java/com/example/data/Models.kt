package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class GenderOption(val code: String, val labelVi: String) {
    MALE("MALE", "Nam"),
    FEMALE("FEMALE", "Nữ");

    companion object {
        fun fromCode(raw: String): GenderOption =
            entries.firstOrNull { it.name == raw } ?: MALE
    }
}

enum class LifeDomain(val labelVi: String, val shortVi: String) {
    GENERAL("Tổng quan vận mệnh", "Tổng quan"),
    LOVE("Tình duyên & Hôn nhân", "Tình duyên"),
    CAREER("Sự nghiệp & Công danh", "Sự nghiệp"),
    WEALTH("Tài lộc & Kinh doanh", "Tài lộc"),
    FAMILY("Gia đạo & Mối quan hệ", "Gia đạo"),
    HEALTH("Sức khỏe & Tâm linh", "Tâm linh"),
    PAST_LIFE("Quá khứ & Tiền kiếp", "Tiền kiếp")
}

enum class ReadingCategory(val code: String, val labelVi: String) {
    TAROT("TAROT", "Tarot 78 lá"),
    LENORMAND("LENORMAND", "Bài Lenormand"),
    PLAYING_CARDS("PLAYING_CARDS", "Bài Tây 52 lá"),
    ICHING("ICHING", "Kinh Dịch 64 quẻ"),
    XAM("XAM", "Xin Xăm"),
    RUNES("RUNES", "Cổ Ngữ Runes"),
    TUVI("TUVI", "Tử Vi Đẩu Số"),
    BATTU("BATTU", "Bát Tự Tứ Trụ"),
    FENGSHUI("FENGSHUI", "Bát Trạch & Cân Xương"),
    COMPATIBILITY("COMPATIBILITY", "Xem Hợp Tuổi"),
    ASTROLOGY("ASTROLOGY", "Chiêm Tinh"),
    HUMAN_DESIGN("HUMAN_DESIGN", "Human Design"),
    NUMEROLOGY("NUMEROLOGY", "Thần Số & Nghiệp"),
    DREAM("DREAM", "Giải Mã Giấc Mơ"),
    ORACLE_AI("ORACLE_AI", "Thầy AI");

    companion object {
        fun fromCode(raw: String): ReadingCategory =
            entries.firstOrNull { it.name == raw } ?: ORACLE_AI
    }
}

@Keep
@IgnoreExtraProperties
data class BirthProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val birthYear: Long = 1996L,
    val birthMonth: Long = 8L,
    val birthDay: Long = 15L,
    val birthHourIndex: Long = 4L,
    val birthMinute: Long = 30L,
    val gender: String = "MALE",
    val birthPlace: String = "Hà Nội",
    val primaryProfile: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedReading(
    @DocumentId val id: String = "",
    val userId: String = "",
    val category: String = "TAROT",
    val title: String = "",
    val question: String = "",
    val summary: String = "",
    val details: String = "",
    val symbols: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

sealed interface StreamUiState<out T> {
    data object Loading : StreamUiState<Nothing>
    data class Success<T>(val data: T) : StreamUiState<T>
    data class Error(val message: String) : StreamUiState<Nothing>
}
