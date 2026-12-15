package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.pages.LoginPage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.Assert;
import org.testng.annotations.*;
import java.time.Duration;

@Listeners(TestListener.class)
public class LoginTest {
    private static WebDriver driver;
    private LoginPage loginPage;
    private final String BASE_URL = "http://localhost:8080/SOF309_SD21304_TS02569_HaKimBien/login";

    public static WebDriver getDriver() {
        return driver;
    }

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        if (Boolean.parseBoolean(System.getenv("CI"))) {
            options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage");
        }
        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        driver.manage().window().maximize();
        loginPage = new LoginPage(driver);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null)
            driver.quit();
    }

    // 1. Nguồn dữ liệu test lặp (2 dòng = Chrome chạy 2 lần)
    @DataProvider(name = "loginAccounts")
    public Object[][] getLoginData() {
        return new Object[][] {
                { "wrong_user1@gmail.com", "123456", "Sai email hoặc mật khẩu không đúng" },
                { "wrong_user2@gmail.com", "wrongpass", "Sai email hoặc mật khẩu không đúng" }
        };
    }

    // 2. Nhóm "smoke" chạy với DataProvider
    @Test(dataProvider = "loginAccounts", groups = "smoke")
    public void testLoginDataDriven(String email, String password, String expectedError) {
        driver.get(BASE_URL);
        loginPage.login(email, password);
        Assert.assertEquals(loginPage.getErrorMessage(), expectedError); // TestNG: (thực tế, mong đợi)
    }

    // 3. Nhóm "regression", chỉ chạy khi testLoginDataDriven PASS
    @Test(groups = "regression", dependsOnMethods = "testLoginDataDriven")
    public void testLoginPageTitle() {
        driver.get(BASE_URL);
        Assert.assertTrue(driver.getTitle().contains("Đăng nhập"));
    }
}