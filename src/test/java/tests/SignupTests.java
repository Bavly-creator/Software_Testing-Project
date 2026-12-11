package tests;

import baseTest.BaseTests;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.storefront.SignupPage;
import utils.TestData;

public class SignupTests extends BaseTests {
    @Test
    public void signupPage_displaysRequiredAccountFields() {
        SignupPage signupPage = phpTravelsMain.goToSignupPage();

        Assert.assertTrue(signupPage.isLoaded());
        Assert.assertTrue(signupPage.getTitle().contains("Signup"));
        Assert.assertTrue(signupPage.hasRequiredSignupFields());
    }

    @Test
    public void validSignup_createsCustomerAccount() {
        TestData.Account account = TestData.newAccount();

        SignupPage signupPage = phpTravelsMain.goToSignupPage();
        Assert.assertTrue(signupPage.isLoaded());
        signupPage.fillAndSubmitSignup(account.firstName(), account.lastName(),
                account.email(), account.phone(), account.password());

        Assert.assertTrue(signupPage.isSignupAccepted(),
                "Signup stayed on /signup. Message on page: " + signupPage.getVisibleFeedbackOrEmpty());
    }

    @Test
    public void invalidSignupEmail_isRejectedByBrowserValidation() {
        SignupPage signupPage = phpTravelsMain.goToSignupPage();
        Assert.assertTrue(signupPage.isLoaded());
        signupPage.submitSignupWithInvalidEmail();

        Assert.assertTrue(signupPage.hasEmailValidationError());
        Assert.assertTrue(signupPage.getUrl().endsWith("/signup"));
    }

    @Test
    public void emptySignup_keepsRequiredFieldsOnSignupPage() {
        SignupPage signupPage = phpTravelsMain.goToSignupPage();
        Assert.assertTrue(signupPage.isLoaded());
        signupPage.submitEmptySignup();

        Assert.assertTrue(signupPage.hasRequiredSignupFields());
        Assert.assertTrue(signupPage.getUrl().endsWith("/signup"));
    }
}
