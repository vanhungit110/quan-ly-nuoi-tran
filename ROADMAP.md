# TrănViệt — Ứng Dụng Quản Lý Nuôi Trăn Toàn Diện

> **Trạng thái hợp đồng kế hoạch**: ĐÃ CHỐT (Giai đoạn 1 — hoàn thành trước mọi file mã nguồn)
> **Định hướng giao diện**: Đồng bộ 100% bảng màu từ bộ nhận diện (`store_assets/app_icon_512.png` & `store_assets/feature_banner_1024x500.png`), áp dụng nguyên tắc thiết kế thực dụng, chống mẫu rập khuôn (tactile editorial agriculture), kiến trúc sạch tách biệt domain/data/presentation và kiểm thử chặt chẽ.

---

## 1. THÔNG TIN DỰ ÁN

- **Đề xuất tên app (3 phương án)**:
  1. **TrănViệt** *(Chốt chọn — ngắn gọn, đậm bản sắc nông nghiệp Việt Nam, dễ nhớ, dễ tìm kiếm trên Google Play)*
  2. Sổ Nuôi Trăn *(rõ nghĩa nhưng phổ thông, khó định vị thương hiệu)*
  3. Trại Trăn 360 *(phù hợp quy mô lớn nhưng kém gần gũi với hộ nuôi nhỏ lẻ)*
- **Tên hiển thị**: `TrănViệt` (Play Store Title: `TrănViệt — Quản Lý Nuôi Trăn`)
- **Package name**: `com.nongnghiepviet.tranviet`
- **Version**: `1.0.0` (`versionCode = 1`, `versionName = "1.0.0"`)
- **Target publish**: Google Play Console — Production (`.aab`)
- **Ngôn ngữ UI**: Tiếng Việt 100% (quản lý tập trung tại `res/values/strings.xml`, không hardcode)
- **Tech Stack (Chốt cứng)**:
  - Ngôn ngữ: Kotlin `2.0.21`
  - UI Framework: Jetpack Compose + Material Design 3 (Compose BOM `2025.03.00`), 100% Compose (không XML layout, không Fragment)
  - Kiến trúc: MVVM + Repository + Clean Architecture (`data` / `domain` / `presentation`)
  - Điều hướng: Navigation Compose `2.8.5` (`NavHost` + `NavController`)
  - Cơ sở dữ liệu: Room `2.7.0` + KSP `2.0.21-1.0.28` *(điều chỉnh từ `2.0.21-1.0.29` do `2.0.21-1.0.28` là bản phát hành chính thức mới nhất cho Kotlin 2.0.21 trên Maven Central)* (không dùng KAPT)
  - Dependency Injection: Dagger Hilt `2.54` + Hilt Navigation Compose `1.2.0`
  - Bất đồng bộ: Kotlin Coroutines `1.9.0` + `StateFlow` / `SharedFlow`
  - Biểu đồ: Vico `2.0.1` (`compose-m3`)
  - Tùy chọn người dùng: DataStore Preferences `1.1.2`
  - Tác vụ nền: WorkManager `2.10.0` + Hilt Work `1.2.0`
  - Ảnh local: Coil `2.7.0` (`coil-compose`)
  - Build System: Gradle Kotlin DSL (`.gradle.kts`) + Version Catalog (`gradle/libs.versions.toml`)
  - AGP: `8.8.0`
  - SDK: `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`
  - Định dạng phát hành: Android App Bundle (`.aab`)

---

## 2. MÔ TẢ & MỤC TIÊU

**TrănViệt** là sổ tay số toàn diện, hoạt động 100% ngoại tuyến (offline-first) dành cho hộ chăn nuôi trăn, trang trại bò sát hợp pháp và người nghiên cứu/chăm sóc họ Trăn (*Pythonidae*) tại Việt Nam. Ứng dụng giúp theo dõi chi tiết từng cá thể thuộc 8 chi trăn (*Antaresia, Apodora, Aspidites, Bothrochilus, Leiopython, Liasis, Morelia, Python*), nhật ký cho ăn – lột xác – tăng trưởng, kiểm soát nhiệt-ẩm và chốt khóa an toàn chuồng nuôi, quản lý phối giống/ấp trứng, tồn kho mồi/vật tư và sổ thu – chi lãi/lỗ theo tháng. Đồng thời tích hợp cẩm nang sinh học & quy tắc an toàn sinh học (lực siết của trăn lớn như Trăn gấm, Trăn bụi, ứng phó mùa nắng nóng/ngập lụt/cháy rừng) nhằm bảo vệ người nuôi và cộng đồng.

