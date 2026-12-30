package com.example.esoteric

enum class TarotSuit(val labelVi: String, val element: String, val symbol: String) {
    MAJOR("Ẩn Chính", "Linh Hồn", "✦"),
    WANDS("Gậy (Wands)", "Hỏa", "🜂"),
    CUPS("Cốc (Cups)", "Thủy", "🜄"),
    SWORDS("Kiếm (Swords)", "Khí", "🜁"),
    PENTACLES("Tiền (Pentacles)", "Thổ", "🜃")
}

data class TarotCard(
    val id: Int,
    val code: String,
    val nameEn: String,
    val nameVi: String,
    val suit: TarotSuit,
    val element: String,
    val astroLink: String,
    val yesNo: String,
    val uprightKeywords: String,
    val reversedKeywords: String,
    val uprightMeaning: String,
    val reversedMeaning: String,
    val pastLifeNote: String
)

data class DrawnTarotCard(
    val card: TarotCard,
    val reversed: Boolean,
    val positionLabel: String
)

/**
 * Complete 78-card Rider-Waite-Smith Tarot dataset modeled after open-source
 * tarotoo-tarot-dataset and metabismuth/tarot-json structures, localized in Vietnamese.
 */
object TarotDeck {
    val allCards: List<TarotCard> by lazy { majorArcana + wands + cups + swords + pentacles }

