package example.tests;

import example.pages.HomePage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class MyntraSanityTest extends BaseUiTest {
    @Test(groups = "sanity")
    public void homePageOpensAndSearchIsAvailable() {
        HomePage home = new HomePage(driver);
        home.open();
        Assert.assertTrue(home.isSearchAvailable(), "Myntra search box should be visible");
    }
}
