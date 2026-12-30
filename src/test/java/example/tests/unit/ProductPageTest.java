package example.tests.unit;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import example.pages.ProductPage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class ProductPageTest {
    private WebDriver driver;
    private ProductPage page;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        driver = mock(WebDriver.class);
        page = new ProductPage(driver);
    }

    @Test(groups = "regression")
    public void selectsVisibleAvailableSize42() {
        WebElement size42 = sizeOption(true, true, "size-buttons-size-button");
        when(driver.findElements(org.mockito.ArgumentMatchers.any())).thenReturn(List.of(size42));
        page.chooseSize42();
        verify(size42).click();
    }

    @Test(groups = "regression")
    public void reportsSize42NotOfferedWhenNoMatchingOptionExists() {
        when(driver.findElements(org.mockito.ArgumentMatchers.any())).thenReturn(List.of());
        IllegalStateException error = expectIllegalState();
        Assert.assertTrue(error.getMessage().contains("not available"));
    }

    @Test(groups = "regression")
    public void reportsSize42OutOfStockWhenOptionIsDisabled() {
        WebElement size42 = sizeOption(true, false, "size-buttons-size-button disabled");
        when(driver.findElements(org.mockito.ArgumentMatchers.any())).thenReturn(List.of(size42));
        IllegalStateException error = expectIllegalState();
        Assert.assertTrue(error.getMessage().contains("out of stock"));
        verify(size42, never()).click();
    }

    @Test(groups = "regression")
    public void reportsSize42OutOfStockWhenDisabledAttributeIsPresent() {
        WebElement size42 = sizeOption(true, true, "size-buttons-size-button");
        when(size42.getAttribute("disabled")).thenReturn("true");
        when(driver.findElements(org.mockito.ArgumentMatchers.any())).thenReturn(List.of(size42));
        IllegalStateException error = expectIllegalState();
        Assert.assertTrue(error.getMessage().contains("out of stock"));
        verify(size42, never()).click();
    }

    @Test(groups = "regression")
    public void reportsSize42UnavailableWhenAllMatchesAreHidden() {
        WebElement hidden = sizeOption(false, true, "size-buttons-size-button");
        when(driver.findElements(org.mockito.ArgumentMatchers.any())).thenReturn(List.of(hidden));
        IllegalStateException error = expectIllegalState();
        Assert.assertTrue(error.getMessage().contains("not available"));
        verify(hidden, never()).click();
    }

    @Test(groups = "regression")
    public void skipsHiddenDuplicateAndChoosesVisibleAvailableSize42() {
        WebElement hidden = sizeOption(false, true, "size-buttons-size-button");
        WebElement visible = sizeOption(true, true, "size-buttons-size-button");
        when(driver.findElements(org.mockito.ArgumentMatchers.any())).thenReturn(List.of(hidden, visible));
        page.chooseSize42();
        verify(hidden, never()).click();
        verify(visible).click();
    }

    private IllegalStateException expectIllegalState() {
        try {
            page.chooseSize42();
        } catch (IllegalStateException expected) {
            return expected;
        }
        Assert.fail("Expected size selection to report an unavailable or out-of-stock sizes lokesh added");
        return null;
    }

    private WebElement sizeOption(boolean displayed, boolean enabled, String classes) {
        WebElement option = mock(WebElement.class);
        when(option.isDisplayed()).thenReturn(displayed);
        when(option.isEnabled()).thenReturn(enabled);
        when(option.getAttribute("disabled")).thenReturn(null);
        when(option.getAttribute("class")).thenReturn(classes);
        return option;
    }
}
