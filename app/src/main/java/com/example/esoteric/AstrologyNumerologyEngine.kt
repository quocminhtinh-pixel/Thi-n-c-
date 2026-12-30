package com.example.esoteric

import java.text.Normalizer
import kotlin.math.floor

data class ZodiacSign(
    val index: Int,
    val nameVi: String,
    val nameEn: String,
    val symbol: String,
    val dateRange: String,
    val element: String,
    val modality: String,
    val ruler: String,
    val traits: String,
    val karmaLesson: String
)

data class AstrologyProfile(
    val sunSign: ZodiacSign,
    val moonSign: ZodiacSign,
    val risingSign: ZodiacSign,
    val fireCount: Int,
    val earthCount: Int,
    val airCount: Int,
    val waterCount: Int
)

data class NumerologyReport(
    val lifePath: Int,
    val expression: Int,
    val soulUrge: Int,
    val personality: Int,
    val personalYear: Int,
    val birthDayNumber: Int,
    val karmicDebts: List<Int>,
    val matrixCounts: Map<Int, Int>,
    val lifePathMeaning: String,
    val karmicNote: String
)

data class RuneStone(
    val id: Int,
    val symbol: String,
    val name: String,
    val aett: String,
    val uprightMeaning: String,
    val reversedMeaning: String,
    val keywords: String
)

data class DrawnRune(
    val rune: RuneStone,
    val reversed: Boolean,
    val positionLabel: String
)

/**
 * Western Astrology (12 Zodiacs + approximate Moon & Ascendant), Pythagorean Numerology
 * (including Karmic Debt numbers 13/14/16/19), and 24 Elder Futhark Runes.
 */
object AstrologyNumerologyEngine {
    val zodiacSigns = listOf(
        ZodiacSign(0, "Bạch Dương", "Aries", "♈", "21/03 – 19/04", "Hỏa", "Thống Lĩnh", "Sao Hỏa", "Tiên phong, nhiệt huyết, thẳng thắn, giàu dũng khí.", "Học kiên nhẫn và lắng nghe trước khi bứt phá."),
        ZodiacSign(1, "Kim Ngưu", "Taurus", "♉", "20/04 – 20/05", "Thổ", "Kiên Định", "Sao Kim", "Điềm tĩnh, bền bỉ, yêu cái đẹp, trọng an toàn.", "Học buông bỏ sự bám víu khi thời thế đổi thay."),
        ZodiacSign(2, "Song Tử", "Gemini", "♊", "21/05 – 20/06", "Khí", "Linh Hoạt", "Sao Thủy", "Hoạt ngôn, tò mò, thông minh, thích nghi nhanh.", "Học tập trung chiều sâu thay vì phân tán."),
        ZodiacSign(3, "Cự Giải", "Cancer", "♋", "21/06 – 22/07", "Thủy", "Thống Lĩnh", "Mặt Trăng", "Nhạy cảm, che chở, trực giác mạnh, trọng gia đình.", "Học tự vỗ về và đặt ranh giới cảm xúc."),
        ZodiacSign(4, "Sư Tử", "Leo", "♌", "23/07 – 22/08", "Hỏa", "Kiên Định", "Mặt Trời", "Rạng rỡ, hào phóng, lãnh đạo tự nhiên, giàu sáng tạo.", "Học tỏa sáng vì giá trị chung thay vì cái tôi."),
        ZodiacSign(5, "Xử Nữ", "Virgo", "♍", "23/08 – 22/09", "Thổ", "Linh Hoạt", "Sao Thủy", "Tỉ mỉ, thực tế, tận tụy, tư duy phân tích sắc bén.", "Học bao dung với sự chưa hoàn hảo của mình."),
        ZodiacSign(6, "Thiên Bình", "Libra", "♎", "23/09 – 22/10", "Khí", "Thống Lĩnh", "Sao Kim", "Duyên dáng, công bằng, hài hòa, gu thẩm mỹ tinh tế.", "Học ra quyết định dứt khoát từ chân tâm."),
        ZodiacSign(7, "Bọ Cạp", "Scorpio", "♏", "23/10 – 21/11", "Thủy", "Kiên Định", "Sao Diêm Vương", "Sâu sắc, bí ẩn, kiên cường, trực giác xuyên thấu.", "Học tha thứ và tin tưởng để tái sinh."),
        ZodiacSign(8, "Nhân Mã", "Sagittarius", "♐", "22/11 – 21/12", "Hỏa", "Linh Hoạt", "Sao Mộc", "Tự do, lạc quan, triết lý, khao khát mở rộng chân trời.", "Học giữ cam kết và đi trọn hành trình."),
        ZodiacSign(9, "Ma Kết", "Capricorn", "♑", "22/12 – 19/01", "Thổ", "Thống Lĩnh", "Sao Thổ", "Kỷ luật, tham vọng bền bỉ, có trách nhiệm và đáng tin.", "Học nghỉ ngơi và mở lòng đón yêu thương."),
        ZodiacSign(10, "Bảo Bình", "Aquarius", "♒", "20/01 – 18/02", "Khí", "Kiên Định", "Sao Thiên Vương", "Độc đáo, nhân văn, hướng về tương lai và tự do.", "Học kết nối cảm xúc gần gũi bên cạnh lý tưởng."),
        ZodiacSign(11, "Song Ngư", "Pisces", "♓", "19/02 – 20/03", "Thủy", "Linh Hoạt", "Sao Hải Vương", "Mơ mộng, từ bi, trực giác tâm linh, giàu chất thơ.", "Học giữ vững ranh giới thực tế trong lòng trắc ẩn.")
    )

