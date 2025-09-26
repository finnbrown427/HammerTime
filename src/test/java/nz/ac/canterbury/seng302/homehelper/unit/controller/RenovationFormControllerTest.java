package nz.ac.canterbury.seng302.homehelper.unit.controller;
import nz.ac.canterbury.seng302.homehelper.controller.RenovationFormController;
import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.service.*;
import nz.ac.canterbury.seng302.homehelper.validation.ValidationLimits;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;


public class RenovationFormControllerTest {

    private static RenovationFormController renovationFormController;
    private static RenovationRecordService renovationRecordServiceSpy;
    private static AccountService accountServiceSpy;
    private static RoomService roomService;
    private static TaskService taskService;
    private static EmailService emailService;



    private static final long accountId = 1L;

    private Model model;

    private static final String VALID_STREET_ADDRESS = "12 ilam road";
    private static final String INVALID_STREET_ADDRESS = "12 ilam road!!";
    private static final String VALID_SUBURB = "Redwood";
    private static final String INVALID_SUBURB = "!!!!!!";
    private static final String VALID_CITY = "Christchurch";
    private static final String INVALID_CITY = "Christch!ucrhc";
    private final String VALID_COUNTRY = "New York";
    private static final String VALID_POSTCODE = "123 West";
    private static final String INVALID_POSTCODE = "1 23 West!!!";
    private static final Long ID = 2L;
    private static final String ORIGINAL_NAME = "House 2";
    private static final String NAME_WITH_WHITE_SPACE = "     House     ";
    private static final String NEW_DESCRIPTION = "Updated description";
    private static final List<String> EMPTY_ROOM_LIST = new ArrayList<>();
    private static final String VALID_TASK = "Test Task";
    private static final String VALID_TASK_DESCRIPTION = "This is a test task description";
    private static final String CALENDAR_TAB = "calendar";
    private static final String DETAILS_TAB = "details";
    private static final String VALID_TASK_DUE_DATE = "2026-10-01";
    private static final String INVALID_TASK_DUE_DATE = "2023-10-01";
    private static final boolean IS_SEARCHING = false;



    @BeforeAll
    static void initMockControllers() {
        renovationRecordServiceSpy = Mockito.mock(RenovationRecordService.class);
        accountServiceSpy = Mockito.mock(AccountService.class);
        AddressService addressService = Mockito.mock(AddressService.class);
        roomService = Mockito.mock(RoomService.class);
        taskService = Mockito.mock(TaskService.class);

        renovationFormController = new RenovationFormController(renovationRecordServiceSpy, accountServiceSpy,
                roomService, taskService, addressService, emailService);
    }

    @BeforeEach
    void setup() {
        // Reset mocks and initialize the model before each test
        model = Mockito.mock(Model.class);  // Initialize model mock here
        Mockito.reset(renovationRecordServiceSpy, accountServiceSpy, roomService);  // Reset relevant mocks

        // Mock account to associate fake account with record
        Account mockAccount = Mockito.mock(Account.class);
        when(mockAccount.getId()).thenReturn(accountId);
        when(accountServiceSpy.getCurrentUserEmail()).thenReturn("test@example.com");
        when(accountServiceSpy.getAccountByEmail("test@example.com")).thenReturn(mockAccount);
    }


    @Test
    void testForm_DefaultValues() {
        String viewName = renovationFormController.submitRecord("Reno1", "Reno description", null, null, false, VALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, model);

        assertEquals("redirect:/0/renovationDetails", viewName);
    }

    @Test
    void testForm_WithParameters_ErrorMessage_DescriptionTrimmed() {
        String viewName = renovationFormController.submitRecord("Renovation", "Reno description", null, null, false, VALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, model);

        assertEquals("redirect:/0/renovationDetails", viewName);

    }

    @Test
    void testSubmitForm() {
        String viewName = renovationFormController.submitRecord("John", "Example Description", null, null, false, VALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, model);

        assertEquals("redirect:/0/renovationDetails", viewName);
    }