---

## 3. ĐỐI TƯỢNG NGƯỜI DÙNG & NGUYÊN TẮC UX

- **Người dùng mục tiêu**: Chủ trang trại trăn, hộ chăn nuôi nhỏ lẻ tại ĐBSCL, Đông Nam Bộ, miền Trung và người nuôi bò sát chuyên nghiệp tại Việt Nam.
- **Thiết bị**: Android tầm trung (5.5–6.7 inch), thao tác 1 tay, sử dụng trực tiếp tại khu vực chuồng nuôi có ánh sáng gắt hoặc tay ướt/bẩn.
- **Nguyên tắc giao diện (Anti-AI-Slop + Outdoor Tactile Design)**:
  - Chữ nội dung tối thiểu `14sp`, số liệu nhấn rõ bằng chữ đậm không in nghiêng (`FontStyle.Normal` cho mọi tiêu đề).
  - Vùng chạm (touch target) tối thiểu `48dp × 48dp`.
  - Bảng màu đất – rừng tràm tự nhiên tương phản cao (WCAG AA+), không dùng gradient tím-xanh rập khuôn, không hardcode mã màu trong Composable (100% qua `MaterialTheme.colorScheme`).
  - Thao tác tối giản: thêm nhanh ngay từ Dashboard, vuốt để xóa có Hoàn tác (Undo), biểu mẫu kiểm tra lỗi trực tiếp theo nghiệp vụ thực tế nuôi trăn.

---

## 4. DESIGN SYSTEM — BẢNG MÀU MATERIAL 3 (ĐỒNG BỘ ICON & BANNER)

> Màu sắc được trích xuất và đồng bộ trực tiếp từ `store_assets/app_icon_512.png` (nền xanh rừng `#2C5834`, vân trăn gấm vàng đồng `#C78D46` / nâu đất `#8C5A2B`, bụng trăn kem sáng `#F7F5EF`) và `store_assets/feature_banner_1024x500.png`.

| Token | Light Mode Hex | Dark Mode Hex | Vai trò & Lý do lựa chọn |
|---|---|---|---|
| **Seed Color** | `#2C5834` | `#2C5834` | Trích xuất trực tiếp từ nền App Icon & Banner — Xanh rừng nhiệt đới (môi trường bản địa của họ Trăn) |
| **Primary** | `#2C5834` | `#8FD99A` | Thanh tiêu đề, nút hành động chính, FAB, biểu tượng kích hoạt; độ tương phản cao ngoài trời |
| **OnPrimary** | `#FFFFFF` | `#0A3815` | Chữ/icon trên nền Primary |
| **PrimaryContainer** | `#D5EDD7` | `#16421F` | Nền badge icon thẻ, hộp nổi bật trạng thái tốt |
| **Secondary** | `#8C5A2B` | `#E8BC8A` | Màu nâu đất – vân vảy trăn gấm; dùng cho bộ lọc, thẻ phụ, đường xu hướng sinh trưởng |
| **SecondaryContainer** | `#F7E4CE` | `#5B3814` | Nền chip lọc, thẻ thông tin giống loài |
| **Tertiary** | `#B87324` | `#F2BE78` | Màu vàng hổ phách – đèn sưởi chuồng / nhắc lịch lột xác & ấp trứng |
| **TertiaryContainer** | `#FCE7C9` | `#633C09` | Nền thẻ cảnh báo nhẹ / mốc sự kiện sinh sản |
| **Background** | `#F7F5EF` | `#111612` | Giấy kem tự nhiên (bụng trăn) giảm chói mắt ngoài nắng; Dark mode dùng xanh đêm terrarium |
| **Surface** | `#FFFFFF` | `#1A201B` | Bề mặt thẻ `ElevatedCard` sắc nét |
| **SurfaceVariant** | `#EBE7DC` | `#262E27` | Nền thanh tìm kiếm, ô nhập, phân tách nhẹ |
| **Error** | `#BA1A1A` | `#FFB4AB` | Cảnh báo đỏ: trăn > 3m thiếu khóa an toàn, tồn kho mồi thấp, quá hạn cho ăn, số liệu âm |