    fun getSunSign(month: Int, day: Int): ZodiacSign {
        val md = month * 100 + day
        val idx = when {
            md in 321..419 -> 0
            md in 420..520 -> 1
            md in 521..620 -> 2
            md in 621..722 -> 3
            md in 723..822 -> 4
            md in 823..922 -> 5
            md in 923..1022 -> 6
            md in 1023..1121 -> 7
            md in 1122..1221 -> 8
            md >= 1222 || md <= 119 -> 9
            md in 120..218 -> 10
            else -> 11
        }
        return zodiacSigns[idx]
    }

    fun calculateAstrology(year: Int, month: Int, day: Int, hourBranchIndex: Int): AstrologyProfile {
        val sun = getSunSign(month, day)
        // Approximate Moon ecliptic longitude via Jean Meeus mean lunar longitude (L' = 218.316 + 13.176396 * d)
        val jd = LunarCalendarEngine.jdFromDate(day, month, year)
        val d = (jd - 2451545.0)
        val moonLon = ((218.316 + 13.176396 * d) % 360.0 + 360.0) % 360.0
        val moonIdx = floor(moonLon / 30.0).toInt().coerceIn(0, 11)
        val moon = zodiacSigns[moonIdx]

        // Approximate Ascendant shifting ~1 sign every 2 hours relative to sunrise (~6h = Sun sign)
        val risingIdx = ((sun.index + hourBranchIndex - 3) % 12 + 12) % 12
        val rising = zodiacSigns[risingIdx]

        val triad = listOf(sun, moon, rising)
        return AstrologyProfile(
            sunSign = sun,
            moonSign = moon,
            risingSign = rising,
            fireCount = triad.count { it.element == "Hỏa" },
            earthCount = triad.count { it.element == "Thổ" },
            airCount = triad.count { it.element == "Khí" },
            waterCount = triad.count { it.element == "Thủy" }
        )
    }

    private fun stripVietnamese(input: String): String {
        val normalized = Normalizer.normalize(input, Normalizer.Form.NFD)
        return normalized.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .replace("đ", "d")
            .replace("Đ", "D")
            .uppercase()
    }

    private fun letterValue(c: Char): Int = when (c) {
        'A', 'J', 'S' -> 1
        'B', 'K', 'T' -> 2
        'C', 'L', 'U' -> 3
        'D', 'M', 'V' -> 4
        'E', 'N', 'W' -> 5
        'F', 'O', 'X' -> 6
        'G', 'P', 'Y' -> 7
        'H', 'Q', 'Z' -> 8
        'I', 'R' -> 9
        else -> 0
    }

