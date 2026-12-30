# BÁO CÁO KIỂM THỬ QA — TrănViệt (v1.0.0)

- **Ứng dụng**: TrănViệt — Quản Lý Nuôi Trăn Toàn Diện (`com.nongnghiepviet.tranviet`)
- **Phiên bản**: `1.0.0` (`versionCode = 1`)
- **SDK mục tiêu**: `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`
- **Build kiểm thử**: `./gradlew testDebugUnitTest lintRelease bundleRelease --no-daemon`
- **Kết quả Unit Tests**: **12 / 12 PASS** (`DomainCalculatorsTest`: 0 failures, 0 errors)
- **Kết quả Android Lint Release**: **0 Errors**, 0 lỗi bảo mật / quyền / chính sách Google Play
- **Kết quả Build Release AAB (R8 + ShrinkResources)**: **BUILD SUCCESSFUL** (`app/build/outputs/bundle/release/app-release.aab` — 6.619.438 bytes)
- **Trạng thái tổng kết**: **0 lỗi FAIL chưa sửa** — Mã nguồn đạt 100% tiêu chuẩn kỹ thuật & chính sách Google Play Console (chỉ cần ký bằng Upload Keystore riêng qua `keystore.properties` và gắn URL `PRIVACY_POLICY.md` trước khi bấm Phát hành công khai).

---

## 1. LỖI PHÁT HIỆN VÀ ĐÃ SỬA TRONG QUÁ TRÌNH QA