    @Test
    void testSubmitForm_ValidForm_FormSubmitted() {
        String viewName = renovationFormController.submitRecord("UniqueName", "Valid Description", Arrays.asList("Living Room", "Bedroom"), null, false,  VALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, model);

        assertEquals("redirect:/0/renovationDetails", viewName);
    }

    @Test
    void testSubmitRecord_NameIsNotUnique() {
        //Init variables
        String name = "NonUniqueName";
        String renovationDescription = "Valid Description";
        List<String> roomList = Arrays.asList("Living Room", "Bedroom");

        // Mock room entities
        Room room1 = new Room();
        room1.setName("Living Room");
        Room room2 = new Room();
        room2.setName("Bedroom");
        List<Room> roomEntities = Arrays.asList(room1, room2);

        Mockito.when(roomService.convertToRooms(Arrays.asList("Living Room", "Bedroom"))).thenReturn(roomEntities);

        // when this is called, mock unique name check to return false
        when(renovationRecordServiceSpy.recordNameNotUniqueForThisUser(eq(accountId), any(RenovationRecord.class))).thenReturn(true);

        // Mock the model to check attributes
        when(model.getAttribute("originalName")).thenReturn("DifferentName");

        // Call the controller method
        String result = renovationFormController.submitRecord(name, renovationDescription, roomList, null,false, VALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, model);

        // Assert that the result is "createRenovationRecordPage", meaning we failed validity check
        assertEquals("createRenovationRecordPage", result);

        // Verify that the error message was set in the model
        Mockito.verify(model).addAttribute("nameError", "Renovation names must be unique");
        Mockito.verify(model).addAttribute("displayName", name);
        Mockito.verify(model).addAttribute("displayRenovationDescription", renovationDescription);
        Mockito.verify(model).addAttribute("displayRooms", roomEntities);
    }


    @Test
    void testSubmitForm_InvalidRoomName() {
        Room room1 = new Room();
        room1.setName("Living Room");
        Room room2 = new Room();
        room2.setName("Invalid@Room");

        List<Room> roomEntities = Arrays.asList(room1, room2);

        Mockito.when(roomService.convertToRooms(Arrays.asList("Living Room", "Invalid@Room"))).thenReturn(roomEntities);

        String viewName = renovationFormController.submitRecord("ValidName", "Valid Description", Arrays.asList("Living Room", "Invalid@Room"),null, false, VALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, model);

        assertEquals("createRenovationRecordPage", viewName);
        Mockito.verify(model).addAttribute("roomError", "Renovation record room names must only include letters, numbers, spaces, dots, hyphens or apostrophes");
        Mockito.verify(model).addAttribute("displayName", "ValidName");
        Mockito.verify(model).addAttribute("displayRenovationDescription", "Valid Description");
        Mockito.verify(model).addAttribute("displayRooms", roomEntities);
    }

    @Test
    void testSubmitForm_DescriptionExceedsCharacterLimit() {
        String longDescription = "a".repeat(ValidationLimits.MAX_DESCRIPTION_LENGTH + 1);
        String viewName = renovationFormController.submitRecord("ValidName", longDescription, Arrays.asList("Living Room", "Bedroom"), null, false, VALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, model);

        assertEquals("createRenovationRecordPage", viewName);
        Mockito.verify(model).addAttribute("descriptionError", "Renovation record description must be 512 characters or less");
        Mockito.verify(model).addAttribute("displayName", "ValidName");
        Mockito.verify(model).addAttribute("displayRenovationDescription", longDescription);
    }

    @Test
    void testSubmitForm_EmptyName() {
        String viewName = renovationFormController.submitRecord("", "Example Description", Arrays.asList("Living Room", "Bedroom"),null,false, VALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, model);

        assertEquals("createRenovationRecordPage", viewName);
        Mockito.verify(model).addAttribute("nameError", "Renovation record name cannot be empty");
        Mockito.verify(model).addAttribute("displayName", "");
        Mockito.verify(model).addAttribute("displayRenovationDescription", "Example Description");
    }

    @Test
    void testInvalidRoomName() {
        ResponseEntity<String> response = renovationFormController.roomErrorCreate("Invalid@Room!");
        assertEquals(400, response.getStatusCode().value());
        assertEquals("Renovation record room names must only include letters, numbers, spaces, dots, hyphens, or apostrophes.", response.getBody());
    }

