package nz.ac.canterbury.seng302.homehelper.unit.controller;

import nz.ac.canterbury.seng302.homehelper.controller.CreateRenovationController;
import nz.ac.canterbury.seng302.homehelper.entity.FormResult;
import nz.ac.canterbury.seng302.homehelper.service.FormService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.ui.Model;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;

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
}
