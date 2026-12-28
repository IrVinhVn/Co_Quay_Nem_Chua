# Nhật ký thực hiện: Cò quay nem chua

**Bài tập số 2: Vibe coding ứng dụng Android với AI Studio**

- **Sinh viên:** Hoàng Công Vinh
- **MSSV:** K235480106100
- **Lớp:** K59KTP
- **Học phần:** Phát triển ứng dụng trên thiết bị di động (Android), mã TEE0419
- **Repo:** https://github.com/IrVinhVn/Co_Quay_Nem_Chua

## Công cụ đã dùng

| Công cụ | Dùng để |
|---|---|
| Công cụ AI | Tìm ý tưởng, soạn và tinh chỉnh prompt, rà soát và sửa mã nguồn sau khi chạy thử, soạn nháp nhật ký |
| Google AI Studio (Gemini Helium) | Sinh mã nguồn, README và sửa giao diện |
| Git, GitHub | Lưu mã nguồn, nhật ký và ảnh |
| Android Studio (có trợ lý Gemini) | Clone mã nguồn, sửa lỗi sync, biên dịch APK, chạy ứng dụng trên máy ảo |

---

## Bước 1. Xây dựng prompt

### 1.1. Ý tưởng ban đầu

Tôi đưa đề bài cho công cụ AI và nhờ gợi ý một ứng dụng đơn giản. Ý tưởng thay đổi qua ba lần:

1. **"Hôm nay ăn gì?"**: ứng dụng chọn món ăn ngẫu nhiên. Tôi không chọn vì muốn làm một trò chơi.
2. **Cò quay với bóng nước**: giữ luật may rủi 6 ô của trò cò quay nhưng không dùng súng, để phù hợp với bài nộp ở trường.
3. **"Cò quay nem chua"**: tôi đổi 6 ô thành 6 cái nem chua, gồm 5 nem Thanh Hóa an toàn và 1 nem Hà Nội trà trộn. Ai bóc trúng nem Hà Nội thì thua. Đây là ý tưởng cuối cùng.

### 1.2. Các yêu cầu đặt ra

- 2 đến 6 người chơi chung một điện thoại, chạy offline.
- Phong cách pixel art, tông xanh lá nhạt, trang trí bằng lá và hoa rau má.
- Nem chỉ bóc một nửa, nửa dưới vẫn còn lá chuối. Phần nem Hà Nội bị che mờ.
- Hoạt ảnh phải sinh động.
- Mỗi người có 2 quyền trợ giúp: "Nhường nem" và "Xoay lại mâm".

### 1.3. Quá trình trao đổi với công cụ AI

Tôi viết prompt qua nhiều lượt trao đổi trong sáng 28/12/2026:

| Giờ | Tôi yêu cầu | Kết quả |
|---|---|---|
| 08:24 | Gửi đề bài, nhờ gợi ý một app đơn giản | Gợi ý "Hôm nay ăn gì?", kèm prompt nháp |
| 08:27 | Chuyển sang trò chơi cò quay | Prompt "Cò quay bóng nước": 2-6 người, 3 màn hình, 2 quyền trợ giúp |
| 08:31 | Tông xanh nhạt, hoa rau má, 6 viên đạn đổi thành 6 cái nem chua | Thành "Cò quay nem chua" |
| 08:32 | Làm theo kiểu pixel | Thêm bảng màu và kích thước các hình pixel |
| 08:37 | Hoạt ảnh phải sinh động | Thêm phần hoạt ảnh và yêu cầu tạo README |
| 08:49 | Gửi bản nhận xét những chỗ prompt còn mơ hồ | Chốt thứ tự bóc, người đi đầu ván sau, cách rung máy |
| 08:51 | Chỉ bóc nửa trên cái nem, nem Hà Nội phải bị che mờ | Prompt đầy đủ, có lớp che mờ |
| 08:53 | Kiểm tra lại lần cuối | Tìm ra 8 điểm cần chỉnh, thêm mục 9 vào prompt |

### 1.4. Rà soát prompt

Trước khi đưa vào AI Studio, tôi rà soát prompt và bổ sung những chỗ còn mơ hồ:

