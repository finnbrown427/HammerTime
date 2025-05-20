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
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

public class DisplayRenovationControllerTest {
    private static RenovationRecordService renovationRecordServiceSpy;
    private static DisplayRenovationsController displayRenovationsController;
    private static AccountService accountServiceSpy;
    private static DisplayRenovationsService displayRenovationsServiceSpy;
    private static TagService tagServiceSpy;
    private static TaskService taskServiceSpy;
    private static final long accountId = 1L;



    private static final String RENOVATION_NAME = "House 2";
    private static final String OLD_DESCRIPTION = "Old description";
    private static final String TAG_NAME = "WOW";
    private static final String INVALID_ONE_LETTER_TAGNAME = "w";
    private static final String TAG_NAME1 = "WOW1";
    private static final String TAG_NAME2 = "WOW2";
    private static final String TAG_NAME3 = "WOW3";
    private static final String TAG_NAME4 = "WOW4";
    private static final String TAG_NAME5 = "WOW5";
    private static final String SUCCESS_RESPONSE_MESSAGE = "Tag added successfully!";
    private static final String NON_SUCCESS_RESPONSE_MESSAGE = "Tags must contain letters";
    private static final String DUPLICATE_TAG_RESPONSE_MESSAGE = "Tags must be unique";
    private static final String TOO_MANY_TAGS_RESPONSE_MESSAGE = "You can only have 5 tags per renovation record";

    @BeforeAll
    static void initMockControllers() {
        renovationRecordServiceSpy = Mockito.mock(RenovationRecordService.class);
        accountServiceSpy = Mockito.mock(AccountService.class);
        tagServiceSpy = Mockito.mock(TagService.class);
        taskServiceSpy = Mockito.mock(TaskService.class);

        displayRenovationsController = new DisplayRenovationsController(renovationRecordServiceSpy, accountServiceSpy, displayRenovationsServiceSpy, tagServiceSpy, taskServiceSpy);
    }


    @Test
    void testAddTag_ValidNameAndLessThan5TagsExist_TagAdded() {
        Long id = 2L;
        Account mockAccount = Mockito.mock(Account.class);
        when(mockAccount.getId()).thenReturn(accountId);
        when(mockAccount.getRenovationRecords()).thenReturn(new ArrayList<>());
        RenovationRecord renoRecord = new RenovationRecord(RENOVATION_NAME, OLD_DESCRIPTION, new ArrayList<>(), mockAccount, null);
        renoRecord.setId(id);
        when(renovationRecordServiceSpy.getRenovationRecordById(id)).thenReturn(renoRecord);


        Long tagId = 1L;
        Tag tag = new Tag(TAG_NAME);
        tag.setId(tagId);
        when(tagServiceSpy.getTag(TAG_NAME)).thenReturn(tag);
        when(renovationRecordServiceSpy.addTagToRenovationRecord(id, tag)).thenReturn(true);
        ResponseEntity<String> response = displayRenovationsController.addTag(TAG_NAME, id);

        assertEquals(201, response.getStatusCode().value());
        assertEquals(SUCCESS_RESPONSE_MESSAGE, response.getBody());
    }

    @Test
    void testAddTag_ValidNameAnd5TagsExist_TagNotAdded() {
        Long id = 2L;
        List<Tag> tagArray = new ArrayList<>();
        tagArray.add(new Tag(TAG_NAME5));
        tagArray.add(new Tag(TAG_NAME1));
        tagArray.add(new Tag(TAG_NAME2));
        tagArray.add(new Tag(TAG_NAME3));
        tagArray.add(new Tag(TAG_NAME4));

        Account mockAccount = Mockito.mock(Account.class);
        when(mockAccount.getId()).thenReturn(accountId);
        when(mockAccount.getRenovationRecords()).thenReturn(new ArrayList<>());
        RenovationRecord renoRecord = new RenovationRecord(RENOVATION_NAME, OLD_DESCRIPTION, new ArrayList<>(), mockAccount, null);
        renoRecord.setId(id);
        renoRecord.setTags(tagArray);
        when(renovationRecordServiceSpy.getRenovationRecordById(id)).thenReturn(renoRecord);


        Long tagId = 1L;
        Tag tag = new Tag(TAG_NAME5);
        tag.setId(tagId);
        when(tagServiceSpy.getTag(TAG_NAME)).thenReturn(tag);
        when(renovationRecordServiceSpy.addTagToRenovationRecord(id, tag)).thenReturn(true);
        ResponseEntity<String> response = displayRenovationsController.addTag(TAG_NAME,id);

        assertEquals(400, response.getStatusCode().value());
        assertEquals(TOO_MANY_TAGS_RESPONSE_MESSAGE, response.getBody());
    }

