package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class MyRenovationsController {
    private final RenovationRecordService renovationRecordService;

    public MyRenovationsController(RenovationRecordService renovationRecordService) {
        this.renovationRecordService = renovationRecordService;
    }

    @GetMapping("/myRenovationsPage")
    public String showMyRenovationsPage(Model model) {
        return "myRenovationsPage";
    }

    @GetMapping("/{id}/delete")
    public String deleteForm(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        renovationRecordService.deleteFormResultByID(id);
        redirectAttributes.addFlashAttribute("message", "Form deleted successfully.");
        return "redirect:/form/responses";
    }




}
