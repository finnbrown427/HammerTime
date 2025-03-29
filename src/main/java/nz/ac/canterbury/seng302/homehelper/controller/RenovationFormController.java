package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.RoomService;
import nz.ac.canterbury.seng302.homehelper.validation.RenovationDescriptionValidator;
import nz.ac.canterbury.seng302.homehelper.validation.RenovationNameValidator;
import nz.ac.canterbury.seng302.homehelper.validation.RenovationRoomValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;


@Controller
public class RenovationFormController {
    Logger logger = LoggerFactory.getLogger(RenovationFormController.class);

    private final RenovationRecordService renovationRecordService;
    private final RoomService roomService;

    private final String nameValidityRegex = "[\\p{L}\\d\\s'-]*$"; //Allowed characters

    private final AccountService accountService;
    private final RenovationNameValidator renovationNameValidator = new RenovationNameValidator();
    private final RenovationDescriptionValidator renovationDescriptionValidator = new RenovationDescriptionValidator();
    private final RenovationRoomValidator renovationRoomValidator = new RenovationRoomValidator();
    boolean errored;



    @Autowired
    public RenovationFormController(RenovationRecordService renovationRecordService, AccountService accountService, RoomService roomService) {
        this.renovationRecordService = renovationRecordService;
        this.accountService = accountService;
        this.roomService = roomService;
    }

    /**
     * Gets form to be displayed, includes the ability to display results of previous form when linked to from POST form
     * @param displayName previous name entered into form to be displayed
     * @param displayRenovationDescription description of renovation to be displayed
     * @param displayRooms display the actual list of rooms
     * @param model (map-like) representation of name, language and isJava boolean for use in thymeleaf
     */

    @GetMapping("/createRenovationRecord")
    public String createRecord(@RequestParam(name="displayName", required = false, defaultValue = "") String displayName,
                       @RequestParam(name="displayRenovationDescription", required = false, defaultValue = "") String displayRenovationDescription,
                       @RequestParam(name="errorMessages" , required = false, defaultValue = "") String errorMessage,
                       @RequestParam(name="displayRooms", required = false, defaultValue = "") List<String> displayRooms,
                       Model model) {
        logger.info("GET /createRenovationRecord");
        model.addAttribute("nameValidityRegex", nameValidityRegex);
        model.addAttribute("displayName", displayName.trim());
        model.addAttribute("displayRenovationDescription", displayRenovationDescription.trim());
        model.addAttribute("displayRooms", displayRooms);
        model.addAttribute("errorMessage", errorMessage); // Make sure errors persist

        return "createRenovationRecordPage";
    }

    /**
     * Returns a newly created renovation record
     * @param name name of house
     * @param renovationDescription users favourite programming language
     * @param roomList the list of rooms
     * @param model (map-like) representation of name, language and isJava boolean for use in thymeleaf,
     *              with values being set to relevant parameters provided
     * @return thymeleaf demoFormTemplate
     */
    @PostMapping("/createRenovationRecord")
    public String submitRecord(@RequestParam(name="name") String name,
                               @RequestParam(name = "renovationDescription") String renovationDescription,
                               @RequestParam(name = "rooms", required = false) List<String> roomList,
                               Model model) {
        logger.info("POST /createRenovationRecord");
        model.addAttribute("nameValidityRegex", nameValidityRegex);
        model.addAttribute("originalName", name);

        String accountEmail = accountService.getCurrentUserEmail();
        Account account = accountService.getAccount(accountEmail);

        List<Room> roomEntities = roomService.convertToRooms(roomList);
        RenovationRecord renovationRecord = new RenovationRecord(name, renovationDescription, roomEntities, account);
        roomService.setRenovationRecords(roomEntities, renovationRecord);

        errored = false;
        boolean notUniqueForThisUser = renovationRecordService.recordNameNotUniqueForThisUser(account.getId(), renovationRecord);
        errored = renovationNameValidator.isValidRenovationName(renovationRecord.getName(), model, true, notUniqueForThisUser, name);
        if (!errored) {
            errored = renovationDescriptionValidator.isValidDescription(renovationRecord.getRenovationDescription(), model);
        }
        if (!errored) {
            errored = renovationRoomValidator.isValidRoom(model, roomEntities);
        }
        if (errored) {
            resetModel(model, name, renovationDescription, roomEntities);
        } else {
            try {
                renovationRecordService.addRenovationRecord(renovationRecord);
                roomService.saveRoomList(roomEntities);
                return "redirect:/myRenovations";
            } catch (IllegalArgumentException e) {
                logger.warn("Form submission error: " + e.getMessage());
                model.addAttribute("name", name.trim());
                model.addAttribute("renovationDescription", renovationDescription.trim());
                model.addAttribute("rooms", roomList);
                model.addAttribute("errorMessage", "Invalid input: " + e.getMessage());
            }
        }
        return "createRenovationRecordPage";
    }

    /**
     * Returns the create task template
     * @return thymeleaf createRenovationTaskPage
     */
    @GetMapping("/createRenovationTask/{id}")
    public String createRenovationTask(@PathVariable("id") Long renovationId, Model model){
        RenovationRecord renovationRecord = renovationRecordService.getRenovationRecordById(renovationId);
        List<Room> rooms = renovationRecord.getRooms();
        model.addAttribute("rooms", rooms);
        return "createRenovationTaskPage";
    }

