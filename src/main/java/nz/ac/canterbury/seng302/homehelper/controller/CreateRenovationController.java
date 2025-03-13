package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller for form example.
 * Note the @link{Autowired} annotation giving us access to the @lnik{RenovationRecordService} class automatically
 */
@Controller
public class CreateRenovationController {
    Logger logger = LoggerFactory.getLogger(CreateRenovationController.class);

    private final RenovationRecordService renovationRecordService;

    String nameValidityRegex = "^[a-zA-Z0-9ßàèìòùÀÈÌÒÙáéíóúýÁÉÍÓÚÝâêîôûÂÊÎÔÛäëïöüÿÄËÏÖÜŸãñõÃÑÕåÅæÆœŒçÇðÐøØ_.' -]+$"; //Allowed characters


    @Autowired
    public CreateRenovationController(RenovationRecordService renovationRecordService) {
        this.renovationRecordService = renovationRecordService;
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
        model.addAttribute("nameValidityRegex", nameValidityRegex);
        model.addAttribute("displayName", displayName.trim());
        model.addAttribute("displayRenovationDescription", displayRenovationDescription.trim());
        model.addAttribute("isJava", displayRenovationDescription.equalsIgnoreCase("java"));
        model.addAttribute("displayRooms", displayRooms.trim());
        model.addAttribute("errorMessage", errorMessage); // Make sure errors persist

        return "createRenovationForm";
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
    @PostMapping("/form")
    public String submitForm( @RequestParam(name="name") String name,
                              @RequestParam(name = "renovationDescription") String renovationDescription,
                              @RequestParam(name = "rooms", required = false) List<String> myUL,
                              Model model) {
        logger.info("POST /form");
        model.addAttribute("nameValidityRegex", nameValidityRegex);


        if (name == null || name.trim().isEmpty()) { //Check name isn't empty
            model.addAttribute("errorMessage", "Renovation record name cannot be empty");

            model.addAttribute("displayName", name);
            model.addAttribute("displayRenovationDescription", renovationDescription.trim());
            model.addAttribute("displayRooms", myUL);

            return "createRenovationForm";
        }
        if (!renovationRecordService.checkNameUniqueness(name)) {
            model.addAttribute("errorMessage", "Renovation names must be unique");

            model.addAttribute("displayName", name);
            model.addAttribute("displayRenovationDescription", renovationDescription.trim());
            model.addAttribute("displayRooms", myUL);

            return "createRenovationForm";
        }
        if (myUL != null) {
            for (String ul : myUL) {
                if (!ul.matches(nameValidityRegex)) {
                    model.addAttribute("errorMessage", "Renovation record room names must only " +
                            "include letters, numbers, spaces, dots, hyphens or apostrophes");

                    model.addAttribute("displayName", name);
                    model.addAttribute("displayRenovationDescription", renovationDescription.trim());
                    model.addAttribute("displayRooms", myUL);

                    return "createRenovationForm";
                }
            }
        }

        if (!name.matches(nameValidityRegex)) { //Checks name against regular expression for character validation
            model.addAttribute("errorMessage", "Renovation record name must only include letters, " +
                    "numbers, spaces, dots, hyphens or apostrophes");

            model.addAttribute("displayName", name.trim());
            model.addAttribute("displayRenovationDescription", renovationDescription.trim());
            model.addAttribute("displayRooms", myUL);

            return "createRenovationForm";
        } else if (renovationDescription.length() > 512) { //Check if renovation description is longer than character limit then errors
            logger.warn("Renovation description is too long (max 512 characters)");
            model.addAttribute("errorMessage", "Renovation record description must be 512 characters or less");

            model.addAttribute("displayName", name.trim());
            model.addAttribute("displayRenovationDescription", renovationDescription.trim());
            model.addAttribute("displayRooms", myUL);

            return "createRenovationForm";
        } else {
            try {
                renovationRecordService.addFormResult(new RenovationRecord(name, renovationDescription, myUL));
                model.addAttribute("displayName", name);
                model.addAttribute("displayRenovationDescription", renovationDescription);
               model.addAttribute("displayRooms", myUL);
                model.addAttribute("isJava", renovationDescription.equalsIgnoreCase("java"));
                return "redirect:/form/responses";
            } catch (IllegalArgumentException e) {
                logger.warn("Form submission error: " + e.getMessage());
                model.addAttribute("name", name.trim());
                model.addAttribute("renovationDescription", renovationDescription.trim());
                model.addAttribute("rooms", myUL);
                model.addAttribute("errorMessage", "Invalid input: " + e.getMessage());
            }
            return "createRenovationForm";
        }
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
        model.addAttribute("responses", renovationRecordService.getFormResults(name));
        return "myRenovationsPage";
    }

    /**
     * Adds room name to form, checks validity and sends message to AJAX request
     * @param roomName room to be checked and added
     * @param model model of form result on current form
     * @return reponse entity
     * @author gho74
     */
    @PostMapping("/add-room")
    public ResponseEntity<String> addRoom(@RequestParam String roomName, Model model) {

        List<String> rooms = (List<String>) model.getAttribute("displayRooms");
        if (rooms == null) {
            rooms = new ArrayList<>();
        }
        model.addAttribute("displayRooms", rooms);

        // Validate Room Name
        if (roomName == null || roomName.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Room name cannot be empty.");
        }

        if (!roomName.matches(nameValidityRegex)) {
            // Room name doesn't match regex, so remove it from the list
            rooms.remove(roomName);  // This will remove the room from the list if it's there

            // Return error message
            return ResponseEntity.badRequest().body("Renovation record room names must only include letters, numbers, " +
                    "spaces, dots, hyphens or apostrophes");
        }

        // Add Room if Valid
        //rooms.add(roomName);

        return ResponseEntity.ok("Room added successfully!"); // Success message
    }







}

