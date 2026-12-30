package com.example.esoteric

import com.example.data.BirthProfile
import com.example.data.GenderOption

data class BatTuPillar(
    val title: String,
    val can: String,
    val chi: String,
    val canElement: String,
    val chiElement: String
)

data class BatTuReport(
    val pillars: List<BatTuPillar>,
    val dayMaster: String,
    val dayMasterElement: String,
    val elementCounts: Map<String, Int>,
    val strongestElement: String,
    val weakestElement: String,
    val dungThanSuggestion: String,
    val summary: String
)

data class CanXuongReport(
    val totalChi: Int, // 1 lượng = 10 chỉ
    val luong: Int,
    val chi: Int,
    val tier: String,
    val verse: String,
    val interpretation: String
)

data class FengShuiDirection(
    val direction: String,
    val star: String,
    val isGood: Boolean,
    val meaning: String
)

data class FengShuiReport(
    val kuaNumber: Int,
    val cungPhi: String,
    val group: String, // Đông Tứ Mệnh / Tây Tứ Mệnh
    val luckyColors: String,
    val luckyNumbers: String,
    val directions: List<FengShuiDirection>
)

data class XamStick(
    val number: Int,
    val grade: String, // Thượng Thượng, Thượng Cát, Trung Cát, Trung Bình, Hạ Hạ
    val title: String,
    val poem: String,
    val love: String,
    val career: String,
    val wealth: String,
    val health: String
)

data class CompatibilityReport(
    val personA: String,
    val personB: String,
    val score: Int,
    val level: String,
    val animalRelation: String,
    val elementRelation: String,
    val loveNote: String,
    val businessNote: String
)

data class DreamEntry(
    val keyword: String,
    val omen: String,
    val meaning: String,
    val luckyNumbers: String
)

/**
 * Comprehensive Eastern divination & metaphysics suite:
 * - Bat Tu Tu Tru (Four Pillars)
 * - Can Xuong Tinh So (Bone Weight)
 * - Bat Trach Phong Thuy (Kua Number & 8 Directions)
 * - Xin Xam Quan Am (Fortune Sticks)
 * - Xem Tuoi Hop / Xung (Tam Hop, Luc Hop, Tu Hanh Xung, Nap Am)
 * - So Mo (Vietnamese Dream Dictionary)
 */
object EasternSystemsEngine {
    private val canElement = mapOf(
        "Giáp" to "Mộc", "Ất" to "Mộc",
        "Bính" to "Hỏa", "Đinh" to "Hỏa",
        "Mậu" to "Thổ", "Kỷ" to "Thổ",
        "Canh" to "Kim", "Tân" to "Kim",
        "Nhâm" to "Thủy", "Quý" to "Thủy"
    )
    private val chiElement = mapOf(
        "Tý" to "Thủy", "Hợi" to "Thủy",
        "Dần" to "Mộc", "Mão" to "Mộc",
        "Tỵ" to "Hỏa", "Ngọ" to "Hỏa",
        "Thân" to "Kim", "Dậu" to "Kim",
        "Thìn" to "Thổ", "Tuất" to "Thổ", "Sửu" to "Thổ", "Mùi" to "Thổ"
    )

    private val supports = mapOf(
        "Mộc" to "Thủy", "Hỏa" to "Mộc", "Thổ" to "Hỏa", "Kim" to "Thổ", "Thủy" to "Kim"
    )
    private val generates = mapOf(
        "Mộc" to "Hỏa", "Hỏa" to "Thổ", "Thổ" to "Kim", "Kim" to "Thủy", "Thủy" to "Mộc"
    )
    private val overcomes = mapOf(
        "Mộc" to "Thổ", "Thổ" to "Thủy", "Thủy" to "Hỏa", "Hỏa" to "Kim", "Kim" to "Mộc"
    )

