package nz.ac.canterbury.seng302.homehelper.controller;

import jakarta.mail.AuthenticationFailedException;
import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.AuthenticationService;
import nz.ac.canterbury.seng302.homehelper.service.EmailService;
import nz.ac.canterbury.seng302.homehelper.validation.FormValidation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Arrays;
import java.util.List;


/**
 * Controller for Account actions.
 */
@Controller
public class AccountController {
    Logger logger = LoggerFactory.getLogger(AccountController.class);
    FormValidation formValidation = new FormValidation();
    AuthenticationService authenticationService = new AuthenticationService();
    private final AccountService accountService;
    private final AuthenticationManager authenticationManager;
    private final EmailService emailService;

    @Autowired
    public AccountController(AccountService accountService, AuthenticationManager authenticationManager, EmailService emailService) {

        this.accountService = accountService;
        this.authenticationManager = authenticationManager;
        this.emailService = emailService;
    }

    /**
     * Gets register page to be displayed
     * @return thymeleaf registerPage HTML
     */
    @GetMapping("/register")
    public String form() {
        logger.info("GET /register");

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED") ) {
            return "redirect:/main";
        }

        return "registrationPage";
    }

    /**
     * Submits the edit profile form, updates user account details, re-authenticates user with new details and validates user input
     * @param firstName user's first name
     * @param lastName user's last name
     * @param email user's email
     * @param model model to pass data to the view
     * @return thymeleaf profilePage HTML if successful, sends back to registrationPage HTML if errors, passing through the user's inputs
     */
    @PostMapping("/editProfile")
    public String submitEditProfileForm(HttpServletRequest request,
                                        @RequestParam(name = "firstName") String firstName,
                                        @RequestParam(name = "lastName") String lastName,
                                        @RequestParam(name = "emailAddress") String email,
                                        Model model) {
        logger.info("POST /editProfile");
        boolean errored;

        email = email.toLowerCase();
        String currentUserEmail = accountService.getCurrentUserEmail();
        errored = validateNames(firstName, lastName, model);
        errored = validateEmailForNewAccountsOrEditing(email, errored, model, true, currentUserEmail);
        if (errored) {
            model.addAttribute("fNameText", firstName); // This is how we pass through the users inputs to the refreshed page
            model.addAttribute("lNameText", lastName);
            model.addAttribute("emailText", email);
            return "editProfilePage";
        } else {
            logger.info("Current User is: {} ", currentUserEmail);
            Account account = accountService.updateAccount(firstName, lastName, email, currentUserEmail);
            logger.info("Current User updated email to {} ", account.getEmail());
            // make a new token for the new user credentials
            UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(account.getEmail(), account.getPassword(), account.getAuthorities());
            Authentication authentication = authenticationManager.authenticate(token);
            if (authentication.isAuthenticated()) {
                SecurityContextHolder.getContext().setAuthentication(authentication);
                request.getSession().setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, SecurityContextHolder.getContext());
                model.addAttribute("account", account); // We need to pass the account through to the html to display info
            }
            logger.info("Account edited: First Name={}, Last Name={} Email={}", firstName, lastName, email);
            return "redirect:/profile"; // Redirect so that url is updated
        }
    }


    /**
     * Gets editProfilePage to be displayed
     * @return thymeleaf registerPage HTML
     */
    @GetMapping("/editProfile")
    public String editProfile(Model model) {
        logger.info("GET /editProfile");
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authenticationService.checkUserAuthAndRole(authentication, "ROLE_UNCONFIRMED") ) {
            return "redirect:/confirmation";
        } else if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED") ) {
            return "redirect:/home";
        }

        String username = authentication.getName();
        Account account = accountService.getAccount(username);
        model.addAttribute("fNameText", account.getFName());
        model.addAttribute("lNameText", account.getLName());
        model.addAttribute("emailText", account.getEmail());
        model.addAttribute("account", account);

        return "editProfilePage";
    }

    /**
     * Name validation
     * blank, non-alphabetical except hyphen, space or apostrophe or too long
     * @param firstName User's first name as entered in registration form. Cannot be blank, non-alphabetical except hyphen, space or apostrophe or too long
     * @param lastName  User's last name as entered in registration form. Cannot be non-alphabetical except hyphen, space or apostrophe or too long
     * @param model Model to pass information back through to the html
     * @return boolean
     */
    private boolean validateNames(String firstName, String lastName, Model model) {
        boolean errored = false;
        if (formValidation.inputEmpty(firstName)) {
            model.addAttribute("firstNameError", "First name cannot be empty"); // This is how we pass through an error message to the input field
            model.addAttribute("firstNameClass", "is-invalid"); // NOTE: is-invalid is a built-in class that sets the border of a form input to red and adds a little icon too
            errored = true;
        } else if (!formValidation.correctNameRequirements(firstName)) {
            model.addAttribute("firstNameError", "First name must only include letters, spaces, hyphens or apostrophes");
            model.addAttribute("firstNameClass", "is-invalid");
            errored = true;
        } else if (formValidation.nameNotTooLong(firstName)) {
            model.addAttribute("firstNameError", "First name must be 64 characters long or less");
            model.addAttribute("firstNameClass", "is-invalid");
            errored = true;
        }
        if (!formValidation.inputEmpty(firstName) && !formValidation.correctNameRequirements(lastName)) {
            model.addAttribute("lastNameError", "Last name must only include letters spaces, hyphens or apostrophes");
            model.addAttribute("lastNameClass", "is-invalid");
            errored = true;
        } else if (formValidation.nameNotTooLong(lastName)) {
            model.addAttribute("lastNameError", "Last name must be 64 characters long or less");
            model.addAttribute("lastNameClass", "is-invalid");
            errored = true;
        }
        return errored;
    }

    /**
     * @param email User's email entered in registration form
     * @param errored Boolean to control flow when the incorrect information is entered
     * @param model Model to pass parameters through to the html
     * @return errored to main method
     */
    private boolean validateEmailForNewAccountsOrEditing(String email, boolean errored, Model model, boolean isUpdatingProfile, String currentUserEmail) {
        if (formValidation.inputEmpty(email) || !formValidation.correctEmailAddressFormat(email)) {
            model.addAttribute("emailError", "Email address must be in the form 'jane@doe.nz'");
            model.addAttribute("emailClass", "is-invalid");
            errored = true;
        }

        // Email uniqueness validation for registration
        // When updating profile, the new email can match the current email only
        if ((!isUpdatingProfile && accountService.accountExists(email)) || (isUpdatingProfile && accountService.accountExists(email) && !email.equals(currentUserEmail))) {
            model.addAttribute("emailError", "This email address is already in use");
            model.addAttribute("emailClass", "is-invalid");
            logger.info("Duplicate email found: " + email);
            errored = true;
        }

        // Email validation
        // If empty or malformed (email needs prefix, second level domain and top level domain or has invalid characters)
        // Regex acquired from https://regex-generator.olafneumann.org/?sampleText=jane%40doe.nz&flags=i&selection=0%7CRFC2822%20e-mail
        // This regex meets the requirements of the RFC2822 email standard
        if (formValidation.inputEmpty(email) || !formValidation.correctEmailAddressFormat(email)) {
            model.addAttribute("emailError", "Email address must be in the form 'jane@doe.nz'");
            model.addAttribute("emailClass", "is-invalid");
            errored = true;
        }
        return errored;
    }

    /**
     *
     * @param email user's email
     * @param password user's password
     * @param errored Boolean to control flow when the incorrect information is entered
     * @param model Model to pass parameters through to the html
     * @return errored to main method
     */
    private boolean validateEmailAndPasswordForLogin(String email, String password, boolean errored, Model model) {
        // Email validation
        // Malformed or unknown
        if (formValidation.inputEmpty(email) || !formValidation.correctEmailAddressFormat(email)) {
            model.addAttribute("emailError", "Email address must be in the form 'jane@doe.nz'"); // This is how we pass through an error message to the input field
            model.addAttribute("emailClass", "is-invalid"); // NOTE: is-invalid is a built-in class that sets the border of a form input to red and adds a little icon too
            errored = true;
        }

        // Password invalid
        // Empty or incorrect password
        // account doesn't exist
        if (!errored) {
            if (formValidation.inputEmpty(password) || !accountService.accountExists(email) || !accountService.isValidPassword(email, password)) {
                model.addAttribute("generalError", "The email address is unknown, or the password is invalid");
                model.addAttribute("emailClass", "is-invalid");
                model.addAttribute("passwordClass", "is-invalid");
                errored = true;
            }
        }
        return errored;
    }

    /**
     * @param email User's email entered in registration form
     * @param errored Boolean to control flow when the incorrect information is entered
     * @param model Model to pass parameters through to the html
     * @return errored to main method
     */
    private boolean validateEmailForPasswordReset(String email, boolean errored, Model model) {
        if (formValidation.inputEmpty(email) || !formValidation.correctEmailAddressFormat(email)) {
            model.addAttribute("emailError", "Email address must be in the form 'jane@doe.nz'");
            model.addAttribute("emailClass", "is-invalid");
            errored = true;
        }

        // Email uniqueness validation
        if (!accountService.accountExists(email)) {
            logger.info("Email not found in database: " + email);
            errored = true;
        }

        // Email validation
        // If empty or malformed (email needs prefix, second level domain and top level domain or has invalid characters)
        // Regex acquired from https://regex-generator.olafneumann.org/?sampleText=jane%40doe.nz&flags=i&selection=0%7CRFC2822%20e-mail
        // This regex meets the requirements of the RFC2822 email standard
        if (formValidation.inputEmpty(email) || !formValidation.correctEmailAddressFormat(email)) {
            model.addAttribute("emailError", "Email address must be in the form 'jane@doe.nz'");
            model.addAttribute("emailClass", "is-invalid");
            errored = true;
        }
        return errored;
    }

    /**
     * Password validation. password needs 8+ characters, 1 uppercase, 1 lowercase, 1 number, 1 special character
     * @param password password needs 8+ characters, 1 uppercase, 1 lowercase, 1 number, 1 special character
     * @param errored Boolean to control flow when the incorrect information is entered
     * @param model Model to pass parameters through to the html
     * @return errored to main method
     */
    private boolean validatePassword(String password,String confirmPassword, boolean errored, boolean isUpdatingPassword, Model model) {
        // if old password doesn't match saved password
        if (errored && isUpdatingPassword) {
            model.addAttribute("oldPasswordError", "Your old password is incorrect");
            model.addAttribute("oldPasswordClass", "is-invalid");
        }
        if (!formValidation.samePasswords(password, confirmPassword)) {
            if (isUpdatingPassword) {
                model.addAttribute("confirmPasswordError", "The new passwords do not match");
            } else {
                model.addAttribute("confirmPasswordError", "Passwords do not match");
            }
            model.addAttribute("confirmPasswordClass", "is-invalid");
            errored = true;
        }
        if (!formValidation.correctPasswordRequirements(password)) { // Matches regex in HTML, for source link, refer to HTML file
            model.addAttribute("passwordError", "Your password must be at least 8 characters long and include at least one uppercase letter, one lowercase letter, one number, and one special character.");
            model.addAttribute("passwordClass", "is-invalid");
            model.addAttribute("confirmPasswordClass", "is-invalid");
            errored = true;
        }
        return errored;
    }


    /**
     * Submits registration form and validates user input
     * @param firstName user's first name
     * @param lastName user's last name
     * @param email user's email
     * @param password user's password
     * @param confirmPassword user's password confirmation
     * @param model model to pass data to the view
     * @return thymeleaf profilePage HTML if successful, sends back to registrationPage HTML if errors, passing through the user's inputs
     */
    @PostMapping("/register")
    public String submitRegistrationForm(HttpServletRequest request,
            @RequestParam(name = "firstName") String firstName,
            @RequestParam(name = "lastName") String lastName,
            @RequestParam(name = "username") String email,
            @RequestParam(name = "password") String password,
            @RequestParam(name = "confirmPassword") String confirmPassword,
            Model model) {
        logger.info("POST /register");

        boolean errored;

        email = email.toLowerCase();
        errored = validateNames(firstName, lastName, model);
        errored = validateEmailForNewAccountsOrEditing(email, errored, model, false, "");
        errored = validatePassword(password, confirmPassword, errored, false,model);

        if (errored) {
            model.addAttribute("firstName", firstName); // This is how we pass through the users inputs to the refreshed page
            model.addAttribute("lastName", lastName);
            model.addAttribute("emailAddress", email);
            return "registrationPage";
        } else {
            Account account = new Account(email, firstName, lastName, password);
            account.grantAuthority("ROLE_UNCONFIRMED");
            accountService.addAccount(account);

            UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(account.getEmail(), account.getPassword(), account.getAuthorities());
            Authentication authentication = authenticationManager.authenticate(token);
            if (authentication.isAuthenticated()) {
                SecurityContextHolder.getContext().setAuthentication(authentication);
                request.getSession().setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, SecurityContextHolder.getContext());
            }
            model.addAttribute("account", account); // We need to pass the account through to the html to display info
            logger.debug("Account registered: First Name={}, Last Name={} Email={}", firstName, lastName, email);
            try {
                logger.info("Sending email verification confirmation");
                String confirmationCode = account.getConfirmationCode();
                emailService.sendConfirmationEmail(email, confirmationCode);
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
     * @return thymeleaf registerPage HTML
     */
    @GetMapping("/confirmation")
    public String confirmationPage() {
        logger.info("GET /confirmation");

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED") ) {
            return "redirect:/main";
        } else if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_UNCONFIRMED") ) {
            return "redirect:/home";
        }

        return "confirmationPage";
    }

    @PostMapping("/submitConfirm")
    public String submitConfirmationForm(HttpServletRequest request,
                                         @RequestParam(name = "code") String code,
                                         Model model) {
        logger.info("POST /submitConfirm");

        String currentUserEmail = accountService.getCurrentUserEmail();
        Account account = accountService.getAccount(currentUserEmail);

        if (!accountService.confirmAccount(account, code)) {
            List<String> codeInputs = Arrays.asList("code1", "code2", "code3", "code4", "code5");
            for (int i = 0; i < codeInputs.size(); i++) {
                if (i < code.length()) {
                    model.addAttribute(codeInputs.get(i), code.charAt(i));
                } else {
                    model.addAttribute(codeInputs.get(i), "");
                }
            }

            return "confirmationPage";
        }

        UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(account.getEmail(), account.getPassword(), account.getAuthorities());
        Authentication authentication = authenticationManager.authenticate(token);
        if (authentication.isAuthenticated()) {
            SecurityContextHolder.getContext().setAuthentication(authentication);
            request.getSession().setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, SecurityContextHolder.getContext());
        }

        return "redirect:/profile";
    }

    /**
     * Gets editPassword page to be displayed
     * @return thymeleaf editPasswordPage HTML
     */
    @GetMapping("/editPassword")
    public String editPassword(Model model) {
        logger.info("GET /editPasswordPage");

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED") ) {
            if (authenticationService.checkUserAuthAndRole(authentication, "ROLE_UNCONFIRMED") ) {
                return "redirect:/confirmation";
            }
            return "redirect:/home";
        }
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
        Account account = accountService.getAccount(email);

        // check old password matches the password in database
        boolean isMatch = accountService.isValidPassword(account.getEmail(), oldPassword);
        // validate password entries and pass error messages to html
        boolean errored = validatePassword(newPassword, confirmPassword, !isMatch, true, model);

        if (errored) {
            return "editPasswordPage";
        }
        //update password in database
        accountService.updatePassword(newPassword, account.getEmail());
        // get the account again
        account = accountService.getAccount(email);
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
    public String getLoginTemplate() {
        logger.info("GET /login");

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED") ) {
            return "redirect:/main";
        }

        return "loginPage";
    }

    /**
     * Submits login form and validates user input     *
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
        errored = validateEmailAndPasswordForLogin(email, password, errored, model);
        if (errored) {
            model.addAttribute("emailAddress", email); // This is how we pass through the users inputs to the refreshed page
            return "loginPage";
        }
        Account account = accountService.getAccount(email);

        UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(email, password, account.getAuthorities());
        Authentication authentication = authenticationManager.authenticate(token);

        if (authentication.isAuthenticated()) {
            SecurityContextHolder.getContext().setAuthentication(authentication);
            request.getSession().setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, SecurityContextHolder.getContext());
            logger.info("User logged in: Email={}", email);
            return "redirect:/main";
        }
        return "loginPage";
    }

    /**
     * Navigates to profile page
     * @return profile page
     */
    @GetMapping("/profile")
    public String profilePage(Model model) {
        logger.info("GET /profilePage");

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authenticationService.checkUserAuthAndRole(authentication, "ROLE_UNCONFIRMED") ) {
            return "redirect:/confirmation";
        } else if (!authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")) {
            return "redirect:/home";
        }

        String username = authentication.getName();
        Account account = accountService.getAccount(username);
        model.addAttribute("fNameText", account.getFName());
        model.addAttribute("lNameText", account.getLName());
        model.addAttribute("emailText", account.getEmail());
        model.addAttribute("createdTimestampText", account.getCreatedTimestamp());
        model.addAttribute("account", account);

        return "profilePage";
    }

    /**
     * Gets forgot password page to be displayed
     * @return thymeleaf forgotPasswordPage HTML
     */
    @GetMapping("/forgotPassword")
    public String forgotPasswordPage() {
        logger.info("GET /forgotPassword");
        return "forgotPasswordPage";
    }

    /**
     * Submits login form and validates user input     *
     * @param email    user's email
     * @param model    model to pass data to the view
     * @return thymeleaf mainPage HTML if successful, sends back to loginPage HTML if errors, passing through the user's inputs
     */
    @PostMapping("/forgotPassword")
    public String submitLoginForm(
            HttpServletRequest request,
            @RequestParam(name = "username") String email,
            Model model) {
        logger.info("POST /forgotPassword");
        boolean errored = false;
        email = email.toLowerCase();
        errored = validateEmailForPasswordReset(email, errored, model);
        if (errored) {
            model.addAttribute("emailAddress", email);
            return "forgotPasswordPage";
        }
        return "forgotPasswordPage";
    }
}
