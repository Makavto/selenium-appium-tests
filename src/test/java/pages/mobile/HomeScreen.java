package pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class HomeScreen {
    private static final By FORWARD = AppiumBy.accessibilityId("Forward");
    private static final By SKIP = AppiumBy.androidUIAutomator("new UiSelector().text(\"Skip\")");
    private static final By CLOSE = AppiumBy.accessibilityId("Close");
    private static final By SEARCH_TAB = AppiumBy.androidUIAutomator("new UiSelector().text(\"Search\")");
    private static final By SEARCH_CARD = By.id("org.wikipedia:id/search_card");

    private final AndroidDriver driver;

    public HomeScreen(AndroidDriver driver) {
        this.driver = driver;
    }

    public SearchScreen openSearch() {
        new WebDriverWait(driver, Duration.ofSeconds(35))
                .ignoring(StaleElementReferenceException.class)
                .withMessage("Не удалось открыть поиск Wikipedia")
                .until(d -> openSearchIfReady());
        return new SearchScreen(driver);
    }

    private boolean openSearchIfReady() {
        // При первом запуске поверх вкладок могут появиться подсказки или предложение добавить виджет.
        for (By button : List.of(CLOSE, FORWARD, SKIP, SEARCH_CARD, SEARCH_TAB)) {
            var matches = driver.findElements(button);
            if (!matches.isEmpty()) {
                matches.get(0).click();
                return button.equals(SEARCH_CARD);
            }
        }
        return false;
    }
}
