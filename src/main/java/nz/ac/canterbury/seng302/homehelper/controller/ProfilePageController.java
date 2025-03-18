//package nz.ac.canterbury.seng302.homehelper.controller;
//
//import nz.ac.canterbury.seng302.homehelper.entity.Account;
//import nz.ac.canterbury.seng302.homehelper.service.AccountService;
//import org.apache.tomcat.util.codec.binary.Base64;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.stereotype.Controller;
//import org.springframework.ui.Model;
//import org.springframework.web.bind.annotation.*;
//import org.springframework.web.multipart.MultipartFile;
//
//import java.io.IOException;
//import java.util.Arrays;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
///**
// * This is a basic spring boot controller, note the @link{Controller} annotation which defines this.
// * This controller defines endpoints as functions with specific HTTP mappings
// */
//@Controller
//public class ProfilePageController {
//    Logger logger = LoggerFactory.getLogger(ProfilePageController.class);
//    private final AccountService accountService;
//
//    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;
//    private static final List<String> ALLOWED_TYPES = Arrays.asList("image/jpg", "image/jpeg", "image/png", "image/svg");
//
//
//    @Autowired
//    public ProfilePageController(AccountService accountService) {
//        this.accountService = accountService;
//    }
//
//    /**
//     * Navigates to profile page
//     * @return profile page
//     */
//    @GetMapping("/profile")
//    public String profilePage(Model model) {
//        logger.info("GET /profilePage");
//
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//
//        if (authentication != null && authentication.isAuthenticated()) {
//
//            String username = authentication.getName();
//            Account account = accountService.getAccount(username);
//            model.addAttribute("fNameText", account.getFName());
//            model.addAttribute("lNameText", account.getLName());
//            model.addAttribute("emailText", account.getEmail());
//            model.addAttribute("createdTimestampText", account.getCreatedTimestamp());
////            model.addAttribute("profilePicture", account.getProfilePicture());
//        }
//
//        return "profilePage";
//    }
//
//    @PostMapping("/image")
//    @ResponseBody // Indicate this method returns JSON
//    public ResponseEntity<Map<String, String>> uploadProfilePicture(@RequestParam("image") MultipartFile file) {
//        Map<String, String> response = new HashMap<>();
//
////        boolean errored = false; // Flag for any errors
//
//        if (file.isEmpty()) {
//            response.put("error", "No file uploaded");
//            return ResponseEntity.badRequest().body(response);
//        } else {
//            String type = file.getContentType();
//            if (!ALLOWED_TYPES.contains(type)) {
//                response.put("error", "Image must be of type png, jpg or svg");
//                return ResponseEntity.badRequest().body(response);
//            } else if (file.getSize() / (1024 * 1024) > 10) {
//                response.put("error", "Image must be less than 10MB");
//                return ResponseEntity.badRequest().body(response);
//            }
//        }
//        response.put("error", "");
//        // todo: Handle file storage (save to database, filesystem, or cloud storage)
//
//        String profilePicture;
//        try {
//            profilePicture = Base64.encodeBase64String(file.getBytes());
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        if (authentication != null && authentication.isAuthenticated()) {
//            String username = authentication.getName();
//            Account account = accountService.getAccount(username);
////            account.setProfilePicture(profilePicture);
//            accountService.addAccount(account); // updates existing account to include valid profile photo
//        }
//
//        return ResponseEntity.ok(response);
//    }
//}
//
