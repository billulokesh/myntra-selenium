package example.tests;

import java.util.List;

import example.pages.HomePage;
import example.pages.SearchResultsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class FilterAndSortTest extends BaseUiTest {
    @Test(groups = "regression")
    public void applyBrandFilterToSearchResults() {
        HomePage home = new HomePage(driver);
        home.open();
        home.search("men shirt");
        SearchResultsPage results = new SearchResultsPage(driver);
        Assert.assertTrue(results.hasProducts(), "Search should return men's shirts before filtering");

        String brand = results.selectFirstFilterOption("Brand");
        Assert.assertTrue(results.isFilterSelected(brand), "Selected brand filter should be checked: " + brand);
        Assert.assertTrue(results.productCount() > 0, "Brand filter should leave matching products");
        results.clearFilter(brand);
        Assert.assertFalse(results.isFilterSelected(brand), "Cleared brand filter should be unchecked: " + brand);
    }

    @Test(groups = "regression")
    public void applyMultipleFiltersAndRemoveThemIndividually() {
        HomePage home = new HomePage(driver);
        home.open();
        home.search("men shirt");
        SearchResultsPage results = new SearchResultsPage(driver);
        Assert.assertTrue(results.hasProducts(), "Search should return products before filtering");

        String brand = results.selectFirstFilterOption("Brand");
        String color = results.selectFirstFilterOption("Color");
        Assert.assertTrue(results.isFilterSelected(brand), "Brand filter should be selected");
        Assert.assertTrue(results.isFilterSelected(color), "Color filter should be selected");

        results.clearFilter(brand);
        Assert.assertFalse(results.isFilterSelected(brand), "Brand filter should be removable individually");
        Assert.assertTrue(results.isFilterSelected(color), "Removing brand should preserve the color filter");
        results.clearFilter(color);
        Assert.assertFalse(results.isFilterSelected(color), "Color filter should be removable individually");
    }

    @Test(groups = "regression")
    public void sortProductsByPriceLowToHigh() {
        HomePage home = new HomePage(driver);
        home.open();
        home.search("men shirt");
        SearchResultsPage results = new SearchResultsPage(driver);
        Assert.assertTrue(results.hasProducts(), "Search should return products before sorting");
        results.sortPriceLowToHigh();

        List<Long> prices = results.visibleProductPrices();
        Assert.assertFalse(prices.isEmpty(), "Prices should be available after sorting");
        for (int index = 1; index < prices.size(); index++) {
            Assert.assertTrue(prices.get(index) >= prices.get(index - 1),
                    "Prices are not ascending: " + prices);
        }
    }

    @Test(groups = "regression")
    public void sortProductsByPriceHighToLow() {
        HomePage home = new HomePage(driver);
        home.open();
        home.search("men shirt");
        SearchResultsPage results = new SearchResultsPage(driver);
        Assert.assertTrue(results.hasProducts(), "Search should return products before sorting");
        results.sortPriceHighToLow();

        List<Long> prices = results.visibleProductPrices();
        Assert.assertFalse(prices.isEmpty(), "Prices should be available after sorting");
        for (int index = 1; index < prices.size(); index++) {
            Assert.assertTrue(prices.get(index) <= prices.get(index - 1),
                    "Prices are not descending: " + prices);
        }
    }
}