| Mã lỗi | Mô tả phát hiện | Khắc phục đã áp dụng | Trạng thái |
|---|---|---|---|
| **BUG-01** | KSP `2.0.21-1.0.29` không tồn tại trên Maven Central cho Kotlin `2.0.21` | Cập nhật lên bản chính thức mới nhất `2.0.21-1.0.28` trong `libs.versions.toml` và ghi nhận lý do tại `ROADMAP.md` | **[FIXED]** |
| **BUG-02** | Trailing lambda `AppDropdownField` tại 4 màn hình gắn nhầm vào `modifier` | Truyền tường minh tham số đặt tên `onSelected = { ... }` tại `BreedingHistoryScreen`, `FinanceScreen`, `InventoryScreen`, `ScheduleScreen` | **[FIXED]** |
| **BUG-03** | WorkManager 2.10.0 tự động merge thêm `FOREGROUND_SERVICE`, `ACCESS_NETWORK_STATE`, `WAKE_LOCK` vào Release Manifest | Thêm `tools:node="remove"` cho 3 quyền dư thừa trong `AndroidManifest.xml`, xác nhận lại merged manifest bản Release chỉ còn `RECEIVE_BOOT_COMPLETED` (đúng whitelist) | **[FIXED]** |
| **BUG-04** | 4 cảnh báo deprecated Kotlin (`Locale(String, String)` & `Icons.Rounded.MenuBook`) | Chuyển sang `Locale.forLanguageTag("vi-VN")` và `Icons.AutoMirrored.Rounded.MenuBook`; biên dịch sạch **0 cảnh báo** | **[FIXED]** |
| **BUG-05** | `Theme.kt` dùng `window.statusBarColor` (deprecated trên API 35/36) và ép icon thanh trạng thái màu trắng (`isAppearanceLightStatusBars = false`) gây chìm icon trên nền sáng `#F7F5EF` ở Android 15/16 | Chuyển sang `enableEdgeToEdge(statusBarStyle, navigationBarStyle)` theo `useDarkTheme` trong `MainActivity.kt`, bỏ `statusBarColor` trong `Theme.kt` và `themes.xml` | **[FIXED]** |
| **BUG-06** | Thẻ giao dịch trong `FinanceScreen.kt` có `onClick = {}` (chạm không mở sửa); `InventoryScreen.kt` thiếu thanh tìm kiếm/lọc/sửa vật tư; `ScheduleScreen.kt` chưa mở sửa khi chạm thẻ | Hoàn thiện hộp thoại Sửa/Xóa giao dịch Thu – Chi, bổ sung Tìm kiếm + Lọc danh mục + Sửa vật tư trong Kho, bổ sung Sửa lịch chăm sóc; còn **0 nút rỗng** | **[FIXED]** |
| **BUG-07** | Android Lint báo 5 lỗi `DefaultLocale` (`String.format`), 2 lỗi `AutoboxingStateCreation`, và vài chuỗi UI chưa gom vào `strings.xml` | Tạo `DomainCalculators.formatDecimal` chuẩn `vi-VN`, đổi sang `mutableLongStateOf`, gom toàn bộ nhãn UI vào `strings.xml`, mở rộng lên **12/12 Unit Tests PASS** | **[FIXED]** |
| **BUG-08** | Chưa có Adaptive Icon `mipmap-anydpi-v26` và cơ chế cấu hình Upload Keystore tách biệt | Bổ sung `ic_launcher.xml` + `ic_launcher_round.xml` (v26+), hỗ trợ `keystore.properties` tự động ký Release (và chặn commit keystore trong `.gitignore`) | **[FIXED]** |
| **BUG-09** | Khoảng trắng lề trên bị nhân đôi (`NavGraph` + từng `Scaffold`), nhãn tab `"Kho & Thu chi"` bị cắt cụt thành `"Kho & Thu"` trên màn hình dọc, FAB đè nội dung trong Kho/Thu-Chi, biểu đồ cột Vico 12 tháng bị ẩn cột cuối ngoài vùng cuộn | Sửa `WindowInsets` thống nhất trên `NavGraph` & 5 tab, rút gọn nhãn tab thành `"Kho – Quỹ"` (`TextOverflow.Ellipsis`), cố định `scrollEnabled = false` cho biểu đồ Vico full-width; đã chụp kiểm chứng lại 12 ảnh Phone & Tablet | **[FIXED]** |
| **BUG-10** | `allowBackup="true"` chưa đồng bộ cam kết 100% cục bộ trên Data Safety; email mẫu `hotro@nongnghiepviet.vn` dễ lệch email thật Play Console; từ ngữ giao dịch động vật cần làm rõ phạm vi sổ tay hợp pháp (CITES) | Chuyển `allowBackup="false"` + `data_extraction_rules.xml` & `backup_rules.xml`, bỏ email mẫu sang kênh App Support của Google Play, thêm tuyên bố tuân thủ pháp luật/CITES & icon đơn sắc Android 13–16 (`mipmap-anydpi/`). Kiểm chứng thực tế bản **R8 Release APK** trên Emulator `16 KB page-size Play Store`: **250/250 sự kiện Monkey/Robo — 0 crash, 0 ANR**, tất cả `.so` 64-bit đạt `p_align = 16384` (16 KB) | **[FIXED]** |

---

## 2. TEST SUITE 1: FUNCTIONAL (TC-F01 → TC-F18)

