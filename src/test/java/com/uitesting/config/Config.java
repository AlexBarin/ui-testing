package com.uitesting.config;

public final class Config {

    private Config() {
    }

    public static String browser() {
        return get("browser", "chrome");
    }

    public static String webBaseUrl() {
        return get("webBaseUrl", "https://en.wikipedia.org");
    }

    public static String appiumServerUrl() {
        return get("appiumServerUrl", "http://127.0.0.1:4723");
    }

    public static String deviceName() {
        return get("deviceName", "emulator-5554");
    }

    public static String platformVersion() {
        return get("platformVersion", "");
    }

    public static String udid() {
        return get("udid", "");
    }

    public static String appPackage() {
        return get("appPackage", "org.wikipedia");
    }

    public static String appActivity() {
        return get("appActivity", "org.wikipedia.main.MainActivity");
    }

    public static boolean noReset() {
        return Boolean.parseBoolean(get("noReset", "true"));
    }

    private static String get(String key, String defaultValue) {
        String value = System.getProperty(key);
        if (value == null) {
            return defaultValue;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? defaultValue : trimmed;
    }
}
