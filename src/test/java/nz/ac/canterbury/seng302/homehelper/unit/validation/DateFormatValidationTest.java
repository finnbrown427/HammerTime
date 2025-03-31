package nz.ac.canterbury.seng302.homehelper.unit.validation;

import nz.ac.canterbury.seng302.homehelper.validation.DateFormatValidation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.ui.Model;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;

public class DateFormatValidationTest {

    Model model;

    private DateFormatValidation dateFormatValidation;

    @BeforeEach
    public void setup() {
        model = Mockito.mock(Model.class);
        dateFormatValidation = new DateFormatValidation();
    }

    @Test
    public void validateDate_validDateStringEntered_returnsFalse () {
        String validDateString = "2030-12-01";
        boolean isInvalid = dateFormatValidation.isInvalidYYYYMMDDDate(validDateString, model);
        assertFalse(isInvalid);
    }

    @Test
    public void validateDate_validDateInFutureEntered_returnsFalse() {
        String validDateString = "2030-12-01";
        LocalDate parsedDueDate = LocalDate.parse(validDateString);
        boolean isInvalid = dateFormatValidation.isDateInPast(parsedDueDate, model);
        assertFalse(isInvalid);
    }

    @Test
    public void validateDate_invalidDateFormatEntered_returnsTrue() {
        String invalidDateString = "20-12-2031";
        boolean isInvalid = dateFormatValidation.isInvalidYYYYMMDDDate(invalidDateString, model);
        assertTrue(isInvalid);
        verify(model).addAttribute("dateClass", "is-invalid");
        verify(model).addAttribute("errorMessage", "Date is not in valid format, DD/MM/YYYY");
    }

    @Test
    public void validateDate_invalidDateFormatEnteredAsString_returnsTrue() {
        String invalidDateString = "not a date";
        boolean isInvalid = dateFormatValidation.isInvalidYYYYMMDDDate(invalidDateString, model);
        assertTrue(isInvalid);
        verify(model).addAttribute("dateClass", "is-invalid");
        verify(model).addAttribute("errorMessage", "Date is not in valid format, DD/MM/YYYY");
    }

    @Test
    public void validateDate_nullEntered_returnsFalse() {
        String invalidDateString = null;
        boolean isInvalid = dateFormatValidation.isInvalidYYYYMMDDDate(invalidDateString, model);
        assertFalse(isInvalid);
    }

    @Test
    public void validateDate_emptyString_returnsFalse() {
        String invalidDateString = "";
        boolean isInvalid = dateFormatValidation.isInvalidYYYYMMDDDate(invalidDateString, model);
        assertFalse(isInvalid);
    }

    @Test
    public void validateDate_dateInPast_returnsTrue() {
        String pastDateString = "2001-12-01";
        LocalDate parsedDueDate = LocalDate.parse(pastDateString);
        boolean isInvalid = dateFormatValidation.isDateInPast(parsedDueDate, model);
        assertTrue(isInvalid);
        verify(model).addAttribute("dateClass", "is-invalid");
        verify(model).addAttribute("errorMessage", "Due date must be in the future");
    }

}