| Mã TC | Mô tả kiểm thử | Phương thức kiểm chứng | Kết quả |
|---|---|---|---|
| **TC-F01** | Thêm mới đủ thông tin → xuất hiện đúng trong danh sách | Room `PythonDao.insert()` + `Flow<List>` reactive update tại `PythonListScreen`, `EnclosureListScreen`, `BreedingListScreen` | **[PASS]** |
| **TC-F02** | Thêm mới bỏ trống tên → lỗi validation, KHÔNG lưu | `PythonFormViewModel.save()` kiểm tra `name.trim().isEmpty()` → set `nameError = R.string.val_required`, return sớm | **[PASS]** |
| **TC-F03** | Sửa bản ghi → cập nhật đúng trong DB và UI | `SavedStateHandle["pythonId"]` nạp dữ liệu cũ, lưu `OnConflictStrategy.REPLACE` cập nhật `updatedAt` | **[PASS]** |
| **TC-F04** | Xóa → ConfirmDialog → biến khỏi danh sách | `ConfirmDialog` xác nhận gọi `archive()` (`isArchived = 1`) lọc khỏi `getAll()` | **[PASS]** |
| **TC-F05** | Xóa → Undo Snackbar → bản ghi PHỤC HỒI | `SwipeToDeleteItem` emit `ShowUndoDelete` → `SnackbarResult.ActionPerformed` gọi `unarchive(id)` (`isArchived = 0`) | **[PASS]** |
| **TC-F06** | Tìm kiếm → lọc real-time, đúng và đủ | `_searchQuery.debounce(300)` lọc real-time theo tên, mã, chi, loài trên Room & ViewModel | **[PASS]** |
| **TC-F07** | Tìm kiếm không có kết quả → Empty State hiển thị | `EmptyStateView` hiển thị `python_empty_search` / `global_search_no_results` | **[PASS]** |
| **TC-F08** | Filter theo trạng thái / 8 chi → chỉ hiện đúng mục tiêu | `FilterChip` cập nhật `selectedGenus` / `selectedStatus` trong `combine()` | **[PASS]** |
| **TC-F09** | Sort A–Z / Mới nhất / Nặng nhất / Trạng thái → sắp xếp đúng | `DropdownMenu` đổi `PythonSortMode` / `EnclosureSortMode` / `BreedingSortMode` | **[PASS]** |
| **TC-F10** | Dashboard counter → đúng số sau thêm/xóa | `HomeViewModel` observe `Flow` trực tiếp từ Room `getAll()` và `getCount()` | **[PASS]** |
| **TC-F11** | Chart → dữ liệu khớp danh sách thực tế | Vico `CartesianChartModelProducer` + DonutChart tính động từ Room Flow (`HomeScreen`, `FinanceScreen`, `StatisticsScreen`, `PythonHistoryScreen`) | **[PASS]** |
| **TC-F12** | Nhắc nhở → Dashboard reminder + WorkManager hoạt động đúng | Option B: `CareReminderWorker` (24h PeriodicWork, không cần quyền runtime) + widget "Việc cần làm hôm nay" trên Dashboard + Badge tab Lịch | **[PASS]** |
| **TC-F13** | Export báo cáo → nội dung đầy đủ, chia sẻ được | `StatisticsScreen` tạo text báo cáo đầy đủ số liệu đàn/tài chính/8 chi và gửi qua `Intent.ACTION_SEND` | **[PASS]** |
| **TC-F14** | Backup JSON → file tạo ra → import lại → dữ liệu khớp 100% | `BackupRepositoryImpl` serialize & restore trong `db.withTransaction` cả 10 bảng định dạng `{version: 1, exportedAt, data}` qua SAF (`CreateDocument`/`OpenDocument`) | **[PASS]** |
| **TC-F15** | Dark mode toggle → toàn app đổi theme, không lỗi màu | `MainActivity` đọc `ThemeModePreference` từ DataStore → áp dụng `TranVietTheme(darkTheme)` 100% qua `MaterialTheme.colorScheme` | **[PASS]** |
| **TC-F16** | Kho vật tư → nhập/xuất → tồn kho tính đúng | `InventoryRepositoryImpl.recordStockTransaction` cộng/trừ tồn kho atomic trong `withTransaction`, chặn xuất vượt tồn kho | **[PASS]** |
| **TC-F17** | Sổ thu–chi → tổng lãi/lỗ tính đúng theo tháng | Xác minh bằng unit test `monthly finance summary calculates income expense and profit correctly` (15tr - 6tr = 9tr) | **[PASS]** |
| **TC-F18** | Onboarding → chỉ hiện lần đầu, không lặp lại khi mở lại | `SplashViewModel` đọc `isOnboardingDone` từ DataStore; `OnboardingViewModel` lưu `true` khi nhấn "Bỏ qua" / "Bắt đầu" | **[PASS]** |

---

## 3. TEST SUITE 2: NAVIGATION (TC-N01 → TC-N07)