| Vấn đề phát hiện | Cách chốt trong prompt |
|---|---|
| Chưa rõ thứ tự bóc nem và vị trí sau khi xoay lại mâm | Bóc theo chiều kim đồng hồ từ vị trí 0, xoay lại thì về 0 (sau này đã sửa luật này, xem mục 4.1) |
| Chưa rõ ai đi đầu ván sau | Người vừa thua đi đầu |
| Cách rung máy khác nhau giữa các phiên bản Android | Chia 3 nhóm: API 24-25, 26-30 và 31 trở lên |
| Phông pixel có thể gây lỗi nếu thiếu file phông | Dùng `FontFamily.Monospace` có sẵn |
| Nem Hà Nội có thể bị lộ trước khi che | Che mờ ngay từ khung hình đầu tiên thấy phần nem |

Các điểm chốt thêm ở bước rà soát được gom thành mục 9 của prompt: [prompt/fix 1.txt](prompt/fix%201.txt)

Prompt cuối cùng dùng trong AI Studio: [prompt/cò quay nem chua.txt](prompt/c%C3%B2%20quay%20nem%20chua.txt)

<img src="images/01-y-tuong-prompt.png" width="700">

---

## Bước 2. Sinh mã nguồn bằng Google AI Studio

### 2.1. Cài đặt và chạy prompt

Tôi chọn Framework là **Android** (Kotlin và Jetpack Compose), giữ model mặc định Gemini Helium ở gói miễn phí.

<img src="images/02a-aistudio-cai-dat.png" width="420">

Sau đó tôi dán prompt và cho AI Studio sinh ứng dụng.

<img src="images/02-chay-prompt-aistudio.png" width="700">

### 2.2. Bản đầu tiên

AI Studio chạy trong 4 phút 45 giây, tạo đủ 3 màn hình và file README.md. Tôi chơi thử trên máy ảo trong trình duyệt và thấy các lỗi giao diện:

- Chữ ở màn hình chơi quá nhỏ.
- Phía dưới màn hình còn trống nhiều.
- Nem đè lên viền mâm.
- Lá rau má trông giống cái cây.

<img src="images/03-hoan-thien-game.png" width="700">

### 2.3. Sửa lần 1: màn hình chơi

Tôi yêu cầu tăng cỡ chữ, mở rộng mâm, kéo nem vào trong lòng mâm và vẽ lại lá rau má. Trong lúc sửa có một lần build lỗi, AI Studio tự sửa tiếp và build lại thành công sau tổng cộng 1 phút 55 giây.

Prompt đã dùng: [prompt/fix 2.txt](prompt/fix%202.txt)

<img src="images/03a-fix-giao-dien.png" width="700">

### 2.4. Sửa lần 2: màn hình kết quả và chuyển cảnh

Màn hình kết quả đã đúng chức năng nhưng chữ và hình nem còn nhỏ.

<img src="images/03b-man-hinh-ket-qua.png" width="320">

Tôi yêu cầu:

- Tăng cỡ chữ và phóng to hình nem.
- Đổi "(Đi đầu)" thành "Đi đầu ván sau" cho dễ hiểu.
- Thêm màn chuyển cảnh nền xanh có cái nem ở giữa, đa số là nem Thanh Hóa, đôi khi là nem Hà Nội, không ghi chữ.
- Làm phần nem Hà Nội mờ hơn.

Lúc đầu tôi chỉ định sửa màn hình kết quả ([prompt/fix 3.txt](prompt/fix%203.txt), bản nháp, không chạy), sau đó gộp thêm màn chuyển cảnh và phần che mờ thành một prompt: [prompt/fix 4.txt](prompt/fix%204.txt)

### 2.5. Sửa lần 3: lớp che nem Hà Nội

Sau lần 2, lớp che thành một khối vuông to hơn cái nem. Nguyên nhân là prompt có ghi lớp che "tràn ra ngoài 1 pixel" và che cả viền.

<img src="images/03c-lop-che-bi-tran.png" width="280">

Tôi yêu cầu chỉ tô lớp che lên đúng các pixel của phần nem và giữ lại viền. Sau lần sửa này lớp che đã vừa khớp cái nem.

Prompt đã dùng: [prompt/fix 5.txt](prompt/fix%205.txt)

