package com.uitesting.tests.web;

import com.uitesting.pages.web.WikiArticlePage;
import com.uitesting.pages.web.WikiCurrentEventsPage;
import com.uitesting.pages.web.WikiHomePage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class WikipediaWebTests extends BaseWebTest {

    @Test(groups = "web")
    public void mainPage_shouldShowSearchInput() {
        WikiHomePage home = new WikiHomePage(driver).open();
        Assert.assertTrue(driver.getTitle().contains("Wikipedia"), "Unexpected page title");
        Assert.assertTrue(home.isSearchInputVisible(), "Search input is not visible");
    }

    @Test(groups = "web")
    public void featuredArticleBlock_shouldBeVisibleOnMainPage() {
        WikiHomePage home = new WikiHomePage(driver).open();
        Assert.assertTrue(home.isFeaturedArticleBlockVisible(), "Featured article block was not found");
    }

    @Test(groups = "web", enabled = false)
    public void search_shouldOpenExpectedArticle() {
        WikiArticlePage article = new WikiHomePage(driver).open().searchAndOpen("Selenium (software)");
        Assert.assertEquals(article.headingText(), "Selenium (software)");
    }

    @Test(groups = "web")
    public void randomArticle_shouldOpenSomeArticle() {
        WikiArticlePage article = new WikiHomePage(driver).open().openRandomArticle();
        Assert.assertFalse(article.headingText().isBlank(), "Article heading is blank");
    }

    @Test(groups = "web")
    public void currentEventsMenu_shouldOpenCurrentEvents() {
        WikiCurrentEventsPage page = new WikiHomePage(driver).open().openCurrentEvents();
        String heading = page.headingText().toLowerCase();
        Assert.assertTrue(heading.contains("current events"), "Current events page not opened");
    }
}
