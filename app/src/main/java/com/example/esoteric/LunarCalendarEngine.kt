package com.example.esoteric

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

data class LunarDateInfo(
    val lunarDay: Int,
    val lunarMonth: Int,
    val lunarYear: Int,
    val isLeapMonth: Boolean,
    val julianDay: Int,
    val yearCan: String,
    val yearChi: String,
    val yearCanIndex: Int,
    val yearChiIndex: Int,
    val monthCan: String,
    val monthChi: String,
    val dayCan: String,
    val dayChi: String,
    val hourCan: String,
    val hourChi: String,
    val napAm: String,
    val zodiacAnimal: String,
    val element: String,
    val solarTerm: String,
    val moonPhaseName: String,
    val moonIlluminationPct: Int
) {
    val yearCanChi: String get() = "$yearCan $yearChi"
    val monthCanChi: String get() = "$monthCan $monthChi"
    val dayCanChi: String get() = "$dayCan $dayChi"
    val hourCanChi: String get() = "$hourCan $hourChi"
    val lunarDisplay: String
        get() = "$lunarDay/$lunarMonth${if (isLeapMonth) " (nhuận)" else ""}/$lunarYear"
}

/**
 * Vietnamese Lunar Calendar engine implementing Dr. Ho Ngoc Duc's astronomical algorithm (GMT+7),
 * Can Chi (Four Pillars), 24 Solar Terms, Nap Am Luc Thap Hoa Giap, and Moon Phase illumination.
 */
object LunarCalendarEngine {
    val CAN = listOf("Giáp", "Ất", "Bính", "Đinh", "Mậu", "Kỷ", "Canh", "Tân", "Nhâm", "Quý")
    val CHI = listOf("Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ", "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi")
    val CON_GIAP = listOf(
        "Chuột (Tý)", "Trâu (Sửu)", "Hổ (Dần)", "Mèo (Mão)",
        "Rồng (Thìn)", "Rắn (Tỵ)", "Ngựa (Ngọ)", "Dê (Mùi)",
        "Khỉ (Thân)", "Gà (Dậu)", "Chó (Tuất)", "Lợn (Hợi)"
    )
    val HOUR_RANGES = listOf(
        "Tý (23:00–00:59)", "Sửu (01:00–02:59)", "Dần (03:00–04:59)", "Mão (05:00–06:59)",
        "Thìn (07:00–08:59)", "Tỵ (09:00–10:59)", "Ngọ (11:00–12:59)", "Mùi (13:00–14:59)",
        "Thân (15:00–16:59)", "Dậu (17:00–18:59)", "Tuất (19:00–20:59)", "Hợi (21:00–22:59)"
    )

    private val SOLAR_TERMS = listOf(
        "Xuân Phân", "Thanh Minh", "Cốc Vũ", "Lập Hạ", "Tiểu Mãn", "Mang Chủng",
        "Hạ Chí", "Tiểu Thử", "Đại Thử", "Lập Thu", "Xử Thử", "Bạch Lộ",
        "Thu Phân", "Hàn Lộ", "Sương Giáng", "Lập Đông", "Tiểu Tuyết", "Đại Tuyết",
        "Đông Chí", "Tiểu Hàn", "Đại Hàn", "Lập Xuân", "Vũ Thủy", "Kinh Trập"
    )

    private val NAP_AM_30 = listOf(
        "Hải Trung Kim" to "Kim", "Lư Trung Hỏa" to "Hỏa", "Đại Lâm Mộc" to "Mộc",
        "Lộ Bàng Thổ" to "Thổ", "Kiếm Phong Kim" to "Kim", "Sơn Đầu Hỏa" to "Hỏa",
        "Giản Hạ Thủy" to "Thủy", "Thành Đầu Thổ" to "Thổ", "Bạch Lạp Kim" to "Kim",
        "Dương Liễu Mộc" to "Mộc", "Tuyền Trung Thủy" to "Thủy", "Ốc Thượng Thổ" to "Thổ",
        "Tích Lịch Hỏa" to "Hỏa", "Tùng Bách Mộc" to "Mộc", "Trường Lưu Thủy" to "Thủy",
        "Sa Trung Kim" to "Kim", "Sơn Hạ Hỏa" to "Hỏa", "Bình Địa Mộc" to "Mộc",
        "Bích Thượng Thổ" to "Thổ", "Kim Bạch Kim" to "Kim", "Phú Đăng Hỏa" to "Hỏa",
        "Thiên Hà Thủy" to "Thủy", "Đại Trạch Thổ" to "Thổ", "Thoa Xuyến Kim" to "Kim",
        "Tang Đố Mộc" to "Mộc", "Đại Khê Thủy" to "Thủy", "Sa Trung Thổ" to "Thổ",
        "Thiên Thượng Hỏa" to "Hỏa", "Thạch Lựu Mộc" to "Mộc", "Đại Hải Thủy" to "Thủy"
    )