    @Test
    void testValidRoomName() {
        ResponseEntity<String> response = renovationFormController.roomErrorCreate("Bedroom");
        assertEquals(200, response.getStatusCode().value());
        assertEquals("Room added successfully!", response.getBody());
    }

    @Test
    void testValidRoomNameWithSpace() {
        ResponseEntity<String> response = renovationFormController.roomErrorCreate("Living Room");
        assertEquals(200, response.getStatusCode().value());
        assertEquals("Room added successfully!", response.getBody());
    }

    @Test
    void testValidRoomNameWithValidCharacters() {
        ResponseEntity<String> response = renovationFormController.roomErrorCreate("卧室");
        assertEquals(200, response.getStatusCode().value());
        assertEquals("Room added successfully!", response.getBody());
    }

    @Test
    void testUpdateForm_invalidStreetAddress_UpdateUnsuccessful() {

        Account mockAccount = Mockito.mock(Account.class);
        when(mockAccount.getId()).thenReturn(accountId);
        when(mockAccount.getRenovationRecords()).thenReturn(new ArrayList<>());

        RenovationRecord recordToEdit = new RenovationRecord(ORIGINAL_NAME, NEW_DESCRIPTION, new ArrayList<>(), mockAccount, null);
        recordToEdit.setId(ID);
        when(renovationRecordServiceSpy.getRenovationRecordById(ID)).thenReturn(recordToEdit);

        String path = renovationFormController.updateForm(ID, NAME_WITH_WHITE_SPACE, NEW_DESCRIPTION, EMPTY_ROOM_LIST, ORIGINAL_NAME, "", false, INVALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, IS_SEARCHING, model);
        verify(model).addAttribute("displayName", NAME_WITH_WHITE_SPACE);
        verify(model).addAttribute("displayRenovationDescription", NEW_DESCRIPTION);
        verify(model).addAttribute("displayRooms", EMPTY_ROOM_LIST);
        verify(model).addAttribute("streetAddressError", "Street address contains invalid characters.");
        verify(model).addAttribute("streetAddressClass", "is-invalid");
        verify(model).addAttribute("suburb", VALID_SUBURB);
        verify(model).addAttribute("city", VALID_CITY);
        verify(model).addAttribute("postcode", VALID_POSTCODE);
        assertEquals("editRenovationRecordPage", path);
    }

    @Test
    void testUpdateForm_invalidSuburb_UpdateUnsuccessful() {

        Account mockAccount = Mockito.mock(Account.class);
        when(mockAccount.getId()).thenReturn(accountId);
        when(mockAccount.getRenovationRecords()).thenReturn(new ArrayList<>());

        RenovationRecord recordToEdit = new RenovationRecord(ORIGINAL_NAME, NEW_DESCRIPTION, new ArrayList<>(), mockAccount, null);
        recordToEdit.setId(ID);
        when(renovationRecordServiceSpy.getRenovationRecordById(ID)).thenReturn(recordToEdit);

        String path = renovationFormController.updateForm(ID, NAME_WITH_WHITE_SPACE, NEW_DESCRIPTION, EMPTY_ROOM_LIST, ORIGINAL_NAME, "", false, VALID_STREET_ADDRESS, INVALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, IS_SEARCHING, model);
        verify(model).addAttribute("displayName", NAME_WITH_WHITE_SPACE);
        verify(model).addAttribute("displayRenovationDescription", NEW_DESCRIPTION);
        verify(model).addAttribute("displayRooms", EMPTY_ROOM_LIST);
        verify(model).addAttribute("streetAddress", VALID_STREET_ADDRESS);
        verify(model).addAttribute("suburb", INVALID_SUBURB);
        verify(model).addAttribute("city", VALID_CITY);
        verify(model).addAttribute("postcode", VALID_POSTCODE);
        verify(model).addAttribute("suburbError", "Suburb contains invalid characters.");
        verify(model).addAttribute("suburbClass", "is-invalid");
        assertEquals("editRenovationRecordPage", path);
    }

