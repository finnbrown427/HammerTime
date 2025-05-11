package nz.ac.canterbury.seng302.homehelper.unit.controller;

import nz.ac.canterbury.seng302.homehelper.controller.DisplayRenovationsController;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.service.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

public class DisplayRenovationControllerTest {
    private static RenovationRecordService renovationRecordServiceSpy;
    private static DisplayRenovationsController displayRenovationsController;
    private static AccountService accountServiceSpy;
    private static DisplayRenovationsService displayRenovationsServiceSpy;
    private static TagService tagServiceSpy;
    private static final long accountId = 1L;

    @BeforeAll
    static void initMockControllers() {
        renovationRecordServiceSpy = Mockito.mock(RenovationRecordService.class);
        accountServiceSpy = Mockito.mock(AccountService.class);
        tagServiceSpy = Mockito.mock(TagService.class);

        displayRenovationsController = new DisplayRenovationsController(renovationRecordServiceSpy, accountServiceSpy, displayRenovationsServiceSpy, tagServiceSpy);
    }

    @Test
    void testAddTag_ValidNameAndLessThan5TagsExist_TagAdded() {
        Long id = 2L;
        String originalName = "House 2";
        Account mockAccount = Mockito.mock(Account.class);
        when(mockAccount.getId()).thenReturn(accountId);
        when(mockAccount.getRenovationRecords()).thenReturn(new ArrayList<>());
        RenovationRecord record = new RenovationRecord(originalName, "Old desc", new ArrayList<>(), mockAccount, null);
        record.setId(id);
        when(renovationRecordServiceSpy.getRenovationRecordById(id)).thenReturn(record);


        Long tagId = 1L;
        String tagName = "WOW";
        Tag tag = new Tag(tagName);
        tag.setId(tagId);
        when(tagServiceSpy.getTag(tagName)).thenReturn(tag);
        when(renovationRecordServiceSpy.addTagToRenovationRecord(id, tag)).thenReturn(true);
        ResponseEntity<String> response = displayRenovationsController.addTag(tagName,id);

        assertEquals(201, response.getStatusCode().value());
        assertEquals("Tag added successfully!", response.getBody());
    }

    @Test
    void testSearchResults_NotAuthenticated_RedirectsToLoginPage() {
        String searchTerm = "House";
        Model model = Mockito.mock(Model.class);
        String response = displayRenovationsController.showSearchResults(searchTerm, model);

        assertEquals("redirect:/login", response);
    }



}
