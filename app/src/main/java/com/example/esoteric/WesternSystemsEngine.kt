package com.example.esoteric

import com.example.data.BirthProfile
import kotlin.math.floor

data class LenormandCard(
    val number: Int,
    val nameEn: String,
    val nameVi: String,
    val symbol: String,
    val polarity: String, // Tích cực / Trung tính / Thận trọng
    val meaning: String,
    val domainTip: String
)

data class PlayingCardOracle(
    val rank: String,
    val suitSymbol: String,
    val suitNameVi: String,
    val isRed: Boolean,
    val domain: String,
    val meaning: String
)

data class LunarNodeReport(
    val northNode: ZodiacSign,
    val southNode: ZodiacSign,
    val pastLifeGifts: String,
    val soulMission: String
)

data class HumanDesignReport(
    val typeName: String,
    val strategy: String,
    val authority: String,
    val theme: String,
    val description: String
)

data class SynastryReport(
    val signA: ZodiacSign,
    val signB: ZodiacSign,
    val score: Int,
    val chemistry: String,
    val loveAdvice: String,
    val workAdvice: String
)

/**
 * Western divination & esoteric systems:
 * - Complete 36 Lenormand Oracle Cards
 * - Complete 52 Playing Cards Fortune-Telling (Bói Bài Tây)
 * - Lunar Nodes (North/South Node Past-Life Karma)
 * - Simplified Human Design Energetic Archetype
 * - Zodiac Synastry Compatibility
 */
