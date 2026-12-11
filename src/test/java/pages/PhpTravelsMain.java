
package pages;

import org.openqa.selenium.WebDriver;
import pages.demo.DemoPage;
import pages.storefront.AdminLoginPage;
import pages.storefront.FlightBookingPage;
import pages.storefront.FlightResultsPage;
import pages.storefront.FlightsPage;
import pages.storefront.HotelResultsPage;
import pages.storefront.HotelsPage;
import pages.storefront.NavigationPage;
import pages.storefront.SignupPage;
import pages.storefront.UserLoginPage;

public class PhpTravelsMain {
    private final WebDriver driver;

    public PhpTravelsMain(WebDriver driver) {
        this.driver = driver;
    }

    public DemoPage getDemoPage() {
        return new DemoPage(driver);
    }

    public NavigationPage goToNavigationPage() {
        driver.get("https://phptravels.net/");
        return new NavigationPage(driver);
    }

    public FlightsPage goToFlightsPage() {
        driver.get("https://phptravels.net/flights");
        return new FlightsPage(driver);
    }

    public HotelsPage goToHotelsPage() {
        driver.get("https://phptravels.net/stays");
        return new HotelsPage(driver);
    }

    public HotelResultsPage goToHotelResultsPage() {
        return new HotelResultsPage(driver);
    }

    public UserLoginPage goToUserLoginPage() {
        driver.get("https://phptravels.net/login");
        return new UserLoginPage(driver);
    }

    public SignupPage goToSignupPage() {
        driver.get("https://phptravels.net/signup");
        return new SignupPage(driver);
    }

    public AdminLoginPage goToAdminLoginPage() {
        driver.get("https://phptravels.net/admin");
        return new AdminLoginPage(driver);
    }

    public FlightResultsPage goToFlightResultsPage() {
        return new FlightResultsPage(driver);
    }

    public FlightBookingPage goToFlightBookingPage() {
        return new FlightBookingPage(driver);
    }
}
