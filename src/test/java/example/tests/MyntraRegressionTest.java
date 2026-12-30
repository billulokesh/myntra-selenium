package example.tests;

import example.config.TestConfig;
import example.pages.HomePage;
import example.pages.ProductPage;
import example.pages.SearchResultsPage;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class MyntraRegressionTest extends BaseUiTest {
    @DataProvider(name = "categoryQueries")
    public Object[][] categoryQueries() {
        return new Object[][] {
            {"men", "men shirt"},
            {"boys", "boys shirt"},
            {"girls", "girls dress"},
            {"women/ladies", "women kurti"}
        };
    }

    @Test(dataProvider = "categoryQueries", groups = "regression")
    public void categorySearchReturnsProducts(String category, String query) {
        HomePage home = new HomePage(driver);
        home.open();
        home.search(query);
        Assert.assertTrue(new SearchResultsPage(driver).hasProducts(),
                "Search should return products for category: " + category);
    }

    @Test(groups = "regression")
    public void configuredPincodeShowsDeliveryWithinOneDay() {
        if (!TestConfig.pincode().matches("\\d{6}")) {
            throw new SkipException("Set -Dmyntra.pincode to a six-digit pincode to run delivery verification");
        }

        HomePage home = new HomePage(driver);
        home.open();
        home.search("blue shirt");
        ProductPage product = home.openFirstResult();
        product.waitUntilLoaded();

        boolean oneDayDelivery = product.deliveryAvailableWithinOneDay(TestConfig.pincode());
        Assert.assertTrue(oneDayDelivery,
                "The selected product is not showing delivery within one day for the configured pincode");
    }
}