object WesternSystemsEngine {
    val lenormandDeck = listOf(
        LenormandCard(1, "Rider", "Kỵ Sĩ", "🐎", "Tích cực", "Tin tức nhanh chóng, người mới hoặc thông điệp sắp tới.", "Sắp có chuyển động rõ ràng trong 1–3 ngày."),
        LenormandCard(2, "Clover", "Cỏ Bốn Lá", "🍀", "Tích cực", "May mắn nhỏ bất ngờ, cơ hội chớp nhoáng đáng nắm.", "Nắm bắt kịp thời vì cơ hội đi qua nhanh."),
        LenormandCard(3, "Ship", "Con Tàu", "⛵", "Tích cực", "Chuyến đi, giao thương xa, bước tiến mở rộng tầm nhìn.", "Thuận lợi cho du lịch, xuất ngoại hoặc kinh doanh xa."),
        LenormandCard(4, "House", "Ngôi Nhà", "🏠", "Tích cực", "Gia đình, sự ổn định, nơi chốn an toàn và bất động sản.", "Tập trung xây dựng nền móng vững chãi."),
        LenormandCard(5, "Tree", "Cây Cổ Thụ", "🌳", "Trung tính", "Sức khỏe, gốc rễ lâu năm và sự phát triển chậm mà chắc.", "Đầu tư vào sức khỏe và thói quen dài hạn."),
        LenormandCard(6, "Clouds", "Đám Mây", "☁️", "Thận trọng", "Mơ hồ tạm thời, thông tin chưa rõ ràng, dễ hiểu nhầm.", "Khoan quyết định gấp cho tới khi mây tan."),
        LenormandCard(7, "Snake", "Con Rắn", "🐍", "Thận trọng", "Đường vòng phức tạp, cạnh tranh kín hoặc cám dỗ.", "Giữ tỉnh táo và đọc kỹ các chi tiết nhỏ."),
        LenormandCard(8, "Coffin", "Cỗ Quan Tài", "⚰️", "Thận trọng", "Kết thúc dứt điểm một chương cũ để nghỉ ngơi và tái sinh.", "Chấp nhận buông điều đã cạn năng lượng."),
        LenormandCard(9, "Bouquet", "Bó Hoa", "💐", "Tích cực", "Lời mời vui, món quà, sự duyên dáng và lòng biết ơn.", "Sự việc diễn ra êm đẹp và được yêu mến."),
        LenormandCard(10, "Scythe", "Lưỡi Hái", "🌾", "Thận trọng", "Quyết định nhanh, cắt đứt bất ngờ hoặc thu hoạch tức thì.", "Cân nhắc kỹ trước khi hành động đột ngột."),
        LenormandCard(11, "Whip", "Cây Roi", "⚡", "Thận trọng", "Tranh luận lặp lại, áp lực nội tâm hoặc rèn luyện kỷ luật.", "Hít sâu, dừng vòng lặp tranh cãi vô ích."),
        LenormandCard(12, "Birds", "Đôi Chim", "🕊️", "Trung tính", "Trò chuyện sôi nổi, gọi điện, bàn bạc hoặc chút bồn chồn.", "Trao đổi thẳng thắn để xua tan lo lắng."),
        LenormandCard(13, "Child", "Đứa Trẻ", "🌱", "Tích cực", "Khởi đầu nhỏ mới mẻ, sự hồn nhiên và tò mò học hỏi.", "Bắt đầu từng bước nhỏ, giữ tâm nhẹ nhàng."),
        LenormandCard(14, "Fox", "Con Cáo", "🦊", "Thận trọng", "Sự khôn khéo trong công việc; cảnh giác với lợi ích ẩn.", "Phân tích động cơ thực tế trước khi tin."),
        LenormandCard(15, "Bear", "Con Gấu", "🐻", "Tích cực", "Sức mạnh tài chính, người bảo trợ lớn và sự vững chãi.", "Quản lý ngân sách cẩn trọng, tin vào nội lực."),
        LenormandCard(16, "Stars", "Ngôi Sao", "✨", "Tích cực", "Hy vọng sáng rõ, định hướng đúng, mạng xã hội thuận lợi.", "Tiếp tục theo đuổi tầm nhìn dài hạn."),
        LenormandCard(17, "Stork", "Con Hạc", "🦢", "Tích cực", "Thay đổi tích cực, nâng cấp, tin vui chuyển nhà/thăng chức.", "Đón nhận sự đổi mới tự nhiên."),
        LenormandCard(18, "Dog", "Con Chó", "🐕", "Tích cực", "Tình bạn trung thành, cộng sự đáng tin cậy, sự hỗ trợ.", "Dựa vào người đồng hành chân thành quanh bạn."),
        LenormandCard(19, "Tower", "Tòa Tháp", "🏛️", "Trung tính", "Tổ chức lớn, cơ quan hành chính, tầm nhìn cao hoặc cô độc.", "Làm việc bài bản theo quy trình chuẩn."),
        LenormandCard(20, "Garden", "Khu Vườn", "🌺", "Tích cực", "Cộng đồng, sự kiện xã hội, khách hàng và giao lưu công khai.", "Xuất hiện nhiều hơn để mở rộng duyên lành."),
        LenormandCard(21, "Mountain", "Ngọn Núi", "⛰️", "Thận trọng", "Trở ngại lớn, trì hoãn đòi hỏi kiên nhẫn hoặc đi vòng.", "Chia nhỏ mục tiêu và chọn thời điểm khéo."),
        LenormandCard(22, "Crossroads", "Ngã Ba Đường", "🔀", "Trung tính", "Sự lựa chọn quan trọng, hai hướng đi song song.", "Xem xét hệ quả dài hạn của từng phương án."),
        LenormandCard(23, "Mice", "Bầy Chuột", "🐭", "Thận trọng", "Hao hụt nhỏ tích dần, căng thẳng, lo lắng vặt.", "Bịt kín lỗ hổng tài chính và ngủ đủ giấc."),
        LenormandCard(24, "Heart", "Trái Tim", "❤️", "Tích cực", "Tình yêu chân thành, đam mê, lòng nhân ái và hạnh phúc.", "Lắng nghe điều trái tim bạn thực sự thương."),
        LenormandCard(25, "Ring", "Chiếc Nhẫn", "💍", "Tích cực", "Cam kết, hợp đồng, hôn nhân và chu kỳ lặp bền chặt.", "Đọc kỹ điều khoản để cam kết dài lâu."),
        LenormandCard(26, "Book", "Cuốn Sách", "📖", "Trung tính", "Bí mật chưa tiết lộ, tri thức chuyên sâu, học thuật.", "Tìm hiểu thêm dữ kiện trước khi kết luận."),
        LenormandCard(27, "Letter", "Lá Thư", "✉️", "Trung tính", "Văn bản, email, giấy tờ, hóa đơn hoặc lời nhắn chính thức.", "Rà soát thông tin viết ra thật cẩn thận."),
        LenormandCard(28, "Man", "Người Đàn Ông", "♂️", "Trung tính", "Năng lượng nam tính hoặc nhân vật nam đóng vai trò chính.", "Lưu ý tác động từ người nam liên quan."),
        LenormandCard(29, "Woman", "Người Phụ Nữ", "♀️", "Trung tính", "Năng lượng nữ tính hoặc nhân vật nữ đóng vai trò chính.", "Lưu ý tác động từ người nữ liên quan."),
        LenormandCard(30, "Lily", "Hoa Bách Hợp", "⚜️", "Tích cực", "Sự chín chắn, bình an, đức hạnh và hỗ trợ từ bậc trưởng bối.", "Kiên định chờ quả chín theo thời gian."),
        LenormandCard(31, "Sun", "Mặt Trời", "☀️", "Tích cực", "Thành công rực rỡ, năng lượng dồi dào, chiến thắng rõ rệt.", "Mọi thứ sáng tỏ và thuận lợi nhất."),
        LenormandCard(32, "Moon", "Mặt Trăng", "🌙", "Tích cực", "Danh tiếng, trực giác, nghệ thuật và cảm xúc lãng mạn.", "Tin vào cảm nhận tinh tế và sức hút riêng."),
        LenormandCard(33, "Key", "Chìa Khóa", "🗝️", "Tích cực", "Giải pháp chắc chắn, bước ngoặt mở cửa thành công.", "Bạn đã nắm câu trả lời trong tay."),
        LenormandCard(34, "Fish", "Đàn Cá", "🐟", "Tích cực", "Dòng tiền luân chuyển, thu nhập, tự do tài chính.", "Mở rộng kinh doanh hoặc kênh thu nhập."),
        LenormandCard(35, "Anchor", "Mỏ Neo", "⚓", "Tích cực", "Ổn định bền vững, kiên trì, công việc vững chãi lâu dài.", "Gắn bó đúng nơi sẽ gặt thành tựu lớn."),
        LenormandCard(36, "Cross", "Thập Giá", "✝️", "Thận trọng", "Bài học nghiệp lực lớn, trách nhiệm hoặc thử thách đức tin.", "Vượt qua với lòng khiêm cung sẽ rất trưởng thành.")
    )

