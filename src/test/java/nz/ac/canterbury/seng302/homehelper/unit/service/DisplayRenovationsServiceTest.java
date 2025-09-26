package nz.ac.canterbury.seng302.homehelper.unit.service;

import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.DisplayRenovationsService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DisplayRenovationsServiceTest {

    private static final long ACCOUNT_ID = 7L;
    private static final long ACCOUNT_ID_ALT = 99L;

    private static final String QUERY_KITCHEN = "kitchen";
    private static final String QUERY_EMPTY = "";
    private static final String QUERY_SINGLE = "q";
    private static final String QUERY_ABC = "abc";
    private static final String QUERY_KITCHEN_SINK = "kitchen sink";
    private static final String QUERY_TILE_GROUT = "tile grout";
    private static final String QUERY_X_PLUS_Y = "x%2By";

    private static final List<String> TAGS_TILE = List.of("tile");
    private static final List<String> TAGS_AB = List.of("a", "b");
    private static final List<String> TAGS_EMPTY = List.of();
    private static final List<String> TAGS_WHITE_FLOOR = List.of("white tile", "floor");
    private static final List<String> TAGS_ENCODED = List.of("white tile", "bath+room", "A&B");

    private static final int RECORD_COUNT_23 = 23;
    private static final int PAGE_REQUEST_PAGE_2 = 2;
    private static final int PAGE_SIZE_9 = 9;
    private static final int USER_PAGE_1 = 1;
    private static final int USER_PAGE_3 = 3;
    private static final int USER_PAGE_SIZE_12 = 12;

    private static final int EXPECTED_TOTAL_PAGES_3 = 3;
    private static final int EXPECTED_LAST_PAGE_ELEMENTS = 5;

    private static final int ZERO = 0;
    private static final int DEFAULT_PAGE_SIZE = 9;
    private static final int ALT_PAGE_SIZE = 8;
    private static final int TASK_PAGE_SIZE = 7;
    private static final int TASK_TOTAL_ELEMENTS = 17;
    private static final int PAGED_TASK_COUNT = 3;

    private static final String BASE_URL = "base?x=y&page=";
    private static final String BASE_URL_SEARCH = "searchBase?x=1&page=";
    private static final String BASE_URL_SIMPLE = "base?page=";

    private static final String EXPECTED_RECORD_URL =
            "renovationSearchResultsPage?query=kitchen%20sink"
                    + "&tags=white%20tile&tags=floor"
                    + "&userPage=2"
                    + "&userPageSize=12"
                    + "&activeTab=renovations"
                    + "&parentPage=7"
                    + "&recordPage=";

    private static final String EXPECTED_USERS_URL =
            "renovationSearchResultsPage?query=x%2By"
                    + "&tags=a%26b"
                    + "&recordPage=3"
                    + "&recordPageSize=9"
                    + "&activeTab=users"
                    + "&parentPage=11"
                    + "&userPage=";

    @Mock
    RenovationRecordService renovationRecordService;
    @Mock
    AccountService accountService;

    DisplayRenovationsService service;

    @BeforeEach
    void setUp() {
        service = new DisplayRenovationsService(renovationRecordService, accountService);
    }

    @Test
    void paginateRenovations_basicHappyPath_manualPaginationIsApplied() {
        List<RenovationRecord> all = makeRenovationRecords(RECORD_COUNT_23);
        when(renovationRecordService.buildSearchResults(ACCOUNT_ID, QUERY_KITCHEN, TAGS_TILE))
                .thenReturn(all);

        var result = service.paginateRenovations(
                ACCOUNT_ID, QUERY_KITCHEN, TAGS_TILE,
                PAGE_REQUEST_PAGE_2,
                PAGE_SIZE_9,
                USER_PAGE_1,
                USER_PAGE_SIZE_12);

        assertEquals(PAGE_REQUEST_PAGE_2, result.recordPage());
        assertEquals(USER_PAGE_1, result.userPage());
        assertEquals(PAGE_SIZE_9, result.recordPageSize());
        assertEquals(USER_PAGE_SIZE_12, result.userPageSize());

        Page<RenovationRecord> page = result.recordPageResult();
        assertEquals(EXPECTED_TOTAL_PAGES_3, page.getTotalPages());
        assertEquals(RECORD_COUNT_23, page.getTotalElements());
        assertEquals(PAGE_SIZE_9, page.getNumberOfElements());
        assertEquals(PAGE_REQUEST_PAGE_2 - 1, page.getNumber());
    }

    @Test
    void paginateRenovations_invalidPagesAndSizes_areNormalised() {
        when(renovationRecordService.buildSearchResults(any(), any(), any()))
                .thenReturn(List.of());

        var result = service.paginateRenovations(
                1L, QUERY_EMPTY, TAGS_EMPTY,
                ZERO, ZERO,
                -5, -1
        );

        assertEquals(1, result.recordPage(), "recordPage clamped to >= 1");
        assertEquals(1, result.userPage(), "userPage clamped to >= 1");
        assertEquals(DEFAULT_PAGE_SIZE, result.recordPageSize(), "recordPageSize defaults to 9");
        assertEquals(DEFAULT_PAGE_SIZE, result.userPageSize(), "userPageSize defaults to 9 (service default)");
        assertEquals(ZERO, result.recordPageResult().getTotalElements());
        assertEquals(ZERO, result.recordPageResult().getTotalPages());
    }

    @Test
    void paginateRenovations_requestedPageBeyondTotal_returnsLastPage() {
        List<RenovationRecord> all = makeRenovationRecords(RECORD_COUNT_23);
        when(renovationRecordService.buildSearchResults(any(), any(), any())).thenReturn(all);

        var result = service.paginateRenovations(
                ACCOUNT_ID_ALT, QUERY_SINGLE, TAGS_AB,
                5, PAGE_SIZE_9,
                USER_PAGE_3, USER_PAGE_SIZE_12
        );

        Page<RenovationRecord> page = result.recordPageResult();
        assertEquals(EXPECTED_TOTAL_PAGES_3, page.getTotalPages());
        assertEquals(RECORD_COUNT_23, page.getTotalElements());
        assertEquals(EXPECTED_TOTAL_PAGES_3 - 1, page.getNumber(), "Returned page index (0-based) should be last (2)");
        assertEquals(EXPECTED_LAST_PAGE_ELEMENTS, page.getNumberOfElements(), "Last page should have 5 elements");
        assertEquals(EXPECTED_TOTAL_PAGES_3, result.recordPage(), "recordPage returned as last page (1-based)");
    }

    @Test
    void getUsersPageResult_clampsPageAndDefaultsSize_callsAccountServiceWithPageRequest() {
        List<Account> accounts = List.of(mock(Account.class), mock(Account.class));
        Page<Account> returned = new PageImpl<>(accounts, PageRequest.of(ZERO, USER_PAGE_SIZE_12), 2);
        when(accountService.getPublicUsersByQueryPaged(anyString(), any(Pageable.class)))
                .thenReturn(returned);

        Page<Account> page = service.getUsersPageResult(QUERY_ABC, ZERO, ZERO);

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(accountService).getPublicUsersByQueryPaged(eq(QUERY_ABC), captor.capture());
        Pageable used = captor.getValue();
        assertEquals(ZERO, used.getPageNumber());
        assertEquals(USER_PAGE_SIZE_12, used.getPageSize());

        assertEquals(2, page.getTotalElements());
        assertEquals(2, page.getNumberOfElements());
    }

    @Test
    void encodeQueryAndBuildTagsPart_nullOrEmptyTags_encodedCorrectly() {
        var r1 = service.encodeQueryAndBuildTagsPart(QUERY_KITCHEN_SINK, null);
        assertEquals("kitchen%20sink", r1.encodedQuery());
        assertEquals(QUERY_EMPTY, r1.tagsPart());

        var r2 = service.encodeQueryAndBuildTagsPart("a+b & c", TAGS_EMPTY);
        assertEquals("a%2Bb%20%26%20c", r2.encodedQuery());
        assertEquals(QUERY_EMPTY, r2.tagsPart());
    }

    @Test
    void encodeQueryAndBuildTagsPart_withTags_buildsConcatenatedEncodedTags() {
        var r = service.encodeQueryAndBuildTagsPart(QUERY_TILE_GROUT, TAGS_ENCODED);

        assertEquals("tile%20grout", r.encodedQuery());
        assertEquals("&tags=white%20tile&tags=bath%2Broom&tags=A%26B", r.tagsPart());
    }

    @Test
    void setUpPagination_setsAllModelAttributes() {
        Model model = new ExtendedModelMap();
        DisplayRenovationsService.setUpPagination(model, 42, 3, PAGE_SIZE_9, BASE_URL, 12);

        assertEquals(42, model.getAttribute("totalElements"));
        assertEquals(3, model.getAttribute("currentPage"));
        assertEquals(PAGE_SIZE_9, model.getAttribute("totalPages"));
        assertEquals(BASE_URL, model.getAttribute("baseUrl"));
        assertEquals(BASE_URL, model.getAttribute("pageTitleUrl"));
        assertEquals(12, model.getAttribute("pageSize"));
    }

    @Test
    void calculateTaskPagination_publicRecord_searching_true_buildsPublicUrlAndSetsAttributes() {
        Model model = new ExtendedModelMap();

        List<Task> tasks = List.of(mock(Task.class), mock(Task.class), mock(Task.class));
        Page<Task> paged = new PageImpl<>(tasks, PageRequest.of(1, TASK_PAGE_SIZE), TASK_TOTAL_ELEMENTS);

        service.calculateTaskPagination(
                model,
                paged,
                true,
                true,
                QUERY_KITCHEN_SINK,
                TAGS_WHITE_FLOOR,
                5
        );

        assertEquals(TASK_TOTAL_ELEMENTS, model.getAttribute("totalElements"));
        assertEquals(2, model.getAttribute("currentPage"));
        assertEquals((int) Math.ceil(TASK_TOTAL_ELEMENTS / (double) TASK_PAGE_SIZE), model.getAttribute("totalPages"));
        assertEquals(TASK_PAGE_SIZE, model.getAttribute("pageSize"));

        String baseUrl = (String) model.getAttribute("baseUrl");
        assertNotNull(baseUrl);
        assertTrue(baseUrl.startsWith("browseRenovationDetails?"));
        assertTrue(baseUrl.contains("&isSearching=true"));
        assertTrue(baseUrl.contains("&query=" + QUERY_KITCHEN_SINK));
        assertTrue(baseUrl.contains("&parentPage=5"));
        assertTrue(baseUrl.contains("&tags=white tile"));
        assertTrue(baseUrl.contains("&tags=floor"));
        assertTrue(baseUrl.endsWith("&page="));

        @SuppressWarnings("unchecked")
        List<Task> content = (List<Task>) model.getAttribute("pagedTasks");
        assertEquals(PAGED_TASK_COUNT, content.size());
    }

    @Test
    void calculateTaskPagination_privateRecord_notSearching_hasEmptyTagsAndDifferentBase() {
        Model model = new ExtendedModelMap();

        Page<Task> paged = new PageImpl<>(List.of(), PageRequest.of(ZERO, 10), ZERO);

        service.calculateTaskPagination(model, paged, false, false, QUERY_EMPTY, null, 1);

        assertEquals(ZERO, model.getAttribute("totalElements"));
        assertEquals(ZERO, model.getAttribute("currentPage"));
        assertEquals(ZERO, model.getAttribute("totalPages"));
        assertEquals(10, model.getAttribute("pageSize"));
        assertEquals(List.of(), model.getAttribute("pagedRecords"));

        String baseUrl = (String) model.getAttribute("baseUrl");
        assertTrue(baseUrl.startsWith("renovationDetails?"));
        assertTrue(baseUrl.endsWith("&page="));
        assertFalse(baseUrl.contains("isSearching=true"));
        assertFalse(baseUrl.contains("&query="));
        assertFalse(baseUrl.contains("&tags="));
    }

    @Test
    void calculateRenovationRecordPagination_nonEmpty_setsPagedRecordsAndAttrs() {
        Model model = new ExtendedModelMap();
        List<RenovationRecord> content = makeRenovationRecords(4);
        Page<RenovationRecord> paged = new PageImpl<>(content, PageRequest.of(2, 3), 10);

        service.calculateRenovationRecordPagination(model, paged, BASE_URL_SEARCH);

        assertEquals(10, model.getAttribute("totalElements"));
        assertEquals(3, model.getAttribute("currentPage"));
        assertEquals((int) Math.ceil(10 / 3.0), model.getAttribute("totalPages"));
        assertEquals(3, model.getAttribute("pageSize"));
        assertEquals(BASE_URL_SEARCH, model.getAttribute("baseUrl"));
        assertEquals(content, model.getAttribute("pagedRecords"));
    }

    @Test
    void calculateRenovationRecordPagination_empty_setsEmptyListAndZeroedAttrs() {
        Model model = new ExtendedModelMap();
        Page<RenovationRecord> empty = new PageImpl<>(List.of(), PageRequest.of(ZERO, ALT_PAGE_SIZE), ZERO);

        service.calculateRenovationRecordPagination(model, empty, BASE_URL_SIMPLE);

        assertEquals(ZERO, model.getAttribute("totalElements"));
        assertEquals(ZERO, model.getAttribute("currentPage"));
        assertEquals(ZERO, model.getAttribute("totalPages"));
        assertEquals(ALT_PAGE_SIZE, model.getAttribute("pageSize"));
        assertEquals(List.of(), model.getAttribute("pagedRecords"));
        assertEquals(BASE_URL_SIMPLE, model.getAttribute("baseUrl"));
    }

    @Test
    void buildRecordBaseUrl_includesAllParamsAndEndsWithRecordPageEq() {
        String url = service.buildRecordBaseUrl("kitchen%20sink", "&tags=white%20tile&tags=floor", 2, 12, 7);
        assertEquals(EXPECTED_RECORD_URL, url);
    }

    @Test
    void buildUsersBaseUrl_includesAllParamsAndEndsWithUserPageEq() {
        String url = service.buildUsersBaseUrl(QUERY_X_PLUS_Y, "&tags=a%26b", USER_PAGE_3, PAGE_SIZE_9, 11);
        assertEquals(EXPECTED_USERS_URL, url);
    }

    private static List<RenovationRecord> makeRenovationRecords(int n) {
        List<RenovationRecord> list = new ArrayList<>(n);
        for (int i = 0; i < n; i++) list.add(mock(RenovationRecord.class));
        return list;
    }
}

