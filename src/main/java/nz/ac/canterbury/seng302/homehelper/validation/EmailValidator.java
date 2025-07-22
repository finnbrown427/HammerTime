package nz.ac.canterbury.seng302.homehelper.validation;

import org.springframework.ui.Model;

public class EmailValidator {

    FormValidation formValidation = new FormValidation();

    /**
     * @param email               User's email entered in registration form
     * @param errored             Boolean to control flow when the incorrect information is entered
     * @param model               Model to pass parameters through to the html
     * @param currentUserEmail    This parameter is only needed when a user is updating their profile. It is used to check whether the old and new email match
     * @param accountExists       True is the email address is already associated with an account in the database
     * @param isUpdatingProfile   True if the user is updating their profile
     * @param isResettingPassword True if the user is resetting their password
     * @param isRegistering       True if the user is registering
     * @param isLoggingIn         True if the user is logging in
     * @return errored to main method
     */
    public boolean validateEmail(String email, boolean errored, Model model, String currentUserEmail, boolean accountExists, boolean isUpdatingProfile, boolean isResettingPassword, boolean isRegistering, boolean isLoggingIn) {
        if (formValidation.inputEmpty(email) || !formValidation.correctEmailAddressFormat(email)) {
            model.addAttribute("emailError", "Email address must be in the form 'jane@doe.nz'");
            model.addAttribute("emailClass", "is-invalid");
            errored = true;
        }
        if (email.trim().length() > ValidationLimits.MAX_EMAIL_LENGTH) {
            model.addAttribute("emailError", "Email cannot exceed 64 characters");
            model.addAttribute("emailClass", "is-invalid");
            errored = true;
        }
        if (isLoggingIn && !accountExists) {
            model.addAttribute("generalError", "The email address is unknown, or the password is invalid");
            model.addAttribute("emailClass", "is-invalid");
            model.addAttribute("passwordClass", "is-invalid");
            errored = true;
        }

        // Email uniqueness validation for registration
        // When updating profile, the new email can match the current email only
        if ((isRegistering && accountExists) || (isUpdatingProfile && accountExists && !email.equals(currentUserEmail))) {
            model.addAttribute("emailError", "This email address is already in use");
            model.addAttribute("emailClass", "is-invalid");
            errored = true;
        }
        return errored;
    }
}
