package example.pages;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.By;
import org.openqa.selenium.SearchContext;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class SearchResultsPage extends BasePage {
    private static final By PRODUCTS = By.cssSelector("li.product-base");
    private static final By SORT_CONTROL = By.cssSelector(".sort-sortBy");
    private static final By SORT_OPTIONS = By.cssSelector(".sort-list li");
    private static final By FILTER_SECTIONS = By.cssSelector(".vertical-filters-filters");
    private static final By FILTER_LABELS = By.cssSelector("label");
    private static final By FILTER_ROWS = By.cssSelector(".vertical-filters-label");

    public SearchResultsPage(WebDriver driver) {
        super(driver);
    }

    public boolean hasProducts() {
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(PRODUCTS));
            return !driver.findElements(PRODUCTS).isEmpty();
        } catch (org.openqa.selenium.TimeoutException e) {
            return false;
        }
    }

    public int productCount() {
        return driver.findElements(PRODUCTS).size();
    }

    public boolean hasNoResultsMessage() {
        String body = driver.findElement(By.tagName("body")).getText().toLowerCase(Locale.ROOT);
        return body.contains("no results") || body.contains("no products found")
                || body.contains("we couldn't find") || body.contains("we could not find");
    }

    public boolean searchTermIsVisible(String query) {
        return normalizeWords(driver.findElement(By.tagName("body")).getText())
                .contains(normalizeWords(query));
    }

    public boolean hasVisibleProductCardDetails() {
        if (driver.findElements(PRODUCTS).isEmpty()) return false;
        WebElement first = driver.findElements(PRODUCTS).get(0);
        return first.findElements(By.cssSelector(".product-brand, h3")).stream().anyMatch(WebElement::isDisplayed)
                && first.findElements(By.cssSelector(".product-product, h4")).stream().anyMatch(WebElement::isDisplayed)
                && first.findElements(By.cssSelector(".product-price, .product-discountedPrice"))
                        .stream().anyMatch(WebElement::isDisplayed);
    }

    public void waitForSearchState() {
        wait.until(d -> !d.findElements(PRODUCTS).isEmpty() || hasNoResultsMessage());
    }

    public void sortPriceLowToHigh() {
        chooseSortOption("price: low to high");
    }

    public void sortPriceHighToLow() {
        chooseSortOption("price: high to low");
    }

    private void chooseSortOption(String wantedSort) {
        List<WebElement> beforeSort = driver.findElements(PRODUCTS);
        WebElement oldFirstProduct = beforeSort.isEmpty() ? null : beforeSort.get(0);
        clickable(SORT_CONTROL).click();
        WebElement option = wait.until(d -> d.findElements(SORT_OPTIONS).stream()
                .filter(WebElement::isDisplayed)
                .filter(element -> element.getText().toLowerCase(Locale.ROOT).contains(wantedSort))
                .findFirst().orElse(null));
        option.click();
        if (oldFirstProduct != null) {
            try {
                wait.until(ExpectedConditions.stalenessOf(oldFirstProduct));
            } catch (org.openqa.selenium.TimeoutException ignored) {
                // Some page versions update product cards in place.
            }
        }
        wait.until(d -> !d.findElements(PRODUCTS).isEmpty());
    }

    public List<Long> visibleProductPrices() {
        List<Long> prices = new ArrayList<>();
        Pattern currency = Pattern.compile("(?i)(?:Rs\\.?|₹)\\s*([0-9][0-9,]*)");
        for (WebElement product : driver.findElements(PRODUCTS)) {
            Matcher matcher = currency.matcher(product.getText());
            if (matcher.find()) prices.add(Long.parseLong(matcher.group(1).replace(",", "")));
        }
        return prices;
    }

    public String selectFirstFilterOption(String groupName) {
        WebElement section = filterSection(groupName);
        WebElement option = filterOptions(section).stream()
                .filter(element -> !filterOptionName(element).isBlank())
                .findFirst().orElseThrow(() -> new IllegalStateException("No options found for filter: " + groupName));
        String selected = filterOptionName(option);
        clickFilterOption(option);
        wait.until(d -> isFilterSelected(selected));
        return selected;
    }

    public void selectFilter(String groupName, String optionName) {
        WebElement section = filterSection(groupName);
        WebElement option = findFilterOption(section, optionName);
        clickFilterOption(option);
        wait.until(d -> isFilterSelected(optionName));
    }

    public boolean isFilterSelected(String optionName) {
        return filterOptions(driver).stream()
                .filter(element -> normalizedFilterOptionName(element).equals(normalizeWords(optionName)))
                .anyMatch(this::hasSelectedState);
    }

    public void clearFilter(String optionName) {
        if (!isFilterSelected(optionName)) return;
        clickFilterOption(findFilterOptionInPage(optionName));
        wait.until(d -> !isFilterSelected(optionName));
    }

    private WebElement filterSection(String groupName) {
        String target = groupName.trim().toLowerCase(Locale.ROOT);
        return wait.until(d -> d.findElements(FILTER_SECTIONS).stream()
                .filter(WebElement::isDisplayed)
                .filter(section -> section.findElements(By.cssSelector(".vertical-filters-header")).stream()
                        .anyMatch(header -> header.getText().trim().toLowerCase(Locale.ROOT).equals(target)))
                .findFirst().orElse(null));
    }

    private WebElement findFilterOption(WebElement section, String optionName) {
        String target = normalizeWords(optionName);
        return filterOptions(section).stream()
                .filter(element -> normalizedFilterOptionName(element).equals(target))
                .findFirst().orElseThrow(() -> new IllegalStateException("Filter option not found: " + optionName));
    }

    private WebElement findFilterOptionInPage(String optionName) {
        String target = normalizeWords(optionName);
        return filterOptions(driver).stream()
                .filter(element -> normalizedFilterOptionName(element).equals(target))
                .findFirst().orElseThrow(() -> new IllegalStateException("Filter option not found: " + optionName));
    }

    private List<WebElement> filterOptions(SearchContext scope) {
        List<WebElement> labels = scope.findElements(FILTER_LABELS).stream()
                .filter(WebElement::isDisplayed)
                .toList();
        if (!labels.isEmpty()) return labels;
        return scope.findElements(FILTER_ROWS).stream().filter(WebElement::isDisplayed).toList();
    }

    private void clickFilterOption(WebElement option) {
        List<WebElement> checkboxes = option.findElements(By.cssSelector("input[type='checkbox']"));
        if (!checkboxes.isEmpty() && checkboxes.get(0).isDisplayed() && checkboxes.get(0).isEnabled()) {
            checkboxes.get(0).click();
        } else {
            option.click();
        }
    }

    private boolean hasSelectedState(WebElement option) {
        if (option.findElements(By.cssSelector("input[type='checkbox']:checked")).size() > 0) return true;
        if ("true".equalsIgnoreCase(option.getAttribute("aria-checked"))) return true;
        String classes = option.getAttribute("class");
        if (hasSelectedClass(classes)) return true;
        List<WebElement> checkboxes = option.findElements(By.cssSelector("input[type='checkbox']"));
        return !checkboxes.isEmpty() && checkboxes.get(0).isSelected();
    }

    private String filterOptionName(WebElement option) {
        return option.getText().replaceFirst("\\s*\\([\\d,]+\\)\\s*$", "").trim();
    }

    private String normalizedFilterOptionName(WebElement option) {
        return normalizeWords(filterOptionName(option));
    }

    private boolean hasSelectedClass(String classes) {
        if (classes == null) return false;
        String normalized = classes.toLowerCase(Locale.ROOT);
        return normalized.contains("checked") || normalized.contains("selected");
    }

    private String normalizeWords(String text) {
        return text.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]+", " ").trim()
                .replaceAll("\\s+", " ");
    }
}