- `dynamicColor = false` (bắt buộc để giữ nhận diện thương hiệu TrănViệt đồng bộ tuyệt đối với Icon & Banner trên mọi máy Android 12+).
- **Typography**: Roboto (system), weights `400` (Normal), `500` (Medium), `700` (Bold). Không dùng in nghiêng cho tiêu đề.
- **Icon style**: Material Icons Rounded (`Icons.Rounded.*`).
- **Corner radius**: `16dp` (Card), `12dp` (Button / OutlinedTextField), `8dp` (Chip / Badge).
- **Elevation**: `2dp` (ElevatedCard), `0dp` (NavigationBar).

---

## 5. DANH SÁCH MÀN HÌNH (24 DESTINATIONS)

| Mã | Tên Màn Hình | Mục Tiêu Nghiệp Vụ |
|---|---|---|
| **MH-01** | Splash Screen | Logo TrănViệt (từ icon đồng bộ), tên app, 1.8 giây, kiểm tra DataStore → Onboarding hoặc Home |
| **MH-02** | Onboarding (3 trang) | Giới thiệu 3 trụ cột (Đàn 8 chi trăn, Chuồng & An toàn, Kho & Tài chính), chỉ hiện lần đầu |
| **MH-03** | Home / Dashboard | Chào theo giờ, Banner thương hiệu, Summary cards, Cảnh báo ≤ 3 ngày / tồn kho thấp / an toàn trăn lớn, Quick Actions, Việc hôm nay, Vico Mini BarChart 7 ngày |
| **MH-04** | Danh Sách Đàn Trăn | Tìm kiếm real-time (300ms), lọc theo Chi/Trạng thái, sắp xếp (A–Z, Mới nhất, Cân nặng), vuốt xóa + Undo |
| **MH-05** | Chi Tiết Cá Thể Trăn | Thông số sinh học (chi, loài, tuổi tính từ ngày nở, dài m, nặng kg, nhập/hiện tại), cảnh báo lực siết nếu ≥ 3m, lịch sử chăm sóc, Sửa/Xóa |
| **MH-06** | Form Thêm/Sửa Trăn | Chọn 1 trong 8 chi *Pythonidae*, loài, mã số, ngày nở (DatePicker chặn tương lai), dài/nặng (chặn số âm), cảnh báo trọng lượng giảm, ConfirmDialog "Bỏ thay đổi?" |
| **MH-07** | Nhật Ký Cá Thể Trăn | Timeline cho ăn / lột xác / cân đo / y tế, biểu đồ tăng trưởng cân nặng Vico, thêm nhanh bản ghi nhật ký |
| **MH-08** | Danh Sách Chuồng Nuôi | Tìm kiếm, lọc theo trạng thái an toàn/bảo trì, sắp xếp, vuốt xóa + Undo |
| **MH-09** | Chi Tiết Chuồng Nuôi | Nhiệt độ °C, độ ẩm %, kích thước, trạng thái khóa 2 lớp, danh sách cá thể đang nuôi, lịch sử vệ sinh/kiểm tra |
| **MH-10** | Form Thêm/Sửa Chuồng | Validation nhiệt độ (15–45°C), độ ẩm (20–100%), kích thước, loại chốt khóa an toàn, lưu ý phòng thoát mùa ngập/nắng nóng |
| **MH-11** | Lịch Sử Chuồng Nuôi | Timeline vệ sinh khử trùng, kiểm tra chốt khóa, điều chỉnh đèn sưởi & độ ẩm |
| **MH-12** | Danh Sách Ổ Trứng / Phối Giống | Tìm kiếm, lọc (Đang phối / Đang ấp / Đã nở / Hoàn tất), sắp xếp, vuốt xóa + Undo |
| **MH-13** | Chi Tiết Ổ Trứng | Trăn bố/mẹ, ngày đẻ, số trứng, trứng thụ tinh, nhiệt độ ấp, tỷ lệ nở, đếm ngược ngày nở dự kiến |
| **MH-14** | Form Thêm/Sửa Ổ Trứng | Validation số trứng thụ tinh ≤ tổng trứng, ngày đẻ ≤ hôm nay, số con nở ≤ trứng thụ tinh |
| **MH-15** | Nhật Ký Ấp Trứng | Timeline soi trứng, đo ẩm độ/nhiệt độ lò ấp, ghi nhận nở con |
| **MH-16** | Cẩm Nang 8 Chi Trăn & An Toàn | Bách khoa 8 chi (*Antaresia, Apodora, Aspidites, Bothrochilus, Leiopython, Liasis, Morelia, Python*), kỷ lục Trăn bụi > 8.5m, Trăn gấm 10m+, *Titanoboa* 14m/1.1 tấn, quy tắc an toàn lực siết & ứng phó thiên tai |
| **MH-17** | Quản Lý Kho Mồi & Vật Tư | Danh sách mồi (chuột, gà, thỏ), thuốc sát trùng, đèn sưởi; nhập/xuất kho, lịch sử giao dịch, banner đỏ cảnh báo tồn kho thấp |
| **MH-18** | Sổ Thu – Chi | Ghi nhận khoản Thu / Chi theo danh mục, tổng hợp Thu / Chi / Lãi(Lỗ) theo tháng, Vico BarChart 12 tháng |
| **MH-19** | Thống Kê Tổng Hợp | Vico BarChart (số lượng/lần cho ăn 12 tháng), LineChart (xu hướng trọng lượng), DonutChart (phân bổ 8 chi & trạng thái), filter Tuần/Tháng/Quý/Năm, Export báo cáo text (`Intent.ACTION_SEND`) |
| **MH-20** | Lịch Chăm Sóc | Lịch cho ăn, vệ sinh chuồng, kiểm tra lột xác, cân đo; đánh dấu hoàn thành, thêm lịch mới, nhắc việc hôm nay |
| **MH-21** | Tìm Kiếm Toàn Cục | Tìm kiếm đa module trên cùng 1 màn hình (Đàn trăn, Chuồng nuôi, Ổ trứng, Kho vật tư, Lịch chăm sóc) |
| **MH-22** | Cài Đặt | Dark mode (Hệ thống/Sáng/Tối), Cỡ chữ (Nhỏ/Vừa/Lớn), Sao lưu/Phục hồi JSON (SAF), Xóa toàn bộ dữ liệu (xác nhận 2 bước nhập "XÓA"), Giới thiệu, Chính sách bảo mật |
| **MH-23** | Giới Thiệu App | Logo, tên TrănViệt, phiên bản `1.0.0`, thông tin nhà phát triển & mục đích ứng dụng |
| **MH-24** | Chính Sách Bảo Mật | Nội dung tiếng Việt đầy đủ, khẳng định 100% offline, không thu thập hay chia sẻ dữ liệu cá nhân |

