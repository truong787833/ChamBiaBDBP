# PROJECT_MEMORY.md — Chấm Điểm Bia Bắn & Chẩn Đoán Lỗi Xạ Thủ - BĐBP

## 1. Mục tiêu dự án
Ứng dụng Android **Chấm Bia & Sửa Lỗi Xạ Thủ - BĐBP** (`vn.bdbp.chambia`), chạy 100% ngoại tuyến bằng **Kotlin + Jetpack Compose (Material 3 + Canvas thuần)**, phục vụ cán bộ huấn luyện trường bắn Bộ đội Biên phòng.

## 2. Kiến trúc & Tính năng cốt lõi
- **SDK:** `minSdk = 26`, `targetSdk = 34`, `compileSdk = 34`.
- **4 loại bia chuẩn quân đội (Vector Canvas):**
  1. **Bia số 4** (Bia ngực vòng 10..5 — bài bắn AK / STV-215 / CKC).
  2. **Bia số 7** (Bia thân người ẩn hiện).
  3. **Bia số 8** (Bia người chạy / mục tiêu vận động ngang).
  4. **Bia K54 / 10 vòng** (Bia tròn đồng tâm vòng 10..1).
- **Chấm điểm & Chẩn đoán lỗi xạ thủ (`ShootingAnalyzer.kt`):**
  - Chạm đánh dấu lỗ đạn (hỗ trợ Pan/Zoom `1x–5x` để chấm chuẩn từng mm, hoàn tác phát cuối).
  - Tự động tính điểm từng phát, tổng điểm, xếp loại (**Giỏi / Khá / Đạt / Không đạt**).
  - Vẽ **Điểm chạm trung bình (MPI)** và **Vòng tròn chùm đạn** kèm độ tản mát (`cm`).
  - Tự động chẩn đoán lỗi kỹ thuật theo hướng lệch & độ tản mát (giật cò, tỳ vai chưa chắc, ngắm thô, nín thở, lệch thước ngắm/gió...) kèm hướng dẫn khắc phục ngay tại trường bắn.
- **Theo dõi tiến bộ từng chiến sĩ (`ShootingRepository.kt`, `ProgressChart.kt`):**
  - Lưu lịch sử bắn theo từng chiến sĩ (JSON ngoại tuyến trong `filesDir/`), vẽ biểu đồ đường tiến bộ điểm số qua các buổi bắn, xem lại mặt bia cũ, xuất ảnh bia PNG vào `Pictures/ChamBia_BDBP` và xuất bảng điểm CSV.
- **Cập nhật OTA GitHub:** `https://raw.githubusercontent.com/truong787833/ChamBiaBDBP/main/version.json`.

## 3. Nhật ký & Trạng thái
- **2026-12-06:** Khởi tạo dự án độc lập `ChamBiaBDBP` v1.0.0; build `assembleDebug` thành công, kiểm thử giao diện Bia số 4 + Chẩn đoán lỗi + Biểu đồ tiến bộ trên máy ảo Android `HocLieuSo_Test`, và phát hành GitHub Release `v1.0.0`.
- **2026-12-06 (v1.1.0 - Build 2):** Cắt chuẩn 6 ảnh bia thật AK (`bia_6`, `bia_7b`, `bia_7c`, `bia_8_dau`, `bia_8c`, `bia_10`) đúng tỷ lệ cm thực tế; khóa bia ở 100% không bị trượt lung tung khi chấm (chỉ zoom 2 ngón/nút `+ -` và kẹp biên); thêm Sửa/Xóa tên chiến sĩ (`EditSoldierDialog`); phân tách lời chẩn đoán & khắc phục riêng cho Súng ngắn K54 vs súng dài có báng (AK/CKC/RPK).
- **2026-12-06 (v1.2.0 - Build 3):** Xóa mô hình Bia số 4 theo yêu cầu; thiết kế lại toàn bộ giao diện `ScoringScreen` gọn sang (Thẻ Thiết Lập 2 dòng dropdown thay cho 3 hàng chip rời rạc, Bảng 3 ô KPI Điểm/Xếp loại/Chùm đạn, nút bấm bo góc 12.dp đồng đều).
