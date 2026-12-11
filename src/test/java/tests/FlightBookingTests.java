package tests;

import baseTest.BaseTests;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.storefront.FlightBookingPage;
import pages.storefront.FlightResultsPage;
import pages.storefront.FlightsPage;

public class FlightBookingTests extends BaseTests {
    @Test
    public void selectFlight_opensBookingCheckout() {
        FlightBookingPage bookingPage = openCheckoutForFirstAvailableFlight();

        Assert.assertTrue(bookingPage.getTitle().contains("Complete Booking"));
        Assert.assertEquals(bookingPage.getBookingHeading(), "Flight package");
        Assert.assertTrue(bookingPage.hasBookingReference());
    }

    @Test
    public void invalidPromoCode_isRejectedAtCheckout() {
        FlightBookingPage bookingPage = openCheckoutForFirstAvailableFlight();
        bookingPage.applyPromoCode("INVALID");

        Assert.assertEquals(bookingPage.getPromoFeedback(), "Invalid promo code");
        Assert.assertTrue(bookingPage.getTitle().contains("Complete Booking"));
    }

    private FlightBookingPage openCheckoutForFirstAvailableFlight() {
        FlightsPage flightsPage = phpTravelsMain.goToFlightsPage();
        Assert.assertTrue(flightsPage.isLoaded());
        flightsPage.searchForFlights();

        FlightResultsPage resultsPage = phpTravelsMain.goToFlightResultsPage();
        Assert.assertTrue(resultsPage.hasFlightResults());
        return resultsPage.selectFirstFlight();
    }
}
