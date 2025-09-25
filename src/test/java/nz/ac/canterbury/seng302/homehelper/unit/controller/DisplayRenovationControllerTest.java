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

    private static final String ROLE_CONFIRMED = "ROLE_CONFIRMED";

    private static final String EMAIL_USER = "user@example.com";
    private static final String USER_PASSWORD = "pw";

    private static final String QUERY = "kitchen";
    private static final String TAG_1 = "modern";
    private static final String TAG_2 = "2024";
    private static final List<String> TAGS = List.of(TAG_1, TAG_2);

    private static final String ACTIVE_TAB_USERS = "users";

    private static final String VIEW_RENOVATION_RESULTS = "renovationSearchResultsPage";

    private static final String RENO_OWNER_EMAIL = "bob@example.com";
    private static final String RENO_OWNER_FIRST = "bob";
    private static final String RENO_OWNER_LAST = "example";
    private static final String RENO_OWNER_PASSWORD = "P$$$word";
    private static final String RENO_OWNER_USERNAME = "bobbio";

    private static final String JANE_EMAIL = "jane@example.com";
    private static final String JANE_FIRST = "jane";
    private static final String JANE_LAST = "bingo";
    private static final String JANE_PASSWORD = "P$$$word";
    private static final String JANE_USERNAME = "bingolingo";

    private static final int TOTAL_RECORDS = 22;
    private static final int TOTAL_USERS = 37;

    private static final String ENCODED_QUERY = "kitchen";
    private static final String ENCODED_TAGS_PART = "&tags=" + TAG_1 + "&tags=" + TAG_2;

    private static final String RECORD_BASE_URL = "/renovationSearchResultsPage?record=base";
    private static final String USERS_BASE_URL  = "/renovationSearchResultsPage?users=base";

    private static final String ATTR_IS_SEARCHING = "isSearching";
    private static final String ATTR_QUERY = "query";
    private static final String ATTR_TAGS = "tags";
    private static final String ATTR_ACTIVE_TAB = "activeTab";

    private static final String ATTR_RECORDS = "records";
    private static final String ATTR_RECORD_CURRENT_PAGE = "recordCurrentPage";
    private static final String ATTR_RECORD_TOTAL_PAGES = "recordTotalPages";
    private static final String ATTR_RECORD_BASE_URL = "recordBaseUrl";

    private static final String ATTR_PAGED_USERS = "pagedUsers";
    private static final String ATTR_USERS_CURRENT_PAGE = "usersCurrentPage";
    private static final String ATTR_USERS_TOTAL_PAGES = "usersTotalPages";
    private static final String ATTR_USERS_BASE_URL = "usersBaseUrl";

    private static final String ATTR_RECORD_PAGE_SIZE = "recordPageSize";
    private static final String ATTR_USER_PAGE_SIZE = "userPageSize";
    private static final String ATTR_PARENT_PAGE = "parentPage";

    private static final String SESSION_SEARCH_CONTEXT = "searchContext";
    private static final String CTX_QUERY = "query";
    private static final String CTX_TAGS = "tags";
    private static final String CTX_ACTIVE_TAB = "activeTab";
    private static final String CTX_PARENT_PAGE = "parentPage";
    private static final String CTX_RECORD_PAGE = "recordPage";
    private static final String CTX_RECORD_PAGE_SIZE = "recordPageSize";
    private static final String CTX_USER_PAGE = "userPage";
    private static final String CTX_USER_PAGE_SIZE = "userPageSize";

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
                eq(ROLE_CONFIRMED)
        )).thenReturn(true);

        // Authenticated user with ROLE_CONFIRMED
        var auth = new UsernamePasswordAuthenticationToken(
                EMAIL_USER,
                USER_PASSWORD,
                List.of(new SimpleGrantedAuthority(ROLE_CONFIRMED))
        );
        SecurityContextHolder.getContext().setAuthentication(auth);

        // User inputs
        int recordPage = 2, recordPageSize = 9, userPage = 3, userPageSize = 12, parentPage = 5;
        String activeTab = ACTIVE_TAB_USERS;

        Account acc = mock(Account.class);
        when(accountServiceSpy.getCurrentUserEmail()).thenReturn(EMAIL_USER);
        when(accountServiceSpy.getAccountByEmail(EMAIL_USER)).thenReturn(acc);
        when(acc.getId()).thenReturn(accountId);

        Account renoOwner = new Account(
                RENO_OWNER_EMAIL, RENO_OWNER_FIRST, RENO_OWNER_LAST, RENO_OWNER_PASSWORD, RENO_OWNER_USERNAME
        );

        // Fake data
        var recordList = List.of(
                new RenovationRecord("Mansion","wdwd",null, renoOwner, null),
                new RenovationRecord("Mansion","wdwd",null, renoOwner, null)
        );
        Page<RenovationRecord> recordPageResult =
                new PageImpl<>(recordList, PageRequest.of(recordPage - 1, recordPageSize), TOTAL_RECORDS);

        var paginationResult = new DisplayRenovationsService.PaginationResult(
                recordPage, userPage, recordPageSize, userPageSize, recordPageResult
        );
        when(displayRenovationsServiceSpy.paginateRenovations(
                accountId, QUERY, TAGS, recordPage, recordPageSize, userPage, userPageSize
        )).thenReturn(paginationResult);

        Page<Account> usersPage = new PageImpl<>(
                List.of(
                        new Account(RENO_OWNER_EMAIL, RENO_OWNER_FIRST, RENO_OWNER_LAST, RENO_OWNER_PASSWORD, RENO_OWNER_USERNAME),
                        new Account(JANE_EMAIL, JANE_FIRST, JANE_LAST, JANE_PASSWORD, JANE_USERNAME)
                ),
                PageRequest.of(userPage - 1, userPageSize),
                TOTAL_USERS
        );
        when(displayRenovationsServiceSpy.getUsersPageResult(QUERY, userPage, userPageSize))
                .thenReturn(usersPage);

        // Mock service building URLs
        var enc = new DisplayRenovationsService.EncodedQueryAndTags(ENCODED_QUERY, ENCODED_TAGS_PART);
        when(displayRenovationsServiceSpy.encodeQueryAndBuildTagsPart(QUERY, TAGS)).thenReturn(enc);

        when(displayRenovationsServiceSpy.buildRecordBaseUrl(
                enc.encodedQuery(), enc.tagsPart(), userPage, userPageSize, parentPage
        )).thenReturn(RECORD_BASE_URL);

        when(displayRenovationsServiceSpy.buildUsersBaseUrl(
                enc.encodedQuery(), enc.tagsPart(), recordPage, recordPageSize, parentPage
        )).thenReturn(USERS_BASE_URL);

        Model model = new ConcurrentModel();
        MockHttpSession session = new MockHttpSession();

        String view = displayRenovationsController.showSearchResults(
                QUERY, TAGS,
                recordPage, recordPageSize,
                userPage, userPageSize,
                activeTab, parentPage,
                session, model
        );

        assertEquals(VIEW_RENOVATION_RESULTS, view);

        verify(displayRenovationsServiceSpy).calculateRenovationRecordPagination(
                eq(model), eq(recordPageResult), eq(RECORD_BASE_URL)
        );

        // Model assertions
        assertTrue((Boolean) model.getAttribute(ATTR_IS_SEARCHING));
        assertEquals(QUERY, model.getAttribute(ATTR_QUERY));
        assertEquals(TAGS, model.getAttribute(ATTR_TAGS));
        assertEquals(activeTab, model.getAttribute(ATTR_ACTIVE_TAB));

        assertSame(recordPageResult, model.getAttribute(ATTR_RECORDS));
        assertEquals(recordPage, model.getAttribute(ATTR_RECORD_CURRENT_PAGE));
        assertEquals(Math.max(recordPageResult.getTotalPages(), 1), model.getAttribute(ATTR_RECORD_TOTAL_PAGES));
        assertEquals(RECORD_BASE_URL, model.getAttribute(ATTR_RECORD_BASE_URL));

        assertSame(usersPage, model.getAttribute(ATTR_PAGED_USERS));
        assertEquals(userPage, model.getAttribute(ATTR_USERS_CURRENT_PAGE));
        assertEquals(Math.max(usersPage.getTotalPages(), 1), model.getAttribute(ATTR_USERS_TOTAL_PAGES));
        assertEquals(USERS_BASE_URL, model.getAttribute(ATTR_USERS_BASE_URL));

        assertEquals(recordPageSize, model.getAttribute(ATTR_RECORD_PAGE_SIZE));
        assertEquals(userPageSize, model.getAttribute(ATTR_USER_PAGE_SIZE));
        assertEquals(parentPage, model.getAttribute(ATTR_PARENT_PAGE));

        @SuppressWarnings("unchecked")
        Map<String, Object> ctx = (Map<String, Object>) session.getAttribute(SESSION_SEARCH_CONTEXT);
        assertNotNull(ctx);
        assertEquals(QUERY, ctx.get(CTX_QUERY));
        assertEquals(TAGS, ctx.get(CTX_TAGS));
        assertEquals(ACTIVE_TAB_USERS, ctx.get(CTX_ACTIVE_TAB));
        assertEquals(parentPage, ctx.get(CTX_PARENT_PAGE));
        assertEquals(recordPage, ctx.get(CTX_RECORD_PAGE));
        assertEquals(recordPageSize, ctx.get(CTX_RECORD_PAGE_SIZE));
        assertEquals(userPage, ctx.get(CTX_USER_PAGE));
        assertEquals(userPageSize, ctx.get(CTX_USER_PAGE_SIZE));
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
