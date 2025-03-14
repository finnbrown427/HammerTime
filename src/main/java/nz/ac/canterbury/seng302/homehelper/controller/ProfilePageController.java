package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;

/**
 * This is a basic spring boot controller, note the @link{Controller} annotation which defines this.
 * This controller defines endpoints as functions with specific HTTP mappings
 */
@Controller
public class ProfilePageController {
    Logger logger = LoggerFactory.getLogger(ProfilePageController.class);
    private final AccountService accountService;

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;
    private static final List<String> ALLOWED_TYPES = Arrays.asList("image/jpg", "image/png", "image/svg");


    @Autowired
    public ProfilePageController(AccountService accountService) {
        this.accountService = accountService;
    }

    /**
     * Navigates to profile page
     * @return profile page
     */
    @GetMapping("/profile")
    public String profilePage(Model model) {
        logger.info("GET /profilePage");

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.isAuthenticated()) {

            String username = authentication.getName();
            Account account = accountService.getAccount(username);
            model.addAttribute("fNameText", account.getFName());
            model.addAttribute("lNameText", account.getLName());
            model.addAttribute("emailText", account.getEmail());
            model.addAttribute("createdTimestampText", account.getCreatedTimestamp());

        }

        return "profilePage";
    }

    @PostMapping("/image")
    public String uploadProfilePicture(@RequestParam("image") MultipartFile file, Model model) {

        boolean errored = false; // true if the selected image is not valid, meaning it is either over 10MB or not of type png, jpg, or svg.
        if (file.isEmpty()) {
            return "No file uploaded";
        } else if (!ALLOWED_TYPES.contains(file.getContentType())) {
            errored = true;
            model.addAttribute("fileTypeError", "Image must be of type png, jpg or svg");
        } else if (file.getSize() / (1024 * 1024) > 10) {
            errored = true;
            model.addAttribute("fileSizeError", "Image must be less than 10MB");
        }
        // Handle file storage (save to database, filesystem, or cloud storage)
        if (errored) {
            return "profilePage"; // don't upload to database
        } else {
            model.addAttribute("successMessage", "Success!");
        }
        return "profilePage";
    }
}

