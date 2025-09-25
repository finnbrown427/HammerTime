package nz.ac.canterbury.seng302.homehelper.unit.controller;

import nz.ac.canterbury.seng302.homehelper.controller.DisplayRenovationsController;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.service.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class DisplayRenovationControllerTest {
    private static RenovationRecordService renovationRecordServiceSpy;
    private static DisplayRenovationsController displayRenovationsController;
    private static AccountService accountServiceSpy;
    private static DisplayRenovationsService displayRenovationsServiceSpy;
    private static AuthenticationService authenticationServiceMock;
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
        renovationRecordServiceSpy   = Mockito.mock(RenovationRecordService.class);
        accountServiceSpy            = Mockito.mock(AccountService.class);
        tagServiceSpy                = Mockito.mock(TagService.class);
        taskServiceSpy               = Mockito.mock(TaskService.class);
        displayRenovationsServiceSpy = Mockito.mock(DisplayRenovationsService.class);
        authenticationServiceMock    = Mockito.mock(AuthenticationService.class);   // ✅ create mock


        displayRenovationsController = new DisplayRenovationsController(
                renovationRecordServiceSpy,
                accountServiceSpy,
                displayRenovationsServiceSpy,
                tagServiceSpy,
                taskServiceSpy
        );
        ReflectionTestUtils.setField(
                displayRenovationsController, "authenticationService", authenticationServiceMock);
    }

    @org.junit.jupiter.api.AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }


    @Test
    void testAddTag_ValidNameAndLessThan5TagsExist_TagAdded() {
        Long id = 2L;
        Account mockAccount = mock(Account.class);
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

        Account mockAccount = mock(Account.class);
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

        Account mockAccount = mock(Account.class);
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

        Account mockAccount = mock(Account.class);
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


    @Test
    void showSearchResults_happyPath_populatesModelAndSessionAndRendersTemplate() {
        when(authenticationServiceMock.checkUserAuthAndRole(
                any(Authentication.class),
                eq("ROLE_CONFIRMED")
        )).thenReturn(true);

        // Authenticated user with ROLE_CONFIRMED
        var auth = new UsernamePasswordAuthenticationToken(
                "user@example.com",
                "pw",
                List.of(new SimpleGrantedAuthority("ROLE_CONFIRMED"))
        );
        SecurityContextHolder.getContext().setAuthentication(auth);

        // User inputs
        String query = "kitchen";
        List<String> tags = List.of("modern", "2024");
        int recordPage = 2, recordPageSize = 9, userPage = 3, userPageSize = 12, parentPage = 5;
        String activeTab = "users";

        Account acc = mock(Account.class);
        when(accountServiceSpy.getCurrentUserEmail()).thenReturn("user@example.com");
        when(accountServiceSpy.getAccountByEmail("user@example.com")).thenReturn(acc);
        when(acc.getId()).thenReturn(accountId);

        Account renoOwner = new Account("bob@example.com","bob","example","P$$$word","bobbio");

        // Make some fake data
        var recordList = List.of(
                new RenovationRecord("Mansion","wdwd",null, renoOwner, null),
                new RenovationRecord("Mansion","wdwd",null, renoOwner, null));
        Page<RenovationRecord> recordPageResult = new PageImpl<>(recordList, PageRequest.of(recordPage - 1, recordPageSize), 22);

        var paginationResult = new DisplayRenovationsService.PaginationResult(
                recordPage, userPage, recordPageSize, userPageSize, recordPageResult
        );
        when(displayRenovationsServiceSpy.paginateRenovations(
                accountId, query, tags, recordPage, recordPageSize, userPage, userPageSize
        )).thenReturn(paginationResult);

        Page<Account> usersPage = new PageImpl<>(List.of(new Account("bob@example.com","bob","example","P$$$word","bobbio")
                , new Account("jane@example.com","jane","bingo","P$$$word","bingolingo")), PageRequest.of(userPage - 1, userPageSize), 37);
        when(displayRenovationsServiceSpy.getUsersPageResult(query, userPage, userPageSize))
                .thenReturn(usersPage);

        // Mock service building urls
        var enc = new DisplayRenovationsService.EncodedQueryAndTags("kitchen", "&tags=modern&tags=2024");
        when(displayRenovationsServiceSpy.encodeQueryAndBuildTagsPart(query, tags)).thenReturn(enc);

        when(displayRenovationsServiceSpy.buildRecordBaseUrl(
                enc.encodedQuery(), enc.tagsPart(), userPage, userPageSize, parentPage
        )).thenReturn("/renovationSearchResultsPage?record=base");

        when(displayRenovationsServiceSpy.buildUsersBaseUrl(
                enc.encodedQuery(), enc.tagsPart(), recordPage, recordPageSize, parentPage
        )).thenReturn("/renovationSearchResultsPage?users=base");

        Model model = new ConcurrentModel();
        MockHttpSession session = new MockHttpSession();

        String view = displayRenovationsController.showSearchResults(
                query, tags,
                recordPage, recordPageSize,
                userPage, userPageSize,
                activeTab, parentPage,
                session, model
        );

        assertEquals("renovationSearchResultsPage", view);

        verify(displayRenovationsServiceSpy).calculateRenovationRecordPagination(
                eq(model), eq(recordPageResult), eq("/renovationSearchResultsPage?record=base")
        );

        // Assert all model attributes are as expected

        assertEquals(true, model.getAttribute("isSearching"));
        assertEquals(query, model.getAttribute("query"));
        assertEquals(tags, model.getAttribute("tags"));
        assertEquals(activeTab, model.getAttribute("activeTab"));

        assertSame(recordPageResult, model.getAttribute("records"));
        assertEquals(recordPage, model.getAttribute("recordCurrentPage"));
        assertEquals(Math.max(recordPageResult.getTotalPages(), 1), model.getAttribute("recordTotalPages"));
        assertEquals("/renovationSearchResultsPage?record=base", model.getAttribute("recordBaseUrl"));

        assertSame(usersPage, model.getAttribute("pagedUsers"));
        assertEquals(userPage, model.getAttribute("usersCurrentPage"));
        assertEquals(Math.max(usersPage.getTotalPages(), 1), model.getAttribute("usersTotalPages"));
        assertEquals("/renovationSearchResultsPage?users=base", model.getAttribute("usersBaseUrl"));

        assertEquals(recordPageSize, model.getAttribute("recordPageSize"));
        assertEquals(userPageSize, model.getAttribute("userPageSize"));
        assertEquals(parentPage, model.getAttribute("parentPage"));

        @SuppressWarnings("unchecked")
        Map<String, Object> ctx = (Map<String, Object>) session.getAttribute("searchContext");
        assertNotNull(ctx);
        assertEquals(query, ctx.get("query"));
        assertEquals(tags, ctx.get("tags"));
        assertEquals("users", ctx.get("activeTab"));
        assertEquals(parentPage, ctx.get("parentPage"));
        assertEquals(recordPage, ctx.get("recordPage"));
        assertEquals(recordPageSize, ctx.get("recordPageSize"));
        assertEquals(userPage, ctx.get("userPage"));
        assertEquals(userPageSize, ctx.get("userPageSize"));
    }

    @Test
    void showSearchResults_unauthenticated_redirectsToLogin() {
        var auth = new UsernamePasswordAuthenticationToken("anon", "pw");
        SecurityContextHolder.getContext().setAuthentication(auth);

        Model model = new ConcurrentModel();
        MockHttpSession session = new MockHttpSession();

        String view = displayRenovationsController.showSearchResults(
                "", null, 1, 9, 1, 12, "renovations", 1, session, model
        );

        assertEquals("redirect:/login", view);
        verifyNoInteractions(displayRenovationsServiceSpy);
        verifyNoInteractions(accountServiceSpy);
    }


}
