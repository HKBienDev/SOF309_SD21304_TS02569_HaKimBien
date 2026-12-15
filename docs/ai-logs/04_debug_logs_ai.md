# Nhật ký AI: Gỡ lỗi (Debug) Selenium, TestNG & CI/CD (Tuần 5 - Y6)

## Lần 1: Xử lý lỗi `ERR_CONNECTION_REFUSED` / `TimeoutException` khi chạy `LoginTest` trên môi trường CI (GitHub Actions)

### 1. Ngữ cảnh & Mục tiêu
* **Mục tiêu:** Phân tích nguyên nhân và tìm hướng xử lý khi kịch bản kiểm thử giao diện `LoginTest.java` chạy trên máy chủ ảo Ubuntu của GitHub Actions (`mvn clean test -Dgroups=smoke`) bị lỗi không thể kết nối tới ứng dụng Web.
* **Phạm vi:**
  * `src/test/java/com/poly/sof309/ui/tests/LoginTest.java` (URL `http://localhost:8080/SOF309_SD21304_TS02569_HaKimBien/login`)
  * `src/test/java/com/poly/sof309/ui/tests/TestListener.java`
  * `.github/workflows/test.yml`

### 2. Câu lệnh đã gửi cho AI (Prompt)
> "Tôi đang chạy tự động hóa CI/CD trên GitHub Actions (`ubuntu-latest`) với lệnh `mvn clean test -Dgroups=smoke` cho dự án Web Mỹ Phẩm (Java Servlet/JSP). Trong `LoginTest.java`, đường dẫn kiểm thử là `http://localhost:8080/SOF309_SD21304_TS02569_HaKimBien/login`. Hãy phân tích nguyên nhân xảy ra lỗi `ERR_CONNECTION_REFUSED` / `TimeoutException` khi chạy trên GitHub Actions, đề xuất cách xử lý và cách đảm bảo vẫn thu thập được ảnh chụp màn hình lỗi (`screenshots/`)."

### 3. Kết quả do AI sinh ra (Raw Output)
* **Phân tích nguyên nhân:**
  * `localhost:8080` chỉ tồn tại khi ứng dụng Web (Apache Tomcat 11 + SQL Server) đang được khởi chạy trên máy cá nhân (local).
  * Trên runner `ubuntu-latest` của GitHub Actions không có sẵn Tomcat và cơ sở dữ liệu chạy ở cổng `8080`, do đó khi Selenium Headless Chrome mở `BASE_URL`, trình duyệt sẽ báo lỗi `ERR_CONNECTION_REFUSED` hoặc hết thời gian chờ phần tử (`TimeoutException`).
* **Giải pháp AI đề xuất:**
  1. **Hướng nhanh (chạy Unit Test trên CI):** Chạy các bộ Unit Test không phụ thuộc Tomcat/DB (`mvn clean test -Dtest=*ControllerTest,*BackendTest,*ServletTest`) hoặc gắn nhãn nhóm `smoke` cho Unit Test để pipeline xanh trước.
  2. **Hướng đầy đủ (chạy cả Selenium UI trên CI):** Bổ sung bước khởi động server web (Tomcat/Jetty) và dịch vụ cơ sở dữ liệu trong `.github/workflows/test.yml` trước bước `Run Smoke Tests`.
  3. **Đảm bảo thu thập báo cáo & ảnh chụp lỗi:**
     * Kiểm tra `TestListener.java` (implements `ITestListener`) lấy `WebDriver` từ `LoginTest.getDriver()`, tự động tạo thư mục `screenshots/` và lưu ảnh bằng `TakesScreenshot` trong `onTestFailure(ITestResult result)`.
     * Trong `.github/workflows/test.yml`, đặt điều kiện `if: always()` ở bước `actions/upload-artifact@v4` để luôn đóng gói cả `target/surefire-reports/` và `screenshots/` kể cả khi test thất bại.

### 4. Đánh giá & Chỉnh sửa của Sinh viên
* **Xác nhận:** Đã nắm rõ sự khác biệt giữa môi trường chạy Local (có Tomcat 11 & SQL Server) và môi trường CI trên GitHub Actions.
* **Chỉnh sửa đã áp dụng:**
  * Rà soát lại `TestListener.java`: xác nhận đã gọi `LoginTest.getDriver()`, tự tạo thư mục `screenshots/` nếu chưa tồn tại và lưu file ảnh theo định dạng `<tên_test>_<timestamp>.png`.
  * Cập nhật `.github/workflows/test.yml` thêm `if: always()` và khai báo đủ 2 đường dẫn `target/surefire-reports/` và `screenshots/` trong artifact `test-execution-results` để phục vụ kiểm tra lỗi trực quan khi tải Artifacts về.

---

## Lần 2: Xử lý lỗi đẩy nhánh Git (`fatal: week5 cannot be resolved to branch`) và kích hoạt Workflow

### 1. Ngữ cảnh & Mục tiêu
* **Mục tiêu:** Đẩy mã nguồn cấu hình CI/CD của Tuần 5 lên nhánh riêng trên GitHub mà không ảnh hưởng trực tiếp đến nhánh `main`, đồng thời kiểm soát được thời điểm GitHub Actions tự động chạy.
* **Phạm vi:** Thao tác Git CLI tại thư mục dự án `SOF309_SD21304_TS02569_HaKimBien` và phần cấu hình trigger `on:` trong `.github/workflows/test.yml`.

### 2. Câu lệnh đã gửi cho AI (Prompt)
> "Bắt buộc phải push lên main không?"
>
> ```powershell
> PS D:\SOF309_TEST-AI\SOF309_SD21304_TS02569_HaKimBien> git switch -c "Week5"
> Switched to a new branch 'Week5'
> PS D:\SOF309_TEST-AI\SOF309_SD21304_TS02569_HaKimBien> git push origin week5
> fatal: week5 cannot be resolved to branch
> ```

### 3. Kết quả do AI sinh ra (Raw Output)
* **Nguyên nhân lỗi Git:** Git phân biệt chữ hoa và chữ thường đối với tên nhánh. Nhánh được tạo là `Week5` (chữ `W` viết hoa), nhưng lệnh push lại gõ `week5` (chữ `w` viết thường) nên Git không tìm thấy nhánh để đẩy lên.
* **Cách khắc phục:**
  ```powershell
  git add .
  git commit -m "feat(ci): update github actions workflow for week 5"
  git push -u origin Week5
  ```
* **Giải thích về nhánh kích hoạt Workflow:**
  * Với cấu hình `branches: [ main, master ]` trong `test.yml`, push lên nhánh `Week5` sẽ chưa tự chạy workflow; để chạy mà không push thẳng lên `main`, cần tạo **Pull Request** từ `Week5` vào `main` (hoặc chạy thủ công nhờ `workflow_dispatch:`).
  * Nếu muốn push lên bất kỳ nhánh nào cũng tự chạy, có thể bỏ giới hạn `branches:` trong phần `on:`.

### 4. Đánh giá & Chỉnh sửa của Sinh viên
* **Xác nhận:** Sau khi dùng đúng tên nhánh `Week5` (`git push -u origin Week5`), mã nguồn đã được đẩy lên GitHub thành công.
* **Quyết định của sinh viên:** Giữ nguyên giới hạn `branches: [ main, master ]` kèm `workflow_dispatch:` trong `.github/workflows/test.yml` để kiểm soát tốt các lần chạy CI, sau đó tạo Pull Request từ `Week5` vào `main` để kiểm tra trạng thái xanh trước khi merge.
