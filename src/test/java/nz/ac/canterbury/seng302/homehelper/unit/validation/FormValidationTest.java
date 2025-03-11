package nz.ac.canterbury.seng302.homehelper.unit.validation;
import nz.ac.canterbury.seng302.homehelper.validation.FormValidation;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
        boolean result = formValidation.nameNotTooLong(name);
        assertTrue(result);
    }

    @Test
    public void  formSubmitted_NameWith64CharsGiven_NameTooLongNotReturned() {
        FormValidation formValidation = new FormValidation();
        String name = "BobBobBobBobBobBobBobBobBobBobBobBobBobBobBobBobBobBobBobBobBobB"; // 64 characters
        boolean result = formValidation.nameNotTooLong(name);
        assertFalse(result);
    }

    @Test
    public void formSubmitted_NameWithLessThan64CharsGivenAndRequirementsMet_NameMeetsRequirementsReturned() {
        FormValidation formValidation = new FormValidation();
        String name = "Bob";
        boolean result = formValidation.correctNameRequirements(name);
        assertTrue(result);
    }

    @Test
    public void formSubmitted_EmailWithAccentGiven_EmailMeetsRequirementsReturned() {
        FormValidation formValidation = new FormValidation();
        String email = "bob@bòb.com";
        boolean result = formValidation.correctEmailAddressFormat(email);
        assertTrue(result);
    }

    @Test
    public void formSubmitted_EmptyEmailGiven_EmailMeetsRequirementsNotReturned() {
        FormValidation formValidation = new FormValidation();
        String email = "";
        boolean result = formValidation.correctEmailAddressFormat(email);
        assertFalse(result);
    }

    @Test
    public void formSubmitted_EmailWithNoPrefixGiven_EmailMeetsRequirementsNotReturned() {
        FormValidation formValidation = new FormValidation();
        String email = "@bob.com";
        boolean result = formValidation.correctEmailAddressFormat(email);
        assertFalse(result);
    }

    @Test
    public void formSubmitted_EmailWithNoSecondLevelDomainGiven_EmailMeetsRequirementsNotReturned() {
        FormValidation formValidation = new FormValidation();
        String email = "bob@.com";
        boolean result = formValidation.correctEmailAddressFormat(email);
        assertFalse(result);
    }

    @Test
    public void formSubmitted_EmailWithNoTopLevelDomainGiven_EmailMeetsRequirementsNotReturned() {
        FormValidation formValidation = new FormValidation();
        String email = "bob@bob";
        boolean result = formValidation.correctEmailAddressFormat(email);
        assertFalse(result);
    }

    @Test
    public void formSubmitted_EmailWithNoAtSymbolGiven_EmailMeetsRequirementsNotReturned() {
        FormValidation formValidation = new FormValidation();
        String email = "bob.com";
        boolean result = formValidation.correctEmailAddressFormat(email);
        assertFalse(result);
    }

    @Test
    public void formSubmitted_EmailMeetsRequirementsGiven_EmailMeetsRequirementsReturned() {
        FormValidation formValidation = new FormValidation();
        String email = "bob@bob.com";
        boolean result = formValidation.correctEmailAddressFormat(email);
        assertTrue(result);
    }

    @Test
    public void formSubmitted_EmailWithSpecialCharacterGiven_EmailMeetsRequirementsNotReturned() {
        FormValidation formValidation = new FormValidation();
        String email = "bob!@bob!.com";
        boolean result = formValidation.correctEmailAddressFormat(email);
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
    public void formSubmitted_PasswordsDontMatch_PasswordsMatchNotReturned() {
        FormValidation formValidation = new FormValidation();
        String password1 = "password1";
        String password2 = "password2";
        boolean result = formValidation.samePasswords(password1, password2);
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



}
