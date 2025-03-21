//package nz.ac.canterbury.seng302.homehelper.unit.controller;
//import nz.ac.canterbury.seng302.homehelper.controller.RenovationFormController;
//import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
//import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
//import org.junit.jupiter.api.Test;
//import org.mockito.Mockito;
//import org.springframework.http.ResponseEntity;
//import org.springframework.ui.Model;
//import java.util.Arrays;
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//
//public class RenovationFormControllerTest {
//    @Test
//    void testForm_DefaultValues() {
//        RenovationRecordService renovationRecordServiceSpy = Mockito.mock(RenovationRecordService.class);
//        RenovationFormController demoFormController = new RenovationFormController(renovationRecordServiceSpy);
//
//        Model model = Mockito.mock(Model.class);
//
//        String viewName = demoFormController.submitRecord("Reno1", " ", null, model);
//
//        assertEquals("createRenovationRecordPage", viewName);
//        Mockito.verify(model).addAttribute("displayName", "Reno1");
//        Mockito.verify(model).addAttribute("displayRenovationDescription", "");
//        Mockito.verify(model).addAttribute("displayRooms", null);
//    }
//
//    @Test
//    void testForm_WithParameters_RoomAdded() {
//        RenovationRecordService renovationRecordServiceSpy = Mockito.mock(RenovationRecordService.class);
//        RenovationFormController demoFormController = new RenovationFormController(renovationRecordServiceSpy);
//
//        Model model = Mockito.mock(Model.class);
//
//        String viewName = demoFormController.submitRecord("Renovation", "Example Description", List.of("Living Room, Bedroom"), model);
//
//        assertEquals("createRenovationRecordPage", viewName);
//        Mockito.verify(model).addAttribute("displayName", "Renovation");
//        Mockito.verify(model).addAttribute("displayRenovationDescription", "Example Description");
//        Mockito.verify(model).addAttribute("displayRooms", List.of("Living Room, Bedroom"));
//    }
//
//    @Test
//    void testForm_WithParameters_NoRoomAdded() {
//        RenovationRecordService renovationRecordServiceSpy = Mockito.mock(RenovationRecordService.class);
//        RenovationFormController demoFormController = new RenovationFormController(renovationRecordServiceSpy);
//
//        Model model = Mockito.mock(Model.class);
//
//        String viewName = demoFormController.submitRecord("Renovation", "Example Description", null, model);
//
//        assertEquals("createRenovationRecordPage", viewName);
//        Mockito.verify(model).addAttribute("displayName", "Renovation");
//        Mockito.verify(model).addAttribute("displayRenovationDescription", "Example Description");
//        Mockito.verify(model).addAttribute("displayRooms", null);
//    }
//
//
//    @Test
//    void testForm_WithParameters_ErrorMessage_DescriptionTrimmed() {
//        RenovationRecordService renovationRecordServiceSpy = Mockito.mock(RenovationRecordService.class);
//        RenovationFormController demoFormController = new RenovationFormController(renovationRecordServiceSpy);
//
//        Model model = Mockito.mock(Model.class);
//
//        String viewName = demoFormController.submitRecord("Renovation", " ", null, model);
//
//        assertEquals("createRenovationRecordPage", viewName);
//        Mockito.verify(model).addAttribute("displayName", "Renovation");
//        Mockito.verify(model).addAttribute("displayRenovationDescription", "");
//        Mockito.verify(model).addAttribute("displayRooms", null);
//    }
//
//    @Test
//    void testSubmitForm() {
//        RenovationRecordService renovationRecordServiceSpy = Mockito.mock(RenovationRecordService.class);
//        RenovationFormController demoFormController = new RenovationFormController(renovationRecordServiceSpy);
//
//        Model model = Mockito.mock(Model.class);
//        String viewName = demoFormController.submitRecord("John", "Example Description", null, model);
//
//        assertEquals("createRenovationRecordPage", viewName);
//        Mockito.verify(model).addAttribute("displayName", "John");
//        Mockito.verify(model).addAttribute("displayRenovationDescription", "Example Description");
//    }
//
//    @Test
//    void testSubmitForm_UniqueName_ValidDescription() {
//        RenovationRecordService renovationRecordServiceSpy = Mockito.mock(RenovationRecordService.class);
//        Mockito.when(renovationRecordServiceSpy.checkNameUniqueness("UniqueName")).thenReturn(true);
//        RenovationFormController demoFormController = new RenovationFormController(renovationRecordServiceSpy);
//
//        Model model = Mockito.mock(Model.class);
//        String viewName = demoFormController.submitRecord("UniqueName", "Valid Description", Arrays.asList("Living Room", "Bedroom"), model);
//
//        assertEquals("redirect:/myRenovations", viewName);
//        Mockito.verify(renovationRecordServiceSpy).addFormResult(Mockito.any(RenovationRecord.class));
//        Mockito.verify(model).addAttribute("displayName", "UniqueName");
//        Mockito.verify(model).addAttribute("displayRenovationDescription", "Valid Description");
//    }
//
//    @Test
//    void testSubmitForm_NonUniqueName() {
//        RenovationRecordService renovationRecordServiceSpy = Mockito.mock(RenovationRecordService.class);
//        Mockito.when(renovationRecordServiceSpy.checkNameUniqueness("NonUniqueName")).thenReturn(false);
//        RenovationFormController demoFormController = new RenovationFormController(renovationRecordServiceSpy);
//
//        Model model = Mockito.mock(Model.class);
//        String viewName = demoFormController.submitRecord("NonUniqueName", "Valid Description", Arrays.asList("Living Room", "Bedroom"), model);
//
//        assertEquals("createRenovationRecordPage", viewName);
//        Mockito.verify(model).addAttribute("errorMessage", "Renovation names must be unique");
//        Mockito.verify(model).addAttribute("displayName", "NonUniqueName");
//        Mockito.verify(model).addAttribute("displayRenovationDescription", "Valid Description");
//    }
//
//    @Test
//    void testSubmitForm_InvalidRoomName() {
//        RenovationRecordService renovationRecordServiceSpy = Mockito.mock(RenovationRecordService.class);
//        Mockito.when(renovationRecordServiceSpy.checkNameUniqueness("ValidName")).thenReturn(true);
//        RenovationFormController demoFormController = new RenovationFormController(renovationRecordServiceSpy);
//
//        Model model = Mockito.mock(Model.class);
//        String viewName = demoFormController.submitRecord("ValidName", "Valid Description", Arrays.asList("Living Room", "Invalid@Room"), model);
//
//        assertEquals("createRenovationRecordPage", viewName);
//        Mockito.verify(model).addAttribute("errorMessage", "Room names must only include letters, numbers, spaces, dots, hyphens or apostrophes");
//        Mockito.verify(model).addAttribute("displayName", "ValidName");
//        Mockito.verify(model).addAttribute("displayRenovationDescription", "Valid Description");
//    }
//
//    @Test
//    void testSubmitForm_DescriptionExceedsCharacterLimit() {
//        RenovationRecordService renovationRecordServiceSpy = Mockito.mock(RenovationRecordService.class);
//        Mockito.when(renovationRecordServiceSpy.checkNameUniqueness("ValidName")).thenReturn(true);
//        RenovationFormController demoFormController = new RenovationFormController(renovationRecordServiceSpy);
//
//        Model model = Mockito.mock(Model.class);
//        String longDescription = "a".repeat(513);
//        String viewName = demoFormController.submitRecord("ValidName", longDescription, Arrays.asList("Living Room", "Bedroom"), model);
//
//        assertEquals("createRenovationRecordPage", viewName);
//        Mockito.verify(model).addAttribute("errorMessage", "Renovation record description must be 512 characters or less");
//        Mockito.verify(model).addAttribute("displayName", "ValidName");
//        Mockito.verify(model).addAttribute("displayRenovationDescription", longDescription);
//    }
//
//    @Test
//    void testSubmitForm_EmptyName() {
//        RenovationRecordService renovationRecordServiceSpy = Mockito.mock(RenovationRecordService.class);
//        RenovationFormController demoFormController = new RenovationFormController(renovationRecordServiceSpy);
//
//        Model model = Mockito.mock(Model.class);
//        String viewName = demoFormController.submitRecord("", "Example Description", Arrays.asList("Living Room", "Bedroom"), model);
//
//        assertEquals("createRenovationRecordPage", viewName);
//        Mockito.verify(model).addAttribute("errorMessage", "Renovation record name cannot be empty");
//        Mockito.verify(model).addAttribute("displayName", "");
//        Mockito.verify(model).addAttribute("displayRenovationDescription", "Example Description");
//    }
//
//    @Test
//    void testInvalidRoomName() {
//        RenovationRecordService renovationRecordServiceSpy = Mockito.mock(RenovationRecordService.class);
//        RenovationFormController demoFormController = new RenovationFormController(renovationRecordServiceSpy);
//        ResponseEntity<String> response = demoFormController.roomError("Invalid@Room!");
//        assertEquals(400, response.getStatusCode().value());
//        assertEquals("Renovation record room names must only include letters, numbers, spaces, dots, hyphens, or apostrophes.", response.getBody());
//    }
//
//    @Test
//    void testValidRoomName() {
//        RenovationRecordService renovationRecordServiceSpy = Mockito.mock(RenovationRecordService.class);
//        RenovationFormController demoFormController = new RenovationFormController(renovationRecordServiceSpy);
//        ResponseEntity<String> response = demoFormController.roomError("Bedroom");
//        assertEquals(200, response.getStatusCode().value());
//        assertEquals("Room added successfully!", response.getBody());
//    }
//
//    @Test
//    void testValidRoomNameWithSpace() {
//        RenovationRecordService renovationRecordServiceSpy = Mockito.mock(RenovationRecordService.class);
//        RenovationFormController demoFormController = new RenovationFormController(renovationRecordServiceSpy);
//        ResponseEntity<String> response = demoFormController.roomError("Living Room");
//        assertEquals(200, response.getStatusCode().value());
//        assertEquals("Room added successfully!", response.getBody());
//    }
//
//    @Test
//    void testValidRoomNameWithCharacters() {
//        RenovationRecordService renovationRecordServiceSpy = Mockito.mock(RenovationRecordService.class);
//        RenovationFormController demoFormController = new RenovationFormController(renovationRecordServiceSpy);
//        ResponseEntity<String> response = demoFormController.roomError("卧室");
//        assertEquals(200, response.getStatusCode().value());
//        assertEquals("Room added successfully!", response.getBody());
//    }
//}
