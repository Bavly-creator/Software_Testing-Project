
package tests;

import baseTest.BaseTests;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.storefront.FlightResultsPage;
import pages.storefront.FlightsPage;

public class FlightSearchTests extends BaseTests {

    @Test
    public void validFlightSearch_showsAvailableResults() {
        FlightsPage flightsPage = phpTravelsMain.goToFlightsPage();

        Assert.assertTrue(flightsPage.isLoaded());
        Assert.assertTrue(flightsPage.getTitle().contains("PHPTRAVELS"));

        flightsPage.searchForFlights();

        FlightResultsPage resultsPage =
                phpTravelsMain.goToFlightResultsPage();

        Assert.assertTrue(
                resultsPage.pageMentionsAny("london", "lhr", "lon"),
                "Results do not mention London"
        );

        Assert.assertTrue(
                resultsPage.pageMentionsAny("dubai", "dxb"),
                "Results do not mention Dubai"
        );

        Assert.assertTrue(resultsPage.hasFlightResults());
    }

    @Test
    public void invalidDeparture_showsNoMatchingAirport() {
        FlightsPage flightsPage = phpTravelsMain.goToFlightsPage();

        Assert.assertTrue(flightsPage.isLoaded());

        flightsPage.searchForInvalidDeparture("zzzz-invalid-airport");

        Assert.assertTrue(
                flightsPage.getDepartureSearchResults()
                        .toLowerCase().contains("no")
        );
    }
}
