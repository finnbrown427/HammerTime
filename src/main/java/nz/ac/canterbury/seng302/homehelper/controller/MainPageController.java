package nz.ac.canterbury.seng302.homehelper.controller;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * This is a basic spring boot controller, note the @link{Controller} annotation which defines this.
 * This controller defines endpoints as functions with specific HTTP mappings
 */
@Controller
public class MainPageController {

    Logger logger = LoggerFactory.getLogger(MainPageController.class);

    /**
     * Gets the thymeleaf page representing the /main page
     * @return thymeleaf mainPage template
     */
    @GetMapping("/main")
    public String getMainPage (Model model) {
        logger.info("GET /main");
        return "mainPage";
    }
}
