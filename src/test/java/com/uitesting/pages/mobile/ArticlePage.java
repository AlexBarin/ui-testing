package com.uitesting.pages.mobile;

import com.uitesting.utils.MobileLocators;
import com.uitesting.utils.Waits;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import java.time.Duration;
import java.util.Map;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.support.ui.WebDriverWait;

import static org.openqa.selenium.support.ui.ExpectedConditions.*;

/**
 * Article screen.
 */
public class ArticlePage extends BaseMobilePage {

    private final By title = MobileLocators.resId("view_page_title_text");

    public ArticlePage(AndroidDriver driver) {
        super(driver);
    }

    private final By titleViewPage = AppiumBy.androidUIAutomator(
        "new UiSelector().resourceIdMatches(\".*:id/view_page_title_text\")");
    private final By titleHeader = AppiumBy.androidUIAutomator(
        "new UiSelector().resourceIdMatches(\".*:id/page_header_title\")");
    private final By toolbarTitle = AppiumBy.androidUIAutomator(
        "new UiSelector().resourceIdMatches(\".*:id/toolbar_title\")");

    // Часто стабильный контейнер страницы/контента в разных ветках
    private final By pageContainer = AppiumBy.androidUIAutomator(
        "new UiSelector().resourceIdMatches(\".*:id/page_contents_container\")");
    private final By pageWebView = AppiumBy.androidUIAutomator(
        "new UiSelector().resourceIdMatches(\".*:id/page_web_view\")");
    private final By pageToolbar = AppiumBy.androidUIAutomator(
        "new UiSelector().resourceIdMatches(\".*:id/page_toolbar\")");

    // иногда заголовок лежит в другом id
    private final By titleHeader2 = AppiumBy.androidUIAutomator(
        "new UiSelector().resourceIdMatches(\".*:id/page_title\")");

    private final By titleToolbar = AppiumBy.androidUIAutomator(
        "new UiSelector().resourceIdMatches(\".*:id/toolbar_title\")");

    // На крайний случай — заголовок как первый TextView в верхней части статьи
    private final By anyTextView = AppiumBy.className("android.widget.TextView");


    private final By pageContents = AppiumBy.androidUIAutomator(
        "new UiSelector().resourceIdMatches(\".*:id/page_contents\")");

    public ArticlePage waitUntilLoaded() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));

        wait.until(d -> {
            try {
                return !driver.findElements(titleViewPage).isEmpty()
                    || !driver.findElements(titleHeader).isEmpty()
                    || !driver.findElements(toolbarTitle).isEmpty()
                    || !driver.findElements(pageContainer).isEmpty()
                    || !driver.findElements(pageWebView).isEmpty()
                    || !driver.findElements(pageToolbar).isEmpty();
            } catch (Exception e) {
                return false;
            }
        });

        return this;
    }
    public void scrollToSeeAlso() {
        // Ограничиваем число свайпов, чтобы не получать долгие зависания на UiScrollable
        String ui = "new UiScrollable(new UiSelector().scrollable(true))"
            + ".setAsVerticalList()"
            + ".setMaxSearchSwipes(6)"
            + ".scrollTextIntoView(\"See also\")";
        driver.findElement(AppiumBy.androidUIAutomator(ui));
    }
    /** Backward-compatible name used in tests. */
    public String titleText() {
        // 1) Точные локаторы (приоритет)
        String t = firstNonBlankText(titleViewPage);
        if (t != null) return t;

        t = firstNonBlankText(titleHeader);
        if (t != null) return t;

        t = firstNonBlankText(titleHeader2);
        if (t != null) return t;

        // 2) Fallback: ищем среди TextView "похожий на заголовок"
        // Исключаем мусорные тексты (Save/Share и т.п.), берём самый "длинный" подходящий
        String best = null;

        for (var el : driver.findElements(AppiumBy.className("android.widget.TextView"))) {
            String s = el.getText();
            if (s == null) continue;

            s = s.trim();
            if (s.isBlank()) continue;

            // фильтр очевидных кнопок/меню
            String low = s.toLowerCase();
            if (low.equals("save") || low.equals("share") || low.equals("read") ||
                low.equals("edit") || low.equals("more") || low.equals("search") ||
                low.equals("done") || low.equals("skip")) {
                continue;
            }
            if (low.equals("search wikipedia") || low.equals("search")) continue;
            if (low.equals("find in article")) continue;

            // заголовки обычно не 1-2 символа
            if (s.length() < 4) continue;

            // выбираем самый "содержательный" вариант
            if (best == null || s.length() > best.length()) {
                best = s;
            }
        }

        if (best != null) return best;
        String webTitle = titleFromWebView();
        if (webTitle != null && !webTitle.isBlank()) return webTitle;
        throw new NoSuchElementException("Не удалось определить заголовок статьи");
    }
    private String titleFromWebView() {
        String nativeCtx = driver.getContext();
        try {
            for (String ctx : driver.getContextHandles()) {
                if (ctx != null && ctx.toLowerCase().contains("webview")) {
                    driver.context(ctx);
                    return driver.findElement(By.cssSelector("h1")).getText().trim();
                }
            }
            return null;
        } finally {
            driver.context(nativeCtx);
        }
    }
    private String firstNonBlankText(By locator) {
        var els = driver.findElements(locator);
        if (els.isEmpty()) return null;

        String s = els.get(0).getText();
        if (s == null) return null;

        s = s.trim();
        return s.isBlank() ? null : s;
    }

    public boolean scrollToSectionContaining(String textContains) {
        String escapedContains = textContains.replace("\"", "\\\"");
        try {
            String ui = "new UiScrollable(new UiSelector().scrollable(true))"
                + ".setAsVerticalList()"
                + ".setMaxSearchSwipes(6)"
                + ".scrollIntoView(new UiSelector().textContains(\"" + escapedContains + "\"))";
            driver.findElement(AppiumBy.androidUIAutomator(ui));
            return true;
        } catch (Exception ignored) {
        }

        for (int i = 0; i < 10; i++) {
            if (isTextVisible(textContains)) {
                return true;
            }
            Boolean canScrollMore = scrollDownOnce(0.75);
            if (canScrollMore == null || !canScrollMore) {
                break;
            }
        }

        return isTextVisible(textContains);
    }

    private Boolean scrollDownOnce(double percent) {
        var size = driver.manage().window().getSize();

        int left = (int) (size.width * 0.05);
        int top = (int) (size.height * 0.20);
        int width = (int) (size.width * 0.90);
        int height = (int) (size.height * 0.70);

        Map<String, Object> args = new java.util.HashMap<>();
        args.put("left", left);
        args.put("top", top);
        args.put("width", width);
        args.put("height", height);
        args.put("direction", "down");
        args.put("percent", percent);

        Object res = ((org.openqa.selenium.JavascriptExecutor) driver)
            .executeScript("mobile: scrollGesture", args);
        return (res instanceof Boolean) ? (Boolean) res : null;
    }
    private boolean isTextVisible(String textContains) {
        String escaped = textContains.replace("\"", "\\\"");
        By by = AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.widget.TextView\").textContains(\"" + escaped + "\")");
        return !driver.findElements(by).isEmpty();
    }

    private void swipeUp() {
        Map<String, Object> args = new java.util.HashMap<>();
        args.put("left", 100);
        args.put("top", 400);
        args.put("width", 800);
        args.put("height", 1600);
        args.put("direction", "up");
        args.put("percent", 0.75);
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("mobile: swipeGesture", args);
    }
}