---

## 6. SƠ ĐỒ ĐIỀU HƯỚNG (NAVIGATION FLOW)

```text
Splash (MH-01)
 ├── [lần đầu: isOnboardingDone == false] ──▶ Onboarding (MH-02) ──▶ Home (MH-03)
 └── [lần sau: isOnboardingDone == true]  ─────────────────────────▶ Home (MH-03)

Bottom Navigation Bar (5 Tab chính):
 ├── Tab 1: Tổng Quan (MH-03)
 │    ├── Tìm Kiếm Toàn Cục (MH-21)
 │    ├── Cẩm Nang 8 Chi & An Toàn (MH-16)
 │    ├── Chuồng Trại (MH-08) ──▶ Chi tiết (MH-09) ──▶ Sửa (MH-10) / Lịch sử (MH-11)
 │    ├── Sinh Sản & Ấp Trứng (MH-12) ──▶ Chi tiết (MH-13) ──▶ Sửa (MH-14) / Nhật ký (MH-15)
 │    └── Cài Đặt (MH-22) ──▶ Giới Thiệu (MH-23) / Chính Sách Bảo Mật (MH-24)
 ├── Tab 2: Đàn Trăn (MH-04)
 │    ├── Form Thêm/Sửa (MH-06)
 │    └── Chi Tiết Trăn (MH-05) ──▶ Sửa (MH-06) / Nhật Ký (MH-07)
 ├── Tab 3: Lịch (MH-20)
 ├── Tab 4: Kho & Thu-Chi (chuyển nhanh Kho MH-17 ↔ Sổ Thu-Chi MH-18)
 └── Tab 5: Thống Kê (MH-19)
```

