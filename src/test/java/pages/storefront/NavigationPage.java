package pages.storefront;

import java.time.Duration;
import java.util.Locale;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Page Object for the phptravels.net storefront header navigation (desktop viewport).
 */
public class NavigationPage {

    private static final String BASE_URL = "https://phptravels.net/";

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By servicesButton = By.xpath(
            "//nav[contains(@class,'hd-nav')]//button[.//span[normalize-space()='Services']]"
    );

    private final By servicesMenu = By.cssSelector(
            ".hd-nav .hd-drop[data-nav-item='0'] .hd-menu"
    );

    private final By loginLink = By.cssSelector(
            ".hd-desktop a[href='https://phptravels.net/login']"
    );

    private final By signupButton = By.xpath(
            "//div[contains(@class,'hd-desktop')]//button[.//span[normalize-space()='Signup']]"
    );

    public NavigationPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    public NavigationPage open() {
        driver.get(BASE_URL);
        DemoWarning.dismissIfShown(driver, wait);
        return this;
    }

    public boolean isHeaderLoaded() {
        DemoWarning.dismissIfShown(driver, wait);
        return visibleElement(servicesButton).isDisplayed();
    }

    public void openServicesMenu() {
        DemoWarning.dismissIfShown(driver, wait);
        WebElement button = visibleElement(servicesButton);
        if (!"true".equals(button.getAttribute("aria-expanded"))) {
            button.click();
        }
        visibleElement(servicesMenu);
    }

    public boolean isServicesMenuDisplayed() {
        try {
            return visibleElement(servicesMenu).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public void navigateToService(String service) {
        String path = service.toLowerCase(Locale.ROOT).trim();
        openServicesMenu();

        By link = By.cssSelector(
                ".hd-nav .hd-drop[data-nav-item='0'] .hd-menu a.hd-menu-item[href='https://phptravels.net/" + path + "']"
        );
        visibleElement(link).click();

        wait.until(ExpectedConditions.urlContains("/" + path));
        SiteErrorGuard.ensureHealthy(driver);
    }

    public void navigateToLogin() {
        DemoWarning.dismissIfShown(driver, wait);
        visibleElement(loginLink).click();
        wait.until(ExpectedConditions.urlContains("/login"));
        SiteErrorGuard.ensureHealthy(driver);
    }

    public void navigateToSignup(String type) {
        String path = switch (type.toLowerCase(Locale.ROOT).trim()) {
            case "customer" -> "signup";
            case "agent" -> "agent-signup";
            case "supplier" -> "supplier-signup";
            default -> throw new IllegalArgumentException("Unknown signup type: " + type);
        };

        DemoWarning.dismissIfShown(driver, wait);
        WebElement button = visibleElement(signupButton);
        if (!"true".equals(button.getAttribute("aria-expanded"))) {
            button.click();
        }

        By signupLink = By.cssSelector(
                ".hd-desktop a.hd-menu-item[href='https://phptravels.net/" + path + "']"
        );
        visibleElement(signupLink).click();

        wait.until(ExpectedConditions.urlContains("/" + path));
        SiteErrorGuard.ensureHealthy(driver);
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    public String getPageTitle() {
        return driver.getTitle();
    }

    private WebElement visibleElement(By locator) {
        return wait.until(d -> d.findElements(locator).stream()
                .filter(el -> el.isDisplayed() && el.isEnabled())
                .findFirst()
                .orElse(null));
    }
}
