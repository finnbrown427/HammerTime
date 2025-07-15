//package nz.ac.canterbury.seng302.homehelper.end2end;
//
//import io.cucumber.java.en.And;
//import io.cucumber.java.en.Given;
//import io.cucumber.java.en.Then;
//import io.cucumber.java.en.When;
//import org.junit.jupiter.api.Assertions;
//
//public class EditProfileFeature {
//
//    String newName;
//    String updatedEmail;
//
//    @Given("I am on the edit profile page {string}")
//    public void iAmOnTheEditProfilePage(String page) {
//        PlaywrightCucumberTest.page.navigate(PlaywrightCucumberTest.baseUrl + page);
//    }
//
//    @When("I enter valid value {string} for last name and {string} for first name and {string} for email")
//    public void iEnterValidValueForLastNameAndForFirstNameAndForEmail(String newLastName, String newFirstName, String newEmail) {
//        PlaywrightCucumberTest.page.locator("#firstName").fill(newFirstName);
//        PlaywrightCucumberTest.page.locator("#lastName").fill(newLastName);
//        PlaywrightCucumberTest.page.locator("#emailAddress").fill(newEmail);
//        newName = newFirstName + " " + newLastName;
//        updatedEmail = newEmail;
//    }
//
//    @And("I click the submit button")
//    public void iClickTheSubmitButton() {
//        PlaywrightCucumberTest.page.locator("#submitButton").click();
//    }
//
//    @Then("my new names are displayed")
//    public void myNewNamesAreDisplayed() {
//        String names = PlaywrightCucumberTest.page.locator("#name-display").textContent();
//        String email = PlaywrightCucumberTest.page.locator("#email-display").textContent();
//        Assertions.assertEquals(names, newName);
//        Assertions.assertEquals(email, updatedEmail);
//    }
//}
