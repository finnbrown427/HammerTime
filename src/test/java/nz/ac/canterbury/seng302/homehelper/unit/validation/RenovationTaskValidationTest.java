package nz.ac.canterbury.seng302.homehelper.unit.validation;

import nz.ac.canterbury.seng302.homehelper.validation.RenovationDescriptionValidator;
import nz.ac.canterbury.seng302.homehelper.validation.RenovationNameValidator;
import nz.ac.canterbury.seng302.homehelper.validation.ValidationLimits;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.ui.Model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;

public class RenovationTaskValidationTest {
    Model model;
    private RenovationNameValidator renovationNameValidator;
    private RenovationDescriptionValidator renovationDescriptionValidator;


    @BeforeEach
    public void setup() {
        model = Mockito.mock(Model.class);
        renovationNameValidator = new RenovationNameValidator();
        renovationDescriptionValidator = new RenovationDescriptionValidator();
    }

    @Test
    public void validateTaskName_EmptyString_ReturnsErrored() {
        String taskName = "";
        boolean isInvalid = renovationNameValidator.isValidRenovationName(taskName, model, true, false, null, true);
        assertTrue(isInvalid);
        verify(model).addAttribute("nameError", "Task name cannot be empty and must only include letters, numbers, spaces, dots, hyphens or apostrophes");
        verify(model).addAttribute("nameClass", "is-invalid");
    }

    @Test
    public void validateTaskName_257Characters_ReturnsErrored() {
        String taskName = new String(new char[ValidationLimits.MAX_TASK_NAME_LENGTH + 1]).replace('\0', 'x');
        boolean isInvalid = renovationNameValidator.isValidRenovationName(taskName, model, true, false, null, true);
        assertTrue(isInvalid);
        verify(model).addAttribute("nameError", "Name cannot exceed 256 characters");
        verify(model).addAttribute("nameClass", "is-invalid");
    }

    @Test
    public void validateTaskName_256Characters_ReturnsValid() {
        String taskName = new String(new char[ValidationLimits.MAX_TASK_NAME_LENGTH]).replace('\0', 'x');
        boolean isInvalid = renovationNameValidator.isValidRenovationName(taskName, model, true, false, null, true);
        assertFalse(isInvalid);
    }

    @Test
    public void validateTaskName_BadChars_ReturnsErrored() {
        String taskName = "Task Name!@#";
        boolean isInvalid = renovationNameValidator.isValidRenovationName(taskName, model, true, false, null, true);
        assertTrue(isInvalid);
        verify(model).addAttribute("nameError", "Task name cannot be empty and must only include letters, numbers, spaces, dots, hyphens or apostrophes");
        verify(model).addAttribute("nameClass", "is-invalid");
    }

    @Test
    public void validateTaskName_GoodChars_ReturnsValid() {
        String taskName = "Task Name";
        boolean isInvalid = renovationNameValidator.isValidRenovationName(taskName, model, true, false, null, true);
        assertFalse(isInvalid);
    }

    @Test
    public void validateTaskDescription_EmptyString_ReturnsErrored() {
        String taskDescription = "";
        boolean isInvalid = renovationDescriptionValidator.isInvalidTaskDescription(taskDescription, model);
        assertTrue(isInvalid);
        verify(model).addAttribute("descriptionError", "Task description cannot be empty.");
        verify(model).addAttribute("descriptionClass", "is-invalid");
    }

    @Test
    public void validateTaskDescription_TooLong_ReturnsErrored() {
        String taskDescription = "a".repeat(ValidationLimits.MAX_DESCRIPTION_LENGTH + 1); // 513 characters
        boolean isInvalid = renovationDescriptionValidator.isInvalidTaskDescription(taskDescription, model);
        assertTrue(isInvalid);
        verify(model).addAttribute("descriptionError", "Task description must be 512 characters or less");
        verify(model).addAttribute("descriptionClass", "is-invalid");
    }

    @Test
    public void validateTaskDescription_GoodLength_ReturnsValid() {
        String taskDescription = "This is a valid task description.";
        boolean isInvalid = renovationDescriptionValidator.isInvalidTaskDescription(taskDescription, model);
        assertFalse(isInvalid);
        // no error messages should be added
        verify(model, Mockito.never()).addAttribute("descriptionError", "Task description cannot be empty.");
        verify(model, Mockito.never()).addAttribute("descriptionClass", "is-invalid");
    }

    @Test
    void isInvalidTaskDescription_WhenDescriptionContainsEmojis_ReturnsFalseAndDoesNotAddError() {
        String emojis = "🤪🤨🤓🥸🙂‍↔️";
        boolean result = renovationDescriptionValidator.isInvalidTaskDescription(emojis, model);

        assertFalse(result);
        Mockito.verifyNoInteractions(model);
    }

    @Test
    void isInvalidTaskDescription_WhenDescriptionContainsEmojisAndText_ReturnsFalseAndDoesNotAddError() {
        String emojisAndText = "Great task!😙🥶🥳️";
        boolean result = renovationDescriptionValidator.isInvalidTaskDescription(emojisAndText, model);

        assertFalse(result);
        Mockito.verifyNoInteractions(model);
    }

    @Test
    void isInvalidTaskDescription_WhenDescriptionContainsEmojisAndExceedsMaxLength_ReturnsTrueAndAddsError() {
        String emojis = "🤪".repeat(ValidationLimits.MAX_DESCRIPTION_LENGTH / 2 + 1);
        boolean result = renovationDescriptionValidator.isInvalidTaskDescription(emojis, model);

        assertTrue(result);
        verify(model).addAttribute("descriptionError", "Task description must be 512 characters or less");
        verify(model).addAttribute("descriptionClass", "is-invalid");
    }
}
