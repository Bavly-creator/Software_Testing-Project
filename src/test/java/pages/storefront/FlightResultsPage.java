package pages.storefront;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class FlightResultsPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    public FlightResultsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(45));
    }

    /** True if the results page text mentions any of the given words (case-insensitive). */
    public boolean pageMentionsAny(String... terms) {
        waitForSelectableFlight();
        String text = driver.findElement(By.tagName("body")).getText().toLowerCase();
        for (String term : terms) {
            if (text.contains(term.toLowerCase())) {
                return true;
            }
        }
        return false;
    }

    public String getResultsHeading() {
        DemoWarning.dismissIfShown(driver, wait);
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("main h1, main h2"))).getText();
    }

    public boolean hasFlightResults() {
        return waitForSelectableFlight().isDisplayed();
    }

    public FlightBookingPage selectFirstFlight() {
        WebElement selectButton = waitForSelectableFlight();
        DemoWarning.dismissIfShown(driver, wait);
        try {
            selectButton.click();
        } catch (ElementClickInterceptedException ignored) {
            DemoWarning.dismissIfShown(driver, wait);
            waitForSelectableFlight().click();
        }
        wait.until(ExpectedConditions.urlContains("/flights/booking/"));
        return new FlightBookingPage(driver);
    }

    private WebElement waitForSelectableFlight() {
        DemoWarning.dismissIfShown(driver, wait);
        By selectButton = By.xpath("//button[contains(normalize-space(.), 'Select')]");
        return wait.until(driver -> driver.findElements(selectButton).stream()
                .filter(button -> button.isDisplayed() && button.isEnabled())
                .findFirst()
                .orElse(null));
    }
}