    @Test
    void testUpdateForm_invalidCountry_UpdateUnsuccessful() {

        Account mockAccount = Mockito.mock(Account.class);
        when(mockAccount.getId()).thenReturn(accountId);
        when(mockAccount.getRenovationRecords()).thenReturn(new ArrayList<>());

        RenovationRecord recordToEdit = new RenovationRecord(ORIGINAL_NAME, NEW_DESCRIPTION, new ArrayList<>(), mockAccount, null);
        recordToEdit.setId(ID);
        when(renovationRecordServiceSpy.getRenovationRecordById(ID)).thenReturn(recordToEdit);

        String INVALID_COUNTRY = "New York!!!";
        String path = renovationFormController.updateForm(ID, NAME_WITH_WHITE_SPACE, NEW_DESCRIPTION, EMPTY_ROOM_LIST, ORIGINAL_NAME, "", false, VALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, INVALID_COUNTRY, VALID_POSTCODE, IS_SEARCHING, model);
        verify(model).addAttribute("displayName", NAME_WITH_WHITE_SPACE);
        verify(model).addAttribute("displayRenovationDescription", NEW_DESCRIPTION);
        verify(model).addAttribute("displayRooms", EMPTY_ROOM_LIST);
        verify(model).addAttribute("streetAddress", VALID_STREET_ADDRESS);
        verify(model).addAttribute("suburb", VALID_SUBURB);
        verify(model).addAttribute("city", VALID_CITY);
        verify(model).addAttribute("postcode", VALID_POSTCODE);
        verify(model).addAttribute("countryError", "Country contains invalid characters.");
        verify(model).addAttribute("countryClass", "is-invalid");
        assertEquals("editRenovationRecordPage", path);
    }

    @Test
    void testUpdateForm_invalidCity_UpdateUnsuccessful() {

        Account mockAccount = Mockito.mock(Account.class);
        when(mockAccount.getId()).thenReturn(accountId);
        when(mockAccount.getRenovationRecords()).thenReturn(new ArrayList<>());

        RenovationRecord recordToEdit = new RenovationRecord(ORIGINAL_NAME, NEW_DESCRIPTION, new ArrayList<>(), mockAccount, null);
        recordToEdit.setId(ID);
        when(renovationRecordServiceSpy.getRenovationRecordById(ID)).thenReturn(recordToEdit);

        String path = renovationFormController.updateForm(ID, NAME_WITH_WHITE_SPACE, NEW_DESCRIPTION, EMPTY_ROOM_LIST, ORIGINAL_NAME, "", false, VALID_STREET_ADDRESS, VALID_SUBURB, INVALID_CITY, VALID_COUNTRY, VALID_POSTCODE, IS_SEARCHING, model);
        verify(model).addAttribute("displayName", NAME_WITH_WHITE_SPACE);
        verify(model).addAttribute("displayRenovationDescription", NEW_DESCRIPTION);
        verify(model).addAttribute("displayRooms", EMPTY_ROOM_LIST);
        verify(model).addAttribute("streetAddress", VALID_STREET_ADDRESS);
        verify(model).addAttribute("suburb", VALID_SUBURB);
        verify(model).addAttribute("city", INVALID_CITY);
        verify(model).addAttribute("postcode", VALID_POSTCODE);
        verify(model).addAttribute("cityError", "City contains invalid characters.");
        verify(model).addAttribute("cityClass", "is-invalid");
        assertEquals("editRenovationRecordPage", path);
    }

    @Test
    void testUpdateTaskIcon_IconSelected_UpdateSuccessful() {
        Long taskId = 1L;
        String icon = "icon.png";
        Account mockAccount = Mockito.mock(Account.class);
        when(mockAccount.getId()).thenReturn(accountId);

        Task task = new Task();
        task.setId(taskId);
        task.setIcon(icon);

        when(taskService.getTaskById(taskId)).thenReturn(task);

        ResponseEntity<String> result = renovationFormController.setTaskIcon(taskId, icon);

        assertEquals(200, result.getStatusCodeValue());
        assertEquals("Icon set successfully", result.getBody());
        assertEquals("icon.png", task.getIcon());
    }

