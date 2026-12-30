package example.tests;

import example.pages.HomePage;
import example.pages.SearchResultsPage;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class CatalogSearchTest extends BaseUiTest {
    @DataProvider(name = "catalogQueries")
    public Object[][] catalogQueries() {
        return new Object[][] {
            {"men shirt"}, {"women dress"}, {"kids shoes"},
            {"handbag"}, {"lipstick"}, {"watch"}, {"nike"}
        };
    }

    @Test(dataProvider = "catalogQueries", groups = "regression")
    public void searchAcrossProductTypesReturnsProducts(String query) {
        HomePage home = new HomePage(driver);
        home.open();
        home.search(query);
        Assert.assertTrue(new SearchResultsPage(driver).hasProducts(),
                "Search should return results for: " + query);
    }

    @Test(groups = "regression")
    public void replacingSearchQueryShowsNewResults() {
        HomePage home = new HomePage(driver);
        home.open();
        home.search("men shirt");
        SearchResultsPage results = new SearchResultsPage(driver);
        Assert.assertTrue(results.hasProducts(), "Initial query should return products");

        home.search("women dress");
        Assert.assertTrue(results.hasProducts(), "Replacement query should return products");
    }

    @Test(groups = "regression")
    public void partialSearchShowsProductResultsAndCardDetails() {
        HomePage home = new HomePage(driver);
        home.open();
        home.search("shirt");
        SearchResultsPage results = new SearchResultsPage(driver);

        Assert.assertTrue(results.hasProducts(), "A partial product query should return results");
        Assert.assertTrue(results.hasVisibleProductCardDetails(),
                "Product cards should show brand, product name, and price");
    }

    @Test(groups = "regression")
    public void unmatchedSearchShowsEmptyStateOrRecommendations() {
        String query = "qa-no-myntra-product-847219";
        HomePage home = new HomePage(driver);
        home.open();
        home.search(query);
        SearchResultsPage results = new SearchResultsPage(driver);
        results.waitForSearchState();

        Assert.assertTrue(results.searchTermIsVisible(query), "Results page should retain the submitted search term");
        if (results.productCount() == 0) {
            Assert.assertTrue(results.hasNoResultsMessage(), "An empty search should show an empty-results message");
        } else {
            Assert.assertTrue(results.hasVisibleProductCardDetails(),
                    "When Myntra shows fallback recommendations, product cards should remain usable");
        }
    }

    @Test(groups = "regression")
    public void searchResultsRemainAvailableAfterRefresh() {
        HomePage home = new HomePage(driver);
        home.open();
        home.search("men shirt");
        SearchResultsPage results = new SearchResultsPage(driver);
        Assert.assertTrue(results.hasProducts(), "Search should return products before refresh");

        driver.navigate().refresh();
        Assert.assertTrue(new SearchResultsPage(driver).hasProducts(),
                "Refreshing the results page should preserve the search results");
    }
}
