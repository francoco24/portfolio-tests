package com.francogallardo.tests;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotEquals;
import static org.testng.Assert.assertTrue;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.francogallardo.pages.PortfolioPage;

/** What a recruiter does on the page: read it, change language, navigate, get in touch. */
public class VisitorTest extends BaseTest {

    @Test
    public void visitorCanSwitchLanguageAndComeBack() {
        PortfolioPage page = openOnDesktop("en");
        String english = page.headline();

        page.switchLanguage();
        assertEquals(page.language(), "es");
        assertNotEquals(page.headline(), english, "Headline should be translated");

        page.switchLanguage();
        assertEquals(page.language(), "en");
        assertEquals(page.headline(), english);
    }

    @Test
    public void everyMenuLinkTakesTheVisitorToItsSection() {
        PortfolioPage page = openOnDesktop("en");

        assertFalse(page.menuTargets().isEmpty(), "The menu has no links");
        for (String target : page.menuTargets()) {
            assertTrue(page.hasSection(target), "No section for " + target);
            page.clickMenu(target);
            assertTrue(page.isSectionInView(target), target + " is not in view");
        }
    }

    @Test
    public void emailLinkHasAnAddress() {
        String link = openOnDesktop("en").emailLink();

        assertTrue(link.matches("mailto:[^@\\s]+@[^@\\s]+\\.[a-z]+"), "Unexpected link: " + link);
    }

    @DataProvider
    public Object[][] phones() {
        return new Object[][] {{"en", 360}, {"es", 360}, {"en", 390}, {"es", 390}};
    }

    @Test(dataProvider = "phones")
    public void pageFitsOnAPhone(String language, int width) {
        PortfolioPage page = openOnPhone(language, width);

        assertEquals(page.screenWidth(), width, "Emulated screen width");
        assertTrue(page.contentWidth() <= page.screenWidth(),
                "Content is " + page.contentWidth() + "px wide on a " + width + "px screen");
    }
}
