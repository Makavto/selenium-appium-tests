package tests.web;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.*;
import pages.web.BookPage;
import pages.web.CatalogPage;

import java.util.HashSet;
import java.util.List;

import static org.testng.Assert.*;

public class CatalogTest {
    private WebDriver driver;
    private CatalogPage catalog;

    @BeforeClass
    public void startBrowser() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1440,1000");
        if (Boolean.parseBoolean(System.getProperty("headless", "true"))) {
            options.addArguments("--headless=new");
        }
        if (System.getProperty("chrome.binary") != null) {
            options.setBinary(System.getProperty("chrome.binary"));
        }
        driver = new ChromeDriver(options);
    }

    @BeforeMethod
    public void openCatalog() {
        driver.get(System.getProperty("baseUrl", "https://books.toscrape.com/"));
        catalog = new CatalogPage(driver);
    }

    @DataProvider
    public Object[][] categories() {
        return new Object[][] {
                {"Travel", "It's Only the Himalayas", 11},
                {"Mystery", "Sharp Objects", 20}
        };
    }

    @Test(dataProvider = "categories", description = "В выбранной категории меняются заголовок и список книг")
    public void filterByCategory(String category, String firstBook, int count) {
        CatalogPage section = catalog.selectCategory(category);
        assertEquals(section.heading(), category);
        List<String> titles = section.titles();
        assertEquals(titles.size(), count);
        assertEquals(titles.get(0), firstBook);
    }

    @Test(description = "Название и цена в карточке совпадают с каталогом")
    public void openBookFromCatalog() {
        String title = catalog.titles().get(0);
        String price = catalog.firstPrice();
        BookPage book = catalog.openFirstBook();
        assertEquals(book.title(), title);
        assertEquals(book.price(), price);
        assertEquals(book.upc(), "a897fe39b1053632");
    }

    @Test(description = "После перехода вперёд и назад восстанавливается исходный список")
    public void navigateBetweenPages() {
        List<String> initial = catalog.titles();
        CatalogPage second = catalog.nextPage();
        assertEquals(second.pageCounter(), "Page 2 of 50");
        assertEquals(second.titles().get(0), "In Her Wake");
        CatalogPage first = second.previousPage();
        assertEquals(first.pageCounter(), "Page 1 of 50");
        assertEquals(first.titles(), initial);
    }

    @Test(description = "Вторая страница Mystery дополняет первую до 32 разных книг")
    public void reachEndOfCategory() {
        CatalogPage mystery = catalog.selectCategory("Mystery");
        var titles = new HashSet<>(mystery.titles());
        CatalogPage last = mystery.nextPage();
        assertEquals(last.heading(), "Mystery");
        assertFalse(last.hasNextPage(), "На последней странице осталась ссылка next");
        List<String> remaining = last.titles();
        assertEquals(remaining.size(), 12);
        titles.addAll(remaining);
        assertEquals(titles.size(), 32, "Есть пропуски или повторяющиеся книги");
    }

    @Test(description = "Ссылка над карточкой возвращает в категорию книги")
    public void returnFromBookToCategory() {
        CatalogPage travel = catalog.selectCategory("Travel");
        List<String> expected = travel.titles();
        CatalogPage reopened = travel.openFirstBook().returnToCategory();
        assertEquals(reopened.heading(), "Travel");
        assertEquals(reopened.titles(), expected);
    }

    @AfterClass(alwaysRun = true)
    public void closeBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }
}
