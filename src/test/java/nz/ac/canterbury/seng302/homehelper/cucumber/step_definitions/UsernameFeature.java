package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.Before;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.io.UnsupportedEncodingException;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class UsernameFeature {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountService accountService;

    @Autowired
    private AccountRepository accountRepository;

    private MvcResult result;
    private String currentEmail;
    private String currentUsername;
    MockHttpSession session;


   @Before
   public void setup() {
       accountRepository.deleteAll();
   }

    @Given("I on the website and am currently logged out")
    public void iOnTheWebsiteAmCurrentlyLoggedOut() throws Exception {
        result = mockMvc.perform(get("/home").with(anonymous()))
                .andExpect(status().isOk())
                .andReturn();
    }

    @When("I navigate to the account registration page")
    public void iNavigateToTheAccountRegistrationPage() throws Exception {
        result = mockMvc.perform(get("/register").with(anonymous()))
                .andExpect(status().isOk())
                .andReturn();
    }

    @When("I try to make new user with first name {string}, last name {string}, email {string}, password {string} but invalid username {string} and click the {string} button")
    public void iMakeAUserWithBlankUsername(String firstName, String lastName, String email, String password, String username, String buttonName) throws Exception {
        result = mockMvc.perform(get("/register").with(anonymous()))
                .andExpect(status().isOk())
                .andReturn();
        String content = result.getResponse().getContentAsString();
        assertTrue(content.contains(buttonName));

        result = mockMvc.perform(post("/register")
                        .param("accountUsername", username)
                        .param("firstName", firstName)
                        .param("lastName", lastName)
                        .param("username", email)
                        .param("password", password)
                        .param("confirmPassword", password)
                        .param("streetAddress", "")
                        .param("suburb", "")
                        .param("city", "")
                        .param("country", "")
                        .param("postcode", "")
                        .with(csrf())
                )
                .andExpect(status().isOk())
                .andReturn();
    }

    @When("I navigate to my profile page")
    public void iNavigateToMyProfilePage() throws Exception {
        result = mockMvc.perform(get("/profile")
                        .with(csrf())
                        .session(session))
                .andExpect(status().isOk())
                .andReturn();
    }

    @When("I make new user with first name {string}, last name {string}, email {string}, password {string} and valid username {string}")
    public void iMakeNewUserWithFirstNameLastNameEmailPasswordAndValidUsernameUsernameAndClickTheButton(String firstName, String lastName, String email, String password, String username) throws Exception {
        result = mockMvc.perform(post("/register")
                        .param("accountUsername", username)
                        .param("firstName", firstName)
                        .param("lastName", lastName)
                        .param("username", email)
                        .param("password", password)
                        .param("confirmPassword", password)
                        .param("streetAddress", "")
                        .param("suburb", "")
                        .param("city", "")
                        .param("country", "")
                        .param("postcode", "")
                        .with(csrf())
                )
                .andExpect(status().is3xxRedirection())
                .andReturn();
        Account account = accountRepository.findByEmail(email);

        // Store the session
        session = (MockHttpSession) result.getRequest().getSession(false);
        Assertions.assertNotNull(session);

        // Confirm the account manually
        accountService.addAccount(account);
        account.grantAuthority("ROLE_CONFIRMED");
        String confirmationCode = account.getConfirmationCode();
        accountService.confirmAccount(account, confirmationCode, null);
        currentEmail = account.getEmail();
        currentUsername = username;
        accountRepository.save(account);
    }

    @And("the username is converted to all lowercase")
    public void theUsernameIsConvertedToAllLowercase() {
        String actualStoredUsername = accountService.getAccountByEmail(currentEmail).getUsername();
        String expectedLowercaseUsername = currentUsername.toLowerCase();

        Assertions.assertEquals(expectedLowercaseUsername, actualStoredUsername,
                "Username was not properly converted to lowercase");
    }

    @And("I log in with email {string} and password {string}")
    public void iLogInWithEmailAndPassword(String email, String password) throws Exception {

        assertNotNull(accountRepository.findByEmail(email)); //This passes

        result = mockMvc.perform(post("/login")
                        .param("username", email)
                        .param("password", password)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        session = (MockHttpSession) result.getRequest().getSession(false);
        assertNotNull(session);
        assertEquals("/confirmation", result.getResponse().getRedirectedUrl());
    }

    @And("no account is created")
    public void noAccountIsCreated() {
        String email = (String) result.getModelAndView().getModel().get("username");
        Account account = accountRepository.findByEmail(email);
        Assertions.assertNull(account);
    }

    @And("there is an existing user with first name {string}, last name {string}, email {string}, password {string} and username {string}")
    public void thereIsAnExistingUserWithFirstNameLastNameEmailPasswordAndUsername(String firstName, String lastName, String email,
                                                                                   String password, String username) throws Exception {
        result = mockMvc.perform(post("/register")
                        .param("accountUsername", username)
                        .param("firstName", firstName)
                        .param("lastName", lastName)
                        .param("username", email)
                        .param("password", password)
                        .param("confirmPassword", password)
                        .param("streetAddress", "")
                        .param("suburb", "")
                        .param("city", "")
                        .param("country", "")
                        .param("postcode", "")
                        .with(csrf())
                )
                .andExpect(status().is3xxRedirection())
                .andReturn();
    }

    @Then("I see my username {string} displayed with an @ symbol in front of it")
    public void iSeeMyUsernameDisplayedWithAnSymbolInFrontOfIt(String username) throws UnsupportedEncodingException {
        String content = result.getResponse().getContentAsString();

        assertTrue(
                content.contains("@" + username),
                "Username not correctly displayed on the profile page"
        );
    }

    @Then("The account is created")
    public void theAccountIsCreated() {
        Account account = accountRepository.findByEmail(currentEmail);
        assertNotNull(account);
        Assertions.assertEquals(account.getEmail(), currentEmail);
    }

    @Then("I see an error message saying {string}")
    public void iSeeAnErrorMessageSaying(String expectedError) {
        Object retrieved = result.getModelAndView().getModel().get("usernameError");
        assertNotNull(retrieved, "Expected 'usernameError' to be in the model");
        Assertions.assertEquals(expectedError, retrieved);
    }

    @Then("I can see a field prompting me to enter a username")
    public void iCanSeeAFieldPromptingMeToEnterAUsername() throws UnsupportedEncodingException {
        String content = result.getResponse().getContentAsString();

        assertTrue(
                content.contains("name=\"username\"") || content.contains("id=\"username\""),
                "Username input field not found in the response."
        );
    }


    @Given("I navigate to the edit profile page")
    public void i_navigate_to_the_edit_profile_page() throws Exception {


        result = mockMvc.perform(get("/editProfile")
                        .with(csrf())
                        .session(session))
                .andExpect(status().isOk())
                .andReturn();
        String content = result.getResponse().getContentAsString();

        assertTrue(
                content.contains("name=\"accountUsername\"") || content.contains("id=\"accountUsername\""),
                "Username input field not found in the response."
        );
    }

    @When("I try to edit my details with first name {string}, last {string}, email {string}, and username {string}")
    public void i_try_to_edit_my_details_with_first_name_last_email_and_username(String fname, String lname, String email, String newUsername)  throws Exception {
        Assertions.assertNotNull(session);
        currentEmail = email;
        currentUsername = newUsername;
        result = mockMvc.perform(post("/editProfile")
                        .session(session)
                        .with(csrf())
                        .param("firstName", fname)
                        .param("lastName", lname)
                        .param("username", currentEmail)
                        .param("currentProfilePicturePath", "")
                        .param("streetAddress", "")
                        .param("suburb", "")
                        .param("city", "")
                        .param("country", "")
                        .param("postcode", "")
                        .param("accountUsername", newUsername))

                .andExpect(status().is3xxRedirection())
                .andReturn();
    }

    @When("I try to edit my details with first name {string}, last {string}, email {string}, and invalid username {string}")
    public void i_try_to_edit_my_details_with_first_name_last_email_and_invalid_username(String fname, String lname, String email, String newUsername)  throws Exception {
        Assertions.assertNotNull(session);
        currentEmail = email;
        currentUsername = accountRepository.findByEmail(currentEmail).getUsername();
        result = mockMvc.perform(post("/editProfile")
                        .session(session)
                        .with(csrf())
                        .param("firstName", fname)
                        .param("lastName", lname)
                        .param("username", currentEmail)
                        .param("currentProfilePicturePath", "")
                        .param("streetAddress", "")
                        .param("suburb", "")
                        .param("city", "")
                        .param("country", "")
                        .param("postcode", "")
                        .param("accountUsername", newUsername))

                .andExpect(status().is2xxSuccessful())
                .andReturn();
    }

    @Then("My details are not updated")
    public void my_details_are_not_updated() {
        Account account = accountService.getAccountByEmail(currentEmail);
        assertNotNull(account);
        assertEquals(currentUsername.toLowerCase(), account.getUsername());
    }

    @Then("My details are updated")
    public void my_details_are_updated() {
        Account account = accountService.getAccountByEmail(currentEmail);
        assertNotNull(account);
        assertEquals(currentUsername.toLowerCase(), account.getUsername());
    }

    @Then("I see my username {string} displayed in a text field")
    public void iSeeMyUsernameDisplayedInATextField(String username) throws Exception {
        String content = result.getResponse().getContentAsString();

        assertTrue(
                content.contains(username),
                "Username not correctly displayed on the profile page"
        );
    }
}


