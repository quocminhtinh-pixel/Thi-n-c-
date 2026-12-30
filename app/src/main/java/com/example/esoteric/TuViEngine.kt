package com.example.esoteric

import com.example.data.BirthProfile
import com.example.data.GenderOption

data class TuViStar(
    val name: String,
    val isMain: Boolean,
    val isAuspicious: Boolean,
    val note: String = ""
)

data class TuViPalace(
    val branchIndex: Int, // 0=Ty .. 11=Hoi
    val branchName: String,
    val palaceName: String,
    val isBodyPalace: Boolean,
    val daiVanStartAge: Int,
    val hasTuan: Boolean,
    val hasTriet: Boolean,
    val stars: List<TuViStar>,
    val meaning: String
)

data class TuViChart(
    val profileName: String,
    val lunarInfo: LunarDateInfo,
    val genderLabel: String,
    val amDuongLabel: String,
    val cucName: String,
    val cucNumber: Int,
    val menhBranchIndex: Int,
    val thanBranchIndex: Int,
    val menhChu: String,
    val thanChu: String,
    val palaces: List<TuViPalace> // 12 palaces indexed by branchIndex 0..11
)

/**
 * Vietnamese Tu Vi Dau So chart calculator inspired by traditional Tan Bien rules
 * and open-source doanguyen/lasotuvi placement formulas.
 */
object TuViEngine {
    private val PALACE_NAMES = listOf(
        "Mệnh", "Phụ Mẫu", "Phúc Đức", "Điền Trạch", "Quan Lộc", "Nô Bộc",
        "Thiên Di", "Tật Ách", "Tài Bạch", "Tử Tức", "Phu Thê", "Huynh Đệ"
    )

    private val PALACE_MEANINGS = mapOf(
        "Mệnh" to "Bản chất, khí chất, tư duy và định hướng cuộc đời tổng thể.",
        "Phụ Mẫu" to "Nhân duyên với cha mẹ, người bề trên và nền tảng gia phong.",
        "Phúc Đức" to "Phúc phận tổ tiên, đời sống tinh thần và nội tâm bình an.",
        "Điền Trạch" to "Nhà cửa, bất động sản, môi trường sống và tài sản tích lũy.",
        "Quan Lộc" to "Sự nghiệp, công danh, vị thế xã hội và cách làm việc.",
        "Nô Bộc" to "Bạn bè, cộng sự, cấp dưới và mạng lưới hỗ trợ xã hội.",
        "Thiên Di" to "Môi trường bên ngoài, xuất ngoại, giao tế và vận đi xa.",
        "Tật Ách" to "Sức khỏe thể chất, tinh thần và cách giải ách hóa lành.",
        "Tài Bạch" to "Dòng tiền, năng lực kiếm tiền, quản lý và giữ gìn tài lộc.",
        "Tử Tức" to "Con cái, hậu vận giáo dưỡng và khả năng truyền thừa.",
        "Phu Thê" to "Hôn nhân, nhân duyên tri kỷ và cách tương tác với bạn đời.",
        "Huynh Đệ" to "Anh chị em, đồng trang lứa và người hỗ trợ cận kề."
    )

    private val MENH_CHU = listOf(
        "Tham Lang", "Cự Môn", "Lộc Tồn", "Văn Khúc", "Liêm Trinh", "Vũ Khúc",
        "Phá Quân", "Vũ Khúc", "Liêm Trinh", "Văn Khúc", "Lộc Tồn", "Cự Môn"
    )
    private val THAN_CHU = listOf(
        "Linh Tinh", "Thiên Tướng", "Thiên Lương", "Thiên Đồng", "Văn Xương", "Thiên Cơ",
        "Hỏa Tinh", "Thiên Tướng", "Thiên Lương", "Thiên Đồng", "Văn Xương", "Thiên Cơ"
    )

    // Tu Hoa (Loc, Quyen, Khoa, Ky) by Year Stem 0=Giap .. 9=Quy
    private val TU_HOA = listOf(
        listOf("Liêm Trinh", "Phá Quân", "Vũ Khúc", "Thái Dương"),
        listOf("Thiên Cơ", "Thiên Lương", "Tử Vi", "Thái Âm"),
        listOf("Thiên Đồng", "Thiên Cơ", "Văn Xương", "Liêm Trinh"),
        listOf("Thái Âm", "Thiên Đồng", "Thiên Cơ", "Cự Môn"),
        listOf("Tham Lang", "Thái Âm", "Hữu Bật", "Thiên Cơ"),
        listOf("Vũ Khúc", "Tham Lang", "Thiên Lương", "Văn Khúc"),
        listOf("Thái Dương", "Vũ Khúc", "Thái Âm", "Thiên Đồng"),
        listOf("Cự Môn", "Thái Dương", "Văn Khúc", "Văn Xương"),
        listOf("Thiên Lương", "Tử Vi", "Tả Phụ", "Vũ Khúc"),
        listOf("Phá Quân", "Cự Môn", "Thái Âm", "Tham Lang")
    )

