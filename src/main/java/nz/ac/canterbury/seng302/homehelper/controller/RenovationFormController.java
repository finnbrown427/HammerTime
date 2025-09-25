package nz.ac.canterbury.seng302.homehelper.controller;

import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.service.*;
import nz.ac.canterbury.seng302.homehelper.validation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;


@Controller
public class RenovationFormController {
    @Value("${app.base-url}")
    private String appBaseUrl;

    Logger logger = LoggerFactory.getLogger(RenovationFormController.class);

    private final RenovationRecordService renovationRecordService;
    private final AddressService addressService;
    private final RoomService roomService;
    private final TaskService taskService;
    private final EmailService emailService;
    private final AuthenticationService authenticationService = new AuthenticationService();

    private final String nameValidityRegex = "[\\p{L}\\d\\s'-]*$"; //Allowed characters

    private final AccountService accountService;
    private final RenovationNameValidator renovationNameValidator = new RenovationNameValidator();
    private final RenovationDescriptionValidator renovationDescriptionValidator = new RenovationDescriptionValidator();
    private final RenovationRoomValidator renovationRoomValidator = new RenovationRoomValidator();

    private final DateFormatValidation dateFormatValidation = new DateFormatValidation();

    private final AddressValidator addressValidator = new AddressValidator();
    boolean errored;


    @Autowired
    public RenovationFormController(RenovationRecordService renovationRecordService, AccountService accountService, RoomService roomService,
                                    TaskService taskService, AddressService addressService, EmailService emailService) {
        this.renovationRecordService = renovationRecordService;
        this.accountService = accountService;
        this.roomService = roomService;
        this.taskService = taskService;
        this.addressService = addressService;
        this.emailService = emailService;
    }

    /**
     * Gets form to be displayed, includes the ability to display results of previous form when linked to from POST form
     * @param displayName previous name entered into form to be displayed
     * @param displayRenovationDescription description of renovation to be displayed
     * @param model (map-like) representation of name, language and isJava boolean for use in thymeleaf
     */
    @GetMapping("/createRenovationRecord")
    public String createRecord(@RequestParam(name="displayName", required = false, defaultValue = "") String displayName,
                       @RequestParam(name="displayRenovationDescription", required = false, defaultValue = "") String displayRenovationDescription,
                       @RequestParam(name="errorMessages" , required = false, defaultValue = "") String errorMessage,
                       Model model) {
        logger.info("GET /createRenovationRecord");

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED") ) {
            return "redirect:/login";
        }

        model.addAttribute("nameValidityRegex", nameValidityRegex);
        model.addAttribute("displayName", displayName);
        model.addAttribute("displayRenovationDescription", displayRenovationDescription);
        model.addAttribute("errorMessage", errorMessage); // Make sure errors persist
        model.addAttribute("address", new Address("","","","",""));