    private val majorArcana = listOf(
        TarotCard(0, "0", "The Fool", "Chàng Khờ", TarotSuit.MAJOR, "Khí", "Sao Thiên Vương", "Có",
            "Khởi đầu, tự do, đức tin, phiêu lưu", "Liều lĩnh, trì hoãn, ngây thơ mù quáng",
            "Một chương mới hoàn toàn đang mở ra. Hãy tin vào trực giác và bước những bước đầu tiên bằng tâm hồn cởi mở.",
            "Cẩn trọng trước những quyết định bốc đồng thiếu kế hoạch; hãy xem lại rủi ro trước khi nhảy vọt.",
            "Linh hồn đang ở ngưỡng cửa tái sinh, buông bỏ khuôn mẫu cũ để bắt đầu hành trình học hỏi mới."),
        TarotCard(1, "I", "The Magician", "Nhà Ảo Thuật", TarotSuit.MAJOR, "Khí", "Sao Thủy", "Có",
            "Manifest, ý chí, kỹ năng, chủ động", "Thao túng, phân tán, thiếu tự tin",
            "Bạn đã có đủ công cụ, trí tuệ và nguồn lực để biến ý định thành hiện thực. Tập trung cao độ sẽ tạo đột phá.",
            "Tránh lạm dụng lời nói hoặc phân tâm quá nhiều mục tiêu cùng lúc khiến năng lượng hao hụt.",
            "Dấu ấn từ kiếp trước cho thấy năng lực ngôn ngữ, chữa lành hoặc kiến tạo mạnh mẽ đang thức tỉnh."),
        TarotCard(2, "II", "The High Priestess", "Nữ Tư Tế", TarotSuit.MAJOR, "Thủy", "Mặt Trăng", "Chờ đợi",
            "Trực giác, bí mật, tĩnh lặng, nội tâm", "Bí ẩn bị che giấu, phớt lờ linh cảm",
            "Đáp án không nằm ở ồn ào bên ngoài mà ở chiều sâu tĩnh lặng. Hãy lắng nghe giấc mơ và linh cảm đầu tiên.",
            "Đừng né tránh sự thật nội tâm hoặc quá tin vào tin đồn chưa được kiểm chứng.",
            "Trí tuệ tâm linh tích lũy qua nhiều đời đang dẫn lối; bạn rất nhạy bén với năng lượng ẩn."),
        TarotCard(3, "III", "The Empress", "Hoàng Hậu", TarotSuit.MAJOR, "Thổ", "Sao Kim", "Có",
            "Trù phú, sáng tạo, nuôi dưỡng, yêu thương", "Phụ thuộc, kiệt sức sáng tạo, gò bó",
            "Thời kỳ sinh sôi nảy nở về tình cảm, nghệ thuật và tài lộc. Chăm sóc bản thân và môi trường sẽ gặt quả ngọt.",
            "Bạn đang cho đi quá nhiều mà quên nuôi dưỡng chính mình; hãy đặt lại ranh giới lành mạnh.",
            "Nghiệp duyên gắn với sự bảo bọc, gia đình và nghệ thuật sáng tạo đầy cảm hứng."),
        TarotCard(4, "IV", "The Emperor", "Hoàng Đế", TarotSuit.MAJOR, "Hỏa", "Bạch Dương", "Có",
            "Kỷ luật, cấu trúc, quyền uy, bảo vệ", "Độc đoán, cứng nhắc, mất kiểm soát",
            "Xây dựng nền móng vững chắc bằng kỷ luật và tư duy chiến lược rõ ràng. Người dẫn đường có thể xuất hiện.",
            "Coi chừng sự bảo thủ hoặc kiểm soát quá mức gây căng thẳng trong công việc và quan hệ.",
            "Linh hồn mang ký ức về trách nhiệm lãnh đạo; bài học là dùng sức mạnh đi kèm lòng trắc ẩn."),
        TarotCard(5, "V", "The Hierophant", "Giáo Hoàng", TarotSuit.MAJOR, "Thổ", "Kim Ngưu", "Trung lập",
            "Truyền thống, thầy giỏi, đạo đức, học thuật", "Phá cách, nghi ngờ giáo điều",
            "Đi theo chuẩn mực đáng tin cậy, học hỏi từ người đi trước hoặc củng cố hệ giá trị đạo đức sẽ mang lại an ổn.",
            "Đã đến lúc tách khỏi kỳ vọng cứng nhắc của số đông để tìm con đường tâm linh đích thực của riêng bạn.",
            "Gắn kết sâu sắc với truyền thống, nghi lễ và tri thức cổ xưa được truyền thừa."),
        TarotCard(6, "VI", "The Lovers", "Tình Nhân", TarotSuit.MAJOR, "Khí", "Song Tử", "Có",
            "Đồng điệu, lựa chọn trái tim, gắn kết", "Mâu thuẫn giá trị, do dự, lệch pha",
            "Một lựa chọn quan trọng giữa hai hướng đi hoặc sự hòa hợp sâu sắc trong tình yêu và hợp tác.",
            "Hãy trung thực với điều trái tim thực sự cần, tránh thỏa hiệp vì sợ cô đơn.",
            "Duyên nợ song hành hoặc bài học lựa chọn bằng chân tâm được lặp lại từ quá khứ."),
        TarotCard(7, "VII", "The Chariot", "Cỗ Xe", TarotSuit.MAJOR, "Thủy", "Cự Giải", "Có",
            "Quyết tâm, chiến thắng, tiến bước, kiểm soát", "Lệch hướng, nóng vội, thiếu nhất quán",
            "Ý chí kiên định giúp bạn vượt qua hai luồng cảm xúc đối lập và đạt thắng lợi ngoạn mục.",
            "Tạm giảm tốc để chỉnh lại la bàn; đừng cố dùng sức khi hướng đi chưa thống nhất.",
            "Bản lĩnh chinh phục thử thách lớn; cần rèn sự cân bằng giữa lý trí và cảm xúc."),
        TarotCard(8, "VIII", "Strength", "Sức Mạnh", TarotSuit.MAJOR, "Hỏa", "Sư Tử", "Có",
            "Dũng cảm dịu dàng, kiên nhẫn, tự chủ", "Tự ti, nóng nảy, yếu lòng",
            "Sức mạnh đích thực là sự điềm tĩnh và lòng từ ái chế ngự nỗi sợ bên trong bạn.",
            "Hãy tha thứ cho sự thiếu hoàn hảo của mình; đừng kìm nén cảm xúc đến mức bùng phát.",
            "Bài học nhân quả về việc chuyển hóa bản năng nóng nảy thành lòng kiên định từ bi."),
        TarotCard(9, "IX", "The Hermit", "Ẩn Sĩ", TarotSuit.MAJOR, "Thổ", "Xử Nữ", "Chờ đợi",
            "Suy ngẫm, tìm chân lý, cô độc sáng suốt", "Cô lập quá mức, bế tắc vì sợ mở lòng",
            "Rút lui tạm thời để soi sáng ngọn đèn nội tâm sẽ giúp bạn thấy con đường rõ hơn bất kỳ lời khuyên ồn ào nào.",
            "Đừng giam mình quá lâu trong quá khứ; đã tới lúc chia sẻ ánh sáng và kết nối lại.",
            "Người mang năng lượng hiền triết, thích chiêm nghiệm để thanh lọc nghiệp cũ."),
        TarotCard(10, "X", "Wheel of Fortune", "Bánh Xe Vận Mệnh", TarotSuit.MAJOR, "Hỏa", "Sao Mộc", "Có",
            "Bước ngoặt, chu kỳ mới, may mắn, nhân quả", "Chậm nhịp, chống cự đổi thay, vận chững",
            "Bánh xe số phận đang xoay chuyển tích cực. Thời cơ bất ngờ xuất hiện — hãy linh hoạt đón nhận.",
            "Mọi thăng trầm đều tạm thời; đừng níu kéo chu kỳ đã khép lại mà hãy học từ nó.",
            "Vận mệnh xoay vần theo luật nhân quả; những hạt giống cũ nay bắt đầu trổ hoa."),
        TarotCard(11, "XI", "Justice", "Công Lý", TarotSuit.MAJOR, "Khí", "Thiên Bình", "Trung lập",
            "Công bằng, chân lý, trách nhiệm, nhân quả", "Thiên vị, né tránh hệ quả, bất công",
            "Sự thật được sáng tỏ và mỗi hành động đều nhận lại kết quả xứng đáng. Giữ vững sự minh bạch.",
            "Hãy xem lại nơi bạn đang thiếu công bằng với chính mình hoặc người khác.",
            "Lá bài nghiệp lực trực diện — thời điểm cân bằng lại những món nợ tinh thần."),
        TarotCard(12, "XII", "The Hanged Man", "Người Treo Ngược", TarotSuit.MAJOR, "Thủy", "Sao Hải Vương", "Chờ đợi",
            "Buông bỏ, đổi góc nhìn, chờ thời, hy sinh", "Trì trệ vô ích, ngoan cố, bất lực",
            "Dừng lại và nhìn vấn đề từ góc ngược lại sẽ mở ra lời giải bất ngờ. Chờ đợi lúc này là khôn ngoan.",
            "Đừng trì hoãn quyết định đã rõ hoặc hy sinh vô nghĩa cho điều không trân trọng bạn.",
            "Đức tính buông xả và trí tuệ nhìn xuyên ảo ảnh đang được thử thách."),
        TarotCard(13, "XIII", "Death", "Tử Thần (Chuyển Hóa)", TarotSuit.MAJOR, "Thủy", "Bọ Cạp", "Không",
            "Kết thúc tất yếu, lột xác, tái sinh", "Bám víu quá khứ, sợ thay đổi",
            "Một giai đoạn cũ khép lại hoàn toàn để nhường chỗ cho sự tái sinh rực rỡ hơn. Đừng sợ buông tay.",
            "Càng cố giữ điều đã hết duyên càng thêm mệt mỏi; hãy cho phép bản thân được bước tiếp.",
            "Chu kỳ nghiệp cũ chấm dứt; bạn đang trải qua bước chuyển mình sâu sắc của linh hồn."),
        TarotCard(14, "XIV", "Temperance", "Điều Độ", TarotSuit.MAJOR, "Hỏa", "Nhân Mã", "Có",
            "Hài hòa, chữa lành, kiên nhẫn, trung dung", "Cực đoan, mất cân bằng, vội vàng",
            "Pha trộn đúng liều lượng giữa công việc – nghỉ ngơi, lý trí – tình cảm sẽ đem lại sự chữa lành êm ái.",
            "Kiểm soát lại nhịp sinh hoạt và chi tiêu; tránh đẩy mọi thứ đến thái cực.",
            "Tâm hồn từng học đạo trung dung và khả năng dung hòa xung đột rất hiếm có."),
        TarotCard(15, "XV", "The Devil", "Ác Quỷ (Ràng Buộc)", TarotSuit.MAJOR, "Thổ", "Ma Kết", "Không",
            "Ràng buộc, cám dỗ, thói quen cũ, vật chất", "Giải thoát, nhận diện ảo ảnh, tự do",
            "Chú ý những sợi xích vô hình như tham vọng quá đà, mối quan hệ độc hại hoặc nỗi sợ mất mát.",
            "Tin vui: bạn đã nhìn thấy nút thắt và đang đủ mạnh để cắt đứt thói quen kìm hãm mình.",
            "Chạm vào bài học nghiệp dục vọng, quyền lực hoặc sự gắn mắc vật chất cần giải tỏa."),
        TarotCard(16, "XVI", "The Tower", "Tòa Tháp", TarotSuit.MAJOR, "Hỏa", "Sao Hỏa", "Không",
            "Biến động bất ngờ, sụp đổ giả tạo, thức tỉnh", "Tránh được khủng hoảng lớn, chậm chấp nhận",
            "Điều gì xây trên nền móng lung lay sẽ được rung lắc để sự thật bền vững lộ diện. Sau cơn bão là trời quang.",
            "Hãy chủ động cải tổ sớm thay vì đợi hoàn cảnh ép buộc thay đổi.",
            "Cú đánh thức mạnh mẽ để giải phóng linh hồn khỏi những niềm tin sai lệch lâu đời."),
        TarotCard(17, "XVII", "The Star", "Ngôi Sao", TarotSuit.MAJOR, "Khí", "Bảo Bình", "Có",
            "Hy vọng, chữa lành, cảm hứng, bình an", "Mất niềm tin, bi quan, cạn năng lượng",
            "Ánh sáng dẫn đường xuất hiện sau giai đoạn thử thách. Hãy mở lòng đón nhận phước lành và sự phục hồi.",
            "Đừng để sự hoài nghi nhỏ làm lu mờ ước mơ lớn; hãy chăm chút lại tinh thần từng bước.",
            "Ân phước từ quá khứ tốt đẹp đang chiếu rọi và nâng đỡ chặng đường hiện tại."),
        TarotCard(18, "XVIII", "The Moon", "Mặt Trăng", TarotSuit.MAJOR, "Thủy", "Song Ngư", "Không",
            "Ảo ảnh, bất an, giấc mơ, tiềm thức", "Vén màn sương, dần sáng tỏ sự thật",
            "Chưa phải lúc kết luận vội vàng vì thông tin còn mập mờ. Hãy ghi chép giấc mơ và đi chậm lại.",
            "Nỗi lo đang dịu dần; những điều từng mơ hồ nay bắt đầu lộ diện rõ ràng hơn.",
            "Ký ức tiềm thức sâu thẳm trồi lên để bạn đối diện và thanh lọc nỗi sợ vô thức."),
        TarotCard(19, "XIX", "The Sun", "Mặt Trời", TarotSuit.MAJOR, "Hỏa", "Mặt Trời", "Có",
            "Rạng rỡ, thành công, hạnh phúc, minh bạch", "Chậm niềm vui, tự ti tạm thời",
            "Một trong những lá bài cát lành nhất: thành quả rõ rệt, sức sống dồi dào và sự ấm áp lan tỏa.",
            "Niềm vui vẫn đang tới, chỉ cần bạn bớt cầu toàn và cho phép mình tận hưởng hiện tại.",
            "Nguồn năng lượng ánh sáng, danh dự và phúc báu tích tụ đang nở rộ."),
        TarotCard(20, "XX", "Judgement", "Phán Xét (Thức Tỉnh)", TarotSuit.MAJOR, "Hỏa", "Sao Diêm Vương", "Có",
            "Tiếng gọi mới, tha thứ, tái định vị cuộc đời", "Tự trách, bỏ lỡ tiếng gọi đổi mới",
            "Đã đến lúc khép lại phiên bản cũ bằng sự tha thứ và bước sang sứ mệnh lớn hơn.",
            "Đừng để lỗi lầm quá khứ kéo chân bạn khỏi cơ hội làm lại rất rõ ngay trước mắt.",
            "Thời điểm thanh toán và hoàn tất một bài học nghiệp lớn kéo dài nhiều năm."),
        TarotCard(21, "XXI", "The World", "Thế Giới", TarotSuit.MAJOR, "Thổ", "Sao Thổ", "Có",
            "Hoàn mãn, thành tựu, chu du, trọn vẹn", "Dang dở, thiếu bước khép lại cuối cùng",
            "Một hành trình lớn đã đi tới đích trọn vẹn. Hãy ăn mừng thành quả trước khi mở vòng xoay mới.",
            "Hoàn tất nốt những việc nhỏ còn tồn đọng để chính thức nhận trọn vẹn thành công.",
            "Dấu hiệu viên mãn của một chu kỳ linh hồn; tự do và hòa hợp với vũ trụ.")
    )

