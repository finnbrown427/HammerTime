package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.AuthenticationService;
import nz.ac.canterbury.seng302.homehelper.service.DisplayRenovationsService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.TagService;
import nz.ac.canterbury.seng302.homehelper.validation.TagValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.Objects;

@Controller
public class DisplayRenovationsController {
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

    public DisplayRenovationsController(RenovationRecordService renovationRecordService, AccountService accountService, DisplayRenovationsService displayRenovationsService, TagService tagService) {
        this.renovationRecordService = renovationRecordService;
        this.accountService = accountService;
        this.tagService = tagService;
        this.displayRenovationsService = displayRenovationsService;
    }

    /**
     * Gets all form responses
     * @param name optional string to search on name (partial matching)
     * @param model (map-like) representation of results to be used by thymeleaf
     * @return thymeleaf demoResponseTemplate
     */
    @GetMapping("/myRenovations")
    public String myRenovationsPage(@RequestParam(value = "name", required = false) String name, Model model) {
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
     * @return redirect to /renovationRecordDetailsPage
     */
    @GetMapping("/{id}/renovationDetails")
    public String renovationDetails(@PathVariable("id") Long id,
                                    @RequestParam(defaultValue = "1") int page,
                                    @RequestParam(defaultValue = "3") int pageSize, // dynamic size
                                    @RequestParam(value = "isSearching", defaultValue = "false") boolean isSearching,
                                    @RequestParam(value = "query", defaultValue = "") String query,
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

        // Pagination bar logic/page number calculation from ChatGPT
        List<Task> allTasks = renovationRecordService.getRenovationRecordById(id).getTasks();
        displayRenovationsService.calculateTaskPagination(model,allTasks,page, pageSize, false);

        // User access attributes
        model.addAttribute("isLoggedIn", accountService.isUserLoggedIn());
        model.addAttribute("renovationRecord", renovationRecordService.getRenovationRecordById(id));
        model.addAttribute("pageTitleUrl", "/myRenovations");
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

        List<RenovationRecord> publicRenovationRecords = renovationRecordService.getAllPublicRenovationRecords();
        String baseURL = "browseRenovationsPage?page=";
        displayRenovationsService.calculateRenovationRecordPagination(model, publicRenovationRecords, page, pageSize, baseURL);

        model.addAttribute("records", publicRenovationRecords);
        return "browseRenovationsPage";
    }

    /**
     * Goes to renovation details page
     * @param id id of renovation record
     * @param page of paginated tasks we are looking at
     *             (default is 1)
     * @param pageSize how many tasks to show per page
     * @return redirect to /renovationRecordDetailsPage
     */
    @GetMapping("/{id}/browseRenovationDetails")
    public String browseRenovationDetails(@PathVariable("id") Long id, Model model,
                                          @RequestParam(defaultValue = "1") int page,
                                          @RequestParam(defaultValue = "3") int pageSize // dynamic size
    ) {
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

        // Pagination bar logic/page number calculation from ChatGPT
        List<Task> allTasks = renovationRecordService.getRenovationRecordById(id).getTasks();
        displayRenovationsService.calculateTaskPagination(model,allTasks,page, pageSize, true);

        model.addAttribute("renovationRecord", record);
        model.addAttribute("pageTitleUrl", "/browseRenovationsPage");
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

        HashMap<String, String> errored = tagValidator.validateTag(tagName, renovationRecord);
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
                                    @RequestParam(defaultValue = DEFAULT_FIRST_PAGE) int page,
                                    @RequestParam(defaultValue = DEFAULT_PAGE_SIZE) int pageSize,
                                    Model model) {
        logger.info("GET /renovationSearchResultsPage with query: '{}'", query);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED") ) {
            return "redirect:/login";
        }

        String accountEmail = accountService.getCurrentUserEmail();
        Account account = accountService.getAccountByEmail(accountEmail);
        Long accountId = account.getId();

        List<RenovationRecord> privateResults = renovationRecordService.searchMyRenovationRecords(accountId, query);
        List<RenovationRecord> publicResults = renovationRecordService.searchPublicRecords(query);

        List<RenovationRecord> combined = new ArrayList<>(privateResults);
        Set<Long> seenIds = privateResults.stream()
                .map(RenovationRecord::getId)
                .collect(Collectors.toSet());

        for (RenovationRecord r : publicResults) {
            if (seenIds.add(r.getId())) {
                combined.add(r);
            }
        }

        String baseURL = "renovationSearchResultsPage?query=" + UriUtils.encode(query, StandardCharsets.UTF_8) + "&page=";
        displayRenovationsService.calculateRenovationRecordPagination(model, combined, page, pageSize, baseURL);

        boolean isSearching = true;
        model.addAttribute("isSearching", isSearching);
        model.addAttribute("records", combined);
        model.addAttribute("query", query);
        return "renovationSearchResultsPage";
    }

}
