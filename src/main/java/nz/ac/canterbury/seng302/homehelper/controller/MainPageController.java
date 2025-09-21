package nz.ac.canterbury.seng302.homehelper.controller;

import jakarta.servlet.http.HttpServletRequest;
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
public class MainPageController {

    Logger logger = LoggerFactory.getLogger(MainPageController.class);
    AuthenticationService authenticationService = new AuthenticationService();

    /**
     * Gets the thymeleaf page representing the /main page
     * @param request HTTP request to get session attributes
     * @return thymeleaf mainPage template
     */
    @GetMapping("/main")
    public String getMainPage (HttpServletRequest request) {
        logger.info("GET /main");

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authenticationService.checkUserAuthAndRole(authentication, "ROLE_UNCONFIRMED") || !authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED") ) {
            return "redirect:/login";
        }

        Object bannerMessage = request.getSession().getAttribute("mainBannerMessage");
        if (bannerMessage != null) {
            request.getSession().removeAttribute("mainBannerMessage");
            request.setAttribute("message", bannerMessage.toString());
        }

        return "redirect:/discoverLivestream";
    }
}
