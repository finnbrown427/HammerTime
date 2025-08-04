package nz.ac.canterbury.seng302.homehelper.validation;

import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import org.springframework.ui.Model;

public class NameValidator {

    FormValidation formValidation = new FormValidation();
    AccountService accountService;

    /**
     * Name validation
     * blank, non-alphabetical except hyphen, space or apostrophe or too long
     *
     * @param firstName User's first name as entered in registration form. Cannot be blank, non-alphabetical except hyphen, space or apostrophe or too long
     * @param lastName  User's last name as entered in registration form. Cannot be non-alphabetical except hyphen, space or apostrophe or too long
     * @param model     Model to pass information back through to the html
     * @return boolean
     */
    public boolean validateNames(String firstName, String lastName, Model model) {
        boolean errored = false;
        if (formValidation.inputEmpty(firstName.trim())) {
            model.addAttribute("firstNameError", "First name cannot be empty"); // This is how we pass through an error message to the input field
            model.addAttribute("firstNameClass", "is-invalid"); // NOTE: is-invalid is a built-in class that sets the border of a form input to red and adds a little icon too
            errored = true;
        } else if (!formValidation.correctNameRequirements(firstName)) {
            model.addAttribute("firstNameError", "First name must only include letters, spaces, hyphens or apostrophes");
            model.addAttribute("firstNameClass", "is-invalid");
            errored = true;
        } else if (formValidation.isTooLong(firstName)) {
            model.addAttribute("firstNameError", "First name must be 64 characters long or less");
            model.addAttribute("firstNameClass", "is-invalid");
            errored = true;
        }

        if (!formValidation.correctNameRequirements(lastName)) {
            model.addAttribute("lastNameError", "Last name must only include letters spaces, hyphens or apostrophes");
            model.addAttribute("lastNameClass", "is-invalid");
            errored = true;
        } else if (formValidation.isTooLong(lastName)) {
            model.addAttribute("lastNameError", "Last name must be 64 characters long or less");
            model.addAttribute("lastNameClass", "is-invalid");
            errored = true;
        }
        return errored;
    }


    /**
     * Returns true if the username is longer than the max username length or if the username includes characters other than letters, numbers, hyphens or underscores
     *
     * @param username String chosen by user
     * @param model    used to pass information between the controller and the view
     * @return true if the username is invalid
     */
    public boolean isInvalidUsername(String username, Model model, Boolean errored, String email) {
        String regex = "^[\\p{L}0-9_-]+$ ";
        if (username == null || username.trim().isEmpty()) {
            model.addAttribute("usernameError", "Username cannot be empty");
            model.addAttribute("usernameClass", "is-invalid");
            errored = true;
        } else {
            if (!username.matches(regex)) {
                model.addAttribute("usernameError", "Username must only include letters, numbers, hyphens or underscores.");
                model.addAttribute("usernameClass", "is-invalid");
                errored = true;
            }
            if (accountService.isNotUniqueUsername(username, email.toLowerCase())) {
                model.addAttribute("usernameError", "Usernames must be unique”");
                model.addAttribute("usernameClass", "is-invalid");
                errored = true;
            }
            if (username.length() < ValidationLimits.MIN_USERNAME_LENGTH || username.length() > ValidationLimits.MAX_USERNAME_LENGTH) {
                model.addAttribute("usernameError", "Please enter a username between 3 and 32 characters");
                model.addAttribute("usernameClass", "is-invalid");
                errored = true;
            }
        }
        return errored;
    }
}
