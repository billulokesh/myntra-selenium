package example.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.Keys;

public class ProductPage extends BasePage {
    private static final By ADD_TO_BAG = By.cssSelector(".pdp-add-to-bag");
    private static final By SIZE_42 = By.xpath(
            "//*[contains(@class,'size-buttons-size-button') and normalize-space(.)='42']");
    private static final By LOGIN_PROMPT = By.cssSelector(
            "input[placeholder*='mobile' i], input[placeholder*='phone' i], .login-title");
    private static final By PINCODE = By.cssSelector("input[placeholder*='pincode' i], input[placeholder*='pin code' i]");
    private static final By CHECK_PINCODE = By.xpath(
            "//*[self::button or self::div][contains(translate(normalize-space(.),'CHECK','check'),'check')]");

    public ProductPage(WebDriver driver) {
        super(driver);
    }

    public void waitUntilLoaded() {
        visible(ADD_TO_BAG);
    }

    public boolean hasProductDetails() {
        return hasVisibleElement(By.cssSelector(".pdp-title, .pdp-name"))
                && hasVisibleElement(By.cssSelector(".pdp-price, .pdp-price strong"))
                && hasVisibleElement(By.cssSelector("img.image-grid-image, .image-grid-image"));
    }

    public int visibleSizeCount() {
        return (int) driver.findElements(By.cssSelector(".size-buttons-size-button"))
                .stream().filter(WebElement::isDisplayed).count();
    }

    private boolean hasVisibleElement(By locator) {
        return driver.findElements(locator).stream().anyMatch(WebElement::isDisplayed);
    }

    public void chooseFirstAvailableSize() {
        List<WebElement> sizes = driver.findElements(By.cssSelector(".size-buttons-size-button"));
        for (WebElement size : sizes) {
            if (!size.isDisplayed()) continue;
            String classes = size.getAttribute("class");
            boolean disabled = !size.isEnabled() || size.getAttribute("disabled") != null
                    || (classes != null && (classes.contains("disabled") || classes.contains("out-of-stock")));
            if (!disabled) {
                size.click();
                return;
            }
        }
        throw new IllegalStateException("No available sizes are displayed for this product.");
    }

    public void chooseSize42() {
        List<WebElement> options = driver.findElements(SIZE_42);
        if (options.isEmpty()) {
            throw new IllegalStateException("Size 42 is not available for this product (out of stock or not offered).");
        }

        boolean size42Shown = false;
        for (WebElement option : options) {
            if (!option.isDisplayed()) {
                continue;
            }
            size42Shown = true;
            String classes = option.getAttribute("class");
            boolean disabled = !option.isEnabled() || option.getAttribute("disabled") != null
                    || (classes != null && (classes.contains("disabled") || classes.contains("out-of-stock")));
            if (!disabled) {
                option.click();
                return;
            }
        }
        if (size42Shown) {
            throw new IllegalStateException("Size 42 is out of stock for this product.");
        }
        throw new IllegalStateException("Size 42 is not available for this product (out of stock or not offered).");
    }

    public void addToBag() {
        try {
            clickable(ADD_TO_BAG).click();
        } catch (TimeoutException e) {
            if (!driver.findElements(LOGIN_PROMPT).isEmpty()) {
                throw new IllegalStateException(
                        "Myntra requires account authentication before adding this item; authentication is outside this suite.",
                        e);
            }
            throw e;
        }
    }

    public boolean deliveryAvailableWithinOneDay(String pincode) {
        WebElement pinInput = clickable(PINCODE);
        pinInput.clear();
        pinInput.sendKeys(pincode);
        String previousText = driver.findElement(By.tagName("body")).getText();
        clickable(CHECK_PINCODE).click();
        String updatedText = wait.until(d -> {
            String text = d.findElement(By.tagName("body")).getText();
            return text.equals(previousText) ? null : text;
        });
        String normalized = updatedText.toLowerCase(java.util.Locale.ROOT);
        return normalized.contains("tomorrow") || normalized.matches("(?s).*\\b1\\s*day\\b.*");
    }
}