---

## 7. DATA MODEL — ROOM ENTITIES

Mọi Entity bắt buộc có đủ 5 trường chuẩn: `id: Long (PK, autoGenerate)`, `notes: String = ""`, `isArchived: Boolean = false`, `createdAt: Long`, `updatedAt: Long`.

1. **`pythons` (`PythonEntity`)**:
   - `code: String` (Mã cá thể, vd: `TG-001`), `name: String`
   - `genus: String` (1 trong 8 chi: `Python`, `Morelia`, `Antaresia`, `Apodora`, `Aspidites`, `Bothrochilus`, `Leiopython`, `Liasis`)
   - `species: String` (vd: Trăn gấm, Trăn đất, Trăn bụi...)
   - `gender: String` (`Đực`, `Cái`, `Chưa rõ`)
   - `birthDate: Long` (epoch millis, bắt buộc ≤ hôm nay)
   - `initialWeightKg: Double`, `currentWeightKg: Double`, `lengthMeters: Double`
   - `enclosureId: Long?` (liên kết mềm tới `enclosures.id`)
   - `status: String` (`Khỏe mạnh`, `Sắp lột xác`, `Đang mang thai`, `Cần theo dõi`, `Đã xuất bán`)
   - `lastFedAt: Long?`, `lastShedAt: Long?`
2. **`python_logs` (`PythonLogEntity`)**:
   - `pythonId: Long` (FK `CASCADE` tới `pythons.id`)
   - `logType: String` (`Cho ăn`, `Lột xác`, `Cân đo`, `Kiểm tra sức khỏe`)
   - `eventDate: Long`, `weightKg: Double?`, `lengthMeters: Double?`, `preyDescription: String`
3. **`enclosures` (`EnclosureEntity`)**:
   - `code: String`, `name: String`, `sizeDescription: String`
   - `temperatureC: Double`, `humidityPercent: Double`
   - `lockType: String` (`Khóa chốt kép`, `Khóa số an toàn`, `Chốt đơn`)
   - `safetyVerified: Boolean`, `status: String` (`An toàn`, `Cần bảo trì`, `Đang khử trùng`, `Trống`)
4. **`enclosure_logs` (`EnclosureLogEntity`)**:
   - `enclosureId: Long` (FK `CASCADE` tới `enclosures.id`)
   - `actionType: String` (`Vệ sinh & khử trùng`, `Kiểm tra chốt khóa`, `Đo nhiệt – ẩm`, `Bảo trì sưởi`)
   - `eventDate: Long`, `temperatureC: Double?`, `humidityPercent: Double?`
5. **`breeding_batches` (`BreedingBatchEntity`)**:
   - `batchCode: String`, `malePythonName: String`, `femalePythonName: String`, `genus: String`
   - `matingDate: Long`, `layDate: Long?`, `expectedHatchDate: Long?`
   - `totalEggs: Int`, `fertileEggs: Int`, `hatchedCount: Int`, `incubationTempC: Double`
   - `status: String` (`Đang phối`, `Đang ấp`, `Đã nở`, `Hoàn tất`)
