package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Service to assist display renovations and their details
 */
@Service
public class DisplayRenovationsService {
    private final int DEFAULT_PAGE_SIZE = 9;

    private final RenovationRecordService renovationRecordService;
    private final AccountService accountService;

    public DisplayRenovationsService(RenovationRecordService renovationRecordService,
                                     AccountService accountService) {
        this.renovationRecordService = renovationRecordService;
        this.accountService = accountService;
    }

    /**
     * Paginates renovation records based on the provided account, search query, and tags.
     * Validates and normalizes the page numbers and page sizes, applies manual pagination
     * to the combined list of renovation records, and ensures that if the requested page
     * exceeds the total number of pages, the last available page is returned instead.
     *
     * @param accountId     the ID of the account performing the search (
     * @param query         the search query used to filter renovation records
     * @param tags          the list of tags to filter renovation records by
     * @param recordPage    the current record page number
     * @param recordPageSize the number of records to display per page (defaults to 9 if invalid)
     * @param userPage      the current user page number
     * @param userPageSize  the number of users to display per page (defaults to 12 if invalid)
     * @return a {@link PaginationResult} containing the updated page information and the paginated records
     */
    public PaginationResult paginateRenovations(
            Long accountId,
            String query,
            List<String> tags,
            int recordPage,
            int recordPageSize,
            int userPage,
            int userPageSize
    ) {
        // Page validation
        recordPage = Math.max(recordPage, 1);
        userPage   = Math.max(userPage, 1);
        if (recordPageSize <= 0) recordPageSize = DEFAULT_PAGE_SIZE;
        if (userPageSize   <= 0) userPageSize   = DEFAULT_PAGE_SIZE;

        // Manual pagination
        List<RenovationRecord> combinedList = renovationRecordService.buildSearchResults(accountId, query, tags);
        int totalRecords = combinedList.size();
        int recFrom = Math.min((recordPage - 1) * recordPageSize, totalRecords);
        int recTo   = Math.min(recFrom + recordPageSize, totalRecords);
        List<RenovationRecord> recSlice = combinedList.subList(recFrom, recTo);
        Page<RenovationRecord> recordPageResult =
                new PageImpl<>(recSlice, PageRequest.of(recordPage - 1, recordPageSize), totalRecords);

        // If page exceeds total pages, redirect to last page
        if (recordPage > recordPageResult.getTotalPages() && recordPageResult.getTotalPages() != 0) {
            recordPage = recordPageResult.getTotalPages();
            recFrom = Math.min((recordPage - 1) * recordPageSize, totalRecords);
            recTo   = Math.min(recFrom + recordPageSize, totalRecords);
            recSlice = combinedList.subList(recFrom, recTo);
            recordPageResult = new PageImpl<>(recSlice, PageRequest.of(recordPage - 1, recordPageSize), totalRecords);
        }

        return new PaginationResult(recordPage, userPage, recordPageSize, userPageSize, recordPageResult);
    }

    /**
     * Represents the result of a pagination operation for renovation search results.
     * Holds the current page numbers, page sizes, and the paginated list of renovation records.
     *
     * @param recordPage       the current record page number (1-based index)
     * @param userPage         the current user page number (1-based index)
     * @param recordPageSize   the number of renovation records displayed per page
     * @param userPageSize     the number of users displayed per page
     * @param recordPageResult the {@link Page} object containing the paginated renovation records
     */
    public record PaginationResult(
            int recordPage,
            int userPage,
            int recordPageSize,
            int userPageSize,
            Page<RenovationRecord> recordPageResult
    ) {}


    /**
     * Retrieves a paginated list of public users matching the given search query.
=    * Ensures that the page number is at least 1 and applies a default page size
     * of 12 if the provided value is less than or equal to zero.
     *
     * @param query       the search query used to filter users
     * @param userPage    the current page number (1-based index)
     * @param userPageSize the number of users per page; defaults to 12 if invalid
     * @return a {@link Page} of {@link Account} objects matching the query
     */
    public Page<Account> getUsersPageResult(String query, int userPage, int userPageSize) {
        userPage = Math.max(userPage, 1);
        if (userPageSize <= 0) userPageSize = 12;

        return accountService.getPublicUsersByQueryPaged(
                query, PageRequest.of(userPage - 1, userPageSize));
    }

    /**
     * Encodes the search query and builds the tag portion of the URL.
     * <p>
     * The query string is URL-encoded using UTF-8, and each tag is also URL-encoded
     * and appended as a {@code &tags=} parameter to form the full tag string.
     *
     * @param query the search query to encode
     * @param tags  the list of tags to include in the URL; may be {@code null} or empty
     * @return an {@link EncodedQueryAndTags} object containing the encoded query and
     *         the concatenated tag string
     */
    public EncodedQueryAndTags encodeQueryAndBuildTagsPart(String query, List<String> tags) {
        String encodedQuery = UriUtils.encode(query, StandardCharsets.UTF_8);
        StringBuilder tagsPart = new StringBuilder();
        if (tags != null && !tags.isEmpty()) {
            for (String tag : tags) {
                tagsPart.append("&tags=").append(UriUtils.encode(tag, StandardCharsets.UTF_8));
            }
        }
        return new EncodedQueryAndTags(encodedQuery, tagsPart.toString());
    }

    /**
     * Represents the result of encoding a search query and building its tag string.
     * Contains the URL-encoded query and the concatenated tag portion of the URL,
     * which can be appended to pagination or search links.
     *
     * @param encodedQuery the search query encoded using UTF-8
     * @param tagsPart     the concatenated
     */
    public record EncodedQueryAndTags(String encodedQuery, String tagsPart) {}