    fun drawLenormand(count: Int = 3): List<LenormandCard> = lenormandDeck.shuffled().take(count)

    private val ranks = listOf("A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K")
    private val rankMeanings = mapOf(
        "A" to "Khởi đầu mới, cánh cửa vừa mở",
        "2" to "Kết nối đôi bên, trao đổi và cân bằng",
        "3" to "Mở rộng, sáng tạo và tăng trưởng",
        "4" to "Nền tảng ổn định, sắp xếp kỷ luật",
        "5" to "Thay đổi bất ngờ, điều chỉnh nhịp độ",
        "6" to "Hòa giải, sẻ chia và thuận hòa",
        "7" to "Chiêm nghiệm, thử thách nhỏ cần tinh tế",
        "8" to "Hành động nhanh, chuyển động mạnh",
        "9" to "Gần về đích, ước vọng sắp thành",
        "10" to "Hoàn tất chu kỳ, kết quả rõ rệt",
        "J" to "Tin tức mới, năng lượng trẻ trung năng động",
        "Q" to "Sự khéo léo, trực giác và ảnh hưởng mềm",
        "K" to "Bậc thầy, quyết định lớn và vị thế dẫn dắt"
    )

    fun drawPlayingCards(count: Int = 3): List<PlayingCardOracle> {
        val suits = listOf(
            Triple("♥", "Cơ", true to "Tình duyên & Gia đạo"),
            Triple("♦", "Rô", true to "Tài lộc & Kinh doanh"),
            Triple("♣", "Tép", false to "Công danh & Học tập"),
            Triple("♠", "Bích", false to "Thử thách & Chuyển hóa")
        )
        val deck = suits.flatMap { (sym, name, pair) ->
            ranks.map { r ->
                PlayingCardOracle(
                    rank = r,
                    suitSymbol = sym,
                    suitNameVi = name,
                    isRed = pair.first,
                    domain = pair.second,
                    meaning = "${pair.second}: ${rankMeanings[r]}."
                )
            }
        }
        return deck.shuffled().take(count)
    }