6. **`breeding_logs` (`BreedingLogEntity`)**:
   - `batchId: Long` (FK `CASCADE` tới `breeding_batches.id`)
   - `eventType: String` (`Phối giống`, `Đẻ trứng`, `Soi trứng`, `Kiểm tra lò ấp`, `Nở con`)
   - `eventDate: Long`, `temperatureC: Double?`, `humidityPercent: Double?`
7. **`supplies` (`SupplyEntity`)**:
   - `name: String`, `category: String` (`Thức ăn / Mồi`, `Thuốc & Sát trùng`, `Thiết bị sưởi / Ẩm`, `Vật tư chuồng`)
   - `unit: String`, `quantity: Double`, `minThreshold: Double`, `unitPrice: Long`
8. **`supply_transactions` (`SupplyTransactionEntity`)**:
   - `supplyId: Long` (FK `CASCADE` tới `supplies.id`)
   - `type: String` (`Nhập kho`, `Xuất kho`), `quantity: Double`, `totalCost: Long`, `transactionDate: Long`
9. **`finance_transactions` (`FinanceTransactionEntity`)**:
   - `type: String` (`Thu`, `Chi`), `amount: Long`, `category: String`, `title: String`, `transactionDate: Long`
10. **`care_schedules` (`CareScheduleEntity`)**:
    - `title: String`, `taskType: String` (`Cho ăn`, `Vệ sinh chuồng`, `Kiểm tra lột xác`, `Cân đo định kỳ`, `Kiểm tra chốt khóa`)
    - `targetName: String`, `targetPythonId: Long?`, `scheduledDate: Long`, `isCompleted: Boolean`

---

## 8. DANH SÁCH CHỨC NĂNG (19 CHỨC NĂNG CỐT LÕI)

