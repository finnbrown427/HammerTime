package nz.ac.canterbury.seng302.homehelper.unit.controller;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.controller.CreateRenovationController;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.ui.Model;
import java.util.Arrays;

public class CreateRenovationControllerTest {
    @Test
    void testForm_DefaultValues() {
        RenovationRecordService renovationRecordServiceSpy = Mockito.mock(RenovationRecordService.class);
        CreateRenovationController demoFormController = new CreateRenovationController(renovationRecordServiceSpy);

        Model model = Mockito.mock(Model.class);

        String viewName = demoFormController.form("", "", null, "[]", model);

        Assertions.assertEquals("CreateRenovationForm", viewName);
        Mockito.verify(model).addAttribute("displayName", "");
        Mockito.verify(model).addAttribute("displayRenovationDescription", "");
        Mockito.verify(model).addAttribute("errorMessage", null);
        Mockito.verify(model).addAttribute("displayRooms", "[]");

    }

    @Test
    void testForm_WithParameters_RoomAdded() {
        RenovationRecordService renovationRecordServiceSpy = Mockito.mock(RenovationRecordService.class);
        CreateRenovationController demoFormController = new CreateRenovationController(renovationRecordServiceSpy);

        Model model = Mockito.mock(Model.class);

        String viewName = demoFormController.form("Renovation", "Example Description", null, "[Living Room, Bedroom]", model);

        Assertions.assertEquals("CreateRenovationForm", viewName);
        Mockito.verify(model).addAttribute("displayName", "Renovation");
        Mockito.verify(model).addAttribute("displayRenovationDescription", "Example Description");
        Mockito.verify(model).addAttribute("errorMessage", null);
        Mockito.verify(model).addAttribute("displayRooms", "[Living Room, Bedroom]");
    }

    @Test
    void testForm_WithParameters_NoRoomAdded() {
        RenovationRecordService renovationRecordServiceSpy = Mockito.mock(RenovationRecordService.class);
        CreateRenovationController demoFormController = new CreateRenovationController(renovationRecordServiceSpy);

        Model model = Mockito.mock(Model.class);

        String viewName = demoFormController.form("Renovation", "Example Description", null, "[]", model);

        Assertions.assertEquals("CreateRenovationForm", viewName);
        Mockito.verify(model).addAttribute("displayName", "Renovation");
        Mockito.verify(model).addAttribute("displayRenovationDescription", "Example Description");
        Mockito.verify(model).addAttribute("errorMessage", null);
        Mockito.verify(model).addAttribute("displayRooms", "[]");
    }


    @Test
    void testForm_WithParameters_ErrorMessage_DescriptionTrimmed() {
        RenovationRecordService renovationRecordServiceSpy = Mockito.mock(RenovationRecordService.class);
        CreateRenovationController demoFormController = new CreateRenovationController(renovationRecordServiceSpy);

        Model model = Mockito.mock(Model.class);

        String viewName = demoFormController.form("Renovation", " ", null, "[Living Room, Bedroom]", model);

        Assertions.assertEquals("CreateRenovationForm", viewName);
        Mockito.verify(model).addAttribute("displayName", "Renovation");
        Mockito.verify(model).addAttribute("displayRenovationDescription", "");
        Mockito.verify(model).addAttribute("errorMessage", null);
        Mockito.verify(model).addAttribute("displayRooms", "[Living Room, Bedroom]");


    }

    @Test
    void testSubmitForm() {
        RenovationRecordService renovationRecordServiceSpy = Mockito.mock(RenovationRecordService.class);
        CreateRenovationController demoFormController = new CreateRenovationController(renovationRecordServiceSpy);

        Model model = Mockito.mock(Model.class);
        String viewName = demoFormController.submitForm("John", "Example Description", null, model);

        Assertions.assertEquals("CreateRenovationForm", viewName);
        Mockito.verify(model).addAttribute("displayName", "John");
        Mockito.verify(model).addAttribute("displayRenovationDescription", "Example Description");
    }

