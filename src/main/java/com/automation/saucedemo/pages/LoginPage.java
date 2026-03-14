package com.automation.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage {
    private WebDriver driver;

    // ─── CONSTRUCTOR ─────────────────────────────────
    public LoginPage (WebDriver driver){
        this.driver = driver;
    }

    // ─── LOCATORS ────────────────────────────────────
    private By usernameField = By.id("user-name");
    private By passwordField = By.name("password");
    private By loginbutton = By.className("submit-button");
    private By errorMessage = By.cssSelector("[data-test='error']");

    // ─── ACTIONS ─────────────────────────────────────
    public void enterUsername(String username){
        driver.findElement(usernameField).clear();
        driver.findElement(usernameField).sendKeys(username);
    }

    public void enterPassword(String password){
        driver.findElement(passwordField).clear();
        driver.findElement(passwordField).sendKeys(password);
    }

    public void clickLoginButton(){
        driver.findElement(loginbutton).click();
    }

    // ─── REUSABLE COMBINED ACTION ─────────────────────
    public void loginWith(String username, String password){
        enterUsername(username);
        enterPassword(password);
        clickLoginButton();
    }

    // ─── GETTERS ─────────────────────────────────────
    public String getErrorMessage(){
        return driver.findElement(errorMessage).getText();
    }

    public boolean isErrorMessageDisplayed(){
        return driver.findElement(errorMessage).isDisplayed();
    }

}
