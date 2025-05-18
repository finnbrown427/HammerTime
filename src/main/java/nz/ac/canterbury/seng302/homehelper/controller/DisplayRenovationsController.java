package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.Account;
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
import java.util.Objects;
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

        model.addAttribute("isLoggedIn", accountService.isUserLoggedIn());
        model.addAttribute("renovationRecord", renovationRecordService.getRenovationRecordById(id));
        model.addAttribute("pageTitleUrl", baseURL);
        model.addAttribute("pageTitle", "My Renovations");
        model.addAttribute("query", query);
        model.addAttribute("isSearching", isSearching);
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

        model.addAttribute("renovationRecord", record);
        model.addAttribute("query", query);

        model.addAttribute("isSearching", isSearching);
        model.addAttribute("parentPage", parentPage);
        model.addAttribute("tags", tags);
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
     * @param tagName name of the tag
     * @param renovationId id of the record the tag should be linked to
     * @return response entity
     */
    @PostMapping("/addTag")
    public ResponseEntity<String> addTag(@RequestParam String tagName, @RequestParam Long renovationId) {
        RenovationRecord renovationRecord = renovationRecordService.getRenovationRecordById(renovationId);

        Map<String, String> errored = tagValidator.validateTag(tagName, renovationRecord.getTags());
        if (Objects.equals(errored.get("errored"), "true")) {
            return ResponseEntity.badRequest().body(errored.get("message"));
        }

        Tag tag = tagService.getTag(tagName);
        boolean isCreated = renovationRecordService.addTagToRenovationRecord(renovationId, tag);
        HttpHeaders responseHeaders = new HttpHeaders();
        if (isCreated){
            responseHeaders.set("tagId", tag.getId().toString());
            return new ResponseEntity<>("Tag added successfully!", responseHeaders, HttpStatus.CREATED);
        } else {
            return new ResponseEntity<>("Tags must be unique", responseHeaders, HttpStatus.NOT_ACCEPTABLE);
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
     * Processes search queries to return both private records owned by the user and public renovation records
     * matching the search query. It combines the private and public results, and then applies pagination
     *
     * @param query the search query string
     * @param page the current page number for pagination
     * @param pageSize the number of records to display per page
     * @param model the model to hold attributes for rendering the view
     * @return renovationSearchResultsPage template page
     */
    @GetMapping("/renovationSearchResultsPage")
    public String showSearchResults(@RequestParam(value = "query", required = false, defaultValue = DEFAULT_QUERY) String query,
                                    @RequestParam(value = "tags", required = false) List<String> tags,
                                    @RequestParam(defaultValue = DEFAULT_FIRST_PAGE) int page,
                                    @RequestParam(defaultValue = DEFAULT_PAGE_SIZE) int pageSize,
                                    Model model) {
        logger.info("GET /renovationSearchResultsPage with query: '{}'", query);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")) {
            return "redirect:/login";
        }

        String accountEmail = accountService.getCurrentUserEmail();
        Account account = accountService.getAccountByEmail(accountEmail);
        Long accountId = account.getId();

        // Page validation
        if (page <= 0) {
            page = 1;
        }
        if (pageSize <= 0) {
            pageSize = 9;  // fallback
        }

        // Fetch all matching records first (owned + public)
        List<RenovationRecord> searchOwned = renovationRecordService.searchMyRenovationRecords(accountId, query);
        List<RenovationRecord> searchPublic = renovationRecordService.searchPublicRecords(query);

        Set<RenovationRecord> searchSet = new LinkedHashSet<>();
        searchSet.addAll(searchOwned);
        searchSet.addAll(searchPublic);

        Set<RenovationRecord> combinedSet = new LinkedHashSet<>();

        if (tags != null && !tags.isEmpty()) {
            List<RenovationRecord> tagOwned = new ArrayList<>();
            List<RenovationRecord> tagPublic = new ArrayList<>();
            for (String tag : tags) {
                tagOwned.addAll(renovationRecordService.searchMyRenovationRecordsByTag(accountId, tag));
                tagPublic.addAll(renovationRecordService.searchPublicRecordsByTag(tag));
            }

            Set<RenovationRecord> tagSet = new LinkedHashSet<>();
            tagSet.addAll(tagOwned);
            tagSet.addAll(tagPublic);

            combinedSet.addAll(tagSet);
            // Take the intersection of tagSet and searchSet
            combinedSet.retainAll(searchSet);
        } else {
            combinedSet.addAll(searchSet);
        }

        List<RenovationRecord> combinedList = new ArrayList<>(combinedSet);

        // Manual pagination
        int total = combinedList.size();
        int fromIndex = Math.min((page - 1) * pageSize, total);
        int toIndex = Math.min(fromIndex + pageSize, total);
        List<RenovationRecord> paginated = combinedList.subList(fromIndex, toIndex);
        Page<RenovationRecord> pageResult = new PageImpl<>(paginated, PageRequest.of(page - 1, pageSize), total);

        // If page exceeds total pages, redirect to last page
        if (page > pageResult.getTotalPages() && pageResult.getTotalPages() != 0) {
            page = pageResult.getTotalPages();
            fromIndex = Math.min((page - 1) * pageSize, total);
            toIndex = Math.min(fromIndex + pageSize, total);
            paginated = combinedList.subList(fromIndex, toIndex);
            pageResult = new PageImpl<>(paginated, PageRequest.of(page - 1, pageSize), total);
        }

        StringBuilder baseURLBuilder = new StringBuilder("renovationSearchResultsPage?query=")
                .append(UriUtils.encode(query, StandardCharsets.UTF_8));

        if (tags != null && !tags.isEmpty()) {
            for (String tag : tags) {
                baseURLBuilder.append("&tags=").append(UriUtils.encode(tag, StandardCharsets.UTF_8));
            }
        }

            baseURLBuilder.append("&page=");
            String baseURL = baseURLBuilder.toString();
            displayRenovationsService.calculateRenovationRecordPagination(model, pageResult, baseURL);

        model.addAttribute("isSearching", true);
        model.addAttribute("records", pageResult);
        model.addAttribute("query", query);
        model.addAttribute("parentPage", page);
        model.addAttribute("tags", tags);
        return "renovationSearchResultsPage";
    }


}
