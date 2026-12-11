package tests;

import baseTest.BaseTests;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.storefront.NavigationPage;

public class NavigationTests extends BaseTests {

    private NavigationPage navigation;

    @BeforeMethod(alwaysRun = true)
    public void openStorefront() {
        navigation = phpTravelsMain.goToNavigationPage();
        Assert.assertTrue(
                navigation.isHeaderLoaded(),
                "Storefront header did not load at https://phptravels.net/"
        );
    }

    @Test
    public void servicesMenu_opensSuccessfully() {
        navigation.openServicesMenu();

        Assert.assertTrue(
                navigation.isServicesMenuDisplayed(),
                "Services menu should be displayed"
        );
    }

    @Test
    public void staysNavigation_opensStaysPage() {
        navigation.navigateToService("Stays");

        Assert.assertTrue(
                navigation.getCurrentUrl().contains("/stays"),
                "Stays page should open, but URL was: " + navigation.getCurrentUrl()
        );
        Assert.assertFalse(navigation.getPageTitle().isBlank(), "Stays page title should not be blank");
    }

    @Test
    public void flightsNavigation_opensFlightsPage() {
        navigation.navigateToService("Flights");

        Assert.assertTrue(
                navigation.getCurrentUrl().contains("/flights"),
                "Flights page should open, but URL was: " + navigation.getCurrentUrl()
        );
        Assert.assertFalse(navigation.getPageTitle().isBlank(), "Flights page title should not be blank");
    }

    @Test
    public void toursNavigation_opensToursPage() {
        navigation.navigateToService("Tours");

        Assert.assertTrue(
                navigation.getCurrentUrl().contains("/tours"),
                "Tours page should open, but URL was: " + navigation.getCurrentUrl()
        );
        Assert.assertFalse(navigation.getPageTitle().isBlank(), "Tours page title should not be blank");
    }

    @Test
    public void carsNavigation_opensCarsPage() {
        navigation.navigateToService("Cars");

        Assert.assertTrue(
                navigation.getCurrentUrl().contains("/cars"),
                "Cars page should open, but URL was: " + navigation.getCurrentUrl()
        );
        Assert.assertFalse(navigation.getPageTitle().isBlank(), "Cars page title should not be blank");
    }

    @Test
    public void customerLoginNavigation_opensLoginPage() {
        navigation.navigateToLogin();

        Assert.assertTrue(
                navigation.getCurrentUrl().contains("/login"),
                "Login page should open, but URL was: " + navigation.getCurrentUrl()
        );
        Assert.assertFalse(navigation.getPageTitle().isBlank(), "Login page title should not be blank");
    }

    @Test
    public void customerSignupNavigation_opensSignupPage() {
        navigation.navigateToSignup("customer");

        Assert.assertTrue(
                navigation.getCurrentUrl().endsWith("/signup"),
                "Customer signup page should open, but URL was: " + navigation.getCurrentUrl()
        );
        Assert.assertFalse(navigation.getPageTitle().isBlank(), "Customer signup title should not be blank");
    }

    @Test
    public void agentSignupNavigation_opensSignupPage() {
        navigation.navigateToSignup("agent");

        Assert.assertTrue(
                navigation.getCurrentUrl().endsWith("/agent-signup"),
                "Agent signup page should open, but URL was: " + navigation.getCurrentUrl()
        );
        Assert.assertFalse(navigation.getPageTitle().isBlank(), "Agent signup title should not be blank");
    }

    @Test
    public void supplierSignupNavigation_opensSignupPage() {
        navigation.navigateToSignup("supplier");

        Assert.assertTrue(
                navigation.getCurrentUrl().endsWith("/supplier-signup"),
                "Supplier signup page should open, but URL was: " + navigation.getCurrentUrl()
        );
        Assert.assertFalse(navigation.getPageTitle().isBlank(), "Supplier signup title should not be blank");
    }
}