    fun calculateBatTu(profile: BirthProfile): BatTuReport {
        val lunar = LunarCalendarEngine.calculateLunarInfo(
            profile.birthDay.toInt(),
            profile.birthMonth.toInt(),
            profile.birthYear.toInt(),
            profile.birthHourIndex.toInt()
        )
        val pillars = listOf(
            BatTuPillar("Năm", lunar.yearCan, lunar.yearChi, canElement[lunar.yearCan] ?: "Mộc", chiElement[lunar.yearChi] ?: "Thủy"),
            BatTuPillar("Tháng", lunar.monthCan, lunar.monthChi, canElement[lunar.monthCan] ?: "Mộc", chiElement[lunar.monthChi] ?: "Thủy"),
            BatTuPillar("Ngày", lunar.dayCan, lunar.dayChi, canElement[lunar.dayCan] ?: "Mộc", chiElement[lunar.dayChi] ?: "Thủy"),
            BatTuPillar("Giờ", lunar.hourCan, lunar.hourChi, canElement[lunar.hourCan] ?: "Mộc", chiElement[lunar.hourChi] ?: "Thủy")
        )
        val elements = listOf("Kim", "Mộc", "Thủy", "Hỏa", "Thổ")
        val counts = elements.associateWith { el ->
            pillars.sumOf { p -> (if (p.canElement == el) 1 else 0) + (if (p.chiElement == el) 1 else 0) }
        }
        val dayMasterEl = canElement[lunar.dayCan] ?: "Mộc"
        val strongest = counts.maxByOrNull { it.value }?.key ?: dayMasterEl
        val weakest = counts.minByOrNull { it.value }?.key ?: "Thủy"
        val dungThan = if ((counts[dayMasterEl] ?: 0) >= 3) {
            generates[dayMasterEl] ?: weakest
        } else {
            supports[dayMasterEl] ?: weakest
        }

        val summary = "Nhật Chủ ${lunar.dayCan} ($dayMasterEl) sinh vào tháng ${lunar.monthChi} (${chiElement[lunar.monthChi]}). " +
            "Hành $strongest đang vượng nhất, hành $weakest cần bồi bổ. Dụng thần gợi ý là hành $dungThan để cân bằng khí cục."

        return BatTuReport(
            pillars = pillars,
            dayMaster = lunar.dayCan,
            dayMasterElement = dayMasterEl,
            elementCounts = counts,
            strongestElement = strongest,
            weakestElement = weakest,
            dungThanSuggestion = "Hành $dungThan (bổ sung màu sắc, phương hướng và thói quen thuộc $dungThan)",
            summary = summary
        )
    }

    // Authentic classic bone-weight lookup tables (in chi = 0.1 luong)
    private val yearWeights = intArrayOf(
        12, 9, 6, 7, 12, 5, 9, 8, 7, 8, 15, 9, // Giap Ty .. At Hoi (cycle of 60 mod)
        16, 8, 8, 19, 12, 6, 8, 7, 5, 15, 6, 16,
        15, 7, 9, 12, 10, 7, 15, 6, 5, 14, 14, 9,
        7, 7, 9, 12, 8, 7, 13, 5, 14, 5, 9, 17,
        5, 7, 12, 8, 8, 6, 19, 6, 8, 16, 10, 7
    )
    private val monthWeights = intArrayOf(6, 7, 18, 9, 5, 16, 9, 15, 18, 8, 9, 5)
    private val dayWeights = intArrayOf(
        5, 10, 8, 15, 16, 15, 8, 16, 8, 16,
        9, 17, 8, 17, 10, 8, 9, 18, 5, 15,
        10, 9, 8, 9, 15, 18, 7, 8, 16, 6
    )
    private val hourWeights = intArrayOf(16, 6, 7, 10, 9, 16, 10, 8, 8, 9, 6, 6)