    @Test
    void testSubmitForm_UniqueName_ValidDescription() {
        RenovationRecordService renovationRecordServiceSpy = Mockito.mock(RenovationRecordService.class);
        Mockito.when(renovationRecordServiceSpy.checkNameUniqueness("UniqueName")).thenReturn(true);
        CreateRenovationController demoFormController = new CreateRenovationController(renovationRecordServiceSpy);

        Model model = Mockito.mock(Model.class);
        String viewName = demoFormController.submitForm("UniqueName", "Valid Description", Arrays.asList("Living Room", "Bedroom"), model);

        Assertions.assertEquals("redirect:/form/responses", viewName);
        Mockito.verify(renovationRecordServiceSpy).addFormResult(Mockito.any(RenovationRecord.class));
        Mockito.verify(model).addAttribute("displayName", "UniqueName");
        Mockito.verify(model).addAttribute("displayRenovationDescription", "Valid Description");
    }

    @Test
    void testSubmitForm_NonUniqueName() {
        RenovationRecordService renovationRecordServiceSpy = Mockito.mock(RenovationRecordService.class);
        Mockito.when(renovationRecordServiceSpy.checkNameUniqueness("NonUniqueName")).thenReturn(false);
        CreateRenovationController demoFormController = new CreateRenovationController(renovationRecordServiceSpy);

        Model model = Mockito.mock(Model.class);
        String viewName = demoFormController.submitForm("NonUniqueName", "Valid Description", Arrays.asList("Living Room", "Bedroom"), model);

        Assertions.assertEquals("CreateRenovationForm", viewName);
        Mockito.verify(model).addAttribute("errorMessage", "Renovation names must be unique");
        Mockito.verify(model).addAttribute("displayName", "NonUniqueName");
        Mockito.verify(model).addAttribute("displayRenovationDescription", "Valid Description");
    }

    @Test
    void testSubmitForm_InvalidRoomName() {
        RenovationRecordService renovationRecordServiceSpy = Mockito.mock(RenovationRecordService.class);
        Mockito.when(renovationRecordServiceSpy.checkNameUniqueness("ValidName")).thenReturn(true);
        CreateRenovationController demoFormController = new CreateRenovationController(renovationRecordServiceSpy);

        Model model = Mockito.mock(Model.class);
        String viewName = demoFormController.submitForm("ValidName", "Valid Description", Arrays.asList("Living Room", "Invalid@Room"), model);

        Assertions.assertEquals("CreateRenovationForm", viewName);
        Mockito.verify(model).addAttribute("errorMessage", "Room names must only include letters, numbers, spaces, dots, hyphens or apostrophes");
        Mockito.verify(model).addAttribute("displayName", "ValidName");
        Mockito.verify(model).addAttribute("displayRenovationDescription", "Valid Description");
    }

    @Test
    void testSubmitForm_DescriptionExceedsCharacterLimit() {
        RenovationRecordService renovationRecordServiceSpy = Mockito.mock(RenovationRecordService.class);
        Mockito.when(renovationRecordServiceSpy.checkNameUniqueness("ValidName")).thenReturn(true);
        CreateRenovationController demoFormController = new CreateRenovationController(renovationRecordServiceSpy);

        Model model = Mockito.mock(Model.class);
        String longDescription = "a".repeat(513);
        String viewName = demoFormController.submitForm("ValidName", longDescription, Arrays.asList("Living Room", "Bedroom"), model);

        Assertions.assertEquals("CreateRenovationForm", viewName);
        Mockito.verify(model).addAttribute("errorMessage", "Renovation record description must be 512 characters or less");
        Mockito.verify(model).addAttribute("displayName", "ValidName");
        Mockito.verify(model).addAttribute("displayRenovationDescription", longDescription);
    }

    @Test
    void testSubmitForm_EmptyName() {
        RenovationRecordService renovationRecordServiceSpy = Mockito.mock(RenovationRecordService.class);
        CreateRenovationController demoFormController = new CreateRenovationController(renovationRecordServiceSpy);

        Model model = Mockito.mock(Model.class);
        String viewName = demoFormController.submitForm("", "Example Description", Arrays.asList("Living Room", "Bedroom"), model);

        Assertions.assertEquals("CreateRenovationForm", viewName);
        Mockito.verify(model).addAttribute("errorMessage", "Renovation record name cannot be empty");
        Mockito.verify(model).addAttribute("displayName", "");
        Mockito.verify(model).addAttribute("displayRenovationDescription", "Example Description");
    }

}
