package nz.ac.canterbury.seng302.homehelper.validation;


/**
 * Class to validate user input from a form in Home Helper.
 */
public class FormValidation {

    private static final String NAME_REQUIREMENTS = "[\\p{L}\\p{So}\\s'-]*$";
    private static final String EMAIL_REQUIREMENTS = "^[\\p{Ll}0-9_+&*-]+(?:\\.[\\p{Ll}0-9_+&*-]+)*@" +
                    "(?:[\\p{Ll}0-9-]+\\.)+[a-zA-Z]{2,7}$";
    private static final String PASSWORD_REQUIREMENTS = "^(?=.*\\p{Ll})(?=.*\\p{Lu})(?=.*\\d)(?=.*[~`!@#$%^&*()_\\-+=\\[\\]{}|\\\\:;\"'<,>.?/]).{8,}$";
    private static final String TAG_REQUIREMENTS = "^(?=(?:.*[\\p{L}\\p{So}]){2,}).+$";
    private static final String USERNAME_REQUIREMENTS = "^[\\p{L}\\p{N}_-]+$";

    /**
     * Checks if the input is empty.
     * @param input the input to check
     * @return true if the input is empty, false otherwise
     */
    public boolean inputEmpty(String input) {
        return input.isEmpty();
    }

    /**
     * Checks if the name meets the specified requirements from the PO.
     * @param name the name to check
     * @return true if the name meets the requirements, false otherwise
     */
    public boolean correctNameRequirements(String name) {
        return name.matches(NAME_REQUIREMENTS);
    }

    /**
     * Checks if the username meets the specified requirements from the PO.
     * @param username the name to check
     * @return true if the name meets the requirements, false otherwise
     */
    public boolean correctUsernameRequirements(String username) {
        return username.matches(USERNAME_REQUIREMENTS);
    }

    /**
     * Checks if the name is too long.
     * @param name the name to check
     * @return true if the name is too long, false otherwise
     */
    public boolean usernameIsTooLong(String name) {
        return name.length() > ValidationLimits.MAX_USERNAME_LENGTH;
    }

    /**
     * Checks if the name is too long.
     * @param name the name to check
     * @return true if the name is too long, false otherwise
     */
    public boolean usernameIsTooShort(String name) {
        return name.length() < ValidationLimits.MIN_USERNAME_LENGTH;
    }

    /**
     * Checks if the email address meets the specified requirements from the PO.
     * @param email the email address to check
     * @return true if the email address meets the requirements, false otherwise
     */
    public boolean correctEmailAddressFormat(String email) {
        return email.matches(EMAIL_REQUIREMENTS);
    }

    /**
     * Checks if the password meets the specified requirements from the PO.
     * @param password the password to check
     * @return true if the password meets the requirements, false otherwise
     */
    public boolean correctPasswordRequirements(String password) {
        return password.matches(PASSWORD_REQUIREMENTS);
    }

    /**
     * Checks if the two passwords are the same.
     * @param password1 the first password
     * @param password2 the second password
     * @return true if the passwords are the same, false otherwise
     */
    public boolean samePasswords(String password1, String password2) {
        return password1.equals(password2);
    }

    /**
     * Checks if the name is too long.
     * @param name the name to check
     * @return true if the name is too long, false otherwise
     */
    public boolean isTooLong(String name) {
        return name.length() > ValidationLimits.MAX_ACCOUNT_NAME_LENGTH;
    }

    /**
     * Checks if the tag address meets the specified requirements from the PO.
     * @param tag the name of the tag to check
     * @return true if the tag meets the requirements, false otherwise
     */
    public boolean correctTagRequirements(String tag) {
        return tag.matches(TAG_REQUIREMENTS);
    }
}
