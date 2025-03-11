package nz.ac.canterbury.seng302.homehelper.controller;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.validation.FormValidation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
 * This is a basic spring boot controller, note the @link{Controller} annotation which defines this.
 * This controller defines endpoints as functions with specific HTTP mappings
 */
@Controller
public class LoginPageController {

    Logger logger = LoggerFactory.getLogger(LoginPageController.class);
    FormValidation formValidation = new FormValidation();

    private final AccountService accountService;

    private final AuthenticationManager authenticationManager;

    public LoginPageController(AccountService accountService, AuthenticationManager authenticationManager) {
        this.accountService = accountService;
        this.authenticationManager = authenticationManager;
    }

    /**
     * Gets login page to be displayed
     *
     * @return thymeleaf loginPage HTML
     */
    @GetMapping("/login")
    public String getLoginTemplate() {
        logger.info("GET /login");
        return "loginPage";
    }

    /**
     * Submits login form and validates user input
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
            if (formValidation.inputEmpty(password) || !accountService.accountExists(email) || !accountService.validateAccount(email, password)) {
                model.addAttribute("generalError", "The email address is unknown, or the password is invalid");
                model.addAttribute("emailClass", "is-invalid");
                model.addAttribute("passwordClass", "is-invalid");
                errored = true;
            }
        }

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

}
