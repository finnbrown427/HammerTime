package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.repository.FormRepository;
import nz.ac.canterbury.seng302.homehelper.service.FormService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class MyRenovationsController {
    private final FormService formService;

    public MyRenovationsController(FormService formService) {
        this.formService = formService;
    }

    @GetMapping("/myRenovationsPage")
    public String showMyRenovationsPage(Model model) {
        return "myRenovationsPage";
    }

    @GetMapping("/{id}/delete")
    public String deleteForm(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        formService.deleteFormResultByID(id);
        redirectAttributes.addFlashAttribute("message", "Form deleted successfully.");
        return "redirect:/form/responses";
    }




}
