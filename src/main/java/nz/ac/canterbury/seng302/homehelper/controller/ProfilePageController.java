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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * This is a basic spring boot controller, note the @link{Controller} annotation which defines this.
 * This controller defines endpoints as functions with specific HTTP mappings
 */
@Controller
public class ProfilePageController {
    Logger logger = LoggerFactory.getLogger(ProfilePageController.class);
    private final AccountService accountService;
    public String uploadDirectory = System.getProperty("user.dir") + "src/main/resources/images";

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

    /**
     * Saves the users' profile picture choice
     */
    @PostMapping("/saveData")
    public Account addPhoto(@RequestBody Account account, @RequestParam("image") MultipartFile file) throws IOException {
        String originalFilename = file.getOriginalFilename();
        Path fileNameAndPath = Paths.get(uploadDirectory, originalFilename);
        Files.write(fileNameAndPath, file.getBytes());
        account.setProfilePicture(originalFilename);
        accountService.addAccount(account);
        return account;
    }
}
