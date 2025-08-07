package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.Before;
import io.cucumber.java.en.*;
import nz.ac.canterbury.seng302.homehelper.cucumber.TestContext;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class LogoutFeature {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountService accountService;

    @Autowired
    private RenovationRecordService renovationRecordService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TestContext context;

    private Long renovationRecordId;

    private static final String USERNAME = "spikyhair";
    private static final String USERNAME_2 = "testusername22";


    @Before
    public void tearDown() {
        accountRepository.deleteAll();
        context.clearContext();
    }

    @Given("I create a new user with first name {string}, last name {string}, email {string} and password {string} and confirm the account")
    public void i_create_a_new_user(String firstName, String lastName, String email, String password) {
        Account account = new Account(email, firstName, lastName, password, USERNAME);
        accountService.addAccount(account);
        account.grantAuthority("ROLE_CONFIRMED");
        String confirmationCode = account.getConfirmationCode();
        accountService.confirmAccount(account, confirmationCode, null);
    }

    @When("I successfully log into user {string} with password {string}")
    public void i_successfully_log_into_user(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/login")
                        .param("username", username)
                        .param("password", password)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        context.setMvcResult(result);


        MockHttpSession session = (MockHttpSession) context.getMvcResult().getRequest().getSession(false);
        assertNotNull(session);
        context.setSession(session);
        assertEquals("/confirmation", context.getMvcResult().getResponse().getRedirectedUrl());
    }

    @Then("I can see a button called {string} on the {string} page")
    public void i_can_see_a_button_called_log_out(String buttonName,String page) throws Exception {
        MvcResult mvcResult = mockMvc.perform(get(page)
                        .session(context.getSession())
                        .with(csrf()))
                .andExpect(status().isOk())
                .andReturn();

        String html = mvcResult.getResponse().getContentAsString();
        assertTrue(html.contains(buttonName));
    }

    @When("I click the 'Log Out' button")
    public void i_click_the_logout_button() throws Exception {
        MvcResult result = mockMvc.perform(post("/logout")
                        .session(context.getSession())
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        context.setMvcResult(result);

        MockHttpSession session = (MockHttpSession) context.getMvcResult().getRequest().getSession(false); // after logout, this will be invalidated
        context.setSession(session);
    }

    @Then("I am logged out")
    public void i_am_logged_out() {
        assertTrue(context.getSession() == null || context.getSession().isInvalid());
    }

    @And("I am unable to access my renovation records or account details")
    public void i_am_unable_to_access_my_renovation_records_or_account_details() throws Exception {
        mockMvc.perform(get("/profile"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get("/myRenovations"))
                .andExpect(status().is3xxRedirection());
    }

    @Given("I am currently logged out")
    public void i_am_currently_logged_out() {
        context.setSession(null); // explicitly no session
    }

    @When("I attempt to access the private renovation record while logged out")
    public void i_attempt_to_access_a_private_renovation_record_logged_out() throws Exception {
        assertNotNull(renovationRecordService.getRenovationRecordById(renovationRecordId));

        MvcResult result = mockMvc.perform(get("/" + renovationRecordId + "/renovationDetails"))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        context.setMvcResult(result);
    }

    @When("I attempt to access the private renovation record while logged in")
    public void i_attempt_to_access_a_private_renovation_record_logged_in() throws Exception {
        assertNotNull(renovationRecordService.getRenovationRecordById(renovationRecordId));

        MvcResult result = mockMvc.perform(get("/" + renovationRecordId + "/renovationDetails").session(context.getSession()).with(csrf()))
                .andExpect(status().is4xxClientError())
                .andReturn();
        context.setMvcResult(result);
    }

    @Then("I am redirected to the login page")
    public void i_am_shown_the_login_page() {
        assertEquals("/login", context.getMvcResult().getResponse().getRedirectedUrl());
        int status = context.getMvcResult().getResponse().getStatus();
        assertEquals(302, status);
    }

    @Then("I am shown an error page")
    public void i_am_shown_an_error_page() {
        int status = context.getMvcResult().getResponse().getStatus();
        assertEquals(404, status);
    }

    @And("there is an existing user with email {string} and password {string} with username {string}")
    public void there_is_an_existing_user(String email, String password, String username) {
        Account account = new Account(email, "Alice", "Tester", password, username);
        Long accountId = accountService.addAccount(account);
        account.grantAuthority("ROLE_CONFIRMED");
        accountService.confirmAccount(account, account.getConfirmationCode(), null);
        context.setAccountId(accountId);
    }

    @Then("I receive a success message")
    public void i_receive_a_success_message() {
        assertEquals("/confirmation", context.getMvcResult().getResponse().getRedirectedUrl());
        int status = context.getMvcResult().getResponse().getStatus();
        assertEquals(302, status);
    }

    @Then("I am redirected to the Home Helper landing page")
    public void i_am_redirected_to_the_home_helper_landing_page() {
        assertEquals("/home", context.getMvcResult().getResponse().getRedirectedUrl());
    }

    @And("there is an existing renovation record with name {string}, no description, rooms or tasks for user with email {string}")
    public void there_is_an_existing_renovation_record_name(String renovationRecordName, String userEmail) {
        Account account = accountService.getAccountByEmail(userEmail);
        RenovationRecord renovationRecord = new RenovationRecord(renovationRecordName, "", null, account, null);

        renovationRecordService.addRenovationRecord(renovationRecord);

        renovationRecordId = renovationRecord.getId();
    }
}
