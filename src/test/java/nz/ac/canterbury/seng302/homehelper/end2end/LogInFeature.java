package nz.ac.canterbury.seng302.homehelper.end2end;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.junit.jupiter.api.Assertions;

public class LogInFeature {

    @Given("I connect to the system's main URL {string}")
    public void iConnectToTheSystemsMainURL(String page) {
        PlaywrightCucumberTest.page.navigate(PlaywrightCucumberTest.baseUrl + page);
    }

    @When("I see the homepage")
    public void iSeeTheHomepage() {
       String title = PlaywrightCucumberTest.page.locator("head").locator("title").innerText();
        Assertions.assertEquals("Home Helper | Home", title);
    }

    @Then("It includes a button labelled {string}")
    public void itIncludesAButtonLabelled(String buttonName) {
        String buttonTitle = PlaywrightCucumberTest.page.locator("#sign-in-button").innerText();
        Assertions.assertEquals(buttonName, buttonTitle);

    }
}
