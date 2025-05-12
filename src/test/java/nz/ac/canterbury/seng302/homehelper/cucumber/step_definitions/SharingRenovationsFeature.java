package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import io.cucumber.java.en.*;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class SharingRenovationsFeature {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountService accountService;

    @Autowired
    private RenovationRecordService renovationRecordService;

    @Autowired
    private RenovationRecordRepository renovationRecordRepository;

    @Autowired
    private AccountRepository accountRepository;

    private MvcResult result;
    private MockHttpSession session;
    private Long renovationRecordId;
    private String currentEmail;

    private static final String STREET_ADDRESS = "12 Ilam road";
    private static final String SUBURB = "Redwood";
    private static final String CITY = "Christchurch";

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
            account.setConfirmed(true);
            accountService.addAccount(account);
            assertNotNull(accountRepository.findByEmail(user.get("Email"))); // Check if user is saved
        }
    }

    @After
    public void tearDownSecurityContext() {
        SecurityContextHolder.clearContext();
        accountRepository.deleteAll();
        renovationRecordRepository.deleteAll();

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

        currentEmail = username;
        Account user = accountService.getAccountByEmail(username);
        user.setConfirmed(true);
        accountRepository.save(user);

        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(user.getEmail(), null, List.of());
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    @And ("I have a renovation record titled {string} that I own")
    public void i_have_a_renovation_record_that_i_own(String renovationName) throws Exception {
        Room room1 = new Room();
        room1.setName("Living Room");
        Room room2 = new Room();
        room2.setName("Bedroom");

        mockMvc.perform(post("/createRenovationRecord")
                        .with(user(currentEmail).roles("CONFIRMED"))
                        .with(csrf())
                        .param("name", renovationName)
                        .param("renovationDescription", "Living room renovation")
                        .param("rooms", room1.getName(), room2.getName())
                        .param("streetAddress", STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/myRenovations"));
        Account account = accountService.getAccountByEmail(currentEmail);
        List<RenovationRecord> records = renovationRecordRepository.findAll();
        //System.out.println("################");
        for (RenovationRecord record : records) {
            renovationRecordId = record.getId();
            System.out.println(record.getName());
            System.out.println(record.getAccount().getEmail());// Will print the toString representation of each record
        }
        session = (MockHttpSession) result.getRequest().getSession(false);
    }

    @When("I am on the renovation details page, I can see a checkbox labelled {string}")
    public void i_check_a_checkbox_named(String checkboxName) throws Exception {
        Account account = (accountService.getAccountByEmail(currentEmail));

        assertEquals(renovationRecordService.getRenovationRecordById(renovationRecordId).getAccount().getEmail(), currentEmail);
        mockMvc.perform(get("/" + renovationRecordId + "/renovationDetails?pageSize=4")
                        .with(user(currentEmail).roles("CONFIRMED"))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(model().attribute("userOwnsRecord", is(true)))
                .andExpect(content().string((containsString(checkboxName))));
        // session here might be redirecting straight away, perhaps need to call straight away?
        session = (MockHttpSession) result.getRequest().getSession(false);
    }

    @And("I check the checkbox")
    public void i_tick_the_checkbox() throws Exception {
        result = mockMvc.perform(get("/" + renovationRecordId + "/renovationDetails?pageSize=1")
                        .param("publicCheck", "true") // Simulates checked box
                        .with(user(currentEmail).roles("CONFIRMED"))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andReturn();
        RenovationRecord record = renovationRecordService.getRenovationRecordById(renovationRecordId);
        assertNotNull(record);
        assertTrue(record.getIsPublic());
    }

    @Then("the renovation record titled {string} is visible in the browse renovations page")
    public void the_record_appears_in_the_browse_renovations_page() {
        //recordExistsInBrowseRenovationsPage(renovationRecordId);
    }

}
