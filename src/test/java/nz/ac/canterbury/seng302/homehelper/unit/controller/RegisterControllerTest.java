package nz.ac.canterbury.seng302.homehelper.unit.controller;


import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.controller.AccountController;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;

import java.util.Collection;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class RegisterControllerTest {

    private AccountController accountController;
    private AuthenticationManager authenticationManager;
    private SecurityContext securityContext;
    private AccountService accountService;
    private Model model;
    private HttpServletRequest request;
    private String VALID_FIRST_NAME = "John";
    private String INVALID_CHARACTER_NAME = "Doe+Doe";
    private String LAST_NAME = "Doe";
    private String VALID_EMAIL = "john.doe@uclive.ac.nz";
    private String INVALID_EMAIL = "?!john.doeuclive.ac.nz";
    private String VALID_PASSWORD = "aA1!1111";
    private String DIFFERENT_PASSWORD = "1!aAaaaa";
    private String INVALID_PASSWORD = "password";
    private Authentication authentication;
    private String LONG_NAME = "BobBobBobBobBobBobBobBobBobBobBobBobBobBobBobBobBobBobBobBobBobBobBobBob";

    @BeforeEach
    void setUp() {
        accountService = Mockito.mock(AccountService.class);
        authenticationManager = Mockito.mock(AuthenticationManager.class);
        accountController = new AccountController(accountService, authenticationManager);
        securityContext = Mockito.mock(SecurityContext.class);
        model = Mockito.mock(Model.class);
        request = Mockito.mock(HttpServletRequest.class);
        authentication = Mockito.mock(Authentication.class);

    }

    @Test
    void testSubmitForm_validCredentialsEntered_redirectToProfilePageLoginSuccessful() {
        when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(authentication);
        String userDetails = accountController.submitRegistrationForm(request, VALID_FIRST_NAME, LAST_NAME, VALID_EMAIL, VALID_PASSWORD, VALID_PASSWORD, model);
        assertEquals("redirect:/confirmationPage", userDetails);
    }


    @Test
    void testSubmitForm_leaveFirstNameEmpty_returnRegistrationPageLoginUnsuccessful() {
        String userDetails = accountController.submitRegistrationForm(request, "", LAST_NAME, VALID_EMAIL, VALID_PASSWORD, VALID_PASSWORD, model);
        verify(model).addAttribute("firstNameError", "First name cannot be empty");
        verify(model).addAttribute("firstNameClass", "is-invalid");
        verify(model).addAttribute("firstName", "");
        verify(model).addAttribute("lastName", LAST_NAME);
        verify(model).addAttribute("emailAddress", VALID_EMAIL);
        assertEquals("registrationPage", userDetails);
    }

    @Test
    void testSubmitForm_invalidCharactersInFirstName_returnRegistrationPageLoginUnsuccessful() {
        String userDetails = accountController.submitRegistrationForm(request, INVALID_CHARACTER_NAME, LAST_NAME, VALID_EMAIL, VALID_PASSWORD, VALID_PASSWORD, model);
        verify(model).addAttribute("firstNameError", "First name must only include spaces, hyphens or apostrophes");
        verify(model).addAttribute("firstNameClass", "is-invalid");
        verify(model).addAttribute("firstName", INVALID_CHARACTER_NAME);
        verify(model).addAttribute("lastName", LAST_NAME);
        verify(model).addAttribute("emailAddress", VALID_EMAIL);
        assertEquals("registrationPage", userDetails);
    }

    @Test
    void testSubmitForm_firstNameTooLong_returnRegistrationPageLoginUnsuccessful() {
        String userDetails = accountController.submitRegistrationForm(request, LONG_NAME, LAST_NAME, VALID_EMAIL, VALID_PASSWORD, VALID_PASSWORD, model);
        verify(model).addAttribute("firstNameError", "First name must be 64 characters long or less");
        verify(model).addAttribute("firstNameClass", "is-invalid");
        verify(model).addAttribute("firstName", LONG_NAME);
        verify(model).addAttribute("lastName", LAST_NAME);
        verify(model).addAttribute("emailAddress", VALID_EMAIL);
        assertEquals("registrationPage", userDetails);
    }

    @Test
    void testSubmitForm_invalidCharactersInLastName_returnRegistrationPageLoginUnsuccessful() {
        String userDetails = accountController.submitRegistrationForm(request, VALID_FIRST_NAME, INVALID_CHARACTER_NAME, VALID_EMAIL, VALID_PASSWORD, VALID_PASSWORD, model);
        verify(model).addAttribute("lastNameError", "Last name must only include spaces, hyphens or apostrophes");
        verify(model).addAttribute("lastNameClass", "is-invalid");
        verify(model).addAttribute("firstName", VALID_FIRST_NAME);
        verify(model).addAttribute("lastName", INVALID_CHARACTER_NAME);
        verify(model).addAttribute("emailAddress", VALID_EMAIL);
        assertEquals("registrationPage", userDetails);
    }

    @Test
    void testSubmitForm_lastNameTooLong_returnRegistrationPageLoginUnsuccessful() {
        String userDetails = accountController.submitRegistrationForm(request, VALID_FIRST_NAME, LONG_NAME, VALID_EMAIL, VALID_PASSWORD, VALID_PASSWORD, model);
        verify(model).addAttribute("lastNameError", "Last name must be 64 characters long or less");
        verify(model).addAttribute("lastNameClass", "is-invalid");
        verify(model).addAttribute("firstName", VALID_FIRST_NAME);
        verify(model).addAttribute("lastName", LONG_NAME);
        verify(model).addAttribute("emailAddress", VALID_EMAIL);
        assertEquals("registrationPage", userDetails);
    }

    @Test
    void testSubmitForm_lastNameEmpty_returnProfilePage() {
        when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(authentication);
        String userDetails = accountController.submitRegistrationForm(request, VALID_FIRST_NAME, "", VALID_EMAIL, VALID_PASSWORD, VALID_PASSWORD, model);
        assertEquals("redirect:/confirmationPage", userDetails);
    }

    @Test
    void testSubmitForm_emailInputEmpty_returnRegistrationPageLoginUnsuccessful() {
        String userDetails = accountController.submitRegistrationForm(request, VALID_FIRST_NAME, LAST_NAME, "", VALID_PASSWORD, VALID_PASSWORD, model);
        verify(model, times(2)).addAttribute(eq("emailError"), eq("Email address must be in the form 'jane@doe.nz'"));
        verify(model, times(2)).addAttribute(eq("emailClass"), eq("is-invalid"));
        verify(model).addAttribute("firstName", VALID_FIRST_NAME);
        verify(model).addAttribute("lastName", LAST_NAME);
        verify(model).addAttribute("emailAddress", "");
        assertEquals("registrationPage", userDetails);
    }

    @Test
    void testSubmitForm_accountAlreadyExists_returnRegistrationPageLoginUnsuccessful() {
        when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(authentication);
        accountService.addAccount(new Account(VALID_FIRST_NAME, LAST_NAME, VALID_EMAIL, VALID_PASSWORD));
        when(accountService.accountExists(VALID_EMAIL)).thenReturn(true);
        String userDetails = accountController.submitRegistrationForm(request, VALID_FIRST_NAME, LAST_NAME, VALID_EMAIL, VALID_PASSWORD, VALID_PASSWORD, model);
        verify(model, times(2)).addAttribute(eq("emailError"),eq( "This email address is already in use"));
        verify(model, times(2)).addAttribute(eq("emailClass"), eq("is-invalid"));
        verify(model).addAttribute("firstName", VALID_FIRST_NAME);
        verify(model).addAttribute("lastName", LAST_NAME);
        verify(model).addAttribute("emailAddress", VALID_EMAIL);
        assertEquals("registrationPage", userDetails);
    }

    @Test
    void testSubmitForm_passwordAndConfirmPasswordDontMatch_returnRegistrationPageLoginUnsuccessful() {
        String userDetails = accountController.submitRegistrationForm(request, VALID_FIRST_NAME, LAST_NAME, VALID_EMAIL, VALID_PASSWORD, DIFFERENT_PASSWORD, model);
        verify(model).addAttribute("passwordError", "Passwords do not match");
        verify(model).addAttribute("passwordClass", "is-invalid");
        verify(model).addAttribute("confirmPasswordClass", "is-invalid");
        verify(model).addAttribute("firstName", VALID_FIRST_NAME);
        verify(model).addAttribute("lastName", LAST_NAME);
        verify(model).addAttribute("emailAddress", VALID_EMAIL);
        assertEquals("registrationPage", userDetails);
    }

    @Test
    void testSubmitForm_passwordWrongFormat_returnRegistrationPageLoginUnsuccessful() {
        String userDetails = accountController.submitRegistrationForm(request, VALID_FIRST_NAME, LAST_NAME, VALID_EMAIL, INVALID_PASSWORD, INVALID_PASSWORD, model);
        verify(model).addAttribute("passwordError", "Your password must be at least 8 characters long and include at least one uppercase letter, one lowercase letter, one number, and one special character.");
        verify(model).addAttribute("passwordClass", "is-invalid");
        verify(model).addAttribute("confirmPasswordClass", "is-invalid");
        verify(model).addAttribute("firstName", VALID_FIRST_NAME);
        verify(model).addAttribute("lastName", LAST_NAME);
        verify(model).addAttribute("emailAddress", VALID_EMAIL);
        assertEquals("registrationPage", userDetails);
    }

    @Test
    void testSubmitForm_emailInvalidFormat_returnRegistrationPageLoginUnsuccessful() {
        String userDetails = accountController.submitRegistrationForm(request, VALID_FIRST_NAME, LAST_NAME, INVALID_EMAIL, VALID_PASSWORD, VALID_PASSWORD, model);
        verify(model, times(2)).addAttribute(eq("emailError"), eq("Email address must be in the form 'jane@doe.nz'"));
        verify(model, times(2)).addAttribute(eq("emailClass"), eq("is-invalid"));
        verify(model).addAttribute("firstName", VALID_FIRST_NAME);
        verify(model).addAttribute("lastName", LAST_NAME);
        verify(model).addAttribute("emailAddress", INVALID_EMAIL);
        assertEquals("registrationPage", userDetails);
    }

    @Test
    void unconfirmedUser_UserRegisters_UserRedirectedToConfirmationPage() {
        Mockito.when(securityContext.getAuthentication()).thenReturn(authentication);
        Mockito.when(authentication.isAuthenticated()).thenReturn(true);
        Mockito.when(authentication.getAuthorities()).thenReturn((Collection) Collections.singletonList(new SimpleGrantedAuthority("ROLE_UNAUTHENTICATED")));

        SecurityContextHolder.setContext(securityContext);

        String viewName = accountController.confirmationPage();

        Assertions.assertEquals("confirmationPage", viewName);
    }

    @Test
    void unauthenticatedUser_UserTrysToNavigateToConfirmation_UserRedirectedToHomePage() {
        Mockito.when(securityContext.getAuthentication()).thenReturn(authentication);
        Mockito.when(authentication.isAuthenticated()).thenReturn(true);
        Mockito.when(authentication.getAuthorities()).thenReturn(Collections.singletonList(null));

        SecurityContextHolder.setContext(securityContext);

        String viewName = accountController.confirmationPage();

        Assertions.assertEquals("redirect:/home", viewName);
    }

    @Test
    void AuthenticatedConfirmedUser_UserTrysToNavigateToConfirmation_UserRedirectedToMainPage() {
        Mockito.when(securityContext.getAuthentication()).thenReturn(authentication);
        Mockito.when(authentication.isAuthenticated()).thenReturn(true);
        Mockito.when(authentication.getAuthorities()).thenReturn((Collection) Collections.singletonList(new SimpleGrantedAuthority("ROLE_AUTHENTICATED")));

        SecurityContextHolder.setContext(securityContext);

        String viewName = accountController.confirmationPage();

        Assertions.assertEquals("redirect:/main", viewName);
    }

    @Test
    void testTryGetLoginTemplate_loggedOutUser_UserRedirected() {
        Mockito.when(securityContext.getAuthentication()).thenReturn(authentication);
        Mockito.when(authentication.isAuthenticated()).thenReturn(false);
        Mockito.when(authentication.getAuthorities()).thenReturn(Collections.singletonList(null));

        SecurityContextHolder.setContext(securityContext);

        assertEquals("registrationPage", accountController.form());
    }

    @Test
    void testTryGetLoginTemplate_loggedInUser_UserRedirected() {
        Mockito.when(securityContext.getAuthentication()).thenReturn(authentication);
        Mockito.when(authentication.isAuthenticated()).thenReturn(true);
        Mockito.when(authentication.getAuthorities()).thenReturn((Collection) Collections.singletonList(new SimpleGrantedAuthority("ROLE_AUTHENTICATED")));

        SecurityContextHolder.setContext(securityContext);

        assertEquals("redirect:/main", accountController.form());
    }
}
