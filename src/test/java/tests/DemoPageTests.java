package tests;

import baseTest.BaseTests;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.demo.DemoPage;

public class DemoPageTests extends BaseTests {
    @Test
    public void demoPage_displaysLiveDemoLinksAndAccessForm() {
        DemoPage demoPage = phpTravelsMain.getDemoPage();

        Assert.assertTrue(demoPage.isDemoPageLoaded());
        Assert.assertTrue(demoPage.getTitle().contains("PHPTRAVELS Demo"));
        Assert.assertEquals(demoPage.getStorefrontUrl(), "https://phptravels.net/");
        Assert.assertEquals(demoPage.getAdminLoginUrl(), "https://phptravels.net/admin");
        Assert.assertTrue(demoPage.hasAccessRequestForm());
    }

    @Test
    public void demoPage_explainsHowCredentialsAreProvided() {
        String instructions = phpTravelsMain.getDemoPage().getAccessInstructions();

        Assert.assertTrue(instructions.contains("credentials appear here"));
        Assert.assertTrue(instructions.contains("email you a copy"));
    }

    @Test
    public void emptyAccessRequest_showsRequiredFieldMessage() {
        DemoPage demoPage = phpTravelsMain.getDemoPage();

        demoPage.requestAccessWithoutRequiredFields();

        Assert.assertEquals(demoPage.getAccessRequestMessage(), "Please fill in every field.");
    }
}
