package pages.storefront;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * The phptravels.net demo shows an "Important Notice: Demo Environment" modal on EVERY page load.
 * Dismissal is therefore tracked per page load (a flag on the page's window object, which is reset
 * by any navigation or reload), never per browser session.
 */
final class DemoWarning {
    private static final By WARNING = By.id("demoWarningModal");
    private static final By ACKNOWLEDGE = By.xpath(
            "//*[@id='demoWarningModal']//button[normalize-space()='I Understand']");
    private static final String HANDLED_FLAG = "__demoWarningHandled";

    private DemoWarning() {
    }

    static void dismissIfShown(WebDriver driver, WebDriverWait wait) {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        boolean alreadyHandled = Boolean.TRUE.equals(
                js.executeScript("return window." + HANDLED_FLAG + " === true;"));
        if (alreadyHandled) {
            // Fast check without waiting in case the modal appeared after an earlier check on the same page.
            if (driver.findElements(WARNING).stream().anyMatch(WebElement::isDisplayed)) {
                wait.until(ExpectedConditions.elementToBeClickable(ACKNOWLEDGE)).click();
                wait.until(ExpectedConditions.invisibilityOfElementLocated(WARNING));
            }
            return;
        }

        SiteErrorGuard.ensureHealthy(driver);

        boolean shown = true;
        try {
            new WebDriverWait(driver, Duration.ofSeconds(6)).until(webDriver ->
                    webDriver.findElements(WARNING).stream().anyMatch(WebElement::isDisplayed));
        } catch (TimeoutException ignored) {
            shown = false;
        }

        if (shown) {
            wait.until(ExpectedConditions.elementToBeClickable(ACKNOWLEDGE)).click();
            wait.until(ExpectedConditions.invisibilityOfElementLocated(WARNING));
        }
        js.executeScript("window." + HANDLED_FLAG + " = true;");
    }
}
