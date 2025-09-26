package nz.ac.canterbury.seng302.homehelper.integration.controller;

import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BackToSearchPageButtonIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RenovationRecordService renovationRecordService; // Autowire a real service

    @Autowired
    private RenovationRecordRepository renovationRecordRepository;

    @MockBean
    private AccountService accountService; // Mock the account service

    @Autowired
    private AccountRepository accountRepository;

    private static final String RENOVATION_NAME = "House";
    private static final String RENOVATION_DESCRIPTION = "Living room renovation";
    private static final String ACCOUNT_EMAIL = "bob@email.com";
    private static final String ACCOUNT_FNAME = "bob";
    private static final String ACCOUNT_LNAME = "bobson";
    private static final String ACCOUNT_PASSWORD = "P4$$word";
    private static final String USERNAME = "spikyhair";
    private Account account;

    @AfterEach
    void tearDown() {
        renovationRecordRepository.deleteAll();
        accountRepository.deleteAll();
    }

    @BeforeEach
    void setUp() {
        account = new Account(ACCOUNT_EMAIL, ACCOUNT_FNAME, ACCOUNT_LNAME, ACCOUNT_PASSWORD, USERNAME);
        accountRepository.save(account);
        when(accountService.getCurrentUserEmail()).thenReturn(ACCOUNT_EMAIL);
        when(accountService.getAccountByEmail(ACCOUNT_EMAIL)).thenReturn(account);
        when(accountService.isUserLoggedIn()).thenReturn(true);
        when(accountService.checkRenovationRecordBelongsToUser(any(Account.class), any(Long.class))).thenReturn(false);
    }

    private void addTestPublicData(Account account) {
        List<String> recordNames = Arrays.asList("Public Renovation", "Public Upgrade", "Public Room Remodel", "Public Makeover", "Public Conversion");
        Random random = new Random();

        List<RenovationRecord> renovationRecords = new ArrayList<>();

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
            renovationRecords.add(renovationRecord);
        }
    }

    @Test
    @WithMockUser(username = ACCOUNT_EMAIL, roles = "CONFIRMED")
    void testSearchModelAttributesPersist_FromRenovationDetailsToSearchPage_QueryPersists() throws Exception {
        // Create a renovation record
        RenovationRecord renovationRecord = new RenovationRecord(RENOVATION_NAME, RENOVATION_DESCRIPTION, new ArrayList<>(), account, List.of());
        renovationRecord.setIsPublic(true);
        renovationRecordService.save(renovationRecord);

        // Add test public data
        addTestPublicData(account);

        String query = "kitchen";

        when(accountService.getPublicUsersByQueryPaged(eq(query), any(Pageable.class)))
                .thenReturn(Page.empty());

        String tags = "[carpentry]";
        int parentPage = 1;

        mockMvc.perform(get("/" + renovationRecord.getId() + "/browseRenovationDetails")
                        .param("isSearching", "true")
                        .param("query", query)
                        .param("tags", tags)
                        .param("parentPage", String.valueOf(parentPage))
                        .param("pageSize", "1"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("renovationRecord"))
                .andExpect(model().attribute("query", query))
                .andExpect(model().attribute("isSearching", true))
                .andExpect(model().attribute("parentPage", parentPage))
                .andReturn();

        mockMvc.perform(get("/renovationSearchResultsPage")
                        .param("query", query)
                        .param("recordPage", "1")
                        .param("recordPageSize", "1")
                        .param("userPage", "1")
                        .param("userPageSize", "1"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("query", query))
                .andExpect(model().attribute("parentPage", parentPage));
    }

    @Test
    @WithMockUser(username = ACCOUNT_EMAIL, roles = "CONFIRMED")
    void testGoToBrowseRenovationDetailsPage_UserIsSearching_BackToSearchButtonExists() throws Exception {
        // Create a renovation record
        RenovationRecord renovationRecord = new RenovationRecord(RENOVATION_NAME, RENOVATION_DESCRIPTION, new ArrayList<>(), account, List.of());
        renovationRecord.setIsPublic(true);
        renovationRecordService.save(renovationRecord);

        // Add test public data
        addTestPublicData(account);

        String query = "kitchen";
        String tags = "[carpentry]";
        int parentPage = 2;

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("searchContext", Map.of(
                "query", query,
                "tags", tags,
                "page", parentPage,
                "pageSize", 1
        ));

        MvcResult result = mockMvc.perform(get("/" + renovationRecord.getId() + "/browseRenovationDetails")
                        .param("isSearching", "true")
                        .param("query", query)
                        .param("tags", tags)
                        .param("parentPage", String.valueOf(parentPage))
                        .param("pageSize", "1")
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("renovationRecord"))
                .andExpect(model().attribute("query", query))
                .andExpect(model().attribute("isSearching", true))
                .andExpect(model().attribute("parentPage", parentPage))
                .andReturn();

        String content = result.getResponse().getContentAsString();
        assertTrue(content.contains("Back to search results"), "Expected HTML to contain 'Back to search results'");
    }

    @Test
    @WithMockUser(username = ACCOUNT_EMAIL, roles = "CONFIRMED")
    void testGoToBrowseRenovationDetailsPage_UserIsNotSearching_BackToSearchButtonDoesNotExist() throws Exception {
        // Create a renovation record
        RenovationRecord renovationRecord = new RenovationRecord(RENOVATION_NAME, RENOVATION_DESCRIPTION, new ArrayList<>(), account, List.of());
        renovationRecord.setIsPublic(true);
        renovationRecordService.save(renovationRecord);

        // Add test public data
        addTestPublicData(account);

        String query = "kitchen";
        String tags = "[carpentry]";
        int parentPage = 2;

        MvcResult result = mockMvc.perform(get("/" + renovationRecord.getId() + "/browseRenovationDetails")
                        .param("isSearching", "false")
                        .param("query", query)
                        .param("tags", tags)
                        .param("parentPage", String.valueOf(parentPage))
                        .param("pageSize", "1"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("renovationRecord"))
                .andExpect(model().attribute("query", query))
                .andExpect(model().attribute("isSearching", false))
                .andExpect(model().attribute("parentPage", parentPage))
                .andReturn();

        String content = result.getResponse().getContentAsString();
        assertFalse(content.contains("Back to search results"), "Expected HTML to contain 'Back to search results'");
    }
}
