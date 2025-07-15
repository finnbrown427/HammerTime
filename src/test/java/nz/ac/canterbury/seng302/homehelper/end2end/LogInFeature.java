package nz.ac.canterbury.seng302.homehelper.end2end;

import com.microsoft.playwright.Page;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.junit.jupiter.api.Assertions;

import nz.ac.canterbury.seng302.homehelper.service.EmailService;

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

    @Given("I am on the {string} page")
    public void iAmOnTheLoginForm(String page) {
        PlaywrightCucumberTest.page.navigate(PlaywrightCucumberTest.baseUrl + page);
    }

    @And("I log in with valid email {string} and password {string}")
    public void iLogInWithEmailAndPassword(String email, String password) {
        PlaywrightCucumberTest.page.locator("#emailAddress").fill(email);
        PlaywrightCucumberTest.page.locator("#password").fill(password);
        PlaywrightCucumberTest.page.locator("button[type='submit']").click();
    }


    @Then("I am taken to the {string} page")
    public void iAmTakenToThePage(String arg0) {
        PlaywrightCucumberTest.page.waitForURL("**/main");
        String currentUrl = PlaywrightCucumberTest.page.url();
        Assertions.assertTrue(currentUrl.contains("/main"));
    }

    @Given("I register a user with first name {string}, last name {string}, email {string} and password {string} and confirm the account")
    public void iRegisterAUserWithFirstNameLastNameEmailAndPasswordAndConfirmTheAccount(String firstName, String lastName, String email, String password) {
        PlaywrightCucumberTest.page.navigate(PlaywrightCucumberTest.baseUrl + "/register");

        Page page = PlaywrightCucumberTest.page;

        page.locator("#firstName").fill(firstName);
        page.locator("#lastName").fill(lastName);

        page.locator("#emailAddress").fill(email);

        page.locator("#password").fill(password);
        page.locator("#confirmPassword").fill(password);

        page.locator("button[type='submit']").click();

        // Grab the confirmation code directly
        //Assertions.assertNotNull(confirmationCode, "No confirmation code was captured");
    }


}
