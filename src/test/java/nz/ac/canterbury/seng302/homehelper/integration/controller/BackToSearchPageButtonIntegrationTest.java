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



    private static final String CURRENT_USER_EMAIL = "imLoggedIn@me.com";
    private static final String CURRENT_USER_F_NAME = "Jane";
    private static final String CURRENT_USER_L_NAME = "Jobs";
    private static final String CURRENT_USER_USERNAME = "currentuser";

    private static final String OTHER_USER_EMAIL = "viewMyProfile@yo.com";
    private static final String OTHER_USER_F_NAME = "John";
    private static final String OTHER_USER_L_NAME = "Doe";
    private static final String OTHER_USER_USERNAME = "notme";

    private static final String RENOVATION_NAME = "House";
    private static final String RENOVATION_DESCRIPTION = "Living room renovation";
    private static final String ACCOUNT_EMAIL = "bob@email.com";
    private static final String ACCOUNT_FNAME = "bob";
    private static final String ACCOUNT_LNAME = "bobson";
    private static final String ACCOUNT_PASSWORD = "P4$$word";
    private static final String USERNAME = "spikyhair";
    private Account account;

    private Account currentAccount;
    private Account otherAccount;

    @AfterEach
    void tearDown() {
        renovationRecordRepository.deleteAll();
        accountRepository.deleteAll();
    }

    @BeforeEach
    void setUp() {
        currentAccount = new Account(CURRENT_USER_EMAIL, CURRENT_USER_F_NAME, CURRENT_USER_L_NAME, ACCOUNT_PASSWORD, CURRENT_USER_USERNAME);
        otherAccount = new Account(OTHER_USER_EMAIL, OTHER_USER_F_NAME, OTHER_USER_L_NAME, ACCOUNT_PASSWORD, OTHER_USER_USERNAME);
        otherAccount.setIsPrivate(false);

        accountRepository.save(currentAccount);
        accountRepository.save(otherAccount);

        currentAccount.setCreatedTimestamp(java.time.LocalDateTime.now());
        otherAccount.setCreatedTimestamp(java.time.LocalDateTime.now());


        when(accountService.getCurrentUserEmail()).thenReturn(CURRENT_USER_EMAIL);
        when(accountService.getAccountByEmail(CURRENT_USER_EMAIL)).thenReturn(currentAccount);
        when(accountService.getAccountById(otherAccount.getId())).thenReturn(otherAccount);
        when(accountService.isAlreadySubscribed(any(Account.class), any(Account.class))).thenReturn(false);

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

    @Test
    @WithMockUser(username = CURRENT_USER_EMAIL, roles = "CONFIRMED")
    void testSearchContextPersists_FromPublicProfileBackToSearch_QueryPersists() throws Exception {
        when(accountService.getCurrentUserEmail()).thenReturn(CURRENT_USER_EMAIL);
        when(accountService.getAccountByEmail(CURRENT_USER_EMAIL)).thenReturn(currentAccount);

        when(accountService.getPublicUsersByQueryPaged(eq("kitchens"), any(Pageable.class)))
                .thenReturn(Page.empty());

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("searchContext", Map.of(
                "query", "kitchens",
                "tags", "[carpentry]",
                "activeTab", "records",
                "parentPage", 3,
                "recordPage", 2,
                "recordPageSize", 5,
                "userPage", 1,
                "userPageSize", 10
        ));

        String profileContent = mockMvc.perform(get("/publicProfile/" + otherAccount.getId())
                        .param("fromPage", "search")
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("account"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        assertTrue(profileContent.contains("Back to Search"));
        assertTrue(profileContent.contains("query=kitchens"));
        assertTrue(profileContent.contains("recordPage=2"));
        assertTrue(profileContent.contains("userPage=1"));

        mockMvc.perform(get("/renovationSearchResultsPage")
                        .param("query", "kitchens")
                        .param("tags", "[carpentry]")
                        .param("activeTab", "records")
                        .param("parentPage", "3")
                        .param("recordPage", "2")
                        .param("recordPageSize", "5")
                        .param("userPage", "1")
                        .param("userPageSize", "10")
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(model().attribute("query", "kitchens"))
                .andExpect(model().attribute("parentPage", 3));
    }

}