    fun calculateCanXuong(profile: BirthProfile): CanXuongReport {
        val lunar = LunarCalendarEngine.calculateLunarInfo(
            profile.birthDay.toInt(),
            profile.birthMonth.toInt(),
            profile.birthYear.toInt(),
            profile.birthHourIndex.toInt()
        )
        val idx60 = LunarCalendarEngine.sexagenaryIndex(lunar.yearCanIndex, lunar.yearChiIndex)
        val total = yearWeights[idx60 % 60] +
            monthWeights[(lunar.lunarMonth - 1).coerceIn(0, 11)] +
            dayWeights[(lunar.lunarDay - 1).coerceIn(0, 29)] +
            hourWeights[profile.birthHourIndex.toInt().coerceIn(0, 11)]
        val luong = total / 10
        val chi = total % 10

        val (tier, verse, interp) = when {
            total >= 55 -> Triple(
                "Đại Quý Phú Túc",
                "Phúc lộc song toàn, áo gấm về làng, hậu vận vinh hoa vững bền.",
                "Mệnh cục dày dặn, dễ nắm vai trò lãnh đạo và tích lũy sản nghiệp lớn nếu giữ tâm chính trực."
            )
            total >= 45 -> Triple(
                "Thượng Cách Hanh Thông",
                "Trung vận khai hoa, quý nhân nâng đỡ, gia đạo ấm êm sung túc.",
                "Dù tuổi trẻ có lúc tự lực vất vả, càng trưởng thành tài lộc và uy tín càng rạng rỡ."
            )
            total >= 35 -> Triple(
                "Trung Bình Vững Chãi",
                "Tự thân lập nghiệp, trước khó sau thuận, hậu vận an nhàn tự tại.",
                "Sự bền bỉ và kỹ năng chuyên môn là chìa khóa mở ra cuộc sống ổn định, sung túc dần theo năm tháng."
            )
            else -> Triple(
                "Lập Thân Qua Rèn Giũa",
                "Đức năng thắng số, kiên tâm tích phước sẽ xoay chuyển càng về sau càng sáng.",
                "Hành trình đòi hỏi sự học hỏi và tiết chế; tu dưỡng phúc đức, kết nối quý nhân giúp hóa giải trắc trở."
            )
        }
        return CanXuongReport(total, luong, chi, tier, verse, interp)
    }

