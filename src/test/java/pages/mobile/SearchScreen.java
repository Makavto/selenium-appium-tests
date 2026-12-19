package pages.mobile;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.openqa.selenium.support.ui.ExpectedConditions.*;

public class SearchScreen {
    private static final By INPUT = By.id("org.wikipedia:id/search_src_text");
    private static final By CLEAR = By.id("org.wikipedia:id/search_close_btn");
    private static final By RECENT = By.id("org.wikipedia:id/recent_searches_recycler");
    private static final By FIRST_RESULT = By.xpath(
            "(//*[@resource-id='org.wikipedia:id/fragment_search_results']//android.widget.TextView)[1]");

    private final AndroidDriver driver;
    private final WebDriverWait wait;

    public SearchScreen(AndroidDriver driver) {
        this.driver = driver;
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    public void searchFor(String query) {
        wait.until(visibilityOfElementLocated(INPUT)).sendKeys(query);
    }

    private WebElement firstResult() {
        wait.until(invisibilityOfElementLocated(RECENT));
        return wait.until(visibilityOfElementLocated(FIRST_RESULT));
    }

    public String firstTitle() {
        return firstResult().getText();
    }

    public ArticleScreen openFirstResult() {
        firstResult().click();
        return new ArticleScreen(driver);
    }

    public void clearQuery() {
        firstResult();
        wait.until(elementToBeClickable(CLEAR)).click();
        wait.until(invisibilityOfElementLocated(CLEAR));
    }

    public String inputText() {
        return wait.until(visibilityOfElementLocated(INPUT)).getText();
    }

    public String latestQuery() {
        return wait.until(visibilityOfElementLocated(RECENT))
                .findElement(By.className("android.widget.TextView")).getText();
    }
}
