package pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated;

public class BookPage {
    private static final By TITLE = By.cssSelector(".product_main h1");
    private static final By PRICE = By.cssSelector(".product_main .price_color");
    private static final By UPC = By.xpath("//th[normalize-space()='UPC']/following-sibling::td");
    private static final By CATEGORY = By.cssSelector(".breadcrumb li:nth-last-child(2) a");

    private final WebDriver driver;

    public BookPage(WebDriver driver) {
        this.driver = driver;
        new WebDriverWait(driver, Duration.ofSeconds(10)).until(visibilityOfElementLocated(TITLE));
    }

    public String title() {
        return driver.findElement(TITLE).getText();
    }

    public String price() {
        return driver.findElement(PRICE).getText();
    }

    public String upc() {
        return driver.findElement(UPC).getText();
    }

    public CatalogPage returnToCategory() {
        driver.findElement(CATEGORY).click();
        return new CatalogPage(driver);
    }
}
