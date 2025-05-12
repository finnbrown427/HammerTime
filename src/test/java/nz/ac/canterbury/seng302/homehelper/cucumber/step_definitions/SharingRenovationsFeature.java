package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import io.cucumber.java.en.*;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class SharingRenovationsFeature {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountService accountService;

    @Autowired
    private RenovationRecordService renovationRecordService;

    @Autowired
    private AccountRepository accountRepository;

    private MvcResult result;
    private MockHttpSession session;
    private Long renovationRecordId;

    @Before
    public void setupTestUsers() {
        accountRepository.deleteAll(); // optional: clean DB

        String loggedInEmail = "";
        List<Map<String, String>> users = List.of(
                Map.of("First Name", "Inaya", "Last Name", "Test", "Email", "inaya@example.com",
                        "Password", "P4$$WORD!")
        );
        for (Map<String, String> user : users) {
            Account account = new Account(user.get("Email"), user.get("First Name"), user.get("Last Name"), user.get("Password"));
            accountService.addAccount(account);
        }
    }

    @After
    public void tearDownSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Given("I am logged in as {string} with password {string}")
    public void i_am_logged_in_as_with_password(String username, String password) throws Exception {
        result = mockMvc.perform(post("/login")
                        .param("username", username)
                        .param("password", password)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        session = (MockHttpSession) result.getRequest().getSession(false);
        assertNotNull(session);
        assertEquals("/confirmation", result.getResponse().getRedirectedUrl());

        Account user = accountService.getAccountByEmail(username);
        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(user.getEmail(), null, List.of());
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    @And ("I have a renovation record titled {string} that I own")
    public void i_have_a_renovation_record_that_i_own(String renovationName) {
        String loggedInEmail = accountService.getCurrentUserEmail();
        Account account = accountService.getAccountByEmail(loggedInEmail);
        System.out.println("printing"+loggedInEmail);
        RenovationRecord record = new RenovationRecord(renovationName, "Test description", null,
                accountService.getAccountByEmail(loggedInEmail),null);
        renovationRecordService.addRenovationRecord(record);
        assertTrue(accountService.checkRenovationRecord);
        assertTrue(accountService.checkRenovationRecordBelongsToUser(account,record.getId()));
    }

    @When("I check a checkbox named {string}")
    public void i_check_a_checkbox_named(String checkboxName) throws Exception {
        MvcResult mvcResult = mockMvc.perform(get("bros")
                        .session(session)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andReturn();

        String html = mvcResult.getResponse().getContentAsString();
        assertTrue(html.contains("Log Out"));
    }

    @Then("the record appears in the browse renovations page")
    public void the_record_appears_in_the_browse_renovations_page() {
        // Write code here
        throw new io.cucumber.java.PendingException();
    }

}