### 2.6. Các phiên bản trong AI Studio

AI Studio lưu lại 4 phiên bản, ứng với prompt đầu tiên và 3 lần sửa ở trên. Bản cuối (Current) là bản tôi đưa lên GitHub.

<img src="images/09-aistudio-versions.png" width="700">

### 2.7. Đưa mã nguồn lên GitHub

Tôi thử tạo repo ngay trong AI Studio nhưng gặp lỗi:

> Failed to create GitHub repository, The AI Studio GitHub App is not installed on your GitHub account or organization.

Tôi chuyển sang cách khác: tải dự án về dạng ZIP, giải nén rồi push lên repo bằng Git.

```bash
git init
git add .
git commit -m "Them ma nguon game Co quay nem chua tu AI Studio"
git branch -M main
git remote add origin https://github.com/IrVinhVn/Co_Quay_Nem_Chua.git
git push -u origin main
```

<img src="images/04-push-github.png" width="700">

---

## Bước 3. Biên dịch bằng Android Studio

### 3.1. Clone mã nguồn từ GitHub

Tôi dùng chức năng lấy dự án từ Version Control của Android Studio, dán link repo để clone mã nguồn về máy. Lần sync đầu tiên báo lỗi đường dẫn (xem mục 3.2).

<img src="images/05-clone-android-studio.png" width="700">

### 3.2. Lỗi đường dẫn có dấu tiếng Việt khi sync

Dự án nằm trong thư mục `D:\Đại học\...` nên Android Studio báo lỗi:

```text
Your project path contains non-ASCII characters. This will most likely cause the build to fail on Windows.
```

Tôi dùng trợ lý Gemini trong Android Studio để sửa. Trợ lý thêm dòng sau vào `gradle.properties` để bỏ qua bước kiểm tra đường dẫn:

```properties
android.overridePathCheck=true
```

### 3.3. Lỗi thiếu jlink khi build

Khi build, Android Studio báo lỗi:

```text
Cause: jlink executable C:\Users\...\.vscode\extensions\redhat.java-1.59.0-win32-x64\jre\25.0.5.1-win32-x86_64\bin\jlink.exe does not exist.
```

Nguyên nhân: Gradle dùng nhầm bản Java rút gọn (JRE) đi kèm tiện ích Java của VS Code. Bản này không có `jlink.exe`, công cụ cần để build ứng dụng Android.

Cách sửa: vào **Settings > Build, Execution, Deployment > Build Tools > Gradle**, đổi **Gradle JDK** sang JDK có sẵn của Android Studio (`jbr`), rồi Sync lại dự án. Sau khi đổi thì hết lỗi.

### 3.4. Sửa cấu hình ký và build APK

Cấu hình ký debug do AI Studio tạo cần file `debug.keystore`, nhưng file này không có trên repo. Tôi xóa dòng sau trong khối `debug` của `app/build.gradle.kts` để Android Studio dùng khóa debug có sẵn trên máy:

```kotlin
signingConfig = signingConfigs.getByName("debugConfig")
```

Sau đó tôi biên dịch ra file APK bản debug thành công, rồi chạy thẳng lên máy ảo từ Android Studio.

<img src="images/06-android-studio-build.png" width="700">

---

## Bước 4. Chạy thử ứng dụng

### 4.1. Sửa luật "Xoay lại mâm" sau khi chạy thử

#### Lỗi phát hiện

Khi chơi thử, đang còn 3/6 nem mà bấm "Xoay lại mâm" thì mâm quay về đủ 6/6. Như vậy sai với luật cò quay: đã bóc cái nào thì số nem còn lại phải giảm đi cái đó.

Nguyên nhân: hàm `useShuffle()` trong `GameViewModel.kt` đặt lại `nextNemIndex = 0` và đưa cả 6 nem về trạng thái chưa bóc. Prompt ban đầu cũng mô tả luật như vậy.

#### Cách sửa

Tôi mô tả lỗi và luật mong muốn cho công cụ AI để sửa mã nguồn, qua 3 lần yêu cầu:

1. Giữ nguyên số nem còn lại khi xoay, cho xoay không giới hạn, xoay xong vẫn được nhường.
2. Nem đã bóc biến mất khỏi mâm khi xoay, để giữ bí mật.
3. Các nem còn lại dàn đều thành vòng tròn, cái cuối cùng không được nhường.

