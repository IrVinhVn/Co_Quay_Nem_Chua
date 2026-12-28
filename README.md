# Cò quay nem chua

Trò chơi Android native phong cách **pixel art** dành cho **2–6 người chơi** chung một chiếc điện thoại, xây dựng bằng **Kotlin** và **Jetpack Compose (Material 3)**. Chạy hoàn toàn **offline**, không cần đăng nhập và không dùng API key.

## Ý tưởng

Trên mâm có **6 cái nem chua**:
- **5 nem Thanh Hóa** (an toàn, bóc nửa lộ thịt nem hồng cùng tỏi và ớt rõ nét).
- **1 nem Hà Nội** trà trộn (khi bóc nửa, phần ruột nem bị che mờ kiểu kiểm duyệt bằng **mosaic pixel 4x4** cùng dấu `???`).

Người chơi lần lượt bóc nem theo chiều kim đồng hồ. Ai bóc trúng **nem Hà Nội** sẽ thua ván đó và thực hiện một thử thách vui, an toàn, lịch sự.

## Luật chơi

1. Bắt đầu từ cái nem ở vị trí trên cùng (`nextNemIndex = 0`) theo chiều kim đồng hồ.
2. Vị trí nem Hà Nội (`hanoiIndex` từ `0` đến `5`) được chọn ngẫu nhiên trước mỗi ván.
3. Khi bấm **"Bóc nem"**:
   - **Nem Thanh Hóa**: tăng `nextNemIndex` lên 1 và chuyển lượt cho người kế tiếp.
   - **Nem Hà Nội**: người chơi hiện tại thua ván đó, hiện nút **"Xem kết quả"** sau khi chạy xong hoạt ảnh.
4. Xác suất bóc trúng nem Hà Nội luôn hiển thị theo thời gian thực: `1 / (6 - nextNemIndex)`.
5. Mỗi người có **2 quyền trợ giúp**:
   - **Nhường nem** (1 lần/ván): chỉ chuyển lượt sang người kế tiếp, giữ nguyên `nextNemIndex` và `hanoiIndex`. Khi chỉ còn 1 nem thì không được nhường, bắt buộc phải bóc.
   - **Xoay lại mâm** (không giới hạn): các nem đã bóc biến mất khỏi mâm, các nem còn lại dàn đều thành vòng tròn, số nem còn lại không đổi (đang 3/6 thì vẫn 3/6), chỉ chọn ngẫu nhiên lại `hanoiIndex` trong các nem chưa bóc. Vẫn là lượt của người đó và vẫn được "Nhường nem" nếu chưa dùng và còn từ 2 nem trở lên.
6. Kết quả được quyết định trong `GameViewModel` trước khi hoạt ảnh chạy để đảm bảo tính công bằng và không bị lặp lượt.

## Chức năng chính

- **Màn hình Thiết lập**: hỗ trợ 2–6 người chơi, thêm/sửa/xóa tên trực tiếp (tối đa 12 ký tự, không trống, không trùng).
- **Màn hình Chơi**:
  - Mâm tròn pixel art với 6 cái nem nhún nhảy lệch nhịp và chớp mắt ngẫu nhiên.
  - Xoay mâm đầu ván và khi dùng quyền "Xoay lại mâm" trong ~2 giây (sprite luôn đứng thẳng).
  - Rung lắc phóng to theo nấc nguyên 1 giây trước khi bóc; càng ít nem càng rung mạnh.
  - 6 khung hình bóc nem giữ bí mật hoàn toàn qua 4 khung đầu; từ khung thứ 5 nem Hà Nội lập tức được phủ mosaic 4x4 nhấp nháy tối đa 2 lần/giây.
  - Hiệu ứng riêng cho nem Thanh Hóa (pháo giấy hoa rau má, rung nhẹ) và nem Hà Nội (khựng 0,3 giây, mảnh lá pixel bay, rung lắc, chữ "Ơ, nem Hà Nội!" rơi xuống, rung mạnh).
- **Màn hình Kết quả**:
  - Hiển thị tên người thua cùng thử thách vui hiện từng chữ (bộ 20 thử thách không lặp lại cho đến khi dùng hết).
  - Bảng điểm số lần bóc trúng nem Hà Nội nhảy tăng dần.
  - Nút **"Chơi tiếp"** (giữ tên & bảng điểm, người vừa thua đi đầu) và **"Ván mới"** (đưa về màn hình Thiết lập).
- **Kỹ thuật**: tương thích `minSdk 24`, khóa màn hình dọc, rung máy hỗ trợ API 24–37+, nút và khung vuông góc pixel art trên bảng màu cố định.

## Cấu trúc mã nguồn

- `MainActivity.kt` — Điểm vào ứng dụng, điều hướng 3 màn hình và màn chuyển cảnh có hình nem.
- `GameViewModel.kt` — Toàn bộ trạng thái, luật chơi và điều phối hoạt ảnh.
- `Sprites.kt` — Sprite pixel art dạng `List<String>` (nem 24×24, lá rau má 16×16, hoa rau má 8×8, mũi tên 12×12).
- `Challenges.kt` — Danh sách 20 thử thách vui bằng Kotlin `object`.
- `VibrationHelper.kt` — Hỗ trợ rung máy an toàn trên API 24+.
- `ui/PixelComponents.kt` — Bộ công cụ vẽ pixel, nền rau má rơi, nút bấm lún, hiệu ứng mosaic và chuyển cảnh.
- `ui/SetupScreen.kt`, `ui/GameScreen.kt`, `ui/ResultScreen.kt` — Ba màn hình chính.

## Tác giả

**Hoàng Công Vinh**  
MSSV: `K235480106100`  
Lớp: `K59KTP`