    fun calculateFengShui(birthYear: Int, gender: GenderOption): FengShuiReport {
        val lastTwo = birthYear.toString().takeLast(2).sumOf { it - '0' }
        val r = ((lastTwo - 1) % 9) + 1
        val kuaRaw = if (gender == GenderOption.MALE) {
            if (birthYear < 2000) (10 - r) else (9 - r)
        } else {
            if (birthYear < 2000) (5 + r) else (6 + r)
        }
        var kua = ((kuaRaw - 1) % 9 + 9) % 9 + 1
        if (kua == 5) kua = if (gender == GenderOption.MALE) 2 else 8

        val (cungPhi, isEast, colors, nums, goodDirs, badDirs) = when (kua) {
            1 -> Sextuple("Khảm (Thủy)", true, "Trắng, bạc, xanh dương, đen", "1, 6, 7",
                listOf("Đông Nam" to "Sinh Khí", "Đông" to "Thiên Y", "Nam" to "Diên Niên", "Bắc" to "Phục Vị"),
                listOf("Tây Nam" to "Tuyệt Mệnh", "Đông Bắc" to "Ngũ Quỷ", "Tây Bắc" to "Lục Sát", "Tây" to "Họa Hại"))
            2 -> Sextuple("Khôn (Thổ)", false, "Đỏ, hồng, tím, vàng, nâu", "2, 5, 8, 9",
                listOf("Đông Bắc" to "Sinh Khí", "Tây" to "Thiên Y", "Tây Bắc" to "Diên Niên", "Tây Nam" to "Phục Vị"),
                listOf("Bắc" to "Tuyệt Mệnh", "Đông Nam" to "Ngũ Quỷ", "Nam" to "Lục Sát", "Đông" to "Họa Hại"))
            3 -> Sextuple("Chấn (Mộc)", true, "Xanh dương, đen, xanh lục", "1, 3, 4",
                listOf("Nam" to "Sinh Khí", "Bắc" to "Thiên Y", "Đông Nam" to "Diên Niên", "Đông" to "Phục Vị"),
                listOf("Tây" to "Tuyệt Mệnh", "Tây Bắc" to "Ngũ Quỷ", "Đông Bắc" to "Lục Sát", "Tây Nam" to "Họa Hại"))
            4 -> Sextuple("Tốn (Mộc)", true, "Xanh dương, đen, xanh lục", "1, 3, 4",
                listOf("Bắc" to "Sinh Khí", "Nam" to "Thiên Y", "Đông" to "Diên Niên", "Đông Nam" to "Phục Vị"),
                listOf("Đông Bắc" to "Tuyệt Mệnh", "Tây Nam" to "Ngũ Quỷ", "Tây" to "Lục Sát", "Tây Bắc" to "Họa Hại"))
            6 -> Sextuple("Càn (Kim)", false, "Vàng, nâu, trắng, bạc", "2, 5, 6, 7, 8",
                listOf("Tây" to "Sinh Khí", "Đông Bắc" to "Thiên Y", "Tây Nam" to "Diên Niên", "Tây Bắc" to "Phục Vị"),
                listOf("Nam" to "Tuyệt Mệnh", "Đông" to "Ngũ Quỷ", "Bắc" to "Lục Sát", "Đông Nam" to "Họa Hại"))
            7 -> Sextuple("Đoài (Kim)", false, "Vàng, nâu, trắng, ánh kim", "2, 6, 7, 8",
                listOf("Tây Bắc" to "Sinh Khí", "Tây Nam" to "Thiên Y", "Đông Bắc" to "Diên Niên", "Tây" to "Phục Vị"),
                listOf("Đông" to "Tuyệt Mệnh", "Nam" to "Ngũ Quỷ", "Đông Nam" to "Lục Sát", "Bắc" to "Họa Hại"))
            8 -> Sextuple("Cấn (Thổ)", false, "Đỏ, hồng, cam, vàng đất", "2, 5, 8, 9",
                listOf("Tây Nam" to "Sinh Khí", "Tây Bắc" to "Thiên Y", "Tây" to "Diên Niên", "Đông Bắc" to "Phục Vị"),
                listOf("Đông Nam" to "Tuyệt Mệnh", "Bắc" to "Ngũ Quỷ", "Đông" to "Lục Sát", "Nam" to "Họa Hại"))
            else -> Sextuple("Ly (Hỏa)", true, "Xanh lục, đỏ, hồng, tím", "3, 4, 9",
                listOf("Đông" to "Sinh Khí", "Đông Nam" to "Thiên Y", "Bắc" to "Diên Niên", "Nam" to "Phục Vị"),
                listOf("Tây Bắc" to "Tuyệt Mệnh", "Tây" to "Ngũ Quỷ", "Tây Nam" to "Lục Sát", "Đông Bắc" to "Họa Hại"))
        }

        val starMeaning = mapOf(
            "Sinh Khí" to "Thu hút tài lộc, thăng tiến & sinh lực mạnh nhất",
            "Thiên Y" to "Cải thiện sức khỏe, gặp quý nhân che chở",
            "Diên Niên" to "Củng cố tình cảm, hôn nhân & quan hệ bền lâu",
            "Phục Vị" to "An tĩnh tinh thần, thi cử & tích lũy nội lực",
            "Tuyệt Mệnh" to "Tránh đặt cửa chính hoặc đầu giường hướng này",
            "Ngũ Quỷ" to "Dễ phát sinh tranh cãi, thất thoát ngoài ý muốn",
            "Lục Sát" to "Cần hóa giải để tránh xáo trộn tình cảm",
            "Họa Hại" to "Dễ gặp thị phi nhỏ hoặc trục trặc giấy tờ"
        )
        val dirs = goodDirs.map { FengShuiDirection(it.first, it.second, true, starMeaning[it.second].orEmpty()) } +
            badDirs.map { FengShuiDirection(it.first, it.second, false, starMeaning[it.second].orEmpty()) }

        return FengShuiReport(kua, cungPhi, if (isEast) "Đông Tứ Mệnh" else "Tây Tứ Mệnh", colors, nums, dirs)
    }

