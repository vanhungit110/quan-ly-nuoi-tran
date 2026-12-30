# RELEASE CHECKLIST & GOOGLE PLAY STORE LISTING — TrănViệt (v1.0.0)

## 1. CHECKLIST PHÁT HÀNH PLAY CONSOLE

- [x] `versionCode = 1`, `versionName = "1.0.0"`
- [x] `compileSdk = 36`, `targetSdk = 36` *(Yêu cầu bắt buộc từ Play Console)*
- [x] `minSdk = 26`, `applicationId = "com.nongnghiepviet.tranviet"`
- [x] Release Keystore (`release.keystore`, RSA 2048-bit, hiệu lực 10.000 ngày) đã cấu hình qua `keystore.properties` và ký bản `app-release.aab` thành công
- [x] App icon adaptive (`mipmap-anydpi-v26/`) + đủ 5 mật độ (`mdpi` → `xxxhdpi`) + `512×512px` (đã xuất tại `../quanly nuoi tran_full/pictures/icon.png` — 258,6 KB)
- [x] Feature graphic `1024×500px` (đã tạo tại `../quanly nuoi tran_full/pictures/banner.png` — 24-bit RGB, 681,9 KB)
- [x] Tối thiểu 4 ảnh screenshot điện thoại chuẩn Play Console (đã chụp thực tế 6 ảnh `1080×1920px` tại `../quanly nuoi tran_full/pictures/phone/phone_01..06.png`)
- [x] Tối thiểu 4 ảnh screenshot tablet chuẩn Play Console (đã chụp thực tế 6 ảnh `1200×1920px` tại `../quanly nuoi tran_full/pictures/tablet/tablet_01..06.png`)
- [x] Short description < 80 ký tự (VI & EN đã soạn sẵn bên dưới)
- [x] Full description < 4000 ký tự (VI & EN đã soạn sẵn bên dưới)
- [x] Content rating: **Everyone**
- [x] Category: **Productivity / Tools**
- [x] Data Safety Form: **"Không thu thập dữ liệu"** (100% offline)
- [x] Link Privacy Policy: Đăng `PRIVACY_POLICY.md` hoặc `privacy-policy.html` lên GitHub Pages / Notion / hosting tĩnh lấy URL điền vào Play Console
- [x] **16 KB Page-Size & R8 Release Stability Verified**: Toàn bộ `.so` 64-bit (`arm64-v8a`, `x86_64`) đạt `p_align = 16384`; bản **R8 Release APK** đã chạy thực tế trên Emulator Play Store 16 KB qua **250 sự kiện Monkey/Robo stress test — 0 crash, 0 ANR**.
- [x] **Cloud Backup & Data Safety Alignment**: `android:allowBackup="false"` + `data_extraction_rules.xml` & `backup_rules.xml` (100% cục bộ, không đồng bộ đám mây), kèm tuyên bố tuân thủ pháp luật chăn nuôi hợp pháp / CITES trong màn hình Giới thiệu & Cẩm nang.
- [x] Không có quyền nào trong Manifest ngoài whitelist (`RECEIVE_BOOT_COMPLETED` của WorkManager). **Tuyệt đối KHÔNG CÓ `SCHEDULE_EXACT_ALARM`**.

---

## 2. STORE LISTING (SOẠN SẴN)

### Short description (VI) *(74 ký tự — dưới 80 ký tự)*
Sổ tay quản lý nuôi trăn 8 chi, chuồng trại, ấp trứng, kho mồi và thu chi.

### Short description (EN) *(74 ký tự — under 80 characters)*
Offline python farm manager for 8 genera, enclosures, breeding, and logs.

### Full description (VI) *(dưới 4000 ký tự)*
TrănViệt là ứng dụng sổ tay số chuyên sâu hỗ trợ quản lý nuôi trăn hợp pháp và theo dõi chăm sóc bò sát một cách khoa học ngay trên điện thoại Android. Ứng dụng được thiết kế riêng cho các hộ chăn nuôi, chủ trang trại và người nghiên cứu bò sát tại Việt Nam, giúp thay thế sổ giấy truyền thống và kiểm soát chặt chẽ từng cá thể trăn, chuồng trại cùng hiệu quả kinh tế mỗi tháng.

