package com.uitesting.tests.mobile;

import com.uitesting.pages.mobile.ArticlePage;
import com.uitesting.pages.mobile.ExploreFeedPage;
import com.uitesting.pages.mobile.SearchPage;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Locale;

public class WikipediaMobileTests extends BaseMobileTest {

    @Test(groups = "mobile")
    public void search_shouldReturnResults() {
        SearchPage search = new ExploreFeedPage(driver).waitUntilLoaded()
                .openSearch()
                .typeQuery("Selenium")
                .waitForResults();

        boolean match = search.resultTitles().stream()
                .anyMatch(t -> t.toLowerCase(Locale.ROOT).contains("selenium"))
                || search.resultDescriptions().stream()
                .anyMatch(d -> d.toLowerCase(Locale.ROOT).contains("selenium"));

        Assert.assertTrue(match, "No results related to the query were found");
    }

    @Test(groups = "mobile", enabled = false)
    public void openArticle_shouldShowExpectedTitle() {
        ArticlePage article = new ExploreFeedPage(driver).waitUntilLoaded()
                .openSearch()
                .typeQuery("Software testing")
                .waitForResults()
                .openResultByTitle("Software testing");

        Assert.assertEquals(article.titleText(), "Software testing");
    }

    @Test(groups = "mobile")
    public void clearQuery_shouldRemoveResults() {
        SearchPage search = new ExploreFeedPage(driver).waitUntilLoaded()
                .openSearch()
                .typeQuery("Selenium")
                .waitForResults();

        search.clearQuery().waitForNoResults();
        Assert.assertTrue(search.resultsAreEmpty(), "Results are still visible after clearing the query");
    }

    @Test(groups = "mobile")
    public void article_shouldScrollToSeeAlsoSection() {
        ArticlePage article = new ExploreFeedPage(driver).waitUntilLoaded()
                .openSearch()
                .typeQuery("Software testing")
                .waitForResults()
                .openResultByTitle("Software testing");

        Assert.assertTrue(
            article.scrollToSectionContaining("See also")
                || article.scrollToSectionContaining("See also:")
                || article.scrollToSectionContaining("См. также"),
            "See also section was not found"
        );
    }
}
