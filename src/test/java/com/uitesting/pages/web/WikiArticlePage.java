package com.uitesting.pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class WikiArticlePage extends BaseWebPage {

    private final By heading = By.id("firstHeading");

    public WikiArticlePage(WebDriver driver) {
        super(driver);
    }

    public WikiArticlePage waitUntilLoaded() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(heading));
        return this;
    }

    public String headingText() {
        return driver.findElement(heading).getText().trim();
    }
}
