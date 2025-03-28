package nz.ac.canterbury.seng302.homehelper.unit.controller;
import nz.ac.canterbury.seng302.homehelper.controller.RenovationFormController;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.RoomService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;



public class RenovationFormControllerTest {

    private static RenovationFormController renovationFormController;
    private static RenovationRecordService renovationRecordServiceSpy;
    private static AccountService accountServiceSpy;
    private static RoomService roomService;

    private static final long accountId = 1L;

    private Model model;

    @BeforeAll
    static void initMockControllers() {
        renovationRecordServiceSpy = Mockito.mock(RenovationRecordService.class);
        accountServiceSpy = Mockito.mock(AccountService.class);
        roomService = Mockito.mock(RoomService.class);
        renovationFormController = new RenovationFormController(renovationRecordServiceSpy, accountServiceSpy, roomService);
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
        when(accountServiceSpy.getAccount("test@example.com")).thenReturn(mockAccount);
    }


    @Test
    void testForm_DefaultValues() {
        Model model = Mockito.mock(Model.class);

        String viewName = renovationFormController.submitRecord("Reno1", " ", null, model);

        assertEquals("redirect:/myRenovations", viewName);
    }

    @Test
    void testForm_WithParameters_RoomAdded() {

        Model model = Mockito.mock(Model.class);

        String viewName = renovationFormController.submitRecord("Renovation", "Example Description", List.of("Living Room, Bedroom"), model);

        assertEquals("createRenovationRecordPage", viewName);
        Mockito.verify(model).addAttribute("displayName", "Renovation");
        Mockito.verify(model).addAttribute("displayRenovationDescription", "Example Description");
        Mockito.verify(model).addAttribute("displayRooms", List.of("Living Room, Bedroom"));
    }

    @Test
    void testForm_WithParameters_NoRoomAdded() {

        Model model = Mockito.mock(Model.class);

        String viewName = renovationFormController.submitRecord("Renovation", "Example Description", null, model);

        assertEquals("redirect:/myRenovations", viewName);
        Mockito.verify(model).addAttribute("displayName", "Renovation");
        Mockito.verify(model).addAttribute("displayRenovationDescription", "Example Description");
        Mockito.verify(model).addAttribute("displayRooms", null);
    }


    @Test
    void testForm_WithParameters_ErrorMessage_DescriptionTrimmed() {

        Model model = Mockito.mock(Model.class);

        String viewName = renovationFormController.submitRecord("Renovation", " ", null, model);

        assertEquals("redirect:/myRenovations", viewName);

    }

    @Test
    void testSubmitForm() {

        Model model = Mockito.mock(Model.class);
        String viewName = renovationFormController.submitRecord("John", "Example Description", null, model);

        assertEquals("redirect:/myRenovations", viewName);
    }


    @Test
    void testSubmitForm_ValidForm_FormSubmitted() {
        Model model = Mockito.mock(Model.class);
        String viewName = renovationFormController.submitRecord("UniqueName", "Valid Description", Arrays.asList("Living Room", "Bedroom"), model);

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
        when(renovationRecordServiceSpy.checkRecordNameUniquenessWithinUser(eq(accountId), any(RenovationRecord.class))).thenReturn(true);

        // Mock the model to check attributes
        Model model = Mockito.mock(Model.class);
        when(model.getAttribute("originalName")).thenReturn("DifferentName");

        // Call the controller method
        String result = renovationFormController.submitRecord(name, renovationDescription, roomList, model);

        // Assert that the result is "createRenovationRecordPage", meaning we failed validity check
        assertEquals("createRenovationRecordPage", result);

        // Verify that the error message was set in the model
        Mockito.verify(model).addAttribute("errorMessage", "Renovation names must be unique");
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

        String viewName = renovationFormController.submitRecord("ValidName", "Valid Description", Arrays.asList("Living Room", "Invalid@Room"), model);

        assertEquals("createRenovationRecordPage", viewName);
        Mockito.verify(model).addAttribute("errorMessage", "Room names must only include letters, numbers, spaces, dots, hyphens or apostrophes");
        Mockito.verify(model).addAttribute("displayName", "ValidName");
        Mockito.verify(model).addAttribute("displayRenovationDescription", "Valid Description");
        Mockito.verify(model).addAttribute("displayRooms", roomEntities);
    }

    @Test
    void testSubmitForm_DescriptionExceedsCharacterLimit() {
        Model model = Mockito.mock(Model.class);
        String longDescription = "a".repeat(513);
        String viewName = renovationFormController.submitRecord("ValidName", longDescription, Arrays.asList("Living Room", "Bedroom"), model);

        assertEquals("createRenovationRecordPage", viewName);
        Mockito.verify(model).addAttribute("errorMessage", "Renovation record description must be 512 characters or less");
        Mockito.verify(model).addAttribute("displayName", "ValidName");
        Mockito.verify(model).addAttribute("displayRenovationDescription", longDescription);
    }

    @Test
    void testSubmitForm_EmptyName() {
        Model model = Mockito.mock(Model.class);
        String viewName = renovationFormController.submitRecord("", "Example Description", Arrays.asList("Living Room", "Bedroom"), model);

        assertEquals("createRenovationRecordPage", viewName);
        Mockito.verify(model).addAttribute("errorMessage", "Renovation record name cannot be empty");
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
}
