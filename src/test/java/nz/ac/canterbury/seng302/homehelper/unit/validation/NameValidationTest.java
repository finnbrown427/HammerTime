package nz.ac.canterbury.seng302.homehelper.unit.validation;

import nz.ac.canterbury.seng302.homehelper.validation.NameValidator;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.ui.Model;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;

public class NameValidationTest {

   private final NameValidator nameValidator = new NameValidator();
   private final Model model = Mockito.mock(Model.class);
   private boolean error = false;
   private boolean isNotUniqueUsername = false;

   @Test
   public void usernameValidation_NameIsNull_ReturnsTrue() {
       String username = null;
       boolean result = nameValidator.isInvalidUsername(username, model, error, isNotUniqueUsername);
       assertTrue(result);
       verify(model).addAttribute("usernameError", "Username cannot be empty");
       verify(model).addAttribute("usernameClass", "is-invalid");
   }

   @Test
   public void usernameValidation_NameIsEmptyString_ReturnsTrue() {
       String username = "";
       boolean result = nameValidator.isInvalidUsername(username, model, error, isNotUniqueUsername);
       assertTrue(result);
       verify(model).addAttribute("usernameError", "Username cannot be empty");
       verify(model).addAttribute("usernameClass", "is-invalid");
   }

    @Test
    public void usernameValidation_NameHasInvalidCharacters_ReturnsTrue() {
        String username = "$%^&";
        boolean result = nameValidator.isInvalidUsername(username, model, error, isNotUniqueUsername);
        assertTrue(result);
        verify(model).addAttribute("usernameError", "Username must only include letters, numbers, hyphens or underscores.");
        verify(model).addAttribute("usernameClass", "is-invalid");
    }

    @Test
    public void usernameValidation_NameIsTooShort_ReturnsTrue() {
        String username = "gh";
        boolean result = nameValidator.isInvalidUsername(username, model, error, isNotUniqueUsername);
        assertTrue(result);
        verify(model).addAttribute("usernameError", "Please enter a username between 3 and 32 characters");
        verify(model).addAttribute("usernameClass", "is-invalid");
    }

    @Test
    public void usernameValidation_NameIsTooLong_ReturnsTrue() {
        String username = "ghfgksjfdhgkjhfdkgjhfdskjhgkjsfdhgjksdfhgkjdfhgkjh";
        boolean result = nameValidator.isInvalidUsername(username, model, error, isNotUniqueUsername);
        assertTrue(result);
        verify(model).addAttribute("usernameError", "Please enter a username between 3 and 32 characters");
        verify(model).addAttribute("usernameClass", "is-invalid");
    }

    @Test
    public void usernameValidation_NameIsTooShortAndHasInvalidCharacters_ReturnsTrue() {
        String username = "^&";
        boolean result = nameValidator.isInvalidUsername(username, model, error, isNotUniqueUsername);
        assertTrue(result);
        verify(model).addAttribute("usernameError", "Username must only include letters, numbers, hyphens or underscores.");
        verify(model).addAttribute("usernameClass", "is-invalid");
    }

    @Test
    public void usernameValidation_NameIsNotUnique_ReturnsTrue() {
        String username = "notunique";
        boolean result = nameValidator.isInvalidUsername(username, model, error, isNotUniqueUsername=true);
        assertTrue(result);
        verify(model).addAttribute("usernameError", "Usernames must be unique");
        verify(model).addAttribute("usernameClass", "is-invalid");
    }

    @Test
    public void usernameValidation_ValidUsername_ReturnsFalse() {
        String username = "unique";
        boolean result = nameValidator.isInvalidUsername(username, model, error, isNotUniqueUsername);
        assertFalse(result);
    }

    @Test
    public void usernameValidation_erroredIsAlreadyTrue_ReturnsTrue() {
       String username = "unique";
       boolean result = nameValidator.isInvalidUsername(username, model, error=true, isNotUniqueUsername);
       assertTrue(result);
    }



}
