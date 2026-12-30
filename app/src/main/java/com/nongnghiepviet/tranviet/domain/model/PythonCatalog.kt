package com.nongnghiepviet.tranviet.domain.model

data class PythonGenusInfo(
    val genus: String,
    val vietnameseName: String,
    val typicalSpecies: List<String>,
    val maxLengthMeters: String,
    val idealTempRange: String,
    val idealHumidityRange: String,
    val habitat: String,
    val safetyNote: String,
    val description: String
)

object PythonCatalog {
    val genera: List<PythonGenusInfo> = listOf(
        PythonGenusInfo(
            genus = "Python",
            vietnameseName = "Chi Trăn chính danh (Trăn gấm, Trăn đất)",
            typicalSpecies = listOf(
                "Trăn gấm (Python / Malayopython reticulatus)",
                "Trăn đất / Trăn mốc (Python bivittatus)",
                "Trăn bóng (Python regius)",
                "Trăn cộc (Python brongersmai)"
            ),
            maxLengthMeters = "Tới 10 m (ghi nhận kỷ lục ~10–15 m ở Trăn gấm)",
            idealTempRange = "28 – 32°C",
            idealHumidityRange = "65 – 80%",
            habitat = "Rừng nhiệt đới Đông Nam Á, vùng ngập nước, đồng bằng",
            safetyNote = "Cảnh báo cao: Trăn gấm và Trăn đất kích thước lớn có lực siết cực mạnh, cần chuồng chốt khóa kép và ít nhất 2 người khi thao tác cá thể > 3 m.",
            description = "Chi phổ biến nhất tại các trang trại Việt Nam. Trăn gấm là loài trăn dài nhất thế giới còn tồn tại; không có nọc độc nhưng săn mồi bằng lực siết cơ thể mạnh mẽ."
        ),
        PythonGenusInfo(
            genus = "Morelia",
            vietnameseName = "Chi Trăn cây & Trăn bụi",
            typicalSpecies = listOf(
                "Trăn bụi (Scrub Python — Morelia / Simalia amethistina)",
                "Trăn cây xanh (Morelia viridis)",
                "Trăn thảm (Morelia spilota)"
            ),
            maxLengthMeters = "Hơn 8,5 m (Trăn bụi)",
            idealTempRange = "26 – 31°C",
            idealHumidityRange = "60 – 85%",
            habitat = "Rừng mưa nhiệt đới Úc, Papua New Guinea, Indonesia",
            safetyNote = "Trăn bụi (Scrub Python) không có nọc độc nhưng có thể dài hơn 8,5 m, là một trong những loài trăn lớn nhất thế giới; đòi hỏi chuồng cao thoáng và chốt khóa chịu lực.",
            description = "Nhóm trăn leo trèo giỏi, thích nghi bán cây hoặc rừng bụi rậm. Nhiều loài có sắc tố đẹp và yêu cầu cành leo cùng độ ẩm ổn định."
        ),
        PythonGenusInfo(
            genus = "Antaresia",
            vietnameseName = "Chi Trăn lùn đốm Úc",
            typicalSpecies = listOf(
                "Trăn đốm (Antaresia maculosa)",
                "Trăn trẻ em (Antaresia childreni)",
                "Trăn đồi đá (Antaresia stimsoni)"
            ),
            maxLengthMeters = "0,8 – 1,5 m",
            idealTempRange = "27 – 32°C",
            idealHumidityRange = "45 – 60%",
            habitat = "Vùng đồi đá, hang hốc bán khô hạn tại Úc",
            safetyNote = "Kích thước nhỏ gọn, dễ thao tác; vẫn cần đảm bảo khe hở chuồng kín vì cá thể nhỏ dễ luồn lách thoát chuồng.",
            description = "Chi trăn có kích thước nhỏ nhất trong họ Pythonidae, tuổi thọ cao, tiêu thụ mồi ít (chuột nhỏ) và phù hợp không gian chuồng vừa phải."
        ),
        PythonGenusInfo(
            genus = "Apodora",
            vietnameseName = "Chi Trăn ô-liu Papua",
            typicalSpecies = listOf("Trăn ô-liu Papua (Apodora papuana)"),
            maxLengthMeters = "3,5 – 4,5 m",
            idealTempRange = "27 – 31°C",
            idealHumidityRange = "70 – 85%",
            habitat = "Rừng ẩm và trảng cỏ New Guinea",
            safetyNote = "Cá thể trưởng thành khỏe, thân cơ bắp dài trên 3,5 m; cần thận trọng khi cho ăn và vệ sinh chuồng.",
            description = "Loài trăn lớn có khả năng đổi sắc nhẹ từ nâu ô-liu sang vàng mù tạt, hoạt động về đêm và ưa khu vực gần nguồn nước."
        ),
        PythonGenusInfo(
            genus = "Aspidites",
            vietnameseName = "Chi Trăn đầu đen & Woma",
            typicalSpecies = listOf(
                "Trăn đầu đen (Aspidites melanocephalus)",
                "Trăn Woma (Aspidites ramsayi)"
            ),
            maxLengthMeters = "2,0 – 3,0 m",
            idealTempRange = "28 – 34°C",
            idealHumidityRange = "40 – 55%",
            habitat = "Vùng sa mạc, savan khô nóng miền Bắc và Trung Úc",
            safetyNote = "Không có hố cảm nhiệt trên môi nhưng phản xạ đớp mồi rất nhanh; luôn dùng kẹp dài khi đưa mồi.",
            description = "Sống trên mặt đất, thích đào hang. Ưa nền chuồng khô ráo, điểm sưởi ấm và không gian ẩn nấp rộng."
        ),
        PythonGenusInfo(
            genus = "Bothrochilus",
            vietnameseName = "Chi Trăn vòng Bismarck",
            typicalSpecies = listOf("Trăn vòng Bismarck (Bothrochilus boa)"),
            maxLengthMeters = "1,5 – 1,8 m",
            idealTempRange = "26 – 30°C",
            idealHumidityRange = "70 – 85%",
            habitat = "Rừng mưa và đất trồng ẩm quần đảo Bismarck",
            safetyNote = "Tính cách nhạy cảm ánh sáng mạnh, cần nhiều hang trú ẩn để giảm stress.",
            description = "Nổi bật với hoa văn khoang cam-đen khi còn non và chuyển sang ánh kim xanh đen óng ánh khi trưởng thành."
        ),
        PythonGenusInfo(
            genus = "Leiopython",
            vietnameseName = "Chi Trăn môi trắng",
            typicalSpecies = listOf("Trăn môi trắng (Leiopython albertisii)"),
            maxLengthMeters = "2,0 – 3,0 m",
            idealTempRange = "26 – 30°C",
            idealHumidityRange = "75 – 85%",
            habitat = "Rừng mưa ẩm ven suối Papua New Guinea",
            safetyNote = "Phản ứng nhanh khi bị giật mình; cần mở chuồng nhẹ nhàng và kiểm soát độ ẩm tốt để tránh sót da khi lột xác.",
            description = "Thân bóng ánh cầu vồng với vảy môi trắng đặc trưng, ưa môi trường ẩm cao và bể nước lớn để ngâm mình trước kỳ lột xác."
        ),
        PythonGenusInfo(
            genus = "Liasis",
            vietnameseName = "Chi Trăn nước & Trăn ô-liu Úc",
            typicalSpecies = listOf(
                "Trăn nước nâu (Liasis fuscus)",
                "Trăn ô-liu (Liasis olivaceus)",
                "Trăn Macklot (Liasis mackloti)"
            ),
            maxLengthMeters = "3,0 – 4,5 m",
            idealTempRange = "27 – 32°C",
            idealHumidityRange = "65 – 80%",
            habitat = "Vùng đầm lầy, ven sông suối nhiệt đới",
            safetyNote = "Trăn ô-liu trưởng thành dài trên 4 m có lực siết mạnh; chuồng cần khay nước lớn và chốt cửa chắc chắn.",
            description = "Thích nghi tốt với môi trường gần nước, tốc độ sinh trưởng nhanh và khả năng thích ứng tốt trong điều kiện chăn nuôi kiểm soát."
        )
    )

