
package pages.storefront;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class UserLoginPage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    public UserLoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    public boolean isLoaded() {
        DemoWarning.dismissIfShown(driver, wait);

        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("#login-form")
        )).isDisplayed();
    }

    public String getTitle() {
        return driver.getTitle();
    }

    public String getUrl() {
        return driver.getCurrentUrl();
    }

    public void loginBy(String email, String password) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("email")
        )).sendKeys(email);

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("password")
        )).sendKeys(password);

        DemoWarning.dismissIfShown(driver, wait);

        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("#login-form button[type='submit']")
        )).click();
    }

    public void submitEmptyLogin() {
        DemoWarning.dismissIfShown(driver, wait);

        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("#login-form button[type='submit']")
        )).click();
    }

    /**
     * True once the browser has left /login.
     */
    public boolean isLoginAccepted() {
        try {
            wait.until(webDriver ->
                    !webDriver.getCurrentUrl().endsWith("/login")
            );
            return true;
        } catch (TimeoutException exception) {
            return false;
        }
    }

    public String getLoginMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//main//*[contains(normalize-space(.), 'Invalid Credentials')]")
        )).getText();
    }

    public String getPageText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.tagName("body")
        )).getText();
    }

    public boolean isEmailEmptyAndRequired() {
        WebElement email = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("email")
        ));

        return email.getAttribute("required") != null
                && email.getAttribute("value").isEmpty();
    }
}