    @Test
    void testRemoveTaskIcon_IconSelected_UpdateSuccessful() {
        Long taskId = 1L;
        String icon = "icon.png";
        Account mockAccount = Mockito.mock(Account.class);
        when(mockAccount.getId()).thenReturn(accountId);

        Task task = new Task();
        task.setId(taskId);
        task.setIcon(icon);

        when(taskService.getTaskById(taskId)).thenReturn(task);

        ResponseEntity<String> response = renovationFormController.removeTaskIcon(taskId);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Icon removed successfully", response.getBody());
        assertEquals("wrench-adjustable-circle.svg", task.getIcon());
        assertTrue(task.getIsDefaultIcon());
        verify(taskService).saveTask(task);
    }

    @Test
    void testRemoveTaskIcon_NoIconSelected_TaskUnchanged() {
        Long taskId = 1L;
        Account mockAccount = Mockito.mock(Account.class);
        when(mockAccount.getId()).thenReturn(accountId);

        Task task = new Task();
        task.setId(taskId);

        when(taskService.getTaskById(taskId)).thenReturn(task);

        ResponseEntity<String> response = renovationFormController.removeTaskIcon(taskId);

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("Icon removed successfully", response.getBody());
        assertEquals("wrench-adjustable-circle.svg", task.getIcon());
        assertTrue(task.getIsDefaultIcon());
        verify(taskService).saveTask(task);
    }

    @Test
    void testUpdateTaskIcon_TaskNotFound_UpdateUnsuccessful() {
        Long taskId = 1L;
        String icon = "icon.png";

        when(taskService.getTaskById(taskId)).thenReturn(null);

        ResponseEntity<String> result = renovationFormController.setTaskIcon(taskId, icon);

        assertEquals(404, result.getStatusCodeValue());
        assertEquals(null, result.getBody());
    }

    @Test
    void testRemoveTaskIcon_TaskNotFound_RemoveUnsuccessful() {
        Long taskId = 1L;

        when(taskService.getTaskById(taskId)).thenReturn(null);

        ResponseEntity<String> result = renovationFormController.removeTaskIcon(taskId);

        assertEquals(404, result.getStatusCodeValue());
        assertNull(result.getBody());
    }

    @Test
    void testUpdateForm_invalidPostcode_UpdateUnsuccessful() {

        Account mockAccount = Mockito.mock(Account.class);
        when(mockAccount.getId()).thenReturn(accountId);
        when(mockAccount.getRenovationRecords()).thenReturn(new ArrayList<>());

        RenovationRecord recordToEdit = new RenovationRecord(ORIGINAL_NAME, NEW_DESCRIPTION, new ArrayList<>(), mockAccount, null);
        recordToEdit.setId(ID);
        when(renovationRecordServiceSpy.getRenovationRecordById(ID)).thenReturn(recordToEdit);

        String path = renovationFormController.updateForm(ID, NAME_WITH_WHITE_SPACE, NEW_DESCRIPTION, EMPTY_ROOM_LIST, ORIGINAL_NAME, "", false, VALID_STREET_ADDRESS, VALID_SUBURB, INVALID_CITY, VALID_COUNTRY, INVALID_POSTCODE, IS_SEARCHING, model);
        verify(model).addAttribute("displayName", NAME_WITH_WHITE_SPACE);
        verify(model).addAttribute("displayRenovationDescription", NEW_DESCRIPTION);
        verify(model).addAttribute("displayRooms", EMPTY_ROOM_LIST);
        verify(model).addAttribute("streetAddress", VALID_STREET_ADDRESS);
        verify(model).addAttribute("suburb", VALID_SUBURB);
        verify(model).addAttribute("postcode", INVALID_POSTCODE);
        verify(model).addAttribute("postcodeError", "Postcode contains invalid characters.");
        verify(model).addAttribute("postcodeClass", "is-invalid");
        assertEquals("editRenovationRecordPage", path);
    }

