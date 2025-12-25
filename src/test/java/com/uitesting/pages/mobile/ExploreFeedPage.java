package com.uitesting.pages.mobile;

import com.uitesting.utils.MobileLocators;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;

import java.time.Duration;
import java.util.ArrayList;
import org.openqa.selenium.By;

import java.util.List;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Explore feed / home screen.
 */
public class ExploreFeedPage extends BaseMobilePage {

    // The "search bar" on the Explore feed has been renamed over time.
    // Prefer resource-ids; fall back to content-desc (a11y).
    private final List<By> searchBarCandidates = List.of(
            MobileLocators.resId("search_container"),
            MobileLocators.resId("search_bar"),
            MobileLocators.resId("search_card"),
            AppiumBy.accessibilityId("Search Wikipedia")
    );

    public ExploreFeedPage(AndroidDriver driver) {
        super(driver);
    }



    private final By bottomNavExplore = AppiumBy.androidUIAutomator(
        "new UiSelector().resourceIdMatches(\".*:id/nav_tab_explore\")");

    private final By bottomNav = AppiumBy.androidUIAutomator(
        "new UiSelector().resourceIdMatches(\".*:id/bottom_nav\")");

    private final By searchContainer = AppiumBy.androidUIAutomator(
        "new UiSelector().resourceIdMatches(\".*:id/search_container\")");

    private final By menuSearch1 = AppiumBy.androidUIAutomator(
        "new UiSelector().resourceIdMatches(\".*:id/menu_search\")");

    private final By menuSearch2 = AppiumBy.androidUIAutomator(
        "new UiSelector().resourceIdMatches(\".*:id/menu_page_search\")");
    private final By searchByText = AppiumBy.androidUIAutomator(
        "new UiSelector().textContains(\"Search\")");
    private final By navExplore = AppiumBy.androidUIAutomator(
        "new UiSelector().resourceIdMatches(\".*:id/nav_tab_explore\")");

    public ExploreFeedPage waitUntilLoaded() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        wait.until(d -> {
            try {
                return !driver.findElements(searchContainer).isEmpty()
                    || !driver.findElements(bottomNavExplore).isEmpty()
                    || !driver.findElements(bottomNav).isEmpty();
            } catch (Exception e) {
                return false;
            }
        });

        return this;
    }

    public SearchPage openSearch() {

        clickIfPresent(navExplore);
        List<By> candidates = new ArrayList<>();
        candidates.addAll(searchBarCandidates);
        candidates.add(searchContainer);
        candidates.add(menuSearch1);
        candidates.add(menuSearch2);
        candidates.add(searchByText);

        for (By by : candidates) {
            if (!clickIfPresent(by)) {
                continue;
            }
            try {
                return new SearchPage(driver).waitUntilLoaded();
            } catch (Exception ignored) {

            }
        }
        try {
            return new SearchPage(driver).waitUntilLoaded();
        } catch (Exception ignored) {
        }

        throw new AssertionError("Не смог открыть поиск: ни один из локаторов/фолбэков не открыл Search экран");
    }

    private boolean clickIfPresent(By by) {
        try {
            var els = driver.findElements(by);
            if (els.isEmpty()) {
                return false;
            }
            for (var el : els) {
                if (el.isDisplayed()) {
                    el.click();
                    return true;
                }
            }
            els.get(0).click();
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }
}