    val genusNames: List<String> = genera.map { it.genus }

    val pythonStatuses: List<String> = listOf(
        "Khỏe mạnh",
        "Sắp lột xác",
        "Đang mang thai",
        "Cần theo dõi",
        "Đã xuất chuồng"
    )

    val genders: List<String> = listOf("Đực", "Cái", "Chưa rõ")

    val pythonLogTypes: List<String> = listOf(
        "Cho ăn",
        "Lột xác",
        "Cân đo",
        "Kiểm tra sức khỏe"
    )

    val enclosureStatuses: List<String> = listOf(
        "An toàn",
        "Cần bảo trì",
        "Đang khử trùng",
        "Trống"
    )

    val lockTypes: List<String> = listOf(
        "Khóa chốt kép",
        "Khóa số an toàn",
        "Chốt đơn"
    )

    val enclosureLogTypes: List<String> = listOf(
        "Vệ sinh & khử trùng",
        "Kiểm tra chốt khóa",
        "Đo nhiệt – ẩm",
        "Bảo trì sưởi"
    )

    val breedingStatuses: List<String> = listOf(
        "Đang phối",
        "Đang ấp",
        "Đã nở",
        "Hoàn tất"
    )

    val breedingLogTypes: List<String> = listOf(
        "Phối giống",
        "Đẻ trứng",
        "Soi trứng",
        "Kiểm tra lò ấp",
        "Nở con"
    )

    val supplyCategories: List<String> = listOf(
        "Thức ăn / Mồi",
        "Thuốc & Sát trùng",
        "Thiết bị sưởi / Ẩm",
        "Vật tư chuồng"
    )

    val financeTypes: List<String> = listOf("Thu", "Chi")

    val financeIncomeCategories: List<String> = listOf(
        "Xuất chuồng hợp pháp (giống)",
        "Xuất chuồng hợp pháp (thương phẩm)",
        "Thu khác"
    )

    val financeExpenseCategories: List<String> = listOf(
        "Mua mồi / Thức ăn",
        "Điện nước & Sưởi",
        "Thuốc & Khử trùng",
        "Sửa chữa chuồng trại",
        "Chi khác"
    )

    val scheduleTaskTypes: List<String> = listOf(
        "Cho ăn",
        "Vệ sinh chuồng",
        "Kiểm tra lột xác",
        "Cân đo định kỳ",
        "Kiểm tra chốt khóa"
    )
}

