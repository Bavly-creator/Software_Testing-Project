package tests;

import baseTest.BaseTests;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.storefront.HotelResultsPage;
import pages.storefront.HotelsPage;

public class HotelSearchTests extends BaseTests {

    @Test
    public void hotelsPage_opensWithDefaultSearchState() {
        HotelsPage hotelsPage = phpTravelsMain.goToHotelsPage();

        Assert.assertTrue(hotelsPage.isLoaded(), "Hotels page did not load");
        Assert.assertTrue(hotelsPage.getUrl().contains("/stays"), "URL should contain /stays");
        Assert.assertFalse(hotelsPage.getTitle().isBlank(), "Hotels page title should not be blank");
        Assert.assertTrue(hotelsPage.hasSearchForm(), "Hotel search form controls should be displayed");
        Assert.assertEquals(hotelsPage.getRoomsCount(), 1, "Default room count should be 1");
        Assert.assertEquals(hotelsPage.getAdultsCount(), 2, "Default adults count should be 2");
        Assert.assertEquals(hotelsPage.getChildrenCount(), 0, "Default children count should be 0");
        Assert.assertEquals(hotelsPage.getSelectedNationalityCode(), "EG", "Default nationality ISO should be EG");
    }

    @Test
    public void validHotelSearch_returnsMatchingDubaiResults() {
        HotelsPage hotelsPage = phpTravelsMain.goToHotelsPage();
        Assert.assertTrue(hotelsPage.isLoaded(), "Hotels page did not load");

        hotelsPage.selectDestination("Dubai");
        Assert.assertTrue(
                hotelsPage.getSelectedDestinationDisplayText().toLowerCase().contains("dubai"),
                "Destination field should show Dubai"
        );

        hotelsPage.selectDates(2, 5);
        Assert.assertFalse(hotelsPage.getCheckinDate().isBlank(), "Check-in date should be set");
        Assert.assertFalse(hotelsPage.getCheckoutDate().isBlank(), "Check-out date should be set");

        HotelResultsPage resultsPage = hotelsPage.submitSearch();
        Assert.assertTrue(resultsPage.waitForResultsToLoad(), "Hotel results did not load");
        Assert.assertTrue(
                resultsPage.getUrl().contains("/stays/dubai/"),
                "Results URL should target Dubai, actual: " + resultsPage.getUrl()
        );
        Assert.assertTrue(
                resultsPage.getResultsSubtitle().toLowerCase().contains("dubai"),
                "Results header subtitle should mention Dubai"
        );
        Assert.assertTrue(resultsPage.hasHotelResults(), "At least one hotel card should be displayed");
        Assert.assertFalse(resultsPage.getDisplayedHotelTitles().isEmpty(), "Hotel titles should be visible");
    }

    @Test
    public void hotelSearchWithGuestsAndNationality_appliesSelectionToResults() {
        HotelsPage hotelsPage = phpTravelsMain.goToHotelsPage();
        Assert.assertTrue(hotelsPage.isLoaded(), "Hotels page did not load");

        hotelsPage.selectDestination("Dubai");
        hotelsPage.selectDates(2, 4);

        hotelsPage.addRoom();
        hotelsPage.incrementAdults(1);
        hotelsPage.incrementChildren(1);
        hotelsPage.setChildAge(1, 0, 7);
        hotelsPage.closeGuestsPanel();

        Assert.assertEquals(hotelsPage.getRoomsCount(), 2, "Rooms count should be updated to 2");
        Assert.assertEquals(hotelsPage.getAdultsCount(), 5, "Total adults should be 5 (3 in Room 1 + 2 in Room 2)");
        Assert.assertEquals(hotelsPage.getChildrenCount(), 1, "Total children should be 1");
        Assert.assertTrue(
                hotelsPage.getGuestsSummaryText().contains("6 Guests, 2 Rooms"),
                "Guests trigger should summarize '6 Guests, 2 Rooms', actual: " + hotelsPage.getGuestsSummaryText()
        );

        hotelsPage.selectNationality("United Kingdom");
        Assert.assertEquals(hotelsPage.getSelectedNationalityCode(), "GB", "Nationality ISO should update to GB");
        Assert.assertTrue(
                hotelsPage.getSelectedNationalityText().contains("United Kingdom"),
                "Nationality trigger should show United Kingdom"
        );

        HotelResultsPage resultsPage = hotelsPage.submitSearch();
        Assert.assertTrue(resultsPage.waitForResultsToLoad(), "Hotel results did not load");
        Assert.assertTrue(
                resultsPage.getUrl().contains("/GB/2/3-1-7/2-0"),
                "Results URL should encode nationality and room config, actual: " + resultsPage.getUrl()
        );
        Assert.assertTrue(
                resultsPage.pageMentions("United Kingdom"),
                "Results summary should show selected nationality United Kingdom"
        );
        Assert.assertTrue(resultsPage.hasHotelResults(), "Hotel results should be displayed");
    }

    @Test
    public void invalidDestination_showsNoDestinationsFoundMessage() {
        HotelsPage hotelsPage = phpTravelsMain.goToHotelsPage();
        Assert.assertTrue(hotelsPage.isLoaded(), "Hotels page did not load");

        hotelsPage.typeDestinationQuery("zzzz-invalid-city");

        String message = hotelsPage.getNoDestinationsMessage();
        Assert.assertEquals(
                message,
                "No destinations found",
                "Expected empty-state message in destination dropdown"
        );
    }
}
