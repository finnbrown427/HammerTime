package nz.ac.canterbury.seng302.homehelper.unit.validation;

import nz.ac.canterbury.seng302.homehelper.validation.RenovationDescriptionValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ui.Model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;


public class RenovationDescriptionValidationTest {
    RenovationDescriptionValidator renovationDescriptionValidator;
    private Model model;
    private static final int MAX_DESCRIPTION_LENGTH = 512;



    @BeforeEach
    void SetUp()
    {
        renovationDescriptionValidator = new RenovationDescriptionValidator();
        model = mock(Model.class);

    }

    @Test
    void isValidRenovationDescription_WhenDescriptionIsMaxLength_ReturnsFalseAndDoesNotAddError() {
        String longDescription = "a".repeat(MAX_DESCRIPTION_LENGTH);
        boolean result = renovationDescriptionValidator.isInvalidRenovationDescription(longDescription, model);

        assertFalse(result);
        verifyNoInteractions(model);
    }

    @Test
    void isValidRenovationDescription_WhenDescriptionIsOnlySpaces_ReturnsTrueAndDoesAddError() {
        String longDescription = "     ";
        boolean result = renovationDescriptionValidator.isInvalidRenovationDescription(longDescription, model);

        assertTrue(result);
        verify(model).addAttribute("descriptionError", "Renovation record description cannot be empty");
        verify(model).addAttribute("descriptionClass", "is-invalid");
    }

    @Test
    void isInvalidRenovationDescription_WhenDescriptionIsOnlySpacesAndLongerThanMaxLength_ReturnsTrueAndRaisesErrorToModel() {
        String longDescription = " ".repeat(MAX_DESCRIPTION_LENGTH + 1);
        boolean result = renovationDescriptionValidator.isInvalidRenovationDescription(longDescription, model);

        assertTrue(result);
        verify(model).addAttribute("descriptionError", "Renovation record description cannot be empty");
        verify(model).addAttribute("descriptionClass", "is-invalid");
    }

    @Test
    void isInvalidRenovationDescription_WhenDescriptionIsGreaterThanMaxLengthWithSpaces_ReturnsTrueAndAddsErrorToModel() {
        String descriptionLessThanMaxBy1 = "Renovating a room is an " +
                "exciting opportunity to transform a space into something more " +
                "functional, modern, or reflective of personal style. Whether " +
                "updating outdated features, improving energy efficiency, or " +
                "expanding usable space, careful planning is key. Choosing the " +
                "right materials, setting a realistic budget, and hiring reliable " +
                "professionals can greatly influence the outcome. A successful " +
                "renovation blends creativity, practicality, and attention to detail, " +
                "resulting in a space that adds value and comfort to your home.";
        boolean result = renovationDescriptionValidator.isInvalidRenovationDescription(descriptionLessThanMaxBy1, model);

        assertTrue(result);
        verify(model).addAttribute("descriptionError", "Renovation record description must be 512 characters or less");
        verify(model).addAttribute("descriptionClass", "is-invalid");
    }

    @Test
    void isValidRenovationDescription_WhenDescriptionIsLessThanMaxLengthWithSpaces_ReturnsFalseDoesNotRaiseError() {
        String descriptionLessThanMaxBy1 = "Renovating a room is an " +
                "exciting opportunity to transform a space into something more " +
                "functional, modern, or reflective of personal style. Whether " +
                "updating outdated features, improving energy efficiency, or " +
                "expanding usable space, careful planning is key. Choosing the " +
                "right materials, setting a realistic budget, and hiring reliable " +
                "professionals can greatly influence the outcome. A successful " +
                "renovation blends creativity, practicality, and attention to detail";
        boolean result = renovationDescriptionValidator.isInvalidRenovationDescription(descriptionLessThanMaxBy1, model);

        assertFalse(result);
        verifyNoInteractions(model);
    }


    @Test
    void isInvalidRenovationDescription_WhenDescriptionExceedsMaxLength_ReturnsTrueAndAddsErrorAttributes() {
        String longDescription = "a".repeat(MAX_DESCRIPTION_LENGTH + 1);
        boolean result = renovationDescriptionValidator.isInvalidRenovationDescription(longDescription, model);

        assertTrue(result);
        verify(model).addAttribute("descriptionError", "Renovation record description must be 512 characters or less");
        verify(model).addAttribute("descriptionClass", "is-invalid");
    }

    @Test
    void isInvalidRenovationDescription_WhenDescriptionContainsEmojis_ReturnsFalseAndDoesNotAddError() {
        String emojis = "🤪🤨🤓🥸🙂‍↔️";
        boolean result = renovationDescriptionValidator.isInvalidRenovationDescription(emojis, model);

        assertFalse(result);
        verifyNoInteractions(model);
    }

    @Test
    void isInvalidRenovationDescription_WhenDescriptionContainsEmojisAndText_ReturnsFalseAndDoesNotAddError() {
        String emojisAndText = "Great renovation!😙🥶🥳️";
        boolean result = renovationDescriptionValidator.isInvalidRenovationDescription(emojisAndText, model);

        assertFalse(result);
        verifyNoInteractions(model);
    }

    @Test
    void isInvalidRenovationDescription_WhenDescriptionContainsEmojisAndExceedsMaxLength_ReturnsTrueAndAddsError() {
        String emojis = "🤪".repeat(MAX_DESCRIPTION_LENGTH / 2 + 1);
        boolean result = renovationDescriptionValidator.isInvalidRenovationDescription(emojis, model);

        assertTrue(result);
        verify(model).addAttribute("descriptionError", "Renovation record description must be 512 characters or less");
        verify(model).addAttribute("descriptionClass", "is-invalid");
    }
}
