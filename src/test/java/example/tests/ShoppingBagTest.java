package example.tests;

import example.pages.CartPage;
import example.pages.HomePage;
import example.pages.ProductPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class ShoppingBagTest extends BaseUiTest {
    @Test(groups = "smoke")
    public void addProductAndRemoveItFromBag() {
        HomePage home = new HomePage(driver);
        home.open();
        home.search("women dress");
        ProductPage product = home.openFirstResult();
        product.waitUntilLoaded();
        product.chooseFirstAvailableSize();
        product.addToBag();

        CartPage cart = new CartPage(driver);
        cart.openFromHeader();
        Assert.assertTrue(cart.isOpen(), "Bag should be open after adding the product");
        int countBeforeRemove = cart.itemCount();
        Assert.assertTrue(countBeforeRemove > 0, "Bag should contain the added product");
        cart.removeFirstItem();
        Assert.assertTrue(cart.itemCount() < countBeforeRemove, "Removing the product should reduce bag count");
    }

    @Test(groups = "regression")
    public void bagItemRemainsAfterRefreshingCart() {
        HomePage home = new HomePage(driver);
        home.open();
        home.search("women dress");
        ProductPage product = home.openFirstResult();
        product.waitUntilLoaded();
        product.chooseFirstAvailableSize();
        product.addToBag();

        CartPage cart = new CartPage(driver);
        cart.openFromHeader();
        int countBeforeRefresh = cart.itemCount();
        Assert.assertTrue(countBeforeRefresh > 0, "Bag should contain the added product");

        driver.navigate().refresh();
        Assert.assertTrue(new CartPage(driver).itemCount() >= countBeforeRefresh,
                "Refreshing the bag should preserve its item");
    }
}
