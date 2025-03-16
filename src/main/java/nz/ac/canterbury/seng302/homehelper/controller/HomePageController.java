package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.service.AuthenticationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * This is a basic spring boot controller, note the @link{Controller} annotation which defines this.
 * This controller defines endpoints as functions with specific HTTP mappings
 */
@Controller
public class HomePageController {
    Logger logger = LoggerFactory.getLogger(HomePageController.class);
    AuthenticationService authenticationService = new AuthenticationService();

    /**
     * Redirects GET default url '/' to '/home'
     * @return redirect to /home
     */
    @GetMapping("/")
    public String home() {
        logger.info("GET /");

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authenticationService.checkUserAuthAndRole(authentication, "ROLE_AUTHENTICATED") ) {
            return "redirect:/main";
        } else if (authenticationService.checkUserAuthAndRole(authentication, "ROLE_UNAUTHENTICATED") ) {
            return "redirect:/confirmation";
        }

        return "redirect:/home";
    }


    /**
     * Gets the thymeleaf page representing the /home page
     * @return thymeleaf homePage template
     */
    @GetMapping("/home")
    public String getHomeTemplate() {
        logger.info("GET /home");

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authenticationService.checkUserAuthAndRole(authentication, "ROLE_AUTHENTICATED") ) {
            return "redirect:/main";
        } else if (authenticationService.checkUserAuthAndRole(authentication, "ROLE_UNAUTHENTICATED") ) {
            return "redirect:/confirmation";
        }

        return "homePage";
    }
}
