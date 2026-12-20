package com.francogallardo.tests;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.util.List;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.francogallardo.pages.PortfolioPage;
import com.francogallardo.pages.PortfolioPage.Bug;

/** The page tests itself. These tests make sure its own checks can be trusted. */
public class SelfCheckTest extends BaseTest {

    @DataProvider
    public Object[][] languages() {
        return new Object[][] {{"en"}, {"es"}};
    }

    @Test(dataProvider = "languages")
    public void allChecksPassWhenThereIsNoBug(String language) {
        PortfolioPage page = openOnDesktop(language);

        assertEquals(page.checkCount(), 6, "Number of checks");
        assertEquals(page.failedChecks(), List.of(), "Failed checks");
    }

    @DataProvider
    public Object[][] bugs() {
        return new Object[][] {
            {Bug.LOW_CONTRAST, "Text has enough contrast to read"},
            {Bug.MISSING_TRANSLATION, "Every text exists in both languages"},
            {Bug.BROKEN_LINK, "Links inside the page lead somewhere"},
        };
    }

    @Test(dataProvider = "bugs")
    public void eachBugIsCaughtByItsOwnCheckOnly(Bug bug, String expectedCheck) {
        PortfolioPage page = openOnDesktop("en");

        page.toggle(bug);

        List<String> failed = page.failedChecks();
        assertEquals(failed.size(), 1, "Only one check should fail, but got " + failed);
        assertTrue(failed.get(0).startsWith(expectedCheck), "Wrong check failed: " + failed);
    }

    @Test(dataProvider = "bugs")
    public void removingTheBugFixesThePage(Bug bug, String expectedCheck) {
        PortfolioPage page = openOnDesktop("en");

        page.toggle(bug);
        page.toggle(bug);

        assertEquals(page.failedChecks(), List.of(), "Failed checks after removing the bug");
    }
}
