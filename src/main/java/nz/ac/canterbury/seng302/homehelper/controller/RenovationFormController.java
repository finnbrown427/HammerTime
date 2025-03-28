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

        if (validityChecks(renovationRecord, roomEntities, model, true, account)) {
            return "createRenovationRecordPage";
        errored = false;
        boolean notUniqueForThisUser = renovationRecordService.recordNameNotUniqueForThisUser(account.getId(), renovationRecord);
        errored = renovationNameValidator.isValidRenovationName(renovationRecord.getName(), model, true, notUniqueForThisUser, name);
        if (!errored) {
            errored = renovationDescriptionValidator.isValidDescription(renovationRecord.getRenovationDescription(), model);
        }
        if (!errored) {
            errored = renovationRoomValidator.isValidRoom(model, roomList);
        }
        if (errored) {
            resetModel(model, name, renovationDescription, roomList);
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

        // Convert room entities back to string for display
        List<Room> roomEntities = renovationRecord.getRooms();

        model.addAttribute("nameValidityRegex", nameValidityRegex);
        // Pass the list of room names (as strings) to the model
        model.addAttribute("displayEditRooms", displayEditRooms);

        model.addAttribute("renovationRecord", renovationRecord);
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

        RenovationRecord renovationRecord = renovationRecordService.getRenovationRecordById(id);
        List<Room> existingRooms = renovationRecord.getRooms();
        List<Room> updatedRooms = new ArrayList<>();
        // get original reno record
        RenovationRecord originalRenovationRecord = renovationRecordService.getRenovationRecordById(id);

        // get user account
        String accountEmail = accountService.getCurrentUserEmail();
        Account account = accountService.getAccount(accountEmail);

        // validate new entries
        errored = false;
        boolean isNotUniqueRecord = renovationRecordService.recordNameNotUniqueForThisUser(account.getId(), originalRenovationRecord);
        errored = renovationNameValidator.isValidRenovationName(newName, model, false, isNotUniqueRecord, originalName);
        if (!errored) {
            errored = renovationDescriptionValidator.isValidDescription(newDescription, model);
        } else {
            resetModel(model, newName, newDescription,roomList);
        }
        if (!errored) {
            errored = renovationRoomValidator.isValidRoom(model, roomList);
        } else {
            resetModel(model, newName, newDescription,roomList);
        }
        if (errored) {
            resetModel(model, newName, newDescription,roomList);
            model.addAttribute("renovationRecord", originalRenovationRecord);
            return "editRenovationRecordPage";
        } else {
            List<Room> userEnteredRooms = roomService.convertToRooms(roomList);
            roomService.setRenovationRecords(userEnteredRooms, originalRenovationRecord);

        List<String> removedRoomIds = existingRooms.stream()
                .map(room -> String.valueOf(room.getId()))
                .collect(Collectors.toList());
            // Loop through previous existing rooms and delete them
            // toDo: find a way to not change ids when room already exists - this might be difficult
            List<Long> currentRoomIds = originalRenovationRecord.getRooms().stream()
                    .map(Room::getId)
                    .collect(Collectors.toList());
            for (Long roomId : currentRoomIds) {
                renovationRecordService.deleteRoomFromRenovationRecord(roomId, originalRenovationRecord);
            }

            RenovationRecord updatedRenovationRecord = renovationRecordService.getRenovationRecordById(id);
            // set renovation record fields
            updatedRenovationRecord.setRenovationDescription(newDescription);
            updatedRenovationRecord.setName(newName);

            // save to renovation record to repo
            renovationRecordService.save(updatedRenovationRecord);

            // set and save rooms to renovation and room repos
            roomService.setRenovationRecords(userEnteredRooms, updatedRenovationRecord);
            roomService.saveRoomList(userEnteredRooms);

        if (roomData != null) {
            updatedRooms = roomService.processRoomData(roomData, renovationRecord, removedRoomIds);
        }

        if (!removedRoomIds.isEmpty()) {
            roomService.deleteRemovedRooms(removedRoomIds);
        }

        RenovationRecord validityRecordTest;
        validityRecordTest = renovationRecord;
        validityRecordTest.setRenovationDescription(newDescription);
        validityRecordTest.setName(newName);

        if (validityChecks(validityRecordTest, updatedRooms, model, false, accountService.getAccount(accountService.getCurrentUserEmail()))) {
            model.addAttribute("renovationRecord", renovationRecord);
            return "editRenovationRecordPage";
        } else {
            renovationRecordService.saveEdits(validityRecordTest, newName, newDescription, updatedRooms);
            model.addAttribute("originalName", updatedRenovationRecord.getName());
            logger.info("Updating Form with ID: " + originalRenovationRecord.getId());
            redirectAttributes.addFlashAttribute("message", "Form updated successfully.");
            return "redirect:/myRenovations";
        }
    }


    /**
     * Performs validity checks on the renovation record
     * @param renovationRecord renovation record form to check
     * @param model (map-like) representation of name, language and isJava boolean for use in thymeleaf
     * @return boolean success of the validity checks
     */
    private boolean validityChecks(RenovationRecord renovationRecord, List<Room> roomList,  Model model, boolean newRecord, Account account) {
        String name = renovationRecord.getName();
        String originalName = (String) model.getAttribute("originalName");
        String renovationDescription = renovationRecord.getRenovationDescription();

        if (name == null || name.trim().isEmpty()) { //Check name isn't empty
            model.addAttribute("errorMessage", "Renovation record name cannot be empty");
            resetModel(model, name, renovationDescription, roomList);

            return true;
        }
        if (newRecord) {
            if (renovationRecordService.checkRecordNameUniquenessWithinUser(account.getId(), renovationRecord)) {
                model.addAttribute("errorMessage", "Renovation names must be unique");
                resetModel(model, name, renovationDescription, roomList);

                return true;
            }
        } else {
            if (!name.equals(originalName)) {
                if (renovationRecordService.checkRecordNameUniquenessWithinUser(account.getId(), renovationRecord)) {
                    model.addAttribute("errorMessage", "Renovation names must be unique");
                    resetModel(model, name, renovationDescription, roomList);

                    return true;
                }
            }
        }
        if (roomList != null) {
            for (Room room : roomList) {
                if (!room.getName().matches(nameValidityRegex)) {
                    model.addAttribute("errorMessage", "Room names must only include letters, " +
                            "numbers, spaces, dots, hyphens or apostrophes");
                    resetModel(model, name, renovationDescription, roomList);

                    return true;
                }
            }
        }
        if (!name.matches(nameValidityRegex)) { //Checks name against regular expression for character validation
            model.addAttribute("errorMessage", "Renovation record name must only include letters, " +
                    "numbers, spaces, dots, hyphens or apostrophes");
            resetModel(model, name, renovationDescription, roomList);

            return true;
        } else if (renovationDescription.length() > 512) { //Check if renovation description is longer than character limit then errors
            logger.warn("Renovation description is too long (max 512 characters)");
            model.addAttribute("errorMessage", "Renovation record description must be 512 characters or less");
            resetModel(model, name, renovationDescription, roomList);

            return true;
        }
        return false;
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
    }

    /**
     * Displays error message upon adding a room name, then sends response back to the JavaScript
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

    @PostMapping("/add-room-create")
    public ResponseEntity<String> roomErrorCreate(@RequestParam String roomName) {
        if (!roomName.matches(nameValidityRegex)) {
            return ResponseEntity.badRequest().body("Renovation record room names must only include letters, numbers, spaces, dots, hyphens, or apostrophes.");
        }
        return ResponseEntity.ok("Room added successfully!"); // Success message
    }
}