- **CF01. Dashboard tổng quan**: Lời chào theo giờ, thống kê nhanh Đàn trăn / Chuồng / Ổ trứng / Tồn kho thấp, việc hôm nay, cảnh báo hạn ≤ 3 ngày và cảnh báo an toàn trăn dài ≥ 3m.
- **CF02. Onboarding 3 trang**: Giới thiệu trực quan chỉ hiển thị lần mở đầu tiên, lưu cờ `isOnboardingDone` trong DataStore.
- **CF03. CRUD đa module**: Thêm, xem chi tiết, sửa, xóa mềm/xóa có ConfirmDialog cho Đàn trăn, Chuồng nuôi, Ổ trứng, Kho vật tư, Thu-Chi, Lịch chăm sóc.
- **CF04. Validation biểu mẫu chặt chẽ**: Bắt buộc tên/mã, chặn số âm, chặn ngày sinh/đẻ > hôm nay, kiểm tra trứng thụ tinh ≤ tổng trứng, cảnh báo trọng lượng hiện tại < trọng lượng nhập, hỏi "Bỏ thay đổi?" khi nhấn Back giữa chừng.
- **CF05. Swipe-to-delete + Undo Snackbar**: Vuốt trái xóa nhanh trên danh sách, kèm Snackbar cho phép Hoàn tác ngay.
- **CF06. Tìm kiếm real-time (debounce 300ms)**: Truy vấn Room `LIKE` không gây giật lag.
- **CF07. Lọc đa tiêu chí**: Chip cuộn ngang lọc theo 8 chi trăn, trạng thái sức khỏe, trạng thái chuồng/ấp, loại thu/chi.
- **CF08. Sắp xếp danh sách**: Sắp xếp theo tên A–Z, ngày mới nhất, cân nặng/trạng thái.
- **CF09. Nhật ký & Timeline hoạt động**: Theo dõi lịch sử cho ăn, lột xác, cân đo từng cá thể; lịch sử khử trùng chuồng; lịch sử soi trứng.
- **CF10. Lịch chăm sóc & Nhắc việc không làm phiền (Option B)**: Sử dụng WorkManager nền kiểm tra lịch mỗi ngày + hiển thị nổi bật "Việc hôm nay" trên Dashboard và badge tab Lịch (không xin quyền runtime).
- **CF11. Theo dõi tăng trưởng & Biểu đồ Vico**: Biểu đồ tăng trưởng cân nặng cá thể và hoạt động 7 ngày trên Dashboard.
- **CF12. Quản lý kho mồi & vật tư**: Nhập kho, xuất kho, tự động cộng/trừ tồn kho, lưu lịch sử giao dịch, cảnh báo đỏ khi tồn kho < ngưỡng.
- **CF13. Sổ Thu – Chi**: Theo dõi doanh thu/chi phí nuôi trăn, tự tính tổng thu, tổng chi, lãi/lỗ theo từng tháng kèm BarChart Vico 12 tháng.
- **CF14. Thống kê tổng hợp**: BarChart 12 tháng, LineChart xu hướng tổng trọng lượng đàn, DonutChart phân bổ theo 8 chi trăn/trạng thái, bộ lọc Tuần/Tháng/Quý/Năm.
- **CF15. Xuất báo cáo văn bản**: Tổng hợp báo cáo trại trăn đầy đủ và chia sẻ qua `Intent.ACTION_SEND`.
- **CF16. Sao lưu & Phục hồi JSON (SAF)**: Xuất toàn bộ cơ sở dữ liệu Room ra file `.json` (`version: 1`) qua `ACTION_CREATE_DOCUMENT` và phục hồi qua `ACTION_OPEN_DOCUMENT`, không cần quyền bộ nhớ.
- **CF17. Cài đặt giao diện & Dữ liệu**: Dark mode (Hệ thống/Sáng/Tối), Cỡ chữ (Nhỏ/Vừa/Lớn) áp dụng toàn app qua DataStore; xóa toàn bộ dữ liệu với xác nhận 2 bước (nhập `"XÓA"`).
- **CF18. Tìm kiếm toàn cục đa module**: Tìm 1 lần ra kết quả trên cả 5 bảng chính và mở thẳng màn hình chi tiết.
- **CF19. Cẩm nang 8 chi họ Trăn & An toàn sinh học**: Dữ liệu khoa học đầy đủ 8 chi (*Antaresia, Apodora, Aspidites, Bothrochilus, Leiopython, Liasis, Morelia, Python*), kỷ lục Trăn bụi (> 8.5m), Trăn gấm (10m+), hóa thạch *Titanoboa* (14m, 1.1 tấn), hướng dẫn an toàn lực siết và khuyến cáo gọi chuyên gia khi gặp trăn thoát chuồng mùa nắng nóng/cháy rừng/ngập lụt.

---

## 9. QUYỀN MANIFEST (CHỐT TRƯỚC KHI CODE)

- **Lựa chọn PM cho Nhắc lịch chăm sóc**: **Option B — Dashboard "Việc hôm nay" + WorkManager nền tự động cập nhật trạng thái quá hạn/đến hạn (KHÔNG dùng push notification runtime permission)**.
- **Danh sách `<uses-permission>` sau khi merge bản Release**:
  - ✅ `RECEIVE_BOOT_COMPLETED` *(tự động bởi WorkManager 2.10.0 để khôi phục lịch kiểm tra hàng ngày sau khởi động lại máy — nằm trong whitelist cho phép)*
  - ✅ Đã loại bỏ bằng `tools:node="remove"` các quyền thư viện dư thừa: `FOREGROUND_SERVICE`, `ACCESS_NETWORK_STATE`, `WAKE_LOCK`.
  - ❌ KHÔNG `SCHEDULE_EXACT_ALARM`
  - ❌ KHÔNG `POST_NOTIFICATIONS`
  - ❌ KHÔNG `INTERNET`, `CAMERA`, `LOCATION`, `CONTACTS`, `STORAGE`, `AD_ID`
  - ✅ Backup/Restore dùng Storage Access Framework (`ACTION_CREATE_DOCUMENT` / `ACTION_OPEN_DOCUMENT`)
  - ✅ Play Console Data Safety Form: **"Ứng dụng không thu thập bất kỳ dữ liệu nào"**

---

## 10. LỘ TRÌNH THỰC THI

