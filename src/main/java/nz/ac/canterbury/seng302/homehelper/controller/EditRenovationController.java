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

import java.util.Arrays;
import java.util.List;

/**
 * Controller for form example.
 * Note the @link{Autowired} annotation giving us access to the @link{FormService} class automatically
 */
@Controller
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
        System.out.println("responses reached");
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
        System.out.println("edit form reached");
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
    public String updateForm(@PathVariable("id") Long id, @ModelAttribute("formResult") FormResult formResult, RedirectAttributes redirectAttributes, Model model) {
        formResult.setId(id);
        System.out.println("update form reached");

        String name = formResult.getName();
        String renovationDescription = formResult.getRenovationDescription();
        List<String> rooms = formResult.getRooms();

        formService.checkNameUniqueness(name);
        String nameValidityRegex = "^[a-zA-Z0-9ßàèìòùÀÈÌÒÙáéíóúýÁÉÍÓÚÝâêîôûÂÊÎÔÛäëïöüÿÄËÏÖÜŸãñõÃÑÕåÅæÆœŒçÇðÐøØ_ -]+$"; //Allowed characters

        if (name == null || name.trim().isEmpty()) { //Check name isn't empty
            model.addAttribute("errorMessage", "Renovation record name cannot be empty");

            model.addAttribute("name", name);
            model.addAttribute("renovationDescription", renovationDescription.trim());
            model.addAttribute("rooms", rooms);

            return "editRenovationsPage";
        }
        if (!formService.checkNameUniqueness(name)) { //TODO: Allow name to be kept as current name with triggering this error
            model.addAttribute("errorMessage", "Renovation names must be unique");

            model.addAttribute("name", name);
            model.addAttribute("renovationDescription", renovationDescription.trim());
            model.addAttribute("rooms", rooms);

            return "editRenovationsPage";
        }
        if (rooms != null) {
            for (String room : rooms) {
                if (!room.matches(nameValidityRegex)) {
                    model.addAttribute("errorMessage", "Room names must only include letters, " +
                            "numbers, spaces, dots, hyphens or apostrophes");

                    model.addAttribute("name", name);
                    model.addAttribute("renovationDescription", renovationDescription.trim());
                    model.addAttribute("rooms", rooms);

                    return "editRenovationsPage";
                }
            }
        }
        if (!name.matches(nameValidityRegex)) { //Checks name against regular expression for character validation
            model.addAttribute("errorMessage", "Renovation record name must only include letters, " +
                    "numbers, spaces, dots, hyphens or apostrophes");

            model.addAttribute("name", name);
            model.addAttribute("renovationDescription", renovationDescription.trim());
            model.addAttribute("rooms", rooms);

            return "editRenovationsPage";
        } else if (renovationDescription.length() > 512) { //Check if renovation description is longer than character limit then errors
            logger.warn("Renovation description is too long (max 512 characters)");
            model.addAttribute("errorMessage", "Renovation description is too long (max 512 characters)");

            model.addAttribute("name", name);
            model.addAttribute("renovationDescription", renovationDescription.trim());
            model.addAttribute("rooms", rooms);

            return "editRenovationsPage";
        }

        logger.info("Updating Form with ID: " + formResult.getId());

        formService.updateFormResult(formResult);
        redirectAttributes.addFlashAttribute("message", "Form updated successfully.");

        return "redirect:/editForm/form/responses";
    }




}
