package com.francogallardo.tests;

import java.nio.file.Paths;
import java.util.Map;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterMethod;

import com.francogallardo.pages.PortfolioPage;

/** Starts a clean browser for each test, so no test depends on another. */
public abstract class BaseTest {

    /** The copy in /site by default. Use -DbaseUrl=https://... for the live site. */
    private static final String BASE_URL =
            System.getProperty("baseUrl", Paths.get("site", "index.html").toUri().toString());

    private WebDriver driver;

    protected PortfolioPage openOnDesktop(String language) {
        ChromeOptions options = options();
        options.addArguments("--window-size=1280,900");
        return start(options, language);
    }

    protected PortfolioPage openOnPhone(String language, int width) {
        ChromeOptions options = options();
        Map<String, Object> metrics = Map.of("width", width, "height", 780, "pixelRatio", 2.0);
        options.setExperimentalOption("mobileEmulation", Map.of("deviceMetrics", metrics));
        return start(options, language);
    }

    private PortfolioPage start(ChromeOptions options, String language) {
        driver = new ChromeDriver(options);
        return new PortfolioPage(driver).open(BASE_URL, language);
    }

    /** Headless by default. Use -Dheadless=false to watch the browser. */
    private static ChromeOptions options() {
        ChromeOptions options = new ChromeOptions();
        if (!"false".equals(System.getProperty("headless"))) {
            options.addArguments("--headless=new");
        }
        return options;
    }

    @AfterMethod(alwaysRun = true)
    public void closeBrowser() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }
}
