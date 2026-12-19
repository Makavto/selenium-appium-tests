package pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

import static org.openqa.selenium.support.ui.ExpectedConditions.*;

public class ArticleScreen {
    // Первый TextView иногда содержит подзаголовок. Название документа хранится в WebView.
    private static final By TITLE = By.xpath("//android.webkit.WebView[@text!='']");
    private static final By REVIEW = AppiumBy.accessibilityId("Explore your Wikipedia Year in Review");
    private static final By CLOSE = AppiumBy.accessibilityId("Close");
    private static final By CONTENTS = By.id("org.wikipedia:id/page_contents");
    private static final By SECTION = By.id("org.wikipedia:id/page_toc_item_text");

    private final WebDriverWait wait;

    public ArticleScreen(AndroidDriver driver) {
        wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        // В декабре при первом открытии статьи поверх неё могут появиться итоги года.
        wait.until(or(visibilityOfElementLocated(REVIEW), visibilityOfElementLocated(TITLE)));
        if (!driver.findElements(REVIEW).isEmpty()) {
            wait.until(elementToBeClickable(CLOSE)).click();
            wait.until(invisibilityOfElementLocated(REVIEW));
        }
    }

    public String title() {
        return wait.until(visibilityOfElementLocated(TITLE)).getText();
    }

    public List<String> openContents() {
        wait.until(visibilityOfElementLocated(TITLE));
        wait.until(elementToBeClickable(CONTENTS)).click();
        wait.until(numberOfElementsToBeMoreThan(SECTION, 2));
        return wait.until(visibilityOfAllElementsLocatedBy(SECTION)).stream()
                .map(WebElement::getText).toList();
    }
}
