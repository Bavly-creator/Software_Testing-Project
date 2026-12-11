
package pages.storefront;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SignupPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private static final String NUMBER_WORDS =
            "zero|one|two|three|four|five|six|seven|eight|nine|" +
                    "ten|eleven|twelve|thirteen|fourteen|fifteen|sixteen|" +
                    "seventeen|eighteen|nineteen|twenty|thirty|forty|" +
                    "fifty|sixty|seventy|eighty|ninety";

    private static final String NUMBER_PATTERN =
            "(?:\\d+|(?:" + NUMBER_WORDS + ")(?:[ -](?:" +
                    "one|two|three|four|five|six|seven|eight|nine))?)";

    private static final Pattern QUESTION_PATTERN = Pattern.compile(
            "(?i)(?<![a-z])(" + NUMBER_PATTERN + ")" +
                    "\\s*(plus|minus|times|multiplied\\s+by|" +
                    "divided\\s+by|add|subtract|\\+|−|–|-|×|\\*|x|÷|/)" +
                    "\\s*(" + NUMBER_PATTERN + ")(?![a-z])"
    );

    public SignupPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    public boolean isLoaded() {
        DemoWarning.dismissIfShown(driver, wait);

        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("form.space-y-6 #first_name")
        )).isDisplayed();
    }

    public String getTitle() {
        return driver.getTitle();
    }

    public boolean hasRequiredSignupFields() {
        return isRequired("first_name")
                && isRequired("last_name")
                && isRequired("email")
                && isRequired("phone")
                && isRequired("password")
                && isRequired("confirm_password")
                && isRequired("captcha_answer");
    }

    public void fillAndSubmitSignup(
            String firstName,
            String lastName,
            String email,
            String phone,
            String password
    ) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("first_name")
        )).sendKeys(firstName);

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("last_name")
        )).sendKeys(lastName);

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("email")
        )).sendKeys(email);

        new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("phone_country_code")
        ))).selectByValue("US");

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("phone")
        )).sendKeys(phone);

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("password")
        )).sendKeys(password);

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("confirm_password")
        )).sendKeys(password);

        answerSecurityCheck();
        acceptTerms();

        DemoWarning.dismissIfShown(driver, wait);

        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("form.space-y-6 button[type='submit']")
        )).click();
    }

    public String getSignupFeedback() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("main [role='alert'], main .alert, main .text-red-600")
        )).getText();
    }

    /**
     * True once the browser has left /signup.
     */
    public boolean isSignupAccepted() {
        try {
            wait.until(webDriver ->
                    !webDriver.getCurrentUrl().endsWith("/signup")
            );
            return true;
        } catch (TimeoutException exception) {
            return false;
        }
    }

    public String getVisibleFeedbackOrEmpty() {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(3)).until(
                    ExpectedConditions.visibilityOfElementLocated(
                            By.cssSelector(
                                    "main [role='alert'], main .alert, main .text-red-600"
                            )
                    )
            ).getText();
        } catch (TimeoutException exception) {
            return "";
        }
    }

    public String getUrl() {
        return driver.getCurrentUrl();
    }

    public void submitEmptySignup() {
        DemoWarning.dismissIfShown(driver, wait);

        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("form.space-y-6 button[type='submit']")
        )).click();
    }

    public void submitSignupWithInvalidEmail() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("first_name")
        )).sendKeys("Automation");

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("last_name")
        )).sendKeys("Tester");

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("email")
        )).sendKeys("not-an-email");

        submitEmptySignup();
    }

    public boolean hasEmailValidationError() {
        WebElement email = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("email")
        ));

        return Boolean.TRUE.equals(
                ((JavascriptExecutor) driver)
                        .executeScript(
                                "return !arguments[0].checkValidity()",
                                email
                        )
        );
    }

    private boolean isRequired(String id) {
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id(id)
        ));

        return element.getAttribute("required") != null;
    }

    /**
     * The styled checkbox is covered by a card, so it is ticked with JavaScript.
     */
    private void acceptTerms() {
        WebElement terms = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.id("terms")
        ));

        JavascriptExecutor js = (JavascriptExecutor) driver;

        js.executeScript(
                "arguments[0].scrollIntoView({block: 'center'});",
                terms
        );

        if (!terms.isSelected()) {
            js.executeScript("arguments[0].click();", terms);
        }

        if (!terms.isSelected()) {
            throw new IllegalStateException(
                    "Could not tick the terms and conditions checkbox"
            );
        }
    }

    /**
     * Reads arithmetic questions using digits or English number words.
     * Examples:
     * What is 27 - 5?
     * What is eighteen minus six?
     * What is 5 plus 3?
     */
    private void answerSecurityCheck() {
        String question = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("label[for='captcha_answer']")
                )
        ).getText();

        Matcher matcher = QUESTION_PATTERN.matcher(question);

        if (!matcher.find()) {
            throw new IllegalStateException(
                    "Could not read the signup security question: " + question
            );
        }

        int left = parseNumber(matcher.group(1));
        int right = parseNumber(matcher.group(3));

        String operator = matcher.group(2)
                .toLowerCase()
                .replaceAll("\\s+", " ")
                .trim();

        int answer;

        switch (operator) {
            case "+", "plus", "add" ->
                    answer = left + right;

            case "-", "−", "–", "minus", "subtract" ->
                    answer = left - right;

            case "x", "*", "×", "times", "multiplied by" ->
                    answer = left * right;

            case "/", "÷", "divided by" -> {
                if (right == 0) {
                    throw new IllegalStateException(
                            "Division by zero in security question: " + question
                    );
                }

                if (left % right != 0) {
                    throw new IllegalStateException(
                            "Security question has a non-integer division: " + question
                    );
                }

                answer = left / right;
            }

            default -> throw new IllegalStateException(
                    "Unknown operator in security question: " + question
            );
        }

        WebElement answerField = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.id("captcha_answer")
                )
        );

        answerField.clear();
        answerField.sendKeys(String.valueOf(answer));
    }

    /**
     * Converts digits or English number words into an integer.
     * Supports zero through ninety-nine.
     */
    private int parseNumber(String value) {
        String normalized = value.toLowerCase().trim();

        if (normalized.matches("\\d+")) {
            return Integer.parseInt(normalized);
        }

        String[] words = normalized.split("[\\s-]+");

        int result = 0;

        for (String word : words) {
            result += wordValue(word);
        }

        return result;
    }

    private int wordValue(String word) {
        return switch (word) {
            case "zero" -> 0;
            case "one" -> 1;
            case "two" -> 2;
            case "three" -> 3;
            case "four" -> 4;
            case "five" -> 5;
            case "six" -> 6;
            case "seven" -> 7;
            case "eight" -> 8;
            case "nine" -> 9;
            case "ten" -> 10;
            case "eleven" -> 11;
            case "twelve" -> 12;
            case "thirteen" -> 13;
            case "fourteen" -> 14;
            case "fifteen" -> 15;
            case "sixteen" -> 16;
            case "seventeen" -> 17;
            case "eighteen" -> 18;
            case "nineteen" -> 19;
            case "twenty" -> 20;
            case "thirty" -> 30;
            case "forty" -> 40;
            case "fifty" -> 50;
            case "sixty" -> 60;
            case "seventy" -> 70;
            case "eighty" -> 80;
            case "ninety" -> 90;
            default -> throw new IllegalArgumentException(
                    "Unsupported number word: " + word
            );
        };
    }
}