    private fun reduceWithKarmic(raw: Int, keepMaster: Boolean = true): Pair<Int, Int?> {
        val karmicSet = setOf(13, 14, 16, 19)
        var detected: Int? = null
        var n = raw
        while (n > 9) {
            if (n in karmicSet && detected == null) detected = n
            if (keepMaster && (n == 11 || n == 22 || n == 33)) break
            n = n.toString().sumOf { it - '0' }
        }
        return n to detected
    }

    private val lifePathMeanings = mapOf(
        1 to "Người Tiên Phong — độc lập, quyết đoán, có sứ mệnh dẫn lối và sáng lập.",
        2 to "Người Hòa Giải — trực giác tinh tế, giàu thấu cảm, thiên phú ngoại giao và chữa lành.",
        3 to "Người Truyền Cảm Hứng — sáng tạo rực rỡ, ngôn từ cuốn hút và năng lượng lạc quan.",
        4 to "Người Kiến Tạo — kỷ luật, thực tế, xây dựng nền móng vững chắc lâu dài.",
        5 to "Người Tự Do — linh hoạt, yêu khám phá, chuyển hóa cuộc đời qua trải nghiệm mới.",
        6 to "Người Nuôi Dưỡng — trách nhiệm, yêu thương gia đình và gu thẩm mỹ hài hòa.",
        7 to "Người Tìm Chân Lý — chiều sâu nội tâm, trực giác triết học và duyên huyền học lớn.",
        8 to "Người Điều Hành — tư duy tài chính, bản lĩnh lớn và bài học cân bằng quyền lực.",
        9 to "Người Nhân Đạo — tầm nhìn rộng lớn, lòng trắc ẩn và sứ mệnh phụng sự cộng đồng.",
        11 to "Số Bậc Thầy 11 — trực giác tâm linh vượt trội, cầu nối giữa nhận thức và cảm hứng.",
        22 to "Số Bậc Thầy 22 — kiến trúc sư của những công trình lớn mang tầm ảnh hưởng rộng.",
        33 to "Số Bậc Thầy 33 — trái tim phụng sự và năng lực chữa lành sâu sắc."
    )

    private val karmicNotes = mapOf(
        13 to "Nợ nghiệp 13/4: Bài học kỷ luật, kiên nhẫn xây dựng lại từ gốc thay vì đi đường tắt.",
        14 to "Nợ nghiệp 14/5: Bài học tiết chế, giữ tự do song hành cùng trách nhiệm và cam kết.",
        16 to "Nợ nghiệp 16/7: Bài học buông bỏ cái tôi và thức tỉnh tâm linh qua biến chuyển sâu.",
        19 to "Nợ nghiệp 19/1: Bài học tự lập đi kèm lòng khiêm nhường và biết đón nhận trợ lực."
    )

