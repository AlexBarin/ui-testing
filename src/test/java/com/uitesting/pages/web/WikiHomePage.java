package com.uitesting.pages.web;

import com.uitesting.config.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class WikiHomePage extends BaseWebPage {

    private final By searchInput = By.name("search");
    private final By featuredArticleHeader = By.xpath(
            "//h2[contains(normalize-space(.),\"From today's featured article\")]" +
            "|//span[contains(@class,'mw-headline') and contains(normalize-space(.),\"From today's featured article\")]"
    );

    public WikiHomePage(WebDriver driver) {
        super(driver);
    }

    public WikiHomePage open() {
        driver.get(Config.webBaseUrl() + "/wiki/Main_Page");
        wait.until(ExpectedConditions.presenceOfElementLocated(searchInput));
        return this;
    }

    public boolean isSearchInputVisible() {
        return driver.findElement(searchInput).isDisplayed();
    }

    public boolean isFeaturedArticleBlockVisible() {
        return !driver.findElements(featuredArticleHeader).isEmpty();
    }

    public WikiArticlePage openRandomArticle() {
        By randomLink = By.cssSelector("a[href='/wiki/Special:Random'], a[href*='Special:Random']");
        try {
            wait.until(ExpectedConditions.elementToBeClickable(randomLink)).click();
        } catch (TimeoutException e) {
            driver.navigate().to(Config.webBaseUrl() + "/wiki/Special:Random");
        }
        return new WikiArticlePage(driver).waitUntilLoaded();
    }

    public WikiCurrentEventsPage openCurrentEvents() {
        By currentEventsLink = By.cssSelector("a[href='/wiki/Portal:Current_events'], a[href*='Portal:Current_events']");
        try {
            wait.until(ExpectedConditions.elementToBeClickable(currentEventsLink)).click();
        } catch (TimeoutException e) {
            driver.navigate().to(Config.webBaseUrl() + "/wiki/Portal:Current_events");
        }
        return new WikiCurrentEventsPage(driver).waitUntilLoaded();
    }

    public WikiArticlePage searchAndOpen(String query) {
        WebElement input = wait.until(ExpectedConditions.elementToBeClickable(searchInput));
        input.clear();
        input.sendKeys(query);
        input.sendKeys(Keys.ENTER);
        return new WikiArticlePage(driver).waitUntilLoaded();
    }
}
