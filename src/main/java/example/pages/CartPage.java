package example.pages;

import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class CartPage extends BasePage {
    private static final By BAG_LINK = By.cssSelector("a[href*='/checkout/cart'], .desktop-cart");
    private static final By CART_CONTENT = By.cssSelector(".cart-items");
    private static final By CART_ITEMS = By.cssSelector(
            ".itemContainer-base, [class*='itemContainer-base-item'], [class*='cartItem']");
    private static final By REMOVE_BUTTON = By.cssSelector(
            ".itemContainer-base-remove, [class*='removeFromBag'], button[aria-label*='remove' i]");
    private static final By REMOVE_TEXT = By.xpath(
            "//*[self::button or self::a or self::div or self::span][normalize-space(.)='REMOVE']");
    private static final By REMOVE_DIALOGS = By.cssSelector("[role='dialog']");
    private static final By REMOVE_DIALOG_CONTROLS = By.cssSelector("button, [role='button'], a");
    private static final By REMOVE_DIALOG_TEXT_ACTIONS = By.xpath(
            ".//*[self::div or self::span][normalize-space(.)='REMOVE']");
    private static final Pattern SELECTED_ITEMS = Pattern.compile("(\\d+)\\s*/\\s*\\d+\\s+ITEMS?\\s+SELECTED",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern PRICE_DETAILS_ITEMS = Pattern.compile("PRICE DETAILS\\s*\\((\\d+)\\s+ITEMS?\\)",
            Pattern.CASE_INSENSITIVE);

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public void openFromHeader() {
        WebElement visibleBagControl = wait.until(d -> d.findElements(BAG_LINK).stream()
                .filter(WebElement::isDisplayed)
                .filter(WebElement::isEnabled)
                .filter(element -> element.getRect().getWidth() > 0 && element.getRect().getHeight() > 0)
                .findFirst()
                .orElse(null));
        visibleBagControl.click();
        wait.until(ExpectedConditions.or(
                ExpectedConditions.urlContains("/checkout/cart"),
                ExpectedConditions.presenceOfElementLocated(CART_CONTENT)));
    }

    public boolean isOpen() {
        return driver.getCurrentUrl().contains("/checkout/cart")
                || !driver.findElements(CART_CONTENT).isEmpty();
    }

    public int itemCount() {
        int cardCount = driver.findElements(CART_ITEMS).size();
        if (cardCount > 0) return cardCount;

        String text = driver.findElement(By.tagName("body")).getText();
        Matcher selected = SELECTED_ITEMS.matcher(text);
        if (selected.find()) return Integer.parseInt(selected.group(1));
        Matcher details = PRICE_DETAILS_ITEMS.matcher(text);
        return details.find() ? Integer.parseInt(details.group(1)) : 0;
    }

    public void removeFirstItem() {
        int oldCount = itemCount();
        if (oldCount == 0) throw new IllegalStateException("Cart has no item to remove.");
        WebElement remove = findRemoveControl();
        remove.click();
        confirmRemovalIfPrompted();
        wait.until(d -> itemCount() < oldCount || isEmptyBag());
    }

    private WebElement findRemoveControl() {
        List<WebElement> knownControls = driver.findElements(REMOVE_BUTTON);
        for (WebElement control : knownControls) {
            if (control.isDisplayed() && control.isEnabled()) return control;
        }
        return wait.until(d -> d.findElements(REMOVE_TEXT).stream()
                .filter(WebElement::isDisplayed)
                .filter(WebElement::isEnabled)
                .findFirst().orElse(null));
    }

    private void confirmRemovalIfPrompted() {
        for (WebElement dialog : driver.findElements(REMOVE_DIALOGS)) {
            if (!dialog.isDisplayed()
                    || !dialog.getText().toLowerCase(Locale.ROOT).contains("remove")) continue;
            WebElement confirm = findDialogRemoveAction(dialog);
            if (confirm != null) {
                confirm.click();
                return;
            }
            throw new IllegalStateException("Bag removal dialog appeared without a visible Remove action.");
        }
    }

    private WebElement findDialogRemoveAction(WebElement dialog) {
        List<WebElement> controls = dialog.findElements(REMOVE_DIALOG_CONTROLS);
        for (WebElement control : controls) {
            if (control.isDisplayed() && control.isEnabled()
                    && control.getText().trim().equalsIgnoreCase("remove")) return control;
        }

        return dialog.findElements(REMOVE_DIALOG_TEXT_ACTIONS).stream()
                .filter(WebElement::isDisplayed)
                .filter(element -> element.getText().trim().equalsIgnoreCase("remove"))
                .findFirst().orElse(null);
    }

    private boolean isEmptyBag() {
        String text = driver.findElement(By.tagName("body")).getText().toLowerCase(Locale.ROOT);
        return text.contains("bag is empty") || text.contains("your bag is empty");
    }
}
