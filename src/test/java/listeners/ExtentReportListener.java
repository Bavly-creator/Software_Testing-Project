package listeners;

import baseTest.BaseTests;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * Builds an HTML report at target/extent-reports/PHPTravelsReport.html.
 * Failed tests get an embedded screenshot (base64), so the report is a single shareable file.
 */
public class ExtentReportListener implements ITestListener {
    private static final String REPORT_PATH = "target/extent-reports/PHPTravelsReport.html";
    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> CURRENT = new ThreadLocal<>();

    @Override
    public synchronized void onStart(ITestContext context) {
        if (extent == null) {
            ExtentSparkReporter spark = new ExtentSparkReporter(REPORT_PATH);
            spark.config().setReportName("PHPTRAVELS Demo Automation");
            spark.config().setDocumentTitle("PHPTRAVELS Test Report");
            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Browser", System.getProperty("browser", "edge"));
            extent.setSystemInfo("Java", System.getProperty("java.version"));
        }
    }

    @Override
    public void onTestStart(ITestResult result) {
        String name = result.getTestClass().getRealClass().getSimpleName()
                + " - " + result.getMethod().getMethodName();
        CURRENT.set(extent.createTest(name));
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        CURRENT.get().pass("Passed");
        CURRENT.remove();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest test = CURRENT.get();
        String base64 = captureBase64(result);
        if (base64 != null) {
            test.fail(result.getThrowable(),
                    MediaEntityBuilder.createScreenCaptureFromBase64String(base64, "Failure screenshot").build());
        } else {
            test.fail(result.getThrowable());
        }
        CURRENT.remove();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        String reason = result.getThrowable() != null
                ? result.getThrowable().getMessage()
                : "Skipped (or failed and queued for retry)";
        CURRENT.get().skip(reason);
        CURRENT.remove();
    }

    @Override
    public synchronized void onFinish(ITestContext context) {
        if (extent != null) {
            extent.flush();
        }
    }

    private String captureBase64(ITestResult result) {
        if (!(result.getInstance() instanceof BaseTests baseTests)) {
            return null;
        }
        WebDriver driver = baseTests.getDriver();
        if (!(driver instanceof TakesScreenshot screenshotDriver)) {
            return null;
        }
        try {
            return screenshotDriver.getScreenshotAs(OutputType.BASE64);
        } catch (WebDriverException exception) {
            return null;
        }
    }
}