- **STEP 01**: Version Catalog (`gradle/libs.versions.toml`) + Gradle KTS (`settings.gradle.kts`, `build.gradle.kts`, `app/build.gradle.kts`, `proguard-rules.pro`) chuẩn `compileSdk = 36`, `targetSdk = 36`.
- **STEP 02**: Tạo cây thư mục chuẩn 100% + tài nguyên `strings.xml`, `colors.xml`, `themes.xml`, `AndroidManifest.xml`, mipmap icon đủ mật độ từ `store_assets/app_icon_512.png`.
- **STEP 03**: Theme Material 3 (`Color.kt`, `Theme.kt`, `Type.kt`) đồng bộ tuyệt đối với Icon `#2C5834` & Banner.
- **STEP 04**: Database Layer hoàn chỉnh (10 Entities, 10 DAOs, `AppDatabase.kt`, Domain Models, Repository Interfaces & Implementations, `UserPreferences.kt`, Hilt `DatabaseModule.kt` & `RepositoryModule.kt`) + Unit Tests cơ bản.
- **STEP 05**: Navigation (`Routes.kt`, `NavGraph.kt`) + Shared Composables (`EmptyStateView`, `LoadingView`, `ErrorBanner`, `ConfirmDialog`, `ItemCard`).
- **STEP 06**: Splash + Onboarding (3 trang).
- **STEP 07**: Home Dashboard + Cẩm nang 8 chi & An toàn + Tìm kiếm toàn cục.
- **STEP 08**: Module Đàn Trăn (4 màn hình: List, Detail, Form, History) + Module Chuồng Nuôi (4 màn hình) + Module Sinh Sản & Ấp Trứng (4 màn hình).
- **STEP 09**: Kho Vật Tư + Sổ Thu – Chi.
- **STEP 10**: Thống Kê Tổng Hợp + Biểu đồ Vico 2.0.1 + Export báo cáo.
- **STEP 11**: Lịch Chăm Sóc + WorkManager (`CareReminderWorker`).
- **STEP 12**: Cài Đặt (Theme, Font size, Backup/Restore JSON SAF, Reset 2 bước) + Giới Thiệu + Chính Sách Bảo Mật.
- **STEP 13**: Polish UX (animations, shimmer skeleton, empty/loading/error states, zero hardcoded strings/colors).
- **STEP 14**: QA Testing toàn diện → xuất `TEST_REPORT.md` (0 FAIL).
- **STEP 15**: Build release AAB (`./gradlew bundleRelease`) + xuất `RELEASE_CHECKLIST.md` + `PRIVACY_POLICY.md`.

---

## 11. CHECKLIST MODULE

- [x] Version Catalog thiết lập (`gradle/libs.versions.toml`)
- [x] Cây thư mục chuẩn tạo xong
- [x] Theme đồng bộ Icon/Banner + bộ mipmap icon đủ density xong
- [x] Database layer (Room + DAO + Repo + Hilt) xong + unit test cơ bản (9/9 PASS)
- [x] NavGraph skeleton + Shared Composables xong
- [x] Splash + Onboarding xong
- [x] Home Dashboard + Cẩm nang 8 chi + Tìm kiếm toàn cục xong
- [x] Module Đàn Trăn (List / Detail / Form / History) xong
- [x] Module Chuồng Nuôi (List / Detail / Form / History) xong
- [x] Module Sinh Sản & Ấp Trứng (List / Detail / Form / History) xong
- [x] Kho Vật Tư xong
- [x] Sổ Thu – Chi xong
- [x] Thống Kê + Biểu đồ Vico xong
- [x] Lịch Chăm Sóc + WorkManager (Option B — 0 runtime permission, KHÔNG dùng `SCHEDULE_EXACT_ALARM`) xong
- [x] Cài Đặt + Backup/Restore JSON SAF + About + Privacy Policy xong
- [x] Polish UX & Animations xong
- [x] QA Testing xong (0 lỗi FAIL chưa sửa) → `TEST_REPORT.md`
- [x] Build release AAB (`bundleRelease`) thành công + `RELEASE_CHECKLIST.md` + `PRIVACY_POLICY.md`
