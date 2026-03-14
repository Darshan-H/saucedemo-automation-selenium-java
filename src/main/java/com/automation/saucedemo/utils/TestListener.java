package com.automation.saucedemo.utils;

import com.automation.saucedemo.base.BaseTest;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

public class TestListener implements ITestListener {

    private static final Logger log =
            LogManager.getLogger(TestListener.class);

    @Override
    public void onStart(ITestContext context) {
        log.info("====== Suite Started: {} ======", context.getName());
        ExtentManager.getInstance();
    }

    @Override
    public void onFinish(ITestContext context) {
        ExtentManager.flush();
        log.info("====== Suite Finished: {} ======", context.getName());
    }

    @Override
    public void onTestStart(ITestResult result) {
        log.info("TEST STARTED: {}", result.getName());
        ExtentTest test = ExtentManager
                .getInstance()
                .createTest(
                        result.getName(),
                        result.getMethod().getDescription()
                );
        ExtentManager.setTest(test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        log.info("TEST PASSED: {}", result.getName());
        ExtentManager.getTest()
                .log(Status.PASS, "Test Passed ✅");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        log.error("TEST FAILED: {}", result.getName());
        log.error("Reason: {}", result.getThrowable().getMessage());

        // Get screenshot
        Object testInstance = result.getInstance();
        if (testInstance instanceof BaseTest) {
            BaseTest baseTest = (BaseTest) testInstance;
            String screenshotPath = baseTest
                    .takeScreenshot(result.getName());

            // Attach screenshot to report
            if (screenshotPath != null) {
                try {
                    ExtentManager.getTest()
                            .fail("Test Failed ❌",
                                    MediaEntityBuilder
                                            .createScreenCaptureFromPath(
                                                    screenshotPath
                                            ).build()
                            );
                } catch (Exception e) {
                    log.error("Could not attach screenshot: {}", e.getMessage());
                    ExtentManager.getTest()
                            .fail(result.getThrowable());
                }
            } else {
                ExtentManager.getTest()
                        .fail(result.getThrowable());
            }
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        log.warn("TEST SKIPPED: {}", result.getName());
        ExtentManager.getTest()
                .log(Status.SKIP, "Test Skipped ⚠️");
    }
}