    @Test
    void testAddTag_DuplicateName_TagNotAdded() {
        Long id = 2L;
        List<Tag> tagArray = new ArrayList<>();
        tagArray.add(new Tag(TAG_NAME));
        tagArray.add(new Tag(TAG_NAME1));
        tagArray.add(new Tag(TAG_NAME2));
        tagArray.add(new Tag(TAG_NAME3));

        Account mockAccount = Mockito.mock(Account.class);
        when(mockAccount.getId()).thenReturn(accountId);
        when(mockAccount.getRenovationRecords()).thenReturn(new ArrayList<>());
        RenovationRecord renoRecord = new RenovationRecord(RENOVATION_NAME, OLD_DESCRIPTION, new ArrayList<>(), mockAccount, null);
        renoRecord.setId(id);
        renoRecord.setTags(tagArray);
        when(renovationRecordServiceSpy.getRenovationRecordById(id)).thenReturn(renoRecord);

        Long tagId = 1L;
        Tag tag = new Tag(TAG_NAME);
        tag.setId(tagId);
        when(tagServiceSpy.getTag(TAG_NAME)).thenReturn(tag);
        when(renovationRecordServiceSpy.addTagToRenovationRecord(id, tag)).thenReturn(false);
        ResponseEntity<String> response = displayRenovationsController.addTag(TAG_NAME,id);

        assertEquals(406, response.getStatusCode().value());
        assertEquals(DUPLICATE_TAG_RESPONSE_MESSAGE, response.getBody());
    }

    @Test
    void testAddTag_InvalidNameWithOnlyOneLetter_TagNotAdded() {
        Long id = 2L;
        List<Tag> tagArray = new ArrayList<>();
        tagArray.add(new Tag(TAG_NAME));
        tagArray.add(new Tag(TAG_NAME1));
        tagArray.add(new Tag(TAG_NAME2));
        tagArray.add(new Tag(TAG_NAME3));

        Account mockAccount = Mockito.mock(Account.class);
        when(mockAccount.getId()).thenReturn(accountId);
        when(mockAccount.getRenovationRecords()).thenReturn(new ArrayList<>());
        RenovationRecord renoRecord = new RenovationRecord(RENOVATION_NAME, OLD_DESCRIPTION, new ArrayList<>(), mockAccount, null);
        renoRecord.setId(id);
        renoRecord.setTags(tagArray);
        when(renovationRecordServiceSpy.getRenovationRecordById(id)).thenReturn(renoRecord);

        Long tagId = 1L;
        Tag tag = new Tag(INVALID_ONE_LETTER_TAGNAME);
        tag.setId(tagId);
        when(tagServiceSpy.getTag(INVALID_ONE_LETTER_TAGNAME)).thenReturn(tag);
        when(renovationRecordServiceSpy.addTagToRenovationRecord(id, tag)).thenReturn(false);
        ResponseEntity<String> response = displayRenovationsController.addTag(INVALID_ONE_LETTER_TAGNAME,id);

        assertEquals(400, response.getStatusCode().value());
        assertEquals(NON_SUCCESS_RESPONSE_MESSAGE, response.getBody());
    }
}