    private fun suitCards(
        baseId: Int,
        suit: TarotSuit,
        astroPrefix: String,
        entries: List<List<String>>
    ): List<TarotCard> = entries.mapIndexed { idx, row ->
        TarotCard(
            id = baseId + idx,
            code = row[0],
            nameEn = row[1],
            nameVi = row[2],
            suit = suit,
            element = suit.element,
            astroLink = astroPrefix,
            yesNo = row[3],
            uprightKeywords = row[4],
            reversedKeywords = row[5],
            uprightMeaning = row[6],
            reversedMeaning = row[7],
            pastLifeNote = row[8]
        )
    }

    private val wands by lazy {
        suitCards(22, TarotSuit.WANDS, "Nguyên tố Hỏa", listOf(
            listOf("A", "Ace of Wands", "Át Gậy", "Có", "Đam mê mới, khởi nguồn, đột phá", "Trì hoãn, mất lửa", "Ngọn lửa ý tưởng và cơ hội sáng tạo bùng lên mạnh mẽ. Hãy hành động ngay.", "Đợi thêm thời điểm thuận lợi hơn hoặc nạp lại năng lượng trước khi khởi động.", "Sức sáng tạo tiên phong được đánh thức."),
            listOf("2", "Two of Wands", "2 Gậy", "Có", "Lập kế hoạch, tầm nhìn xa", "Sợ bước ra vùng an toàn", "Bạn đang đứng giữa thành tựu cũ và chân trời mới. Lên lộ trình dài hạn.", "Đừng chần chừ quá lâu vì sợ rủi ro chưa xảy ra.", "Ký ức về những hành trình mở mang bờ cõi."),
            listOf("3", "Three of Wands", "3 Gậy", "Có", "Mở rộng, chờ quả ngọt, hợp tác xa", "Chậm tiến độ, trở ngại nhỏ", "Kế hoạch đang đi đúng quỹ đạo, cơ hội mở rộng hoặc liên kết xa sắp gõ cửa.", "Kiên nhẫn kiểm tra lại khâu logistics hoặc thông tin đối tác.", "Thành quả từ sự dấn thân trước đây đang quay về."),
            listOf("4", "Four of Wands", "4 Gậy", "Có", "Ăn mừng, hòa hợp, cột mốc vui", "Trục trặc nhỏ trong gia đình", "Khoảnh khắc vui vẻ, đầm ấm, ổn định nơi ở hoặc lễ kỷ niệm đáng nhớ.", "Cần giao tiếp nhẹ nhàng hơn để hóa giải hiểu lầm nhỏ.", "Duyên lành hội tụ, mái ấm che chở."),
            listOf("5", "Five of Wands", "5 Gậy", "Không", "Cạnh tranh, xung đột quan điểm", "Hòa giải, tránh tranh cãi", "Nhiều ý kiến trái chiều tạo áp lực, nhưng cạnh tranh lành mạnh giúp bạn sắc bén hơn.", "Lùi một bước khỏi tranh luận vô bổ để giữ năng lượng.", "Bài học lắng nghe giữa bất đồng."),
            listOf("6", "Six of Wands", "6 Gậy", "Có", "Chiến thắng, được công nhận", "Tự mãn, thành công chậm", "Nỗ lực của bạn được ghi nhận rõ rệt. Hãy tự hào và giữ sự khiêm nhường.", "Đừng phụ thuộc quá nhiều vào lời khen bên ngoài để thấy giá trị mình.", "Uy tín và danh dự đã gieo nhân tốt."),
            listOf("7", "Seven of Wands", "7 Gậy", "Trung lập", "Kiên định, bảo vệ lập trường", "Mệt mỏi, muốn bỏ cuộc", "Giữ vững vị thế trước thử thách; sự chuẩn bị kỹ sẽ giúp bạn chiếm ưu thế.", "Chọn trận chiến đáng đánh thay vì phòng thủ tất cả mọi thứ.", "Bản lĩnh vượt nghịch cảnh."),
            listOf("8", "Eight of Wands", "8 Gậy", "Có", "Tốc độ, tin nhanh, chuyển động", "Chậm trễ, hiểu nhầm tin nhắn", "Sự việc tăng tốc nhanh chóng: tin tức, chuyến đi hoặc phản hồi quan trọng sắp tới.", "Kiểm chứng kỹ thông tin và tránh quyết định quá vội.", "Năng lượng nghiệp quả đang vận hành rất nhanh."),
            listOf("9", "Nine of Wands", "9 Gậy", "Trung lập", "Kiên trì, chặng cuối", "Kiệt sức, phòng bị quá mức", "Chỉ còn một bước nữa là về đích. Hãy bền bỉ và giữ vững niềm tin.", "Cho phép mình nghỉ ngơi và nhờ sự trợ giúp đáng tin cậy.", "Sức chịu đựng dẻo dai tích lũy từ lâu."),
            listOf("10", "Ten of Wands", "10 Gậy", "Không", "Quá tải, gánh nặng trách nhiệm", "Buông gánh, chia sẻ việc", "Bạn đang ôm đồm quá nhiều việc một mình. Đã đến lúc phân quyền và sắp xếp lại.", "Nhẹ nhõm dần khi bạn dám nói 'không' với áp lực thừa.", "Bài học san sẻ trách nhiệm."),
            listOf("P", "Page of Wands", "Tiểu Đồng Gậy", "Có", "Tin vui, nhiệt huyết khám phá", "Bốc đồng, dễ chán", "Một lời mời, dự án thử nghiệm hoặc niềm cảm hứng trẻ trung đang gõ cửa.", "Giữ kỷ luật để ý tưởng không tắt ngang giữa chừng.", "Tâm hồn học trò ham học hỏi."),
            listOf("Kn", "Knight of Wands", "Hiệp Sĩ Gậy", "Có", "Hành động táo bạo, đam mê", "Nóng nảy, thiếu kiên nhẫn", "Tiến lên đầy khí thế và bản lĩnh, nhưng hãy kiểm soát tốc độ để tránh sai sót.", "Chậm lại kiểm tra thực tế trước khi cam kết dài hạn.", "Khí chất hành động quyết liệt."),
            listOf("Q", "Queen of Wands", "Hoàng Hậu Gậy", "Có", "Tự tin, quyến rũ, truyền lửa", "Ghen tuông, áp đặt", "Sức hút tự nhiên và sự ấm áp giúp bạn dẫn dắt mọi việc rất suôn sẻ.", "Đừng so sánh mình với người khác; tỏa sáng bằng bản sắc riêng.", "Năng lực truyền cảm hứng rực rỡ."),
            listOf("K", "King of Wands", "Vua Gậy", "Có", "Tầm nhìn lãnh đạo, quyết đoán", "Cực đoan, nóng tính", "Khả năng nhìn xa và điều phối nguồn lực lớn đang ở đỉnh cao.", "Lắng nghe ý kiến phản biện để tránh độc đoán.", "Tư chất thủ lĩnh có tầm ảnh hưởng.")
        ))
    }

