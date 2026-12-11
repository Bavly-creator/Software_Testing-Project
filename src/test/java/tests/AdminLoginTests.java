package tests;

import baseTest.BaseTests;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;
import pages.storefront.AdminLoginPage;

public class AdminLoginTests extends BaseTests {
    @Test
    public void validAdminLogin_opensAdminDashboard() {
        String email = getSetting("admin.email", "ADMIN_EMAIL");
        String password = getSetting("admin.password", "ADMIN_PASSWORD");
        if (email.isBlank() || password.isBlank()) {
            throw new SkipException("Set ADMIN_EMAIL and ADMIN_PASSWORD to run the live admin login.");
        }

        AdminLoginPage loginPage = phpTravelsMain.goToAdminLoginPage();
        Assert.assertTrue(loginPage.isLoaded());
        Assert.assertTrue(loginPage.getUrl().contains("/login"));
        loginPage.loginBy(email, password);

        Assert.assertFalse(loginPage.getUrl().endsWith("/login"));
    }

    @Test
    public void invalidAdminLogin_showsInvalidCredentials() {
        AdminLoginPage loginPage = phpTravelsMain.goToAdminLoginPage();
        Assert.assertTrue(loginPage.isLoaded());
        Assert.assertTrue(loginPage.getUrl().contains("/login"));
        loginPage.loginBy("qa.invalid@example.test", "invalid-password");

        Assert.assertTrue(loginPage.getLoginMessage().contains("Invalid Credentials"));
        Assert.assertTrue(loginPage.getUrl().endsWith("/login"));
    }

    @Test
    public void emptyAdminLogin_keepsRequiredEmailOnSignInPage() {
        AdminLoginPage loginPage = phpTravelsMain.goToAdminLoginPage();
        Assert.assertTrue(loginPage.isLoaded());
        loginPage.submitEmptyLogin();

        Assert.assertTrue(loginPage.isEmailEmptyAndRequired());
        Assert.assertTrue(loginPage.getUrl().endsWith("/login"));
    }

    private String getSetting(String property, String environmentVariable) {
        String value = System.getProperty(property);
        return value == null ? System.getenv().getOrDefault(environmentVariable, "") : value;
    }
}
