package com.example.esoteric

data class Trigram(
    val bits: String, // bottom-to-top: 1=Yang, 0=Yin
    val nameVi: String,
    val natureVi: String,
    val symbol: String
)

data class IChingHexagram(
    val number: Int,
    val bits: String, // 6 bits bottom-to-top
    val nameVi: String,
    val hanzi: String,
    val upper: Trigram,
    val lower: Trigram,
    val judgment: String,
    val advice: String,
    val trend: String
)

data class IChingCastResult(
    val lines: List<Int>, // 6=old yin (changing), 7=young yang, 8=young yin, 9=old yang (changing), bottom-to-top
    val primaryHexagram: IChingHexagram,
    val relatingHexagram: IChingHexagram,
    val movingLineIndices: List<Int> // 1..6
)

/**
 * Complete 64 King Wen I-Ching Hexagrams dataset with authentic 3-coin cast engine.
 */
object IChingEngine {
    val trigrams = listOf(
        Trigram("111", "Càn", "Thiên (Trời)", "☰"),
        Trigram("000", "Khôn", "Địa (Đất)", "☷"),
        Trigram("100", "Chấn", "Lôi (Sấm)", "☳"),
        Trigram("011", "Tốn", "Phong (Gió)", "☴"),
        Trigram("010", "Khảm", "Thủy (Nước)", "☵"),
        Trigram("101", "Ly", "Hỏa (Lửa)", "☲"),
        Trigram("001", "Cấn", "Sơn (Núi)", "☶"),
        Trigram("110", "Đoài", "Trạch (Đầm)", "☱")
    )

    private val trigramByBits = trigrams.associateBy { it.bits }

    // 64 Hexagrams in King Wen sequence: (number, bits bottom-to-top, nameVi, hanzi, judgment, advice, trend)
    private data class RawHex(
        val n: Int,
        val b: String,
        val name: String,
        val han: String,
        val j: String,
        val a: String,
        val t: String
    )