    private data class Sextuple<A, B, C, D, E, F>(val a: A, val b: B, val c: C, val d: D, val e: E, val f: F)

    val xamDeck = listOf(
        XamStick(1, "Thượng Thượng", "Khởi Nguyên Hanh Thông", "Hán Cao Tổ đăng cơ, mây tạnh trời quang.", "Nhân duyên viên mãn, người thương chân thành.", "Thời cơ mở ra, mạnh dạn tiến bước.", "Tài lộc vượng phát từ nhiều phía.", "Thân tâm an lạc, bệnh cũ chóng lành."),
        XamStick(6, "Trung Cát", "Ngọc Ẩn Chờ Thời", "Ngọc sáng còn nằm trong đá quý.", "Chậm mà chắc, đừng vội ép duyên.", "Kiên nhẫn trau dồi sẽ gặp tri âm trọng dụng.", "Giữ vốn vững chắc, chưa nên đầu tư mạo hiểm.", "Nghỉ ngơi điều độ, bớt lo nghĩ."),
        XamStick(12, "Thượng Cát", "Gặp Quý Nhân Độ", "Thuyền qua ghềnh dữ gặp gió xuôi buồm.", "Người cũ hoặc duyên mới mang lại bình yên.", "Có cấp trên hoặc đồng nghiệp tốt nâng đỡ.", "Có tin vui tài chính từ phương xa.", "Bình an, tinh thần phấn chấn."),
        XamStick(18, "Thượng Thượng", "Vân Khai Kiến Nguyệt", "Mây tan trăng sáng chiếu khắp muôn phương.", "Hóa giải hiểu lầm, tình cảm càng thêm sâu.", "Sự nghiệp rạng danh, thi cử đỗ đạt.", "Lợi nhuận bất ngờ, thu hoạch lớn.", "Khí huyết lưu thông, sức khỏe dồi dào."),
        XamStick(24, "Trung Bình", "Xuân Vãn Hoa Trì", "Hoa nở muộn giữa cuối xuân nhưng hương vẫn ngát.", "Nên lắng nghe cảm xúc thật của đối phương.", "Đang ở giai đoạn tích lũy, sắp chuyển nhịp.", "Chi tiêu có chừng mực thì không thiếu.", "Chú ý giấc ngủ và hệ tiêu hóa."),
        XamStick(31, "Thượng Cát", "Đông Phong Đắc Ý", "Gió đông thổi tới, cây khô đâm chồi lộc biếc.", "Hôn sự thuận lợi, gia đạo đón tin vui.", "Khởi sắc rõ rệt sau thời gian chờ đợi.", "Làm ăn thuận lợi, đối tác uy tín.", "Sức sống hồi phục rõ rệt."),
        XamStick(38, "Hạ Hạ", "Tĩnh Thủ An Thân", "Trời giông chưa tạnh, ẩn mình giữ đức chờ quang.", "Tránh tranh luận lúc nóng giận kẻo rạn nứt.", "Giữ vị trí hiện tại, chưa nên nhảy việc gấp.", "Đề phòng mất mát, tránh vay mượn bảo lãnh.", "Quan tâm sức khỏe, giữ tâm bình tĩnh."),
        XamStick(45, "Thượng Cát", "Phúc Tinh Cao Chiếu", "Sao phúc soi đường, thiện tâm ắt gặp lành.", "Người có duyên phận tự khắc tìm tới nhau.", "Mọi khó khăn đều tìm được hướng tháo gỡ.", "Tích đức hành thiện giúp tài lộc bền lâu.", "Bình an vô sự."),
        XamStick(52, "Trung Cát", "Đạp Tuyết Tầm Mai", "Đi qua mùa đông lạnh lẽo sẽ gặp cành mai đầu xuân.", "Nỗ lực bền bỉ sẽ chạm tới trái tim người ấy.", "Kiên trì thêm một chặng ngắn nữa sẽ thấy kết quả.", "Tiền vào chậm nhưng chắc chắn.", "Giữ ấm và vận động nhẹ nhàng."),
        XamStick(60, "Thượng Thượng", "Kim Bảng Đề Danh", "Bảng vàng xướng tên, phúc lộc đủ đầy.", "Đồng tâm hiệp lực, hạnh phúc dài lâu.", "Thăng tiến, ký kết hợp đồng lớn thuận lợi.", "Đắc tài đắc lộc, kế hoạch thành công.", "Sức khỏe sung mãn."),
        XamStick(72, "Trung Bình", "Thủy Ba Bất Định", "Mặt nước gợn sóng, cần vững tay chèo.", "Cần minh bạch kỳ vọng với nhau.", "Chớ nghe lời đồn mà xao nhãng mục tiêu.", "Cân nhắc kỹ trước mọi giao dịch lớn.", "Giảm căng thẳng, thiền tĩnh tâm."),
        XamStick(88, "Thượng Cát", "Song Hỷ Lâm Môn", "Hai tin vui nối tiếp gõ cửa mái nhà.", "Tình duyên ngọt ngào, dễ có bước tiến mới.", "Thành tựu kép trong học tập và công việc.", "Lộc bất ngờ từ công sức cũ.", "An khang thịnh vượng."),
        XamStick(95, "Trung Cát", "Lạc Hoa Hữu Ý", "Hoa rơi có ý, nước chảy vô tình nhưng nhân duyên tròn đầy.", "Mở lòng với điều mới thay vì tiếc quá khứ.", "Đổi góc nhìn sẽ mở ra cánh cửa tốt hơn.", "Ổn định, tránh chạy theo phong trào.", "Tâm an thì thân khỏe."),
        XamStick(100, "Thượng Thượng", "Viên Mãn Cát Tường", "Trăm sự trọn vẹn, trời đất chứng giám lòng thành.", "Hòa hợp trăm năm, tâm đầu ý hợp.", "Vận khí hưng thịnh, mọi dự định đều thuận.", "Phú quý song toàn.", "An nhiên trường thọ.")
    )

