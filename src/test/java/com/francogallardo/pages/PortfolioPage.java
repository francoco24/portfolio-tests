package com.francogallardo.pages;

import java.time.Duration;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.FluentWait;

/** Everything the tests need to know about the portfolio page lives here. */
public class PortfolioPage {

    /** The bugs a visitor can inject with the three yellow buttons. */
    public enum Bug {
        LOW_CONTRAST("b-contrast"),
        MISSING_TRANSLATION("b-text"),
        BROKEN_LINK("b-link");

        private final String buttonId;

        Bug(String buttonId) {
            this.buttonId = buttonId;
        }
    }

    private static final By HEADLINE = By.tagName("h1");
    private static final By LANGUAGE_BUTTON = By.id("lang");
    private static final By CHECKS = By.cssSelector("#tests li");
    private static final By FAILED_CHECKS = By.cssSelector("#tests li.f");
    private static final By MENU_LINKS = By.cssSelector("nav a");
    private static final By EMAIL = By.cssSelector("a[href^='mailto:']");

    private final WebDriver driver;

    public PortfolioPage(WebDriver driver) {
        this.driver = driver;
    }

    /** Opens the page in a language: "en" or "es". */
    public PortfolioPage open(String baseUrl, String language) {
        driver.get(baseUrl + "#" + language);
        waitUntil(d -> !d.findElements(CHECKS).isEmpty());
        return this;
    }

    public String language() {
        return driver.findElement(By.tagName("html")).getAttribute("lang");
    }

    public String headline() {
        return driver.findElement(HEADLINE).getText();
    }

    public void switchLanguage() {
        String before = language();
        driver.findElement(LANGUAGE_BUTTON).click();
        waitUntil(d -> !language().equals(before));
    }

    public int checkCount() {
        return driver.findElements(CHECKS).size();
    }

    public List<String> failedChecks() {
        return texts(FAILED_CHECKS);
    }

    /** Clicking the same bug a second time removes it. */
    public void toggle(Bug bug) {
        driver.findElement(By.id(bug.buttonId)).click();
    }

    public List<String> menuTargets() {
        return driver.findElements(MENU_LINKS).stream()
                .map(link -> (String) script("return arguments[0].getAttribute('href')", link))
                .collect(Collectors.toList());
    }

    public boolean hasSection(String anchor) {
        return !driver.findElements(By.id(anchor.replace("#", ""))).isEmpty();
    }

    public void clickMenu(String anchor) {
        driver.findElement(By.cssSelector("nav a[href='" + anchor + "']")).click();
    }

    /** True once the top of the section is inside the visible part of the page. */
    public boolean isSectionInView(String anchor) {
        WebElement section = driver.findElement(By.id(anchor.replace("#", "")));
        return waitUntil(d -> (Boolean) script(
                "const top = arguments[0].getBoundingClientRect().top;"
                        + "return top >= -1 && top < window.innerHeight;", section));
    }

    public String emailLink() {
        return driver.findElement(EMAIL).getAttribute("href");
    }

    public long contentWidth() {
        return (Long) script("return document.documentElement.scrollWidth");
    }

    public long screenWidth() {
        return (Long) script("return document.documentElement.clientWidth");
    }

    private List<String> texts(By locator) {
        return driver.findElements(locator).stream().map(WebElement::getText).collect(Collectors.toList());
    }

    private Object script(String code, Object... args) {
        return ((JavascriptExecutor) driver).executeScript(code, args);
    }

    private <T> T waitUntil(Function<WebDriver, T> condition) {
        return new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(10))
                .pollingEvery(Duration.ofMillis(100))
                .until(condition);
    }
}
