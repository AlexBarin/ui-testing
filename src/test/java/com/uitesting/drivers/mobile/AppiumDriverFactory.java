package com.uitesting.drivers.mobile;

import com.uitesting.config.Config;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public final class AppiumDriverFactory {

    private AppiumDriverFactory() {
    }

    public static AndroidDriver create() {
        UiAutomator2Options options = new UiAutomator2Options();
        options.setPlatformName("Android");
        options.setAutomationName("UiAutomator2");
        options.setDeviceName(Config.deviceName());
        String platformVersion = Config.platformVersion();
        if (!platformVersion.isBlank()) {
            options.setPlatformVersion(platformVersion);
        }
        String udid = Config.udid();
        if (!udid.isBlank()) {
            options.setUdid(udid);
        }
        options.setAppPackage(Config.appPackage());
        options.setAppActivity(Config.appActivity());
        options.setNoReset(Config.noReset());
        options.setNewCommandTimeout(Duration.ofSeconds(180));
        options.setAutoGrantPermissions(true);

        RuntimeException lastError = null;
        for (URL url : candidateServerUrls(Config.appiumServerUrl())) {
            try {
                AndroidDriver driver = new AndroidDriver(url, options);
                driver.manage().timeouts().implicitlyWait(Duration.ZERO);
                return driver;
            } catch (RuntimeException e) {
                lastError = e;
            }
        }
        throw lastError == null
                ? new IllegalStateException("Could not create AndroidDriver")
                : lastError;
    }

    private static List<URL> candidateServerUrls(String raw) {
        String base = raw.trim();
        if (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        try {
            List<URL> urls = new ArrayList<>();
            urls.add(new URL(base));
            if (!base.endsWith("/wd/hub")) {
                urls.add(new URL(base + "/wd/hub"));
            }
            return urls;
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Bad appiumServerUrl: " + raw, e);
        }
    }
}