    private val cups by lazy {
        suitCards(36, TarotSuit.CUPS, "Nguyên tố Thủy", listOf(
            listOf("A", "Ace of Cups", "Át Cốc", "Có", "Tình yêu mới, chữa lành, trực giác", "Khép lòng, cảm xúc tắc nghẽn", "Dòng chảy yêu thương, sự cảm thông và khởi đầu cảm xúc tươi đẹp đang tràn về.", "Dành thời gian xoa dịu vết thương cũ trước khi mở lòng đón người mới.", "Phước lành của lòng trắc ẩn."),
            listOf("2", "Two of Cups", "2 Cốc", "Có", "Tương hợp, kết nối sâu, đối tác tốt", "Lệch nhịp, hiểu lầm", "Sự đồng điệu hiếm có giữa hai tâm hồn trong tình yêu hoặc hợp tác.", "Cân bằng cho – nhận để tình cảm không nghiêng lệch.", "Nhân duyên tương phùng."),
            listOf("3", "Three of Cups", "3 Cốc", "Có", "Hội ngộ, bạn bè, niềm vui chung", "Thị phi nhóm, quá đà", "Thời điểm gắn kết cộng đồng, ăn mừng tin vui cùng người thân yêu.", "Cẩn trọng lời nói trong nhóm bạn và giữ cân bằng vui chơi.", "Duyên bằng hữu nâng đỡ."),
            listOf("4", "Four of Cups", "4 Cốc", "Không", "Chán nản, bỏ lỡ cơ hội", "Thức tỉnh, đón nhận lại", "Đừng mãi nhìn vào điều chưa hoàn hảo mà quên cơ hội tốt đang đưa tới.", "Bạn bắt đầu mở lòng trở lại với trải nghiệm mới.", "Bài học biết ơn hiện tại."),
            listOf("5", "Five of Cups", "5 Cốc", "Không", "Tiếc nuối, mất mát cảm xúc", "Tha thứ, nhìn về phía trước", "Cho phép mình buồn, nhưng nhớ rằng phía sau bạn vẫn còn những điều quý giá nguyên vẹn.", "Đã tới lúc buông nỗi tiếc nuối cũ để chữa lành.", "Buông bỏ ký ức đau thương."),
            listOf("6", "Six of Cups", "6 Cốc", "Có", "Kỷ niệm, người cũ, sự hồn nhiên", "Mắc kẹt quá khứ", "Hoài niệm đẹp, sự tái ngộ hoặc lòng tử tế giản dị mang lại hơi ấm.", "Trân trọng kỷ niệm nhưng đừng để nó ngăn bước hiện tại.", "Gặp lại mối duyên xưa thân thuộc."),
            listOf("7", "Seven of Cups", "7 Cốc", "Chờ đợi", "Nhiều lựa chọn, mơ mộng, ảo ảnh", "Tỉnh táo, chọn rõ ràng", "Đừng để quá nhiều viễn cảnh hào nhoáng làm rối mắt; chọn điều thực tế và có giá trị nhất.", "Sự sáng suốt trở lại giúp bạn chốt đúng mục tiêu.", "Phân biệt ước mơ và ảo tưởng."),
            listOf("8", "Eight of Cups", "8 Cốc", "Không", "Rời đi tìm chân lý cao hơn", "Ngần ngại chưa dám buông", "Dù ổn định bề ngoài nhưng tâm hồn khao khát chiều sâu hơn. Rời đi để trưởng thành.", "Hãy trung thực với cảm giác trống rỗng bên trong.", "Chuyển hóa hành trình tâm linh."),
            listOf("9", "Nine of Cups", "9 Cốc", "Có", "Ước nguyện thành tựu, hài lòng", "Tham lam, thiếu trọn vẹn", "Lá bài điều ước — sự mãn nguyện về tình cảm, sức khỏe hoặc thành quả cá nhân.", "Hạnh phúc bền lâu nằm ở sự biết đủ.", "Phước báu viên mãn hiện tiền."),
            listOf("10", "Ten of Cups", "10 Cốc", "Có", "Gia đạo bình an, viên mãn dài lâu", "Kỳ vọng lệch pha", "Bức tranh hòa thuận, yêu thương trọn vẹn và an yên tinh thần.", "Đối thoại chân thành giúp khôi phục hơi ấm gia đình.", "Nghiệp lành gia đình hòa hợp."),
            listOf("P", "Page of Cups", "Tiểu Đồng Cốc", "Có", "Lời tỏ tình, trực giác nhạy, sáng tạo", "Mơ mộng quá, dễ tổn thương", "Tin vui ngọt ngào, lời xin lỗi chân thành hoặc cảm hứng nghệ thuật bất ngờ.", "Đừng suy diễn quá xa; kiểm chứng nhẹ nhàng.", "Tâm hồn tinh tế, giàu cảm xúc."),
            listOf("Kn", "Knight of Cups", "Hiệp Sĩ Cốc", "Có", "Lãng mạn, lời đề nghị chân thành", "Thiếu thực tế, thất thường", "Một đề xuất đầy thiện chí hoặc bước tiến lãng mạn đang đến gần.", "Giữ chân trên mặt đất trước những lời hứa quá ngọt ngào.", "Sứ giả của hòa bình và thi vị."),
            listOf("Q", "Queen of Cups", "Hoàng Hậu Cốc", "Có", "Thấu cảm, trực giác sâu, dịu dàng", "Quá nhạy cảm, cạn năng lượng", "Lắng nghe trái tim và dẫn dắt bằng lòng nhân hậu sẽ hóa giải mọi căng thẳng.", "Đặt ranh giới cảm xúc để không gánh thay nỗi buồn của người khác.", "Thiên phú chữa lành cảm xúc."),
            listOf("K", "King of Cups", "Vua Cốc", "Có", "Cân bằng cảm xúc, cố vấn khôn ngoan", "Che giấu cảm xúc, thao túng", "Làm chủ nội tâm vững vàng giữa sóng gió; lời khuyên của người đi trước rất hữu ích.", "Thể hiện cảm xúc chân thật thay vì dồn nén.", "Sự trưởng thành của trí tuệ cảm xúc.")
        ))
    }

