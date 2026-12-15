# Nhật ký AI: Cấu hình CI/CD với GitHub Actions & Headless Chrome (Tuần 5 - Y5)

## Lần 1: Cấu hình Workflow `.github/workflows/test.yml` và Headless Chrome cho Selenium

### 1. Ngữ cảnh & Mục tiêu
* **Mục tiêu:** Thiết lập quy trình tích hợp liên tục (CI/CD) bằng **GitHub Actions** để tự động biên dịch, chạy bộ kiểm thử nhóm `smoke` trên máy chủ ảo Ubuntu với trình duyệt **Chrome Headless**, đồng thời tự động đóng gói và tải lên báo cáo kiểm thử (`target/surefire-reports/`) cùng ảnh chụp màn hình lỗi (`screenshots/`).
* **Phạm vi:**
  * `.github/workflows/test.yml`
  * `src/test/java/com/poly/sof309/ui/tests/LoginTest.java` (cấu hình `ChromeOptions`)

### 2. Câu lệnh đã gửi cho AI (Prompt)
> "Hướng dẫn tôi cách làm tuần 5 chi tiết và rõ ràng nhất: cấu hình Headless Chrome cho Selenium và nâng cấp file `.github/workflows/test.yml` để tự động chạy nhóm kiểm thử `smoke` bằng JDK 17 trên Ubuntu, sau đó upload cả báo cáo Surefire và thư mục `screenshots/` lên GitHub Actions Artifacts với tên `test-execution-results`."

### 3. Kết quả do AI sinh ra (Raw Output)
1. **Cấu hình Headless Chrome trong `LoginTest.java`:**
   ```java
   ChromeOptions options = new ChromeOptions();
   if (Boolean.parseBoolean(System.getenv("CI"))) {
       options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage");
   }
   driver = new ChromeDriver(options);
   ```
   * `--headless=new`: Chạy Chrome ở chế độ không giao diện đồ họa mới nhất trên môi trường Linux/CI.
   * `--no-sandbox` và `--disable-dev-shm-usage`: Tránh lỗi phân quyền và tràn bộ nhớ chia sẻ `/dev/shm` trong container của GitHub Actions.

2. **Cấu hình Workflow `.github/workflows/test.yml`:**
   ```yaml
   name: CI Automation Test Suite

   on:
     push:
       branches: [ main, master ]
     pull_request:
       branches: [ main, master ]
     workflow_dispatch:

   jobs:
     test:
       runs-on: ubuntu-latest

       steps:
       - name: Checkout Code
         uses: actions/checkout@v4

       - name: Set up JDK 17
         uses: actions/setup-java@v4
         with:
           java-version: '17'
           distribution: 'temurin'
           cache: maven

       - name: Run Smoke Tests
         run: mvn clean test -Dgroups=smoke

       - name: Upload Test Report & Screenshots
         if: always()
         uses: actions/upload-artifact@v4
         with:
           name: test-execution-results
           path: |
             target/surefire-reports/
             screenshots/
   ```

### 4. Đánh giá & Chỉnh sửa của Sinh viên
* **Đối chiếu & Chỉnh sửa thực tế trên dự án:**
  1. **Kiểm tra `LoginTest.java`:** Xác nhận đoạn cấu hình `ChromeOptions` kiểm tra biến môi trường `CI` (`Boolean.parseBoolean(System.getenv("CI"))`) đã được tích hợp sẵn và hoạt động đồng bộ cho cả máy local (có giao diện Chrome) lẫn CI (Headless).
  2. **Nâng cấp `.github/workflows/test.yml` so với bản cũ:**
     * Đổi tên workflow từ `CI Automation Test` thành `CI Automation Test Suite`.
     * Giữ lại trigger `workflow_dispatch:` để có thể bấm chạy thủ công trực tiếp trên tab **Actions** của GitHub khi cần demo.
     * Đổi lệnh kiểm thử từ `mvn clean test` thành `mvn clean test -Dgroups=smoke` theo đúng yêu cầu Tuần 5.
     * Đổi tên artifact từ `test-reports` thành `test-execution-results`, bổ sung đường dẫn `screenshots/` cùng điều kiện `if: always()`.
* **Kiểm tra kết quả nghiệm thu:**
  * Đã đẩy code lên nhánh `Week5` để chuẩn bị tạo Pull Request vào `main`, kiểm tra trạng thái tích xanh trên tab **Actions** và tải thử file `test-execution-results.zip` trong mục **Artifacts**.
