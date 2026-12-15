# Nhật ký AI: AI Code Review & Tối ưu hóa mã nguồn kiểm thử (Tuần 6 - Y6)

## Lần 1: Review toàn bộ mã nguồn Selenium POM, TestNG Listener & Unit Test

### 1. Ngữ cảnh & Mục tiêu
* **Mục tiêu:** Đưa toàn bộ mã nguồn kiểm thử đã viết từ Tuần 2 đến Tuần 5 cho AI thực hiện **Code Review**, phát hiện các điểm chưa tối ưu (selector, biến thừa, trộn lẫn Implicit/Explicit Wait, tính mở rộng) và refactor mã nguồn sạch hơn trước khi đóng gói nộp bài và bảo vệ.
* **Phạm vi:**
  * `src/test/java/com/poly/sof309/ui/pages/LoginPage.java`
  * `src/test/java/com/poly/sof309/ui/tests/LoginTest.java`
  * `src/test/java/com/poly/sof309/ui/tests/TestListener.java`
  * `src/test/java/com/poly/sof309/controllers/AuthControllerTest.java`

### 2. Câu lệnh đã gửi cho AI (Prompt)
> "Hãy đóng vai Senior QA Automation Engineer và thực hiện Code Review cho các file kiểm thử trong dự án SOF309 (Website Bán Mỹ Phẩm) của tôi gồm `LoginPage.java`, `LoginTest.java`, `TestListener.java` và `AuthControllerTest.java`. Chỉ ra các điểm cần tối ưu về Locator/Selector, cấu trúc Page Object Model, cơ chế Wait của Selenium và đề xuất bản refactor gọn sạch nhất."

### 3. Kết quả do AI sinh ra (Raw Output)
AI đã rà soát 4 file và chỉ ra 4 điểm cần tối ưu:
1. **`LoginPage.java` – Tối ưu Selector & Bỏ biến thừa:**
   * Biến `private WebDriver driver;` được khai báo nhưng không dùng lại sau khi khởi tạo `WebDriverWait` → Có thể bỏ để tránh cảnh báo `unused field`.
   * Các `By` locator và `WebDriverWait` không thay đổi sau khi khởi tạo → Nên khai báo `final`.
   * Locator `By.xpath("//button[@type='submit']")` có thể chuyển sang CSS Selector `By.cssSelector("button[type='submit']")` để ngắn gọn và tốc độ truy vấn DOM nhanh hơn.
2. **`LoginTest.java` – Tránh trộn lẫn Implicit Wait và Explicit Wait:**
   * `LoginTest` đang đặt `implicitlyWait(Duration.ofSeconds(5))` trong khi `LoginPage` đã dùng `WebDriverWait(driver, Duration.ofSeconds(10))`. Tài liệu chính thức của Selenium khuyến cáo không trộn 2 loại wait vì có thể gây cộng dồn thời gian chờ khó đoán khi phần tử không tồn tại.
   * `BASE_URL` đang hard-code; có thể đọc từ `System.getProperty("baseUrl", ...)` nếu cần đổi môi trường chạy sau này.
3. **`TestListener.java` – Ổn định & rõ ràng:**
   * Đã kiểm tra `driver == null` trước khi chụp ảnh, tự tạo thư mục `screenshots/` và gắn timestamp tránh ghi đè file.
4. **`AuthControllerTest.java` – Rõ ràng về dữ liệu biên:**
   * Đã áp dụng `@ParameterizedTest` + `@CsvSource` bao phủ 7 trường hợp (đăng nhập hợp lệ Customer/Admin, tự động trim khoảng trắng, sai mật khẩu, email chưa đăng ký, bỏ trống).

### 4. Đánh giá & Chỉnh sửa của Sinh viên
* **Các điểm đã áp dụng trực tiếp vào mã nguồn:**
  * Đã refactor `LoginPage.java`: xóa biến thừa `driver`, thêm từ khóa `final` cho `wait` và 4 bộ định vị (`txtEmail`, `txtPassword`, `btnLogin`, `lblErrorMessage`), đồng thời đổi `btnLogin` từ `By.xpath("//button[@type='submit']")` sang `By.cssSelector("button[type='submit']")`.
* **Các điểm giữ lại có chủ đích:**
  * Giữ nguyên `BASE_URL` cố định trỏ tới Tomcat local (`http://localhost:8080/SOF309_SD21304_TS02569_HaKimBien/login`) để tiện chạy demo trực tiếp trong buổi bảo vệ Tuần 7 mà không cần truyền thêm tham số dòng lệnh.
* **Kết quả kiểm tra:** Mã nguồn biên dịch sạch, không còn cảnh báo biến thừa, cấu trúc POM tuân thủ chặt chẽ nguyên tắc tách biệt Locator và Test Script.
