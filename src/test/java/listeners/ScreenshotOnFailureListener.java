package listeners;

import baseTest.BaseTests;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ScreenshotOnFailureListener implements ITestListener {
    @Override
    public void onTestFailure(ITestResult result) {
        Object testInstance = result.getInstance();
        if (!(testInstance instanceof BaseTests baseTests)) {
            return;
        }

        WebDriver driver = baseTests.getDriver();
        if (!(driver instanceof TakesScreenshot screenshotDriver)) {
            return;
        }

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        String fileName = result.getTestClass().getRealClass().getSimpleName()
                + "_" + result.getMethod().getMethodName() + "_" + timestamp + ".png";
        Path screenshotDirectory = Path.of("target", "screenshots");
        try {
            Files.createDirectories(screenshotDirectory);
            File screenshot = screenshotDriver.getScreenshotAs(OutputType.FILE);
            Files.copy(screenshot.toPath(), screenshotDirectory.resolve(fileName));
        } catch (WebDriverException exception) {
            System.err.println("Could not capture failure screenshot for "
                    + result.getName() + ": " + exception.getMessage());
        } catch (IOException exception) {
            System.err.println("Could not save failure screenshot for "
                    + result.getName() + ": " + exception.getMessage());
        }
    }
}
