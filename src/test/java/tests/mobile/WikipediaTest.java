package tests.mobile;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.testng.annotations.*;
import pages.mobile.HomeScreen;
import pages.mobile.SearchScreen;

import java.net.MalformedURLException;
import java.net.URI;
import java.util.List;

import static org.testng.Assert.*;

public class WikipediaTest {
    private AndroidDriver driver;
    private SearchScreen search;

    @BeforeMethod
    public void startWikipedia() throws MalformedURLException {
        var options = new UiAutomator2Options()
                .setAppPackage("org.wikipedia")
                .setAppActivity("org.wikipedia.main.MainActivity")
                .setNoReset(true);
        options.setCapability("appium:forceAppLaunch", true);
        options.setCapability("appium:shouldTerminateApp", true);
        if (System.getProperty("udid") != null) {
            options.setUdid(System.getProperty("udid"));
        }
        String server = System.getProperty("appium.url", "http://127.0.0.1:4723");
        driver = new AndroidDriver(URI.create(server).toURL(), options);
        search = new HomeScreen(driver).openSearch();
    }

    @DataProvider
    public Object[][] queries() {
        return new Object[][] {{"Mars"}, {"Saturn"}};
    }

    @Test(dataProvider = "queries", description = "Первый результат соответствует запросу")
    public void findPlanet(String name) {
        search.searchFor(name);
        assertEquals(search.firstTitle(), name);
    }

    @Test(description = "После очистки поля запрос остаётся в истории поиска")
    public void clearSearch() {
        search.searchFor("Venus");
        search.clearQuery();
        assertEquals(search.inputText(), "Search Wikipedia");
        assertEquals(search.latestQuery(), "Venus");
    }

    @Test(description = "Из поиска открывается статья с нужным заголовком")
    public void openArticle() {
        search.searchFor("Saturn");
        assertEquals(search.openFirstResult().title(), "Saturn");
    }

    @Test(description = "В оглавлении статьи о Марсе есть раздел о формировании планеты")
    public void checkArticleContents() {
        search.searchFor("Mars");
        List<String> sections = search.openFirstResult().openContents();
        assertEquals(sections.get(0), "Mars");
        assertTrue(sections.contains("Formation"), "Разделы в оглавлении " + sections);
    }

    @AfterMethod(alwaysRun = true)
    public void stopWikipedia() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }
}
