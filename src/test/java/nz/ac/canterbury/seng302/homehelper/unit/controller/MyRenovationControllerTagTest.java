package nz.ac.canterbury.seng302.homehelper.unit.controller;

import nz.ac.canterbury.seng302.homehelper.controller.MyRenovationsController;
import nz.ac.canterbury.seng302.homehelper.controller.RenovationFormController;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.service.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

public class MyRenovationControllerTagTest {
    private static RenovationRecordService renovationRecordServiceSpy;
    private static MyRenovationsController myRenovationsController;
    private static AccountService accountServiceSpy;
    private static TagService tagServiceSpy;
    private static final long accountId = 1L;

    @BeforeAll
    static void initMockControllers() {
        renovationRecordServiceSpy = Mockito.mock(RenovationRecordService.class);
        accountServiceSpy = Mockito.mock(AccountService.class);
        tagServiceSpy = Mockito.mock(TagService.class);

        myRenovationsController = new MyRenovationsController(renovationRecordServiceSpy, accountServiceSpy, tagServiceSpy);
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

        String tagName = "WOW";
        ResponseEntity<String> response = myRenovationsController.addTag(tagName,id);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("Tag added successfully!", response.getBody());
        assertEquals(tagName, record.getTags().get(0).getName());
    }
}