#### So sánh trước và sau

| Nội dung | Trước | Sau |
|---|---|---|
| Số nem sau khi xoay | Quay về 6/6 | Giữ nguyên, ví dụ 3/6 vẫn là 3/6 |
| Vị trí nem Hà Nội | Chọn lại trong cả 6 nem | Chọn lại trong các nem chưa bóc |
| Số lần xoay | 1 lần mỗi ván | Không giới hạn |
| Nem đã bóc | Trở lại thành nem kín | Biến mất, nem còn lại dàn đều |
| Nhường nem sau khi xoay | Bị khóa | Được nhường nếu chưa dùng |
| Khi còn 1 nem | Vẫn được nhường | Phải bóc, nút ghi "Phải bóc!" |

#### Các file đã sửa

- `GameViewModel.kt`: luật xoay mâm, luật nhường nem, thêm trạng thái nem đã biến mất.
- `ui/GameScreen.kt`: vị trí nem trên mâm, chữ và trạng thái của hai nút trợ giúp.
- `ui/SetupScreen.kt`, `strings.xml`, `README.md`: cập nhật phần chữ theo luật mới.

#### Kiểm tra

- Biên dịch ra APK debug thành công.
- Công cụ AI chạy một test tự động mô phỏng 300 ván (test tạm, không đưa vào repo): số nem không đổi khi xoay, nem Hà Nội luôn nằm trong các nem chưa bóc, cái cuối không nhường được, ván mới lại đủ 6 nem.
- Tôi chạy lại trên máy ảo: đã bóc 2 nem rồi xoay mâm thì vẫn còn 4/6, 4 nem còn lại dàn đều thành vòng tròn.

<img src="images/07-sau-khi-xoay-mam.png" width="700">

### 4.2. Kết quả chạy thử

Tôi không dùng điện thoại thật mà chạy ứng dụng trên máy ảo Android Emulator có sẵn trong Android Studio (Medium Phone, API 37.2). Ứng dụng cài được, mở được và chơi được qua đủ 3 màn hình:

- **Màn hình thiết lập:** xem ảnh ở mục 3.4.
- **Màn hình chơi:** xem ảnh ở mục 4.1.
- **Màn hình kết quả:** hiện người bóc trúng nem Hà Nội, thử thách và bảng điểm. Phần nem Hà Nội đã được che mờ vừa khớp.

<img src="images/08-app-ket-qua.png" width="700">

---

## Khó khăn và cách khắc phục

| Khó khăn | Cách khắc phục |
|---|---|
| Prompt còn chỗ mơ hồ, AI phải tự đoán | Rà soát và chốt từng quy tắc trước khi chạy |
| Chữ nhỏ, bố cục chưa cân đối | Ghi rõ cỡ chữ và chỉ sửa từng màn hình |
| Lớp che nem Hà Nội bị tràn thành khối vuông | Dùng hình phần nem làm khuôn, chỉ tô đúng các pixel đó |
| AI Studio không tạo được repo GitHub | Tải ZIP và push bằng Git |
| Đường dẫn dự án có dấu tiếng Việt, Android Studio báo lỗi khi sync | Thêm `android.overridePathCheck=true` vào `gradle.properties` |
| Gradle dùng nhầm Java của VS Code, thiếu `jlink.exe` | Đổi Gradle JDK sang `jbr` của Android Studio |
| Cấu hình ký debug cần file `debug.keystore` không có trên repo | Xóa dòng `signingConfig` trong khối `debug` |
| "Xoay lại mâm" làm số nem trở về 6/6 | Sửa lại luật xoay mâm trong mã nguồn, chỉ xáo vị trí trong các nem chưa bóc (mục 4.1) |

## Bài học rút ra

- Prompt càng cụ thể (cỡ chữ, mã màu, thứ tự khung hình) thì kết quả càng sát ý muốn.
- Khi sửa, cần ghi rõ phần nào giữ nguyên để AI không đổi nhầm chỗ khác.
- Lỗi đôi khi nằm ở chính prompt, như lớp che bị tràn, nên phải chơi thử sau mỗi lần sửa.
