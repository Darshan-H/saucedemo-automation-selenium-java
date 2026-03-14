package com.automation.saucedemo.tests;

import com.automation.saucedemo.base.BaseTest;
import com.automation.saucedemo.pages.LoginPage;
import com.automation.saucedemo.utils.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class LoginTest extends BaseTest {

    private LoginPage loginPage;

    private static final Logger log =
            LogManager.getLogger(LoginTest.class);

    @BeforeMethod(alwaysRun = true)
    public void setUp(){
        log.info("Navigating to login page...");
        try{

            // Step 1: NOW create page object
            //         driver is 100% ready here
            loginPage = new LoginPage(driver);

            log.info("Login page loaded successfully...");
      }catch (Exception e) {
            log.info("Failed to load login page:{}", e.getMessage());
            throw new RuntimeException("Login page setup failed: "+ e.getMessage());
        }
    }


    @Test( groups = {"smoke", "regression"}, description = "Verify valid login navigates to product page")
    public void validLoginTest(){
       try {
           log.info("Starting valid login test");
           loginPage.loginWith(ConfigReader.get("valid.username"), ConfigReader.get("valid.password"));

           Assert.assertTrue(driver.getCurrentUrl().contains("inventory"), "URL should contain" +
                   " inventory after login");

           log.info("validLoginTest PASSED");

       }catch (Exception e){
           log.error("validLoginTest FAILED {}", e.getMessage());
           throw e;
       }
    }

    @Test( groups = {"regression"}, description = "Verify login with Invalid Password and Valid Username, It should display proper error message ")
    public void loginWithInvalidPasswordTest(){
      try {

          log.info("Starting login with Invalid password test");
          loginPage.loginWith(ConfigReader.get("valid.username"), ConfigReader.get("invalid.password"));

          Assert.assertTrue(loginPage.isErrorMessageDisplayed(), "Error message not displayed for Wrong Password");
          Assert.assertEquals(loginPage.getErrorMessage(), "Epic sadface: Username and password do not match any user in this service");

          log.info("loginWithInvalidPasswordTest PASSED");
      }catch (Exception e){
          log.error("loginWithInvalidPasswordTest FAILED {}", e.getMessage());
          throw e;
      }
    }

    @Test(groups = {"regression"}, description = "Verify login with Invalid Username and Valid Password, It should display proper error message ")

    public void loginWithInvalidUsernameTest() {
      try{

            log.info("Starting login with Invalid Username test");
            loginPage.loginWith(ConfigReader.get("invalid.username"), ConfigReader.get("valid.password"));

            Assert.assertTrue(loginPage.isErrorMessageDisplayed(), "Error message not displayed for Wrong Password");
            Assert.assertEquals(loginPage.getErrorMessage(), "Epic sadface: Username and password do not match any user in this service");

            log.info("loginWithInvalidUsernameTest PASSED");
      }catch (Exception e){
          log.error("loginWithInvalidUsernameTest FAILED {}", e.getMessage());
        throw e;
      }
    }

    @Test( groups = {"regression"}, description = "Verify login with Invalid Password and Invalid Username, It should display proper error message ")
    public void loginWithInvalidUsernameInvalidPasswordTest(){
        try {

            log.info("Login with Invalid Username and Password test started");
            loginPage.loginWith(ConfigReader.get("invalid.username"), ConfigReader.get("invalid.password"));

            Assert.assertTrue(loginPage.isErrorMessageDisplayed(), "Error message not displayed for Wrong Password");
            Assert.assertEquals(loginPage.getErrorMessage(), "Epic sadface: Username and password do not match any user in this service");

            log.info("loginWithInvalidUsernameInvalidPasswordTest PASSED");
        }catch (Exception e){
            log.error("loginWithInvalidUsernameInvalidPasswordTest FAILED:{}", e.getMessage());
            throw e;
        }
    }

    @Test( groups = {"regression"}, description = "Verify login with Empty Username and Valid Password, It should display proper error message ")
    public void loginWithEmptyUsernameValidPasswordTest(){
        try {
            log.info("Starting login with Empty Username and Valid password test");
            loginPage.loginWith("", ConfigReader.get("valid.password"));

            Assert.assertTrue(loginPage.isErrorMessageDisplayed(), "Error message not displayed for Wrong Password");
            Assert.assertEquals(loginPage.getErrorMessage(), "Epic sadface: Username is required");

            log.info("loginWithEmptyUsernameValidPasswordTest PASSED");
        }catch (Exception e){
            log.error("loginWithEmptyUsernameValidPasswordTest FAILED:{}", e.getMessage());
            throw e;
        }
    }

    @Test( groups = {"regression"}, description = "Verify login with Empty Password and Valid Username, It should display proper error message ")
    public void loginWithValidUsernameEmptyPasswordTest(){
       try {
           log.info("Starting login with Valid username Empty password test");
           loginPage.loginWith(ConfigReader.get("valid.username"), "");

           Assert.assertTrue(loginPage.isErrorMessageDisplayed(), "Error message not displayed for Wrong Password");
           Assert.assertEquals(loginPage.getErrorMessage(), "Epic sadface: Password is required");
           log.info("loginWithValidUsernameEmptyPasswordTest PASSED");

       }catch (Exception e){
           log.error("loginWithValidUsernameEmptyPasswordTest FAILED:{}", e.getMessage());
           throw e;
       }
    }

    @Test( groups = {"regression"}, description = "Verify login with Empty Username and Empty Password, It should display proper error message ")
    public void loginWithEmptyUsernameEmptyPasswordTest(){
       try {
           log.info("Starting login with Empty Username Empty password test");
           loginPage.loginWith("", "");

           Assert.assertTrue(loginPage.isErrorMessageDisplayed(), "Error message not displayed for Wrong Password");
           Assert.assertEquals(loginPage.getErrorMessage(), "Epic sadface: Username is required");
           log.info("loginWithEmptyUsernameEmptyPasswordTest PASSED");

       }catch (Exception e){
           log.error("loginWithEmptyUsernameEmptyPasswordTest FAILED:{}", e.getMessage());
           throw e;
       }
    }



}
