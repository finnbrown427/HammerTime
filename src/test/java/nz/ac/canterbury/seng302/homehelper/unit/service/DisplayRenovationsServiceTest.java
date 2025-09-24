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
        List<RenovationRecord> all = makeRenovationRecords(23);
        when(renovationRecordService.buildSearchResults(7L, "kitchen", List.of("tile")))
                .thenReturn(all);

        var result = service.paginateRenovations(
                7L, "kitchen", List.of("tile"),
                2,
                9,
                1,
                12);

        assertEquals(2, result.recordPage());
        assertEquals(1, result.userPage());
        assertEquals(9, result.recordPageSize());
        assertEquals(12, result.userPageSize());

        Page<RenovationRecord> page = result.recordPageResult();
        assertEquals(3, page.getTotalPages());
        assertEquals(23, page.getTotalElements());
        assertEquals(9, page.getNumberOfElements());
        assertEquals(2 - 1, page.getNumber());
    }

    @Test
    void paginateRenovations_invalidPagesAndSizes_areNormalised() {
        when(renovationRecordService.buildSearchResults(any(), any(), any()))
                .thenReturn(List.of());

        var result = service.paginateRenovations(
                1L, "", List.of(),
                0, 0,
                -5, -1
        );

        assertEquals(1, result.recordPage(), "recordPage clamped to >= 1");
        assertEquals(1, result.userPage(), "userPage clamped to >= 1");
        assertEquals(9, result.recordPageSize(), "recordPageSize defaults to 9");
        assertEquals(9, result.userPageSize(), "userPageSize defaults to 9 (service default)");
        assertEquals(0, result.recordPageResult().getTotalElements());
        assertEquals(0, result.recordPageResult().getTotalPages());
    }

    @Test
    void paginateRenovations_requestedPageBeyondTotal_returnsLastPage() {
        List<RenovationRecord> all = makeRenovationRecords(23);
        when(renovationRecordService.buildSearchResults(any(), any(), any())).thenReturn(all);

        var result = service.paginateRenovations(
                99L, "q", List.of("a", "b"),
                5, 9,
                3, 12
        );

        Page<RenovationRecord> page = result.recordPageResult();
        assertEquals(3, page.getTotalPages());
        assertEquals(23, page.getTotalElements());
        assertEquals(3 - 1, page.getNumber(), "Returned page index (0-based) should be last (2)");
        assertEquals(5, page.getNumberOfElements(), "Last page should have 5 elements");
        assertEquals(3, result.recordPage(), "recordPage returned as last page (1-based)");
    }

    @Test
    void getUsersPageResult_clampsPageAndDefaultsSize_callsAccountServiceWithPageRequest() {
        List<Account> accounts = List.of(mock(Account.class), mock(Account.class));
        Page<Account> returned = new PageImpl<>(accounts, PageRequest.of(0, 12), 2);
        when(accountService.getPublicUsersByQueryPaged(anyString(), any(Pageable.class)))
                .thenReturn(returned);

        Page<Account> page = service.getUsersPageResult("abc", 0, 0);

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(accountService).getPublicUsersByQueryPaged(eq("abc"), captor.capture());
        Pageable used = captor.getValue();
        assertEquals(0, used.getPageNumber());
        assertEquals(12, used.getPageSize());

        assertEquals(2, page.getTotalElements());
        assertEquals(2, page.getNumberOfElements());
    }

    @Test
    void encodeQueryAndBuildTagsPart_nullOrEmptyTags_encodedCorrectly() {
        var r1 = service.encodeQueryAndBuildTagsPart("kitchen sink", null);
        assertEquals("kitchen%20sink", r1.encodedQuery());
        assertEquals("", r1.tagsPart());

        var r2 = service.encodeQueryAndBuildTagsPart("a+b & c", List.of());
        assertEquals("a%2Bb%20%26%20c", r2.encodedQuery());
        assertEquals("", r2.tagsPart());
    }

    @Test
    void encodeQueryAndBuildTagsPart_withTags_buildsConcatenatedEncodedTags() {
        var r = service.encodeQueryAndBuildTagsPart(
                "tile grout", List.of("white tile", "bath+room", "A&B"));

        assertEquals("tile%20grout", r.encodedQuery());
        // Order and repeated &tags= as designed
        assertEquals("&tags=white%20tile&tags=bath%2Broom&tags=A%26B", r.tagsPart());
    }


    @Test
    void setUpPagination_setsAllModelAttributes() {
        Model model = new ExtendedModelMap();
        DisplayRenovationsService.setUpPagination(model, 42, 3, 9, "base?x=y&page=", 12);

        assertEquals(42, model.getAttribute("totalElements"));
        assertEquals(3,  model.getAttribute("currentPage"));
        assertEquals(9,  model.getAttribute("totalPages"));
        assertEquals("base?x=y&page=", model.getAttribute("baseUrl"));
        assertEquals("base?x=y&page=", model.getAttribute("pageTitleUrl")); // same per impl
        assertEquals(12, model.getAttribute("pageSize"));
    }


    @Test
    void calculateTaskPagination_publicRecord_searching_true_buildsPublicUrlAndSetsAttributes() {
        Model model = new ExtendedModelMap();

        List<Task> tasks = List.of(mock(Task.class), mock(Task.class), mock(Task.class));
        Page<Task> paged = new PageImpl<>(
                tasks,
                PageRequest.of(1, 7),
                17
        );

        service.calculateTaskPagination(
                model,
                paged,
                true,
                true,
                "kitchen sink",
                List.of("white tile", "floor"),
                5
        );

        // Pagination attrs
        assertEquals(17, model.getAttribute("totalElements"));
        assertEquals(2,  model.getAttribute("currentPage"));
        assertEquals((int) Math.ceil(17 / 7.0), model.getAttribute("totalPages"));
        assertEquals(7,  model.getAttribute("pageSize"));

        String baseUrl = (String) model.getAttribute("baseUrl");
        assertNotNull(baseUrl);
        assertTrue(baseUrl.startsWith("browseRenovationDetails?"),
                "Public record should use 'browseRenovationDetails?'");
        assertTrue(baseUrl.contains("&isSearching=true"));
        assertTrue(baseUrl.contains("&query=kitchen sink"));
        assertTrue(baseUrl.contains("&parentPage=5"));
        assertTrue(baseUrl.contains("&tags=white tile"));
        assertTrue(baseUrl.contains("&tags=floor"));
        assertTrue(baseUrl.endsWith("&page="), "Should end with &page=");

        // Content key is "pagedTasks"
        @SuppressWarnings("unchecked")
        List<Task> content = (List<Task>) model.getAttribute("pagedTasks");
        assertEquals(3, content.size());
    }

    @Test
    void calculateTaskPagination_privateRecord_notSearching_hasEmptyTagsAndDifferentBase() {
        Model model = new ExtendedModelMap();

        Page<Task> paged = new PageImpl<>(
                List.of(),
                PageRequest.of(0, 10),
                0
        );

        service.calculateTaskPagination(
                model,
                paged,
                false,   // private record
                false,   // not searching
                "", null,
                1
        );
        assertEquals(0, model.getAttribute("totalElements"));
        assertEquals(0, model.getAttribute("currentPage"));
        assertEquals(0, model.getAttribute("totalPages"));
        assertEquals(10, model.getAttribute("pageSize"));
        assertEquals(List.of(), model.getAttribute("pagedRecords"));

        String baseUrl = (String) model.getAttribute("baseUrl");
        assertTrue(baseUrl.startsWith("renovationDetails?"), "Private record uses 'renovationDetails?'");
        assertTrue(baseUrl.endsWith("&page="));
        assertFalse(baseUrl.contains("isSearching=true"));
        assertFalse(baseUrl.contains("&query="));
        assertFalse(baseUrl.contains("&tags="));
    }


    @Test
    void calculateRenovationRecordPagination_nonEmpty_setsPagedRecordsAndAttrs() {
        Model model = new ExtendedModelMap();
        List<RenovationRecord> content = makeRenovationRecords(4);
        Page<RenovationRecord> paged = new PageImpl<>(content, PageRequest.of(2, 3), 10); // page 3 of size 3

        service.calculateRenovationRecordPagination(model, paged, "searchBase?x=1&page=");

        assertEquals(10, model.getAttribute("totalElements"));
        assertEquals(3,  model.getAttribute("currentPage"));
        assertEquals((int) Math.ceil(10 / 3.0), model.getAttribute("totalPages"));
        assertEquals(3,  model.getAttribute("pageSize"));
        assertEquals("searchBase?x=1&page=", model.getAttribute("baseUrl"));
        assertEquals(content, model.getAttribute("pagedRecords"));
    }

    @Test
    void calculateRenovationRecordPagination_empty_setsEmptyListAndZeroedAttrs() {
        Model model = new ExtendedModelMap();
        Page<RenovationRecord> empty = new PageImpl<>(List.of(), PageRequest.of(0, 8), 0);

        service.calculateRenovationRecordPagination(model, empty, "base?page=");

        assertEquals(0, model.getAttribute("totalElements"));
        assertEquals(0, model.getAttribute("currentPage"));
        assertEquals(0, model.getAttribute("totalPages"));
        assertEquals(8, model.getAttribute("pageSize"));
        assertEquals(List.of(), model.getAttribute("pagedRecords"));
        assertEquals("base?page=", model.getAttribute("baseUrl"));
    }


    @Test
    void buildRecordBaseUrl_includesAllParamsAndEndsWithRecordPageEq() {
        String url = service.buildRecordBaseUrl("kitchen%20sink", "&tags=white%20tile&tags=floor",
                2, 12, 7);

        assertEquals(
                "renovationSearchResultsPage?query=kitchen%20sink"
                        + "&tags=white%20tile&tags=floor"
                        + "&userPage=2"
                        + "&userPageSize=12"
                        + "&activeTab=renovations"
                        + "&parentPage=7"
                        + "&recordPage=",
                url
        );
    }

    @Test
    void buildUsersBaseUrl_includesAllParamsAndEndsWithUserPageEq() {
        String url = service.buildUsersBaseUrl("x%2By", "&tags=a%26b",
                3, 9, 11);

        assertEquals(
                "renovationSearchResultsPage?query=x%2By"
                        + "&tags=a%26b"
                        + "&recordPage=3"
                        + "&recordPageSize=9"
                        + "&activeTab=users"
                        + "&parentPage=11"
                        + "&userPage=",
                url
        );
    }

    private static List<RenovationRecord> makeRenovationRecords(int n) {
        List<RenovationRecord> list = new ArrayList<>(n);
        for (int i = 0; i < n; i++) list.add(mock(RenovationRecord.class));
        return list;
    }
}
