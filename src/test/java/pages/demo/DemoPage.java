package pages.demo;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Objects;

public class DemoPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    public DemoPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public boolean isDemoPageLoaded() {
        return wait.until(ExpectedConditions.titleContains("PHPTRAVELS Demo"))
                && wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("form.dm-hero-form"))).isDisplayed();
    }

    public String getTitle() {
        return driver.getTitle();
    }

    public String getStorefrontUrl() {
        return findDemoDestination(false);
    }

    public String getAdminLoginUrl() {
        return findDemoDestination(true);
    }

    public String getAccessInstructions() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".dm-hero-form-sub"))).getText();
    }

    public boolean hasAccessRequestForm() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("form.dm-hero-form"))).isDisplayed();
    }

    public void requestAccessWithoutRequiredFields() {
        WebElement submitButton = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".dm-hero-form button[type='submit']")));
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center'});", submitButton);
        new Actions(driver).moveToElement(submitButton).click().perform();
    }

    public String getAccessRequestMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".dm-hero-form [role='alert']"))).getText();
    }

    /**
     * The storefront/admin links live in the credential cards and may not be visible until the
     * access form is submitted, so they are located in the DOM (presence), not by visibility.
     */
    private String findDemoDestination(boolean admin) {
        return wait.until(webDriver -> webDriver.findElements(By.cssSelector("a[href*='phptravels.net']")).stream()
                .map(link -> link.getDomProperty("href"))
                .filter(Objects::nonNull)
                .map(url -> url.endsWith("/") && url.length() > "https://phptravels.net/".length()
                        ? url.substring(0, url.length() - 1) : url)
                .filter(url -> admin
                        ? url.equals("https://phptravels.net/admin")
                        : url.equals("https://phptravels.net/") || url.equals("https://phptravels.net"))
                .findFirst()
                .map(url -> url.equals("https://phptravels.net") ? "https://phptravels.net/" : url)
                .orElse(null));
    }
}
