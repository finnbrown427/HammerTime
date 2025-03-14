package nz.ac.canterbury.seng302.homehelper.controller;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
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


/**
 * Controller for Register Page.
 */
@Controller
public class RegisterPageController {
    Logger logger = LoggerFactory.getLogger(RegisterPageController.class);
    FormValidation formValidation = new FormValidation();
    private final AccountService accountService;
    private final AuthenticationManager authenticationManager;

    @Autowired
    public RegisterPageController(AccountService accountService, AuthenticationManager authenticationManager) {

        this.accountService = accountService;
        this.authenticationManager = authenticationManager;
    }

    /**
     * Gets register page to be displayed
     * @return thymeleaf registerPage HTML
     */
    @GetMapping("/register")
    public String form() {
        logger.info("GET /register");

        return "registrationPage";
    }

    @PostMapping("editProfile")
    public String submitEditProfileForm(HttpServletRequest request,
                                        @RequestParam(name = "firstName") String firstName,
                                        @RequestParam(name = "lastName") String lastName,
                                        @RequestParam(name = "username") String email,
                                        Model model) {
        logger.info("POST /editProfile");
        // TODO: implement validation logic
        // TODO: implement updating Repository
        return "redirect:/profile";
    }

    /**
     * Gets editProfilePage to be displayed
     * @return thymeleaf registerPage HTML
     */
    @GetMapping("/editProfile")
    public String editProfile(Model model) {
        logger.info("GET /editProfile");
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {

            String username = authentication.getName();
            Account account = accountService.getAccount(username);
            model.addAttribute("fNameText", account.getFName());
            model.addAttribute("lNameText", account.getLName());
            model.addAttribute("emailText", account.getEmail());
            model.addAttribute("account", account);
        }
        return "editProfilePage";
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

        boolean errored = false;

        email = email.toLowerCase();

        // Name validation
        // Empty, blank, non-alphabetical except hyphen, space or apostrophe or too long
        if (formValidation.inputEmpty(firstName)) {
            model.addAttribute("firstNameError", "First name cannot be empty"); // This is how we pass through an error message to the input field
            model.addAttribute("firstNameClass", "is-invalid"); // NOTE: is-invalid is a built-in class that sets the border of a form input to red and adds a little icon too
            errored = true;
        } else if (!formValidation.correctNameRequirements(firstName)) {
            model.addAttribute("firstNameError", "First name must only include spaces, hyphens or apostrophes");
            model.addAttribute("firstNameClass", "is-invalid");
            errored = true;
        } else if (formValidation.nameNotTooLong(firstName)) {
            model.addAttribute("firstNameError", "First name must be 64 characters long or less");
            model.addAttribute("firstNameClass", "is-invalid");
            errored = true;
        }

        if (!formValidation.inputEmpty(firstName) && !formValidation.correctNameRequirements(lastName)) {
            model.addAttribute("lastNameError", "Last name must only include spaces, hyphens or apostrophes");
            model.addAttribute("lastNameClass", "is-invalid");
            errored = true;
        } else if (formValidation.nameNotTooLong(lastName)) {
            model.addAttribute("lastNameError", "Last name must be 64 characters long or less");
            model.addAttribute("lastNameClass", "is-invalid");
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

        // Email uniqueness validation
        if (accountService.accountExists(email)) {
            model.addAttribute("emailError", "This email address is already in use");
            model.addAttribute("emailClass", "is-invalid");
            logger.info("Duplicate email found: " + email);
            errored = true;
        }

        // Password validation
        // password needs 8+ characters, 1 uppercase, 1 lowercase, 1 number, 1 special character
        if (!formValidation.samePasswords(password, confirmPassword)) {
            model.addAttribute("passwordError", "Passwords do not match");
            model.addAttribute("passwordClass", "is-invalid");
            model.addAttribute("confirmPasswordClass", "is-invalid");
            errored = true;
        } else if (!formValidation.correctPasswordRequirements(password)) { // Matches regex in HTML, for source link, refer to HTML file
            model.addAttribute("passwordError", "Your password must be at least 8 characters long and include at least one uppercase letter, one lowercase letter, one number, and one special character.");
            model.addAttribute("passwordClass", "is-invalid");
            model.addAttribute("confirmPasswordClass", "is-invalid");
            errored = true;
        }

        if (errored) {
            model.addAttribute("firstName", firstName); // This is how we pass through the users inputs to the refreshed page
            model.addAttribute("lastName", lastName);
            model.addAttribute("emailAddress", email);
            return "registrationPage";
        } else {
            Account account = new Account(email, firstName, lastName, password);
            account.grantAuthority("ROLE_USER");
            accountService.addAccount(account);

            UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(account.getEmail(), password, account.getAuthorities());
            Authentication authentication = authenticationManager.authenticate(token);
            if (authentication.isAuthenticated()) {
                SecurityContextHolder.getContext().setAuthentication(authentication);
                request.getSession().setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, SecurityContextHolder.getContext());
            }
            model.addAttribute("account", account); // We need to pass the account through to the html to display info
            logger.debug("Account registered: First Name={}, Last Name={} Email={}", firstName, lastName, email);
            return "redirect:/confirmationPage"; // Redirect so that url is updated
        }
    }

    /**
     * Gets register page to be displayed
     * @return thymeleaf registerPage HTML
     */
    @GetMapping("/confirmationPage")
    public String confirmationPage() {
        logger.info("GET /confirmationPage");

        return "confirmationPage";
    }
}
