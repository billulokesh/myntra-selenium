package example.tests;

import example.pages.HomePage;
import example.pages.ProductPage;
import example.pages.SearchResultsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class NavigationTest extends BaseUiTest {
    @Test(groups = "sanity")
    public void primaryShoppingDepartmentsAreVisible() {
        HomePage home = new HomePage(driver);
        home.open();
        Assert.assertTrue(home.isSearchAvailable(), "Search should be available on the home page");
        for (String category : new String[] {"Men", "Women", "Kids", "Home", "Beauty"}) {
            Assert.assertTrue(home.hasMainCategory(category), "Missing primary category: " + category);
        }
    }

    @Test(groups = "regression")
    public void womenDepartmentCanBeOpened() {
        HomePage home = new HomePage(driver);
        home.open();
        home.openMainCategory("Women");
        Assert.assertTrue(driver.getCurrentUrl().toLowerCase().contains("women"),
                "Opening Women should navigate to a women shopping page");
    }

    @Test(groups = "regression")
    public void browserBackAndForwardReturnBetweenResultsAndProduct() {
        HomePage home = new HomePage(driver);
        home.open();
        home.search("women dress");
        SearchResultsPage results = new SearchResultsPage(driver);
        Assert.assertTrue(results.hasProducts(), "Search should return results before opening a product");
        String resultsUrl = driver.getCurrentUrl();

        ProductPage product = home.openFirstResultInCurrentTab();
        product.waitUntilLoaded();
        String productUrl = driver.getCurrentUrl();
        Assert.assertNotEquals(productUrl, resultsUrl, "Opening a product should navigate away from results");

        driver.navigate().back();
        Assert.assertTrue(new SearchResultsPage(driver).hasProducts(),
                "Browser Back should return to search results");
        Assert.assertEquals(driver.getCurrentUrl(), resultsUrl, "Back should restore the search URL");

        driver.navigate().forward();
        new ProductPage(driver).waitUntilLoaded();
        Assert.assertEquals(driver.getCurrentUrl(), productUrl, "Forward should reopen the product page");
    }
}