    @Test
    void testSubmitForm_InvalidStreetAddress_InputsNotCleared() {
        String viewName = renovationFormController.submitRecord(
                "ValidName", "Valid Description", Arrays.asList("Living Room"), null, false,
                INVALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, model);

        // Should stay on the same create page
        assertEquals("createRenovationRecordPage", viewName);
        // Address fields should be set back in the model
        Mockito.verify(model).addAttribute("streetAddress", INVALID_STREET_ADDRESS);
        Mockito.verify(model).addAttribute("suburb", VALID_SUBURB);
        Mockito.verify(model).addAttribute("city", VALID_CITY);
        Mockito.verify(model).addAttribute("country", VALID_COUNTRY);
        Mockito.verify(model).addAttribute("postcode", VALID_POSTCODE);
        Mockito.verify(model).addAttribute(Mockito.eq("address"), Mockito.argThat(addr ->
                addr instanceof nz.ac.canterbury.seng302.homehelper.entity.Address &&
                ((nz.ac.canterbury.seng302.homehelper.entity.Address) addr).getStreetAddress().equals(INVALID_STREET_ADDRESS) &&
                ((nz.ac.canterbury.seng302.homehelper.entity.Address) addr).getSuburb().equals(VALID_SUBURB) &&
                ((nz.ac.canterbury.seng302.homehelper.entity.Address) addr).getCity().equals(VALID_CITY) &&
                ((nz.ac.canterbury.seng302.homehelper.entity.Address) addr).getCountry().equals(VALID_COUNTRY) &&
                ((nz.ac.canterbury.seng302.homehelper.entity.Address) addr).getPostcode().equals(VALID_POSTCODE)
        ));
    }

    @Test
    void testUpdateForm_InvalidStreetAddress_InputsNotCleared() {

        Account mockAccount = Mockito.mock(Account.class);
        when(mockAccount.getId()).thenReturn(accountId);
        when(mockAccount.getRenovationRecords()).thenReturn(new ArrayList<>());

        RenovationRecord recordToEdit = new RenovationRecord(ORIGINAL_NAME, NEW_DESCRIPTION, new ArrayList<>(), mockAccount, null);
        recordToEdit.setId(ID);
        when(renovationRecordServiceSpy.getRenovationRecordById(ID)).thenReturn(recordToEdit);

        String path = renovationFormController.updateForm(ID, NAME_WITH_WHITE_SPACE, NEW_DESCRIPTION, EMPTY_ROOM_LIST, ORIGINAL_NAME, "", false, INVALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, IS_SEARCHING, model);
        verify(model).addAttribute("displayName", NAME_WITH_WHITE_SPACE);
        verify(model).addAttribute("displayRenovationDescription", NEW_DESCRIPTION);
        verify(model).addAttribute("displayRooms", EMPTY_ROOM_LIST);
        verify(model).addAttribute("streetAddressError", "Street address contains invalid characters.");
        verify(model).addAttribute("streetAddressClass", "is-invalid");
        verify(model).addAttribute("streetAddress", INVALID_STREET_ADDRESS);
        verify(model).addAttribute("suburb", VALID_SUBURB);
        verify(model).addAttribute("city", VALID_CITY);
        verify(model).addAttribute("country", VALID_COUNTRY);
        verify(model).addAttribute("postcode", VALID_POSTCODE);
        // Address should be set back in the model
        Mockito.verify(model).addAttribute(Mockito.eq("address"), Mockito.argThat(addr ->
                addr instanceof nz.ac.canterbury.seng302.homehelper.entity.Address &&
                        ((nz.ac.canterbury.seng302.homehelper.entity.Address) addr).getStreetAddress().equals(INVALID_STREET_ADDRESS) &&
                        ((nz.ac.canterbury.seng302.homehelper.entity.Address) addr).getSuburb().equals(VALID_SUBURB) &&
                        ((nz.ac.canterbury.seng302.homehelper.entity.Address) addr).getCity().equals(VALID_CITY) &&
                        ((nz.ac.canterbury.seng302.homehelper.entity.Address) addr).getCountry().equals(VALID_COUNTRY) &&
                        ((nz.ac.canterbury.seng302.homehelper.entity.Address) addr).getPostcode().equals(VALID_POSTCODE)
        ));
        // Should stay on the same edit page
        assertEquals("editRenovationRecordPage", path);
    }

