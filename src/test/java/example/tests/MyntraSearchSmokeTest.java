package example.tests;

import example.pages.HomePage;
import example.pages.SearchResultsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class MyntraSearchSmokeTest extends BaseUiTest {
    @Test(groups = "smoke")
    public void blueShirtSearchReturnsProducts() {
        HomePage home = new HomePage(driver);
        home.open();
        home.search("blue shirt");
        Assert.assertTrue(new SearchResultsPage(driver).hasProducts(),
                "Blue shirt search should return at least one product");
    }
}
