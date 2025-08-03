package nz.ac.canterbury.seng302.homehelper.end2end;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.annotation.Rollback;
import org.springframework.transaction.annotation.Transactional;

import static nz.ac.canterbury.seng302.homehelper.end2end.PlaywrightCucumberTest.page;

@Transactional
@Rollback
@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class EditProfileFeature {

    String newName;
    String updatedEmail;
    @Autowired
    private AccountService accountService;

    @Autowired
    private AccountRepository accountRepository;

    @Given("I am on the edit profile page {string}")
    public void iAmOnTheEditProfilePage(String page) {
        PlaywrightCucumberTest.page.navigate(PlaywrightCucumberTest.baseUrl + page);
    }

    @When("I enter valid value {string} for last name and {string} for first name and {string} for email")
    public void iEnterValidValueForLastNameAndForFirstNameAndForEmail(String newLastName, String newFirstName, String newEmail) {
        page.locator("#firstName").fill(newFirstName);
        page.locator("#lastName").fill(newLastName);
        page.locator("#emailAddress").fill(newEmail);
        newName = newFirstName + " " + newLastName;
        updatedEmail = newEmail;
    }

    @And("I click the submit button")
    public void iClickTheSubmitButton() {
        page.locator("#submit-changes").click();
    }

    @Then("my new names are displayed")
    public void myNewNamesAreDisplayed() {
        String names = page.locator("#name-display").textContent();
        String email = page.locator("#email-display").textContent();
        Assertions.assertEquals(names, newName);
        Assertions.assertEquals(email, updatedEmail);
    }
}
