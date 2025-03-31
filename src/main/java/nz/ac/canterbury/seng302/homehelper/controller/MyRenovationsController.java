package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class MyRenovationsController {
    Logger logger = LoggerFactory.getLogger(MyRenovationsController.class);
    private final RenovationRecordService renovationRecordService;
    private final AccountService accountService;


    public MyRenovationsController(RenovationRecordService renovationRecordService, AccountService accountService) {
        this.renovationRecordService = renovationRecordService;
        this.accountService = accountService;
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

        String accountEmail = accountService.getCurrentUserEmail();
        Account account = accountService.getAccountByEmail(accountEmail);
        Long accountId = account.getId();

        model.addAttribute("responses", renovationRecordService.getRenovationRecord(accountId));
        return "myRenovationsPage";
    }

    /**
     * Shows the myRenovationsPage
     * @param model (map-like) representation of results to be used by thymeleaf
     * @return thymeleaf myRenovationsPage
     */
    @GetMapping("/myRenovationsPage")
    public String showMyRenovationsPage(Model model) {
        String accountEmail = accountService.getCurrentUserEmail();
        Account account = accountService.getAccountByEmail(accountEmail);
        Long accountId = account.getId();

        model.addAttribute("responses", renovationRecordService.getRenovationRecord(accountId));
        return "myRenovationsPage";
    }

    /**
     * Deletes a form response
     * @param id id of form response to delete
     * @param redirectAttributes used to pass messages to the redirected page
     * @return redirect to /myRenovationsPage
     */
    @GetMapping("/{id}/delete")
    public String deleteForm(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        renovationRecordService.deleteRenovationRecordById(id);
        redirectAttributes.addFlashAttribute("message", "Form deleted successfully.");
        return "redirect:/myRenovationsPage";
    }




}