    @Test
    void testSubmitCreateTaskForm_whenLastPageWasOnDetailsTab_ensureThatReturnToDetailsPageIsSet() {
        Account mockAccount = Mockito.mock(Account.class);
        when(mockAccount.getId()).thenReturn(accountId);
        when(mockAccount.getRenovationRecords()).thenReturn(new ArrayList<>());

        RenovationRecord recordToEdit = new RenovationRecord(ORIGINAL_NAME, NEW_DESCRIPTION, new ArrayList<>(), mockAccount, new ArrayList<>());
        recordToEdit.setId(ID);
        when(renovationRecordServiceSpy.getRenovationRecordById(ID)).thenReturn(recordToEdit);

        when(roomService.getRoomsByIds(anyList())).thenReturn(new ArrayList<>());
        doNothing().when(taskService).saveTask(any(Task.class));
        doNothing().when(roomService).saveRoom(any(Room.class));

        String viewName = renovationFormController.submitRenovationTask(ID, VALID_TASK, EMPTY_ROOM_LIST, VALID_TASK_DESCRIPTION, "", DETAILS_TAB, IS_SEARCHING, model);

        assertEquals("redirect:/{id}/renovationDetails?tab=details&isSearching=" + IS_SEARCHING, viewName);
    }

    @Test
    void testSubmitCreateTaskForm_whenLastPageWasOnCalendarTab_ensureThatReturnToCalendarTabIsSet() {
        Account mockAccount = Mockito.mock(Account.class);
        when(mockAccount.getId()).thenReturn(accountId);
        when(mockAccount.getRenovationRecords()).thenReturn(new ArrayList<>());

        RenovationRecord recordToEdit = new RenovationRecord(ORIGINAL_NAME, NEW_DESCRIPTION, new ArrayList<>(), mockAccount, new ArrayList<>());
        recordToEdit.setId(ID);
        when(renovationRecordServiceSpy.getRenovationRecordById(ID)).thenReturn(recordToEdit);

        when(roomService.getRoomsByIds(anyList())).thenReturn(new ArrayList<>());
        doNothing().when(taskService).saveTask(any(Task.class));
        doNothing().when(roomService).saveRoom(any(Room.class));

        String viewName = renovationFormController.submitRenovationTask(ID, VALID_TASK, EMPTY_ROOM_LIST, VALID_TASK_DESCRIPTION, VALID_TASK_DUE_DATE, CALENDAR_TAB, IS_SEARCHING, model);

        assertEquals("redirect:/{id}/renovationDetails?tab=calendar&date=" + VALID_TASK_DUE_DATE + "&isSearching=" + IS_SEARCHING , viewName);
    }

    @Test
    void testSubmitCreateTaskForm_onValidationError_ensureThatReturnToPageVariablePersists() {
        Account mockAccount = Mockito.mock(Account.class);
        when(mockAccount.getId()).thenReturn(accountId);
        when(mockAccount.getRenovationRecords()).thenReturn(new ArrayList<>());

        RenovationRecord recordToEdit = new RenovationRecord(ORIGINAL_NAME, NEW_DESCRIPTION, new ArrayList<>(), mockAccount, new ArrayList<>());
        recordToEdit.setId(ID);
        when(renovationRecordServiceSpy.getRenovationRecordById(ID)).thenReturn(recordToEdit);

        when(roomService.getRoomsByIds(anyList())).thenReturn(new ArrayList<>());
        doNothing().when(taskService).saveTask(any(Task.class));
        doNothing().when(roomService).saveRoom(any(Room.class));

        String viewName = renovationFormController.submitRenovationTask(ID, VALID_TASK, EMPTY_ROOM_LIST, VALID_TASK_DESCRIPTION, INVALID_TASK_DUE_DATE, CALENDAR_TAB, IS_SEARCHING, model);

        assertEquals("createRenovationTaskPage", viewName);
        Mockito.verify(model).addAttribute("returnTo", CALENDAR_TAB);
    }
}