    fun jdFromDate(dd: Int, mm: Int, yy: Int): Int {
        val a = floor((14 - mm) / 12.0).toInt()
        val y = yy + 4800 - a
        val m = mm + 12 * a - 3
        var jd = dd + floor((153 * m + 2) / 5.0).toInt() + 365 * y +
            floor(y / 4.0).toInt() - floor(y / 100.0).toInt() + floor(y / 400.0).toInt() - 32045
        if (jd < 2299161) {
            jd = dd + floor((153 * m + 2) / 5.0).toInt() + 365 * y + floor(y / 4.0).toInt() - 32083
        }
        return jd
    }

    private fun newMoon(k: Int): Double {
        val t = k / 1236.85
        val t2 = t * t
        val t3 = t2 * t
        val dr = PI / 180.0
        var jd1 = 2415020.75933 + 29.53058868 * k + 0.0001178 * t2 - 0.000000155 * t3
        jd1 += 0.00033 * sin((166.56 + 132.87 * t - 0.009173 * t2) * dr)
        val m = 359.2242 + 29.10535608 * k - 0.0000333 * t2 - 0.00000347 * t3
        val mpr = 306.0253 + 385.81691806 * k + 0.0107306 * t2 + 0.00001236 * t3
        val f = 21.2964 + 390.67050646 * k - 0.0016528 * t2 - 0.00000239 * t3
        var c1 = (0.1734 - 0.000393 * t) * sin(m * dr) + 0.0021 * sin(2 * dr * m)
        c1 = c1 - 0.4068 * sin(mpr * dr) + 0.0161 * sin(dr * 2 * mpr)
        c1 -= 0.0004 * sin(dr * 3 * mpr)
        c1 = c1 + 0.0104 * sin(dr * 2 * f) - 0.0051 * sin(dr * (m + mpr))
        c1 = c1 - 0.0074 * sin(dr * (m - mpr)) + 0.0004 * sin(dr * (2 * f + m))
        c1 = c1 - 0.0004 * sin(dr * (2 * f - m)) - 0.0006 * sin(dr * (2 * f + mpr))
        c1 = c1 + 0.0010 * sin(dr * (2 * f - mpr)) + 0.0005 * sin(dr * (2 * mpr + m))
        val deltat = if (t < -11) {
            0.001 + 0.000839 * t + 0.0002261 * t2 - 0.00000845 * t3 - 0.000000081 * t * t3
        } else {
            -0.000278 + 0.000265 * t + 0.000262 * t2
        }
        return jd1 + c1 - deltat
    }

    private fun getNewMoonDay(k: Int, timeZone: Double = 7.0): Int =
        floor(newMoon(k) + 0.5 + timeZone / 24.0).toInt()

    private fun sunLongitudeDegrees(jdn: Double): Double {
        val t = (jdn - 2451545.0) / 36525.0
        val t2 = t * t
        val dr = PI / 180.0
        val m = 357.52910 + 35999.05030 * t - 0.0001559 * t2 - 0.00000048 * t * t2
        val l0 = 280.46645 + 36000.76983 * t + 0.0003032 * t2
        var dl = (1.914600 - 0.004817 * t - 0.000014 * t2) * sin(dr * m)
        dl += (0.019993 - 0.000101 * t) * sin(dr * 2 * m) + 0.000290 * sin(dr * 3 * m)
        var l = (l0 + dl) * dr
        l -= PI * 2 * floor(l / (PI * 2))
        return l * 180.0 / PI
    }

    private fun getSunLongitudeSector(dayNumber: Int, timeZone: Double = 7.0): Int {
        val deg = sunLongitudeDegrees(dayNumber - 0.5 - timeZone / 24.0)
        return floor(deg / 30.0).toInt()
    }

    private fun getLunarMonth11(yy: Int, timeZone: Double = 7.0): Int {
        val off = jdFromDate(31, 12, yy) - 2415021
        val k = floor(off / 29.530588853).toInt()
        var nm = getNewMoonDay(k, timeZone)
        val sunLong = getSunLongitudeSector(nm, timeZone)
        if (sunLong >= 9) {
            nm = getNewMoonDay(k - 1, timeZone)
        }
        return nm
    }

    private fun getLeapMonthOffset(a11: Int, timeZone: Double = 7.0): Int {
        val k = floor((a11 - 2415021.076998695) / 29.530588853 + 0.5).toInt()
        var last: Int
        var i = 1
        var arc = getSunLongitudeSector(getNewMoonDay(k + i, timeZone), timeZone)
        do {
            last = arc
            i++
            arc = getSunLongitudeSector(getNewMoonDay(k + i, timeZone), timeZone)
        } while (arc != last && i < 14)
        return i - 1
    }

    fun sexagenaryIndex(canIndex: Int, chiIndex: Int): Int {
        for (i in 0 until 60) {
            if (i % 10 == canIndex && i % 12 == chiIndex) return i
        }
        return 0
    }