    /**
     * Sets up the pagination attributes for the model.
     * Adds attributes such as the total number of elements, current page,
     * total pages, base URL, and page size to the model for rendering pagination links.
     *
     * @param model        the model to add attributes to
     * @param totalElements the total number of elements
     * @param currentPage  the current page number
     * @param totalPages   the total number of pages
     * @param baseUrl      the base URL for pagination links
     * @param pageSize     the number of elements per page
     */
    public static void setUpPagination(org.springframework.ui.Model model, int totalElements, int currentPage, int totalPages, String baseUrl, int pageSize) {
        model.addAttribute("totalElements", totalElements);
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("baseUrl", baseUrl);
        model.addAttribute("pageTitleUrl", baseUrl);
        model.addAttribute("pageSize", pageSize);
    }

    /**
     * Calculates the pagination for the renovation details page.
     *
     * Takes the model, a list of all tasks, the current page number, and the page size
     * as parameters. Calculates the total number of pages, retrieves the tasks for the
     * current page, and adds the paginated tasks and pagination attributes to the model.
     *
     * @param model        the model to add attributes to
     * @param pagedRecords the list of all tasks
     * @param isPublicRecord whether the record is public or not
     * @param isSearching  whether the user is searching or not
     * @param query        the search query
     * @param parentPage   the parent page number
     */
    public void calculateTaskPagination(org.springframework.ui.Model model,
                                        Page<nz.ac.canterbury.seng302.homehelper.entity.Task> pagedRecords,
                                        boolean isPublicRecord,
                                        boolean isSearching,
                                        String query,
                                        List<String> tags,
                                        int parentPage) {
        int totalPages = pagedRecords.getTotalPages();
        int currentPage = pagedRecords.getNumber() + 1;
        int pageSize = pagedRecords.getSize();
        int totalElements = (int) pagedRecords.getTotalElements();

        StringBuilder newUrl;
        if (!isPublicRecord) {
            newUrl = new StringBuilder("renovationDetails?");
        } else {
            newUrl = new StringBuilder("browseRenovationDetails?");
        }
        if (isSearching) {
            newUrl.append("&isSearching=true");
            newUrl.append("&query=").append(query).append("&parentPage=").append(parentPage);
            if (tags != null && !tags.isEmpty()) {
                for (String tag : tags) {
                    newUrl.append("&tags=").append(tag);
                }
            }
        }
        newUrl.append("&page=");
        setUpPagination(model, 0, 0, 0, newUrl.toString(), pageSize);

        if (totalPages == 0) {
            setUpPagination(model, 0, 0, 0, newUrl.toString(), pageSize);
            model.addAttribute("pagedRecords", List.of());
            return;
        }

        setUpPagination(model, totalElements, currentPage, totalPages, newUrl.toString(), pageSize);
        model.addAttribute("pagedTasks", pagedRecords.getContent());
    }

    /**
     * Calculates the pagination for the renovation details page.
     * Uses Spring Data's pagination support to determine the total number of pages
     * and the current page number, then adds the necessary attributes to the model.
     *
     * @param model       the model to add attributes to
     * @param pagedRecords the paginated renovation records
     * @param baseUrl     the base URL for pagination links
     */
    public void calculateRenovationRecordPagination(org.springframework.ui.Model model, Page<RenovationRecord> pagedRecords, String baseUrl) {
        int totalPages = pagedRecords.getTotalPages();
        int currentPage = pagedRecords.getNumber() + 1;
        int pageSize = pagedRecords.getSize();
        int totalElements = (int) pagedRecords.getTotalElements();

        if (totalPages == 0) {
            setUpPagination(model, 0, 0, 0, baseUrl, pageSize);
            model.addAttribute("pagedRecords", List.of());
            return;
        }

        setUpPagination(model, totalElements, currentPage, totalPages, baseUrl, pageSize);
        model.addAttribute("pagedRecords", pagedRecords.getContent());
    }

    /**
     * Build the URL for records on the search page to support pagination.
     * @param encodedQuery   the search query
     * @param tagsPart       the tags in the search
     * @param userPage       the current page
     * @param userPageSize   how many users are displayed on the screen
     * @param parentPage     the page the user is coming from
     * @return the new URL
     */
    public String buildRecordBaseUrl(String encodedQuery, String tagsPart, int userPage, int userPageSize, int parentPage) {
        return "renovationSearchResultsPage?query=" + encodedQuery
                + tagsPart
                + "&userPage=" + userPage
                + "&userPageSize=" + userPageSize
                + "&activeTab=renovations"
                + "&parentPage=" + parentPage
                + "&recordPage=";
    }

    /**
     * Build the URL for users on the search page to support pagination.
     * @param encodedQuery   the search query
     * @param tagsPart       the tags in the search
     * @param recordPage     the current page
     * @param recordPageSize how many records are displayed on the screen
     * @param parentPage     the page the user is coming from
     * @return the new URL
     */
    public String buildUsersBaseUrl(String encodedQuery, String tagsPart, int recordPage, int recordPageSize, int parentPage) {
        return "renovationSearchResultsPage?query=" + encodedQuery
                + tagsPart
                + "&recordPage=" + recordPage
                + "&recordPageSize=" + recordPageSize
                + "&activeTab=users"
                + "&parentPage=" + parentPage
                + "&userPage=";
    }
}