    private val swords by lazy {
        suitCards(50, TarotSuit.SWORDS, "Nguyên tố Khí", listOf(
            listOf("A", "Ace of Swords", "Át Kiếm", "Có", "Sự thật sáng tỏ, quyết đoán, ý tưởng sắc", "Hiểu lầm, lời nói sắc lẹm", "Bước ngoặt về nhận thức giúp bạn cắt đứt mơ hồ và nhìn thẳng bản chất sự việc.", "Cẩn trọng trong diễn đạt để tránh làm tổn thương người xung quanh.", "Thanh gươm trí tuệ khai sáng."),
            listOf("2", "Two of Swords", "2 Kiếm", "Chờ đợi", "Lưỡng lự, bế tắc tạm thời", "Bắt đầu thấy rõ hướng đi", "Bạn đang tự che mắt trước một lựa chọn khó. Gom đủ dữ kiện rồi quyết định.", "Bức màn do dự được hạ xuống, đã đến lúc tiến bước.", "Bài học đối diện sự thật."),
            listOf("3", "Three of Swords", "3 Kiếm", "Không", "Đau lòng, sự thật phũ phàng", "Hàn gắn, vượt qua nỗi đau", "Nỗi buồn giúp giải phóng những kỳ vọng sai lệch. Cho phép bản thân được chữa lành.", "Những vết xước cũ đang dần khép miệng.", "Thanh lọc nỗi đau quá khứ."),
            listOf("4", "Four of Swords", "4 Kiếm", "Chờ đợi", "Nghỉ ngơi, thiền định, phục hồi", "Kiệt sức, quay lại guồng quay", "Tạm dừng để hồi phục trí lực trước khi đưa ra quyết định lớn tiếp theo.", "Đừng bỏ qua tín hiệu mệt mỏi của cơ thể và tâm trí.", "Khoảng lặng tái tạo nghiệp lực."),
            listOf("5", "Five of Swords", "5 Kiếm", "Không", "Thắng nhưng mất lòng, xung đột", "Chịu lùi bước, làm lành", "Tránh những cuộc tranh thắng thua không đem lại bình an thật sự.", "Ưu tiên hàn gắn và buông bỏ cái tôi.", "Bài học khiêm nhường."),
            listOf("6", "Six of Swords", "6 Kiếm", "Có", "Chuyển sang vùng nước êm hơn", "Khó dứt quá khứ", "Rời xa giai đoạn biến động để tiến tới sự bình ổn dần dần.", "Thích nghi chậm rãi sẽ giúp bạn nhẹ lòng hơn.", "Hành trình sang bờ bên kia."),
            listOf("7", "Seven of Swords", "7 Kiếm", "Không", "Chiến lược kín, đề phòng thiếu minh bạch", "Lộ sự thật, đối diện", "Hành động khôn ngoan nhưng hãy giữ sự chính trực và cảnh giác với thông tin ẩn.", "Nói thẳng một lần sẽ tốt hơn né tránh kéo dài.", "Thử thách sự trung thực."),
            listOf("8", "Eight of Swords", "8 Kiếm", "Không", "Tự trói buộc bởi nỗi sợ", "Tự tháo gỡ, tìm lại tự do", "Rào cản lớn nhất nằm trong suy nghĩ bi quan chứ không phải hoàn cảnh thật.", "Bạn đang nhận ra lối thoát vốn luôn ở ngay cạnh.", "Phá bỏ niềm tin giới hạn."),
            listOf("9", "Nine of Swords", "9 Kiếm", "Không", "Lo âu, mất ngủ, tự dằn vặt", "Dịu bớt bất an, tìm hỗ trợ", "Phần lớn kịch bản xấu chỉ đang diễn ra trong tâm trí. Chia sẻ để nhẹ gánh.", "Bình minh đang tới sau những đêm dài suy nghĩ.", "Chữa lành nỗi sợ vô thức."),
            listOf("10", "Ten of Swords", "10 Kiếm", "Không", "Đáy chu kỳ, khép lại hoàn toàn", "Hồi phục, bắt đầu lại", "Điều tồi tệ nhất đã qua — từ đây chỉ còn con đường đi lên và tái sinh.", "Chậm rãi đứng dậy và rút ra bài học quý giá.", "Kết thúc để mở chương mới."),
            listOf("P", "Page of Swords", "Tiểu Đồng Kiếm", "Trung lập", "Tò mò, thông tin mới, nhạy bén", "Nói vội, tin đồn", "Cơ hội học hỏi nhanh và phát hiện chi tiết quan trọng mà người khác bỏ qua.", "Kiểm tra nguồn tin kỹ trước khi lan truyền hoặc phản ứng.", "Trí óc linh hoạt, quan sát tinh."),
            listOf("Kn", "Knight of Swords", "Hiệp Sĩ Kiếm", "Có", "Hành động thần tốc, trực diện", "Vội vã, gây va chạm", "Quyết tâm cao giúp xử lý công việc nhanh gọn, nhưng cần thêm sự khéo léo.", "Hít thở sâu trước khi gửi tin nhắn hay phát biểu quan trọng.", "Sức mạnh ngôn từ và tư duy."),
            listOf("Q", "Queen of Swords", "Hoàng Hậu Kiếm", "Trung lập", "Sắc sảo, độc lập, thẳng thắn", "Khắt khe, lạnh lùng", "Phân tích rành mạch và công tâm giúp bạn đưa ra quyết định sáng suốt.", "Kết hợp thêm sự ấm áp để lời khuyên dễ được đón nhận.", "Trí tuệ tỉnh táo, minh bạch."),
            listOf("K", "King of Swords", "Vua Kiếm", "Trung lập", "Logic đỉnh cao, công minh, chuyên gia", "Cứng nhắc, xa cách", "Tư duy chiến lược, pháp lý hoặc chuyên môn sâu là chìa khóa thành công lúc này.", "Đừng chỉ dùng lý trí mà quên lắng nghe phần con người.", "Quyền năng của chân lý.")
        ))
    }

