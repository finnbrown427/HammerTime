package nz.ac.canterbury.seng302.homehelper.validation;

import org.springframework.ui.Model;

public class NameValidator {

    FormValidation formValidation = new FormValidation();

    /**
     * Name validation
     * blank, non-alphabetical except hyphen, space or apostrophe or too long
     * @param firstName User's first name as entered in registration form. Cannot be blank, non-alphabetical except hyphen, space or apostrophe or too long
     * @param lastName  User's last name as entered in registration form. Cannot be non-alphabetical except hyphen, space or apostrophe or too long
     * @param model Model to pass information back through to the html
     * @return boolean
     */
    public boolean validateNames(String firstName, String lastName, Model model) {
        boolean errored = false;
        firstName = firstName.trim();
        lastName = lastName.trim();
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

}
