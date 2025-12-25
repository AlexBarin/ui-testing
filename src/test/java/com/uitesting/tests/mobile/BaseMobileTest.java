package com.uitesting.tests.mobile;

import com.uitesting.config.Config;
import com.uitesting.drivers.mobile.AppiumDriverFactory;
import com.uitesting.pages.mobile.ExploreFeedPage;
import com.uitesting.pages.mobile.OnboardingPage;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.JavascriptExecutor;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.util.HashMap;
import java.util.Map;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;


import java.util.HashMap;
import java.util.Map;

public abstract class BaseMobileTest {

    protected AndroidDriver driver;

    @BeforeClass(alwaysRun = true)
    public void setUp() {
        driver = AppiumDriverFactory.create();

        // В java-client 10 нет driver.startActivity(). Делаем через Appium extension.
        forceMainActivity();

        new OnboardingPage(driver).skipIfPresent();
        new ExploreFeedPage(driver).waitUntilLoaded();
    }

    private void forceMainActivity() {
        String pkg = Config.appPackage();
        String act = Config.appActivity();

        // 1) Пытаемся “перепрыгнуть” на MainActivity через Appium extension
        try {
            Map<String, Object> args = new HashMap<>();
            args.put("appPackage", pkg);
            args.put("appActivity", act);
            args.put("appWaitPackage", pkg);
            args.put("appWaitActivity", act);
            ((JavascriptExecutor) driver).executeScript("mobile: startActivity", args);
            return;
        } catch (RuntimeException ignored) {
            // fallback ниже
        }

        // 2) Fallback: перезапуск приложения
        try { driver.terminateApp(pkg); } catch (RuntimeException ignored) {}
        try { driver.activateApp(pkg); } catch (RuntimeException ignored) {}
    }

    @BeforeMethod(alwaysRun = true)
    public void ensureMainScreen() {
        forceMainActivity();

        // безопасно: если онбординга нет — ничего не делает
        new OnboardingPage(driver).skipIfPresent();

        // теперь ожидание главной страницы имеет смысл
        new ExploreFeedPage(driver).waitUntilLoaded();
    }
    @AfterMethod(alwaysRun = true)
    public void dumpArtifactsOnFailure(ITestResult result) {
        if (result.isSuccess() || driver == null) return;

        String ts = LocalDateTime.now().toString().replace(":", "-");
        String name = result.getMethod().getMethodName() + "_" + ts;
        Path outDir = Path.of("target", "mobile-artifacts");
        try { Files.createDirectories(outDir); } catch (IOException ignored) {}

        try {
            String activity = driver.currentActivity();
            String pkg = driver.getCurrentPackage();
            Files.writeString(outDir.resolve(name + "_activity.txt"),
                "package=" + pkg + "\nactivity=" + activity + "\n",
                StandardCharsets.UTF_8);
        } catch (Exception ignored) {}

        try {
            String source = driver.getPageSource();
            Files.writeString(outDir.resolve(name + "_source.xml"), source, StandardCharsets.UTF_8);
        } catch (Exception ignored) {}

        try {
            File png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Files.copy(png.toPath(), outDir.resolve(name + ".png"));
        } catch (Exception ignored) {}
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
