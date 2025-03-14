package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;


@Controller
public class RenovationFormController {
    Logger logger = LoggerFactory.getLogger(RenovationFormController.class);

    private final RenovationRecordService renovationRecordService;

    private final String nameValidityRegex = "^[a-zA-Z0-9ßàèìòùÀÈÌÒÙáéíóúýÁÉÍÓÚÝâêîôûÂÊÎÔÛäëïöüÿÄËÏÖÜŸãñõÃÑÕåÅæÆœŒçÇðÐøØ_.' -]+$"; //Allowed characters
    private String originalName;

    @Autowired
    public RenovationFormController(RenovationRecordService renovationRecordService) {
        this.renovationRecordService = renovationRecordService;
        this.originalName = "";
    }

    /**
     * Gets form to be displayed, includes the ability to display results of previous form when linked to from POST form
     * @param displayName previous name entered into form to be displayed
     * @param displayRenovationDescription description of renovation to be displayed
     * @param displayRooms display the actual list of rooms
     * @param model (map-like) representation of name, language and isJava boolean for use in thymeleaf
     */

    @GetMapping("/createRenovationRecord")
    public String form(@RequestParam(name="displayName", required = false, defaultValue = "") String displayName,
                       @RequestParam(name="displayRenovationDescription", required = false, defaultValue = "") String displayRenovationDescription,
                       @RequestParam(name="errorMessages", required = false) String errorMessage,
                       @RequestParam(name="displayRooms", required = false, defaultValue = "") String displayRooms,
                       Model model) {
        logger.info("GET /createRenovationRecord");
        model.addAttribute("nameValidityRegex", nameValidityRegex);
        model.addAttribute("displayName", displayName.trim());
        model.addAttribute("displayRenovationDescription", displayRenovationDescription.trim());
        model.addAttribute("isJava", displayRenovationDescription.equalsIgnoreCase("java"));
        model.addAttribute("displayRooms", displayRooms.trim());
        model.addAttribute("errorMessage", errorMessage); // Make sure errors persist

        return "createRenovationRecordPage";
    }

    /**
     * Returns a newly created renovation record
     * @param name name of house
     * @param renovationDescription users favourite programming language
     * @param myUL the list of rooms
     * @param model (map-like) representation of name, language and isJava boolean for use in thymeleaf,
     *              with values being set to relevant parameters provided
     * @return thymeleaf demoFormTemplate
     */
    @PostMapping("/createRenovationRecord") //TODO: rename to: createRenovationRecord
    public String submitForm( @RequestParam(name="name") String name,
                              @RequestParam(name = "renovationDescription") String renovationDescription,
                              @RequestParam(name = "rooms", required = false) List<String> myUL,
                              Model model) {
        logger.info("POST /createRenovationRecord");
        model.addAttribute("nameValidityRegex", nameValidityRegex);


        if (name == null || name.trim().isEmpty()) { //Check name isn't empty
            model.addAttribute("errorMessage", "Renovation record name cannot be empty");

            model.addAttribute("displayName", name);
            model.addAttribute("displayRenovationDescription", renovationDescription.trim());
            model.addAttribute("displayRooms", myUL);

            return "createRenovationRecordPage";
        }
        if (!renovationRecordService.checkNameUniqueness(name)) {
            model.addAttribute("errorMessage", "Renovation names must be unique");

            model.addAttribute("displayName", name);
            model.addAttribute("displayRenovationDescription", renovationDescription.trim());
            model.addAttribute("displayRooms", myUL);

            return "createRenovationRecordPage";
        }
        if (myUL != null) {
            for (String ul : myUL) {
                if (!ul.matches(nameValidityRegex)) {
                    model.addAttribute("errorMessage", "Room names must only include letters, " +
                            "numbers, spaces, dots, hyphens or apostrophes");

                    model.addAttribute("displayName", name);
                    model.addAttribute("displayRenovationDescription", renovationDescription.trim());
                    model.addAttribute("displayRooms", myUL);

                    return "createRenovationRecordPage";
                }
            }
        }

        if (!name.matches(nameValidityRegex)) { //Checks name against regular expression for character validation
            model.addAttribute("errorMessage", "Renovation record name must only include letters, " +
                    "numbers, spaces, dots, hyphens or apostrophes");

            model.addAttribute("displayName", name.trim());
            model.addAttribute("displayRenovationDescription", renovationDescription.trim());
            model.addAttribute("displayRooms", myUL);

            return "createRenovationRecordPage";
        } else if (renovationDescription.length() > 512) { //Check if renovation description is longer than character limit then errors
            logger.warn("Renovation description is too long (max 512 characters)");
            model.addAttribute("errorMessage", "Renovation record description must be 512 characters or less");

            model.addAttribute("displayName", name.trim());
            model.addAttribute("displayRenovationDescription", renovationDescription.trim());
            model.addAttribute("displayRooms", myUL);

            return "createRenovationRecordPage";
        } else {
            try {
                renovationRecordService.addFormResult(new RenovationRecord(name, renovationDescription, myUL));
                model.addAttribute("displayName", name);
                model.addAttribute("displayRenovationDescription", renovationDescription);
                model.addAttribute("displayRooms", myUL);
                model.addAttribute("isJava", renovationDescription.equalsIgnoreCase("java"));
                return "redirect:/myRenovations";
            } catch (IllegalArgumentException e) {
                logger.warn("Form submission error: " + e.getMessage());
                model.addAttribute("name", name.trim());
                model.addAttribute("renovationDescription", renovationDescription.trim());
                model.addAttribute("rooms", myUL);
                model.addAttribute("errorMessage", "Invalid input: " + e.getMessage());
            }
            return "createRenovationRecordPage";
        }
    }







