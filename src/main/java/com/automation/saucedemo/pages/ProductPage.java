package com.automation.saucedemo.pages;

import org.bouncycastle.asn1.x9.OtherInfo;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class ProductPage {

    private static final Logger log = LoggerFactory.getLogger(ProductPage.class);
    private WebDriver driver;
    private WebDriverWait wait;

//_______Constructor______
    public ProductPage(WebDriver driver){
        this.driver = driver;
        this.wait   = new WebDriverWait(
                driver, Duration.ofSeconds(10)
        );
    }

//______ Locators ______
    private By pageTitle = By.cssSelector("[data-test='title']");
    private By productCards = By.cssSelector(".inventory_item");
    private By productNames = By.cssSelector(".inventory_item_name");
    private By productPrice = By.cssSelector(".inventory_item_price");
    private By filterDropdown = By.cssSelector(".product_sort_container");
    private By addToCartButton = By.cssSelector(".btn.btn_primary btn_small.btn_inventory");
    private By cartCount = By.cssSelector(".shopping_cart_badge");
    private By addToCartBtns = By.cssSelector(".btn_inventory");
    private By cartIcon = By.cssSelector(".shopping_cart_link");
    private By sortDropdown  = By.cssSelector(
            ".product_sort_container");
    private By productPrices = By.cssSelector(
            ".inventory_item_price");

//_______Getters____________
    public String getPageTitle(){
        return driver.findElement(pageTitle).getText();
    }

    public int getAllProductCount(){
       return driver.findElements(productCards).size();
    }

    public List<String> getAllProductNames(){
        List<WebElement> elements = driver.findElements(productNames);

        List<String> names = new ArrayList<>();
        for (WebElement e: elements){
            names.add(e.getText());
        }
        return names;
    }

    public List<Double> getAllProductPrice(){
        List<WebElement> elements = driver.findElements(productPrice);

        List<Double> prices = new ArrayList<>();
        for (WebElement e: elements){
            // Remove $ sign and convert to number
            // "$29.99" → 29.99
            String priceText = e.getText().replace("$","");
            prices.add(Double.parseDouble(priceText)); // I have to parse from String ot Double here
        }
        log.info("Price found: {}", prices);
        return prices;
    }

    public void sorBy(String option){
        /* value=az A to Z
           value=za Z to A
           value=lohi Price Low to High
           value=hilo Price High to Low
        */
        Select select = new Select(driver.findElement(filterDropdown));
        select.selectByValue(option);
    }


    public String getCartCount() {
        List<WebElement> badge = driver
                .findElements(cartCount);
        if (badge.isEmpty()) return "0";
        return badge.get(0).getText();
    }

    // ─── ACTIONS ─────────────────────────────────────
    public void addFirstProductToCart() {
        wait.until(
                ExpectedConditions.elementToBeClickable(
                        addToCartBtns
                )
        ).click();
    }

    public void addProductToCartByName(String name) {
        By addButton = By.xpath(
                "//div[text()='" + name + "']" +
                        "/ancestor::div[@class='inventory_item']" +
                        "//button"
        );
        wait.until(
                ExpectedConditions.elementToBeClickable(
                        addButton
                )
        ).click();
    }

    public void clickCartIcon() {
        driver.findElement(cartIcon).click();
    }

    public void sortBy(String option) {
        Select select = new Select(
                wait.until(
                        ExpectedConditions.elementToBeClickable(
                                sortDropdown
                        )
                )
        );
        select.selectByValue(option);

        // Wait for prices to reload after sort
        wait.until(
                ExpectedConditions.visibilityOfAllElementsLocatedBy(
                        productPrices
                )
        );
        log.info("Sorted by: " + option);
    }
//_________Verification________

    public boolean isPageTitleDisplayed(){
        return driver.findElement(pageTitle).isDisplayed();
    }

    public boolean isProductNameVisible(String name) {
        List<String> names = getAllProductNames();
        return names.contains(name);
    }




}
