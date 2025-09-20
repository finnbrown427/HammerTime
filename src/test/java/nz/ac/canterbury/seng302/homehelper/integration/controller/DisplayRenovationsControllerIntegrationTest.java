package nz.ac.canterbury.seng302.homehelper.integration.controller;

import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TagRepository;
import nz.ac.canterbury.seng302.homehelper.service.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class DisplayRenovationsControllerIntegrationTest {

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

    @Autowired
    private TagRepository tagRepository;

    @Autowired
    private TagService tagService;

    private static final String VALID_TAG_NAME = "Lighting";
    private static final String INVALID_TAG_NAME = "h123!";
    private static final String RENOVATION_NAME = "House";
    private static final String VALID_QUERY = "House";
    private static final String RENOVATION_DESCRIPTION = "Living room renovation";
    private static final String ACCOUNT_EMAIL = "bob@email.com";
    private static final String ACCOUNT_EMAIL_2 = "joe@email.com";
    private static final String ACCOUNT_EMAIL_3 = "alice@email.com";
    private static final String ACCOUNT_EMAIL_4 = "charlie@email.com";
    private static final String ACCOUNT_EMAIL_5 = "diana@email.com";
    private static final String ACCOUNT_FNAME = "bob";
    private static final String ACCOUNT_FNAME_2 = "joe";
    private static final String ACCOUNT_FNAME_3 = "Alice";
    private static final String ACCOUNT_FNAME_4 = "Charlie";
    private static final String ACCOUNT_FNAME_5 = "Diana";
    private static final String ACCOUNT_LNAME = "bobson";
    private static final String ACCOUNT_LNAME_2 = "joeson";
    private static final String ACCOUNT_LNAME_3 = "Johnson";
    private static final String ACCOUNT_LNAME_4 = "Brown";
    private static final String ACCOUNT_LNAME_5 = "Wilson";
    private static final String ACCOUNT_PASSWORD = "P4$$word";
    private static final String USERNAME = "spikyhair";
    private static final String USERNAME_2 = "testerName";
    private static final String USERNAME_3 = "alicegamer";
    private static final String USERNAME_4 = "charlieawesome";
    private static final String USERNAME_5 = "dianaartist";
    private static final String EMPTY_QUERY = "";
    private static final String VALID_USERNAME_QUERY_2 = "a";
    private static final String INVALID_USERNAME_QUERY = "sixseven";

    private Account account;
    private Account account2;
    private Account account3;
    private Account account4;
    private Account account5;

    @AfterEach
    void tearDown() {
        renovationRecordRepository.deleteAll();
        accountRepository.deleteAll();
        tagRepository.deleteAll();
    }

    @BeforeEach
    void setUp() {
        account = new Account(ACCOUNT_EMAIL, ACCOUNT_FNAME, ACCOUNT_LNAME, ACCOUNT_PASSWORD, USERNAME);
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn(ACCOUNT_EMAIL);
        Mockito.when(accountService.getAccountByEmail(ACCOUNT_EMAIL)).thenReturn(account);
        Mockito.when(accountService.isUserLoggedIn()).thenReturn(true);
        Mockito.when(accountService.checkRenovationRecordBelongsToUser(Mockito.any(Account.class), Mockito.any(Long.class))).thenReturn(true);
        account2 = new Account(ACCOUNT_EMAIL_2, ACCOUNT_FNAME_2, ACCOUNT_LNAME_2, ACCOUNT_PASSWORD, USERNAME_2);
        accountRepository.save(account2);
        // Fixed: Return account2 for ACCOUNT_EMAIL_2, not ACCOUNT_EMAIL
        Mockito.when(accountService.getAccountByEmail(ACCOUNT_EMAIL_2)).thenReturn(account2);

        account3 = new Account(ACCOUNT_EMAIL_3, ACCOUNT_FNAME_3, ACCOUNT_LNAME_3, ACCOUNT_PASSWORD, USERNAME_3);
        account4 = new Account(ACCOUNT_EMAIL_4, ACCOUNT_FNAME_4, ACCOUNT_LNAME_4, ACCOUNT_PASSWORD, USERNAME_4);
        account5 = new Account(ACCOUNT_EMAIL_5, ACCOUNT_FNAME_5, ACCOUNT_LNAME_5, ACCOUNT_PASSWORD, USERNAME_5);
        accountRepository.save(account3);
        accountRepository.save(account4);
        accountRepository.save(account5);
    }

    @Test
    void testUpdateRenovationRecord_PublicCheckboxTicked_RecordUpdatedTrue() throws Exception {
        RenovationRecord renovationRecord = new RenovationRecord(RENOVATION_NAME, RENOVATION_DESCRIPTION, List.of(), account, List.of());
        renovationRecordRepository.save(renovationRecord);
        long renovationId = renovationRecord.getId();
        Assertions.assertEquals(false, renovationRecord.getIsPublic());

        mockMvc.perform(post("/editIsPublic")
                        .with(csrf())
                        .param("isPublic", "true")
                        .param("renovationId", String.valueOf(renovationId)));


        RenovationRecord updatedRenovationRecord = renovationRecordService.getRenovationRecordById(renovationId);
        Assertions.assertEquals(true, updatedRenovationRecord.getIsPublic());
    }

    @Test
    void testUpdateRenovationRecord_PublicCheckboxTicked_RecordUpdatedFalse() throws Exception {
        RenovationRecord renovationRecord = new RenovationRecord(RENOVATION_NAME, RENOVATION_DESCRIPTION, List.of(), account, List.of());
        renovationRecordRepository.save(renovationRecord);
        long renovationId = renovationRecord.getId();
        Assertions.assertEquals(false, renovationRecord.getIsPublic());

        mockMvc.perform(post("/editIsPublic")
                .with(csrf())
                .param("isPublic", "true")
                .param("renovationId", String.valueOf(renovationId)));

        RenovationRecord updatedRenovationRecord = renovationRecordService.getRenovationRecordById(renovationId);
        Assertions.assertEquals(true, updatedRenovationRecord.getIsPublic());

        mockMvc.perform(post("/editIsPublic")
                .with(csrf())
                .param("isPublic", "F")
                .param("renovationId", String.valueOf(renovationId)));

        RenovationRecord updatedRenovationRecordSecond = renovationRecordService.getRenovationRecordById(renovationId);
        Assertions.assertEquals(false, updatedRenovationRecordSecond.getIsPublic());
    }

    @Transactional
    @WithMockUser(username = "bob@email.com", roles = "CONFIRMED")
    @Test
    void testAddTagToRenovationRecord_ValidNameAndLessThan5Tags_TagAddedToUIAndDatabase() throws Exception {
        RenovationRecord renovationRecord = new RenovationRecord(RENOVATION_NAME, RENOVATION_DESCRIPTION, List.of(), account, List.of());
        account.setRenovationRecords(List.of(renovationRecord));
        renovationRecordRepository.save(renovationRecord);
        long renovationId = renovationRecord.getId();

        Mockito.when(accountService.checkRenovationRecordBelongsToUser(account, renovationId)).thenReturn(true);


        mockMvc.perform(post("/addTag")
                .with(csrf())
                .param("tagName", VALID_TAG_NAME)
                .param("renovationId", String.valueOf(renovationId)));

        Assertions.assertEquals(renovationRecord.getAccount().getId(), account.getId());

        //Confirm Tag is in the renovation record
        RenovationRecord updatedRenovationRecord = renovationRecordService.getRenovationRecordById(renovationId);
        Tag tagInRecord = updatedRenovationRecord.getTags().get(0);
        Assertions.assertEquals(VALID_TAG_NAME.toLowerCase(), tagInRecord.getName());

        //Confirm Tag has been saved to database
        Tag tagInDatabase = tagService.getAllTags().get(0);
        Assertions.assertEquals(VALID_TAG_NAME.toLowerCase(), tagInDatabase.getName());

        Long tagId = tagInDatabase.getId();
        String htmlTagId = "tag-" + tagId.toString();

        MvcResult mvcResult =  mockMvc.perform(get("/" + renovationId + "/renovationDetails").with(csrf())
                        .with(user(ACCOUNT_EMAIL).roles("CONFIRMED")))
                .andExpect(status().isOk())
                .andReturn();

        String html = mvcResult.getResponse().getContentAsString();
        assertTrue(html.contains(htmlTagId));

    }

    @Test
    @Transactional
    @WithMockUser(username = "bob@email.com", roles = "CONFIRMED")
    void testRemoveTagFromRenovationRecord_RenovationRecordOwnsTag_TagRemovedFromRecord() throws Exception {
        RenovationRecord renovationRecord = new RenovationRecord(RENOVATION_NAME, RENOVATION_DESCRIPTION, new ArrayList<>(), account, null);
        Tag tag = new Tag(VALID_TAG_NAME);
        tag.addRenovationRecord(renovationRecord);
        renovationRecord.setTags(List.of(tag));

        tagService.saveTag(tag);
        renovationRecordRepository.save(renovationRecord);

        mockMvc.perform(post("/removeTag")
                        .with(csrf())
                        .param("tagId", String.valueOf(tag.getId()))
                        .param("renovationId", String.valueOf(renovationRecord.getId())))
                .andExpect(status().isOk())
                .andExpect(content().string("Tag removed successfully!"));

        RenovationRecord updatedRecord = renovationRecordService.getRenovationRecordById(renovationRecord.getId());
        assertTrue(updatedRecord.getTags().isEmpty());
    }

    @Test
    @Transactional
    @WithMockUser(username = "bob@email.com", roles = "CONFIRMED")
    void testRemoveTagFromRenovationRecord_RenovationRecordDoesNotOwnTag_NoChange() throws Exception {
        RenovationRecord renovationRecord = new RenovationRecord(RENOVATION_NAME, RENOVATION_DESCRIPTION, new ArrayList<>(), account, null);
        Tag tag = new Tag(VALID_TAG_NAME);
        tag.addRenovationRecord(renovationRecord);
        renovationRecord.setTags(List.of(tag));

        tagService.saveTag(tag);
        renovationRecordRepository.save(renovationRecord);

        int tagNotOwnedId = 10000;

        mockMvc.perform(post("/removeTag")
                        .with(csrf())
                        .param("tagId", String.valueOf(tagNotOwnedId))
                        .param("renovationId", String.valueOf(renovationRecord.getId())))
                .andExpect(status().isOk())
                .andExpect(content().string("Tag removed successfully!"));

        RenovationRecord updatedRecord = renovationRecordService.getRenovationRecordById(renovationRecord.getId());
        assertEquals(1, updatedRecord.getTags().size());
    }

    @Transactional
    @WithMockUser(username = "bob@email.com", roles = "CONFIRMED")
    @Test
    void testAddTagToRenovationRecord_InvalidName_TagNotAdded() throws Exception {
        RenovationRecord renovationRecord = new RenovationRecord(RENOVATION_NAME, RENOVATION_DESCRIPTION, new ArrayList<>(), account, null);
        renovationRecordRepository.save(renovationRecord);
        long renovationId = renovationRecord.getId();

        mockMvc.perform(post("/addTag")
                        .with(csrf())
                        .param("tagName", INVALID_TAG_NAME)
                        .param("renovationId", String.valueOf(renovationId)))
                .andExpect(status().isBadRequest());

        // Confirm tag hasn't been added to the reno record
        RenovationRecord updatedRenovationRecord = renovationRecordService.getRenovationRecordById(renovationId);
        Assertions.assertTrue(updatedRenovationRecord.getTags().isEmpty());

        // Confirm tag database is still empty
        Assertions.assertTrue(tagService.getAllTags().isEmpty());
    }

    @Transactional
    @WithMockUser(username = "bob@email.com", roles = "CONFIRMED")
    @Test
    void testAddTagToRenovationRecord_alreadyHas5Tags_TagNotAdded() throws Exception {
        // Create 5 existing tags
        List<Tag> existingTags = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            Tag tag = new Tag("Tag" + i);
            tagService.saveTag(tag);
            existingTags.add(tag);
        }

        RenovationRecord renovationRecord = new RenovationRecord(RENOVATION_NAME, RENOVATION_DESCRIPTION, List.of(), account, List.of());
        existingTags.forEach(renovationRecord::addTag);

        renovationRecordRepository.save(renovationRecord);
        long renovationId = renovationRecord.getId();

        // Try to add a 6th tag
        mockMvc.perform(post("/addTag")
                        .with(csrf())
                        .param("tagName", VALID_TAG_NAME)
                        .param("renovationId", String.valueOf(renovationId)))
                .andExpect(status().isBadRequest());

        // Confirm only the original 5 tags remain
        RenovationRecord updatedRenovationRecord = renovationRecordService.getRenovationRecordById(renovationId);
        Assertions.assertEquals(5, updatedRenovationRecord.getTags().size());

        // Confirm "ExtraTag" is not in the database
        boolean extraTagExists = tagService.getAllTags().stream()
                .anyMatch(tag -> "ExtraTag".equals(tag.getName()));
        Assertions.assertFalse(extraTagExists);
    }


    @Test
    @WithMockUser(username = "bob@email.com", roles = "CONFIRMED")
    void testSearchRenovationRecords_SearchStringPresent_SearchPageShown() throws Exception {
        String searchTerm = "test";

        mockMvc.perform(get("/renovationSearchResultsPage")
                        .param("query", searchTerm))
                .andExpect(status().isOk())
                .andExpect(view().name("renovationSearchResultsPage"))
                .andExpect(model().attributeExists("records"))
                .andExpect(model().attribute("query", searchTerm));
    }

    @Test
    @WithMockUser(username = "bob@email.com", roles = "CONFIRMED")
    void testSearchRenovationRecords_SearchStringEmpty_SearchPageShown() throws Exception {
        String searchTerm = ""; // when the user presses enter or search with no input

        mockMvc.perform(get("/renovationSearchResultsPage")
                        .param("query", searchTerm))
                .andExpect(status().isOk())
                .andExpect(view().name("renovationSearchResultsPage"))
                .andExpect(model().attributeExists("records"))
                .andExpect(model().attribute("query", searchTerm));
    }

    @Test
    @WithMockUser(username = "bob@email.com", roles = "CONFIRMED")
    public void testSearchRenovationRecordsByQuery_RenovationsMatchQuery_ReturnsMatchingResults() {
        Long accountId = account.getId();

        RenovationRecord record1 = new RenovationRecord("Bathroom Reno", "Tile and plumbing", new ArrayList<>(), account, null);
        RenovationRecord record2 = new RenovationRecord("Public Kitchen Reno", "New cabinets and tile", new ArrayList<>(), account, null);
        record2.setIsPublic(true);
        RenovationRecord record3 = new RenovationRecord("Garage", "Paint job", new ArrayList<>(), account, null);
        renovationRecordRepository.save(record1);
        renovationRecordRepository.save(record2);
        renovationRecordRepository.save(record3);
        List<RenovationRecord> results = renovationRecordService.searchMyRenovationRecords(accountId, "tile");
        List<String> names = results.stream()
                .map(RenovationRecord::getName)
                .toList();
        assertEquals(2, results.size());
        assertTrue(names.contains("Bathroom Reno"));
        assertTrue(names.contains("Public Kitchen Reno"));
        assertFalse(names.contains("Garage"));
    }

    @Test
    @Transactional
    @WithMockUser(username = "bob@email.com", roles = "CONFIRMED")
    void testSearchRenovationRecordsByQueryAndTags_RenovationsMatchQueryAndTags_ReturnsMatchingResults() throws Exception {
        List<Tag> existingTags = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            Tag tag = new Tag(VALID_TAG_NAME + i);
            tagService.saveTag(tag);
            existingTags.add(tag);
        }

        RenovationRecord renovationRecord = new RenovationRecord(RENOVATION_NAME, RENOVATION_DESCRIPTION, List.of(), account, List.of());
        existingTags.forEach(renovationRecord::addTag);
        renovationRecordRepository.save(renovationRecord);

        String tag1Name = existingTags.getFirst().getName();

        assertEquals(5, renovationRecord.getTags().size());
        assertEquals(tag1Name, renovationRecord.getTags().getFirst().getName());

        renovationRecord.setIsPublic(true);

        MvcResult result = mockMvc.perform(get("/renovationSearchResultsPage")
                        .param("query", VALID_QUERY)
                        .param("tags", tag1Name))
                .andExpect(status().isOk())
                .andExpect(view().name("renovationSearchResultsPage"))
                .andExpect(model().attributeExists("records"))
                .andExpect(model().attribute("tags", List.of(tag1Name)))
                .andReturn();

        Page<RenovationRecord> retrievedRecordsPage =
                (Page<RenovationRecord>) result.getModelAndView().getModel().get("records");

        List<RenovationRecord> retrievedRecords = retrievedRecordsPage.getContent();

        List<String> names = retrievedRecords.stream()
                .map(RenovationRecord::getName)
                .toList();

        assertEquals(1, retrievedRecords.size());
        assertTrue(names.contains(RENOVATION_NAME));
        assertFalse(names.contains("Garage"));
    }

    @Test
    @Transactional
    @WithMockUser(username = "bob@email.com", roles = "CONFIRMED")
    void testSearchRenovationRecordsByQueryAndTags_RenovationsMatchEmptyQueryAndTag_ReturnsMatchingResults() throws Exception {
        List<Tag> existingTags = new ArrayList<>();
        Tag tag = new Tag(VALID_TAG_NAME);
        tagService.saveTag(tag);
        existingTags.add(tag);


        RenovationRecord renovationRecord = new RenovationRecord(RENOVATION_NAME, RENOVATION_DESCRIPTION, List.of(), account, List.of());
        existingTags.forEach(renovationRecord::addTag);
        renovationRecordRepository.save(renovationRecord);

        String tag1Name = existingTags.getFirst().getName();

        assertEquals(1, renovationRecord.getTags().size());
        assertEquals(tag1Name, renovationRecord.getTags().getFirst().getName());

        renovationRecord.setIsPublic(true);

        MvcResult result = mockMvc.perform(get("/renovationSearchResultsPage")
                        .param("query", EMPTY_QUERY)
                        .param("tags", tag1Name))
                .andExpect(status().isOk())
                .andExpect(view().name("renovationSearchResultsPage"))
                .andExpect(model().attributeExists("records"))
                .andExpect(model().attribute("tags", List.of(tag1Name)))
                .andReturn();

        Page<RenovationRecord> retrievedRecordsPage =
                (Page<RenovationRecord>) result.getModelAndView().getModel().get("records");

        List<RenovationRecord> retrievedRecords = retrievedRecordsPage.getContent();

        List<String> names = retrievedRecords.stream()
                .map(RenovationRecord::getName)
                .toList();

        assertEquals(1, retrievedRecords.size());
        assertTrue(names.contains(RENOVATION_NAME));
        assertFalse(names.contains("Garage"));
    }

    @Test
    @Transactional
    @WithMockUser(username = "bob@email.com", roles = "CONFIRMED")
    void testSearchRenovationRecordsByQueryAndTags_TagDoesntExist_ReturnsNothing() throws Exception {

        RenovationRecord renovationRecord = new RenovationRecord(RENOVATION_NAME, RENOVATION_DESCRIPTION, List.of(), account, List.of());
        renovationRecordRepository.save(renovationRecord);

        renovationRecord.setIsPublic(true);

        MvcResult result = mockMvc.perform(get("/renovationSearchResultsPage")
                        .param("query", EMPTY_QUERY)
                        .param("tags", VALID_TAG_NAME))
                .andExpect(status().isOk())
                .andExpect(view().name("renovationSearchResultsPage"))
                .andExpect(model().attributeExists("records"))
                .andExpect(model().attribute("tags", List.of(VALID_TAG_NAME)))
                .andReturn();

        Page<RenovationRecord> retrievedRecordsPage =
                (Page<RenovationRecord>) result.getModelAndView().getModel().get("records");

        List<RenovationRecord> retrievedRecords = retrievedRecordsPage.getContent();

        assertEquals(0, retrievedRecords.size());
    }

    @Test
    @Transactional
    @WithMockUser(username = "sarah@email.com", roles = "CONFIRMED")
    void testSearchOthersPublicRenovationRecordsByQueryAndTags_RenovationsMatchQueryAndTags_ReturnsMatchingResults() throws Exception {
        List<Tag> existingTags = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            Tag tag = new Tag(VALID_TAG_NAME + i);
            tagService.saveTag(tag);
            existingTags.add(tag);
        }

        RenovationRecord renovationRecord = new RenovationRecord(RENOVATION_NAME, RENOVATION_DESCRIPTION, List.of(), account, List.of());
        existingTags.forEach(renovationRecord::addTag);
        renovationRecordRepository.save(renovationRecord);

        String tag1Name = existingTags.getFirst().getName();

        assertEquals(5, renovationRecord.getTags().size());
        assertEquals(tag1Name, renovationRecord.getTags().getFirst().getName());

        renovationRecord.setIsPublic(true);

        MvcResult result = mockMvc.perform(get("/renovationSearchResultsPage")
                        .param("query", VALID_QUERY)
                        .param("tags", tag1Name))
                .andExpect(status().isOk())
                .andExpect(view().name("renovationSearchResultsPage"))
                .andExpect(model().attributeExists("records"))
                .andExpect(model().attribute("tags", List.of(tag1Name)))
                .andReturn();

        Page<RenovationRecord> retrievedRecordsPage =
                (Page<RenovationRecord>) result.getModelAndView().getModel().get("records");

        List<RenovationRecord> retrievedRecords = retrievedRecordsPage.getContent();

        List<String> names = retrievedRecords.stream()
                .map(RenovationRecord::getName)
                .toList();

        assertEquals(1, retrievedRecords.size());
        assertTrue(names.contains(RENOVATION_NAME));
        assertFalse(names.contains("Garage"));
    }

    @Test
    @Transactional
    @WithMockUser(username = "bob@email.com", roles = "CONFIRMED")
    void testSearchOwnedPrivateRenovationRecordsByQueryAndTags_RenovationsMatchQueryAndTags_ReturnsMatchingResults() throws Exception {
        List<Tag> existingTags = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            Tag tag = new Tag(VALID_TAG_NAME + i);
            tag = tagService.saveTag(tag);
            existingTags.add(tag);
        }

        RenovationRecord renovationRecord = new RenovationRecord(RENOVATION_NAME, RENOVATION_DESCRIPTION, List.of(), account, List.of());
        for (Tag tag : existingTags) {
            renovationRecord.addTag(tag);
        }

        renovationRecord = renovationRecordRepository.save(renovationRecord);
        String tag1Name = existingTags.get(0).getName();

        assertEquals(5, renovationRecord.getTags().size());
        assertEquals(tag1Name, renovationRecord.getTags().get(0).getName());

        // This is a private renovation record owned by the user, so it should be found in search
        MvcResult result = mockMvc.perform(get("/renovationSearchResultsPage")
                        .param("query", VALID_QUERY)
                        .param("tags", tag1Name))
                .andExpect(status().isOk())
                .andExpect(view().name("renovationSearchResultsPage"))
                .andExpect(model().attributeExists("records"))
                .andExpect(model().attribute("tags", List.of(tag1Name)))
                .andReturn();

        Page<RenovationRecord> retrievedRecordsPage =
                (Page<RenovationRecord>) result.getModelAndView().getModel().get("records");

        List<RenovationRecord> retrievedRecords = retrievedRecordsPage.getContent();

        List<String> names = retrievedRecords.stream()
                .map(RenovationRecord::getName)
                .toList();

        assertEquals(1, retrievedRecords.size());
        assertTrue(names.contains(RENOVATION_NAME));
        assertFalse(names.contains("Garage"));
    }

    @Test
    void testSearchUsersByQuery_UsersMatchQuery_ReturnsMatchingResults() {
        // Make sure the accounts are public so they can be found by the search
        account.setIsPrivate(false);
        account2.setIsPrivate(false);
        accountRepository.save(account);
        accountRepository.save(account2);

        List<Account> accounts = accountRepository.findPublicUsersByQuery(VALID_USERNAME_QUERY_2);

        List<String> usernames = new ArrayList<>(accounts.stream()
                .map(Account::getUsername)
                .toList());
        assertEquals(2, accounts.size());
        assertTrue(usernames.contains("spikyhair"));
        assertTrue(usernames.contains("testerName"));
        usernames.sort(String::compareTo);
        assertEquals("spikyhair", usernames.get(0));
        assertEquals("testerName", usernames.get(1));
    }

    @Test
    void testSearchUsersByQuery_UsersDoNotMatchQuery_ReturnsNoResults() {
        // Make sure the accounts are public so they can be found by the search
        account.setIsPrivate(false);
        account2.setIsPrivate(false);
        accountRepository.save(account);
        accountRepository.save(account2);

        List<Account> accounts = accountRepository.findPublicUsersByQuery(INVALID_USERNAME_QUERY);

        assertEquals(0, accounts.size());
    }

    @Test
    void testSearchUsersByQuery_PrivateAndPublicAccountsExist_OnlyPublicAccountsAreReturned() {
        account.setIsPrivate(false);
        Account publicAccount = accountRepository.save(account);
        account2.setIsPrivate(true);
        Account privateAccount = accountRepository.save(account2);

        accountRepository.save(publicAccount);
        accountRepository.save(privateAccount);

        List<Account> accounts = accountRepository.findPublicUsersByQuery(EMPTY_QUERY);

        List<String> usernames = accounts.stream()
                .map(Account::getUsername)
                .toList();

        assertTrue(usernames.contains(USERNAME));
        assertFalse(usernames.contains(USERNAME_2));
        assertEquals(1, accounts.size());
    }

    @Test
    @Transactional
    @WithMockUser(username = "bob@email.com", roles = "CONFIRMED")
    void testSearchUsersByQuery_PrivateAndPublicAccountsExist_MvcOnlyPublicAccountsAreReturned() throws Exception {
        // Test nonfuntional returns 0 for paged users when should be 3
        account.setIsPrivate(false);
        account2.setIsPrivate(true);
        account3.setIsPrivate(false);
        account4.setIsPrivate(false);
        account5.setIsPrivate(true);
        // Bob, Alice and Charlie are public, Joe and Diana are private
        accountRepository.save(account);
        accountRepository.save(account2);
        accountRepository.save(account3);
        accountRepository.save(account4);
        accountRepository.save(account5);

        MvcResult result = mockMvc.perform(get("/renovationSearchResultsPage")
                        .param("query", EMPTY_QUERY))
                .andExpect(status().isOk())
                .andExpect(view().name("renovationSearchResultsPage"))
                .andExpect(model().attributeExists("pagedUsers"))
                .andReturn();

        @SuppressWarnings("unchecked")
        Page<Account> pagedUsers = (Page<Account>) result.getModelAndView().getModel().get("pagedUsers");
        List<Account> accounts = pagedUsers.getContent();

        List<String> usernames = accounts.stream()
                .map(Account::getUsername)
                .toList();

        assertEquals(3, accounts.size());
        assertTrue(usernames.contains(USERNAME));
        assertTrue(usernames.contains(USERNAME_3));
        assertTrue(usernames.contains(USERNAME_4));
        assertFalse(usernames.contains(USERNAME_2));
        assertFalse(usernames.contains(USERNAME_5));

        // alphabetical ordering
        assertEquals(USERNAME_3, usernames.get(0));
        assertEquals(USERNAME_4, usernames.get(1));
        assertEquals(USERNAME, usernames.get(2));
    }
}
