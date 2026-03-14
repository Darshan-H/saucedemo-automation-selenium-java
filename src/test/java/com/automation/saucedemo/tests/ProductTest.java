package com.automation.saucedemo.tests;

import com.automation.saucedemo.base.BaseTest;
import com.automation.saucedemo.pages.LoginPage;
import com.automation.saucedemo.pages.ProductPage;
import com.automation.saucedemo.utils.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import java.time.Duration;
import java.util.List;

public class ProductTest extends BaseTest {

    private static final Logger log =
            LogManager.getLogger(ProductTest.class);
    private ProductPage productPage;

    @BeforeMethod(alwaysRun = true)
    public void setup(){
        try {
            // Login first — products page needs login
            LoginPage loginPage = new LoginPage(driver);
            loginPage.loginWith(
                    ConfigReader.get("valid.username"),
                    ConfigReader.get("valid.password"));

            productPage = new ProductPage(driver);
            log.info("Successfully logged into Product page");
        }catch (Exception e){
            log.error("Failed to load login page {}", e.getMessage());
            throw new RuntimeException("Not able to navigate to Product page " + e.getMessage());

        }
    }

    @Test(groups = {"smoke","regression"}, description = "Verify Products page loads after login")
    public void productPageLoadsTest(){
        log.info("Running: productsPageLoadsTest");
        Assert.assertTrue(productPage.isPageTitleDisplayed(),"Product page should load after login");
        Assert.assertEquals(productPage.getPageTitle(),"Products","Page title should be 'Products'");
        log.info("Products page loaded successfully");
    }

    @Test(groups = {"regression"}, description = "Verify all the 6 products are displayed")
    public void allProductsDisplayedTest()  {
        log.info("Running: allProductDisplayedTest");
        WebDriverWait wait = new WebDriverWait(driver,Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("inventory_item")));
        Assert.assertEquals(productPage.getAllProductCount(),6,"Products page should display 6 products");
        log.info("All products are displayed");
    }

    @Test(groups = {"regression"}, description = "Verify specific product is visible")
    public void specificProductVisibleTest() throws InterruptedException {
        log.info("Running: specificProductVisibleTest");
        Thread.sleep(2000);
        Assert.assertTrue(productPage.isProductNameVisible(ConfigReader.get("valid.productName1")),"Sauce Labs Backpack should be visible");
        log.info("Specific product is visible");

    }

    @Test(groups = {"regression"},description = "Verify sort the price from low to high")
    public void sortByPriceLowToHighTest(){
        log.info("Running: sortByPriceLowToHighTest");
        productPage.sorBy("lohi");
        log.info("Selected filter dropdown by the value: lohi");
        List<Double> productPriceList = productPage.getAllProductPrice();
        log.info("Got the product price list after filtering the product {}",productPriceList);

        // Verify each price is <= next price  Example: productPriceList = [2.3, 3.4, 5.44, 6.77] check sorted or not
        for(int i=0; i<productPriceList.size() - 1; i++){
            Assert.assertTrue(
                    productPriceList.get(i) <= productPriceList.get(i+1),
                    "Prices should be in ascending order. " +
                    "Found: " + productPriceList.get(i) +
                    " before " + productPriceList.get(i + 1));
        }
        log.info("Products are in Ascending order:{}", productPriceList);
    }

    @Test(groups = {"regression"}, description = "Verify the Price from High to Low")
    public void sortByHighToLowTest(){
        try{
            productPage.sorBy("hilo");
            log.info("Selected dropdown by the option: hilo");
            List<Double> productPriceList = productPage.getAllProductPrice();
            log.info("Got the each product price list after filtering the product {}",productPriceList);

            for(int i=0; i< productPriceList.size()-1; i++){
                Assert.assertTrue(
                        productPriceList.get(i) >= productPriceList.get(i+1),
                        "Prices should be in descending order: "
                                + "Found: " + productPriceList.get(i)
                                + "before: " + productPriceList.get(i+1));
            }
            log.info("Products are in Descending order:{}", productPriceList);


        }catch (Exception e){
            log.error("sortByHighToLowTest FAILED {}", e.getMessage());
            throw e;
        }
    }

    @Test(groups = {"smoke", "regression"},
            description = "Verify add to cart updates cart count")
    public void addToCartTest() {
        log.info("Running: addToCartTest");

        // Cart should be empty before
        Assert.assertEquals(productPage.getCartCount(), "0",
                "Cart should be empty initially");

        // Add first product
        productPage.addFirstProductToCart();

        // Cart count should be 1
        Assert.assertEquals(productPage.getCartCount(), "1",
                "Cart count should be 1 after adding product");
        log.info("addToCartTest PASSED");
    }
    @Test(groups = {"regression"},
            description = "Verify add specific product by name")
    public void addSpecificProductToCartTest() {
        log.info("Running: addSpecificProductToCartTest");

        productPage.addProductToCartByName(
                "Sauce Labs Backpack"
        );

        Assert.assertEquals(
                productPage.getCartCount(), "1",
                "Cart should show 1 item"
        );
        log.info("addSpecificProductToCartTest PASSED");
    }

}



