package nz.ac.canterbury.seng302.homehelper.unit.controller;
import nz.ac.canterbury.seng302.homehelper.controller.RenovationFormController;
import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.service.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;



public class RenovationFormControllerTest {

    private static RenovationFormController renovationFormController;
    private static RenovationRecordService renovationRecordServiceSpy;
    private static AccountService accountServiceSpy;
    private static RoomService roomService;
    private static TaskService taskService;
    private static TagService tagService;

    private static final long accountId = 1L;

    private Model model;

    @BeforeAll
    static void initMockControllers() {
        renovationRecordServiceSpy = Mockito.mock(RenovationRecordService.class);
        accountServiceSpy = Mockito.mock(AccountService.class);
        roomService = Mockito.mock(RoomService.class);
        taskService = Mockito.mock(TaskService.class);
        tagService = Mockito.mock(TagService.class);

        renovationFormController = new RenovationFormController(renovationRecordServiceSpy, accountServiceSpy, roomService, taskService,tagService);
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
        Model model = Mockito.mock(Model.class);

        String viewName = renovationFormController.submitRecord("Reno1", " ", null, null, false, model);

        assertEquals("redirect:/myRenovations", viewName);
    }

    @Test
    void testForm_WithParameters_ErrorMessage_DescriptionTrimmed() {

        Model model = Mockito.mock(Model.class);

        String viewName = renovationFormController.submitRecord("Renovation", " ", null, null, false,model);

        assertEquals("redirect:/myRenovations", viewName);

    }

    @Test
    void testSubmitForm() {

        Model model = Mockito.mock(Model.class);
        String viewName = renovationFormController.submitRecord("John", "Example Description", null, null, false,model);

        assertEquals("redirect:/myRenovations", viewName);
    }


    @Test
    void testSubmitForm_ValidForm_FormSubmitted() {
        Model model = Mockito.mock(Model.class);
        String viewName = renovationFormController.submitRecord("UniqueName", "Valid Description", Arrays.asList("Living Room", "Bedroom"), null, false, model);

        assertEquals("redirect:/myRenovations", viewName);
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
        Model model = Mockito.mock(Model.class);
        when(model.getAttribute("originalName")).thenReturn("DifferentName");

        // Call the controller method
        String result = renovationFormController.submitRecord(name, renovationDescription, roomList, null,false,model);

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
        Model model = Mockito.mock(Model.class);

        Room room1 = new Room();
        room1.setName("Living Room");
        Room room2 = new Room();
        room2.setName("Invalid@Room");

        List<Room> roomEntities = Arrays.asList(room1, room2);

        Mockito.when(roomService.convertToRooms(Arrays.asList("Living Room", "Invalid@Room"))).thenReturn(roomEntities);

        String viewName = renovationFormController.submitRecord("ValidName", "Valid Description", Arrays.asList("Living Room", "Invalid@Room"),null, false,model);

        assertEquals("createRenovationRecordPage", viewName);
        Mockito.verify(model).addAttribute("roomError", "Renovation record room names must only include letters, numbers, spaces, dots, hyphens or apostrophes");
        Mockito.verify(model).addAttribute("displayName", "ValidName");
        Mockito.verify(model).addAttribute("displayRenovationDescription", "Valid Description");
        Mockito.verify(model).addAttribute("displayRooms", roomEntities);
    }

    @Test
    void testSubmitForm_DescriptionExceedsCharacterLimit() {
        Model model = Mockito.mock(Model.class);
        String longDescription = "a".repeat(513);
        String viewName = renovationFormController.submitRecord("ValidName", longDescription, Arrays.asList("Living Room", "Bedroom"), null, false,model);

        assertEquals("createRenovationRecordPage", viewName);
        Mockito.verify(model).addAttribute("descriptionError", "Renovation record description must be 512 characters or less");
        Mockito.verify(model).addAttribute("displayName", "ValidName");
        Mockito.verify(model).addAttribute("displayRenovationDescription", longDescription);
    }