    private val raw64 = listOf(
        RawHex(1, "111111", "Thuần Càn", "乾", "Nguyên, hanh, lợi, trinh. Khí dương cực thịnh, sáng tạo vô biên.", "Chủ động kiến tạo, giữ tâm chính trực và biết tiết chế khi ở đỉnh cao.", "Đại Cát"),
        RawHex(2, "000000", "Thuần Khôn", "坤", "Hậu đức tải vật. Mềm mại, bao dung và nâng đỡ mọi mầm sống.", "Thuận theo thời thế, nuôi dưỡng nền móng và phối hợp thay vì tranh tiên.", "Cát"),
        RawHex(3, "100010", "Thủy Lôi Truân", "屯", "Gian nan buổi đầu nhưng ẩn chứa sức bật lớn.", "Kiên nhẫn gỡ từng nút thắt, tìm người đồng hành tin cậy.", "Bình"),
        RawHex(4, "010001", "Sơn Thủy Mông", "蒙", "Mờ mịt cần khai sáng, học hỏi với tâm khiêm cung.", "Tìm minh sư hoặc dữ kiện xác thực trước khi hành động lớn.", "Bình"),
        RawHex(5, "111010", "Thủy Thiên Nhu", "需", "Chờ đợi sáng suốt trong an tĩnh để đón thời cơ.", "Củng cố sức khỏe, tài lực và niềm tin; chưa nên vội vã.", "Cát"),
        RawHex(6, "010111", "Thiên Thủy Tụng", "訟", "Tranh chấp bất đồng; thắng kiện cũng hao tổn tâm sức.", "Tìm giải pháp hòa giải sớm, tránh đẩy mâu thuẫn đi xa.", "Thận trọng"),
        RawHex(7, "010000", "Địa Thủy Sư", "師", "Kỷ luật, tập hợp lực lượng có chính nghĩa và người dẫn đường giỏi.", "Tổ chức chặt chẽ, minh bạch vai trò và giữ đạo đức.", "Bình"),
        RawHex(8, "000010", "Thủy Địa Tỷ", "比", "Gắn kết, hòa hợp, lựa chọn đúng cộng đồng.", "Xây dựng liên minh bền chặt dựa trên sự tin cậy thật lòng.", "Cát"),
        RawHex(9, "111011", "Phong Thiên Tiểu Súc", "小畜", "Tích lũy từng chút một, mây dày mà chưa mưa.", "Kiên trì hoàn thiện chi tiết nhỏ; quả lớn cần thêm thời gian.", "Khá"),
        RawHex(10, "110111", "Thiên Trạch Lý", "履", "Giẫm đuôi hổ nhưng giữ lễ độ nên không hại.", "Hành xử chừng mực, tinh tế và tôn trọng nguyên tắc.", "Khá"),
        RawHex(11, "111000", "Địa Thiên Thái", "泰", "Trời đất giao hòa, âm dương thuận lý, vạn sự hanh thông.", "Tận dụng thời kỳ vàng để triển khai dự định lớn và sẻ chia phúc lành.", "Đại Cát"),
        RawHex(12, "000111", "Thiên Địa Bĩ", "否", "Khí chưa giao thông, tạm thời bế tắc.", "Thu mình giữ đức, tích trữ nội lực chờ vận xoay chuyển.", "Thận trọng"),
        RawHex(13, "101111", "Thiên Hỏa Đồng Nhân", "同人", "Đồng lòng hướng về mục tiêu chung rộng lớn.", "Mở rộng hợp tác công bằng, vượt qua định kiến hẹp hòi.", "Cát"),
        RawHex(14, "111101", "Hỏa Thiên Đại Hữu", "大有", "Ánh mặt trời rực rỡ, thành tựu và phúc lộc dồi dào.", "Giữ tâm khiêm tốn và minh bạch khi nắm nguồn lực lớn.", "Đại Cát"),
        RawHex(15, "001000", "Địa Sơn Khiêm", "謙", "Núi ẩn dưới đất — đức khiêm nhường hóa giải mọi sóng gió.", "Hạ mình lắng nghe, chia công cho tập thể để bền lâu.", "Đại Cát"),
        RawHex(16, "000100", "Lôi Địa Dự", "豫", "Hoan hỷ, hứng khởi, sẵn sàng chuyển động.", "Dự phòng kỹ kế hoạch để niềm vui đi cùng thực chất.", "Cát"),
        RawHex(17, "100110", "Trạch Lôi Tùy", "隨", "Tùy thời biến hóa, thuận dòng nhưng không mất mình.", "Linh hoạt thích nghi với hoàn cảnh mới và chọn đúng người theo.", "Khá"),
        RawHex(18, "011001", "Sơn Phong Cổ", "蠱", "Chỉnh đốn những tồn đọng đã cũ để tái lập sinh khí.", "Nhìn thẳng gốc rễ vấn đề và sửa chữa dứt khoát, bền bỉ.", "Bình"),
        RawHex(19, "110000", "Địa Trạch Lâm", "臨", "Thời cơ đang lớn dần, vận khí đi lên.", "Chủ động tiến bước bằng sự bao dung và tầm nhìn xa.", "Cát"),
        RawHex(20, "000011", "Phong Địa Quan", "觀", "Quan sát tĩnh tại để thấu hiểu toàn cục.", "Dành thời gian chiêm nghiệm, làm gương sáng hơn là thúc ép.", "Bình"),
        RawHex(21, "100101", "Hỏa Lôi Phệ Hạp", "噬嗑", "Cắn đứt trở ngại để lập lại công minh.", "Xử lý rõ ràng khúc mắc tồn đọng bằng lý lẽ công bằng.", "Khá"),
        RawHex(22, "101001", "Sơn Hỏa Bí", "賁", "Vẻ đẹp văn hóa, sự trau chuốt bên ngoài hài hòa bên trong.", "Chăm chút hình thức tinh tế nhưng đừng để hào nhoáng che lấp nội dung.", "Khá"),
        RawHex(23, "000001", "Sơn Địa Bác", "剝", "Sự hao mòn tự nhiên của cái cũ sắp hết thời.", "Giữ gìn sức khỏe, tài sản và tránh mạo hiểm lúc vận suy.", "Thận trọng"),
        RawHex(24, "100000", "Địa Lôi Phục", "復", "Một dương phục sinh — ánh sáng hy vọng quay trở lại.", "Bắt đầu lại nhẹ nhàng, nuôi dưỡng thói quen tốt mỗi ngày.", "Cát"),
        RawHex(25, "100111", "Thiên Lôi Vô Vọng", "無妄", "Chân thành tự nhiên, không mưu cầu ảo vọng.", "Hành xử ngay thẳng, tránh lối tắt hay kỳ vọng phi thực tế.", "Khá"),
        RawHex(26, "111001", "Sơn Thiên Đại Súc", "大畜", "Tích lũy học vấn, tài lực và đức độ lớn lao.", "Chuẩn bị sâu dày trước khi bước ra sân khấu lớn.", "Cát"),
        RawHex(27, "100001", "Sơn Lôi Di", "頤", "Nuôi dưỡng thân tâm, lời nói và thói quen ăn uống.", "Chú ý lời ăn tiếng nói và lựa chọn điều lành mạnh để bồi bổ.", "Bình"),
        RawHex(28, "011110", "Trạch Phong Đại Quá", "大過", "Đòn gánh chịu lực lớn, áp lực vượt chuẩn.", "Chủ động giảm tải, gia cố trụ cột trước khi quá muộn.", "Thận trọng"),
        RawHex(29, "010010", "Thuần Khảm", "坎", "Nước sâu trùng điệp nhưng chảy bền bỉ không ngừng.", "Giữ tâm tín thực, đi từng bước an toàn giữa thử thách.", "Thận trọng"),
        RawHex(30, "101101", "Thuần Ly", "離", "Ngọn lửa sáng soi, trí tuệ và nhiệt huyết cần nương tựa đúng chỗ.", "Gắn kết với giá trị chính đáng để ánh sáng bền lâu.", "Cát"),
        RawHex(31, "001110", "Trạch Sơn Hàm", "鹹", "Cảm ứng tự nhiên giữa hai tâm hồn chân thành.", "Lắng nghe không định kiến để tình cảm và hợp tác đơm hoa.", "Cát"),
        RawHex(32, "011100", "Lôi Phong Hằng", "恆", "Bền bỉ, nhất quán theo thời gian.", "Duy trì nhịp độ ổn định và giữ lời hứa dài lâu.", "Cát"),
        RawHex(33, "001111", "Thiên Sơn Độn", "遁", "Biết lùi đúng lúc để bảo toàn khí tiết và lực lượng.", "Tạm rời tranh chấp, chọn không gian tĩnh để tái lập thế.", "Bình"),
        RawHex(34, "111100", "Lôi Thiên Đại Tráng", "大壯", "Sức mạnh sung mãn, khí thế dâng cao.", "Dùng sức mạnh kèm lễ nghĩa; tránh nóng nảy hoặc lạm quyền.", "Khá"),
        RawHex(35, "000101", "Hỏa Địa Tấn", "晉", "Mặt trời mọc trên mặt đất — tiến bộ, thăng tiến rõ rệt.", "Trình bày năng lực sáng rõ và kết nối với quý nhân.", "Đại Cát"),
        RawHex(36, "101000", "Địa Hỏa Minh Di", "明夷", "Ánh sáng tạm ẩn dưới đất, thời chưa thuận để phô trương.", "Giữ trí tuệ trong sáng bên trong nhưng khiêm tốn kín đáo bên ngoài.", "Thận trọng"),
        RawHex(37, "101011", "Phong Hỏa Gia Nhân", "家人", "Tề gia trước khi bình thiên hạ; nề nếp ấm áp.", "Chăm sóc đối thoại và nguyên tắc yêu thương trong mái ấm.", "Cát"),
        RawHex(38, "110101", "Hỏa Trạch Khuê", "睽", "Khác biệt góc nhìn nhưng có thể bổ trợ việc nhỏ.", "Tôn trọng sự khác biệt, tránh cưỡng cầu đồng nhất ngay lập tức.", "Bình"),
        RawHex(39, "001010", "Thủy Sơn Kiển", "蹇", "Đường núi trơn trượt, nên tạm dừng nhìn lại.", "Tìm người cố vấn đáng tin và cải thiện nội lực.", "Thận trọng"),
        RawHex(40, "010100", "Lôi Thủy Giải", "解", "Mưa tan sấm động, khó khăn bắt đầu được tháo gỡ.", "Giải quyết dứt điểm việc tồn đọng và bao dung cho người khác.", "Cát"),
        RawHex(41, "110001", "Sơn Trạch Tổn", "損", "Bớt chỗ thừa, giảm nóng giận để nuôi điều cốt lõi.", "Cắt giảm lãng phí, giữ tâm giản dị để tích phúc.", "Bình"),
        RawHex(42, "100011", "Phong Lôi Ích", "益", "Gió sấm hỗ trợ, cơ hội gia tăng lợi ích đôi bên.", "Mạnh dạn học hỏi, sửa lỗi nhanh và sẻ chia điều tốt đẹp.", "Đại Cát"),
        RawHex(43, "111110", "Trạch Thiên Quải", "夬", "Quyết đoán dứt bỏ điều bất ổn một cách quang minh.", "Nói sự thật bình tĩnh, chuẩn bị phương án chuyển tiếp êm ái.", "Khá"),
        RawHex(44, "011111", "Thiên Phong Cấu", "姤", "Gặp gỡ bất ngờ mang sức hút lớn nhưng khó bền.", "Giữ tỉnh táo trước cám dỗ hay lời hứa đến quá nhanh.", "Thận trọng"),
        RawHex(45, "000110", "Trạch Địa Tụy", "萃", "Tụ hội tinh hoa, nhân khí và nguồn lực lớn.", "Quản trị tốt kỳ vọng chung và dự phòng biến cố bất ngờ.", "Cát"),
        RawHex(46, "011000", "Địa Phong Thăng", "升", "Mầm cây vươn cao vững chắc từng nấc thang.", "Kiên trì tiến từng bước; sự nỗ lực bền bỉ sẽ được trọng dụng.", "Đại Cát"),
        RawHex(47, "010110", "Trạch Thủy Khốn", "困", "Tạm thời cạn kiệt nguồn lực, thử thách chí khí.", "Ít nói nhiều làm, giữ vững niềm tin và tìm hướng tối ưu.", "Thận trọng"),
        RawHex(48, "011010", "Thủy Phong Tỉnh", "井", "Giếng nước nuôi sống làng — giá trị cốt lõi không đổi.", "Bồi đắp chuyên môn gốc và chia sẻ công bằng.", "Khá"),
        RawHex(49, "101110", "Trạch Hỏa Cách", "革", "Cải cách đúng thời điểm để lột xác toàn diện.", "Chuẩn bị kỹ nền tảng rồi mạnh dạn đổi mới mô hình cũ.", "Cát"),
        RawHex(50, "011101", "Hỏa Phong Đỉnh", "鼎", "Chiếc đỉnh vững chãi — thành tựu, văn hóa và nuôi dưỡng nhân tài.", "Đầu tư vào chất lượng bền vững và giữ sự thanh cao.", "Đại Cát"),
        RawHex(51, "100100", "Thuần Chấn", "震", "Tiếng sấm đánh thức; giật mình rồi lại bình tĩnh vững hơn.", "Giữ tâm an giữa tin bất ngờ để nhìn ra cơ hội mới.", "Bình"),
        RawHex(52, "001001", "Thuần Cấn", "艮", "Ngọn núi tĩnh tại — biết dừng đúng lúc là trí tuệ.", "Thư giãn tâm trí, tránh ép buộc hành động khi chưa chín muồi.", "Bình"),
        RawHex(53, "001011", "Phong Sơn Tiệm", "漸", "Tiến triển tuần tự như chim hồng bay về bến.", "Xây dựng quan hệ và sự nghiệp theo từng bước chắc chắn.", "Cát"),
        RawHex(54, "110100", "Lôi Trạch Quy Muội", "歸妹", "Vội vàng cam kết khi vị thế chưa cân xứng.", "Suy xét kỹ động cơ và hệ quả lâu dài trước khi quyết.", "Thận trọng"),
        RawHex(55, "101100", "Lôi Hỏa Phong", "豐", "Đầy đủ thịnh vượng như mặt trời giữa trưa.", "Tận dụng ánh sáng hiện tại nhưng chuẩn bị cho chu kỳ kế tiếp.", "Cát"),
        RawHex(56, "001101", "Hỏa Sơn Lữ", "旅", "Tâm thế người lữ khách — linh hoạt, nhẹ nhàng.", "Giữ sự kín đáo, thận trọng và trân trọng trải nghiệm dọc đường.", "Bình"),
        RawHex(57, "011011", "Thuần Tốn", "巽", "Ngọn gió thấm sâu, thuyết phục bằng sự mềm mỏng.", "Điềm đạm kiên trì sẽ dễ dàng cảm hóa đối phương.", "Khá"),
        RawHex(58, "110110", "Thuần Đoài", "兌", "Niềm vui lan tỏa qua giao tiếp chân thành.", "Chia sẻ niềm vui đúng mực, giữ sự chính trực trong lời nói.", "Cát"),
        RawHex(59, "010011", "Phong Thủy Hoán", "渙", "Gió thổi tan sương băng, hóa giải ngăn cách.", "Tháo bỏ rào cản cũ, tái kết nối để thông suốt.", "Khá"),
        RawHex(60, "110010", "Thủy Trạch Tiết", "節", "Điều độ, kỷ luật chừng mực tạo sự bền vững.", "Thiết lập giới hạn lành mạnh trong tài chính và cảm xúc.", "Khá"),
        RawHex(61, "110011", "Phong Trạch Trung Phu", "中孚", "Chân thành từ tận đáy lòng cảm hóa vạn vật.", "Hành động nhất quán với lời nói để xây dựng niềm tin tuyệt đối.", "Đại Cát"),
        RawHex(62, "001100", "Lôi Sơn Tiểu Quá", "小過", "Thời của việc nhỏ, khiêm tốn và cẩn trọng.", "Chăm chút từng chi tiết nhỏ; chưa thích hợp mưu sự quá lớn.", "Bình"),
        RawHex(63, "101010", "Thủy Hỏa Ký Tế", "既濟", "Mọi sự đã vào đúng vị trí, âm dương giao hòa.", "Cẩn trọng giữ gìn thành quả để không chủ quan lúc hoàn thành.", "Cát"),
        RawHex(64, "010101", "Hỏa Thủy Vị Tế", "未濟", "Chưa hoàn tất nhưng tràn đầy tiềm năng chuyển mình.", "Tiếp tục bước qua chặng cuối với sự thận trọng và lạc quan.", "Khá")
    )