    fun calculateLunarNodes(year: Int, month: Int, day: Int): LunarNodeReport {
        val jd = LunarCalendarEngine.jdFromDate(day, month, year)
        val d = jd - 2451545.0
        // Mean longitude of Ascending Node (Omega) in degrees: 125.04452 - 0.05295376 * d
        val omega = ((125.04452 - 0.05295376 * d) % 360.0 + 360.0) % 360.0
        val northIdx = floor(omega / 30.0).toInt().coerceIn(0, 11)
        val southIdx = (northIdx + 6) % 12
        val north = AstrologyNumerologyEngine.zodiacSigns[northIdx]
        val south = AstrologyNumerologyEngine.zodiacSigns[southIdx]
        return LunarNodeReport(
            northNode = north,
            southNode = south,
            pastLifeGifts = "Kế Đuôi tại ${south.nameVi} (${south.symbol}): Bạn mang sẵn trực giác và thói quen quen thuộc của ${south.nameVi} (${south.traits}) nhưng dễ bị mắc kẹt trong vùng an toàn cũ.",
            soulMission = "La Hầu tại ${north.nameVi} (${north.symbol}): Sứ mệnh đời này mời gọi bạn phát triển phẩm chất ${north.nameVi} — ${north.karmaLesson}"
        )
    }

    fun calculateHumanDesign(profile: BirthProfile): HumanDesignReport {
        val seed = (profile.birthYear + profile.birthMonth * 3 + profile.birthDay * 7 + profile.birthHourIndex * 5).toInt()
        return when (Math.floorMod(seed, 5)) {
            0 -> HumanDesignReport("Manifesting Generator", "Phản hồi rồi thông báo", "Cảm xúc / Trực giác", "Thỏa mãn & Bình an", "Đa tài, năng lượng dồi dào, tiến nhanh nhất khi theo đúng niềm hứng khởi thực chất.")
            1 -> HumanDesignReport("Generator", "Chờ để phản hồi", "Xương cùng (Sacral)", "Mãn nguyện", "Nguồn năng lượng kiến tạo bền bỉ; thành công nở rộ khi làm điều thực sự thắp sáng niềm vui.")
            2 -> HumanDesignReport("Projector", "Chờ lời mời đúng lúc", "Tỳ (Splenic) / Cảm xúc", "Thành công & Được công nhận", "Nhà dẫn dắt sắc sảo, nhìn thấy hệ thống rõ ràng; đừng ép mình làm quá sức mà hãy chọn đúng người trân trọng.")
            3 -> HumanDesignReport("Manifestor", "Thông báo trước khi hành động", "Ý chí / Trực giác", "Bình yên", "Người khai mở độc lập, khởi tạo làn sóng mới; thông báo giúp giảm ma sát với xung quanh.")
            else -> HumanDesignReport("Reflector", "Chờ một chu kỳ Mặt Trăng (28 ngày)", "Mặt Trăng", "Ngạc nhiên kỳ diệu", "Tấm gương tinh tế phản chiếu năng lượng cộng đồng; hãy ưu tiên môi trường sống lành mạnh.")
        }
    }

    fun calculateSynastry(signA: ZodiacSign, signB: ZodiacSign): SynastryReport {
        val sameEl = signA.element == signB.element
        val harmonic = setOf(signA.element, signB.element) in setOf(setOf("Hỏa", "Khí"), setOf("Thổ", "Thủy"))
        val opposite = (signA.index + 6) % 12 == signB.index
        val score = when {
            sameEl -> 91
            harmonic -> 87
            opposite -> 80
            signA.index == signB.index -> 84
            else -> 64
        }
        val chem = when {
            sameEl -> "Đồng điệu nguyên tố ${signA.element}"
            harmonic -> "Bổ trợ hoàn hảo (${signA.element} – ${signB.element})"
            opposite -> "Đối xứng nam châm (Hút nhau mãnh liệt)"
            else -> "Khác biệt thú vị – Cần thấu hiểu"
        }
        return SynastryReport(
            signA = signA,
            signB = signB,
            score = score,
            chemistry = chem,
            loveAdvice = if (score >= 80) "Nhịp cảm xúc hòa quyện tự nhiên, dễ chia sẻ ước mơ chung." else "Tôn trọng cách yêu khác nhau và diễn đạt nhu cầu rõ ràng.",
            workAdvice = if (score >= 78) "Cộng tác sáng tạo, chia sẻ trách nhiệm rất mượt." else "Định rõ KPI và lắng nghe phản biện khách quan."
        )
    }
}
