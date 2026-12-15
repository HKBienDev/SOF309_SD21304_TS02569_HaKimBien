package com.poly.sof309.ui.tests;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;

public class TestListener implements ITestListener {

    @Override
    public void onTestFailure(ITestResult result) {
        WebDriver driver = LoginTest.getDriver(); // Lấy Chrome đang mở từ LoginTest
        if (driver == null)
            return;

        try {
            Path folder = Paths.get("screenshots");
            if (!Files.exists(folder))
                Files.createDirectories(folder); // Tạo thư mục nếu chưa có

            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            String fileName = result.getName() + "_" + System.currentTimeMillis() + ".png";
            Files.copy(src.toPath(), folder.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
            System.out.println("📸 Đã chụp ảnh lỗi: screenshots/" + fileName);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}