package com.automation.saucedemo.base;

import com.automation.saucedemo.utils.ConfigReader;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.*;

public class BaseTest {

    public WebDriver driver;

    private static final Logger log =
            LogManager.getLogger(BaseTest.class);

    @BeforeClass(alwaysRun = true)
    public void initBrowser() {
        log.info("Opening browser...");
        try {
            WebDriverManager.firefoxdriver().setup();
            driver = new FirefoxDriver();
            driver.manage().window().maximize();
            driver.manage().timeouts()
                    .implicitlyWait(Duration.ofSeconds(10));
            log.info("Browser opened successfully");
            log.info("Browser opened successfully");
        } catch (Exception e) {
            log.error("Browser setup failed: {}",
                    e.getMessage());
            throw new RuntimeException(e);
        }
    }
    @BeforeMethod(alwaysRun = true)
    public void navigateToHome() {
        driver.get(ConfigReader.get("url"));
        log.info("Navigated to: {}", ConfigReader.get("url"));
    }
    public String takeScreenshot(String testName) {
        // Create timestamp for unique filename
        String timestamp = new SimpleDateFormat(
                "yyyyMMdd_HHmmss"
        ).format(new Date());

        // Build screenshot file path
        String screenshotPath = System.getProperty("user.dir")
                + "/reports/screenshots/"
                + testName + "_" + timestamp + ".png";

        try {
            // Create screenshots folder if not exists
            Files.createDirectories(
                    Paths.get(System.getProperty("user.dir")
                            + "/reports/screenshots")
            );

            // Take screenshot
            File src = ((TakesScreenshot) driver)
                    .getScreenshotAs(OutputType.FILE);

            // Copy to destination path
            Files.copy(
                    src.toPath(),
                    Paths.get(screenshotPath)
            );

            log.info("Screenshot saved: {}", screenshotPath);
            return screenshotPath;

        } catch (IOException e) {
            log.error("Screenshot failed: {}", e.getMessage());
            return null;
        }
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        try {
            if (driver != null) {
                driver.quit();
                log.info("Browser closed");
            }
        } catch (Exception e) {
            log.error("Error closing browser: {}",
                    e.getMessage());
        }
    }
}



/*
* How do you capture screenshots on failure?
"I implemented screenshot capture in BaseTest using Selenium's TakesScreenshot interface.
* The screenshot is saved with a timestamp in the reports/screenshots folder. In my TestListener's onTestFailure method,
* I get the test instance, cast it to BaseTest, call takeScreenshot(), and attach the image directly to the ExtentReport
*  using MediaEntityBuilder. This means every failed test automatically shows the exact browser state at the moment of
* failure — without any code in the test methods themselves."*/