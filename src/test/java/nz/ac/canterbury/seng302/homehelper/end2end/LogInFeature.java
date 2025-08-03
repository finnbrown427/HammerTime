package nz.ac.canterbury.seng302.homehelper.end2end;

import com.microsoft.playwright.Page;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import jakarta.mail.MessagingException;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.AuthenticationService;
import org.junit.jupiter.api.Assertions;

import nz.ac.canterbury.seng302.homehelper.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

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
    public void iRegisterAUserWithFirstNameLastNameEmailAndPasswordAndConfirmTheAccount(String firstName, String lastName, String email, String password) throws MessagingException, InstantiationException, IllegalAccessException {
        PlaywrightCucumberTest.page.navigate(PlaywrightCucumberTest.baseUrl + "/register");

        Page page = PlaywrightCucumberTest.page;

        page.locator("#firstName").fill(firstName);
        page.locator("#lastName").fill(lastName);

        page.locator("#emailAddress").fill(email);

        page.locator("#password").fill(password);
        page.locator("#confirmPassword").fill(password);

        page.locator("button[type='submit']").click();

        String confirmationCode = "12345";

        AuthenticationService authenticationService = mock(AuthenticationService.class);
        AccountService accountService = mock(AccountService.class);
        when(accountService.confirmAccount(any(Account.class), anyString(), any(Model.class))).thenReturn(true);
        when(authenticationService.checkUserAuthAndRole(any(Authentication.class), anyString())).thenReturn(true);

        page.locator("input[name='code1']").fill(confirmationCode.substring(0, 1));
        page.locator("input[name='code2']").fill(confirmationCode.substring(1, 2));
        page.locator("input[name='code3']").fill(confirmationCode.substring(2, 3));
        page.locator("input[name='code4']").fill(confirmationCode.substring(3, 4));
        page.locator("input[name='code5']").fill(confirmationCode.substring(4, 5));
        page.click("button[type='submit']");


        // Grab the confirmation code directly
        //Assertions.assertNotNull(confirmationCode, "No confirmation code was captured");
    }


}
