package pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

import static org.openqa.selenium.support.ui.ExpectedConditions.*;

public class CatalogPage {
    private static final By HEADING = By.cssSelector(".page-header h1");
    private static final By BOOKS = By.cssSelector(".product_pod");
    private static final By TITLE = By.cssSelector("h3 a");
    private static final By PRICE = By.cssSelector(".price_color");
    private static final By NEXT = By.cssSelector(".next a");
    private static final By PREVIOUS = By.cssSelector(".previous a");
    private static final By COUNTER = By.cssSelector(".pager .current");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public CatalogPage(WebDriver driver) {
        this.driver = driver;
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(visibilityOfElementLocated(BOOKS));
    }

    public String heading() {
        return driver.findElement(HEADING).getText();
    }

    public List<String> titles() {
        // Длинные названия в каталоге сокращены. Полный текст есть в атрибуте title.
        return driver.findElements(BOOKS).stream()
                .map(book -> book.findElement(TITLE).getDomAttribute("title"))
                .toList();
    }

    public String firstPrice() {
        return driver.findElement(BOOKS).findElement(PRICE).getText();
    }

    public BookPage openFirstBook() {
        driver.findElement(BOOKS).findElement(TITLE).click();
        return new BookPage(driver);
    }

    public CatalogPage selectCategory(String category) {
        return follow(By.linkText(category));
    }

    public CatalogPage nextPage() {
        return follow(NEXT);
    }

    public CatalogPage previousPage() {
        return follow(PREVIOUS);
    }

    public String pageCounter() {
        return driver.findElement(COUNTER).getText();
    }

    public boolean hasNextPage() {
        return !driver.findElements(NEXT).isEmpty();
    }

    private CatalogPage follow(By link) {
        WebElement oldHeading = driver.findElement(HEADING);
        wait.until(elementToBeClickable(link)).click();
        wait.until(stalenessOf(oldHeading));
        return new CatalogPage(driver);
    }
}