    val allHexagrams: List<IChingHexagram> by lazy {
        raw64.map { r ->
            val lower = trigramByBits[r.b.substring(0, 3)] ?: trigrams[0]
            val upper = trigramByBits[r.b.substring(3, 6)] ?: trigrams[0]
            IChingHexagram(r.n, r.b, r.name, r.han, upper, lower, r.j, r.a, r.t)
        }
    }

    private val byBits: Map<String, IChingHexagram> by lazy {
        allHexagrams.associateBy { it.bits }
    }

    fun tossThreeCoins(): Int {
        // 3 coins: tail=2, head=3 -> sum in {6,7,8,9}
        return (0 until 3).sumOf { if ((0..1).random() == 0) 2 else 3 }
    }

    fun buildResult(lines: List<Int>): IChingCastResult {
        val safeLines = if (lines.size == 6) lines else List(6) { tossThreeCoins() }
        val primaryBits = safeLines.joinToString("") { if (it == 7 || it == 9) "1" else "0" }
        val relatingBits = safeLines.joinToString("") {
            when (it) {
                6 -> "1" // old yin -> yang
                9 -> "0" // old yang -> yin
                7 -> "1"
                else -> "0"
            }
        }
        val moving = safeLines.mapIndexedNotNull { idx, v -> if (v == 6 || v == 9) idx + 1 else null }
        val primary = byBits[primaryBits] ?: allHexagrams.first()
        val relating = byBits[relatingBits] ?: primary
        return IChingCastResult(safeLines, primary, relating, moving)
    }

    fun castFullHexagram(): IChingCastResult = buildResult(List(6) { tossThreeCoins() })
}
