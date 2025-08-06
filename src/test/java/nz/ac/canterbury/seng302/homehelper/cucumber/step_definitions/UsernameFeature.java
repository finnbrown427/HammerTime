package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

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
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.anonymous;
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

    @Given("I create a new user with first name {string}, last name {string}, email {string}, password {string} and " +
            "username {string} then confirm the account")
    public void i_create_a_new_user(String firstName, String lastName, String email, String password, String username) {
        Account account = new Account(email, firstName, lastName, password, username);
        accountService.addAccount(account);
        account.grantAuthority("ROLE_CONFIRMED");
        String confirmationCode = account.getConfirmationCode();
        accountService.confirmAccount(account, confirmationCode, null);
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

        System.out.println("Actual Lowercase Username: " + actualStoredUsername);

        Assertions.assertEquals(expectedLowercaseUsername, actualStoredUsername,
                "Username was not properly converted to lowercase");
    }

    @And("I log in with email {string} and password {string}")
    public void iLogInWithEmailAndPassword(String email, String password) throws Exception {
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

}


