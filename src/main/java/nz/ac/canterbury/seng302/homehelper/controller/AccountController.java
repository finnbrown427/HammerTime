package nz.ac.canterbury.seng302.homehelper.controller;

import jakarta.mail.AuthenticationFailedException;
import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.Address;
import nz.ac.canterbury.seng302.homehelper.entity.Livestream;
import nz.ac.canterbury.seng302.homehelper.entity.Transaction;
import nz.ac.canterbury.seng302.homehelper.entity.TransactionType;
import nz.ac.canterbury.seng302.homehelper.service.*;
import nz.ac.canterbury.seng302.homehelper.validation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;


/**
 * Controller for Account actions.
 */
@Controller
public class AccountController {
    private final StreamService streamService;
    private final TransactionService transactionService;
    Logger logger = LoggerFactory.getLogger(AccountController.class);
    AuthenticationService authenticationService = new AuthenticationService();
    private final AccountService accountService;
    private final AddressService addressService;
    private final AuthenticationManager authenticationManager;
    private final EmailService emailService;
    private final PaginationService paginationService;
    private final PasswordValidator passwordValidator;
    private final EmailValidator emailValidator;
    private final NameValidator nameValidator;
    private final AddressValidator addressValidator;
    private final int TIMEOUT = 600;

    @Value("${app.base-url}")
    private String appBaseUrl;

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;
    private static final List<String> ALLOWED_TYPES = Arrays.asList("image/jpg", "image/jpeg", "image/png", "image/svg", "image/svg+xml");

    @Autowired
    public AccountController(AccountService accountService, AuthenticationManager authenticationManager, EmailService emailService, AddressService addressService, StreamService streamService, TransactionService transactionService, PaginationService paginationService) {

        this.accountService = accountService;
        this.addressService = addressService;
        this.authenticationManager = authenticationManager;
        this.emailService = emailService;
        this.passwordValidator = new PasswordValidator();
        this.emailValidator = new EmailValidator();
        this.nameValidator = new NameValidator();
        this.addressValidator = new AddressValidator();
        this.streamService = streamService;
        this.transactionService = transactionService;
        this.paginationService = paginationService;
    }

    /**
     * Gets register page to be displayed
     *
     * @param model The Model object to pass data to the view.
     * @return thymeleaf registerPage HTML
     */
    @GetMapping("/register")
    public String form(Model model) {
        logger.info("GET /register");

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")) {
            return "redirect:/main";
        }
        model.addAttribute("address", new Address("", "", "", "", ""));

