package example.tests;

import example.pages.HomePage;
import example.pages.ProductPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class ProductDetailsTest extends BaseUiTest {
    @Test(groups = "smoke")
    public void productPageShowsImagesPriceNameAndSizeOptions() {
        HomePage home = new HomePage(driver);
        home.open();
        home.search("women dress");
        ProductPage product = home.openFirstResult();
        product.waitUntilLoaded();

        Assert.assertTrue(product.hasProductDetails(), "Product image, title, and price should be visible");
        Assert.assertTrue(product.visibleSizeCount() > 0, "Product should show size options");
    }
}
