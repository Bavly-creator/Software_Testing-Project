package baseTest;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.support.events.EventFiringDecorator;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import listeners.SlowMotionListener;
import pages.PhpTravelsMain;

import java.time.Duration;

public class BaseTests {
    protected WebDriver driver;
    protected PhpTravelsMain phpTravelsMain;

    /**
     * A fresh browser is started for every test (and every retry), so one crashed or closed
     * browser can never break the tests that run after it.
     */
    @BeforeMethod
    public void setUp() {
        String browser = System.getProperty("browser", "edge");
        if (browser.equalsIgnoreCase("chrome")) {
            ChromeOptions options = new ChromeOptions();
            options.addArguments("--remote-allow-origins=*", "--disable-notifications");
            driver = new ChromeDriver(options);
        } else if (browser.equalsIgnoreCase("edge")) {
            EdgeOptions options = new EdgeOptions();
            options.addArguments("--remote-allow-origins=*", "--disable-notifications");
            driver = new EdgeDriver(options);
        } else {
            throw new IllegalArgumentException("Unsupported browser: " + browser);
        }

        long stepDelayMs = Long.getLong("stepDelayMs", 700L);
        if (stepDelayMs > 0) {
            driver = new EventFiringDecorator<WebDriver>(new SlowMotionListener(stepDelayMs)).decorate(driver);
        }

        driver.manage().window().maximize();
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(45));
        phpTravelsMain = new PhpTravelsMain(driver);
        driver.get("https://phptravels.com/demo");
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            try {
                driver.quit();
            } catch (RuntimeException ignored) {
                // the browser may already be gone
            }
            driver = null;
        }
    }

    public WebDriver getDriver() {
        return driver;
    }
}