        return "createRenovationRecordPage";
    }

    /**
     * Handles the POST request to create a new renovation record.
     * Processes input parameters, adds relevant data to the model, and returns the view name for the form.
     *
     * @param renovationName The name of the house or renovation.
     * @param renovationDescription The description provided by the user, e.g., their favorite programming language.
     * @param roomList The list of rooms associated with the renovation (can be null).
     * @param floatingRoomName The name of a floating room if applicable (can be null).
     * @param roomErrorExists A flag indicating if there are errors related to room data.
     * @param streetAddress The street address for the renovation location.
     * @param suburb The suburb where the renovation is taking place.
     * @param city The city where the renovation is based.
     * @param country The country where the renovation is based.
     * @param postcode The postcode where the renovation is based.
     * @param model The Model object used to pass data to the Thymeleaf template.
     * @return The name of the Thymeleaf template to render (e.g., "demoFormTemplate").
     */
    @PostMapping("/createRenovationRecord")
    public String submitRecord(@RequestParam(name="name") String renovationName,
                               @RequestParam(name = "renovationDescription") String renovationDescription,
                               @RequestParam(name = "rooms", required = false) List<String> roomList,
                               @RequestParam(name = "floatingRoomName", required = false) String floatingRoomName,
                               @RequestParam(name = "roomErrorExists", required = false) boolean roomErrorExists,
                               @RequestParam(name = "streetAddress") String streetAddress,
                               @RequestParam(name = "suburb") String suburb,
                               @RequestParam(name="city") String city,
                               @RequestParam(name = "country") String country,
                               @RequestParam(name ="postcode") String postcode,
                               Model model) {
        logger.info("POST /createRenovationRecord");

        model.addAttribute("nameValidityRegex", nameValidityRegex);

        model.addAttribute("originalName", renovationName);
        model.addAttribute("displayFloatingRoomName", floatingRoomName);

        String accountEmail = accountService.getCurrentUserEmail();
        Account account = accountService.getAccountByEmail(accountEmail);

        List<Room> roomEntities = roomService.convertToRooms(roomList);

        RenovationRecord renovationRecord = new RenovationRecord(renovationName, renovationDescription, roomEntities, account, List.of());

        errored = false;

        renovationRoomValidator.raiseRoomNameValidityError(model, roomErrorExists);
        boolean notUniqueForThisUser = renovationRecordService.recordNameNotUniqueForThisUser(account.getId(), renovationRecord);
        boolean nameErrored = renovationNameValidator.isValidRenovationName(renovationRecord.getName(), model, true, notUniqueForThisUser, renovationName, false);
        boolean descErrored = renovationDescriptionValidator.isInvalidRenovationDescription(renovationRecord.getRenovationDescription(), model);
        boolean roomErrored = renovationRoomValidator.isInvalidRoom(model, roomEntities);
        boolean addressErrored = addressValidator.isInvalidAddress(streetAddress, suburb, city, country, postcode, errored, model);

        errored = notUniqueForThisUser || nameErrored || descErrored || roomErrored || addressErrored;
        if (errored) {
            resetModel(model, renovationName, renovationDescription, roomEntities, streetAddress, suburb, city, country, postcode);
        } else {
            try {

                Address address = addressService.save(null, streetAddress, suburb, city, country, postcode);
                renovationRecord.setAddress(address);

                roomService.setRenovationRecords(roomEntities, renovationRecord);

                long newId = renovationRecordService.addRenovationRecord(renovationRecord);
                roomService.saveRoomList(roomEntities);
                return "redirect:/" + newId + "/renovationDetails";
            } catch (IllegalArgumentException e) {
                logger.warn("Form submission error: " + e.getMessage());
                model.addAttribute("name", renovationName);
                model.addAttribute("renovationDescription", renovationDescription);
                model.addAttribute("rooms", roomList);
                model.addAttribute("errorMessage", "Invalid input: " + e.getMessage());
                model.addAttribute("streetAddress", streetAddress);
                model.addAttribute("suburb", suburb);
                model.addAttribute("city", city);
                model.addAttribute("country", country);
                model.addAttribute("postcode", postcode);
            }
        }
        return "createRenovationRecordPage";
    }

    /**
     * Returns the create task template
     * @param renovationId id of parent renovation record
     * @param model model to add attributes to
     * @return thymeleaf createRenovationTaskPage
     */
    @GetMapping("/createRenovationTask/{id}")
    public String createRenovationTask(@PathVariable("id") Long renovationId,
                                       @RequestParam(required = false, defaultValue = "false") Boolean isSearching,
                                       Model model){
        logger.info("GET /createRenovationTask/{}", renovationId);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED") ) {
            return "redirect:/login";
        }

        String currentUser = accountService.getCurrentUserEmail();
        Account account = accountService.getAccountByEmail(currentUser);
        if (!accountService.checkRenovationRecordBelongsToUser(account, renovationId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Renovation record does not belong to logged in user, please try another record");
        }

        RenovationRecord renovationRecord = renovationRecordService.getRenovationRecordById(renovationId);
        List<Room> rooms = renovationRecord.getRooms();
        model.addAttribute("rooms", rooms);
        model.addAttribute("renovationRecord", renovationRecord);
        model.addAttribute("selectedRooms", new ArrayList<>());
        model.addAttribute("returnTo", "details");
        model.addAttribute("isSearching", isSearching);
        return "createRenovationTaskPage";
    }

    /**
     * Creates a renovation task from the calendar view
     * @param renovationId id of parent renovation record
     * @param date date to create the task for, in YYYY-MM-DD format
     * @param model model to add attributes to
     * @return createRenovationTaskPage with pre-filled date and rooms
     */
    @GetMapping("/createCalendarTask/{id}")
    public String createRenovationTaskFromCalendar(@PathVariable("id") Long renovationId,
                                                   @RequestParam String date,
                                                   @RequestParam(required = false, defaultValue = "false") Boolean isSearching,
                                                   Model model) {
        logger.info("GET /createCalendarTask/{}", renovationId);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED") ) {
            return "redirect:/login";
        }

        String currentUser = accountService.getCurrentUserEmail();
        Account account = accountService.getAccountByEmail(currentUser);
        if (!accountService.checkRenovationRecordBelongsToUser(account, renovationId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Renovation record does not belong to logged in user, please try another record");
        }

        RenovationRecord renovationRecord = renovationRecordService.getRenovationRecordById(renovationId);
        List<Room> rooms = renovationRecord.getRooms();
        model.addAttribute("rooms", rooms);
        model.addAttribute("renovationRecord", renovationRecord);
        model.addAttribute("selectedRooms", new ArrayList<>());
        model.addAttribute("displayDate", LocalDate.parse(date));
        model.addAttribute("returnTo", "calendar");
        model.addAttribute("isSearching", isSearching);
        return "createRenovationTaskPage";
    }

    /**
     * Completes validation of the create renovation task
     * and submits it to the database
     * @param renovationId id of parent renovation record
     * @param taskName name of task to submit
     * @param roomList list of rooms to add
     * @param taskDescription description of task to submit
     * @param dueDate due date to submit in LocalDate format
     * @param returnTo page to redirect to once form submitted
     * @param model model
     * @return page to redirect to once form submitted
     */
    @PostMapping("/createRenovationTask/{id}")
    @Transactional
    public String submitRenovationTask(@PathVariable("id") Long renovationId,
                                       @RequestParam(name = "name")String taskName,
                                       @RequestParam(name="roomSelection", required = false) List<String> roomList,
                                       @RequestParam(name = "taskDescription") String taskDescription,//
                                       @RequestParam(name = "taskDueDate") String dueDate, // date comes to the controller as a string initially
                                       @RequestParam(name = "returnTo") String returnTo,
                                       @RequestParam(required = false, defaultValue = "false") Boolean isSearching,
                                       Model model){
        logger.info("POST /createRenovationTask/{id}");
        RenovationRecord renovationRecord = renovationRecordService.getRenovationRecordById(renovationId);
        List<Room> rooms = renovationRecord.getRooms();

        List<Room> chosenRooms;
        if (roomList != null) {
            List<Long> roomIds = roomList.stream()
                    .map(Long::parseLong)
                    .toList();
             chosenRooms = roomService.getRoomsByIds(roomIds);
        } else {
            chosenRooms = null;
        }

        // Validation here
        boolean nameError = renovationNameValidator.isValidRenovationName(taskName, model, false, false, "", true);
        boolean descriptionError = renovationDescriptionValidator.isInvalidTaskDescription(taskDescription, model);
        boolean dateErrorFormat = false;
        boolean dateErrorTimeframe = false;

        LocalDate parsedDueDate = null;
        if(dueDate != null && !dueDate.isEmpty()) {
            dateErrorFormat = dateFormatValidation.isInvalidYYYYMMDDDate(dueDate, model);
            parsedDueDate = LocalDate.parse(dueDate);
            dateErrorTimeframe = dateFormatValidation.isDateInPast(parsedDueDate, model);
        }

        if (nameError || descriptionError || dateErrorFormat || dateErrorTimeframe) {
            resetTaskModel(model, taskName, taskDescription, dueDate, chosenRooms);
            model.addAttribute("renovationRecord", renovationRecord);
            model.addAttribute("rooms", rooms);
            model.addAttribute("selectedRooms", chosenRooms == null ? new ArrayList<>() : chosenRooms);
            model.addAttribute("returnTo", returnTo);
            model.addAttribute("isSearching", isSearching);
            return "createRenovationTaskPage";
        }

        Task newTask = new Task(renovationRecord, taskName, taskDescription, chosenRooms, parsedDueDate);

        // add task to reno record
        List<Task> newTaskList = renovationRecord.getTasks();
        newTaskList.add(newTask);
        renovationRecord.setTasks(newTaskList);
        renovationRecordService.save(renovationRecord);
        if (chosenRooms != null) {
            // add task to each room's task list
            for (Room room : chosenRooms) {
                List<Task> roomTasks;
                if (room.getTasks() == null) {
                    roomTasks = new ArrayList<>();
                } else {
                    roomTasks = room.getTasks();
                }
                roomTasks.add(newTask);
                room.setTasks(roomTasks);
                roomService.saveRoom(room);
            }
        }
        taskService.saveTask(newTask);

        if ("calendar".equals(returnTo) && dueDate != null && !dueDate.isEmpty()) {
            return "redirect:/{id}/renovationDetails?tab=calendar&date=" + dueDate + "&isSearching=" + isSearching;
        }
        return "redirect:/{id}/renovationDetails?tab=" + returnTo + "&isSearching=" + isSearching;
    }

    /**
     * Returns the edit task template
     * @param page page of paginated tasks we are looking at
     *             (default is 1)
     * @param pageSize how many tasks to show per page
     * @return edit task template
     */
    @GetMapping("/editRenovationTask/{id}")
    public String editRenovationTask(@PathVariable("id") Long taskId,
                                     @RequestParam int page,
                                     @RequestParam int pageSize, // dynamic size
                                     @RequestParam(name = "returnTo", required = false) String returnTo,
                                     @RequestParam(value = "date", required = false) String date,
                                     @RequestParam(value = "originalReturnTo", required = false) String originalReturnTo,
                                     @RequestParam(required = false, defaultValue = "false") Boolean isSearching,
                                     Model model){
        logger.info("GET /editRenovationTask/{}", taskId);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED") ) {
            return "redirect:/login";
        }

        Task renovationTask = taskService.getTaskById(taskId);
        RenovationRecord renovationRecord = renovationTask.getRenovationRecord();
        List<Room> allRooms = renovationRecord.getRooms();

        model.addAttribute("rooms", allRooms);
        model.addAttribute("renovationTask", renovationTask);
        model.addAttribute("selectedRooms", renovationTask.getRooms());
        model.addAttribute("displayName", renovationTask.getName());
        model.addAttribute("displayTaskDescription", renovationTask.getDescription());
        model.addAttribute("oldDate", date);
        model.addAttribute("date", date);
        model.addAttribute("displayDate", renovationTask.getDate());
        model.addAttribute("page", page);
        model.addAttribute("pageSize", pageSize);
        model.addAttribute("returnTo", returnTo);
        model.addAttribute("originalReturnTo", originalReturnTo);
        model.addAttribute("isSearching", isSearching);
        return "editRenovationTaskPage";
    }

    /**
     * This method assists in edit form autofill
     * @param id from url, which determines form data to load
     * @param model model for accessing in html file
     */
    @GetMapping("/editRenovationRecord/{id}")
    public String editForm(@PathVariable("id") Long id,
                           @RequestParam(required = false, defaultValue = "false") Boolean isSearching,
                           Model model) {
        logger.info("GET /editRenovationRecord/{}", id);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED") ) {
            return "redirect:/login";
        }

        String currentUser = accountService.getCurrentUserEmail();
        Account account = accountService.getAccountByEmail(currentUser);
        if (!accountService.checkRenovationRecordBelongsToUser(account, id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Renovation record does not belong to logged in user, please try another record");
        }

        RenovationRecord renovationRecord = renovationRecordService.getRenovationRecordById(id);

        model.addAttribute("address", renovationRecord.getAddress());
        model.addAttribute("displayName", renovationRecord.getName());
        model.addAttribute("renovationDescription", renovationRecord.getRenovationDescription());
        model.addAttribute("displayRenovationDescription", renovationRecord.getRenovationDescription());
        model.addAttribute("nameValidityRegex", nameValidityRegex);
        model.addAttribute("renovationRecord", renovationRecord);
        model.addAttribute("displayRooms", renovationRecord.getRooms());
        model.addAttribute("isSearching", isSearching);
        return "editRenovationRecordPage";
    }

    /**
     * Handles the POST request to update a renovation record with new data.
     * Processes form data, performs the update operations, and redirects to the user's renovation list.
     *
     * @param id The ID of the renovation record to update.
     * @param newRenovationName The new name for the renovation.
     * @param newDescription The updated description of the renovation.
     * @param roomList The list of rooms associated with the renovation (can be null).
     * @param originalName The original name of the renovation before update.
     * @param floatingRoomName The name of a floating room if applicable (can be null).
     * @param roomErrorExists A flag indicating if there are errors related to room data.
     * @param streetAddress The street address for the renovation location.
     * @param suburb The suburb where the renovation is taking place.
     * @param city The city where the renovation is based.
     * @param country The country where the renovation is based.
     * @param postcode The postcode where the renovation is based.
     * @return A string indicating the redirect URL to the user's renovations page.
     */
    @PostMapping("/editRenovationRecord/{id}/update")
    public String updateForm(@PathVariable("id") Long id,
                             @RequestParam(name = "name") String newRenovationName,
                             @RequestParam(name = "renovationDescription") String newDescription,
                             @RequestParam(name = "rooms", required = false) List<String> roomList,
                             @RequestParam(name = "originalName") String originalName,
                             @RequestParam(name = "floatingRoomName", required = false) String floatingRoomName,
                             @RequestParam(name = "roomErrorExists", required = false) boolean roomErrorExists,
                             @RequestParam(name = "streetAddress") String streetAddress,
                             @RequestParam(name = "suburb") String suburb,
                             @RequestParam(name = "city") String city,
                             @RequestParam(name = "country") String country,
                             @RequestParam(name = "postcode") String postcode,
                             @RequestParam(required = false, defaultValue = "false") Boolean isSearching,
                             Model model) {
        logger.info("POST /editRenovationRecord/{id}/update");
        model.addAttribute("displayFloatingRoomName", floatingRoomName);

        RenovationRecord originalRenovationRecord = renovationRecordService.getRenovationRecordById(id);
        List<Room> existingRooms = originalRenovationRecord.getRooms();
        List<Room> updatedRooms = new ArrayList<>();

        List<String> existingRoomIds = existingRooms.stream()
                .filter(room -> room.getId() != null && room.getId() > 0) // Exclude new rooms
                .map(room -> String.valueOf(room.getId()))
                .toList();

        if (roomList != null) {
            updatedRooms = roomService.processRoomData(roomList, originalRenovationRecord, new ArrayList<>());
        }

        List<String> updatedRoomIds = updatedRooms.stream()
                .map(room -> String.valueOf(room.getId()))
                .toList();

        List<String> removedRoomIds = existingRoomIds.stream()
                .filter(roomId -> !updatedRoomIds.contains(roomId))
                .collect(Collectors.toList());

        if (!removedRoomIds.isEmpty()) {
            roomService.deleteRemovedRooms(removedRoomIds);
        }

        // get user account
        String accountEmail = accountService.getCurrentUserEmail();
        Account account = accountService.getAccountByEmail(accountEmail);

        // validate new entries
        errored = false;
        // Create a dummy record with the new name and current ID for uniqueness check
        RenovationRecord tempRecord = new RenovationRecord(newRenovationName, newDescription, updatedRooms, account, null);
        tempRecord.setId(originalRenovationRecord.getId());
        boolean isNotUniqueRecord = renovationRecordService.recordNameNotUniqueForThisUser(account.getId(), tempRecord);

        renovationRoomValidator.raiseRoomNameValidityError(model, roomErrorExists);

        boolean nameErrored = renovationNameValidator.isValidRenovationName(newRenovationName, model, false, isNotUniqueRecord, originalName, false);
        boolean descErrored = renovationDescriptionValidator.isInvalidRenovationDescription(newDescription, model);
        boolean roomErrored = renovationRoomValidator.isInvalidRoom(model, updatedRooms);
        boolean addressErrored = addressValidator.isInvalidAddress(streetAddress, suburb, city, country, postcode, errored, model);

        boolean errored = isNotUniqueRecord || nameErrored || descErrored || roomErrored|| addressErrored;
        if (errored) {
            resetModel(model, newRenovationName, newDescription, updatedRooms, streetAddress, suburb, city, country, postcode);
            model.addAttribute("renovationRecord", originalRenovationRecord);
            model.addAttribute("isSearching", isSearching);
            return "editRenovationRecordPage";
        } else {
            for (Room room : updatedRooms) {
                if (room.getId() == null) {
                    roomService.saveRoom(room);
                }
            }
            Address oldAddress = originalRenovationRecord.getAddress();
            Address newAddress = addressService.save(oldAddress, streetAddress, suburb, city, country, postcode);
            renovationRecordService.saveEdits(originalRenovationRecord, newRenovationName, newDescription, updatedRooms, newAddress);
            return "redirect:/{id}/renovationDetails?isSearching=" + isSearching;
        }
    }

    /**
     * Updates form with new data, calling interactions with database
     * @param id id of task to update
     * @return redirects to task details page or renovation details page
     */
    @PostMapping("/editRenovationTask/{id}/update")
    public String updateTask(@PathVariable("id") Long id,
                         @RequestParam(name = "name") String newName,
                         @RequestParam(name = "taskDescription") String newDescription,
                         @RequestParam(name = "roomSelection", required = false) List<String> roomsSelected,
                         @RequestParam(name = "taskDueDate") String newDate,
                         @RequestParam(name = "page", required = false, defaultValue = "0") int page,
                         @RequestParam(name = "pageSize", required = false, defaultValue = "0") int pageSize,
                         @RequestParam(name = "returnTo", required = false) String returnTo,
                         @RequestParam(value = "date", required = false) String date,
                         @RequestParam(name = "oldDate", required = false) String oldDate,
                         @RequestParam(value = "originalReturnTo", required = false) String originalReturnTo,
                         @RequestParam(required = false, defaultValue = "false") Boolean isSearching,
                         Model model) {
        logger.info("POST /editRenovationTask/{id}/update");

        model.addAttribute("date", date);
        model.addAttribute("returnTo", returnTo);
        model.addAttribute("originalReturnTo", originalReturnTo);
        model.addAttribute("isSearching", isSearching);

        Task originalTask = taskService.getTaskById(id);
        long renovationRecordID = originalTask.getRenovationRecordID();
        RenovationRecord renovationRecord = renovationRecordService.getRenovationRecordById(renovationRecordID);

        List<Long> roomsSelectedIds;
        if (roomsSelected != null) {
            roomsSelectedIds = roomsSelected.stream()
                    .map(Long::parseLong)
                    .collect(Collectors.toList());
        } else {
            roomsSelectedIds = List.of();
        }
        List<Room> updatedRooms = roomService.getRoomsByIds(roomsSelectedIds);

        // Validation here
        boolean nameError = renovationNameValidator.isValidRenovationName(newName, model, false, false, "", true);
        boolean descriptionError = renovationDescriptionValidator.isInvalidTaskDescription(newDescription, model);
        boolean dateErrorFormat = false;
        boolean dateErrorTimeframe = false;

        LocalDate parsedDueDate = null;
        if(newDate != null && !newDate.isEmpty()) {
            dateErrorFormat = dateFormatValidation.isInvalidYYYYMMDDDate(newDate, model);
            parsedDueDate = LocalDate.parse(newDate);
            dateErrorTimeframe = dateFormatValidation.isDateInPast(parsedDueDate, model);
        }

        if (nameError || descriptionError || dateErrorFormat || dateErrorTimeframe) {
            resetTaskModel(model, newName, newDescription, newDate, updatedRooms);
            model.addAttribute("renovationTask", originalTask);
            model.addAttribute("rooms", renovationRecord.getRooms());
            model.addAttribute("page", page);
            model.addAttribute("pageSize", pageSize);
            model.addAttribute("returnTo", returnTo);
            model.addAttribute("originalReturnTo", originalReturnTo);
            model.addAttribute("date", date);
            model.addAttribute("oldDate", oldDate);
            return "editRenovationTaskPage";
        }

        taskService.saveEdits(originalTask, newName, newDescription, parsedDueDate, updatedRooms);

        if ("taskDetails".equals(returnTo)) {
            // When editing from task details, return to task details with the original return to saved
            String redirectUrl = "redirect:/taskDetails/" + id;
            if (originalReturnTo != null) {
                redirectUrl += "?returnTo=" + originalReturnTo;
                if (date != null) {
                    redirectUrl += "&date=" + date;
                }
                if (page > 0) {
                    redirectUrl += "&page=" + page;
                }
                if (pageSize > 0) {
                    redirectUrl += "&pageSize=" + pageSize;
                }
            } else {
                redirectUrl += "?returnTo=details";
                if (date != null) {
                    redirectUrl += "&date=" + date;
                }
            }
            redirectUrl += "&isSearching=" + isSearching;
            return redirectUrl;
        } else if ("calendar".equals(returnTo)) {
            // When editing from calendar view, go back to the original date and highlight it
            String dateToShow = oldDate != null && !oldDate.isEmpty() ? oldDate : date;
            return "redirect:/" + renovationRecordID + "/renovationDetails?tab=calendar&date=" +
                   dateToShow + "&highlightCalendar=true&highlightDate=" + dateToShow + "&isSearching=" + isSearching;
        } else {
            // When editing directly from renovation details, return to renovation details
            return "redirect:/" + renovationRecordID + "/renovationDetails?page=" + page + "&pageSize=" + pageSize + "&isSearching=" + isSearching;
        }
    }

    /**
     * Resets attribute values of the model
     * @param model renovation record model
     * @param name renovation name
     * @param renovationDescription renovation description
     * @param roomList renovation room list
     * @param streetAddress street address input value
     * @param suburb suburb input value
     * @param city city input value
     * @param country country input value
     * @param postcode postcode input value
     */
    private void resetModel(Model model, String name, String renovationDescription, List<Room> roomList, String streetAddress, String suburb, String city, String country, String postcode) {
        model.addAttribute("displayName", name);
        model.addAttribute("displayRenovationDescription", renovationDescription);
        model.addAttribute("displayRooms", roomList);
        model.addAttribute("nameValidityRegex", nameValidityRegex);
        model.addAttribute("streetAddress", streetAddress);
        model.addAttribute("suburb", suburb);
        model.addAttribute("city", city);
        model.addAttribute("country", country);
        model.addAttribute("postcode", postcode);
        model.addAttribute("address", new nz.ac.canterbury.seng302.homehelper.entity.Address(streetAddress, suburb, city, country, postcode));
    }

    /**
     * Resets attribute values of the task model
     * @param model task record model
     * @param taskName renovation task name
     * @param taskDescription renovation task description
     * @param dueDate renovation task due date
     * @param selectedRooms renovation task room list
     */
    private void resetTaskModel(Model model, String taskName, String taskDescription, String dueDate, List<Room> selectedRooms) {
        model.addAttribute("displayName", taskName);
        model.addAttribute("displayTaskDescription", taskDescription);
        model.addAttribute("displayDate", dueDate);
        model.addAttribute("selectedRooms", selectedRooms);
    }

    /**
     * Displays error message upon adding a room name, then sends response back to the JavaScript (used by create)
     * @param roomName room to be checked
     * @return response entity
     */
    @PostMapping("/add-room-create")
    public ResponseEntity<String> roomErrorCreate(@RequestParam String roomName) {
        if(roomName.length() > ValidationLimits.MAX_ROOM_LENGTH) {
            return ResponseEntity.badRequest().body("Renovation record room names cannot exceed 256 characters.");
        }
        if (!roomName.matches(nameValidityRegex)) {
            return ResponseEntity.badRequest().body("Renovation record room names must only include letters, numbers, spaces, dots, hyphens, or apostrophes.");
        }
        return ResponseEntity.ok("Room added successfully!"); // Success message
    }

    /**
     * Sets the icon for a task
     * @param taskId id of the task to set the icon for
     * @param iconFilename filename of the icon to set
     * @return response entity with success message
     */
    @PostMapping("/setTaskIcon")
    public ResponseEntity<String> setTaskIcon(@RequestParam Long taskId, @RequestParam String iconFilename) {
        Task task = taskService.getTaskById(taskId);

        logger.info("Setting icon for task with ID: {}", taskId);

        if (task == null) {
            return ResponseEntity.notFound().build();
        }

        task.setIcon(iconFilename);
        task.setIsDefaultIcon(false);
        taskService.saveTask(task);

        return ResponseEntity.ok("Icon set successfully");
    }

    /**
     * Removes the icon for a task
     * @param taskId id of the task to remove the icon from
     * @return response entity with success message
     */
    @PostMapping("/removeTaskIcon")
    public ResponseEntity<String> removeTaskIcon(@RequestParam Long taskId) {
        Task task = taskService.getTaskById(taskId);
        logger.info("Removing icon for task with ID: {}", taskId);
        if (task == null) {
            return ResponseEntity.notFound().build();
        }
        task.setIcon("wrench-adjustable-circle.svg");
        task.setIsDefaultIcon(true);
        taskService.saveTask(task);
        return ResponseEntity.ok("Icon removed successfully");
    }

    /**
     * Displays the details of a task
     * @param taskId id of the task to display
     * @param model model to add attributes to
     * @return thymeleaf taskDetailsPage
     */
    @GetMapping("/taskDetails/{taskId}")
    public String taskDetails(@PathVariable("taskId") Long taskId,
                              @RequestParam(name = "page", required = false, defaultValue = "0") int page,
                              @RequestParam(name = "pageSize", required = false, defaultValue = "0") int pageSize,
                              @RequestParam(value = "returnTo", required = false) String returnTo,
                              @RequestParam(value = "date", required = false) String date,
                              @RequestParam(required = false, defaultValue = "false") Boolean isSearching,
                              Model model) {
        logger.info("GET /taskDetails/{}", taskId);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED") ) {
            return "redirect:/login";
        }

        model.addAttribute("date", date);
        model.addAttribute("isLoggedIn", true);
        model.addAttribute("returnTo", returnTo);
        model.addAttribute("isSearching", isSearching);
        String currentUser = accountService.getCurrentUserEmail();
        Account account = accountService.getAccountByEmail(currentUser);
        Task task = taskService.getTaskById(taskId);
        Long renovationRecordId = task.getRenovationRecordID();
        RenovationRecord record = renovationRecordService.getRenovationRecordById(renovationRecordId);

        if (!accountService.checkRenovationRecordBelongsToUser(account, renovationRecordId)) {
            logger.info("Renovation record does not belong to user");
            model.addAttribute("userOwnsRecord",false);
            if(!(record.getIsPublic())){
                logger.info("Renovation record does not belong to user and is not public");
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Renovation record does not belong to logged in user, please try another record");
            }
            // Set page title URL for browse renovations path
            model.addAttribute("pageTitleUrl", "/browseRenovations");
            model.addAttribute("pageTitle", "Browse Renovations");
        }
        else {
            logger.info("Renovation record belongs to user");
            model.addAttribute("userOwnsRecord",true);
            // Set page title URL for my renovations path
            model.addAttribute("pageTitleUrl", "/myRenovations");
            model.addAttribute("pageTitle", "My Renovations");
        }

        RenovationRecord renovationRecord = task.getRenovationRecord();
        List<Room> rooms = renovationRecord.getRooms();

        model.addAttribute("displayDate", task.getDate());
        model.addAttribute("page", page);
        model.addAttribute("pageSize", pageSize);
        model.addAttribute("task", task);
        model.addAttribute("renovationRecord", renovationRecord);
        model.addAttribute("rooms", rooms);
        return "taskDetailsPage";
    }

    /**
     * Send all subscribers of a user a notification about a renovation record
     * @param id id of renovation record
     */
    @PostMapping("/toggleRenovationVisibility/{id}")
    public ResponseEntity<Void> sendEmailAfterToggle(@PathVariable("id") Long id, HttpServletRequest request) throws MessagingException {
        String accountEmail = accountService.getCurrentUserEmail();
        Account account = accountService.getAccountByEmail(accountEmail);
        RenovationRecord publicRecord = renovationRecordService.getRenovationRecordById(id);
        List<Account> listOfSubscribers = accountService.getAccountSubscribers(account.getId());
        String streamLink = UriComponentsBuilder
                .fromHttpUrl(appBaseUrl)
                .path(request.getContextPath() + "/{id}/browseRenovationDetails")
                .buildAndExpand(id)
                .toUriString();

        logger.info("Account is private: {}", account.getIsPrivate());
        if (!account.getIsPrivate()) {
            for(Account subscriber : listOfSubscribers){
                if (!subscriber.isMock()) {
                    emailService.sendRenovationPublicEmail(subscriber.getEmail(),account.getUsername(),
                            publicRecord, streamLink );
                }
            }
        }
        return ResponseEntity.noContent().build();
    }
}
