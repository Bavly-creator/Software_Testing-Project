package listeners;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/** Re-runs a failed test once, because live public demo sites are occasionally slow or flaky. */
public class RetryAnalyzer implements IRetryAnalyzer {
    private static final int MAX_RETRIES = 1;
    private int attempts = 0;

    @Override
    public boolean retry(ITestResult result) {
        return attempts++ < MAX_RETRIES;
    }
}
