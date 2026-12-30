# CHÍNH SÁCH BẢO MẬT — TrănViệt (PRIVACY POLICY)

**Hiệu lực từ ngày**: 30/12/2026  
**Ứng dụng**: TrănViệt — Quản Lý Nuôi Trăn (`com.nongnghiepviet.tranviet`)

---

## 1. Cam kết không thu thập dữ liệu
Ứng dụng **TrănViệt** được thiết kế hoạt động **100% ngoại tuyến (offline-first)**. Chúng tôi **KHÔNG** thu thập, lưu trữ trên máy chủ từ xa, bán, trao đổi hay chia sẻ bất kỳ dữ liệu cá nhân, dữ liệu trang trại hay thông tin định danh nào của người dùng cho bất kỳ bên thứ ba nào.

## 2. Lưu trữ dữ liệu cục bộ
Tất cả thông tin bạn tạo ra trong ứng dụng — bao gồm hồ sơ đàn trăn, nhật ký sinh trưởng, chuồng nuôi, ổ trứng, kho vật tư, sổ thu – chi, lịch chăm sóc và tùy chọn giao diện — chỉ được lưu trữ cục bộ trong bộ nhớ riêng của ứng dụng (Room SQLite & DataStore) trên chính thiết bị Android của bạn và đã tắt sao lưu tự động lên đám mây (`allowBackup=false`).

## 3. Quyền truy cập hệ thống
- TrănViệt **không yêu cầu quyền truy cập Internet**, **không yêu cầu quyền vị trí**, **không yêu cầu camera, micro, danh bạ, tin nhắn** và **không sử dụng quyền `SCHEDULE_EXACT_ALARM`**.
- Tính năng **Sao lưu & Phục hồi tệp JSON** sử dụng cơ chế chuẩn **Storage Access Framework (SAF)** của Android (`ACTION_CREATE_DOCUMENT` / `ACTION_OPEN_DOCUMENT`). Ứng dụng chỉ đọc hoặc ghi đúng tệp tin do chính bạn chọn thủ công.
- Quyền nền duy nhất do thành phần AndroidX WorkManager hợp nhất là `RECEIVE_BOOT_COMPLETED` nhằm khôi phục tác vụ kiểm tra lịch chăm sóc nội bộ sau khi khởi động lại thiết bị; tác vụ này hoàn toàn cục bộ và không gửi dữ liệu ra ngoài.

## 4. Không quảng cáo & không công cụ theo dõi
TrănViệt không tích hợp bất kỳ SDK quảng cáo (AdMob, v.v.), không sử dụng mã định danh quảng cáo (`AD_ID`) và không cài đặt công cụ phân tích hành vi người dùng (Analytics/Crashlytics bên thứ ba).

## 5. Quyền kiểm soát dữ liệu của người dùng
Bạn toàn quyền kiểm soát dữ liệu của mình:
- Xuất toàn bộ dữ liệu ra tệp JSON sao lưu bất cứ lúc nào tại **Cài Đặt → Sao lưu dữ liệu ra file JSON**.
- Xóa vĩnh viễn toàn bộ cơ sở dữ liệu ngay lập tức tại **Cài Đặt → Xóa toàn bộ dữ liệu** hoặc bằng cách gỡ cài đặt ứng dụng.

## 6. Liên hệ
Nếu có bất kỳ câu hỏi nào liên quan đến chính sách bảo mật này, vui lòng liên hệ qua mục **Hỗ trợ ứng dụng (App Support)** trên trang Google Play của ứng dụng **TrănViệt**.

---

## English Summary (For Google Play Review)
**TrănViệt** (`com.nongnghiepviet.tranviet`) is a 100% offline-first python farm management application. It does **not** collect, transmit, or share any personal or farm data. All records remain exclusively on the user's device in local storage. Optional JSON backup/restore uses Android's Storage Access Framework (SAF) with no storage permissions required. No ads, no analytics, and no internet permission are used.

