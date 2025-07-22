package nz.ac.canterbury.seng302.homehelper.validation;

import nz.ac.canterbury.seng302.homehelper.entity.Account;
import org.springframework.ui.Model;

public class PasswordValidator {

    FormValidation formValidation = new FormValidation();


    /**
     * Password validation. password needs 8+ characters, 1 uppercase, 1 lowercase, 1 number, 1 special character
     *
     * @param password                  password needs 8+ characters, 1 uppercase, 1 lowercase, 1 number, 1 special character
     * @param confirmPassword           provided when registering or updating password only
     * @param model                     Model to pass parameters through to the html
     * @param account                   Account object to check if the password is valid for the account
     * @param errored                   Boolean to control flow when the incorrect information is entered
     * @param isUpdatingPassword        True if the user is updating their password
     * @param isLoggingIn               True if the user is logging in
     * @param accountExists             True if the account associated with that email already exists
     * @param isValidPasswordForAccount True if the user's current saved password matches their provided password
     * @param isRegistering             True if the user is registering a new account
     * @param isResettingPassword       True if the user is resetting their password
     * @return errored to main method
     */
    public boolean validatePassword(String password, String confirmPassword, Model model, Account account, boolean errored, boolean isUpdatingPassword, boolean isLoggingIn, boolean accountExists, boolean isValidPasswordForAccount, boolean isRegistering, boolean isResettingPassword) {
        // if old password doesn't match saved password
        if (errored && isUpdatingPassword) {
            model.addAttribute("oldPasswordError", "Your old password is incorrect");
            model.addAttribute("oldPasswordClass", "is-invalid");
        }
        if ((isUpdatingPassword || isRegistering || isResettingPassword) && !formValidation.samePasswords(password, confirmPassword)) {
            if (isUpdatingPassword) {
                model.addAttribute("confirmPasswordError", "The new passwords do not match");
            } else {
                model.addAttribute("confirmPasswordError", "Passwords do not match");
            }
            model.addAttribute("confirmPasswordClass", "is-invalid");
            errored = true;
        }
        if (!isLoggingIn && !formValidation.correctPasswordRequirements(password)) { // Matches regex in HTML, for source link, refer to HTML file
            model.addAttribute("passwordError", "Your password must be at least 8 characters long and include at least one uppercase letter, one lowercase letter, one number, and one special character.");
            model.addAttribute("passwordClass", "is-invalid");
            model.addAttribute("confirmPasswordClass", "is-invalid");
            errored = true;
        }
        if (isLoggingIn) {
            if (formValidation.inputEmpty(password) || !accountExists || !isValidPasswordForAccount) {
                model.addAttribute("generalError", "The email address is unknown, or the password is invalid");
                model.addAttribute("emailClass", "is-invalid");
                model.addAttribute("passwordClass", "is-invalid");
                errored = true;
            }
        }
        if (isResettingPassword || isUpdatingPassword) {
            if ((password.toLowerCase()).contains(account.getFName().toLowerCase())
                    || password.toLowerCase().contains(account.getLName().toLowerCase())
                    || password.toLowerCase().contains(account.getEmail().split("@")[0].toLowerCase())) {
                model.addAttribute("passwordError", "Your password must be at least 8 characters long and include at least one uppercase letter, one lowercase letter, one number, and one special character and not contain any details from your profile.");
                model.addAttribute("passwordClass", "is-invalid");
                model.addAttribute("confirmPasswordClass", "is-invalid");
                errored = true;
            }
        }
        if (password.length() > ValidationLimits.MAX_PASSWORD_LENGTH || confirmPassword.length() > ValidationLimits.MAX_PASSWORD_LENGTH) {
            model.addAttribute("passwordError", "Your password cannot be longer than 65 characters.");
            model.addAttribute("passwordClass", "is-invalid");
            errored = true;
        }
        return errored;
    }
}
