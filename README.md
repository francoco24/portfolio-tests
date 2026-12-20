# Portfolio tests

UI tests for my portfolio page, written in Java with Selenium, TestNG and page objects.

The page runs six checks on itself and has buttons that inject bugs. That raises a fair question: who tests the checks? This suite does. It injects each bug and confirms that the right check fails, that no other check fails, and that the page recovers when the bug is removed.

## What is covered

| Area | Tests |
| --- | --- |
| Self checks | All pass in English and Spanish when there is no bug |
| Bug detection | Low contrast, missing translation and broken link are each caught by one check |
| Recovery | Removing a bug brings every check back to green |
| Visitor | Language switch, menu navigation, email link |
| Phones | No sideways scrolling at 360 and 390 px, in both languages |

## Run it

You need Java 17 or later, Maven and Google Chrome. Selenium downloads the matching driver.

```
mvn test
```

| Option | What it does |
| --- | --- |
| `-Dheadless=false` | Shows the browser while the tests run |
| `-DbaseUrl=https://...` | Tests the live site instead of the copy in `site/` |
| `-Dtest=SelfCheckTest` | Runs one class |

The tests also run on every push with GitHub Actions.

## Decisions

- **One browser per test.** Slower, but no test can break another one.
- **Locators live in one class.** If the page changes, only `PortfolioPage` changes.
- **No fixed sleeps.** Waits end as soon as the condition is met.
- **Not covered yet:** other browsers, and tests with a screen reader.

Franco Gallardo, [linkedin.com/in/francodamiangallardo](https://www.linkedin.com/in/francodamiangallardo/)
