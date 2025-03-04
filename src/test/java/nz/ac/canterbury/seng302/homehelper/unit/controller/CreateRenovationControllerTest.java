package nz.ac.canterbury.seng302.homehelper.unit.controller;
import nz.ac.canterbury.seng302.homehelper.entity.FormResult;
import nz.ac.canterbury.seng302.homehelper.controller.CreateRenovationController;
import nz.ac.canterbury.seng302.homehelper.service.FormService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.ui.Model;
import java.util.Arrays;

public class CreateRenovationControllerTest {
    @Test
    void testForm_DefaultValues() {
        FormService formServiceSpy = Mockito.mock(FormService.class);
        CreateRenovationController demoFormController = new CreateRenovationController(formServiceSpy);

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
        FormService formServiceSpy = Mockito.mock(FormService.class);
        CreateRenovationController demoFormController = new CreateRenovationController(formServiceSpy);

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
        FormService formServiceSpy = Mockito.mock(FormService.class);
        CreateRenovationController demoFormController = new CreateRenovationController(formServiceSpy);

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
        FormService formServiceSpy = Mockito.mock(FormService.class);
        CreateRenovationController demoFormController = new CreateRenovationController(formServiceSpy);

        Model model = Mockito.mock(Model.class);

        String viewName = demoFormController.form("Renovation", "", "Description can not be empty.", "[Living Room, Bedroom]", model);

        Assertions.assertEquals("CreateRenovationForm", viewName);
        Mockito.verify(model).addAttribute("displayName", "Renovation");
        Mockito.verify(model).addAttribute("displayRenovationDescription", "");
        Mockito.verify(model).addAttribute("errorMessage", "Description can not be empty.");
        Mockito.verify(model).addAttribute("displayRooms", "[Living Room, Bedroom]");


    }
    @Test
    void testForm_WithParameters_ErrorMessage_NameTrimmed() {
        FormService formServiceSpy = Mockito.mock(FormService.class);
        CreateRenovationController demoFormController = new CreateRenovationController(formServiceSpy);

        Model model = Mockito.mock(Model.class);

        String viewName = demoFormController.form("", "Example Description", "Name can not be empty.", "[Living Room, Bedroom]", model);

        Assertions.assertEquals("CreateRenovationForm", viewName);
        Mockito.verify(model).addAttribute("displayName", "");
        Mockito.verify(model).addAttribute("displayRenovationDescription", "Example Description");
        Mockito.verify(model).addAttribute("errorMessage", "Name can not be empty.");
        Mockito.verify(model).addAttribute("displayRooms", "[Living Room, Bedroom]");
    }

    @Test
    void testSubmitForm() {
        FormService formServiceSpy = Mockito.mock(FormService.class);
        CreateRenovationController demoFormController = new CreateRenovationController(formServiceSpy);

        Model model = Mockito.mock(Model.class);
        String viewName = demoFormController.submitForm("John", "Example Description", null,model);

        Assertions.assertEquals("CreateRenovationForm", viewName);
        Mockito.verify(model).addAttribute("displayName", "John");
        Mockito.verify(model).addAttribute("displayRenovationDescription", "Example Description");
    }
    @Test
    void testSubmitForm_UniqueName_ValidDescription() {
        FormService formServiceSpy = Mockito.mock(FormService.class);
        Mockito.when(formServiceSpy.checkNameUniqueness("UniqueName")).thenReturn(true);
        CreateRenovationController demoFormController = new CreateRenovationController(formServiceSpy);

        Model model = Mockito.mock(Model.class);
        String viewName = demoFormController.submitForm("UniqueName", "Valid Description", Arrays.asList("Living Room", "Bedroom"), model);

        Assertions.assertEquals("redirect:/form/responses", viewName);
        Mockito.verify(formServiceSpy).addFormResult(Mockito.any(FormResult.class));
        Mockito.verify(model).addAttribute("displayName", "UniqueName");
        Mockito.verify(model).addAttribute("displayRenovationDescription", "Valid Description");
    }

    @Test
    void testSubmitForm_NonUniqueName() {
        FormService formServiceSpy = Mockito.mock(FormService.class);
        Mockito.when(formServiceSpy.checkNameUniqueness("NonUniqueName")).thenReturn(false);
        CreateRenovationController demoFormController = new CreateRenovationController(formServiceSpy);

        Model model = Mockito.mock(Model.class);
        String viewName = demoFormController.submitForm("NonUniqueName", "Valid Description", Arrays.asList("Living Room", "Bedroom"), model);

        Assertions.assertEquals("CreateRenovationForm", viewName);
        Mockito.verify(model).addAttribute("errorMessage", "Renovation names must be unique");
        Mockito.verify(model).addAttribute("displayName", "NonUniqueName");
        Mockito.verify(model).addAttribute("displayRenovationDescription", "Valid Description");
    }

    @Test
    void testSubmitForm_InvalidRoomName() {
        FormService formServiceSpy = Mockito.mock(FormService.class);
        Mockito.when(formServiceSpy.checkNameUniqueness("ValidName")).thenReturn(true);
        CreateRenovationController demoFormController = new CreateRenovationController(formServiceSpy);

        Model model = Mockito.mock(Model.class);
        String viewName = demoFormController.submitForm("ValidName", "Valid Description", Arrays.asList("Living Room", "Invalid@Room"), model);

        Assertions.assertEquals("CreateRenovationForm", viewName);
        Mockito.verify(model).addAttribute("errorMessage", "Room names must only include letters, numbers, spaces, dots, hyphens or apostrophes");
        Mockito.verify(model).addAttribute("displayName", "ValidName");
        Mockito.verify(model).addAttribute("displayRenovationDescription", "Valid Description");
    }

    @Test
    void testSubmitForm_DescriptionExceedsCharacterLimit() {
        FormService formServiceSpy = Mockito.mock(FormService.class);
        Mockito.when(formServiceSpy.checkNameUniqueness("ValidName")).thenReturn(true);
        CreateRenovationController demoFormController = new CreateRenovationController(formServiceSpy);

        Model model = Mockito.mock(Model.class);
        String longDescription = "a".repeat(513);
        String viewName = demoFormController.submitForm("ValidName", longDescription, Arrays.asList("Living Room", "Bedroom"), model);

        Assertions.assertEquals("CreateRenovationForm", viewName);
        Mockito.verify(model).addAttribute("errorMessage", "Renovation record description must be 512 characters or less");
        Mockito.verify(model).addAttribute("displayName", "ValidName");
        Mockito.verify(model).addAttribute("displayRenovationDescription", longDescription);
    }
}
