package com.uitesting.utils;

import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

public final class Waits {

    private Waits() {
    }

    public static WebDriverWait longWait(WebDriver driver) {
        return new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public static WebDriverWait waitForUi(WebDriver driver) {
        return new WebDriverWait(driver, Duration.ofSeconds(15));
    }
}
