package pages.storefront;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Page Object for the phptravels.net hotel/stays search page (/stays).
 */
public class HotelsPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By pageHeading =
            By.xpath("//h1[normalize-space()='Find the perfect place to stay']");

    private final By destinationTrigger = By.id("st_dest_trigger");
    private final By destinationDesktopInput = By.id("st_dest_input");
    private final By destinationMobileInput = By.id("st_dest_q");
    private final By destinationPanel = By.id("st_dest_panel");
    private final By destinationRows = By.cssSelector("#st_dest_panel [data-row]");
    private final By destinationHiddenInput = By.cssSelector("input[name='destination']");

    private final By checkinInput = By.cssSelector("input[name='checkin_date']");
    private final By checkoutInput = By.cssSelector("input[name='checkout_date']");
    private final By datepickerOverlay = By.cssSelector(".datepicker-overlay");
    private final By availableCalendarDays = By.cssSelector(".datepicker table tbody .day:not(.disabled)");

    private final By guestsTrigger = By.id("st_guests_trigger");
    private final By guestsPanel = By.id("st_guests_panel");
    private final By roomsHiddenInput = By.cssSelector("input[name='rooms']");
    private final By adultsHiddenInput = By.cssSelector("input[name='adults']");
    private final By childrenHiddenInput = By.cssSelector("input[name='children']");

    private final By nationalityTrigger = By.id("st_nat_trigger");
    private final By nationalityPanel = By.id("st_nat_panel");
    private final By nationalitySearchInput = By.id("st_nat_q");
    private final By nationalityHiddenInput = By.cssSelector("input[name='nationality']");

    private final By searchButton =
            By.cssSelector("button[type='submit'][aria-label='Search Hotels']");

    public HotelsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    public boolean isLoaded() {
        DemoWarning.dismissIfShown(driver, wait);
        return wait.until(ExpectedConditions.visibilityOfElementLocated(pageHeading)).isDisplayed()
                && wait.until(ExpectedConditions.visibilityOfElementLocated(destinationTrigger)).isDisplayed();
    }

    public String getTitle() {
        return driver.getTitle();
    }

    public String getUrl() {
        return driver.getCurrentUrl();
    }

    public boolean hasSearchForm() {
        DemoWarning.dismissIfShown(driver, wait);
        return isVisible(destinationTrigger)
                && isVisible(checkinInput)
                && isVisible(checkoutInput)
                && isVisible(guestsTrigger)
                && isVisible(nationalityTrigger)
                && isVisible(searchButton);
    }

    public void typeDestinationQuery(String query) {
        DemoWarning.dismissIfShown(driver, wait);
        wait.until(ExpectedConditions.elementToBeClickable(destinationTrigger)).click();
        WebElement input = findVisibleDestinationInput();
        input.clear();
        input.sendKeys(query);
    }

    public void selectDestination(String cityOrHotel) {
        typeDestinationQuery(cityOrHotel);

        WebElement matchingRow = wait.until(d -> d.findElements(destinationRows).stream()
                .filter(WebElement::isDisplayed)
                .filter(row -> row.getText().toLowerCase().contains(cityOrHotel.toLowerCase()))
                .findFirst()
                .orElse(null));
        matchingRow.click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(destinationPanel));
    }

    public String getNoDestinationsMessage() {
        return wait.until(d -> d.findElements(
                        By.xpath("//*[@id='st_dest_panel']//div[normalize-space()='No destinations found']"))
                .stream()
                .filter(el -> el.isDisplayed() && el.findElements(By.xpath("./div")).isEmpty())
                .map(el -> el.getText().trim())
                .filter(text -> !text.isEmpty())
                .findFirst()
                .orElse(null));
    }

    public String getSelectedDestinationValue() {
        return driver.findElement(destinationHiddenInput).getAttribute("value");
    }

    public String getSelectedDestinationDisplayText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(destinationTrigger))
                .getText().replaceAll("\\s+", " ").trim();
    }

    /**
     * Selects check-in and check-out dates from the visible calendar grid using 0-based indices
     * among enabled days. checkoutDayIndex must be greater than checkinDayIndex.
     */
    public void selectDates(int checkinDayIndex, int checkoutDayIndex) {
        if (checkoutDayIndex <= checkinDayIndex) {
            throw new IllegalArgumentException("checkoutDayIndex must be greater than checkinDayIndex");
        }
        DemoWarning.dismissIfShown(driver, wait);

        if (!isDatepickerOpen()) {
            wait.until(ExpectedConditions.elementToBeClickable(checkinInput)).click();
        }
        List<WebElement> checkinDays = waitForVisibleElements(availableCalendarDays);
        if (checkinDays.size() <= checkinDayIndex) {
            throw new IllegalStateException("Not enough enabled dates in check-in calendar");
        }
        checkinDays.get(checkinDayIndex).click();

        if (!isDatepickerOpen()) {
            wait.until(ExpectedConditions.elementToBeClickable(checkoutInput)).click();
        }
        List<WebElement> checkoutDays = waitForVisibleElements(availableCalendarDays);
        if (checkoutDays.size() <= checkoutDayIndex) {
            throw new IllegalStateException("Not enough enabled dates in check-out calendar");
        }
        checkoutDays.get(checkoutDayIndex).click();

        wait.until(ExpectedConditions.invisibilityOfElementLocated(datepickerOverlay));
    }

    public String getCheckinDate() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(checkinInput)).getAttribute("value");
    }

    public String getCheckoutDate() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(checkoutInput)).getAttribute("value");
    }

    public void openGuestsPanel() {
        DemoWarning.dismissIfShown(driver, wait);
        if (!isVisible(guestsPanel)) {
            wait.until(ExpectedConditions.elementToBeClickable(guestsTrigger)).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(guestsPanel));
        }
    }

    public void closeGuestsPanel() {
        if (isVisible(guestsPanel)) {
            wait.until(ExpectedConditions.elementToBeClickable(guestsTrigger)).click();
            wait.until(ExpectedConditions.invisibilityOfElementLocated(guestsPanel));
        }
    }

    public void addRoom() {
        openGuestsPanel();
        int before = getRoomsCount();
        By addRoomButton = By.xpath(
                "//*[@id='st_guests_panel']//div[div[normalize-space()='Rooms']]/following-sibling::div//button[.//span[normalize-space()='add']]"
        );
        wait.until(ExpectedConditions.elementToBeClickable(addRoomButton)).click();
        wait.until(d -> getRoomsCount() == before + 1);
    }

    public void removeRoom() {
        openGuestsPanel();
        int before = getRoomsCount();
        By removeRoomButton = By.xpath(
                "//*[@id='st_guests_panel']//div[div[normalize-space()='Rooms']]/following-sibling::div//button[.//span[normalize-space()='remove']]"
        );
        wait.until(ExpectedConditions.elementToBeClickable(removeRoomButton)).click();
        wait.until(d -> getRoomsCount() == before - 1);
    }

    public void incrementAdults(int roomNumber) {
        adjustRoomGuestCount(roomNumber, "Adults", "add");
    }

    public void decrementAdults(int roomNumber) {
        adjustRoomGuestCount(roomNumber, "Adults", "remove");
    }

    public void incrementChildren(int roomNumber) {
        adjustRoomGuestCount(roomNumber, "Children", "add");
    }

    public void decrementChildren(int roomNumber) {
        adjustRoomGuestCount(roomNumber, "Children", "remove");
    }

    public void setChildAge(int roomNumber, int childIndexZeroBased, int ageYears) {
        openGuestsPanel();
        By ageSelects = By.xpath(
                "//*[@id='st_guests_panel']//div[contains(@class,'shadow-sm') and .//span[normalize-space()='Room "
                        + roomNumber + " - Travellers']]//select"
        );
        List<WebElement> selects = waitForVisibleElements(ageSelects);
        if (childIndexZeroBased >= selects.size()) {
            throw new IllegalStateException("Child age selector index " + childIndexZeroBased
                    + " not found in Room " + roomNumber);
        }
        new Select(selects.get(childIndexZeroBased)).selectByValue(String.valueOf(ageYears));
    }

    public int getRoomsCount() {
        return Integer.parseInt(driver.findElement(roomsHiddenInput).getAttribute("value"));
    }

    public int getAdultsCount() {
        return Integer.parseInt(driver.findElement(adultsHiddenInput).getAttribute("value"));
    }

    public int getChildrenCount() {
        return Integer.parseInt(driver.findElement(childrenHiddenInput).getAttribute("value"));
    }

    public String getGuestsSummaryText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(guestsTrigger))
                .getText().replaceAll("\\s+", " ").trim();
    }

    public void selectNationality(String countryName) {
        DemoWarning.dismissIfShown(driver, wait);
        wait.until(ExpectedConditions.elementToBeClickable(nationalityTrigger)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(nationalityPanel));

        WebElement searchField = wait.until(ExpectedConditions.visibilityOfElementLocated(nationalitySearchInput));
        searchField.clear();
        searchField.sendKeys(countryName);

        By optionLocator = By.xpath(
                "//*[@id='st_nat_panel']//div[contains(@class,'cursor-pointer') and .//span[normalize-space()='"
                        + countryName + "']]"
        );
        WebElement countryOption = wait.until(d -> d.findElements(optionLocator).stream()
                .filter(WebElement::isDisplayed)
                .findFirst()
                .orElse(null));
        countryOption.click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(nationalityPanel));
    }

    public String getSelectedNationalityCode() {
        return driver.findElement(nationalityHiddenInput).getAttribute("value");
    }

    public String getSelectedNationalityText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(nationalityTrigger))
                .getText().replaceAll("\\s+", " ").trim();
    }

    public void clickSearch() {
        DemoWarning.dismissIfShown(driver, wait);
        wait.until(ExpectedConditions.elementToBeClickable(searchButton)).click();
    }

    public HotelResultsPage submitSearch() {
        clickSearch();
        wait.until(d -> d.getCurrentUrl().contains("/stays/"));
        SiteErrorGuard.ensureHealthy(driver);
        return new HotelResultsPage(driver);
    }

    private void adjustRoomGuestCount(int roomNumber, String guestType, String action) {
        openGuestsPanel();
        int before = guestType.equals("Adults") ? getAdultsCount() : getChildrenCount();
        By buttonLocator = By.xpath(
                "//*[@id='st_guests_panel']//div[contains(@class,'shadow-sm') and .//span[normalize-space()='Room "
                        + roomNumber + " - Travellers']]//div[div[normalize-space()='" + guestType
                        + "']]/following-sibling::div//button[.//span[normalize-space()='" + action + "']]"
        );
        wait.until(ExpectedConditions.elementToBeClickable(buttonLocator)).click();
        wait.until(d -> {
            int after = guestType.equals("Adults") ? getAdultsCount() : getChildrenCount();
            return "add".equals(action) ? after == before + 1 : after == before - 1;
        });
    }

    private WebElement findVisibleDestinationInput() {
        return wait.until(d -> {
            for (By locator : List.of(destinationDesktopInput, destinationMobileInput)) {
                for (WebElement el : d.findElements(locator)) {
                    if (el.isDisplayed()) {
                        return el;
                    }
                }
            }
            return null;
        });
    }

    private boolean isDatepickerOpen() {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(1)).until(d ->
                    d.findElements(datepickerOverlay).stream().anyMatch(WebElement::isDisplayed));
        } catch (TimeoutException ignored) {
            return false;
        }
    }

    private List<WebElement> waitForVisibleElements(By locator) {
        return wait.until(d -> {
            List<WebElement> visible = d.findElements(locator).stream()
                    .filter(WebElement::isDisplayed)
                    .toList();
            return visible.isEmpty() ? null : visible;
        });
    }

    private boolean isVisible(By locator) {
        return driver.findElements(locator).stream().anyMatch(WebElement::isDisplayed);
    }
}
