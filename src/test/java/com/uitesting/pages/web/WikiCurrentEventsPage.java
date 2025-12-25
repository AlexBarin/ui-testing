package com.uitesting.pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class WikiCurrentEventsPage extends BaseWebPage {

    private final By heading = By.id("firstHeading");

    public WikiCurrentEventsPage(WebDriver driver) {
        super(driver);
    }

    public WikiCurrentEventsPage waitUntilLoaded() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(heading));
        return this;
    }

    public String headingText() {
        return driver.findElement(heading).getText().trim();
    }
}
