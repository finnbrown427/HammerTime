package nz.ac.canterbury.seng302.homehelper.unit.validation;
import nz.ac.canterbury.seng302.homehelper.validation.FormValidation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.context.annotation.Import;

import static org.junit.jupiter.api.Assertions.*;

@Import(FormValidation.class)
public class FormValidationTest {
    @Test
    public void formSubmitted_BlankInputGiven_TrueReturned() {
        FormValidation formValidation = new FormValidation();
        String input = "";
        boolean result = formValidation.inputEmpty(input);
        assertTrue(result);
    }

    @Test
    public void formSubmitted_NameWithAccentGiven_NameMeetsRequirementsReturned() {
        FormValidation formValidation = new FormValidation();
        String name = "Bòb";
        boolean result = formValidation.correctNameRequirements(name);
        assertTrue(result);
    }

    @Test
    public void formSubmitted_NameWithSpaceGiven_NameMeetsRequirementsReturned() {
        FormValidation formValidation = new FormValidation();
        String name = "Bob Smith";
        boolean result = formValidation.correctNameRequirements(name);
        assertTrue(result);
    }

    @Test
    public void formSubmitted_NameWithHyphenGiven_NameMeetsRequirementsReturned() {
        FormValidation formValidation = new FormValidation();
        String name = "Bob-Smith";
        boolean result = formValidation.correctNameRequirements(name);
        assertTrue(result);
    }

    @Test
    public void formSubmitted_NameWithApostropheGiven_NameMeetsRequirementsReturned() {
        FormValidation formValidation = new FormValidation();
        String name = "Bob's";
        boolean result = formValidation.correctNameRequirements(name);
        assertTrue(result);
    }

    @Test
    public void formSubmitted_NameWithSpecialCharacterGiven_NameMeetsRequirementsNotReturned() {
        FormValidation formValidation = new FormValidation();
        String name = "Bob!";
        boolean result = formValidation.correctNameRequirements(name);
        assertFalse(result);
    }

    @Test
    public void  formSubmitted_NameWith72CharsGiven_NameTooLongReturned() {
        FormValidation formValidation = new FormValidation();
        String name = "BobBobBobBobBobBobBobBobBobBobBobBobBobBobBobBobBobBobBobBobBobBobBobBob"; // 72 characters
        boolean result = formValidation.isTooLong(name);
        assertTrue(result);
    }

    @Test
    public void  formSubmitted_NameWith64CharsGiven_NameTooLongNotReturned() {
        FormValidation formValidation = new FormValidation();
        String name = "BobBobBobBobBobBobBobBobBobBobBobBobBobBobBobBobBobBobBobBobBobB"; // 64 characters
        boolean result = formValidation.isTooLong(name);
        assertFalse(result);
    }

    @Test
    public void formSubmitted_NameWithLessThan64CharsGivenAndRequirementsMet_NameMeetsRequirementsReturned() {
        FormValidation formValidation = new FormValidation();
        String name = "Bob";
        boolean result = formValidation.correctNameRequirements(name);
        assertTrue(result);
    }


    @ParameterizedTest
    @ValueSource(strings = {"bob@bob.com", "b@bob.com", "bob.bob@bob.com", "bòb@bob.com", "bòb@bòb.com", "bob.bob@bob.ac.nz", "bob_bob@bob.com", "bob+alias@bob.com", "b.o.b@bob.com"})
    public void formSubmitted_EmailMeetsRequirementsGiven_TrueReturned(String email) {
        FormValidation formValidation = new FormValidation();
        boolean result = formValidation.correctEmailAddressFormat(email);
        assertTrue(result);
    }

    @ParameterizedTest
    @ValueSource(strings = {"bob!@bob!.com","bob @bob.com"," bob@bob.com ", "", "bob..@bob.com", "bob@bob", "bob.com", "bob@.com", "@bob.com", "bob@b!ob.com", "bo#b@bob.com", "bo^b@bob.com" })
    public void formSubmitted_EmailDoesntMeetRequirementsGiven_FalseReturned(String email) {
        FormValidation formValidation = new FormValidation();
        boolean result = formValidation.correctEmailAddressFormat(email);
        assertFalse(result);
    }

    @Test
    public void formSubmitted_PasswordsDontMatch_PasswordsMatchNotReturned() {
        FormValidation formValidation = new FormValidation();
        String password1 = "password1";
        String password2 = "password2";
        boolean result = formValidation.samePasswords(password1, password2);
        assertFalse(result);
    }