    private val pentacles by lazy {
        suitCards(64, TarotSuit.PENTACLES, "Nguyên tố Thổ", listOf(
            listOf("A", "Ace of Pentacles", "Át Tiền", "Có", "Cơ hội tài lộc mới, nền tảng vững", "Bỏ lỡ cơ hội, chi thiếu cân đối", "Hạt giống thịnh vượng về tài chính, công việc hoặc sức khỏe vừa được gieo xuống.", "Xem xét lại kế hoạch ngân sách để tận dụng tốt nguồn lực sẵn có.", "Phước điền vật chất khởi sinh."),
            listOf("2", "Two of Pentacles", "2 Tiền", "Trung lập", "Xoay xở linh hoạt, cân bằng", "Quá tải lịch trình, mất cân đối", "Bạn vẫn giữ được nhịp cân bằng nếu ưu tiên rõ việc quan trọng nhất.", "Đơn giản hóa bớt các cam kết không thiết yếu.", "Kỹ năng điều phối dòng chảy."),
            listOf("3", "Three of Pentacles", "3 Tiền", "Có", "Hợp tác nhóm, nâng tay nghề", "Lệch vai trò, thiếu đồng thuận", "Làm việc cùng người có chuyên môn bổ trợ sẽ tạo ra thành phẩm xuất sắc.", "Làm rõ trách nhiệm từng người ngay từ đầu.", "Ghi nhận từ tài năng thực tế."),
            listOf("4", "Four of Pentacles", "4 Tiền", "Trung lập", "Tiết kiệm, giữ an toàn tài sản", "Bám víu quá mức, chi phóng tay", "Giữ kỷ luật tài chính là tốt, nhưng đừng để nỗi sợ thiếu thốn đóng băng dòng tiền.", "Học cách cho đi và đầu tư hợp lý cho giá trị dài hạn.", "Bài học tin vào sự đủ đầy."),
            listOf("5", "Five of Pentacles", "5 Tiền", "Không", "Khó khăn tạm thời, cảm giác thiếu", "Phục hồi, tìm thấy trợ giúp", "Đừng ngại gõ cửa sự giúp đỡ — giải pháp luôn gần hơn bạn nghĩ.", "Giai đoạn chật vật bắt đầu xoay chuyển sáng sủa.", "Vượt qua thử thách bằng kết nối."),
            listOf("6", "Six of Pentacles", "6 Tiền", "Có", "Hào phóng, cân bằng cho – nhận", "Thiếu sòng phẳng, phụ thuộc", "Sự sẻ chia chân thành mang lại dòng chảy thịnh vượng hai chiều.", "Giúp đỡ trong khả năng và giữ lòng tự trọng công bằng.", "Luật nhân quả tài lộc."),
            listOf("7", "Seven of Pentacles", "7 Tiền", "Chờ đợi", "Đợi vụ mùa, rà soát đầu tư", "Nóng ruột, đầu tư lệch hướng", "Kiên nhẫn đánh giá lại tiến độ; thành quả bền vững đang âm thầm lớn lên.", "Điều chỉnh phương pháp làm việc thay vì tăng giờ vô ích.", "Quả ngọt đến từ sự kiên trì."),
            listOf("8", "Eight of Pentacles", "8 Tiền", "Có", "Chăm chỉ, rèn luyện tinh xảo", "Chán nản, cẩu thả", "Sự tập trung trau dồi kỹ năng từng ngày sẽ mở ra vị thế vững vàng.", "Đừng bỏ cuộc ở giai đoạn rèn giũa lặp lại.", "Giá trị của sự tận tâm."),
            listOf("9", "Nine of Pentacles", "9 Tiền", "Có", "Tự chủ, sung túc, hưởng thành quả", "Sống quá bề ngoài, phụ thuộc", "Bạn xứng đáng tận hưởng thành quả từ chính đôi tay và kỷ luật của mình.", "Củng cố tự do tài chính dài lâu trước khi chi lớn.", "Thành tựu độc lập rực rỡ."),
            listOf("10", "Ten of Pentacles", "10 Tiền", "Có", "Thịnh vượng lâu dài, gia tộc, di sản", "Tranh chấp nhỏ, thiếu tầm nhìn", "Nền móng tài chính, bất động sản hoặc giá trị gia đình bền vững qua nhiều thế hệ.", "Lập kế hoạch tài chính minh bạch để giữ hòa khí.", "Phước báu tổ tiên và di sản."),
            listOf("P", "Page of Pentacles", "Tiểu Đồng Tiền", "Có", "Học kỹ năng mới, mục tiêu thực tế", "Thiếu tập trung, trì trệ", "Cơ hội học tập, chứng chỉ hoặc công việc mới đầy triển vọng dài hạn.", "Bắt tay làm từng bước nhỏ thật đều đặn.", "Mầm mống tri thức sinh tài."),
            listOf("Kn", "Knight of Pentacles", "Hiệp Sĩ Tiền", "Có", "Bền bỉ, đáng tin cậy, chậm mà chắc", "Cứng nhắc, chậm thay đổi", "Kỷ luật và trách nhiệm cao đảm bảo bạn hoàn thành xuất sắc mục tiêu.", "Thêm chút linh hoạt để không lỡ thời cơ.", "Sự vững chãi của đất mẹ."),
            listOf("Q", "Queen of Pentacles", "Hoàng Hậu Tiền", "Có", "Đảm đang, sung túc, chăm lo chu đáo", "Lo âu quá mức, bỏ quên bản thân", "Sự khéo léo dung hòa giữa công việc và mái ấm mang lại cuộc sống đủ đầy.", "Chăm sóc sức khỏe và niềm vui riêng của chính bạn.", "Năng lượng nuôi dưỡng trù phú."),
            listOf("K", "King of Pentacles", "Vua Tiền", "Có", "Thành đạt, quản trị tài chính xuất sắc", "Bảo thủ, đặt vật chất lên hết", "Tư duy thực tiễn và uy tín cao giúp bạn xây dựng cơ nghiệp vững mạnh.", "Nhớ cân bằng giá trị tinh thần song hành cùng thành công.", "Bậc thầy kiến tạo thịnh vượng.")
        ))
    }

    fun cardOfTheDay(julianDay: Int): TarotCard =
        allCards[((julianDay * 17) % allCards.size + allCards.size) % allCards.size]

    fun drawSpread(spreadType: Int): List<DrawnTarotCard> {
        val shuffled = allCards.shuffled()
        val positions = when (spreadType) {
            1 -> listOf("Thông điệp cốt lõi")
            3 -> listOf("Quá khứ", "Hiện tại", "Tương lai")
            else -> listOf("Tình huống hiện tại", "Thử thách ẩn", "Gốc rễ quá khứ", "Lời khuyên", "Kết quả xu hướng")
        }
        return positions.mapIndexed { idx, label ->
            DrawnTarotCard(
                card = shuffled[idx],
                reversed = (0..100).random() < 32,
                positionLabel = label
            )
        }
    }
}
