package com.uitesting.pages.mobile;

import com.uitesting.utils.MobileLocators;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import java.time.Duration;
import java.util.List;

import static org.openqa.selenium.support.ui.ExpectedConditions.*;

public class OnboardingPage extends BaseMobilePage {

    private final By gotIt = MobileLocators.resId("onboarding_button_get_started");
    private final By skip = MobileLocators.resId("onboarding_skip_button");
    private final By continueBtn = MobileLocators.resId("button_continue");
    private final By next = MobileLocators.resId("button_next");
    private final By done = MobileLocators.resId("button_done");
    private final By closeDialog = MobileLocators.resId("close_button");

    public OnboardingPage(AndroidDriver driver) {
        super(driver);
    }


    public void dismissIfPresent() {
        for (int i = 0; i < 6; i++) {
            if (clickFirstIfPresent(List.of(skip, gotIt, continueBtn, next, done, closeDialog))) {
                sleep(400);
                continue;
            }
            break;
        }
    }

    private boolean clickFirstIfPresent(List<By> locators) {
        for (By locator : locators) {
            if (!driver.findElements(locator).isEmpty()) {
                try {
                    wait.until(elementToBeClickable(locator)).click();
                    return true;
                } catch (Exception ignored) {

                }
            }
        }
        return false;
    }

    private static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    public void skipIfPresent() {
        try {
            By skip = AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\".*:id/fragment_onboarding_skip_button\")");
            By done = AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\".*:id/fragment_onboarding_done_button\")");
            By next = AppiumBy.androidUIAutomator(
                "new UiSelector().resourceIdMatches(\".*:id/fragment_onboarding_forward_button\")");

            if (isPresent(skip)) {
                driver.findElement(skip).click();
                return;
            }

            if (isPresent(done)) {
                driver.findElement(done).click();
                return;
            }

            for (int i = 0; i < 5; i++) {
                if (isPresent(done)) {
                    driver.findElement(done).click();
                    return;
                }
                if (isPresent(skip)) {
                    driver.findElement(skip).click();
                    return;
                }
                if (isPresent(next)) {
                    driver.findElement(next).click();
                } else {

                    return;
                }
            }

            if (isPresent(done)) driver.findElement(done).click();
            else if (isPresent(skip)) driver.findElement(skip).click();

        } catch (RuntimeException ignored) {
        }
    }

    private boolean isPresent(By locator) {
        try {
            return !driver.findElements(locator).isEmpty();
        } catch (RuntimeException e) {
            return false;
        }
    }
}
