package nz.ac.canterbury.seng302.homehelper.controller;

import jakarta.servlet.http.HttpSession;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.CalendarTask;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.service.*;
import nz.ac.canterbury.seng302.homehelper.validation.TagValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;
import java.util.*;

@Controller
public class DisplayRenovationsController {
    private final TaskService taskService;
    Logger logger = LoggerFactory.getLogger(DisplayRenovationsController.class);
    private final RenovationRecordService renovationRecordService;
    private final AccountService accountService;

    private final AuthenticationService authenticationService = new AuthenticationService();
    private final TagService tagService;
    private final TagValidator tagValidator = new TagValidator();

    private final DisplayRenovationsService displayRenovationsService;

    private static final String DEFAULT_FIRST_PAGE = "1";
    private static final String DEFAULT_PAGE_SIZE = "9";
    private static final String DEFAULT_QUERY = "";

    public DisplayRenovationsController(RenovationRecordService renovationRecordService, AccountService accountService, DisplayRenovationsService displayRenovationsService, TagService tagService, TaskService taskService) {
        this.renovationRecordService = renovationRecordService;
        this.accountService = accountService;
        this.taskService = taskService;
        this.tagService = tagService;
        this.displayRenovationsService = displayRenovationsService;
    }

    /**
     * Gets all form responses
     * @param model (map-like) representation of results to be used by thymeleaf
     * @return thymeleaf demoResponseTemplate
     */
    @GetMapping("/myRenovations")
    public String myRenovationsPage(Model model){
        logger.info("GET /myRenovations");

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED") ) {
            return "redirect:/login";
        }

        String accountEmail = accountService.getCurrentUserEmail();
        Account account = accountService.getAccountByEmail(accountEmail);
        Long accountId = account.getId();