    fun calculateNumerology(fullName: String, year: Int, month: Int, day: Int, currentYear: Int): NumerologyReport {
        val rawLifePath = reduceWithKarmic(day).first + reduceWithKarmic(month).first +
            reduceWithKarmic(year.toString().sumOf { it - '0' }).first
        val (lp, lpDebt) = reduceWithKarmic(rawLifePath)

        val clean = stripVietnamese(fullName).filter { it in 'A'..'Z' }
        val vowels = setOf('A', 'E', 'I', 'O', 'U')
        val exprRaw = clean.sumOf { letterValue(it) }
        val soulRaw = clean.filter { it in vowels }.sumOf { letterValue(it) }
        val persRaw = clean.filter { it !in vowels }.sumOf { letterValue(it) }

        val (expr, exprDebt) = reduceWithKarmic(exprRaw)
        val (soul, soulDebt) = reduceWithKarmic(soulRaw)
        val (pers, persDebt) = reduceWithKarmic(persRaw)
        val (bd, bdDebt) = reduceWithKarmic(day, keepMaster = false)
        val (py, _) = reduceWithKarmic(day + month + currentYear.toString().sumOf { it - '0' }, keepMaster = false)

        val debts = listOfNotNull(lpDebt, exprDebt, soulDebt, persDebt, bdDebt).distinct().sorted()
        val digits = "$day$month$year".mapNotNull { it.digitToIntOrNull() }.filter { it in 1..9 }
        val matrix = (1..9).associateWith { d -> digits.count { it == d } }

        val debtText = if (debts.isEmpty()) {
            "Không có chỉ số Nợ Nghiệp chính (13/14/16/19). Hành trình tập trung phát triển thế mạnh vốn có."
        } else {
            debts.joinToString("\n") { "• ${karmicNotes[it]}" }
        }

        return NumerologyReport(
            lifePath = lp,
            expression = expr,
            soulUrge = soul,
            personality = pers,
            personalYear = py,
            birthDayNumber = bd,
            karmicDebts = debts,
            matrixCounts = matrix,
            lifePathMeaning = lifePathMeanings[lp] ?: lifePathMeanings[9].orEmpty(),
            karmicNote = debtText
        )
    }

