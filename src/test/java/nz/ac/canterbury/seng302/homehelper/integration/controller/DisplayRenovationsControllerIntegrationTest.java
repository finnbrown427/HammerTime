package nz.ac.canterbury.seng302.homehelper.integration.controller;

import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TagRepository;
import nz.ac.canterbury.seng302.homehelper.service.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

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

    @AfterEach
    void tearDown() {
        renovationRecordRepository.deleteAll();
        accountRepository.deleteAll();
        tagRepository.deleteAll();
    }

    @Test
    void testUpdateRenovationRecord_PublicCheckboxTicked_RecordUpdatedTrue() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        RenovationRecord renovationRecord = new RenovationRecord("John", "Living room renovation", List.of(), account, List.of());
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
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        RenovationRecord renovationRecord = new RenovationRecord("John", "Living room renovation", List.of(), account, List.of());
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
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        RenovationRecord renovationRecord = new RenovationRecord("John", "Living room renovation", List.of(), account, List.of());
        account.setRenovationRecords(List.of(renovationRecord));
        renovationRecordRepository.save(renovationRecord);
        long renovationId = renovationRecord.getId();

        Mockito.when(accountService.checkRenovationRecordBelongsToUser(account, renovationId)).thenReturn(true);

        String tagName = "testTag";

        mockMvc.perform(post("/addTag")
                .with(csrf())
                .param("tagName", tagName)
                .param("renovationId", String.valueOf(renovationId)));

        Assertions.assertEquals(renovationRecord.getAccount().getId(), account.getId());

        //Confirm Tag is in the renovation record
        RenovationRecord updatedRenovationRecord = renovationRecordService.getRenovationRecordById(renovationId);
        Tag tagInRecord = updatedRenovationRecord.getTags().get(0);
        Assertions.assertEquals(tagName, tagInRecord.getName());

        //Confirm Tag has been saved to database
        Tag tagInDatabase = tagService.getAllTags().get(0);
        Assertions.assertEquals(tagName, tagInDatabase.getName());

        Long tagId = tagInDatabase.getId();
        String htmlTagId = "tag-" + tagId.toString();

        MvcResult mvcResult =  mockMvc.perform(get("/" + renovationId + "/renovationDetails").with(csrf())
                        .with(user("bob@email.com").roles("CONFIRMED")))
                .andExpect(status().isOk())
                .andReturn();

        String html = mvcResult.getResponse().getContentAsString();
        assertTrue(html.contains(htmlTagId));

    }

    @Test
    @Transactional
    @WithMockUser(username = "bob@email.com", roles = "CONFIRMED")
    void testRemoveTagFromRenovationRecord_RenovationRecordOwnsTag_TagRemovedFromRecord() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        RenovationRecord renovationRecord = new RenovationRecord("TestRenoRecord", "OldDescription", new ArrayList<>(), account, null);
        Tag tag = new Tag("TestTag");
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
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        RenovationRecord renovationRecord = new RenovationRecord("TestRenoRecord", "OldDescription", new ArrayList<>(), account, null);
        Tag tag = new Tag("TestTag");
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

    @Test
    @WithMockUser(username = "bob@email.com", roles = "CONFIRMED")
    void testSearchRenovationRecords_SearchStringPresent_SearchPageShown() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);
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
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);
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
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);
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

}
