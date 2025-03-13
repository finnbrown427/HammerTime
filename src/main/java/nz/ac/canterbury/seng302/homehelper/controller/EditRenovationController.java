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

/**
 * Controller for form example.
 * Note the @link{Autowired} annotation giving us access to the @link{RenovationRecordService} class automatically
 */
@Controller
public class EditRenovationController {
    Logger logger = LoggerFactory.getLogger(EditRenovationController.class);

    private final RenovationRecordService renovationRecordService;

    private String originalName;

    String nameValidityRegex = "^[a-zA-Z0-9ßàèìòùÀÈÌÒÙáéíóúýÁÉÍÓÚÝâêîôûÂÊÎÔÛäëïöüÿÄËÏÖÜŸãñõÃÑÕåÅæÆœŒçÇðÐøØ_.' -]+$"; //Allowed characters


    @Autowired
    public EditRenovationController(RenovationRecordService renovationRecordService) {
        this.renovationRecordService = renovationRecordService;
        this.originalName = "";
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
        model.addAttribute("responses", renovationRecordService.getFormResults(name));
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
        RenovationRecord renovationRecord = renovationRecordService.getFormResultById(id);
        originalName = renovationRecord.getName();
        model.addAttribute("nameValidityRegex", nameValidityRegex);



        if (renovationRecord == null) {
            // Handle the case when the renovationRecord is not found
            model.addAttribute("errorMessage", "Form not found.");
            return "errorPage"; // or redirect to an error page
        }
        model.addAttribute("renovationRecord", renovationRecord);
        return "editRenovationsPage"; // ensure this matches your template name
    }

    /**
     * Updates form with new data, calling interactions with database
     * @param renovationRecord form result to
     * @param redirectAttributes redirected data
     * @return redirects to my renovations
     */
    @PostMapping("/editForm/{id}/update")
    public String updateForm(@PathVariable("id") Long id, @ModelAttribute("renovationRecord") RenovationRecord renovationRecord, RedirectAttributes redirectAttributes, Model model) {
        renovationRecord.setId(id);

        String name = renovationRecord.getName();
        String renovationDescription = renovationRecord.getRenovationDescription();
        List<String> rooms = renovationRecord.getRooms();


        nameValidityRegex = "^[a-zA-Z0-9ßàèìòùÀÈÌÒÙáéíóúýÁÉÍÓÚÝâêîôûÂÊÎÔÛäëïöüÿÄËÏÖÜŸãñõÃÑÕåÅæÆœŒçÇðÐøØ_.' -]+$"; //Allowed characters

        if (name == null || name.trim().isEmpty()) { //Check name isn't empty
            model.addAttribute("errorMessage", "Renovation record name cannot be empty");

            model.addAttribute("name", name);
            model.addAttribute("renovationDescription", renovationDescription.trim());
            model.addAttribute("rooms", rooms);

            return "editRenovationsPage";
        }
        if (!name.equals(originalName)) {
            if (!renovationRecordService.checkNameUniqueness(name)) {
                model.addAttribute("errorMessage", "Renovation names must be unique");

                model.addAttribute("name", name);
                model.addAttribute("renovationDescription", renovationDescription.trim());
                model.addAttribute("rooms", rooms);

                return "editRenovationsPage";
            }
        }

        if (rooms != null) {
            for (String room : rooms) {
                if (!room.matches(nameValidityRegex)) {
                    try {
                        model.addAttribute("errorMessage", "Renovation record room names must only " +
                                "include letters, numbers, spaces, dots, hyphens or apostrophes");
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }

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
            model.addAttribute("errorMessage", "Renovation record description must be 512 characters or less");

            model.addAttribute("name", name);
            model.addAttribute("renovationDescription", renovationDescription.trim());
            model.addAttribute("rooms", rooms);

            return "editRenovationsPage";
        }

        logger.info("Updating Form with ID: " + renovationRecord.getId());

        renovationRecordService.updateFormResult(renovationRecord);
        redirectAttributes.addFlashAttribute("message", "Form updated successfully.");

        return "redirect:/editForm/form/responses";
    }

    /**
     * Adds room name to form, checks validity and sends message to AJAX request
     * @param roomName room to be checked and added
     * @param model model of form result on current form
     * @return reponse entity
     * @author gho74
     */
    @PostMapping("/edit/add-room")
    public ResponseEntity<String> addRoom(@RequestParam String roomName, Model model) {
        if (roomName == null || roomName.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Room name cannot be empty.");
        }

        if (!roomName.matches(nameValidityRegex)) {
            return ResponseEntity.badRequest().body("Renovation record room names must only include letters, numbers, " +
                    "spaces, dots, hyphens or apostrophes");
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
