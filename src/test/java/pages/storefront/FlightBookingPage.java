package pages.storefront;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class FlightBookingPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    public FlightBookingPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    public String getTitle() {
        DemoWarning.dismissIfShown(driver, wait);
        wait.until(ExpectedConditions.titleContains("Complete Booking"));
        return driver.getTitle();
    }

    public String getBookingHeading() {
        DemoWarning.dismissIfShown(driver, wait);
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("[aria-label='Checkout'] h1"))).getText();
    }

    public boolean hasBookingReference() {
        DemoWarning.dismissIfShown(driver, wait);
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[normalize-space()='Booking reference']/following-sibling::*[1]")))
                .isDisplayed();
    }

    public void applyPromoCode(String promoCode) {
        DemoWarning.dismissIfShown(driver, wait);
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("input[placeholder='Enter promo code']"))).sendKeys(promoCode);
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[.//span[normalize-space()='Apply']]"))).click();
    }

    public String getPromoFeedback() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[normalize-space()='Invalid promo code']"))).getText();
    }
}
