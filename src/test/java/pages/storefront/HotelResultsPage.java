package pages.storefront;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Page Object for the phptravels.net hotel search results page (/stays/{destination}/...).
 */
public class HotelResultsPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By resultsHeader = By.cssSelector(".rs-head");
    private final By resultsCountTitle = By.cssSelector(".rs-head-title");
    private final By resultsSubtitle = By.cssSelector(".rs-head-sub");
    private final By hotelCards = By.cssSelector("article.stc");
    private final By sortTabs = By.cssSelector(".rs-sort .rs-tab");

    public HotelResultsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(45));
    }

    public boolean waitForResultsToLoad() {
        DemoWarning.dismissIfShown(driver, wait);
        wait.until(ExpectedConditions.visibilityOfElementLocated(resultsHeader));
        wait.until(d -> !d.findElements(hotelCards).isEmpty()
                || getResultsCountTitle().startsWith("0 "));
        DemoWarning.dismissIfShown(driver, wait);
        return true;
    }

    public String getUrl() {
        return driver.getCurrentUrl();
    }

    public String getTitle() {
        return driver.getTitle();
    }

    public String getResultsCountTitle() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(resultsCountTitle))
                .getText().replaceAll("\\s+", " ").trim();
    }

    public String getResultsSubtitle() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(resultsSubtitle))
                .getText().replaceAll("\\s+", " ").trim();
    }

    public int getHotelCardCount() {
        waitForResultsToLoad();
        return (int) driver.findElements(hotelCards).stream()
                .filter(WebElement::isDisplayed)
                .count();
    }

    public boolean hasHotelResults() {
        return getHotelCardCount() > 0;
    }

    public List<String> getDisplayedHotelTitles() {
        waitForResultsToLoad();
        return driver.findElements(By.cssSelector("article.stc h2, article.stc h3"))
                .stream()
                .filter(WebElement::isDisplayed)
                .map(el -> el.getText().trim())
                .filter(text -> !text.isBlank())
                .toList();
    }

    public boolean hasSortOptions() {
        waitForResultsToLoad();
        return driver.findElements(sortTabs).stream().anyMatch(WebElement::isDisplayed);
    }

    public boolean pageMentions(String text) {
        waitForResultsToLoad();
        String bodyText = driver.findElement(By.tagName("body")).getText().toLowerCase();
        return bodyText.contains(text.toLowerCase());
    }
}