        return "registrationPage";
    }

    /**
     * Handles the POST request to submit the profile edit form.
     * Validates input data, updates user account details, re-authenticates the user with the new information,
     * and determines the appropriate view to return based on success or validation errors.
     *
     * @param request            The HttpServletRequest object for accessing request details.
     * @param firstName          The user's first name.
     * @param lastName           The user's last name.
     * @param email              The user's email address.
     * @param profilePicturePath The path to the user's profile picture.
     * @param streetAddress      The user's street address.
     * @param suburb             The user's suburb.
     * @param city               The user's city
     * @param country            The user's country
     * @param postcode           The user's postcode
     * @param model              The Model object to pass data to the view.
     * @return The name of the Thymeleaf template to display: the profile page upon success, or the registration page with errors.
     */
    @PostMapping("/editProfile")
    public String submitEditProfileForm(HttpServletRequest request,
                                        @RequestParam(name = "firstName") String firstName,
                                        @RequestParam(name = "lastName") String lastName,
                                        @RequestParam(name = "username") String email,
                                        @RequestParam(name = "currentProfilePicturePath") String profilePicturePath,
                                        @RequestParam(name = "streetAddress") String streetAddress,
                                        @RequestParam(name = "suburb") String suburb,
                                        @RequestParam(name = "city") String city,
                                        @RequestParam(name = "country") String country,
                                        @RequestParam(name = "postcode") String postcode,
                                        @RequestParam(name = "accountUsername") String username,
                                        Model model) {
        logger.info("POST /editProfile");
        boolean errored;
        // THIS EMAIL.TRIM MAKES SURE EMAIL HAS NO LEADING OR TRAILING SPACES
        email = email.trim();
        email = email.toLowerCase();
        String currentUserEmail = accountService.getCurrentUserEmail();

        errored = nameValidator.validateNames(firstName, lastName, model);
        boolean accountExists = accountService.accountExists(email);
        boolean isNotUniqueUsername = accountService.isNotUniqueUsername(username.toLowerCase(), currentUserEmail.toLowerCase());
        errored = nameValidator.isInvalidUsername(username, model, errored, isNotUniqueUsername);
        errored = emailValidator.validateEmail(email, errored, model, currentUserEmail, accountExists, true, false, false, false);
        errored = addressValidator.isInvalidAddress(streetAddress, suburb, city, country, postcode, errored, model);

        if (errored) {
            Address address = new Address(streetAddress, suburb, city, country, postcode);
            Account account = new Account(email, firstName, lastName, "", username);
            account.setAddress(address);
            model.addAttribute("account", account);
            model.addAttribute("streetAddress", streetAddress);
            model.addAttribute("suburb", suburb);
            model.addAttribute("city", city);
            model.addAttribute("country", country);
            model.addAttribute("postcode", postcode);
            return "editProfilePage";
        } else {
            Address oldAddress = accountService.getAccountByEmail(currentUserEmail).getAddress();
            Address newAddress = addressService.save(oldAddress, streetAddress, suburb, city, country, postcode);
            Account account = accountService.updateAccount(firstName, lastName, email, currentUserEmail, username.toLowerCase(), newAddress);

            // make a new token for the new user credentials
            UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(account.getEmail(), account.getPassword(), account.getAuthorities());
            Authentication authentication = authenticationManager.authenticate(token);
            if (authentication.isAuthenticated()) {
                SecurityContextHolder.getContext().setAuthentication(authentication);
                request.getSession().setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, SecurityContextHolder.getContext());
            }
            return "redirect:/profile"; // Redirect so that url is updated
        }
    }

    /**
     * Gets editProfilePage to be displayed
     *
     * @return thymeleaf registerPage HTML
     */
    @GetMapping("/editProfile")
    public String editProfile(Model model) {
        logger.info("GET /editProfile");
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authenticationService.checkUserAuthAndRole(authentication, "ROLE_UNCONFIRMED")) {
            return "redirect:/confirmation";
        } else if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")) {
            return "redirect:/login";
        }

        String username = authentication.getName();
        Account account = accountService.getAccountByEmail(username);
        model.addAttribute("account", account);
        return "editProfilePage";
    }


    /**
     * Handles the POST request to process user registration.
     * Validates user input, creates a new user account if validation passes,
     * and determines the view to display based on success or errors.
     *
     * @param request         The HttpServletRequest object for accessing request details.
     * @param firstName       The user's first name.
     * @param lastName        The user's last name.
     * @param email           The user's email address (used as username).
     * @param password        The user's chosen password.
     * @param confirmPassword Confirmation of the user's password.
     * @param streetAddress   The user's street address.
     * @param suburb          The user's suburb.
     * @param city            The user's city.
     * @param country         The user's country.
     * @param postcode        The user's postcode.
     * @param model           The Model object used to pass data to the view.
     * @return The name of the Thymeleaf template to render: the profile page upon successful registration,
     * or the registration page with error messages and pre-filled inputs if validation fails.
     */
    @PostMapping("/register")
    public String submitRegistrationForm(HttpServletRequest request,
                                         @RequestParam(name = "firstName") String firstName,
                                         @RequestParam(name = "lastName") String lastName,
                                         @RequestParam(name = "username") String email,
                                         @RequestParam(name = "password") String password,
                                         @RequestParam(name = "confirmPassword") String confirmPassword,
                                         @RequestParam(name = "streetAddress") String streetAddress,
                                         @RequestParam(name = "suburb") String suburb,
                                         @RequestParam(name = "city") String city,
                                         @RequestParam(name = "country") String country,
                                         @RequestParam(name = "postcode") String postcode,
                                         @RequestParam(name = "accountUsername") String username,
                                         Model model) {
        logger.info("POST /register");

        boolean errored;

        email = email.toLowerCase();

        errored = nameValidator.validateNames(firstName, lastName, model);
        boolean isNotUniqueUsername = accountService.isNotUniqueUsername(username.toLowerCase(), email.toLowerCase());
        errored = nameValidator.isInvalidUsername(username, model, errored, isNotUniqueUsername);
        boolean accountExists = accountService.accountExists(email);
        errored = emailValidator.validateEmail(email, errored, model, null, accountExists, false, false, true, false);
        errored = passwordValidator.validatePassword(password, confirmPassword, model, null, errored, false, false, accountExists, false, true, false);
        errored = addressValidator.isInvalidAddress(streetAddress, suburb, city, country, postcode, errored, model);

        if (errored) {
            model.addAttribute("firstName", firstName); // This is how we pass through the users inputs to the refreshed page
            model.addAttribute("lastName", lastName);
            model.addAttribute("accountUsername", username);
            model.addAttribute("username", email);
            model.addAttribute("streetAddress", streetAddress);
            model.addAttribute("suburb", suburb);
            model.addAttribute("city", city);
            model.addAttribute("country", country);
            model.addAttribute("postcode", postcode);
            model.addAttribute("address", new nz.ac.canterbury.seng302.homehelper.entity.Address(streetAddress, suburb, city, country, postcode));
            return "registrationPage";
        } else {
            Account account = new Account(email, firstName, lastName, password, username.toLowerCase());
            Address address = addressService.save(null, streetAddress, suburb, city, country, postcode);
            account.setAddress(address);
            account.grantAuthority("ROLE_UNCONFIRMED");
            long accountID = accountService.addAccount(account);

            UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(account.getEmail(), account.getPassword(), account.getAuthorities());
            Authentication authentication = authenticationManager.authenticate(token);
            if (authentication.isAuthenticated()) {
                SecurityContextHolder.getContext().setAuthentication(authentication);
                request.getSession().setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, SecurityContextHolder.getContext());
            }
            model.addAttribute("account", account); // We need to pass the account through to the html to display info
            logger.debug("Account registered: First Name={}, Last Name={} Email={} Username={}", firstName, lastName, email, username.toLowerCase());
            try {
                logger.info("Sending email verification confirmation");
                String confirmationCode = account.getConfirmationCode();
                emailService.sendConfirmationEmail(email, confirmationCode);

                accountService.verificationTimeoutStart(accountID, TIMEOUT);

            } catch (AuthenticationFailedException e) {
                logger.error("Authentication has failed while attempting to send email");
                logger.error("More info: {}", e.getMessage());
            } catch (MessagingException e) {
                logger.error("Failed to send email");
                logger.error("More info: {}", e.getMessage());
            }
            return "redirect:/confirmation"; // Redirect so that url is updated
        }
    }

    /**
     * Gets register page to be displayed
     *
     * @return thymeleaf registerPage HTML
     */
    @GetMapping("/confirmation")
    public String confirmationPage() {
        logger.info("GET /confirmation");

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")) {
            return "redirect:/main";
        } else if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_UNCONFIRMED")) {
            return "redirect:/login";
        }

        return "confirmationPage";
    }

    @PostMapping("/confirmation")
    public String submitConfirmationForm(HttpServletRequest request,
                                         @RequestParam(name = "code") String code,
                                         Model model,
                                         RedirectAttributes redirectAttributes) {
        logger.info("POST /confirmation");

        String currentUserEmail = accountService.getCurrentUserEmail();
        Account account = accountService.getAccountByEmail(currentUserEmail);

        if (!accountService.confirmAccount(account, code, model)) {
            List<String> codeInputs = Arrays.asList("code1", "code2", "code3", "code4", "code5");
            for (int i = 0; i < codeInputs.size(); i++) {
                if (i < code.length()) {
                    model.addAttribute(codeInputs.get(i), code.charAt(i));
                } else {
                    model.addAttribute(codeInputs.get(i), "");
                }
            }
            model.addAttribute("error", "Signup code invalid");
            return "confirmationPage";
        }

        SecurityContextHolder.clearContext();

        redirectAttributes.addFlashAttribute("confirmationCodeSuccess", "Your account has been activated, please log in");

        return "redirect:/login";
    }

    /**
     * Gets editPassword page to be displayed
     *
     * @return thymeleaf editPasswordPage HTML
     */
    @GetMapping("/editPassword")
    public String editPassword(Model model) {
        logger.info("GET /editPasswordPage");

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")) {
            if (authenticationService.checkUserAuthAndRole(authentication, "ROLE_UNCONFIRMED")) {
                return "redirect:/confirmation";
            }
            return "redirect:/login";
        }

        String email = authentication.getName();
        Account user = accountService.getAccountByEmail(email);
        model.addAttribute("user", user);

        return "editPasswordPage";
    }

    /**
     * Submits the form details from the editPasswordPage to the backend for validation.
     * Old password is checked against hashed version in database.
     * New Password is validated and details are updated in database.
     * Confirmation email is sent to user.
     */
    @PostMapping("/editPassword")
    public String updatePassword(HttpServletRequest request,
                                 @RequestParam(name = "oldPassword") String oldPassword,
                                 @RequestParam(name = "newPassword") String newPassword,
                                 @RequestParam(name = "confirmPassword") String confirmPassword,
                                 Model model) {
        logger.info("POST /editPassword");

        // retrieve user account from database
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        Account account = accountService.getAccountByEmail(email);

        // check old password matches the password in database
        boolean isMatch = accountService.isValidPassword(account.getEmail(), oldPassword);
        // validate password entries and pass error messages to html
        boolean errored = passwordValidator.validatePassword(newPassword, confirmPassword, model, account, !isMatch, true, false, false, false, false, false);

        if (errored) {
            model.addAttribute("user", account);
            return "editPasswordPage";
        }
        //update password in database
        accountService.saveAccountWithNewPassword(account, newPassword);
        // get the account again
        account = accountService.getAccountByEmail(email);
        logger.info("Password has been updated");
        // make a new token for the new user credentials
        UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(account.getEmail(), account.getPassword(), account.getAuthorities());
        authentication = authenticationManager.authenticate(token);
        if (authentication.isAuthenticated()) {
            SecurityContextHolder.getContext().setAuthentication(authentication);
            request.getSession().setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, SecurityContextHolder.getContext());
            model.addAttribute("account", account); // We need to pass the account through to the html to display info
        }

        // send notification email
        String content = "Your password has been updated successfully";
        String subject = "Password updated";
        try {
            logger.info("Sending email to notify of password changes");
            emailService.sendEmail(email, subject, content);
        } catch (MessagingException e) {
            logger.error("Failed to send email");
            logger.error("More info: {}", e.getMessage());
        }
        return "redirect:/editProfile";
    }


    /**
     * Gets login page to be displayed
     *
     * @return thymeleaf loginPage HTML
     */
    @GetMapping("/login")
    public String getLoginTemplate(@RequestParam(required = false) String email, @RequestParam(required = false) String password, HttpServletRequest request) {
        logger.info("GET /login");
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")) {
            return "redirect:/main";
        }

        if (email != null && password != null) {
            Account account = accountService.getAccountByEmail(email);
            if (account != null) {
                UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(email, password, account.getAuthorities());
                authentication = authenticationManager.authenticate(token);

                if (authentication.isAuthenticated()) {
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                    request.getSession().setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, SecurityContextHolder.getContext());
                    logger.info("User automatically logged in: Email={}", email);
                    return "redirect:/home";
                }
            }
        }

        return "loginPage";
    }

    /**
     * Submits login form and validates user input     *
     *
     * @param email    user's email
     * @param password user's password
     * @param model    model to pass data to the view
     * @return thymeleaf mainPage HTML if successful, sends back to loginPage HTML if errors, passing through the user's inputs
     */
    @PostMapping("/login")
    public String submitLoginForm(
            HttpServletRequest request,
            @RequestParam(name = "username") String email,
            @RequestParam(name = "password") String password,
            Model model) {
        logger.info("POST /login");
        boolean errored = false;
        email = email.toLowerCase();
        boolean accountExists = accountService.accountExists(email);
        errored = emailValidator.validateEmail(email, errored, model, "", accountExists, false, false, false, true);
        if (!errored && accountExists) {
            boolean isValidPasswordForAccount = accountService.isValidPassword(email, password);
            errored = passwordValidator.validatePassword(password, "", model, null, errored, false, true, accountExists, isValidPasswordForAccount, false, false);
        }
        if (errored) {
            model.addAttribute("emailAddress", email); // This is how we pass through the users inputs to the refreshed page
            return "loginPage";
        }
        Account account = accountService.getAccountByEmail(email);

        UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(email, password, account.getAuthorities());
        Authentication authentication = authenticationManager.authenticate(token);

        if (authentication.isAuthenticated()) {
            SecurityContextHolder.getContext().setAuthentication(authentication);
            request.getSession().setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, SecurityContextHolder.getContext());
            logger.info("User logged in: Email={}", email);
            return "redirect:/confirmation";
        }
        return "loginPage";
    }


    /**
     * Navigates to profile page
     *
     * @return profile page
     */
    @GetMapping("/profile")
    public String profilePage(@RequestParam(defaultValue = "1") int page,
                              @RequestParam(defaultValue = "6") int pageSize,
                              @RequestParam(value = "activeTab", defaultValue = "profile") String activeTab,
                              @RequestParam(value = "parentPage", required = false, defaultValue = "1") int parentPage,
                              @RequestParam(value="fromDate",required = false) String fromDate,
                              @RequestParam(value="toDate", required = false) String toDate,
                              @RequestParam(value="transactionType", required = false) String transactionType,
                              HttpSession session,
                              Model model) {
        logger.info("GET /profilePage");
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authenticationService.checkUserAuthAndRole(authentication, "ROLE_UNCONFIRMED")) {
            return "redirect:/confirmation";
        } else if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")) {
            return "redirect:/login";
        }

        String username = authentication.getName();
        Account account = accountService.getAccountByEmail(username);
        List<Transaction> transactions = transactionService.getAllTransactions(account.getId());
        if (Objects.equals(transactionType, "-1") || Objects.equals(transactionType, "")) {
            transactionType = null;
        }
        transactions = transactionService.filter(transactions, fromDate, toDate,  transactionType);

        Pageable pageable = paginationService.getPageable(page, pageSize);
        Page<Transaction> pagedTransactions = paginationService.getPagedList(transactions, page, pageSize, pageable);

        if (pagedTransactions != null) {
            page = paginationService.restrictPages(page, pagedTransactions.getTotalPages());
            pageable = PageRequest.of(page - 1, pageSize);
            pagedTransactions = paginationService.getPagedList(transactions, page, pageSize, pageable);
        }

        if (fromDate == null) {
            fromDate = "";
        }

        if (toDate == null) {
            toDate = "";
        }

        if (transactionType == null) {
            transactionType = "-1";
        }

        String baseURL = "profile" + "?activeTab=wallet&transactionType=" + transactionType + "&fromDate=" + fromDate + "&toDate=" + toDate + "&page=";
        if (pagedTransactions != null) {
            paginationService.calculatePagination(model, pagedTransactions, baseURL);
        }
        boolean isWalletHistory = activeTab.equalsIgnoreCase("walletHistory");
        session.setAttribute("tabActive", Map.of(
                "activeTab", isWalletHistory ? "walletHistory" : "profile",
                "parentPage", parentPage
        ));
        model.addAttribute("activeTab", activeTab);

        if (pagedTransactions == null) {
            model.addAttribute("transactions", new ArrayList<>());
        } else {
            model.addAttribute("transactions", pagedTransactions.stream().map(
                            transaction -> Map.of(
                                    "username", transaction.getUsername() == null ? "" : transaction.getUsername(),
                                    "amount", transaction.getAmount(),
                                    "date", transaction.getDate(),
                                    "time", transaction.getTime(),
                                    "type", transaction.getType(),
                                    "message", transaction.getMessage() == null ? "" : transaction.getMessage()))
                    .collect(Collectors.toList()));
        }

        model.addAttribute("fromDate", transactionService.padDateString(fromDate));
        model.addAttribute("toDate", transactionService.padDateString(toDate));
        model.addAttribute("transactionTypes", TransactionType.values());
        model.addAttribute("transactionType", transactionType);
        model.addAttribute("account", account);
        model.addAttribute("isUserStreaming", streamService.isUserStreaming(account.getId()));
        model.addAttribute("accountBalance", account.getWalletBalance());
        model.addAttribute("userOwnsAccount", true);

        return "profilePage";
    }

    /**
     * Enables users to subscribe to other users
     *
     * @param id the account id that we are trying to subscribe to
     * @return Boolean subscribed wrapped in a response entity
     */
    @PostMapping("/subscribe")
    public ResponseEntity<Map<String, Object>> subscribe(@RequestParam(name = "accountId") Long id) {
        logger.info("POST subscribing to account {}", id);

        String email = accountService.getCurrentUserEmail();
        Account account = accountService.getAccountById(id);
        Account loggedInAccount = accountService.getAccountByEmail(email);
        accountService.subscribe(loggedInAccount, account);
        Map<String, Object> response = new HashMap<>();
        // checks if the account is contained in the subscribed list
        response.put("subscribed", loggedInAccount.getSubscribedAccounts().stream()
                .filter(a -> Objects.equals(a.getId(), account.getId())).toArray().length == 1);

        return ResponseEntity.ok(response);
    }


    /**
     * Navigates to a public profile page
     * If viewing a private user, throw error
     * If viewing current users profile, disable subscribe button
     *
     * @param id       id of user's profile to view
     * @param fromPage the page the user came from (for back button functionality)
     * @param activeTab the tab to be active when the page loads (for profile)
     * @return profile page
     */
    @GetMapping("/publicProfile/{id}")
    public String openPublicProfilePage(Model model, @PathVariable Long id, @RequestParam String fromPage, @RequestParam(required = false) String activeTab) {
        logger.info("GET /publicProfilePage/{id}");
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authenticationService.checkUserAuthAndRole(authentication, "ROLE_UNCONFIRMED")) {
            return "redirect:/confirmation";
        } else if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")) {
            return "redirect:/login";
        }

        String loggedInUsername = authentication.getName();
        Account loggedInAccount = accountService.getAccountByEmail(loggedInUsername);

        Account viewingAccount = accountService.getAccountById(id);
        boolean userOwnsAccount = Objects.equals(loggedInAccount.getId(), id);
        if (userOwnsAccount) {
            model.addAttribute("userOwnsAccount", true);
        } else {
            boolean isSubscribed = accountService.isAlreadySubscribed(loggedInAccount, viewingAccount);
            model.addAttribute("isSubscribed", isSubscribed);
            model.addAttribute("userOwnsAccount", false);
        }
        if (viewingAccount.getIsPrivate()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "You do not have permission to view this profile");
        }

        if (activeTab != null) {
            model.addAttribute("activeTab", activeTab);
        } else {
            model.addAttribute("activeTab", "");
        }

        model.addAttribute("fromPage", fromPage);
        model.addAttribute("account", viewingAccount);
        return "publicProfilePage";
    }


    /**
     * Uploads profile picture to user profile
     *
     * @param file image file to be uploaded
     * @return error to be displayed or success message with no errors
     */
    @PostMapping("/image")
    @ResponseBody
    public ResponseEntity<Map<String, String>> uploadProfilePicture(
            @RequestParam("image") MultipartFile file,
            HttpServletRequest request) {
        logger.info("POST /image");

        Map<String, String> response = new HashMap<>();
        String type;

        if (file.isEmpty()) {
            response.put("error", "No file uploaded");
            return ResponseEntity.badRequest().body(response);
        } else {
            try {
                type = file.getContentType();
            } catch (Exception e) {
                response.put("error", "Invalid file");
                return ResponseEntity.badRequest().body(response);
            }
            if (!ALLOWED_TYPES.contains(type)) {
                response.put("error", "Image must be of type png, jpg or svg");
                return ResponseEntity.badRequest().body(response);
            } else if (file.getSize() > MAX_FILE_SIZE) {
                response.put("error", "Image must be less than 10MB");
                return ResponseEntity.badRequest().body(response);
            }
        }
        response.put("success", "");

        // Get the user's ID and set the filename to user_{id}.extension
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            String username = authentication.getName();
            Account account = accountService.getAccountByEmail(username);
            Long userId = account.getId();

            // Extract original filename and extension
            String originalFileName = StringUtils.cleanPath(Objects.requireNonNull(file.getOriginalFilename()));
            String extension = "";
            int dotIndex = originalFileName.lastIndexOf(".");
            if (dotIndex != -1) {
                extension = originalFileName.substring(dotIndex);
            }

            // Set the new filename as user_{id}.extension
            String newFileName = "user_" + userId + extension;

            // Store in "uploads/images/" instead of "src/main/resources/static/images/"
            Path uploadDir = Paths.get("uploads/images/");
            Path targetLocation = uploadDir.resolve(newFileName);

            try {
                Files.createDirectories(uploadDir);

                String oldFilePath = account.getProfilePicture();
                oldFilePath = oldFilePath.substring(oldFilePath.lastIndexOf('/') + 1);
                oldFilePath = "uploads/images/" + oldFilePath;

                Path oldFile = Paths.get(oldFilePath);
                if (Files.exists(oldFile)) {
                    Files.delete(oldFile);
                }

                file.transferTo(targetLocation);

                String fileUrl = "/images/" + newFileName;  // Context path set in app properties

                accountService.updateProfilePicture(account, fileUrl);

                response.put("success", "File uploaded successfully");
                response.put("url", fileUrl);
                return ResponseEntity.ok(response);
            } catch (IOException e) {
                response.put("error", "Could not save file");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            }
        } else {
            response.put("error", "User not authenticated");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
    }

    /**
     * Gets forgot password page to be displayed
     *
     * @return thymeleaf forgotPasswordPage HTML
     */
    @GetMapping("/forgotPassword")
    public String forgotPasswordPage(Model model) {
        logger.info("GET /forgotPassword");
        // Clear any previous conformation message
        model.addAttribute("confirmationMessage", null);
        return "forgotPasswordPage";
    }

    /**
     * Submits Password reset request form and validates user input
     *
     * @param email user's email
     * @param model model to pass data to the view
     * @return thymeleaf forgotPasswordPage HTML
     */
    @PostMapping("/forgotPassword")
    public String submitPasswordResetRequest(
            @RequestParam(name = "username") String email,
            Model model,
            HttpServletRequest request) throws MessagingException {
        logger.info("POST /forgotPassword");
        boolean errored = false;
        email = email.toLowerCase();
        boolean accountExists = accountService.accountExists(email);
        errored = emailValidator.validateEmail(email, errored, model, "", accountExists, false, false, false, false);
        if (errored) {
            model.addAttribute("emailAddress", email);
            return "forgotPasswordPage";
        }
        model.addAttribute("confirmationMessage", "An email was sent to the address if it was recognised");
        if (accountExists) {
            Account account = accountService.getAccountByEmail(email);
            String token = UUID.randomUUID().toString(); // UUID token idea from Chat-GPT
            accountService.resetPasswordTokenTimeoutStart(token, TIMEOUT);
            accountService.saveResetPasswordToken(account, token);
            String resetLink = UriComponentsBuilder
                    .fromHttpUrl(appBaseUrl)
                    .path(request.getContextPath() + "/resetPassword")
                    .queryParam("token", token)
                    .build()
                    .toUriString();

            emailService.sendResetPasswordEmail(account.getEmail(), resetLink);
        }
        return "forgotPasswordPage";
    }

    /**
     * Gets reset password page to be displayed
     *
     * @param token              reset password token of the user to reset
     * @param redirectAttributes passes error attribute to the login page
     * @return thymeleaf resetPasswordPage HTML
     */
    @GetMapping("/resetPassword")
    public String resetPasswordPage(@RequestParam(name = "token") String token, Model model, RedirectAttributes redirectAttributes) {
        logger.info("GET /resetPassword");
        Account account = accountService.getAccountByResetPasswordToken(token);
        if (token == null || account == null) {
            redirectAttributes.addFlashAttribute("tokenError", "Reset password link has expired");
            return "redirect:/login";
        }
        model.addAttribute("user", account);
        model.addAttribute("token", token);
        return "resetPasswordPage";
    }

    /**
     * Submits Password reset form
     *
     * @param token              the user's unique password reset token
     * @param newPassword        the new password
     * @param confirmPassword    the new password confirmation
     * @param model              model to pass data to the view
     * @param redirectAttributes passes error attribute to the login page
     * @return thymeleaf accountPage HTML if successful, resetPasswordPage HTML if errors
     */
    @PostMapping("/resetPassword")
    public String submitPasswordReset(@RequestParam(name = "token") String token,
                                      @RequestParam(name = "newPassword") String newPassword,
                                      @RequestParam(name = "confirmPassword") String confirmPassword,
                                      Model model, RedirectAttributes redirectAttributes) {
        logger.info("POST /resetPassword");
        Account account = accountService.getAccountByResetPasswordToken(token);
        logger.info("account: {}", account);

        if (token == null || account == null) {
            redirectAttributes.addFlashAttribute("tokenError", "Reset password link has expired");
            return "redirect:/login";
        }

        boolean errored = passwordValidator.validatePassword(newPassword, confirmPassword, model, account, false, false, false, false, false, true, true);
        if (errored) {
            model.addAttribute("user", account);
            model.addAttribute("token", token);
            return "resetPasswordPage";
        }

        accountService.saveAccountWithNewPassword(account, newPassword);
        Account newAccount = accountService.getAccountByEmail(account.getEmail());
        accountService.clearResetPasswordToken(newAccount);
        try {
            emailService.sendPasswordResetConfirmationEmail(account.getEmail());
        } catch (MessagingException e) {
            logger.error(String.valueOf(e));
        }

        return "redirect:/login";
    }

    /**
     * Post mapping used by profile to allow user to easily update their privacy setting
     *
     * @param accountId the account of the user toggling their account privacy
     * @return if toggling was a success and the new privacy boolean value
     */
    @PostMapping("/togglePrivacy")
    public ResponseEntity<Map<String, Object>> togglePrivacy(@RequestParam(name = "accountId") Long accountId) {
        logger.info("POST /togglePrivacy");

        Account account = accountService.getAccountById(accountId);
        boolean updatedPrivacy = false;

        if (account != null) {
            updatedPrivacy = accountService.togglePrivacy(account);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("success", account != null);
        response.put("isPrivate", updatedPrivacy);

        return ResponseEntity.ok(response);
    }
}