    fun getNapAmPair(canIndex: Int, chiIndex: Int): Pair<String, String> =
        NAP_AM_30[sexagenaryIndex(canIndex, chiIndex) / 2]

    fun calculateLunarInfo(
        solarDay: Int,
        solarMonth: Int,
        solarYear: Int,
        hourBranchIndex: Int = 0,
        timeZone: Double = 7.0
    ): LunarDateInfo {
        val dayNumber = jdFromDate(solarDay, solarMonth, solarYear)
        val k = floor((dayNumber - 2415021.076998695) / 29.530588853).toInt()
        var monthStart = getNewMoonDay(k + 1, timeZone)
        if (monthStart > dayNumber) monthStart = getNewMoonDay(k, timeZone)
        var a11 = getLunarMonth11(solarYear, timeZone)
        var b11 = a11
        val lunarYear: Int
        if (a11 >= monthStart) {
            lunarYear = solarYear
            a11 = getLunarMonth11(solarYear - 1, timeZone)
        } else {
            lunarYear = solarYear + 1
            b11 = getLunarMonth11(solarYear + 1, timeZone)
        }
        val lunarDay = dayNumber - monthStart + 1
        val diff = floor((monthStart - a11) / 29.0).toInt()
        var isLeap = false
        var lunarMonth = diff + 11
        if (b11 - a11 > 365) {
            val leapMonthDiff = getLeapMonthOffset(a11, timeZone)
            if (diff >= leapMonthDiff) {
                lunarMonth = diff + 10
                if (diff == leapMonthDiff) isLeap = true
            }
        }
        if (lunarMonth > 12) lunarMonth -= 12
        val adjustedLunarYear = if (lunarMonth >= 11 && diff < 4) lunarYear - 1 else lunarYear

        val yearCanIdx = ((adjustedLunarYear + 6) % 10 + 10) % 10
        val yearChiIdx = ((adjustedLunarYear + 8) % 12 + 12) % 12

        val monthCanIdx = ((yearCanIdx * 2 + lunarMonth + 1) % 10 + 10) % 10
        val monthChiIdx = ((lunarMonth + 1) % 12 + 12) % 12

        val dayCanIdx = ((dayNumber + 9) % 10 + 10) % 10
        val dayChiIdx = ((dayNumber + 1) % 12 + 12) % 12

        val safeHourIdx = hourBranchIndex.coerceIn(0, 11)
        val hourCanIdx = ((dayCanIdx % 5) * 2 + safeHourIdx) % 10

        val (napAm, element) = getNapAmPair(yearCanIdx, yearChiIdx)

        val sunDeg = sunLongitudeDegrees(dayNumber - 0.5 - timeZone / 24.0)
        val solarTermIdx = floor(sunDeg / 15.0).toInt().coerceIn(0, 23)

        val lunarAge = ((dayNumber - monthStart) % 29.530588853 + 29.530588853) % 29.530588853
        val phaseAngle = (lunarAge / 29.530588853) * 2.0 * PI
        val illumination = ((1.0 - cos(phaseAngle)) / 2.0 * 100.0).toInt().coerceIn(0, 100)
        val moonPhaseName = when {
            lunarAge < 1.84 -> "Trăng Non (Sóc)"
            lunarAge < 5.53 -> "Trăng Lưỡi Liềm Đầu Tháng"
            lunarAge < 9.22 -> "Thượng Huyền"
            lunarAge < 12.91 -> "Trăng Khuyết Đang Lên"
            lunarAge < 16.61 -> "Trăng Tròn (Vọng)"
            lunarAge < 20.30 -> "Trăng Khuyết Sau Rằm"
            lunarAge < 23.99 -> "Hạ Huyền"
            lunarAge < 27.68 -> "Trăng Lưỡi Liềm Cuối Tháng"
            else -> "Trăng Non (Sóc)"
        }

        return LunarDateInfo(
            lunarDay = lunarDay,
            lunarMonth = lunarMonth,
            lunarYear = adjustedLunarYear,
            isLeapMonth = isLeap,
            julianDay = dayNumber,
            yearCan = CAN[yearCanIdx],
            yearChi = CHI[yearChiIdx],
            yearCanIndex = yearCanIdx,
            yearChiIndex = yearChiIdx,
            monthCan = CAN[monthCanIdx],
            monthChi = CHI[monthChiIdx],
            dayCan = CAN[dayCanIdx],
            dayChi = CHI[dayChiIdx],
            hourCan = CAN[hourCanIdx],
            hourChi = CHI[safeHourIdx],
            napAm = napAm,
            zodiacAnimal = CON_GIAP[yearChiIdx],
            element = element,
            solarTerm = SOLAR_TERMS[solarTermIdx],
            moonPhaseName = moonPhaseName,
            moonIlluminationPct = illumination
        )
    }
}