    /**
     * Gets all form responses
     * @param name optional string to search on name (partial matching)
     * @param model (map-like) representation of results to be used by thymeleaf
     * @return thymeleaf myRenovations template
     */
    @GetMapping("/editRenovationRecord/form/responses")
    public String responses(@RequestParam(value = "name", required = false) String name, Model model) {
        logger.info("GET /form/responses");
        model.addAttribute("responses", renovationRecordService.getFormResults(name));
        return "myRenovationsPage";
    }

    /**
     * This method assists in edit form autofill
     * @param id from url, which determines form data to load
     * @param model model for accessing in html file
     * @author gho74
     */
    @GetMapping("/editRenovationRecord/{id}")
    public String editForm(@PathVariable("id") Long id, Model model) {
        RenovationRecord renovationRecord = renovationRecordService.getFormResultById(id);
        originalName = renovationRecord.getName();
        model.addAttribute("nameValidityRegex", nameValidityRegex);

        if (renovationRecord == null) {
            // Handle the case when the renovationRecord is not found
            model.addAttribute("errorMessage", "Form not found.");
            return "errorPage"; // or redirect to an error page
        }
        model.addAttribute("renovationRecord", renovationRecord);
        return "editRenovationRecordPage"; // ensure this matches your template name
    }

    /**
     * Updates form with new data, calling interactions with database
     * @param renovationRecord form result to
     * @param redirectAttributes redirected data
     * @return redirects to my renovations
     */
    @PostMapping("/editRenovationRecord/{id}/update")
    public String updateForm(@PathVariable("id") Long id, @ModelAttribute("renovationRecord") RenovationRecord renovationRecord, RedirectAttributes redirectAttributes, Model model) {
        renovationRecord.setId(id);

        String name = renovationRecord.getName();
        String renovationDescription = renovationRecord.getRenovationDescription();
        List<String> rooms = renovationRecord.getRooms();

        if (name == null || name.trim().isEmpty()) { //Check name isn't empty
            model.addAttribute("errorMessage", "Renovation record name cannot be empty");

            model.addAttribute("name", name);
            model.addAttribute("renovationDescription", renovationDescription.trim());
            model.addAttribute("rooms", rooms);

            return "editRenovationRecordPage";
        }
        if (!name.equals(originalName)) {
            if (!renovationRecordService.checkNameUniqueness(name)) {
                model.addAttribute("errorMessage", "Renovation names must be unique");

                model.addAttribute("name", name);
                model.addAttribute("renovationDescription", renovationDescription.trim());
                model.addAttribute("rooms", rooms);

                return "editRenovationRecordPage";
            }
        }

        if (rooms != null) {
            for (String room : rooms) {
                if (!room.matches(nameValidityRegex)) {
                    model.addAttribute("errorMessage", "Room names must only include letters, " +
                            "numbers, spaces, dots, hyphens or apostrophes");

                    model.addAttribute("name", name);
                    model.addAttribute("renovationDescription", renovationDescription.trim());
                    model.addAttribute("rooms", rooms);

                    return "editRenovationRecordPage";
                }
            }
        }
        if (!name.matches(nameValidityRegex)) { //Checks name against regular expression for character validation
            model.addAttribute("errorMessage", "Renovation record name must only include letters, " +
                    "numbers, spaces, dots, hyphens or apostrophes");

            model.addAttribute("name", name);
            model.addAttribute("renovationDescription", renovationDescription.trim());
            model.addAttribute("rooms", rooms);

            return "editRenovationRecordPage";
        } else if (renovationDescription.length() > 512) { //Check if renovation description is longer than character limit then errors
            logger.warn("Renovation description is too long (max 512 characters)");
            model.addAttribute("errorMessage", "Renovation record description must be 512 characters or less");

            model.addAttribute("name", name);
            model.addAttribute("renovationDescription", renovationDescription.trim());
            model.addAttribute("rooms", rooms);

            return "editRenovationRecordPage";
        }

        logger.info("Updating Form with ID: " + renovationRecord.getId());

        renovationRecordService.updateFormResult(renovationRecord);
        redirectAttributes.addFlashAttribute("message", "Form updated successfully.");

        return "redirect:/myRenovations";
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
            return ResponseEntity.badRequest().body("Room names must only include letters, numbers, spaces, dots, hyphens, or apostrophes.");
        }

        // Add Room if Valid
        //rooms.add(roomName);

        return ResponseEntity.ok("Room added successfully!"); // Success message
    }


    /**
     * Adds room name to form, checks validity and sends message to AJAX request
     * @param roomName room to be checked and added
     * @param model model of form result on current form
     * @return response entity
     * @author gho74
     */
    @PostMapping("/edit/add-room") //TODO: change this path maybe
    public ResponseEntity<String> editAddRoom(@RequestParam String roomName, Model model) {
        if (roomName == null || roomName.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Room name cannot be empty.");
        }

        if (!roomName.matches(nameValidityRegex)) {
            return ResponseEntity.badRequest().body("Room names must only include letters, numbers, spaces, dots, hyphens, or apostrophes.");
        }

        // Get the list of rooms from the model, or create a new list if it doesn't exist
        List<String> rooms = (List<String>) model.getAttribute("rooms");
        if (rooms == null) {
            rooms = new ArrayList<>();
        }

        // Add the valid room to the list
        rooms.add(roomName);

        // Update the model with the new list of rooms
        model.addAttribute("rooms", rooms);

        return ResponseEntity.ok("Room added successfully!");
    }

}
