# DÀN Ý SLIDE THUYẾT TRÌNH BẢO VỆ ASSIGNMENT SOF309

> **Số lượng khuyến nghị:** 8 – 10 slides (trình bày 3 – 5 phút + Demo 3 phút)

---

## Slide 1: Trang bìa
* **Tiêu đề:** KIỂM THỬ NÂNG CAO CÙNG AI (SOF309) – WEBSITE BÁN MỸ PHẨM (COSMETIC STORE)
* **Sinh viên thực hiện:** Hà Kim Biên – **MSSV:** TS02569
* **Lớp:** SD21304
* **Giảng viên hướng dẫn:** ThS. Trần Quang Bình
* **Link GitHub Repo:** `https://github.com/<username>/SOF309_SD21304_TS02569_HaKimBien`

---

## Slide 2: Tổng quan dự án & Kiến trúc kiểm thử
* **Ứng dụng kiểm thử (SUT):** Website Bán Mỹ Phẩm viết bằng Java Servlet / JSP + SQL Server, triển khai trên Apache Tomcat 11.
* **Kiến trúc kiểm thử 4 tầng:**
  1. **Thiết kế kiểm thử (Y2):** Đặc tả `SPECIFICATIONS.md` → AI RAG sinh `TEST_PLAN.md` & `TEST_CASES.md` (EP & BVA).
  2. **Unit Test (Y3):** JUnit 5 nâng cao (`@ParameterizedTest`, `@CsvSource`, `assertThrows`, `@Timeout`).
  3. **UI Automation (Y4):** Selenium WebDriver 4 (Page Object Model) + TestNG (`@DataProvider`, `groups`, `dependsOnMethods`, `ITestListener` chụp ảnh lỗi).
  4. **CI/CD (Y5):** GitHub Actions chạy tự động trên `ubuntu-latest` với Headless Chrome & upload Artifacts.

---

## Slide 3: Kế hoạch kiểm thử & Ma trận Test Case (Y2)
* **Kỹ thuật áp dụng:** Phân vùng tương đương (Equivalence Partitioning) & Phân tích giá trị biên (Boundary Value Analysis).
* **Phạm vi kiểm thử:**
  * Đăng nhập (`/login`): tài khoản hợp lệ (Customer/Admin), khoảng trắng thừa, sai mật khẩu, email chưa tồn tại, bỏ trống.
  * Đăng ký (`/register`): kiểm tra độ dài, định dạng email, trùng lặp dữ liệu.
  * Quản lý sản phẩm (CRUD): giá > 0, tên sản phẩm hợp lệ.
* **Minh chứng:** Trích bảng tóm tắt ma trận 21 Test Case từ `docs/TEST_CASES.md`.

---

## Slide 4: Kết quả Unit Test với JUnit 5 nâng cao (Y3)
* **Các class kiểm thử:** `AuthControllerTest.java`, `AuthBackendTest.java`, `ProductServletTest.java`.
* **Kỹ thuật nổi bật:**
  * `@ParameterizedTest` + `@CsvSource` chạy lặp nhiều bộ dữ liệu biên chỉ trong 1 hàm test.
  * `assertThrows()` kiểm tra ngoại lệ nghiệp vụ.
  * `@Timeout` đảm bảo hiệu năng xử lý.
* **Minh chứng:** Ảnh chụp kết quả `mvn test` đạt **BUILD SUCCESS (100% Pass)**.

---

## Slide 5: Kiểm thử tự động UI với Selenium POM & TestNG (Y4)
* **Kiến trúc Page Object Model (POM):**
  * `ui/pages/LoginPage.java`: Quản lý Locator (`By.name`, `By.cssSelector`, `By.className`) và dùng `WebDriverWait` (không dùng `Thread.sleep`).
  * `ui/tests/LoginTest.java`: Tách biệt hoàn toàn kịch bản kiểm thử khỏi Locator.
* **Nâng cấp TestNG:**
  * `@DataProvider(name = "loginAccounts")` chạy Data-Driven Testing.
  * Phân nhóm `groups = "smoke"` và `groups = "regression"` kèm `dependsOnMethods`.
  * `TestListener` implements `ITestListener` tự động chụp ảnh màn hình lưu vào `screenshots/` khi fail.
* **Minh chứng:** Ảnh chụp Chrome chạy tự động + cấu trúc `testng.xml` + ảnh chụp lỗi trong `screenshots/`.

---

## Slide 6: Tự động hóa CI/CD với GitHub Actions (Y5)
* **File cấu hình:** `.github/workflows/test.yml` (`CI Automation Test Suite`).
* **Luồng hoạt động tự động:**
  1. Kích hoạt khi `push` / `pull_request` vào `main` (hoặc chạy tay qua `workflow_dispatch`).
  2. Khởi tạo JDK 17 (Temurin) + cache Maven trên `ubuntu-latest`.
  3. Chạy Headless Chrome (`--headless=new`, `--no-sandbox`, `--disable-dev-shm-usage`) với `mvn clean test -Dgroups=smoke`.
  4. Upload `target/surefire-reports/` và `screenshots/` thành artifact `test-execution-results` (`if: always()`).
* **Minh chứng:** Ảnh chụp tab **Actions sáng xanh** và file `test-execution-results.zip` trong mục **Artifacts**.

---

## Slide 7: Minh chứng làm việc với AI & Bài học kinh nghiệm (Y6)
* **Đầy đủ 6 file nhật ký minh chứng (thể thức 4 phần)** trong `docs/ai-logs/`:
  * `01_test_design_ai.md` → `06_code_review_ai.md`.
* **Các điểm AI làm chưa khớp mà sinh viên đã tự phát hiện & chỉnh sửa:**
  1. AI sinh Locator `By.id("username")` trong khi `login.jsp` thực tế dùng `name="email"` và `class="error-message"`.
  2. AI dùng dữ liệu `"admin"` không có `@` bị HTML5 `type="email"` chặn submit ở trình duyệt.
  3. Phát hiện khác biệt giữa môi trường Local (`localhost:8080` Tomcat) và CI (`ubuntu-latest`) khi cấu hình GitHub Actions.
  4. Refactor `LoginPage.java` sau bước AI Code Review (chuyển sang `By.cssSelector`, thêm `final`, xóa biến thừa).

---

## Slide 8: Kết luận & Demo trực tiếp
* **Tổng kết kết quả đạt được:** Hoàn thiện đủ 6 yêu cầu Y1 – Y6.
* **Kịch bản Demo trực tiếp (3 phút):**
  1. Chạy Unit Test (`mvn test -Dtest=AuthControllerTest`).
  2. Chạy Selenium TestNG trên local (`testng.xml`) cho thấy Chrome tự động thao tác.
  3. Mở tab **GitHub Actions** & **Artifacts** trên trình duyệt.
* **Cảm ơn Giảng viên đã lắng nghe & Sẵn sàng trả lời câu hỏi vấn đáp.**
