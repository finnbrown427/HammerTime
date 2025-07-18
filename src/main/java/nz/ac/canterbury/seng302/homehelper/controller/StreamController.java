package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.service.AuthenticationService;
import nz.ac.canterbury.seng302.homehelper.service.StreamService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class StreamController {
    private final AuthenticationService authenticationService = new AuthenticationService();
    Logger logger = LoggerFactory.getLogger(HomePageController.class);
    private final StreamService streamService;

    @Autowired
    public StreamController(StreamService streamService) {
        this.streamService = streamService;
    }

    /**
     * Redirects GET default url '/' to '/home'
     * @return redirect to /home
     */
    @GetMapping("/startLivestream")
    public String getStartStreamForm() {
        logger.info("GET /startLivestream");

        //todo check if user is authenticated and has the correct role
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        if (authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED") ) {
//            return "startLivestreamPage";
//        }

        return "startLivestreamPage";
    }

    @PostMapping("/startLiveStream")
    public String submitStartStream() {

        return "redirect:/stream/check";
    }

    @GetMapping("/stream/check")
    public String getAVCheck() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")) {
            return "redirect:/login";
        }
        return "av-check";
    }

    @PostMapping("/stream/check")
    public String avCheck() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")) {
            return "redirect:/login";
        }
        return "av-check";
    }

    @GetMapping("/stream")
    public String stream() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")) {
            return "redirect:/login";
        }
        return "stream";
    }

    @GetMapping("/stream/watch/{streamId}")
    public String watch(@PathVariable String streamId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")) {
            return "redirect:/login";
        }
        return "viewer";
    }
}