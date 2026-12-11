package pages.storefront;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class FlightsPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    public FlightsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    public boolean isLoaded() {
        DemoWarning.dismissIfShown(driver, wait);
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//h1[normalize-space()='Find your next flight']"))).isDisplayed();
    }

    public String getTitle() {
        return driver.getTitle();
    }

    public String getUrl() {
        return driver.getCurrentUrl();
    }

    public void searchForFlights() {
        setValidFlightRoute();
        selectDepartureDate();
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("button[aria-label='Search Flights']"))).click();
    }

    public void searchForInvalidDeparture(String departure) {
        DemoWarning.dismissIfShown(driver, wait);
        wait.until(ExpectedConditions.elementToBeClickable(By.id("fl_from_trigger"))).click();
        typeInto(findAirportSearchField("from"), departure);
    }

    public String getDepartureSearchResults() {
        return wait.until(d -> d.findElements(
                        By.xpath("//*[@id='fl_from_panel']//div[normalize-space()='No airports found']"))
                .stream()
                .filter(el -> el.isDisplayed() && el.findElements(By.xpath("./div")).isEmpty())
                .map(el -> el.getText().trim())
                .filter(text -> !text.isEmpty())
                .findFirst()
                .orElse(null));
    }

    private void setValidFlightRoute() {
        selectAirport("from", "London");
        selectAirport("to", "Dubai");
    }

    private void selectAirport(String direction, String city) {
        DemoWarning.dismissIfShown(driver, wait);
        wait.until(ExpectedConditions.elementToBeClickable(
                By.id("fl_" + direction + "_trigger"))).click();
        typeInto(findAirportSearchField(direction), city);

        // Wait for a result row that really matches what was typed (ignores "recent searches" rows).
        By rows = By.cssSelector("#fl_" + direction + "_panel [data-row]");
        WebElement airportOption = wait.until(webDriver -> webDriver.findElements(rows).stream()
                .filter(WebElement::isDisplayed)
                .filter(row -> row.getText().toLowerCase().contains(city.toLowerCase()))
                .findFirst()
                .orElse(null));
        airportOption.click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.id("fl_" + direction + "_panel")));
    }

    /**
     * On desktop the panel's own search box (fl_*_q) is hidden: the From/To field itself is the
     * search box. On phones the panel box is shown instead. This finds whichever one is usable.
     */
    private WebElement findAirportSearchField(String direction) {
        By panelInput = By.id("fl_" + direction + "_q");
        By fieldInput = By.cssSelector("#fl_" + direction + "_trigger input, input#fl_" + direction + "_trigger");
        return wait.until(webDriver -> {
            for (By locator : List.of(panelInput, fieldInput)) {
                for (WebElement element : webDriver.findElements(locator)) {
                    if (element.isDisplayed()) {
                        return element;
                    }
                }
            }
            WebElement active = webDriver.switchTo().activeElement();
            return "input".equalsIgnoreCase(active.getTagName()) ? active : null;
        });
    }

    private void typeInto(WebElement field, String text) {
        field.clear();
        field.sendKeys(text);
    }

    private void selectDepartureDate() {
        // Choosing the arrival airport makes the site open the calendar by itself. Only click the
        // date field if the calendar did not open (otherwise its overlay blocks the click).
        By overlay = By.cssSelector(".datepicker-overlay");
        boolean calendarOpen;
        try {
            new WebDriverWait(driver, Duration.ofSeconds(3)).until(webDriver ->
                    webDriver.findElements(overlay).stream().anyMatch(WebElement::isDisplayed));
            calendarOpen = true;
        } catch (TimeoutException exception) {
            calendarOpen = false;
        }
        if (!calendarOpen) {
            wait.until(ExpectedConditions.elementToBeClickable(
                    By.id("flights_departure_date"))).click();
        }
        List<WebElement> availableDates = wait.until(webDriver -> webDriver.findElements(
                        By.cssSelector("table tbody .day:not(.disabled)")).stream()
                .filter(WebElement::isDisplayed)
                .toList());
        if (availableDates.size() < 3) {
            throw new IllegalStateException("The flight date picker has fewer than three available dates");
        }
        availableDates.get(2).click();
    }
}
