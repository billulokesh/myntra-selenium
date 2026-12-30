package example.pages;

import java.util.Set;

import example.config.TestConfig;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class HomePage extends BasePage {
    private static final By SEARCH = By.cssSelector("input.desktop-searchBar");
    private static final By FIRST_RESULT = By.cssSelector("li.product-base a[href]");
    private static final By MAIN_CATEGORY_LINKS = By.cssSelector(".desktop-navContent a, a[data-group]");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public void open() {
        driver.get(TestConfig.baseUrl());
    }

    public boolean isSearchAvailable() {
        return visible(SEARCH).isDisplayed();
    }

    public boolean hasMainCategory(String category) {
        String target = category.trim().toLowerCase(java.util.Locale.ROOT);
        return driver.findElements(MAIN_CATEGORY_LINKS).stream()
                .anyMatch(link -> link.isDisplayed()
                        && matchesCategory(target, link.getText()));
    }

    public void openMainCategory(String category) {
        String target = category.trim().toLowerCase(java.util.Locale.ROOT);
        WebElement categoryLink = wait.until(d -> d.findElements(MAIN_CATEGORY_LINKS).stream()
                .filter(WebElement::isDisplayed)
                .filter(link -> matchesCategory(target, link.getText()))
                .findFirst().orElse(null));
        categoryLink.click();
    }

    private boolean matchesCategory(String target, String label) {
        String actual = label.trim().toLowerCase(java.util.Locale.ROOT);
        return actual.equals(target)
                || (target.equals("home") && (actual.equals("home & living") || actual.equals("home and living")));
    }

    public void search(String query) {
        var searchBox = clickable(SEARCH);
        searchBox.clear();
        searchBox.sendKeys(query, Keys.ENTER);
    }

    public ProductPage openFirstResult() {
        String originalUrl = driver.getCurrentUrl();
        String originalHandle = driver.getWindowHandle();
        int oldWindowCount = driver.getWindowHandles().size();
        clickable(FIRST_RESULT).click();
        wait.until(d -> d.getWindowHandles().size() > oldWindowCount
                || !d.getCurrentUrl().equals(originalUrl));
        Set<String> handles = driver.getWindowHandles();
        if (handles.size() > oldWindowCount) {
            handles.stream().filter(handle -> !handle.equals(originalHandle))
                    .reduce((first, second) -> second)
                    .ifPresent(handle -> driver.switchTo().window(handle));
        }
        return new ProductPage(driver);
    }

    public ProductPage openFirstResultInCurrentTab() {
        String productUrl = clickable(FIRST_RESULT).getAttribute("href");
        if (productUrl == null || productUrl.isBlank()) {
            throw new IllegalStateException("The first search result does not have a product URL.");
        }
        driver.get(productUrl);
        return new ProductPage(driver);
    }
}