    /**
     * Returns the edit task template
     * @return edit task template
     */
    @GetMapping("/editRenovationRecord/{renovationId}/editTask/{taskId}")
    public String editRenovationTask(@PathVariable("renovationId") Long renovationId, @PathVariable("taskId") Long TaskId, Model model){
        RenovationRecord renovationRecord = renovationRecordService.getRenovationRecordById(renovationId);
        if (renovationRecord == null) {
            // Handle the case when the renovationRecord is not found
            model.addAttribute("errorMessage", "Form not found.");
            return "errorPage"; // or redirect to an error page
        }

        return "editRenovationTaskPage";
    }

    /**
     * This method assists in edit form autofill
     * @param id from url, which determines form data to load
     * @param model model for accessing in html file
     */
    @GetMapping("/editRenovationRecord/{id}")
    public String editForm(@PathVariable("id") Long id, Model model) {
        RenovationRecord renovationRecord = renovationRecordService.getRenovationRecordById(id);

        if (renovationRecord == null) {
            model.addAttribute("errorMessage", "Form not found.");
            return "errorPage"; // or redirect to an error page
        }

        model.addAttribute("displayName", renovationRecord.getName());
        model.addAttribute("renovationDescription", renovationRecord.getRenovationDescription());
        model.addAttribute("nameValidityRegex", nameValidityRegex);
        model.addAttribute("renovationRecord", renovationRecord);
        model.addAttribute("displayRooms", renovationRecord.getRooms());
        return "editRenovationRecordPage";
    }

    /**
     * Updates form with new data, calling interactions with database
     * @param redirectAttributes redirected data
     * @return redirects to my renovations
     */
    @PostMapping("/editRenovationRecord/{id}/update")
    public String updateForm(@PathVariable("id") Long id,
                             @RequestParam(name = "name") String newName,
                             @RequestParam(name = "renovationDescription") String newDescription,
                             @RequestParam(name = "rooms", required = false) List<String> roomList,
                             @RequestParam(name = "originalName") String originalName,
                             RedirectAttributes redirectAttributes,
                             Model model) {
        logger.info("POST /editRenovationRecord/{id}/update");

        RenovationRecord originalRenovationRecord = renovationRecordService.getRenovationRecordById(id);
        List<Room> existingRooms = originalRenovationRecord.getRooms();
        List<Room> updatedRooms = new ArrayList<>();

        List<String> removedRoomIds = existingRooms.stream()
                .map(room -> String.valueOf(room.getId()))
                .collect(Collectors.toList());

        if (roomList != null) {
            updatedRooms = roomService.processRoomData(roomList, originalRenovationRecord, removedRoomIds);
        }

        if (!removedRoomIds.isEmpty()) {
            roomService.deleteRemovedRooms(removedRoomIds);
        }

        // get user account
        String accountEmail = accountService.getCurrentUserEmail();
        Account account = accountService.getAccount(accountEmail);

        // validate new entries
        errored = false;
        boolean isNotUniqueRecord = renovationRecordService.recordNameNotUniqueForThisUser(account.getId(), originalRenovationRecord);
        errored = renovationNameValidator.isValidRenovationName(newName, model, false, isNotUniqueRecord, originalName);
        if (!errored) {
            errored = renovationDescriptionValidator.isValidDescription(newDescription, model);
        }
        if (!errored) {
            errored = renovationRoomValidator.isValidRoom(model, updatedRooms);
        }
        if (errored) {
            resetModel(model, newName, newDescription, updatedRooms);
            model.addAttribute("renovationRecord", originalRenovationRecord);
            return "editRenovationRecordPage";
        } else {
            renovationRecordService.saveEdits(originalRenovationRecord, newName, newDescription, updatedRooms);
            redirectAttributes.addFlashAttribute("message", "Form updated successfully.");
            return "redirect:/myRenovations";
        }
    }

    /**
     * Resets attribute values of the model
     * @param model renovation record model
     * @param name renovation name
     * @param renovationDescription renovation description
     * @param roomList renovation room list
     */
    private void resetModel(Model model, String name, String renovationDescription, List<Room> roomList) {
        model.addAttribute("displayName", name.trim());
        model.addAttribute("displayRenovationDescription", renovationDescription.trim());
        model.addAttribute("displayRooms", roomList);
        model.addAttribute("nameValidityRegex", nameValidityRegex);
    }

    /**
     * Displays error message upon adding a room name, then sends response back to the JavaScript (used by edit)
     * @param roomName room to be checked
     * @return response entity
     */
    @PostMapping("/add-room-edit")
    public ResponseEntity<String> roomErrorEdit(@RequestParam String roomName, @RequestParam int renovationId ) {
        if (!roomName.matches(nameValidityRegex)) {
            return ResponseEntity.badRequest().body("Renovation record room names must only include letters, numbers, spaces, dots, hyphens, or apostrophes.");
        }
        Room room = new Room();
        room.setName(roomName);
        room.setRenovationRecord(renovationRecordService.getRenovationRecordById((long) renovationId));
        roomService.saveRoom(room);
        return ResponseEntity.ok("Room added successfully!");
    }

    /**
     * Displays error message upon adding a room name, then sends response back to the JavaScript (used by create)
     * @param roomName room to be checked
     * @return response entity
     */
    @PostMapping("/add-room-create")
    public ResponseEntity<String> roomErrorCreate(@RequestParam String roomName) {
        if (!roomName.matches(nameValidityRegex)) {
            return ResponseEntity.badRequest().body("Renovation record room names must only include letters, numbers, spaces, dots, hyphens, or apostrophes.");
        }
        return ResponseEntity.ok("Room added successfully!"); // Success message
    }
}