    @Test
    public void formSubmitted_NoPasswordGiven_PasswordMeetsRequirementsNotReturned() {
        FormValidation formValidation = new FormValidation();
        String password = "";
        boolean result = formValidation.correctPasswordRequirements(password);
        assertFalse(result);
    }

    @Test
    public void formSubmitted_PasswordsDoMatch_PasswordsMatchReturned() {
        FormValidation formValidation = new FormValidation();
        String password1 = "password";
        String password2 = "password";
        boolean result = formValidation.samePasswords(password1, password2);
        assertTrue(result);
    }

    @Test
    public void formSubmitted_PasswordWithLessThan8CharsGiven_PasswordMeetsRequirementsNotReturned() {
        FormValidation formValidation = new FormValidation();
        String password = "pass";
        boolean result = formValidation.correctPasswordRequirements(password);
        assertFalse(result);
    }

    @Test
    public void formSubmittedPasswordWith8Chars1LowerCaseGivenButNoUpperCaseNoSpecialCharNoNumberGiven_PasswordMeetsRequirementsNotReturned() {
        FormValidation formValidation = new FormValidation();
        String password = "password";
        boolean result = formValidation.correctPasswordRequirements(password);
        assertFalse(result);
    }

    @Test
    public void formSubmitted_PasswordWith8Chars1Lowercase1NumGivenButNoUpperCaseNoSpecialCharGiven_PasswordMeetsRequirementsNotReturned() {
        FormValidation formValidation = new FormValidation();
        String password = "password1";
        boolean result = formValidation.correctPasswordRequirements(password);
        assertFalse(result);
    }

    @Test
    public void formSubmitted_PasswordWith8Chars1Uppercase1Lowercase1NumGivenButNoSpecialCharGiven_PasswordMeetsRequirementsNotReturned() {
        FormValidation formValidation = new FormValidation();
        String password = "Password1";
        boolean result = formValidation.correctPasswordRequirements(password);
        assertFalse(result);
    }

    @Test
    public void formSubmitted_PasswordWith8Chars1UpperCase1Num1Lowercase1SpecialGiven_PasswordMeetsRequirementsReturned() {
        FormValidation formValidation = new FormValidation();
        String password = "Password1!";
        boolean result = formValidation.correctPasswordRequirements(password);
        assertTrue(result);
    }

    @ParameterizedTest
    @CsvSource({
            "username-valid, true",
            "another_one, true",
            "5346756348, true",
            "^*&$^%((*&, false",
            "üñîçødë, true",
            "über-mensch, true",
            "élève123, true",
            "macronü, true",
            "naïve_user, true",
            "façade-42, true",
            "^*&$^%((*&, false",
            "günter, true",
            "françois_2, true",
            "lùcid, true",
            "müller, true",
            "bàrt, true",
            "joël, true",
            "piñata, true",
            "smörgås, true",
            "crème-brûlée, true",
            "12345, true",
            "valid_user-1, true",
            "invalid$user, false",
            "hello world, false",
            "@username, false",
            "bad!char, false",
            "spaces here, false"
    })
    public void inputUsernameToCheckRegex_manyInputsTried_returnsRequiredBoolean(String input, boolean expected) {
        FormValidation formValidation = new FormValidation();
        boolean result = formValidation.correctUsernameRequirements(input);
        assertEquals(expected, result);
    }

    @ParameterizedTest
    @CsvSource({
            "12, true",
            "f, true",
            "ffff, false",
            "ccc, false"
    })
    public void shortUsername_manyInputsTried_returnsRequiredBoolean(String input, boolean expected) {
        FormValidation formValidation = new FormValidation();
        boolean result = formValidation.usernameIsTooShort(input);
        assertEquals(expected, result);
    }

    @ParameterizedTest
    @CsvSource({
            "HTYeXYvXbKE8MxZ7VJwyeX5D5EU3NZpY, false", //32 chars long
            "HTYeXYvXbKE8MxZ7VJwyeX5D5EU3NZpYt, true", // 33 chars long
            "ffff, false",
            "ccc, false"
    })
    public void longUsername_manyInputsTried_returnsRequiredBoolean(String input, boolean expected) {
        FormValidation formValidation = new FormValidation();
        boolean result = formValidation.usernameIsTooLong(input);
        assertEquals(expected, result);
    }



}
