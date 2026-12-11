package listeners;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.events.WebDriverListener;

/**
 * Pauses briefly after every page load, click and typed text, so a human can follow the test.
 * Control it with -DstepDelayMs=<milliseconds> (0 turns it off).
 */
public class SlowMotionListener implements WebDriverListener {
    private final long delayMs;

    public SlowMotionListener(long delayMs) {
        this.delayMs = delayMs;
    }

    @Override
    public void afterGet(WebDriver driver, String url) {
        pause();
    }

    @Override
    public void afterClick(WebElement element) {
        pause();
    }

    @Override
    public void afterSendKeys(WebElement element, CharSequence... keysToSend) {
        pause();
    }

    private void pause() {
        try {
            Thread.sleep(delayMs);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        }
    }
}