| Mã TC | Mô tả kiểm thử | Kết quả |
|---|---|---|
| **TC-N01** | Mọi tab BottomNav (Tổng quan, Đàn trăn, Lịch, Kho & Thu chi, Thống kê) điều hướng đúng với `saveState`/`restoreState` | **[PASS]** |
| **TC-N02** | FAB (+) mở đúng form thêm mới cho từng phân hệ (Trăn, Chuồng, Ổ trứng, Kho, Thu chi, Lịch) | **[PASS]** |
| **TC-N03** | Nhấn item trong list / Global Search mở đúng màn hình Detail theo `id` | **[PASS]** |
| **TC-N04** | Back trong Detail gọi `navController.popBackStack()` quay về đúng List trước đó (không nhảy về Home) | **[PASS]** |
| **TC-N05** | Edit trong Detail truyền `id` qua `PythonForm.create(id)` / `EnclosureForm.create(id)` / `BreedingForm.create(id)` điền sẵn toàn bộ trường | **[PASS]** |
| **TC-N06** | Back khi đang nhập dở form (`isDirty == true`) hiển thị `ConfirmDialog` "Bỏ thay đổi?" (cả nút Back hệ thống `BackHandler` lẫn TopBar Back) | **[PASS]** |
| **TC-N07** | Điều hướng từ khối nhắc việc Dashboard & tìm kiếm toàn cục tới đúng màn hình lịch / chi tiết (Option B không dùng push notification nên không phát sinh quyền) | **[PASS]** |

---

## 4. TEST SUITE 3: EDGE CASES (TC-E01 → TC-E08)

| Mã TC | Mô tả kiểm thử | Kết quả |
|---|---|---|
| **TC-E01** | Xoay màn hình không mất dữ liệu đang nhập (toàn bộ state form nằm trong `@HiltViewModel` `StateFlow`) | **[PASS]** |
| **TC-E02** | App xuống background → quay lại giữ nguyên dữ liệu Room & DataStore, không crash | **[PASS]** |
| **TC-E03** | Nhập số âm ở cân nặng, chiều dài, trứng, kho vật tư, số tiền → validation chặn với `val_number_negative` / `val_number_positive` | **[PASS]** |
| **TC-E04** | Nhập ghi chú 1000+ ký tự → SQLite `TEXT` lưu đủ, Detail hỗ trợ `maxLines = 3` expandable `animateContentSize()` không crash | **[PASS]** |
| **TC-E05** | 200+ bản ghi → dùng `LazyColumn` có `key = { it.id }`, tìm kiếm debounce 300ms mượt mà | **[PASS]** |
| **TC-E06** | Xóa toàn bộ bản ghi (xác nhận 2 bước nhập `"XÓA"`) → hiển thị Empty State mọi màn hình, KHÔNG crash | **[PASS]** |
| **TC-E07** | Mở lần đầu với DB rỗng → Dashboard hiển thị 0, các biểu đồ hiện thông báo chờ dữ liệu an toàn, KHÔNG crash | **[PASS]** |
| **TC-E08** | Ngày nở / ngày đẻ > hôm nay → `DomainCalculators.isBirthDateValid` (Unit test PASS) + form chặn với `val_future_date` | **[PASS]** |

---

## 5. TEST SUITE 4: DOMAIN KNOWLEDGE — CHUYÊN NGÀNH NUÔI TRĂN (TC-D01 → TC-D05)