    fun drawXam(): XamStick = xamDeck.random()

    fun calculateCompatibility(yearA: Int, yearB: Int): CompatibilityReport {
        val lA = LunarCalendarEngine.calculateLunarInfo(15, 6, yearA)
        val lB = LunarCalendarEngine.calculateLunarInfo(15, 6, yearB)

        val lucHop = setOf(setOf(0, 1), setOf(2, 11), setOf(3, 10), setOf(4, 9), setOf(5, 8), setOf(6, 7))
        val tamHop = listOf(setOf(8, 0, 4), setOf(2, 6, 10), setOf(5, 9, 1), setOf(11, 3, 7))
        val tuHanhXung = listOf(setOf(0, 6), setOf(3, 9), setOf(2, 8), setOf(5, 11), setOf(4, 10), setOf(1, 7))
        val pair = setOf(lA.yearChiIndex, lB.yearChiIndex)

        val (animalScore, animalLabel) = when {
            lA.yearChiIndex == lB.yearChiIndex -> 76 to "Đồng Tuổi (${lA.yearChi} – ${lB.yearChi})"
            pair in lucHop -> 94 to "Lục Hợp cát lành (${lA.yearChi} – ${lB.yearChi})"
            tamHop.any { pair.all { idx -> idx in it } } -> 90 to "Tam Hợp tương trợ (${lA.yearChi} – ${lB.yearChi})"
            tuHanhXung.any { pair == it } -> 48 to "Lục Xung cần nhường nhịn (${lA.yearChi} – ${lB.yearChi})"
            else -> 72 to "Bình hòa (${lA.yearChi} – ${lB.yearChi})"
        }

        val (elScore, elLabel) = when {
            lA.element == lB.element -> 82 to "Đồng hành ${lA.element}"
            generates[lA.element] == lB.element -> 95 to "${lA.element} sinh ${lB.element} (Rất hợp)"
            generates[lB.element] == lA.element -> 92 to "${lB.element} sinh ${lA.element} (Tương sinh)"
            overcomes[lA.element] == lB.element || overcomes[lB.element] == lA.element -> 52 to "${lA.element} – ${lB.element} (Tương khắc nhẹ)"
            else -> 74 to "Hòa hợp (${lA.element} – ${lB.element})"
        }

        val total = (animalScore * 0.55 + elScore * 0.45).toInt().coerceIn(30, 99)
        val level = when {
            total >= 86 -> "Thiên Tác Chi Hợp"
            total >= 75 -> "Tốt Đẹp & Bền Vững"
            total >= 62 -> "Trung Bình Khá – Cần Thấu Hiểu"
            else -> "Thử Thách – Học Bao Dung"
        }
        return CompatibilityReport(
            personA = "${lA.yearCanChi} (${lA.napAm})",
            personB = "${lB.yearCanChi} (${lB.napAm})",
            score = total,
            level = level,
            animalRelation = animalLabel,
            elementRelation = elLabel,
            loveNote = if (total >= 75) "Dễ cảm thông, nâng đỡ tinh thần và xây dựng mái ấm lâu dài." else "Nên tôn trọng không gian riêng và tránh tranh thắng thua khi bất đồng.",
            businessNote = if (total >= 72) "Phối hợp công việc ăn ý, bổ trợ thế mạnh rõ ràng." else "Nên phân định rành mạch vai trò và tài chính bằng văn bản."
        )
    }

