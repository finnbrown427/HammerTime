package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.AuthenticationService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.TagService;
import nz.ac.canterbury.seng302.homehelper.validation.TagValidator;
import org.hibernate.annotations.NotFound;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

import java.util.List;

@Controller
public class MyRenovationsController {
    Logger logger = LoggerFactory.getLogger(MyRenovationsController.class);
    private final RenovationRecordService renovationRecordService;
    private final AccountService accountService;
    private final AuthenticationService authenticationService = new AuthenticationService();
    private final TagService tagService;
    private final TagValidator tagValidator = new TagValidator();



    public MyRenovationsController(RenovationRecordService renovationRecordService, AccountService accountService, TagService tagService) {
        this.renovationRecordService = renovationRecordService;
        this.accountService = accountService;
        this.tagService = tagService;
    }

    /**
     * Gets all form responses
     * @param name optional string to search on name (partial matching)
     * @param model (map-like) representation of results to be used by thymeleaf
     * @return thymeleaf demoResponseTemplate
     */
    @GetMapping("/myRenovations")
    public String responses(@RequestParam(value = "name", required = false) String name, Model model) {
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
     * Deletes a form response
     * @param id id of form response to delete
     * @param redirectAttributes used to pass messages to the redirected page
     * @return redirect to /myRenovations
     */
    @GetMapping("/{id}/delete")
    public String deleteForm(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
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
     * Goes to renovation details page
     * @param id id of renovation record
     * @param page of paginated tasks we are looking at
     *             (default is 1)
     * @param pageSize how many tasks to show per page
     * @return redirect to /renovationRecordDetailsPage
     */
    @GetMapping("/{id}/renovationDetails")
    public String renovationDetails(@PathVariable("id") Long id,
                                    @RequestParam(defaultValue = "1") int page,
                                    @RequestParam(defaultValue = "3") int pageSize, // dynamic size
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
        int totalPages = (int) Math.ceil((double) allTasks.size() / pageSize);
        int fromIndex = Math.min((page - 1) * pageSize, allTasks.size());
        int toIndex = Math.min(fromIndex + pageSize, allTasks.size());

        List<Task> pagedTasks = allTasks.subList(fromIndex, toIndex);

        model.addAttribute("totalTasks", allTasks.size());
        model.addAttribute("pagedTasks", pagedTasks);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("baseUrl", "renovationDetails?page=");
        model.addAttribute("pageSize", pageSize);
        model.addAttribute("renovationRecord", renovationRecordService.getRenovationRecordById(id));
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
        return ResponseEntity.ok("Successfully made record public!"); // Success message
    }

    /**
     * Adds a tag to the renovation record and saves it to database
     * @param tagName name of the tag
     * @param renovationId id of the record the tag should be linked to
     * @return response entity
     */
    @PostMapping("/addTag")
    public ResponseEntity<String> addTag(@RequestParam String tagName,
                                         @RequestParam Long renovationId,
                                         @RequestParam Model model) {
        boolean errored = tagValidator.validateTag(tagName, model);
        if (!errored) {
            return ResponseEntity.badRequest().body("Invalid tag name");
        }
        logger.info("tagName = " +  tagName);
        RenovationRecord renovationRecord = renovationRecordService.getRenovationRecordById(renovationId);
        Tag newTag = new Tag(tagName);
        tagService.saveTag(newTag);
        renovationRecord.addTag(newTag);
        renovationRecordService.save(renovationRecord);
        return ResponseEntity.ok("Tag added successfully!");
    }

    @PostMapping("removeTag")
    public ResponseEntity<String> removeTag(@RequestParam int tagId, @RequestParam Long renovationId) {
        RenovationRecord renovationRecord = renovationRecordService.getRenovationRecordById(renovationId);
        renovationRecordService.removeTagFromRenovationRecord(renovationRecord, tagId);
        return ResponseEntity.ok("Tag removed successfully!");
    }
}