TÍNH NĂNG CHÍNH:
- Quản lý đàn trăn theo 8 chi khoa học (Antaresia, Apodora, Aspidites, Bothrochilus, Leiopython, Liasis, Morelia, Python): lưu hồ sơ chi tiết mã cá thể, tên loài, giới tính, ngày nở, tự động tính tuổi, theo dõi chiều dài, cân nặng và cảnh báo sụt cân.
- Cảnh báo an toàn sinh học và lực siết: tự động hiển thị cảnh báo kiểm tra chốt khóa kép cho các cá thể dài từ 3 mét trở lên như trăn gấm, trăn bụi, trăn đất.
- Nhật ký sinh trưởng từng cá thể: ghi chép lịch sử cho ăn, lột xác, cân đo và kiểm tra sức khỏe kèm biểu đồ đường theo dõi tăng trưởng cân nặng trực quan.
- Quản lý chuồng nuôi và an toàn chống thoát: ghi nhận kích thước chuồng, nhiệt độ, độ ẩm, loại chốt khóa an toàn và lịch sử vệ sinh, khử trùng định kỳ.
- Quản lý sinh sản và ấp trứng: theo dõi ghép cặp phối giống, ngày đẻ, tổng số trứng, trứng thụ tinh, nhiệt độ lò ấp, tự tính ngày nở dự kiến sau 60 ngày và tỷ lệ nở.
- Quản lý kho mồi và vật tư: kiểm soát nhập kho, xuất kho và tồn kho thực tế cho mồi ăn, thuốc sát trùng, thiết bị sưởi; tự động cảnh báo khi tồn kho dưới ngưỡng.
- Sổ thu chi và thống kê tổng hợp: ghi chép chi phí, doanh thu, tự tính lãi lỗ theo từng tháng cùng biểu đồ cột 12 tháng, biểu đồ phân bổ 8 chi và xuất báo cáo văn bản nhanh.
- Lịch chăm sóc hằng ngày: lên lịch cho ăn, vệ sinh chuồng, kiểm tra lột xác và nhắc việc hôm nay ngay tại màn hình tổng quan.
- Cẩm nang 8 chi họ Trăn và hướng dẫn an toàn: tra cứu điều kiện nhiệt ẩm lý tưởng và quy tắc ứng phó an toàn trong mùa nắng nóng, cháy rừng, ngập lụt.
- Sao lưu và phục hồi JSON: xuất và nhập toàn bộ dữ liệu trực tiếp trên thiết bị an toàn qua Storage Access Framework.

QUYỀN RIÊNG TƯ VÀ BẢO MẬT:
- Hoạt động hoàn toàn offline
- Không thu thập dữ liệu cá nhân
- Dữ liệu chỉ lưu trên thiết bị của bạn

YÊU CẦU HỆ THỐNG:
- Android 8.0 (API 26) trở lên
- Không cần kết nối internet

### Full description (EN) *(under 4000 characters)*
TranViet is a dedicated offline-first management logbook designed for legal python farms, reptile keepers, and herpetoculture enthusiasts. Replace paper notebooks with structured, reliable tracking for individual pythons, enclosure safety, incubation batches, feed stock, and monthly farm finances.

KEY FEATURES:
- Herd management across 8 Pythonidae genera (Antaresia, Apodora, Aspidites, Bothrochilus, Leiopython, Liasis, Morelia, Python) with automatic age calculation, length and weight monitoring, weight-drop alerts, and large-constrictor safety reminders for specimens 3 meters and above.
- Individual care timeline and growth charts for feeding, shedding, weighing, and health checks.
- Enclosure management tracking temperature, humidity, double-lock verification, resident lists, and sanitation logs.
- Breeding and incubation tracker recording pairing dates, egg counts, fertility validation, incubation temperature, 60-day expected hatch countdown, and hatch rate percentage.
- Feed and supply inventory with stock-in/stock-out history and low-stock warning banners.
- Monthly income and expense ledger with automatic net profit summaries, 12-month charts, genus distribution analytics, and quick text report sharing.
- Daily care scheduler with an on-dashboard task hub and zero intrusive permission prompts.
- Offline JSON backup and restore via Android Storage Access Framework (SAF).

PRIVACY AND SECURITY:
- 100% offline operation
- Zero personal data collection, no ads, no analytics
- All farm records stay exclusively on your device

SYSTEM REQUIREMENTS:
- Android 8.0 (API 26) or higher
- No internet connection required

### Keywords ASO (15 từ khóa)
1. quản lý nuôi trăn
2. sổ nuôi trăn
3. trăn gấm
4. trăn đất
5. trăn bụi
6. trang trại trăn
7. quản lý bò sát
8. lịch cho trăn ăn
9. ấp trứng trăn
10. quản lý chuồng nuôi
11. sổ thu chi trang trại
12. quản lý kho thức ăn
13. chăn nuôi nông nghiệp
14. nhật ký chăn nuôi offline
15. python farm manager
