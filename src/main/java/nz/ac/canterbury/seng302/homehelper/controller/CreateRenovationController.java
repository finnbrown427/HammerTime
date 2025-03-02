package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.FormResult;
import nz.ac.canterbury.seng302.homehelper.service.FormService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;

/**
 * Controller for form example.
 * Note the @link{Autowired} annotation giving us access to the @lnik{FormService} class automatically
 */
@Controller
public class CreateRenovationController {
    Logger logger = LoggerFactory.getLogger(CreateRenovationController.class);

    private final FormService formService;

    @Autowired
    public CreateRenovationController(FormService formService) {
        this.formService = formService;
    }
    /**
     * Gets form to be displayed, includes the ability to display results of previous form when linked to from POST form
     * @param displayName previous name entered into form to be displayed
     * @param displayRenovationDescription description of renovation to be displayed
     * @param displayRooms display the actual list of rooms
     * @param model (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @return thymeleaf demoFormTemplate
     */

    @GetMapping("/form")
    public String form(@RequestParam(name="displayName", required = false, defaultValue = "") String displayName,
                       @RequestParam(name="displayRenovationDescription", required = false, defaultValue = "") String displayRenovationDescription,
                       @RequestParam(name="errorMessages", required = false) String errorMessage,
                       @RequestParam(name="displayRooms", required = false, defaultValue = "") String displayRooms,
                       Model model) {
        logger.info("GET /form");
        model.addAttribute("displayName", displayName.trim());
        model.addAttribute("displayRenovationDescription", displayRenovationDescription.trim());
        model.addAttribute("isJava", displayRenovationDescription.equalsIgnoreCase("java"));
        model.addAttribute("displayRooms", displayRooms.trim());
        model.addAttribute("errorMessage", errorMessage); // Make sure errors persist

        return "CreateRenovationForm";
    }

    /**
     * Returns the entered renovated houses name, description and list of rooms
     * @param name name of house
     * @param renovationDescription users favourite programming language
     * @param myUL the list of rooms
     * @param model (map-like) representation of name, language and isJava boolean for use in thymeleaf,
     *              with values being set to relevant parameters provided
     * @return thymeleaf demoFormTemplate
     */
    @PostMapping("/form/responses")
    public String submitForm( @RequestParam(name="name") String name,
                              @RequestParam(name = "renovationDescription") String renovationDescription,
                              @RequestParam(name = "rooms", required = false) List<String> myUL,
                              Model model) {
        logger.info("POST /form");


        formService.checkNameUniqueness(name);
        String nameValidityRegex = "^[a-zA-Z0-9ßàèìòùÀÈÌÒÙáéíóúýÁÉÍÓÚÝâêîôûÂÊÎÔÛäëïöüÿÄËÏÖÜŸãñõÃÑÕåÅæÆœŒçÇðÐøØ_-]+$";

        if (name == null || name.trim().isEmpty()) { //Check name isn't empty
            model.addAttribute("errorMessage", "Renovation record name cannot be empty");

            model.addAttribute("displayName", name);
            model.addAttribute("displayRenovationDescription", renovationDescription.trim());
            model.addAttribute("displayRooms", myUL);

            return "redirect:/form/responses";
        }
        if (!formService.checkNameUniqueness(name)) {
            model.addAttribute("errorMessage", "Renovation names must be unique");

            model.addAttribute("displayName", name);
            model.addAttribute("displayRenovationDescription", renovationDescription.trim());
            model.addAttribute("displayRooms", myUL);

            return "redirect:/form/responses";
        }
        if (myUL != null) {
            for (String ul : myUL) {
                if (!ul.matches(nameValidityRegex)) {
                    model.addAttribute("errorMessage", "Room names must only include letters, " +
                            "numbers, spaces, dots, hyphens or apostrophes");

                    model.addAttribute("displayName", name);
                    model.addAttribute("displayRenovationDescription", renovationDescription.trim());
                    model.addAttribute("displayRooms", myUL);

                    return "redirect:/form/responses";
                }
            }
        }

        if (!name.matches(nameValidityRegex)) { //Checks name against regular expression for character validation
            model.addAttribute("errorMessage", "Renovation record name must only include letters, " +
                    "numbers, spaces, dots, hyphens or apostrophes");

            model.addAttribute("displayName", name.trim());
            model.addAttribute("displayRenovationDescription", renovationDescription.trim());
            model.addAttribute("displayRooms", myUL);

            return "CreateRenovationForm";
        } else if (renovationDescription.length() > 512) { //Check if renovation description is longer than character limit then errors
            logger.warn("Renovation description is too long (max 512 characters)");
            model.addAttribute("errorMessage", "Renovation description is too long (max 512 characters)");

            model.addAttribute("displayName", name.trim());
            model.addAttribute("displayRenovationDescription", renovationDescription.trim());
            model.addAttribute("displayRooms", myUL);

            return "CreateRenovationForm";
        } else {
            try {
                formService.addFormResult(new FormResult(name, renovationDescription, myUL));
                model.addAttribute("displayName", name);
                model.addAttribute("displayRenovationDescription", renovationDescription);
                model.addAttribute("displayRooms", myUL);
                model.addAttribute("isJava", renovationDescription.equalsIgnoreCase("java"));
                return "redirect:/form";
            } catch (IllegalArgumentException e) {
                logger.warn("Form submission error: " + e.getMessage());
                model.addAttribute("name", name.trim());
                model.addAttribute("renovationDescription", renovationDescription.trim());
                model.addAttribute("rooms", myUL);
                model.addAttribute("errorMessage", "Invalid input: " + e.getMessage());
            }
            return "CreateRenovationForm";
        }
    }

    @PostMapping("form/roomCheck")
    public void roomNameValidation( @RequestParam(name="room") String room) {

    }

    /**
     * Gets all form responses
     * @param name optional string to search on name (partial matching)
     * @param model (map-like) representation of results to be used by thymeleaf
     * @return thymeleaf demoResponseTemplate
     */
    @GetMapping("/form/responses")
    public String responses(@RequestParam(value = "name", required = false) String name, Model model) {
        logger.info("GET /form/responses");
        model.addAttribute("responses", formService.getFormResults(name));
        return "myRenovationsPage";
    }
}
