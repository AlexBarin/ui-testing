package com.uitesting.utils;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

/**
 * Helper locators that avoid hard-coding the applicationId (package).
 * Wikipedia has multiple variants (org.wikipedia, org.wikipedia.alpha, ...).
 */
public final class MobileLocators {

    private MobileLocators() {
    }

    /**
     * Matches any package with the given id name, e.g. 
     * resourceIdMatches(".*:id/search_src_text").
     */
    public static By idMatches(String idName) {
        return AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\".*:id/" + idName + "\")"
        );
    }

    /**
     * Backward-compatible alias used across page objects.
     */
    public static By resId(String idName) {
        return idMatches(idName);
    }

    /**
     * Matches element by resource id (id part) AND exact text.
     */
    public static By resIdAndText(String idName, String exactText) {
        String safeText = exactText.replace("\"", "\\\"");
        return AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\\\".*:id/" + idName + "\\\").text(\\\"" + safeText + "\\\")"
        );
    }

    /**
     * Convenience for exact text match.
     */
    public static By text(String exactText) {
        return AppiumBy.androidUIAutomator(
                "new UiSelector().text(\"" + exactText.replace("\"", "\\\"") + "\")"
        );
    }

    /**
     * Convenience for partial text match.
     */
    public static By textContains(String text) {
        return AppiumBy.androidUIAutomator(
                "new UiSelector().textContains(\"" + text.replace("\"", "\\\"") + "\")"
        );
    }
}