    val elderFutharkRunes = listOf(
        RuneStone(1, "ᚠ", "Fehu", "Freyr", "Tài lộc, khởi sắc, sinh khí dồi dào.", "Chi tiêu mất kiểm soát, trì trệ vật chất.", "Thịnh vượng, năng lượng khởi đầu"),
        RuneStone(2, "ᚢ", "Uruz", "Freyr", "Sức mạnh thể chất, ý chí vượt giới hạn.", "Mất động lực, phân tán sức lực.", "Sinh lực, dũng khí"),
        RuneStone(3, "ᚦ", "Thurisaz", "Freyr", "Bảo vệ, ranh giới mạnh mẽ, bước ngoặt tỉnh thức.", "Xung đột bốc đồng, chủ quan trước rủi ro.", "Khai phá, hộ mệnh"),
        RuneStone(4, "ᚨ", "Ansuz", "Freyr", "Thông điệp trí tuệ, cảm hứng và người dẫn đường.", "Hiểu lầm giao tiếp, bỏ qua lời khuyên đúng.", "Lời sấm, trí tuệ"),
        RuneStone(5, "ᚱ", "Raidho", "Freyr", "Chuyển động thuận lợi, chuyến đi và đúng nhịp.", "Chậm kế hoạch, đi lệch hướng.", "Hành trình, trật tự"),
        RuneStone(6, "ᚲ", "Kenaz", "Freyr", "Ngọn đuốc soi sáng, sáng tạo và chữa lành.", "Bế tắc ý tưởng, giấu kín cảm xúc.", "Khai sáng, nghệ thuật"),
        RuneStone(7, "ᚷ", "Gebo", "Freyr", "Món quà, sự trao đổi cân bằng và đồng điệu.", "Quà tặng, sự trao đổi cân bằng và đồng điệu.", "Duyên lành, tri ân"),
        RuneStone(8, "ᚹ", "Wunjo", "Freyr", "Niềm vui trọn vẹn, hòa hợp tinh thần.", "Vui chưa tới, mâu thuẫn nhỏ.", "Hân hoan, bình an"),
        RuneStone(9, "ᚺ", "Hagalaz", "Hagal", "Biến cố thanh lọc để nhường chỗ cái mới.", "Biến cố thanh lọc để nhường chỗ cái mới.", "Mưa đá, chuyển hóa"),
        RuneStone(10, "ᚾ", "Nauthiz", "Hagal", "Kiên nhẫn vượt nhu cầu cấp bách, bài học tự chủ.", "Căng thẳng vì nóng vội cưỡng cầu.", "Nghịch cảnh, tôi luyện"),
        RuneStone(11, "ᛁ", "Isa", "Hagal", "Tạm đóng băng, tĩnh lặng quan sát chờ tan băng.", "Tạm đóng băng, tĩnh lặng quan sát chờ tan băng.", "Tĩnh tại, chờ thời"),
        RuneStone(12, "ᛃ", "Jera", "Hagal", "Mùa gặt đúng lúc — gieo gì gặt nấy.", "Mùa gặt đúng lúc — gieo gì gặt nấy.", "Thu hoạch, chu kỳ"),
        RuneStone(13, "ᛇ", "Eihwaz", "Hagal", "Trục kết nối vững bền, bảo hộ qua chuyển hóa.", "Trục kết nối vững bền, bảo hộ qua chuyển hóa.", "Bền bỉ, hộ thân"),
        RuneStone(14, "ᛈ", "Perthro", "Hagal", "Bí ẩn vận mệnh, cơ may bất ngờ hé mở.", "Chưa sẵn sàng đối mặt sự thật ẩn.", "Số phận, trực giác"),
        RuneStone(15, "ᛉ", "Algiz", "Hagal", "Lá chắn tâm linh, trực giác báo hiệu an toàn.", "Lơ là ranh giới năng lượng cá nhân.", "Bảo hộ, cảnh giác"),
        RuneStone(16, "ᛊ", "Sowilo", "Hagal", "Ánh mặt trời chiến thắng, phục hồi mạnh mẽ.", "Ánh mặt trời chiến thắng, phục hồi mạnh mẽ.", "Rạng rỡ, thành công"),
        RuneStone(17, "ᛏ", "Tiwaz", "Tyr", "Danh dự, chính trực, quyết tâm tới cùng.", "Thiếu nhất quán, tranh cãi vô ích.", "Công lý, bản lĩnh"),
        RuneStone(18, "ᛒ", "Berkano", "Tyr", "Sinh sôi, khởi đầu mới mềm mại và an lành.", "Trì hoãn gia đạo hoặc chậm nảy mầm.", "Tái sinh, nuôi dưỡng"),
        RuneStone(19, "ᛖ", "Ehwaz", "Tyr", "Cộng tác ăn ý, tiến bước vững vàng cùng nhau.", "Lệch nhịp giữa hai phía.", "Đồng hành, tin cậy"),
        RuneStone(20, "ᛗ", "Mannaz", "Tyr", "Nhận thức bản thân qua tấm gương cộng đồng.", "Tách biệt quá mức hoặc tự đánh giá thấp.", "Tự tri, kết nối"),
        RuneStone(21, "ᛚ", "Laguz", "Tyr", "Dòng nước trực giác, thích nghi êm ái.", "Hoang mang vì để cảm xúc cuốn trôi.", "Trực giác, dòng chảy"),
        RuneStone(22, "ᛜ", "Ingwaz", "Tyr", "Hạt giống hoàn thiện âm thầm sắp bung nở.", "Hạt giống hoàn thiện âm thầm sắp bung nở.", "Hoàn tất, tiềm năng"),
        RuneStone(23, "ᛞ", "Dagaz", "Tyr", "Bình minh đột phá, xoay chuyển cục diện 180 độ.", "Bình minh đột phá, xoay chuyển cục diện 180 độ.", "Chuyển giao, tỉnh thức"),
        RuneStone(24, "ᛟ", "Othala", "Tyr", "Di sản, gốc rễ gia đình và nền tảng bền vững.", "Bất đồng quan điểm với truyền thống cũ.", "Tổ tiên, mái ấm")
    )

    fun drawRunes(count: Int): List<DrawnRune> {
        val labels = if (count == 1) listOf("Cổ ngữ chỉ dẫn") else listOf("Urd (Quá khứ)", "Verdandi (Hiện tại)", "Skuld (Tương lai)")
        return elderFutharkRunes.shuffled().take(labels.size).mapIndexed { i, rune ->
            val symmetric = rune.name in setOf("Gebo", "Hagalaz", "Isa", "Jera", "Eihwaz", "Sowilo", "Ingwaz", "Dagaz")
            DrawnRune(rune, !symmetric && (0..100).random() < 30, labels[i])
        }
    }
}
