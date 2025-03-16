package nz.ac.canterbury.seng302.homehelper.controller;


import nz.ac.canterbury.seng302.homehelper.service.AuthenticationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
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
    AuthenticationService authenticationService = new AuthenticationService();

    /**
     * Gets the thymeleaf page representing the /main page
     * @return thymeleaf mainPage template
     */
    @GetMapping("/main")
    public String getMainPage (Model model) {
        logger.info("GET /main");

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_AUTHENTICATED") ) {
            if (authenticationService.checkUserAuthAndRole(authentication, "ROLE_UNAUTHENTICATED") ) {
                return "redirect:/confirmationPage";
            }
            return "redirect:/home";
        }

        return "mainPage";
    }
}
