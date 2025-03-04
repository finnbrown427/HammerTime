package nz.ac.canterbury.seng302.homehelper.unit.controller;

import nz.ac.canterbury.seng302.homehelper.controller.CreateRenovationController;
import nz.ac.canterbury.seng302.homehelper.service.FormService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.ui.Model;

public class CreateRenovationControllerTest {
    @Test
    void testForm_DefaultValues() {
        FormService formServiceSpy = Mockito.mock(FormService.class);
        CreateRenovationController demoFormController = new CreateRenovationController(formServiceSpy);

        Model model = Mockito.mock(Model.class);

        String viewName = demoFormController.form("", "", null, "[]", model);

        Assertions.assertEquals("demoFormTemplate", viewName);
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

        Assertions.assertEquals("demoFormTemplate", viewName);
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

        Assertions.assertEquals("demoFormTemplate", viewName);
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

        String viewName = demoFormController.form("Renovation", " ", "Description can not be empty.", "[Living Room, Bedroom]", model);

        Assertions.assertEquals("demoFormTemplate", viewName);
        Mockito.verify(model).addAttribute("displayName", "Renovation");
        Mockito.verify(model).addAttribute("displayRenovationDescription", "Example Description");
        Mockito.verify(model).addAttribute("errorMessage", "Description can not be empty.");
        Mockito.verify(model).addAttribute("displayRooms", "[Living Room, Bedroom]");

    }
}
