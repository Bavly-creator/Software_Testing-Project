
package tests;

import baseTest.BaseTests;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.storefront.SignupPage;
import pages.storefront.UserLoginPage;
import utils.TestData;

public class UserLoginTests extends BaseTests {

    private static final TestData.Account ACCOUNT = TestData.newAccount();

    private static final String DEMO_CUSTOMER_EMAIL = "user@phptravels.com";
    private static final String DEMO_CUSTOMER_PASSWORD = "demouser";

    @Test(priority = 0)
    public void step0_createNewAccount() {
        SignupPage signupPage = phpTravelsMain.goToSignupPage();

        Assert.assertTrue(signupPage.isLoaded());

        signupPage.fillAndSubmitSignup(
                ACCOUNT.firstName(),
                ACCOUNT.lastName(),
                ACCOUNT.email(),
                ACCOUNT.phone(),
                ACCOUNT.password()
        );

        Assert.assertTrue(
                signupPage.isSignupAccepted(),
                "Signup stayed on /signup. Message on page: "
                        + signupPage.getVisibleFeedbackOrEmpty()
        );
    }

    @Test(priority = 1)
    public void step1_unknownEmail_isRejected() {
        UserLoginPage loginPage = phpTravelsMain.goToUserLoginPage();

        Assert.assertTrue(loginPage.isLoaded());

        loginPage.loginBy(
                "qa.invalid@example.test",
                "invalid-password"
        );

        Assert.assertTrue(
                loginPage.getLoginMessage().contains("Invalid Credentials")
        );

        Assert.assertTrue(loginPage.getUrl().endsWith("/login"));
    }

    @Test(priority = 2, dependsOnMethods = "step0_createNewAccount")
    public void step2_wrongPassword_isRejected() {
        UserLoginPage loginPage = phpTravelsMain.goToUserLoginPage();

        Assert.assertTrue(loginPage.isLoaded());

        loginPage.loginBy(
                ACCOUNT.email(),
                ACCOUNT.password() + "-wrong"
        );

        Assert.assertTrue(
                loginPage.getLoginMessage().contains("Invalid Credentials")
        );

        Assert.assertTrue(loginPage.getUrl().endsWith("/login"));
    }

    @Test(priority = 3)
    public void step3_emptyLogin_keepsRequiredEmailOnSignInPage() {
        UserLoginPage loginPage = phpTravelsMain.goToUserLoginPage();

        Assert.assertTrue(loginPage.isLoaded());

        loginPage.submitEmptyLogin();

        Assert.assertTrue(loginPage.isEmailEmptyAndRequired());
        Assert.assertTrue(loginPage.getUrl().endsWith("/login"));
    }

    @Test(priority = 4, dependsOnMethods = "step0_createNewAccount")
    public void step4_unverifiedAccount_isRejected() {
        UserLoginPage loginPage = phpTravelsMain.goToUserLoginPage();

        Assert.assertTrue(loginPage.isLoaded());

        loginPage.loginBy(
                ACCOUNT.email(),
                ACCOUNT.password()
        );

        String actualUrl = loginPage.getUrl();
        String actualPageText = loginPage.getPageText();

        System.out.println("UNVERIFIED LOGIN URL: " + actualUrl);
        System.out.println("UNVERIFIED LOGIN PAGE TEXT: " + actualPageText);

        Assert.assertTrue(
                actualPageText.contains(
                        "Please verify your email address before logging in."
                ),
                "Expected verification message was not found."
                        + "\nActual URL: " + actualUrl
                        + "\nActual page text: " + actualPageText
        );

        Assert.assertTrue(
                actualUrl.endsWith("/login"),
                "Unverified account should remain on the login page."
        );
    }

    @Test(priority = 5)
    public void step5_demoCustomerLogin_opensCustomerAccount() {
        UserLoginPage loginPage = phpTravelsMain.goToUserLoginPage();

        Assert.assertTrue(loginPage.isLoaded());

        loginPage.loginBy(
                DEMO_CUSTOMER_EMAIL,
                DEMO_CUSTOMER_PASSWORD
        );

        Assert.assertTrue(
                loginPage.isLoginAccepted(),
                "Demo customer could not log in successfully."
        );
    }
}