    private fun mod12(v: Int): Int = ((v % 12) + 12) % 12

    private fun cucFromCanAndMenh(yearCan: Int, menhChi: Int): Pair<String, Int> {
        val canPair = (yearCan % 5) + 1 // 1=Giap/Ky .. 5=Mau/Quy
        val chiPair = when (menhChi) {
            0, 1, 6, 7 -> 1 // Ty, Suu, Ngo, Mui
            2, 3, 8, 9 -> 2 // Dan, Mao, Than, Dau
            else -> 3       // Thin, Ty, Tuat, Hoi
        }
        val sum = ((canPair + chiPair - 1) % 5) + 1
        return when (sum) {
            1 -> "Kim Tứ Cục" to 4
            2 -> "Thủy Nhị Cục" to 2
            3 -> "Hỏa Lục Cục" to 6
            4 -> "Thổ Ngũ Cục" to 5
            else -> "Mộc Tam Cục" to 3
        }
    }

    private fun placeTuVi(day: Int, cuc: Int): Int {
        // Traditional formula: find smallest x >= 0 such that (day + x) % cuc == 0
        val rem = day % cuc
        val add = if (rem == 0) 0 else cuc - rem
        val quotient = (day + add) / cuc
        val adjusted = if (add % 2 == 0) quotient + add else quotient - add
        return mod12(2 + adjusted - 1) // starts at Dan (index 2)
    }

