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
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.*;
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

    @After
    public void tearDownSecurityContext() {
        SecurityContextHolder.clearContext();
        accountRepository.deleteAll();
        renovationRecordRepository.deleteAll();

    }

    @And("I am logged in as {string} with password {string}")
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

        result = mockMvc.perform(post("/createRenovationRecord")
                        .session(session)
                        .param("name", renovationName)
                        .param("renovationDescription", "Living room renovation")
                        .param("rooms", room1.getName(), room2.getName())
                        .param("streetAddress", STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/myRenovations"))
                .andReturn();
        session = (MockHttpSession) result.getRequest().getSession(false);

        Account account = accountService.getAccountByEmail(currentEmail);
        List<RenovationRecord> records = renovationRecordRepository.findAll();
        for (RenovationRecord record : records) {
            renovationRecordId = record.getId();
            System.out.println(record.getName());
            System.out.println(record.getAccount().getEmail());// Will print the toString representation of each record
        }
    }

    @When("I am on the renovation details page, I can see a checkbox labelled {string}")
    public void i_check_a_checkbox_named(String checkboxName) throws Exception {
        Account account = (accountService.getAccountByEmail(currentEmail));

        assertEquals(renovationRecordService.getRenovationRecordById(renovationRecordId).getAccount().getEmail(), currentEmail);
        result = mockMvc.perform(get("/" + renovationRecordId + "/renovationDetails?pageSize=4")
                        .session(session)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(model().attribute("userOwnsRecord", is(true)))
                .andExpect(content().string((containsString(checkboxName))))
                .andReturn();
        session = (MockHttpSession) result.getRequest().getSession(false);
        // session here might be redirecting straight away, perhaps need to call straight away?
    }

    @And("I check the checkbox")
    public void i_tick_the_checkbox() throws Exception {
        result = mockMvc.perform(post("/editIsPublic")
                        .param("isPublic", "true") // Simulates checked box
                        .param("renovationId", renovationRecordId.toString())
                        .session(session)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andReturn();
        session = (MockHttpSession) result.getRequest().getSession(false);

        RenovationRecord record = renovationRecordService.getRenovationRecordById(renovationRecordId);
        assertNotNull(record);
        assertTrue(record.getIsPublic());
    }

    @Then("The renovation record titled {string} is visible in the browse renovations page")
    public void the_record_appears_in_the_browse_renovations_page(String recordName) throws Exception {
        RenovationRecord record = renovationRecordService.getRenovationRecordById(renovationRecordId);
        List<RenovationRecord> recordsList = renovationRecordService.getAllPublicRenovationRecords();
        assertEquals(1, recordsList.size());
        assertEquals(recordsList.getFirst().getId(),renovationRecordId);
        assertEquals(recordsList.getFirst().getName(),recordName);

        MvcResult result =  mockMvc.perform(get("/browseRenovationsPage")
                        .session(session)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("records"))
                .andExpect(content().string(containsString(recordName)))
                .andReturn();  // Capture the result

        List<RenovationRecord> retrievedRecords = (List<RenovationRecord>) result.getModelAndView().getModel().get("records");
        assertEquals(retrievedRecords.getFirst().getId(),renovationRecordId);
        assertEquals(retrievedRecords.getFirst().getName(),recordName);
    }

}
