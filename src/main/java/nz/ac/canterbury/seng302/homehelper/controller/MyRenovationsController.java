package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.repository.FormRepository;
import nz.ac.canterbury.seng302.homehelper.service.FormService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class MyRenovationsController {
    private final FormService formService;

    public MyRenovationsController(FormService formService) {
        this.formService = formService;
    }

    @PostMapping("/myRenovations")
    public String deleteRenovation(Long id){
        formService.deleteFormResultByID(id);
        return "redirect:/myRenovations";
    }

}
