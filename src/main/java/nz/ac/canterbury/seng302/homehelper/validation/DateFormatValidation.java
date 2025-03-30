package nz.ac.canterbury.seng302.homehelper.validation;

import org.springframework.ui.Model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class DateFormatValidation {

    public String errorMessage = "Date is not in valid format, DD/MM/YYYY";
    public String datePattern = "yyyy-MM-dd";

    /**
     * HTML submits a datestring of the form YYYY-MM-DD
     * Validates Date Format is of form ""DD/MM/YYYY" and is able to parse to LocalDate
     * ChatGPT helped with this
     * @param model to pass error messages to the html
     * @param dateString due date as it is entered in the create task html
     * @return boolean false if the string conforms to formatting
     */
    public boolean isInvalidYYYYMMDDDate(String dateString, Model model) {
        String regex = "^\\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12][0-9]|3[01])$";
        if (dateString == null || dateString.isEmpty()) {
            return false;
        }
        if (!dateString.matches(regex)) {
            model.addAttribute("dateClass", "datepicker-invalid");
            model.addAttribute("errorMessage", "Date is not in valid format, DD/MM/YYYY");
            return true;
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(datePattern);

        // Try to parse the date to ensure it's a valid date
        try {
            LocalDate.parse(dateString, formatter);
            return false; // If parsing is successful, the date is valid
        } catch (DateTimeParseException e) {
            model.addAttribute("dateClass", "datepicker-invalid");
            model.addAttribute("errorMessage", "Date is not in valid format, DD/MM/YYYY");
            return true; // If parsing fails, the date is invalid (e.g., invalid day/month)
        }
    }

    /**
     * Checks if the task due date is in the past
     * Chat GPT helped here
     * @param model to pass error messages to the html
     * @param date task due date when a user creates or edits a task
     * @return true if the date is in the past
     */
    public boolean isDateInPast(LocalDate date, Model model) {
        if (date == null) {
            return false;
        }
        boolean isPastDate = date.isBefore(LocalDate.now());
        if (isPastDate) {
            model.addAttribute("dateClass", "is-invalid");
            model.addAttribute("errorMessage", "Due date must be in the future");
        }
        return date.isBefore(LocalDate.now());
    }
}
