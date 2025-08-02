package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import io.cucumber.java.en.*;
import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import org.springframework.data.domain.Page;


import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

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
    private static final String COUNTRY = "New Zealand";
    private static final String POSTCODE = "1234";
    private static final String USERNAME = "spikyhair";

    @After
    public void tearDownSecurityContext() {
        SecurityContextHolder.clearContext();
        accountRepository.deleteAll();
        renovationRecordRepository.deleteAll();

    }

    @And("There exists a public renovation record titled {string} that I do not own")
    public void there_exists_a_public_renovation_record_titled_that_i_do_not_own(String renovationName) throws Exception {
        String email = "anotheruser@email.com";
        String firstName  = "Bob";
        String lastName = "Smith";
        String password = "P4$$word";

        Account account = new Account(email, firstName, lastName, password, USERNAME);
        accountService.addAccount(account);
        account.grantAuthority("ROLE_CONFIRMED");
        String confirmationCode = account.getConfirmationCode();
        accountService.confirmAccount(account, confirmationCode, null);

        Room room1 = new Room();
        room1.setName("Living Room");
        Room room2 = new Room();
        room2.setName("Bedroom");

        MvcResult tempResult;

        tempResult = mockMvc.perform(post("/login")
                        .param("username", email)
                        .param("password", password)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        MockHttpSession tempSession = (MockHttpSession) tempResult.getRequest().getSession(false);

        MvcResult result = mockMvc.perform(post("/createRenovationRecord")
                        .session(tempSession)
                        .param("name", renovationName)
                        .param("renovationDescription", "Living room renovation")
                        .param("rooms", room1.getName(), room2.getName())
                        .param("streetAddress", STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        List<RenovationRecord> renovationRecords = renovationRecordRepository.findAll();
        assertFalse(renovationRecords.isEmpty());
        assertEquals(renovationRecords.getFirst().getName(), renovationName);
        RenovationRecord renovationRecord = renovationRecords.get(0);

        renovationRecordId = renovationRecord.getId();

        Assertions.assertEquals("/" + renovationRecordId + "/renovationDetails", result.getResponse().getRedirectedUrl());

        renovationRecord.setIsPublic(true);
        renovationRecordRepository.save(renovationRecord);
        assertTrue(renovationRecord.getIsPublic());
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
                        .param("country",COUNTRY)
                        .param("postcode", POSTCODE)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        session = (MockHttpSession) result.getRequest().getSession(false);

        List<RenovationRecord> records = renovationRecordRepository.findAll();
        for (RenovationRecord record : records) {
            renovationRecordId = record.getId();
            Assertions.assertEquals("/" + renovationRecordId + "/renovationDetails", result.getResponse().getRedirectedUrl());
            System.out.println(record.getName());
            System.out.println(record.getAccount().getEmail());// Will print the toString representation of each record
        }
    }

    @When("I am on the renovation details page, I can see a checkbox labelled {string}")
    public void i_check_a_checkbox_named(String checkboxName) throws Exception {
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

    @When("I uncheck the checkbox")
    public void i_uncheck_the_checkbox() throws Exception {
        result = mockMvc.perform(post("/editIsPublic")
                        .param("isPublic", "false") // Simulates checked box
                        .param("renovationId", renovationRecordId.toString())
                        .session(session)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andReturn();
        session = (MockHttpSession) result.getRequest().getSession(false);

        RenovationRecord record = renovationRecordService.getRenovationRecordById(renovationRecordId);
        assertNotNull(record);
        assertFalse(record.getIsPublic());
    }

    @When("I am on the browse renovations page, I click on the renovation record titled {string}")
    public void i_am_on_the_browse_renovations_page_i_click_on_the_renovation_record_titled(String recordName) throws Exception {
        result = mockMvc.perform(get("/browseRenovationsPage")
                        .session(session)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string((containsString(recordName))))
                .andReturn();
        session = (MockHttpSession) result.getRequest().getSession(false);

        result = mockMvc.perform(get("/" + renovationRecordId + "/browseRenovationDetails?pageSize=1")
                        .session(session)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andReturn();
        session = (MockHttpSession) result.getRequest().getSession(false);
    }

    @When("I create records at different times")
    public void i_create_records_at_different_times() {
        Account account = accountService.getAccountByEmail(currentEmail);
        addTestPublicData(account);
    }

    @Then("I can see a button called {string} on the <Page> page and records are sorted by more recently created ones in descending order")
    public void i_can_see_a_button_called_on_the_page_page_and_records_are_sorted_by_more_recently_created_ones_in_descending_order(String recordName) throws Exception {
        result = mockMvc.perform(get("/browseRenovationsPage")
                        .session(session)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string((containsString(recordName))))
                .andReturn();

        session = (MockHttpSession) result.getRequest().getSession(false);

        // Cast to Page<RenovationRecord>
        Page<RenovationRecord> retrievedPage = (Page<RenovationRecord>) result.getModelAndView().getModel().get("records");
        List<RenovationRecord> retrievedRecords = retrievedPage.getContent();

        // Collect timestamps and check descending order
        List<LocalDateTime> retrievedDates = retrievedRecords.stream()
                .map(RenovationRecord::getCreatedTimestamp)
                .collect(Collectors.toList());

        List<LocalDateTime> sortedDates = new ArrayList<>(retrievedDates);
        sortedDates.sort(Comparator.reverseOrder());  // Sort descending

        assertEquals(sortedDates, retrievedDates);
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

        Page<RenovationRecord> retrievedRecordsPage =
                (Page<RenovationRecord>) result.getModelAndView().getModel().get("records");

        List<RenovationRecord> retrievedRecords = retrievedRecordsPage.getContent();

        assertEquals(retrievedRecords.getFirst().getId(),renovationRecordId);
        assertEquals(retrievedRecords.getFirst().getName(),recordName);
    }


    @Then("The renovation record titled {string} is not visible in the browse renovations page")
    public void the_renovation_record_titled_is_not_visible_in_the_browse_renovations_page(String recordName) throws Exception {
        Account account = (accountService.getAccountByEmail(currentEmail));
        Long accountID = account.getId();

        List<RenovationRecord> recordsList = renovationRecordService.getRenovationRecord(accountID);
        assertEquals(1, recordsList.size());
        assertEquals(recordsList.getFirst().getId(),renovationRecordId);
        assertEquals(recordsList.getFirst().getName(),recordName);

        MvcResult result =  mockMvc.perform(get("/browseRenovationsPage")
                        .session(session)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("records"))
                .andExpect(content().string(not(containsString(recordName))))
                .andReturn();

        Page<RenovationRecord> retrievedRecordsPage =
                (Page<RenovationRecord>) result.getModelAndView().getModel().get("records");

        List<RenovationRecord> retrievedRecords = retrievedRecordsPage.getContent();
        assertTrue(retrievedRecords.isEmpty());
    }

    @Then("I am taken to the renovation details page for Kitchen Reno and I can see edit buttons for the" +
            " renovation record named {string}")
    public void i_can_see_edit_buttons_for_the_renovation_record_named(String recordName) throws Exception {
        assertEquals(renovationRecordService.getRenovationRecordById(renovationRecordId).getAccount().getEmail(), currentEmail);
        result = mockMvc.perform(get("/" + renovationRecordId + "/browseRenovationDetails?pageSize=1")
                        .session(session)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Add New Task")))
                .andExpect(content().string(containsString("Make my renovation record public")))
                .andExpect(content().string(containsString("Edit Renovation Record")))
                .andExpect(model().attribute("userOwnsRecord", is(true)))
                .andReturn();
        session = (MockHttpSession) result.getRequest().getSession(false);
    }

    @Then("I am taken to the renovation details page for Kitchen Reno and I cannot see edit buttons for the " +
            "renovation record named {string}")
    public void i_am_taken_to_the_renovation_details_page_for_kitchen_reno_and_i_cannot_see_edit_buttons(String string) throws Exception {
        assertNotEquals(renovationRecordService.getRenovationRecordById(renovationRecordId).getAccount().getEmail(), currentEmail);
        result = mockMvc.perform(get("/" + renovationRecordId + "/browseRenovationDetails?pageSize=1")
                        .session(session)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("Add New Task"))))
                .andExpect(content().string(not(containsString("Make my renovation record public"))))
                .andExpect(content().string(not(containsString("Edit Renovation Record"))))
                .andExpect(model().attribute("userOwnsRecord", is(false)))
                .andReturn();
        session = (MockHttpSession) result.getRequest().getSession(false);
    }

    @And("I am on page {int} of the search results page")
    public void i_am_on_page_of_the_search_results_page(int page) throws Exception {
        result = mockMvc.perform(get("/renovationSearchResultsPage")
                        .param("query", "Room")
                        .param("page", String.valueOf(page))
                        .session(session)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andReturn();

        String html = result.getResponse().getContentAsString();
        assertEquals(page, Integer.parseInt(result.getRequest().getParameter("page")));
    }

    @And("The current search query is {string}")
    public void the_current_search_query_is(String query) throws Exception {
        String html = result.getResponse().getContentAsString();
        assertEquals(query, result.getRequest().getParameter("query"));
    }

    @When("I click on a renovation record then click the Back To Search Results button")
    public void i_click_on_a_renovation_record_then_click_the_button() throws Exception {

        result = mockMvc.perform(get("/" + renovationRecordId + "/renovationDetails?pageSize=4")
                        .session(session)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andReturn();

        result = mockMvc.perform(get("/renovationSearchResultsPage")
                        .param("query", "Room")
                        .param("page", "3")
                        .param("pageSize", "9")
                        .session(session)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andReturn();
    }

    @Then("I am taken back to the search results page and I am still on page {int} of the search results page with the same search query {string}")
    public void i_am_taken_back_to_the_search_results_page_and_i_am_still_on_page_of_the_search_results_page_with_the_same_search_query(int page, String query) throws Exception {
        String html = result.getResponse().getContentAsString();
        assertEquals(page, Integer.parseInt(result.getRequest().getParameter("page")));
        assertEquals(query, result.getRequest().getParameter("query"));
    }

    private void addTestPublicData(Account account) {
        List<String> recordNames = Arrays.asList("Public Renovation", "Public Upgrade", "Public Room Remodel", "Public Makeover", "Public Conversion");
        Random random = new Random();

        for (int i = 0; i < 5; i++) {
            RenovationRecord renovationRecord = new RenovationRecord(recordNames.get(random.nextInt(recordNames.size())), "Renovation Record Description Goes Here", new ArrayList<>(), account, List.of());
            renovationRecord.setIsPublic(true);
            LocalDate baseDate = LocalDate.now().minusDays(1); // yesterday
            LocalDateTime dateTime = baseDate.atStartOfDay()
                    .plusHours(random.nextInt(24))
                    .plusMinutes(random.nextInt(60))
                    .plusSeconds(random.nextInt(60));
            renovationRecord.setCreatedTimestamp(dateTime);

            renovationRecordService.save(renovationRecord);
        }
    }
}
