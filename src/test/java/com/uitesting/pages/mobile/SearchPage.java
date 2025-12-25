package com.uitesting.pages.mobile;


import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import io.appium.java_client.AppiumBy;

import java.util.List;
import java.util.stream.Collectors;

public class SearchPage extends BaseMobilePage {

    private final By searchInput = AppiumBy.androidUIAutomator(
            "new UiSelector().resourceIdMatches(\".*:id/search_src_text\")");

    private final By clearButton = AppiumBy.androidUIAutomator(
            "new UiSelector().resourceIdMatches(\".*:id/search_close_btn\")");

    private final By resultRow = AppiumBy.androidUIAutomator(
        "new UiSelector().resourceIdMatches(\".*:id/page_list_item_container\")");
    private final By resultTitle = AppiumBy.androidUIAutomator(
        "new UiSelector().resourceIdMatches(\".*:id/page_list_item_title\")");

    private final By resultDescription = AppiumBy.androidUIAutomator(
            "new UiSelector().resourceIdMatches(\".*:id/page_list_item_description\")");



    public SearchPage(AndroidDriver driver) {
        super(driver);
    }

    public SearchPage waitUntilLoaded() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(searchInput));
        return this;
    }

    public SearchPage typeQuery(String query) {
        WebElement input = wait.until(ExpectedConditions.elementToBeClickable(searchInput));
        input.clear();
        input.sendKeys(query);
        return this;
    }

    public SearchPage waitForResults() {
        wait.until(d -> !driver.findElements(resultTitle).isEmpty());
        return this;
    }

    public SearchPage waitForNoResults() {
        wait.until(d -> driver.findElements(resultTitle).isEmpty());
        return this;
    }

    public ArticlePage openResultByTitle(String title) {
        waitForResults();

        String ui = "new UiScrollable(new UiSelector().scrollable(true))"
            + ".scrollIntoView(new UiSelector()"
            + ".resourceIdMatches(\".*:id/page_list_item_title\")"
            + ".textContains(\"" + title + "\"))";

        driver.findElement(AppiumBy.androidUIAutomator(ui)).click();

        return new ArticlePage(driver).waitUntilLoaded();
    }

    public boolean hasAnyResults() {
        return !driver.findElements(resultTitle).isEmpty();
    }

    public List<String> resultTitles() {
        return driver.findElements(resultTitle).stream().map(WebElement::getText).collect(Collectors.toList());
    }

    public List<String> resultDescriptions() {
        return driver.findElements(resultDescription).stream().map(WebElement::getText).collect(Collectors.toList());
    }

    public SearchPage clearQuery() {
        List<WebElement> buttons = driver.findElements(clearButton);
        if (!buttons.isEmpty()) {
            buttons.get(0).click();
        } else {
            driver.findElement(searchInput).clear();
        }
        return this;
    }

    public boolean resultsAreEmpty() {
        return driver.findElements(resultTitle).isEmpty();
    }
}
