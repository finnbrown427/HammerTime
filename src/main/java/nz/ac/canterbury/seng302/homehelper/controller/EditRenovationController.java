package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.FormResult;
import nz.ac.canterbury.seng302.homehelper.service.FormService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Controller for form example.
 * Note the @link{Autowired} annotation giving us access to the @lnik{FormService} class automatically
 */
@Controller
@RequestMapping("/editForm")
public class EditRenovationController {
    Logger logger = LoggerFactory.getLogger(EditRenovationController.class);

    private final FormService formService;

    @Autowired
    public EditRenovationController(FormService formService) {
        this.formService = formService;
    }

    /**
     * Gets all form responses
     * @param name optional string to search on name (partial matching)
     * @param model (map-like) representation of results to be used by thymeleaf
     * @return thymeleaf myRenovations template
     */
    @GetMapping("/editForm/form/responses")
    public String responses(@RequestParam(value = "name", required = false) String name, Model model) {
        logger.info("GET /form/responses");
        model.addAttribute("responses", formService.getFormResults(name));
        return "myRenovationsPage";
    }

    /**
     * This method assists in edit form autofill
     * @param id from url, which determines form data to load
     * @param model model for accessing in html file
     * @author gho74
     */
    @GetMapping("/editForm/{id}")
    public String editForm(@PathVariable("id") Long id, Model model) {
        FormResult formResult = formService.getFormResultById(id);
        if (formResult == null) {
            // Handle the case when the formResult is not found
            model.addAttribute("errorMessage", "Form not found.");
            return "errorPage"; // or redirect to an error page
        }
        model.addAttribute("formResult", formResult);
        return "editRenovationsPage"; // ensure this matches your template name
    }

    /**
     * Updates form with new data, calling interactions with database
     * @param formResult form result to
     * @param redirectAttributes redirected data
     * @return redirects to my renovations
     */
    @PostMapping("/editForm/{id}/update")
    public String updateForm(@PathVariable("id") Long id, @ModelAttribute("formResult") FormResult formResult, RedirectAttributes redirectAttributes) {
        formResult.setId(id);

        logger.info("Updating Form with ID: " + formResult.getId());

        formService.updateFormResult(formResult);
        redirectAttributes.addFlashAttribute("message", "Form updated successfully.");

        return "redirect:/editForm/form/responses";
    }




}