    fun calculateChart(profile: BirthProfile): TuViChart {
        val lunar = LunarCalendarEngine.calculateLunarInfo(
            solarDay = profile.birthDay.toInt(),
            solarMonth = profile.birthMonth.toInt(),
            solarYear = profile.birthYear.toInt(),
            hourBranchIndex = profile.birthHourIndex.toInt()
        )
        val month = lunar.lunarMonth
        val day = lunar.lunarDay
        val hour = profile.birthHourIndex.toInt().coerceIn(0, 11)
        val yearCan = lunar.yearCanIndex
        val yearChi = lunar.yearChiIndex
        val gender = GenderOption.fromCode(profile.gender)

        // Cung Menh starts from Dan (2), forward by (month-1), backward by hour
        val menhIdx = mod12(2 + (month - 1) - hour)
        // Cung Than starts from Dan (2), forward by (month-1), forward by hour
        val thanIdx = mod12(2 + (month - 1) + hour)

        val (cucName, cucNum) = cucFromCanAndMenh(yearCan, menhIdx)
        val isYangYear = yearCan % 2 == 0
        val isMale = gender == GenderOption.MALE
        val isClockwise = (isYangYear && isMale) || (!isYangYear && !isMale)
        val amDuongLabel = "${if (isYangYear) "Dương" else "Âm"} ${gender.labelVi}"

        val starsByPalace = Array(12) { mutableListOf<TuViStar>() }

        fun addStar(branch: Int, name: String, isMain: Boolean, isGood: Boolean, note: String = "") {
            starsByPalace[mod12(branch)].add(TuViStar(name, isMain, isGood, note))
        }

        // 14 Main Stars: Tu Vi group
        val tuViPos = placeTuVi(day, cucNum)
        addStar(tuViPos, "Tử Vi", true, true, "Đế tinh, chủ uy quyền & tôn quý")
        addStar(tuViPos - 1, "Thiên Cơ", true, true, "Trí tuệ, mưu lược, linh hoạt")
        addStar(tuViPos - 3, "Thái Dương", true, true, "Quang minh, danh tiếng, dương khí")
        addStar(tuViPos - 4, "Vũ Khúc", true, true, "Tài tinh, quyết đoán, thực tế")
        addStar(tuViPos - 5, "Thiên Đồng", true, true, "Phúc tinh, ôn hòa, nghệ thuật")
        addStar(tuViPos - 8, "Liêm Trinh", true, false, "Liêm chính, đam mê, biến hóa")

        // Thien Phu group (mirrored across Dan-Than axis)
        val thienPhuPos = mod12(4 - tuViPos)
        addStar(thienPhuPos, "Thiên Phủ", true, true, "Kho tàng, ổn định, bao dung")
        addStar(thienPhuPos + 1, "Thái Âm", true, true, "Phú tinh, trực giác, dịu dàng")
        addStar(thienPhuPos + 2, "Tham Lang", true, false, "Đào hoa, đa tài, khát vọng")
        addStar(thienPhuPos + 3, "Cự Môn", true, false, "Khẩu tài, phản biện, sâu sắc")
        addStar(thienPhuPos + 4, "Thiên Tướng", true, true, "Ấn tinh, trung hậu, nâng đỡ")
        addStar(thienPhuPos + 5, "Thiên Lương", true, true, "Thọ tinh, che chở, đạo hạnh")
        addStar(thienPhuPos + 6, "Thất Sát", true, false, "Quyết liệt, tiên phong, bản lĩnh")
        addStar(thienPhuPos + 10, "Phá Quân", true, false, "Đột phá, cải cách, dũng mãnh")

        // Key Auxiliary Stars
        val taPhu = mod12(4 + month - 1)
        val huuBat = mod12(10 - (month - 1))
        val vanXuong = mod12(10 - hour)
        val vanKhuc = mod12(4 + hour)
        addStar(taPhu, "Tả Phụ", false, true, "Quý nhân trợ lực")
        addStar(huuBat, "Hữu Bật", false, true, "Hợp tác hanh thông")
        addStar(vanXuong, "Văn Xương", false, true, "Học vấn, thi cử")
        addStar(vanKhuc, "Văn Khúc", false, true, "Tài hoa, văn chương")

        val locTonMap = listOf(2, 3, 5, 6, 5, 6, 8, 9, 11, 0)
        val locTon = locTonMap[yearCan]
        addStar(locTon, "Lộc Tồn", false, true, "Tài lộc tích tụ")
        addStar(locTon + 1, "Kình Dương", false, false, "Quyết liệt, dễ va chạm")
        addStar(locTon - 1, "Đà La", false, false, "Trì trệ, suy tư sâu")

        val thienMaMap = listOf(2, 11, 8, 5, 2, 11, 8, 5, 2, 11, 8, 5)
        addStar(thienMaMap[yearChi], "Thiên Mã", false, true, "Dịch chuyển, bứt phá")

        val diaKhong = mod12(11 - hour)
        val diaKiep = mod12(11 + hour)
        addStar(diaKhong, "Địa Không", false, false, "Đột biến bất ngờ")
        addStar(diaKiep, "Địa Kiếp", false, false, "Thử thách chuyển hóa")

        val (khoi, viet) = when (yearCan) {
            0, 4, 6 -> 1 to 7
            1, 5 -> 0 to 8
            2, 3 -> 11 to 9
            7 -> 6 to 2
            else -> 3 to 5
        }
        addStar(khoi, "Thiên Khôi", false, true, "Quý nhân nâng đỡ")
        addStar(viet, "Thiên Việt", false, true, "May mắn bất ngờ")

        // Apply Tu Hoa badges to matching stars
        val hoaLabels = listOf("Hóa Lộc", "Hóa Quyền", "Hóa Khoa", "Hóa Kỵ")
        val hoaSet = TU_HOA[yearCan]
        hoaSet.forEachIndexed { hIdx, starName ->
            for (p in 0 until 12) {
                if (starsByPalace[p].any { it.name == starName }) {
                    addStar(p, hoaLabels[hIdx], false, hIdx != 3, "Gắn với sao $starName")
                }
            }
        }

        // Triet & Tuan positions
        val trietPair = when (yearCan % 5) {
            0 -> setOf(8, 9)   // Than, Dau
            1 -> setOf(6, 7)   // Ngo, Mui
            2 -> setOf(4, 5)   // Thin, Ty
            3 -> setOf(2, 3)   // Dan, Mao
            else -> setOf(0, 1) // Ty, Suu
        }
        val tuanStart = mod12(yearChi - yearCan - 2)
        val tuanPair = setOf(tuanStart, mod12(tuanStart + 1))

        val palaces = (0 until 12).map { branchIdx ->
            val offsetFromMenh = mod12(branchIdx - menhIdx)
            val palaceName = PALACE_NAMES[offsetFromMenh]
            val dvOffset = if (isClockwise) offsetFromMenh else mod12(-offsetFromMenh)
            val daiVanStart = cucNum + dvOffset * 10

            TuViPalace(
                branchIndex = branchIdx,
                branchName = LunarCalendarEngine.CHI[branchIdx],
                palaceName = palaceName,
                isBodyPalace = branchIdx == thanIdx,
                daiVanStartAge = daiVanStart,
                hasTuan = branchIdx in tuanPair,
                hasTriet = branchIdx in trietPair,
                stars = starsByPalace[branchIdx].sortedByDescending { it.isMain },
                meaning = PALACE_MEANINGS[palaceName].orEmpty()
            )
        }

        return TuViChart(
            profileName = profile.displayName.ifBlank { "Bản mệnh" },
            lunarInfo = lunar,
            genderLabel = gender.labelVi,
            amDuongLabel = amDuongLabel,
            cucName = cucName,
            cucNumber = cucNum,
            menhBranchIndex = menhIdx,
            thanBranchIndex = thanIdx,
            menhChu = MENH_CHU[yearChi],
            thanChu = THAN_CHU[yearChi],
            palaces = palaces
        )
    }
}
