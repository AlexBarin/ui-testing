package com.uitesting.pages.web;

import com.uitesting.utils.Waits;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

public abstract class BaseWebPage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BaseWebPage(WebDriver driver) {
        this.driver = driver;
        this.wait = Waits.waitForUi(driver);
    }
}