    @Test
    void testSubmitForm_EmptyName() {
        Model model = Mockito.mock(Model.class);
        String viewName = renovationFormController.submitRecord("", "Example Description", Arrays.asList("Living Room", "Bedroom"),null,false, model);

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
    void testSubmitRecord_NameWithWhitespaceIsNotUnique_UpdateUnsuccessful() {
        // Init variables
        String nameWithWhitespace = "   NonUniqueName   "; // Simulate user input with extra whitespace
        String trimmedName = "NonUniqueName"; // What the system should internally compare against
        String renovationDescription = "Valid Description";
        List<String> roomList = Arrays.asList("Living Room", "Bedroom");

        // Mock room entities
        Room room1 = new Room();
        room1.setName("Living Room");
        Room room2 = new Room();
        room2.setName("Bedroom");
        List<Room> roomEntities = Arrays.asList(room1, room2);

        // Mock room service conversion
        when(roomService.convertToRooms(roomList)).thenReturn(roomEntities);

        // Simulate name is not unique even after trimming
        when(renovationRecordServiceSpy.recordNameNotUniqueForThisUser(eq(accountId), argThat(record ->
                record.getName().equals(trimmedName)))).thenReturn(true);

        // Mock the model to check attributes
        Model model = Mockito.mock(Model.class);
        when(model.getAttribute("originalName")).thenReturn("DifferentName");

        // Call the controller method
        String result = renovationFormController.submitRecord(nameWithWhitespace, renovationDescription, roomList, null, false,model);

        // Assert that we go back to the form due to non-unique name
        assertEquals("createRenovationRecordPage", result);

        // Verify that the name was not trimmed and validation triggered the error
        verify(model).addAttribute("nameError", "Renovation names must be unique");
        verify(model).addAttribute("displayName", nameWithWhitespace.trim());
        verify(model).addAttribute("displayRenovationDescription", renovationDescription);
        verify(model).addAttribute("displayRooms", roomEntities);
    }


    @Test
    void testUpdateForm_NameNotUniqueDueToWhitespaceName_UpdateUnsuccessful() {
        Long id = 2L;
        String originalName = "House 2";
        String nameWithWhitespace = "     House     ";
        String trimmedName = nameWithWhitespace.trim(); // "House"
        String newDescription = "Updated description";
        List<String> roomList = new ArrayList<>();

        Account mockAccount = Mockito.mock(Account.class);
        when(mockAccount.getId()).thenReturn(accountId);
        when(mockAccount.getRenovationRecords()).thenReturn(new ArrayList<>());

        RenovationRecord recordToEdit = new RenovationRecord(originalName, "Old desc", new ArrayList<>(), mockAccount, null);
        recordToEdit.setId(id);
        when(renovationRecordServiceSpy.getRenovationRecordById(id)).thenReturn(recordToEdit);

        // Simulate that another record with name "House" already exists
        when(renovationRecordServiceSpy.recordNameNotUniqueForThisUser(eq(accountId), argThat(record ->
                record.getName().equals(trimmedName)))).thenReturn(true);

        Model model = Mockito.mock(Model.class);
        String result = renovationFormController.updateForm(id, nameWithWhitespace, newDescription, roomList, originalName, "", false, null, model);

        // Assert: should stay on the edit page
        assertEquals("editRenovationRecordPage", result);

        // Check expected model attributes
        Mockito.verify(model).addAttribute("nameError", "Renovation names must be unique");
        Mockito.verify(model).addAttribute("displayName", nameWithWhitespace.trim());
        Mockito.verify(model).addAttribute("displayRenovationDescription", newDescription);
        Mockito.verify(model).addAttribute("displayRooms", roomList);
    }

    @Test
    void testAddTag_ValidNameAndLessThan5TagsExist_TagAdded() {
        Long id = 2L;
        String originalName = "House 2";
        Account mockAccount = Mockito.mock(Account.class);
        when(mockAccount.getId()).thenReturn(accountId);
        when(mockAccount.getRenovationRecords()).thenReturn(new ArrayList<>());
        RenovationRecord record = new RenovationRecord(originalName, "Old desc", new ArrayList<>(), mockAccount, null);
        record.setId(id);
        when(renovationRecordServiceSpy.getRenovationRecordById(id)).thenReturn(record);

        String tagName = "WOW";
        ResponseEntity<String> response = renovationFormController.addTag(tagName,id);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("Tag added successfully!", response.getBody());
        assertEquals(tagName, record.getTags().get(0).getName());
    }
}
