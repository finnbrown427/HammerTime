package nz.ac.canterbury.seng302.homehelper.validation;
import org.springframework.ui.Model;

import java.util.regex.Pattern;

public class PaymentValidator {
    private static final String NAME_REQUIREMENTS = "[\\p{L}\\p{So}\\s'-]*$";
    private static final String CARD_NUMBER_REQUIREMENTS = "\\d{13,19}";
    private static final String EXPIRY_DATE_REQUIREMENTS = "(0[1-9]|1[0-2])/[0-9]{2}";
    private static final String CVC_REQUIREMENTS = "\\d{3,4}";
    private static final int MIN_TOP_UP_REQUIREMENT = 5;
    private static final int MAX_TOP_UP_REQUIREMENT = 1000;

    /**
     * Validates the cardholder name provided by the user.
     * @param name The cardholder name to validate.
     * @param model The model to pass error messages back to the view.
     * @return true if the cardholder name is invalid, false otherwise.
     */
    public boolean isInvalidCardholderName(String name, Model model) {
        if (name == null || name.isEmpty() || !name.matches(NAME_REQUIREMENTS)) {
            model.addAttribute("cardholderNameError", "Please enter a valid name using letters, spaces, hyphens, or apostrophes.");
            return true;
        }
        if (name.length() > 128) {
            model.addAttribute("cardholderNameError", "Name must be 128 characters or less.");
            return true;
        }
        return false;
    }

    /**
     * Validates the cvc number provided by the user.
     * @param cvc The card number to validate.
     * @param model The model to pass error messages back to the view.
     * @return true if the cvc number is invalid, false otherwise.
     */
    public boolean isInvalidCVC(String cvc, Model model) {
        if (cvc == null || cvc.isEmpty() || !Pattern.matches(CVC_REQUIREMENTS, cvc)) {
            model.addAttribute("cvcError", "Please enter a valid CVC/CVV (3 or 4 digits).");
            return true;
        }
        return false;
    }

    /**
     * Validates the card number provided by the user.
     * @param cardNumber The card number to validate.
     * @param model The model to pass error messages back to the view.
     * @return true if the card number is invalid, false otherwise.
     */
    public boolean isInvalidCardNumber(String cardNumber, Model model) {
        if (cardNumber == null || cardNumber.isEmpty() || !Pattern.matches(CARD_NUMBER_REQUIREMENTS, cardNumber)) {
            model.addAttribute("cardNumberError", "Please enter a valid card number between 13 and 19 digits.");
            return true;
        }
        return false;
    }

    /**
     * Validates the expiry date provided by the user.
     * @param expiryDate The expiry date to validate.
     * @param model The model to pass error messages back to the view.
     * @return true if the expiry date is invalid, false otherwise.
     */
    public boolean isInvalidExpiryDate(String expiryDate, Model model) {
        // expiry date should be in MM/YY format and not expired
        if (expiryDate == null || expiryDate.isEmpty() || !Pattern.matches(EXPIRY_DATE_REQUIREMENTS, expiryDate) || isMonthExpired(expiryDate)) {
            model.addAttribute("expiryDateError", "Please enter a valid expiry date in MM/YY format and ensure it is not expired.");
            return true;
        }
        return false;
    }

    /**
     * Checks if the provided month is expired based on the current date.
     * @param month The month in MM/YY format to check.
     * @return true if the month is expired (or invalid), false otherwise.
     */
    public boolean isMonthExpired(String month) {
        java.util.Calendar now = java.util.Calendar.getInstance();
        int currentMonth = now.get(java.util.Calendar.MONTH) + 1; // Months are 0-based in Calendar
        int currentYear = now.get(java.util.Calendar.YEAR) % 100;

        String[] parts = month.split("/");
        if (parts.length != 2) {
            return true; // invalid format
        }
        int inputMonth = Integer.parseInt(parts[0]);
        int inputYear = Integer.parseInt(parts[1]);

        return (inputYear < currentYear) || (inputYear == currentYear && inputMonth < currentMonth); // month is expired, return true
    }

    public boolean isInvalidTopUpAmount(String amount, Model model) {
        if (amount == null || amount.isEmpty()) {
            model.addAttribute("topUpAmountError", "Please enter a whole number between $5 and $1000.");
            return true;
        }
        try {
            int value = Integer.parseInt(amount);
            if (value < MIN_TOP_UP_REQUIREMENT || value > MAX_TOP_UP_REQUIREMENT) {
                model.addAttribute("topUpAmountError", "Please enter a whole number between $5 and $1000.");
                return true;
            } else {
                return false; // valid top-up amount, whole number in valid range
            }
        } catch (NumberFormatException e) {
            model.addAttribute("topUpAmountError", "Please enter a whole number between $5 and $1000.");
            return true;
        }
    }
}