    val dreamDictionary = listOf(
        DreamEntry("Rắn", "Chuyển hóa", "Điềm báo trực giác mạnh, thay đổi công việc hoặc tài lộc bất ngờ (nếu rắn không cắn).", "32, 42, 72"),
        DreamEntry("Nước trong / Sông lớn", "Đại Cát", "Cảm xúc thanh lọc, dòng chảy tài lộc và cơ hội đang khai thông.", "16, 61, 89"),
        DreamEntry("Rụng răng", "Thận trọng", "Tâm lý lo âu về lời nói, thay đổi hình ảnh hoặc cần chăm lo sức khỏe người thân.", "31, 50, 62"),
        DreamEntry("Bay trên trời", "Cát", "Khao khát tự do, sắp vượt qua rào cản cũ để thăng tiến.", "09, 25, 88"),
        DreamEntry("Vàng / Tiền bạc", "Cát", "Ghi nhận nỗ lực, cơ hội tài chính hoặc giá trị bản thân đang tăng lên.", "15, 52, 79"),
        DreamEntry("Người đã khuất", "Tâm linh", "Ký ức sâu kín hoặc lời nhắc chăm sóc gia đạo, làm việc thiện hồi hướng.", "04, 29, 90"),
        DreamEntry("Cháy nhà / Lửa lớn", "Chuyển hóa", "Bùng nổ năng lượng mới; trong dân gian thường báo vận đổi chiều sáng sủa.", "07, 27, 87"),
        DreamEntry("Mèo", "Linh cảm", "Hãy lắng nghe trực giác, giữ kín kế hoạch riêng và quan sát mối quan hệ gần.", "18, 58, 98"),
        DreamEntry("Rồng", "Đại Cát", "Điềm đại cát: quý nhân phù trợ, bước tiến lớn về danh vọng.", "10, 50, 90"),
        DreamEntry("Bị rượt đuổi", "Nhắc nhở", "Bạn đang né tránh một quyết định hoặc áp lực nào đó trong đời thực.", "12, 34, 65"),
        DreamEntry("Hoa sen", "Tâm linh", "Bình an nội tâm, thanh lọc nghiệp cũ và gặp duyên lành.", "01, 44, 99"),
        DreamEntry("Đám cưới", "Trung tính", "Một cam kết, hợp đồng hoặc sự chuyển sang giai đoạn mới của cuộc sống.", "02, 26, 70")
    )
}