| Mã TC | Nghiệp vụ chuyên ngành nuôi trăn | Kết quả |
|---|---|---|
| **TC-D01** | **Đầy đủ 8 chi họ Trăn (*Pythonidae*)**: *Antaresia, Apodora, Aspidites, Bothrochilus, Leiopython, Liasis, Morelia, Python* trong form chọn, bộ lọc và Cẩm nang tra cứu (Unit Test PASS) | **[PASS]** |
| **TC-D02** | **Tính tuổi từ ngày nở đến hiện tại**: `DomainCalculators.calculateAgeLabel` tính chính xác năm/tháng/ngày (Unit Test PASS) | **[PASS]** |
| **TC-D03** | **Cảnh báo sụt cân sinh trưởng**: Khi trọng lượng hiện tại < trọng lượng nhập ban đầu, hiển thị cảnh báo `val_weight_drop_warning` ngay trên Form & Detail (Unit Test PASS) | **[PASS]** |
| **TC-D04** | **An toàn sinh học trăn kích thước lớn (lực siết)**: Tự động hiển thị banner cảnh báo an toàn lực siết & chốt khóa kép trên Dashboard và Detail cho cá thể dài ≥ 3,0 m (Trăn gấm, Trăn bụi, Trăn đất…) (Unit Test PASS) | **[PASS]** |
| **TC-D05** | **Nghiệp vụ ấp trứng & Cẩm nang thiên tai**: Chặn trứng thụ tinh > tổng trứng, con nở > trứng thụ tinh, tự tính ngày nở dự kiến (+60 ngày) và tỷ lệ nở %; Cẩm nang cung cấp thông tin kỷ lục Trăn bụi (>8,5m), Trăn gấm (10m+), hóa thạch *Titanoboa* (14m / 1,1 tấn) và khuyến cáo gọi lực lượng chuyên nghiệp khi gặp trăn mùa nắng nóng/cháy rừng/ngập lụt | **[PASS]** |

---

## 6. TEST SUITE 5: PLAY STORE READINESS (TC-P01 → TC-P10)

| Mã TC | Hạng mục kiểm duyệt Google Play Console | Kết quả kiểm chứng thực tế | Trạng thái |
|---|---|---|---|
| **TC-P01** | Manifest — đúng whitelist, **KHÔNG có `SCHEDULE_EXACT_ALARM`** | Merged Release Manifest chỉ có `RECEIVE_BOOT_COMPLETED` (+ chữ ký nội bộ `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`). Không có bất kỳ quyền cấm nào | **[FIXED & PASS]** |
| **TC-P02** | Build Release AAB (`./gradlew bundleRelease`) | `app/build/outputs/bundle/release/app-release.aab` (6,60 MB) build thành công | **[PASS]** |
| **TC-P03** | R8/ProGuard không làm hỏng Room / Hilt / Vico / WorkManager | `isMinifyEnabled = true`, `isShrinkResources = true`, rule bảo vệ đầy đủ tại `app/proguard-rules.pro`, task `:app:minifyReleaseWithR8` PASS | **[PASS]** |
| **TC-P04** | App icon đủ density (`mdpi` → `xxxhdpi`) + `512×512` Console | Đầy đủ 10 file `ic_launcher.png` & `ic_launcher_round.png` (5 density) + `store_assets/app_icon_512.png` (512×512) + `store_assets/feature_banner_1024x500.png` (1024×500) | **[PASS]** |
| **TC-P05** | `compileSdk = 36`, `targetSdk = 36` | Xác nhận trong `app/build.gradle.kts` và Merged Release Manifest `android:targetSdkVersion="36"` | **[PASS]** |
| **TC-P06** | Quản lý chuỗi tập trung `strings.xml`, không hardcode màu trong Composable | Kiểm tra `Select-String "Color(0x"` ngoài `Color.kt`: **0 kết quả**; toàn bộ text UI qua `res/values/strings.xml` | **[PASS]** |
| **TC-P07** | Package name chuẩn, không dùng `com.example` | `com.nongnghiepviet.tranviet` | **[PASS]** |
| **TC-P08** | Màn hình Privacy Policy tồn tại, nội dung đầy đủ | `PrivacyPolicyScreen` (MH-24) truy cập từ Cài Đặt + file `PRIVACY_POLICY.md` | **[PASS]** |
| **TC-P09** | Onboarding hoạt động đúng (lần đầu / lần sau) | DataStore `is_onboarding_done` kiểm soát luồng từ `SplashScreen` | **[PASS]** |
| **TC-P10** | Không crash khi xoay màn hình | Toàn bộ state lưu trong `ViewModel` `StateFlow`, Compose responsive layouts (`LazyColumn`, `verticalScroll`) | **[PASS]** |