        model.addAttribute("records", renovationRecordService.getRenovationRecord(accountId));
        return "myRenovationsPage";
    }


    /**
     * Goes to renovation details page
     * @param id id of renovation record
     * @param page of paginated tasks we are looking at
     *             (default is 1)
     * @param pageSize how many tasks to show per page
     * @param isSearching boolean value of whether the page has been reached via search result
     * @param query the search query string
     * @param tags the list of tags to filter by
     * @param parentPage the page number of the parent page (from the search page)
     * @param model (map-like) representation of results to be used by thymeleaf
     * @return redirect to /renovationRecordDetailsPage
     */
    @GetMapping("/{id}/renovationDetails")
    public String renovationDetails(@PathVariable("id") Long id,
                                    @RequestParam(defaultValue = "1") int page,
                                    @RequestParam(defaultValue = "3") int pageSize, // dynamic size
                                    @RequestParam(value = "isSearching", defaultValue = "false") boolean isSearching,
                                    @RequestParam(value = "query", defaultValue = "") String query,
                                    @RequestParam(value = "tags", required = false) List<String> tags,
                                    @RequestParam(value = "parentPage", defaultValue = DEFAULT_FIRST_PAGE) int parentPage,
                                    Model model) {
        logger.info("GET /{}/renovationDetails", id);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED") ) {
            return "redirect:/login";
        }

        String currentUser = accountService.getCurrentUserEmail();
        Account account = accountService.getAccountByEmail(currentUser);
        if (!accountService.checkRenovationRecordBelongsToUser(account, id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Renovation record does not belong to logged in user, please try another record");
        } else {
            logger.info("Renovation record belongs to user");
            model.addAttribute("userOwnsRecord",true);
        }

        // Page validation
        if (page <= 0) {
            page = 1;
        }
        if (pageSize <= 0) {
            pageSize = 9;  // default fallback until JS loads
        }

        // Common base URL for pagination
        String baseURL = "/myRenovations";

        Pageable pageable = PageRequest.of(page - 1, pageSize);
        Page<Task> allTasks = taskService.getPageableTasksFromRenovationId(id,pageable);

        // Last variable isSearching determines the activation of the back to search results button
        displayRenovationsService.calculateTaskPagination(model, allTasks,false, false, query, tags, parentPage);

        RenovationRecord renovationRecord = renovationRecordService.getRenovationRecordById(id);

        List<Task> renovationRecordTasks = renovationRecord.getTasks();
        List<CalendarTask> calendarTasks = new ArrayList<>();
        for (Task renovationRecordTask : renovationRecordTasks) {
            calendarTasks.add(new CalendarTask(renovationRecordTask));
        }

        model.addAttribute("page", page);
        model.addAttribute("pageSize", pageSize);
        model.addAttribute("isLoggedIn", accountService.isUserLoggedIn());
        model.addAttribute("renovationRecord", renovationRecord);
        model.addAttribute("pageTitleUrl", baseURL);
        model.addAttribute("pageTitle", "My Renovations");
        model.addAttribute("query", query);
        model.addAttribute("isSearching", isSearching);
        model.addAttribute("renovationRecordTasks", calendarTasks);
        return "renovationRecordDetailsPage";
    }

    /**
     * Deletes a form response
     * @param id id of form response to delete
     * @param redirectAttributes used to pass messages to the redirected page
     * @return redirect to /myRenovations
     */
    @GetMapping("/{id}/delete")
    public String deleteRenovationRecord(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        logger.info("GET /{}/delete", id);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED") ) {
            return "redirect:/login";
        }

        String currentUser = accountService.getCurrentUserEmail();
        Account account = accountService.getAccountByEmail(currentUser);
        if (!accountService.checkRenovationRecordBelongsToUser(account, id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Renovation record does not belong to logged in user, please try another record");
        }

        renovationRecordService.deleteRenovationRecordById(id);
        redirectAttributes.addFlashAttribute("message", "Form deleted successfully.");
        return "redirect:/myRenovations";
    }


    /**
     * Goes to the browse renovations page
     * @param model (map-like) representation of results to be used by thymeleaf
     * @param page current page number
     * @param pageSize current page size
     * @return thymeleaf browseRenovationsPage
     */
    @GetMapping("/browseRenovationsPage")
    public String browseRenovationsPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "9") int pageSize,
            Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED") ) {
            return "redirect:/login";
        }

        // Page validation
        if (page <= 0) {
            page = 1;
        }
        if (pageSize <= 0) {
            pageSize = 9;  // default fallback until JS loads
        }

        Pageable pageable = PageRequest.of(page - 1, pageSize);
        Page<RenovationRecord> pagedPublicRenovationRecords = renovationRecordService.getAllPublicRenovationRecords(pageable);

        // If page exceeds total pages, set it to the last page
        if(page > pagedPublicRenovationRecords.getTotalPages() && pagedPublicRenovationRecords.getTotalPages() != 0) {
            page = pagedPublicRenovationRecords.getTotalPages();
            pagedPublicRenovationRecords = renovationRecordService.getAllPublicRenovationRecords(PageRequest.of(page - 1, pageSize));
        }

        String baseURL = "browseRenovationsPage?page=";
        displayRenovationsService.calculateRenovationRecordPagination(model, pagedPublicRenovationRecords, baseURL);

        model.addAttribute("records", pagedPublicRenovationRecords);
        return "browseRenovationsPage";
    }


    /**
     * Goes to renovation details page
     * @param id id of renovation record
     * @param model (map-like) representation of results to be used by thymeleaf
     * @param page of paginated tasks we are looking as (default is 1)
     * @param pageSize how many tasks to show per page
     * @param isSearching boolean value of whether the page has been reached via search result
     * @param query the search query string
     * @param tags the list of tags to filter by
     * @param parentPage the page number of the parent page (from the search page)
     * @return redirect to /renovationRecordDetailsPage
     */
    @GetMapping("/{id}/browseRenovationDetails")
    public String browseRenovationDetails(@PathVariable("id") Long id, Model model,
                                          @RequestParam(defaultValue = "1") int page,
                                          @RequestParam(defaultValue = "3") int pageSize, // dynamic size
                                          @RequestParam(value = "isSearching", defaultValue = "false") boolean isSearching,
                                          @RequestParam(value = "query", defaultValue = "") String query,
                                          @RequestParam(value = "tags", required = false) List<String> tags,
                                          @RequestParam(value = "parentPage", defaultValue = DEFAULT_FIRST_PAGE) int parentPage) {
        logger.info("GET /{}/browseRenovationDetails", id);

        RenovationRecord record = renovationRecordService.getRenovationRecordById(id);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED") ) {
            return "redirect:/login";
        }

        model.addAttribute("isLoggedIn", accountService.isUserLoggedIn());

        String currentUser = accountService.getCurrentUserEmail();
        Account account = accountService.getAccountByEmail(currentUser);
        if (!accountService.checkRenovationRecordBelongsToUser(account, id)) {
            logger.info("Renovation record does not belong to user");
            model.addAttribute("userOwnsRecord",false);
            if(!(record.getIsPublic())){
                logger.info("Renovation record does not belong to user and is not public");
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Renovation record does not belong to logged in user, please try another record");
            }
        }
        else {
            logger.info("Renovation record belongs to user");
            model.addAttribute("userOwnsRecord",true);
        }

        // Page validation
        if (page <= 0) {
            page = 1;
        }
        if (pageSize <= 0) {
            pageSize = 9;  // default fallback until JS loads
        }

        Pageable pageable = PageRequest.of(page - 1, pageSize);
        Page<Task> allTasks = taskService.getPageableTasksFromRenovationId(id,pageable);

        if(page > allTasks.getTotalPages() && allTasks.getTotalPages() != 0) {
            page = allTasks.getTotalPages();
            allTasks = taskService.getPageableTasksFromRenovationId(id,(PageRequest.of(page - 1, pageSize)));
        }

        // Last variable isSearching determines the activation of the back to search results button
        displayRenovationsService.calculateTaskPagination(model, allTasks,true, isSearching, query, tags, parentPage);

        List<Task> renovationRecordTasks = record.getTasks();
        List<CalendarTask> calendarTasks = new ArrayList<>();
        for (Task renovationRecordTask : renovationRecordTasks) {
            calendarTasks.add(new CalendarTask(renovationRecordTask));
        }

        model.addAttribute("renovationRecordTasks", calendarTasks);
        model.addAttribute("renovationRecord", record);
        model.addAttribute("query", query);

        model.addAttribute("isSearching", isSearching);
        model.addAttribute("parentPage", parentPage);
        model.addAttribute("tags", tags);

        String baseURL = "/browseRenovationsPage";
        model.addAttribute("pageTitleUrl", baseURL);
        model.addAttribute("pageTitle", "Browse Renovations");
        return "renovationRecordDetailsPage";
    }

    /**
     * Saves the is public status to the database, and sends success response back to Javascript
     * @param isPublic boolean value to update in DB
     * @param renovationId renovation record to update isPublic val
     * @return response entity
     */
    @PostMapping("/editIsPublic")
    public ResponseEntity<String> isPublic(@RequestParam String isPublic, @RequestParam Long renovationId) {
        RenovationRecord renovationRecord = renovationRecordService.getRenovationRecordById(renovationId);
        renovationRecord.setIsPublic(Boolean.parseBoolean(isPublic));
        renovationRecordService.save(renovationRecord);
        return ResponseEntity.ok("Successfully toggled record public to: " + isPublic); // Success message
    }


    /**
     * Adds a tag to the renovation record and saves it to database
     *
     * @param tagName      Name of the tag
     * @param renovationId ID of the record the tag should be linked to
     * @return ResponseEntity with status and message
     */
    @PostMapping("/addTag")
    public ResponseEntity<String> addTag(@RequestParam String tagName, @RequestParam Long renovationId) {
        // Fetch the renovation record
        RenovationRecord renovationRecord = renovationRecordService.getRenovationRecordById(renovationId);

        // Validate the tag using tagValidator
        Map<String, String> errored = tagValidator.validateTag(tagName, renovationRecord.getTags());
        if (Objects.equals(errored.get("errored"), "true")) {
            return ResponseEntity.badRequest().body(errored.get("message")); // 400 Bad Request
        }

        // Create or retrieve the tag
        Tag tag = tagService.getTag(tagName);

        // Add tag to renovation
        boolean isCreated = renovationRecordService.addTagToRenovationRecord(renovationId, tag);
        HttpHeaders responseHeaders = new HttpHeaders();

        if (isCreated) {
            responseHeaders.set("tagId", String.valueOf(tag.getId()));
            return new ResponseEntity<>("Tag added successfully!", responseHeaders, HttpStatus.CREATED); // 201 Created
        } else {
            return new ResponseEntity<>("Tags must be unique", responseHeaders, HttpStatus.NOT_ACCEPTABLE); // 406
        }
    }

    /**
     * Removes a tag from a renovation record and updates it in the database
     * @param tagId id of the tag
     * @param renovationId id of the record the tag should be linked to
     * @return response entity
     */
    @PostMapping("removeTag")
    public ResponseEntity<String> removeTag(@RequestParam int tagId, @RequestParam Long renovationId) {
        RenovationRecord renovationRecord = renovationRecordService.getRenovationRecordById(renovationId);
        renovationRecordService.removeTagFromRenovationRecord(renovationRecord, tagId);
        tagService.checkTagIsOwned(tagId);
        return ResponseEntity.ok("Tag removed successfully!");
    }

    /**
     * Handles GET requests for the renovation search results page.
     * <p>
     * This controller method retrieves and displays renovation records and user results
     * based on the provided search parameters, including query text, tags, pagination
     * settings for both records and users, and the currently active results tab.
     * </p>
     *
     * @param query        Optional search query string to filter renovation records by title,
     *                     description, or other searchable fields.
     * @param tags         Optional list of tags used to filter renovation records.
     * @param recordPage   The current page number for renovation record results. Defaults to the first page.
     * @param recordPageSize The number of renovation records to display per page.
     * @param userPage     The current page number for user results (if the "users" tab is active).
     *                     Defaults to the first page.
     * @param userPageSize The number of users to display per page. Defaults to
     * @param activeTab    The currently active tab in the UI (e.g., "renovations" or "users").
     *                     Determines which type of results to prioritize for display.
     * @param parentPage   The page number of the parent view that navigated to this results page.
     *                     Useful for returning back to the correct context. Defaults to 1.
     * @param session      The HTTP session, used to store or retrieve user-specific state
     * @param model        The Spring used to pass attributes to the Thymeleaf view.
     *
     * @return The name of the Thymeleaf template to render (typically "renovationSearchResultsPage").
     */
    @GetMapping("/renovationSearchResultsPage")
    public String showSearchResults(
            @RequestParam(value = "query", required = false, defaultValue = DEFAULT_QUERY) String query,
            @RequestParam(value = "tags", required = false) List<String> tags,
            @RequestParam(value = "recordPage", defaultValue = DEFAULT_FIRST_PAGE) int recordPage,
            @RequestParam(value = "recordPageSize", defaultValue = DEFAULT_PAGE_SIZE) int recordPageSize,
            @RequestParam(value = "userPage", defaultValue = DEFAULT_FIRST_PAGE) int userPage,
            @RequestParam(value = "userPageSize", defaultValue = DEFAULT_PAGE_SIZE) int userPageSize,
            @RequestParam(value = "activeTab", defaultValue = "renovations") String activeTab,
            @RequestParam(value = "parentPage", required = false, defaultValue = "1") int parentPage,
            HttpSession session,
            Model model) {

        logger.info("GET /renovationSearchResultsPage query='{}' tags={} recordPage={} userPage={}",
                query, tags, recordPage, userPage);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")) {
            return "redirect:/login";
        }

        // Get account
        String accountEmail = accountService.getCurrentUserEmail();
        Account account = accountService.getAccountByEmail(accountEmail);
        Long accountId = account.getId();

        // Call service to handle pagination
        var paged = displayRenovationsService.paginateRenovations(
                accountId, query, tags, recordPage, recordPageSize, userPage, userPageSize
        );
        recordPage     = paged.recordPage();
        userPage       = paged.userPage();
        recordPageSize = paged.recordPageSize();
        userPageSize   = paged.userPageSize();

        // Get a representation of pagination from the service
        Page<RenovationRecord> recordPageResult = paged.recordPageResult();

        Page<Account> usersPageResult =
                displayRenovationsService.getUsersPageResult(query, userPage, userPageSize);

        // Handle urls for pagination support
        var q = displayRenovationsService.encodeQueryAndBuildTagsPart(query, tags);
        String encodedQuery = q.encodedQuery();
        String tagsPart     = q.tagsPart();
        String recordBaseUrl = displayRenovationsService.buildRecordBaseUrl(
                encodedQuery, tagsPart.toString(), userPage, userPageSize, parentPage);
        String usersBaseUrl = displayRenovationsService.buildUsersBaseUrl(
                encodedQuery, tagsPart.toString(), recordPage, recordPageSize, parentPage);

        displayRenovationsService.calculateRenovationRecordPagination(model, recordPageResult, recordBaseUrl);

        // Search
        model.addAttribute("isSearching", true);
        model.addAttribute("query", query);
        model.addAttribute("tags", tags);
        model.addAttribute("activeTab", activeTab);

        // Renovations
        model.addAttribute("records", recordPageResult);
        model.addAttribute("recordsEmptyCheck", recordPageResult.getContent());
        model.addAttribute("recordCurrentPage", recordPage);
        model.addAttribute("recordTotalPages", Math.max(recordPageResult.getTotalPages(), 1));
        model.addAttribute("recordBaseUrl", recordBaseUrl);

        // Users
        model.addAttribute("pagedUsers", usersPageResult);
        model.addAttribute("usersCurrentPage", userPage);
        model.addAttribute("usersTotalPages", Math.max(usersPageResult.getTotalPages(), 1));
        model.addAttribute("usersBaseUrl", usersBaseUrl);

        // Page Size
        model.addAttribute("recordPageSize", recordPageSize);
        model.addAttribute("userPageSize", userPageSize);
        model.addAttribute("parentPage", parentPage);

        boolean isRenovations = "renovations".equalsIgnoreCase(activeTab);

        session.setAttribute("searchContext", Map.of(
                "query", query,
                "tags", tags == null ? List.of() : tags,
                "activeTab", isRenovations ? "renovations" : "users",
                "parentPage", parentPage,

                "recordPage", recordPage,
                "recordPageSize", recordPageSize,

                "userPage", userPage,
                "userPageSize", userPageSize
        ));

        return "renovationSearchResultsPage";
    }



}
