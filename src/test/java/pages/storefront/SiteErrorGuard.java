package pages.storefront;

import org.openqa.selenium.WebDriver;

/**
 * The public demo server sometimes crashes and shows a PHP "Whoops" error page instead of the real
 * page. That is a fault of the website, not of the tests, so the page is reloaded a couple of times
 * and, if it is still broken, the test fails with a message that says so clearly.
 */
final class SiteErrorGuard {
    private static final int RELOADS = 2;

    private SiteErrorGuard() {
    }

    static void ensureHealthy(WebDriver driver) {
        for (int attempt = 0; attempt <= RELOADS; attempt++) {
            if (!isErrorPage(driver)) {
                return;
            }
            if (attempt == RELOADS) {
                throw new IllegalStateException("The website itself returned a server error page (PHP 'Whoops') at "
                        + driver.getCurrentUrl() + " - this is a problem on phptravels.net, not in the test. "
                        + "Title: " + driver.getTitle());
            }
            sleep(3000);
            driver.navigate().refresh();
        }
    }

    private static boolean isErrorPage(WebDriver driver) {
        String title = driver.getTitle() == null ? "" : driver.getTitle();
        if (title.contains("Whoops")) {
            return true;
        }
        String source = driver.getPageSource() == null ? "" : driver.getPageSource();
        return source.contains("Whoops\\Exception") || source.contains("Whoops \\ Exception");
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        }
    }
}
