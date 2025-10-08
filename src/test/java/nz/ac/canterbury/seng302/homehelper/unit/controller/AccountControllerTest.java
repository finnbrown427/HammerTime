package nz.ac.canterbury.seng302.homehelper.unit.controller;

import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import nz.ac.canterbury.seng302.homehelper.controller.AccountController;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.service.*;
import nz.ac.canterbury.seng302.homehelper.validation.EmailValidator;
import nz.ac.canterbury.seng302.homehelper.validation.PasswordValidator;
import nz.ac.canterbury.seng302.homehelper.validation.ValidationLimits;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.ui.Model;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.times;


public class AccountControllerTest {

    private AccountController accountController;
    private AuthenticationManager authenticationManager;
    private AccountService accountService;
    private TransactionService transactionService;
    private Model model;
    private Authentication authentication;
    private RedirectAttributes redirectAttributes;
    private EmailService emailService;
    private PasswordValidator passwordValidator;
    private PaginationService paginationService;

    private SecurityContext securityContext;
    private HttpServletRequest request;
    private HttpSession session;
    private Account account;
    public ArgumentCaptor<Account> captor = ArgumentCaptor.forClass(Account.class);
    private static final String VALID_FIRST_NAME = "John";
    private static final String INVALID_CHARACTER_NAME = "Doe+Doe";
    private static final String LAST_NAME = "Doe";
    private static final String VALID_EMAIL = "john.doe@uclive.ac.nz";
    private static final String VALID_PASSWORD = "aA1!1111";
    private static final String INVALID_PASSWORD = "password";
    private static final String LONG_NAME = "BobBobBobBobBobBobBobBobBobBobBobBobBobBobBobBobBobBobBobBobBobBobBobBob";

    private static final String VALID_STREET_ADDRESS = "12 ilam road";
    private static final String INVALID_STREET_ADDRESS = "12 ilam road!!";
    private static final String VALID_SUBURB = "Redwood";
    private static final String INVALID_SUBURB = "!!!!!!";
    private static final String VALID_CITY = "Christchurch";
    private static final String INVALID_CITY = "Christ!church";
    private static final String VALID_COUNTRY = "New York";
    private static final String INVALID_COUNTRY = "New York!!!";
    private static final String VALID_POSTCODE = "123 West";
    private static final String INVALID_POSTCODE = "1 23 West!!!";
    private static final String USERNAME = "spikyhair";

    private AuthenticationService authenticationService;

    @BeforeEach
    void setUp() {
        accountService = Mockito.mock(AccountService.class);
        accountService.addAccount(new Account("jane@email.com", "Jane", "Doe", "P@ssword123", USERNAME));
        AddressService addressService = Mockito.mock(AddressService.class);
        StreamService streamService = Mockito.mock(StreamService.class);
        authenticationManager = Mockito.mock(AuthenticationManager.class);
        transactionService = Mockito.mock(TransactionService.class);
        paginationService = Mockito.mock(PaginationService.class);
        emailService = Mockito.mock(EmailService.class);
        model = Mockito.mock(Model.class);
        session = Mockito.mock(HttpSession.class);
        redirectAttributes = Mockito.mock(RedirectAttributes.class);
        passwordValidator = Mockito.mock(PasswordValidator.class);
        accountController = new AccountController(accountService, authenticationManager, emailService, addressService, streamService, transactionService, paginationService);
        ReflectionTestUtils.setField(accountController, "appBaseUrl", "http://localhost:8080"); // As we aren't running the controller as @autowired, spring doesn't inject variable from app.properties, we have to inject the appBaseUrl manually

        request = Mockito.mock(HttpServletRequest.class);
        authentication = Mockito.mock(Authentication.class);
        securityContext = Mockito.mock(SecurityContext.class);
        SecurityContextHolder.setContext(securityContext);
        account = Mockito.mock(Account.class);
        authenticationService = Mockito.mock(AuthenticationService.class);

        ReflectionTestUtils.setField(
                accountController, "authenticationService", authenticationService);
    }

    @Test
    void testLoginTemplate() {
        Mockito.when(securityContext.getAuthentication()).thenReturn(authentication);
        Mockito.when(authentication.isAuthenticated()).thenReturn(false);
        Mockito.when(authentication.getAuthorities()).thenReturn(Collections.singletonList(null));

        SecurityContextHolder.setContext(securityContext);

        assertEquals("loginPage", accountController.getLoginTemplate(null, null, null));
    }


    @Test
    void testSubmitForm_blankEmailEntered_returnLoginPageUnsuccessful() {
        String userDetails = accountController.submitLoginForm(request, "", "", model);
        verify(model).addAttribute("emailError", "Email address must be in the form 'jane@doe.nz'");
        verify(model, times(2)).addAttribute("emailClass", "is-invalid");
        assertEquals("loginPage", userDetails);
    }

    @Test
    void testSubmitForm_invalidEmailEntered_returnLoginPageUnsuccessful() {
        String userDetails = accountController.submitLoginForm(request, "a!bad?email@blah.test", "S0meVal!dPassword", model);
        verify(model).addAttribute("emailError", "Email address must be in the form 'jane@doe.nz'");
        verify(model, times(2)).addAttribute("emailClass", "is-invalid");
        assertEquals("loginPage", userDetails);
    }

    @Test
    void testSubmitForm_nonExistentEmailEntered_returnLoginPageUnsuccessful() {
        String userDetails = accountController.submitLoginForm(request, "aGoodButNonExistent@email.com", "S0meVal!dPassword", model);
        verify(model).addAttribute("generalError", "The email address is unknown, or the password is invalid");
        verify(model).addAttribute("emailClass", "is-invalid");
        verify(model).addAttribute("passwordClass", "is-invalid");
        assertEquals("loginPage", userDetails);
    }

    @Test
    void testSubmitForm_incorrectPasswordEmailEntered_returnLoginPageUnsuccessful() {
        String userDetails = accountController.submitLoginForm(request, "jane@email.com", "WrongPassword", model); // jane@email.com is an existing account, but the password is incorrect
        verify(model).addAttribute("generalError", "The email address is unknown, or the password is invalid");
        verify(model).addAttribute("emailClass", "is-invalid");
        verify(model).addAttribute("passwordClass", "is-invalid");
        assertEquals("loginPage", userDetails);
    }

    @Test
    void userRegistered_AllValidDetailsProvided_HtmlReflectsDetails() {
        Mockito.when(account.getFName()).thenReturn("John");
        Mockito.when(account.getLName()).thenReturn("Doe");
        Mockito.when(account.getEmail()).thenReturn("john.doe@example.com");
        Mockito.when(account.getCreatedTimestamp()).thenReturn(LocalDate.of(2025, 1, 1));

        Mockito.when(accountService.getAccountById(1L)).thenReturn(account);

        Mockito.when(securityContext.getAuthentication()).thenReturn(authentication);
        Mockito.when(authentication.isAuthenticated()).thenReturn(true);
        Mockito.when(authentication.getAuthorities()).thenReturn((Collection) Collections.singletonList(new SimpleGrantedAuthority("ROLE_CONFIRMED")));

        Mockito.when(authentication.getName()).thenReturn("john.doe@example.com");
        Mockito.when(accountService.getAccountByEmail("john.doe@example.com")).thenReturn(account);

        when(authenticationService.checkUserAuthAndRole(authentication, "ROLE_UNCONFIRMED")).thenReturn(false);
        when(authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")).thenReturn(true);

        SecurityContextHolder.setContext(securityContext);

        String viewName = accountController.profilePage(1, 6, "profile", 1, null, null, null,  session,  model);

        Assertions.assertEquals("profilePage", viewName);
        Mockito.verify(model).addAttribute("account", account);
    }

    @Test
    void userRegistered_NoLastName_HtmlReflectsDetails() {
        Mockito.when(account.getFName()).thenReturn("John");
        Mockito.when(account.getLName()).thenReturn(null);
        Mockito.when(account.getEmail()).thenReturn("john.doe@example.com");
        Mockito.when(account.getCreatedTimestamp()).thenReturn(LocalDate.of(2025, 1, 1));

        Mockito.when(accountService.getAccountById(1L)).thenReturn(account);

        Mockito.when(securityContext.getAuthentication()).thenReturn(authentication);
        Mockito.when(authentication.isAuthenticated()).thenReturn(true);
        Mockito.when(authentication.getAuthorities()).thenReturn((Collection) Collections.singletonList(new SimpleGrantedAuthority("ROLE_CONFIRMED"))); // Assume logged in

        Mockito.when(authentication.getName()).thenReturn("john.doe@example.com");
        Mockito.when(accountService.getAccountByEmail("john.doe@example.com")).thenReturn(account);

        when(authenticationService.checkUserAuthAndRole(authentication, "ROLE_UNCONFIRMED")).thenReturn(false);
        when(authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")).thenReturn(true);

        SecurityContextHolder.setContext(securityContext);

        String viewName = accountController.profilePage(1, 6, "profile", 1, null, null, null,  session,  model);

        Assertions.assertEquals("profilePage", viewName);
        Mockito.verify(model).addAttribute("account", account);
    }

    @Test
    void userRegistered_AccentedText_HtmlReflectsDetails() {
        Mockito.when(account.getFName()).thenReturn("Jòhn");
        Mockito.when(account.getLName()).thenReturn(null);
        Mockito.when(account.getEmail()).thenReturn("jòhn.doe@example.com");
        Mockito.when(account.getCreatedTimestamp()).thenReturn(LocalDate.of(2025, 1, 1));

        Mockito.when(accountService.getAccountById(1L)).thenReturn(account);

        Mockito.when(securityContext.getAuthentication()).thenReturn(authentication);
        Mockito.when(authentication.isAuthenticated()).thenReturn(true);
        Mockito.when(authentication.getAuthorities()).thenReturn((Collection) Collections.singletonList(new SimpleGrantedAuthority("ROLE_CONFIRMED")));

        Mockito.when(authentication.getName()).thenReturn("john.doe@example.com");
        Mockito.when(accountService.getAccountByEmail("john.doe@example.com")).thenReturn(account);

        when(authenticationService.checkUserAuthAndRole(authentication, "ROLE_UNCONFIRMED")).thenReturn(false);
        when(authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")).thenReturn(true);

        SecurityContextHolder.setContext(securityContext);

        String viewName = accountController.profilePage(1, 6, "profile", 1, null, null, null,  session,  model);

        Assertions.assertEquals("profilePage", viewName);
        Mockito.verify(model).addAttribute("account", account);
    }

    @Test
    void noUserProvided_profileNavigatedTo_HtmlReflectsDetails() {
        Mockito.when(accountService.getAccountById(1L)).thenReturn(account);

        Mockito.when(securityContext.getAuthentication()).thenReturn(authentication);
        Mockito.when(authentication.isAuthenticated()).thenReturn(true);
        Mockito.when(authentication.getAuthorities()).thenReturn((Collection) Collections.singletonList(new SimpleGrantedAuthority("ROLE_CONFIRMED")));

        Mockito.when(authentication.getName()).thenReturn("john.doe@example.com");
        Mockito.when(accountService.getAccountByEmail("john.doe@example.com")).thenReturn(account);
        when(authenticationService.checkUserAuthAndRole(authentication, "ROLE_UNCONFIRMED")).thenReturn(false);
        when(authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")).thenReturn(true);

        SecurityContextHolder.setContext(securityContext);

        String viewName = accountController.profilePage(1, 6, "profile", 1, null, null, null,  session,  model);

        Assertions.assertEquals("profilePage", viewName);
        Mockito.verify(model).addAttribute("account", account);
    }

    @Test
    void userNotAuthenticated_NavigatesToProfilePage_NotAllowed() {
        Mockito.when(securityContext.getAuthentication()).thenReturn(authentication);
        Mockito.when(authentication.isAuthenticated()).thenReturn(false);

        SecurityContextHolder.setContext(securityContext);

        String viewName = accountController.profilePage(1, 6, "profile", 1, null, null, null,  session,  model);

        Assertions.assertEquals("redirect:/login", viewName);
        Mockito.verify(model, Mockito.never()).addAttribute(Mockito.anyString(), Mockito.any());
    }

    @Test
    void userAuthenticationDoesNotExist_NavigatesToProfilePage_NotAllowed() {
        Mockito.when(securityContext.getAuthentication()).thenReturn(null);

        SecurityContextHolder.setContext(securityContext);

        String viewName = accountController.profilePage(1, 6, "profile", 1, null, null, null,  session,  model);

        Assertions.assertEquals("redirect:/login", viewName);
        Mockito.verify(model, Mockito.never()).addAttribute(Mockito.anyString(), Mockito.any());
    }

    @Test
    void testSubmitForm_validCredentialsEntered_redirectToConfirmationPageAndStartTimeout() {
        when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(authentication);
        when(accountService.addAccount(any(Account.class))).thenReturn(1L);

        String userDetails = accountController.submitRegistrationForm(request, VALID_FIRST_NAME, LAST_NAME, VALID_EMAIL, VALID_PASSWORD, VALID_PASSWORD, VALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, USERNAME, model);

        assertEquals("redirect:/confirmation", userDetails);
        SecurityContextHolder.setContext(securityContext);
        verify(accountService, times(1)).verificationTimeoutStart(eq(1L), eq(600)); // Ensure the ID is correctly passed
    }



    @Test
    void testSubmitForm_leaveFirstNameEmpty_returnRegistrationPageLoginUnsuccessful() {
        String userDetails = accountController.submitRegistrationForm(request, "", LAST_NAME, VALID_EMAIL, VALID_PASSWORD, VALID_PASSWORD,VALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, USERNAME, model);
        verify(model).addAttribute("firstNameError", "First name cannot be empty");
        verify(model).addAttribute("firstNameClass", "is-invalid");
        verify(model).addAttribute("firstName", "");
        verify(model).addAttribute("lastName", LAST_NAME);
        verify(model).addAttribute("username", VALID_EMAIL);
        verify(model).addAttribute("streetAddress", VALID_STREET_ADDRESS);
        verify(model).addAttribute("suburb", VALID_SUBURB);
        verify(model).addAttribute("city", VALID_CITY);
        verify(model).addAttribute("country", VALID_COUNTRY);
        verify(model).addAttribute("postcode", VALID_POSTCODE);
        assertEquals("registrationPage", userDetails);
    }

    @Test
    void testSubmitForm_invalidCharactersInFirstName_returnRegistrationPageLoginUnsuccessful() {
        String userDetails = accountController.submitRegistrationForm(request, INVALID_CHARACTER_NAME, LAST_NAME, VALID_EMAIL, VALID_PASSWORD, VALID_PASSWORD,VALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, USERNAME, model);
        verify(model).addAttribute("firstNameError", "First name must only include letters, spaces, hyphens or apostrophes");
        verify(model).addAttribute("firstNameClass", "is-invalid");
        verify(model).addAttribute("firstName", INVALID_CHARACTER_NAME);
        verify(model).addAttribute("lastName", LAST_NAME);
        verify(model).addAttribute("username", VALID_EMAIL);
        verify(model).addAttribute("streetAddress", VALID_STREET_ADDRESS);
        verify(model).addAttribute("suburb", VALID_SUBURB);
        verify(model).addAttribute("city", VALID_CITY);
        verify(model).addAttribute("country", VALID_COUNTRY);
        verify(model).addAttribute("postcode", VALID_POSTCODE);
        assertEquals("registrationPage", userDetails);
    }

    @Test
    void testSubmitForm_invalidEmojiInFirstName_returnRegistrationPageLoginUnsuccessful() {
        String userDetails = accountController.submitRegistrationForm(request, "hidden😀emoji", LAST_NAME, VALID_EMAIL, VALID_PASSWORD, VALID_PASSWORD,VALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, USERNAME, model);
        verify(model).addAttribute("firstNameError", "First name must only include letters, spaces, hyphens or apostrophes");
        verify(model).addAttribute("firstNameClass", "is-invalid");
        verify(model).addAttribute("firstName", "hidden😀emoji");
        verify(model).addAttribute("lastName", LAST_NAME);
        verify(model).addAttribute("username", VALID_EMAIL);
        verify(model).addAttribute("streetAddress", VALID_STREET_ADDRESS);
        verify(model).addAttribute("suburb", VALID_SUBURB);
        verify(model).addAttribute("city", VALID_CITY);
        verify(model).addAttribute("country", VALID_COUNTRY);
        verify(model).addAttribute("postcode", VALID_POSTCODE);
        assertEquals("registrationPage", userDetails);
    }

    @Test
    void testSubmitForm_firstNameTooLong_returnRegistrationPageLoginUnsuccessful() {
        String userDetails = accountController.submitRegistrationForm(request, LONG_NAME, LAST_NAME, VALID_EMAIL, VALID_PASSWORD, VALID_PASSWORD,VALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, USERNAME, model);
        verify(model).addAttribute("firstNameError", "First name must be 64 characters long or less");
        verify(model).addAttribute("firstNameClass", "is-invalid");
        verify(model).addAttribute("firstName", LONG_NAME);
        verify(model).addAttribute("lastName", LAST_NAME);
        verify(model).addAttribute("username", VALID_EMAIL);
        verify(model).addAttribute("streetAddress", VALID_STREET_ADDRESS);
        verify(model).addAttribute("suburb", VALID_SUBURB);
        verify(model).addAttribute("city", VALID_CITY);
        verify(model).addAttribute("country", VALID_COUNTRY);
        verify(model).addAttribute("postcode", VALID_POSTCODE);
        assertEquals("registrationPage", userDetails);
    }

    @Test
    void testSubmitForm_invalidCharactersInLastName_returnRegistrationPageLoginUnsuccessful() {
        String userDetails = accountController.submitRegistrationForm(request, VALID_FIRST_NAME, INVALID_CHARACTER_NAME, VALID_EMAIL, VALID_PASSWORD, VALID_PASSWORD,VALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, USERNAME, model);
        verify(model).addAttribute("lastNameError", "Last name must only include letters spaces, hyphens or apostrophes");
        verify(model).addAttribute("lastNameClass", "is-invalid");
        verify(model).addAttribute("firstName", VALID_FIRST_NAME);
        verify(model).addAttribute("lastName", INVALID_CHARACTER_NAME);
        verify(model).addAttribute("username", VALID_EMAIL);
        verify(model).addAttribute("streetAddress", VALID_STREET_ADDRESS);
        verify(model).addAttribute("suburb", VALID_SUBURB);
        verify(model).addAttribute("city", VALID_CITY);
        verify(model).addAttribute("country", VALID_COUNTRY);
        verify(model).addAttribute("postcode", VALID_POSTCODE);
        assertEquals("registrationPage", userDetails);
    }

    @Test
    void testSubmitForm_invalidEmojiInLastName_returnRegistrationPageLoginUnsuccessful() {
        String userDetails = accountController.submitRegistrationForm(request, VALID_FIRST_NAME, "hidden😀emoji", VALID_EMAIL, VALID_PASSWORD, VALID_PASSWORD,VALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, USERNAME, model);
        verify(model).addAttribute("lastNameError", "Last name must only include letters spaces, hyphens or apostrophes");
        verify(model).addAttribute("lastNameClass", "is-invalid");
        verify(model).addAttribute("firstName", VALID_FIRST_NAME);
        verify(model).addAttribute("lastName", "hidden😀emoji");
        verify(model).addAttribute("username", VALID_EMAIL);
        verify(model).addAttribute("streetAddress", VALID_STREET_ADDRESS);
        verify(model).addAttribute("suburb", VALID_SUBURB);
        verify(model).addAttribute("city", VALID_CITY);
        verify(model).addAttribute("country", VALID_COUNTRY);
        verify(model).addAttribute("postcode", VALID_POSTCODE);
        assertEquals("registrationPage", userDetails);
    }

    @Test
    void testSubmitForm_lastNameTooLong_returnRegistrationPageLoginUnsuccessful() {
        String userDetails = accountController.submitRegistrationForm(request, VALID_FIRST_NAME, LONG_NAME, VALID_EMAIL, VALID_PASSWORD, VALID_PASSWORD,VALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, USERNAME, model);
        verify(model).addAttribute("lastNameError", "Last name must be 64 characters long or less");
        verify(model).addAttribute("lastNameClass", "is-invalid");
        verify(model).addAttribute("firstName", VALID_FIRST_NAME);
        verify(model).addAttribute("lastName", LONG_NAME);
        verify(model).addAttribute("username", VALID_EMAIL);
        verify(model).addAttribute("streetAddress", VALID_STREET_ADDRESS);
        verify(model).addAttribute("suburb", VALID_SUBURB);
        verify(model).addAttribute("city", VALID_CITY);
        verify(model).addAttribute("country", VALID_COUNTRY);
        verify(model).addAttribute("postcode", VALID_POSTCODE);
        assertEquals("registrationPage", userDetails);
    }

    @Test
    void testSubmitForm_lastNameEmpty_returnProfilePage() {
        when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(authentication);
        when(accountService.addAccount(any(Account.class))).thenReturn(1L);
        String userDetails = accountController.submitRegistrationForm(request, VALID_FIRST_NAME, "", VALID_EMAIL, VALID_PASSWORD, VALID_PASSWORD,VALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, USERNAME, model);
        assertEquals("redirect:/confirmation", userDetails);
    }

    @Test
    void testSubmitForm_emailInputEmpty_returnRegistrationPageLoginUnsuccessful() {
        String userDetails = accountController.submitRegistrationForm(request, VALID_FIRST_NAME, LAST_NAME, "", VALID_PASSWORD, VALID_PASSWORD,VALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, USERNAME, model);
        verify(model, times(1)).addAttribute(eq("emailError"), eq("Email address must be in the form 'jane@doe.nz'"));
        verify(model, times(1)).addAttribute(eq("emailClass"), eq("is-invalid"));
        verify(model).addAttribute("firstName", VALID_FIRST_NAME);
        verify(model).addAttribute("lastName", LAST_NAME);
        verify(model).addAttribute("username", "");
        verify(model).addAttribute("streetAddress", VALID_STREET_ADDRESS);
        verify(model).addAttribute("suburb", VALID_SUBURB);
        verify(model).addAttribute("city", VALID_CITY);
        verify(model).addAttribute("country", VALID_COUNTRY);
        verify(model).addAttribute("postcode", VALID_POSTCODE);
        assertEquals("registrationPage", userDetails);
    }

    @Test
    void testSubmitForm_accountAlreadyExists_returnRegistrationPageLoginUnsuccessful() {
        when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(authentication);
        accountService.addAccount(new Account(VALID_FIRST_NAME, LAST_NAME, VALID_EMAIL, VALID_PASSWORD, USERNAME));
        when(accountService.accountExists(VALID_EMAIL)).thenReturn(true);
        String userDetails = accountController.submitRegistrationForm(request, VALID_FIRST_NAME, LAST_NAME, VALID_EMAIL, VALID_PASSWORD, VALID_PASSWORD,VALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, USERNAME, model);
        verify(model, times(1)).addAttribute(eq("emailError"),eq( "This email address is already in use"));
        verify(model, times(1)).addAttribute(eq("emailClass"), eq("is-invalid"));
        verify(model).addAttribute("firstName", VALID_FIRST_NAME);
        verify(model).addAttribute("lastName", LAST_NAME);
        verify(model).addAttribute("username", VALID_EMAIL);
        verify(model).addAttribute("streetAddress", VALID_STREET_ADDRESS);
        verify(model).addAttribute("suburb", VALID_SUBURB);
        verify(model).addAttribute("city", VALID_CITY);
        verify(model).addAttribute("country", VALID_COUNTRY);
        verify(model).addAttribute("postcode", VALID_POSTCODE);
        assertEquals("registrationPage", userDetails);
    }

    @Test
    void testSubmitForm_passwordAndConfirmPasswordDontMatch_returnRegistrationPageLoginUnsuccessful() {
        String DIFFERENT_PASSWORD = "1!aAaaaa";
        String userDetails = accountController.submitRegistrationForm(request, VALID_FIRST_NAME, LAST_NAME, VALID_EMAIL, VALID_PASSWORD, DIFFERENT_PASSWORD,VALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, USERNAME, model);
        verify(model).addAttribute("confirmPasswordError", "Passwords do not match");
        verify(model).addAttribute("confirmPasswordClass", "is-invalid");
        verify(model).addAttribute("firstName", VALID_FIRST_NAME);
        verify(model).addAttribute("lastName", LAST_NAME);
        verify(model).addAttribute("username", VALID_EMAIL);
        verify(model).addAttribute("streetAddress", VALID_STREET_ADDRESS);
        verify(model).addAttribute("suburb", VALID_SUBURB);
        verify(model).addAttribute("country", VALID_COUNTRY);
        verify(model).addAttribute("city", VALID_CITY);
        verify(model).addAttribute("postcode", VALID_POSTCODE);
        assertEquals("registrationPage", userDetails);
    }

    @Test
    void testSubmitForm_passwordTooLong_returnRegistrationPageLoginUnsuccessful() {
        String longPassword = new String(new char[ValidationLimits.MAX_PASSWORD_LENGTH]).replace('\0', 'x');
        longPassword += "2A!";
        String userDetails = accountController.submitRegistrationForm(request, VALID_FIRST_NAME, LAST_NAME, VALID_EMAIL, longPassword, longPassword,VALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, USERNAME, model);
        verify(model).addAttribute("passwordError", "Your password cannot be longer than 65 characters.");
        verify(model).addAttribute("passwordClass", "is-invalid");
        verify(model).addAttribute("firstName", VALID_FIRST_NAME);
        verify(model).addAttribute("lastName", LAST_NAME);
        verify(model).addAttribute("username", VALID_EMAIL);
        verify(model).addAttribute("streetAddress", VALID_STREET_ADDRESS);
        verify(model).addAttribute("suburb", VALID_SUBURB);
        verify(model).addAttribute("country", VALID_COUNTRY);
        verify(model).addAttribute("city", VALID_CITY);
        verify(model).addAttribute("postcode", VALID_POSTCODE);
        assertEquals("registrationPage", userDetails);
    }

    @Test
    void testSubmitForm_passwordWrongFormat_returnRegistrationPageLoginUnsuccessful() {
        String INVALID_PASSWORD = "password";
        String userDetails = accountController.submitRegistrationForm(request, VALID_FIRST_NAME, LAST_NAME, VALID_EMAIL, INVALID_PASSWORD, INVALID_PASSWORD,VALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, USERNAME, model);
        verify(model).addAttribute("passwordError", "Your password must be at least 8 characters long and include at least one uppercase letter, one lowercase letter, one number, and one special character.");
        verify(model).addAttribute("passwordClass", "is-invalid");
        verify(model).addAttribute("confirmPasswordClass", "is-invalid");
        verify(model).addAttribute("firstName", VALID_FIRST_NAME);
        verify(model).addAttribute("lastName", LAST_NAME);
        verify(model).addAttribute("username", VALID_EMAIL);
        verify(model).addAttribute("streetAddress", VALID_STREET_ADDRESS);
        verify(model).addAttribute("suburb", VALID_SUBURB);
        verify(model).addAttribute("country", VALID_COUNTRY);
        verify(model).addAttribute("city", VALID_CITY);
        verify(model).addAttribute("postcode", VALID_POSTCODE);
        assertEquals("registrationPage", userDetails);
    }

    @Test
    void testSubmitRegistrationForm_streetAddressInvalid_returnRegistrationPageLoginUnsuccessful() {
        String userDetails = accountController.submitRegistrationForm(request, VALID_FIRST_NAME, LAST_NAME, VALID_EMAIL, VALID_PASSWORD, VALID_PASSWORD,INVALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, USERNAME, model);
        verify(model).addAttribute("firstName", VALID_FIRST_NAME);
        verify(model).addAttribute("lastName", LAST_NAME);
        verify(model).addAttribute("username", VALID_EMAIL);
        verify(model).addAttribute("streetAddressError", "Street address contains invalid characters.");
        verify(model).addAttribute("streetAddressClass", "is-invalid");
        verify(model).addAttribute("suburb", VALID_SUBURB);
        verify(model).addAttribute("country", VALID_COUNTRY);
        verify(model).addAttribute("city", VALID_CITY);
        verify(model).addAttribute("postcode", VALID_POSTCODE);
        assertEquals("registrationPage", userDetails);
    }

    @Test
    void testSubmitRegistrationForm_suburbInvalid_returnRegistrationPageLoginUnsuccessful() {
        String userDetails = accountController.submitRegistrationForm(request, VALID_FIRST_NAME, LAST_NAME, VALID_EMAIL, VALID_PASSWORD, VALID_PASSWORD,VALID_STREET_ADDRESS, INVALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, USERNAME, model);
        verify(model).addAttribute("firstName", VALID_FIRST_NAME);
        verify(model).addAttribute("lastName", LAST_NAME);
        verify(model).addAttribute("username", VALID_EMAIL);
        verify(model).addAttribute("streetAddress", VALID_STREET_ADDRESS);
        verify(model).addAttribute("suburbError", "Suburb contains invalid characters.");
        verify(model).addAttribute("suburbClass", "is-invalid");
        verify(model).addAttribute("city", VALID_CITY);
        verify(model).addAttribute("postcode", VALID_POSTCODE);
        assertEquals("registrationPage", userDetails);
    }

    @Test
    void testSubmitRegistrationForm_cityInvalid_returnRegistrationPageLoginUnsuccessful() {
        String userDetails = accountController.submitRegistrationForm(request, VALID_FIRST_NAME, LAST_NAME, VALID_EMAIL, VALID_PASSWORD, VALID_PASSWORD, VALID_STREET_ADDRESS, VALID_SUBURB, INVALID_CITY, VALID_COUNTRY, VALID_POSTCODE, USERNAME, model);
        verify(model).addAttribute("firstName", VALID_FIRST_NAME);
        verify(model).addAttribute("lastName", LAST_NAME);
        verify(model).addAttribute("username", VALID_EMAIL);
        verify(model).addAttribute("streetAddress", VALID_STREET_ADDRESS);
        verify(model).addAttribute("suburb", VALID_SUBURB);
        verify(model).addAttribute("cityError", "City contains invalid characters.");
        verify(model).addAttribute("cityClass", "is-invalid");
        verify(model).addAttribute("city", INVALID_CITY);
        verify(model).addAttribute("country", VALID_COUNTRY);
        verify(model).addAttribute("postcode", VALID_POSTCODE);
        assertEquals("registrationPage", userDetails);
    }

    @Test
    void testSubmitRegistrationForm_countryInvalid_returnRegistrationPageLoginUnsuccessful() {
        String userDetails = accountController.submitRegistrationForm(request, VALID_FIRST_NAME, LAST_NAME, VALID_EMAIL, VALID_PASSWORD, VALID_PASSWORD,VALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, INVALID_COUNTRY, VALID_POSTCODE, USERNAME, model);
        verify(model).addAttribute("firstName", VALID_FIRST_NAME);
        verify(model).addAttribute("lastName", LAST_NAME);
        verify(model).addAttribute("username", VALID_EMAIL);
        verify(model).addAttribute("streetAddress", VALID_STREET_ADDRESS);
        verify(model).addAttribute("suburb", VALID_SUBURB);
        verify(model).addAttribute("countryError", "Country contains invalid characters.");
        verify(model).addAttribute("countryClass", "is-invalid");
        verify(model).addAttribute("country", INVALID_COUNTRY);
        verify(model).addAttribute("postcode", VALID_POSTCODE);
        assertEquals("registrationPage", userDetails);
    }

    @Test
    void testSubmitRegistrationForm_postcodeInvalid_returnRegistrationPageLoginUnsuccessful() {
        String userDetails = accountController.submitRegistrationForm(request, VALID_FIRST_NAME, LAST_NAME, VALID_EMAIL, VALID_PASSWORD, VALID_PASSWORD,VALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, INVALID_POSTCODE, USERNAME, model);
        verify(model).addAttribute("firstName", VALID_FIRST_NAME);
        verify(model).addAttribute("lastName", LAST_NAME);
        verify(model).addAttribute("username", VALID_EMAIL);
        verify(model).addAttribute("streetAddress", VALID_STREET_ADDRESS);
        verify(model).addAttribute("suburb", VALID_SUBURB);
        verify(model).addAttribute("postcodeError", "Postcode contains invalid characters.");
        verify(model).addAttribute("postcodeClass", "is-invalid");
        verify(model).addAttribute("country", VALID_COUNTRY);
        verify(model).addAttribute("postcode", INVALID_POSTCODE);
        assertEquals("registrationPage", userDetails);
    }

    @Test
    void testSubmitForm_emailInvalidFormat_returnRegistrationPageLoginUnsuccessful() {
        String INVALID_EMAIL = "?!john.doeuclive.ac.nz";
        String userDetails = accountController.submitRegistrationForm(request, VALID_FIRST_NAME, LAST_NAME, INVALID_EMAIL, VALID_PASSWORD, VALID_PASSWORD,VALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, USERNAME, model);
        verify(model, times(1)).addAttribute(eq("emailError"), eq("Email address must be in the form 'jane@doe.nz'"));
        verify(model, times(1)).addAttribute(eq("emailClass"), eq("is-invalid"));
        verify(model).addAttribute("firstName", VALID_FIRST_NAME);
        verify(model).addAttribute("lastName", LAST_NAME);
        verify(model).addAttribute("username", INVALID_EMAIL);
        verify(model).addAttribute("streetAddress", VALID_STREET_ADDRESS);
        verify(model).addAttribute("suburb", VALID_SUBURB);
        verify(model).addAttribute("city", VALID_CITY);
        verify(model).addAttribute("postcode", VALID_POSTCODE);
        assertEquals("registrationPage", userDetails);
    }

    @Test
    void testSubmitForm_emailTooLong65Characters_returnRegistrationPageLoginUnsuccessful() {
        String longString  = "a".repeat(ValidationLimits.MAX_EMAIL_LENGTH - 19);
        String INVALID_EMAIL = longString + "john@univerity.ac.nz";
        assertEquals(ValidationLimits.MAX_EMAIL_LENGTH + 1, INVALID_EMAIL.length());
        String userDetails = accountController.submitRegistrationForm(request, VALID_FIRST_NAME, LAST_NAME, INVALID_EMAIL, VALID_PASSWORD, VALID_PASSWORD,VALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, USERNAME, model);
        verify(model, times(1)).addAttribute(eq("emailError"), eq("Email cannot exceed " + ValidationLimits.MAX_EMAIL_LENGTH + " characters"));
        verify(model, times(1)).addAttribute(eq("emailClass"), eq("is-invalid"));
        verify(model).addAttribute("firstName", VALID_FIRST_NAME);
        verify(model).addAttribute("lastName", LAST_NAME);
        verify(model).addAttribute("username", INVALID_EMAIL);
        verify(model).addAttribute("streetAddress", VALID_STREET_ADDRESS);
        verify(model).addAttribute("suburb", VALID_SUBURB);
        verify(model).addAttribute("city", VALID_CITY);
        verify(model).addAttribute("postcode", VALID_POSTCODE);
        assertEquals("registrationPage", userDetails);
    }

    @Test
    void testSubmitRegistrationForm_countryTooLong129Characters_returnRegistrationPageLoginUnsuccessful() {
        String longCountry = "x".repeat(ValidationLimits.MAX_COUNTRY_LENGTH + 1);
        String userDetails = accountController.submitRegistrationForm(request, VALID_FIRST_NAME, LAST_NAME, VALID_EMAIL, VALID_PASSWORD, VALID_PASSWORD,VALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, longCountry, VALID_POSTCODE, USERNAME, model);
        verify(model).addAttribute("firstName", VALID_FIRST_NAME);
        verify(model).addAttribute("lastName", LAST_NAME);
        verify(model).addAttribute("username", VALID_EMAIL);
        verify(model).addAttribute("streetAddress", VALID_STREET_ADDRESS);
        verify(model).addAttribute("suburb", VALID_SUBURB);
        verify(model).addAttribute("countryError", "Country exceeds maximum length of " + ValidationLimits.MAX_COUNTRY_LENGTH + " characters.");
        verify(model).addAttribute("countryClass", "is-invalid");
        verify(model).addAttribute("country", longCountry);
        verify(model).addAttribute("postcode", VALID_POSTCODE);
        assertEquals("registrationPage", userDetails);
    }

    @Test
    void testSubmitRegistrationForm_usernameExistsAndDoesntBelongToCurrentUser_returnRegistrationForm() {
        when(accountService.isNotUniqueUsername(USERNAME, VALID_EMAIL)).thenReturn(true);
        String userDetails = accountController.submitRegistrationForm(request, VALID_FIRST_NAME, LAST_NAME, VALID_EMAIL, VALID_PASSWORD, VALID_PASSWORD,VALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, USERNAME, model);
        verify(model, times(1)).addAttribute(eq("usernameError"), eq("Usernames must be unique"));
        verify(model, times(1)).addAttribute(eq("usernameClass"), eq("is-invalid"));
        verify(model).addAttribute("firstName", VALID_FIRST_NAME);
        verify(model).addAttribute("lastName", LAST_NAME);
        verify(model).addAttribute("accountUsername", USERNAME);
        verify(model).addAttribute("username", VALID_EMAIL);
        verify(model).addAttribute("streetAddress", VALID_STREET_ADDRESS);
        verify(model).addAttribute("suburb", VALID_SUBURB);
        verify(model).addAttribute("country", VALID_COUNTRY);
        verify(model).addAttribute("postcode", VALID_POSTCODE);
        assertEquals("registrationPage", userDetails);
    }


    @Test
    void testSubmitForm_email64Characters_LoginSuccessful() {
        when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(authentication);
        when(accountService.addAccount(any(Account.class))).thenReturn(1L);
        String longString  = "a".repeat(ValidationLimits.MAX_EMAIL_LENGTH - 20);
        String validEmail = longString + "john@univerity.ac.nz";
        assertEquals(ValidationLimits.MAX_EMAIL_LENGTH, validEmail.length());
        String userDetails = accountController.submitRegistrationForm(request, VALID_FIRST_NAME, LAST_NAME, validEmail, VALID_PASSWORD, VALID_PASSWORD,VALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, USERNAME, model);
        assertEquals("redirect:/confirmation", userDetails);
    }

    //Used AI to refactor 6 existing integration test into one parameterized test
    @ParameterizedTest
    @MethodSource("provideInvalidProfileData")
    void testSubmitEditProfileForm_invalidInput_returnEditProfileForm(
            String firstName,
            String lastName,
            String email,
            String streetAddress,
            String suburb,
            String city,
            String country,
            String postcode,
            String username,
            String expectedErrorField,
            String expectedErrorMessage,
            String expectedErrorClassAttr
    ) {
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn(VALID_EMAIL);

        String path = accountController.submitEditProfileForm(
                request,
                firstName,
                lastName,
                email,
                "/ImagePath",
                streetAddress,
                suburb,
                city,
                country,
                postcode,
                username,
                model
        );

        verify(model).addAttribute(expectedErrorField, expectedErrorMessage);
        verify(model).addAttribute(expectedErrorClassAttr, "is-invalid");
        verify(model).addAttribute(eq("account"), captor.capture());

        Account capturedAccount = captor.getValue();
        assertEquals(firstName, capturedAccount.getFName());
        assertEquals(lastName, capturedAccount.getLName());
        assertEquals(email, capturedAccount.getEmail());
        assertEquals(streetAddress, capturedAccount.getAddress().getStreetAddress());
        assertEquals(postcode, capturedAccount.getAddress().getPostcode());
        assertEquals(city, capturedAccount.getAddress().getCity());
        assertEquals(country, capturedAccount.getAddress().getCountry());
        assertEquals(suburb, capturedAccount.getAddress().getSuburb());

        assertEquals("editProfilePage", path);
    }

    private static Stream<Arguments> provideInvalidProfileData() {
        return Stream.of(
                Arguments.of(
                        "", LAST_NAME, VALID_EMAIL, VALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, USERNAME,
                        "firstNameError", "First name cannot be empty", "firstNameClass"
                ),
                Arguments.of(
                        "hidden😀emoji", LAST_NAME, VALID_EMAIL, VALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, USERNAME,
                        "firstNameError", "First name must only include letters, spaces, hyphens or apostrophes", "firstNameClass"
                ),
                Arguments.of(
                        INVALID_CHARACTER_NAME, LAST_NAME, VALID_EMAIL, VALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, USERNAME,
                        "firstNameError", "First name must only include letters, spaces, hyphens or apostrophes", "firstNameClass"
                ),   Arguments.of(
                        VALID_FIRST_NAME, "hidden😀emoji", VALID_EMAIL, VALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, USERNAME,
                        "lastNameError", "Last name must only include letters spaces, hyphens or apostrophes", "lastNameClass"
                ),
                Arguments.of(
                        VALID_FIRST_NAME, LAST_NAME, VALID_EMAIL, INVALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, USERNAME,
                        "streetAddressError", "Street address contains invalid characters.", "streetAddressClass"
                ),
                Arguments.of(
                        VALID_FIRST_NAME, LAST_NAME, VALID_EMAIL, VALID_STREET_ADDRESS, VALID_SUBURB, INVALID_CITY, VALID_COUNTRY, VALID_POSTCODE,USERNAME,
                        "cityError", "City contains invalid characters.", "cityClass"
                ),
                Arguments.of(
                        VALID_FIRST_NAME, LAST_NAME, VALID_EMAIL, VALID_STREET_ADDRESS, INVALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE,USERNAME,
                        "suburbError", "Suburb contains invalid characters.", "suburbClass"
                ),
                Arguments.of(
                        VALID_FIRST_NAME, LAST_NAME, VALID_EMAIL, VALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, INVALID_COUNTRY, VALID_POSTCODE, USERNAME,
                        "countryError", "Country contains invalid characters.", "countryClass"
                ),
                Arguments.of(VALID_FIRST_NAME, LAST_NAME, VALID_EMAIL, VALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, "",
                        "usernameError", "Username cannot be empty", "usernameClass"),
                Arguments.of(VALID_FIRST_NAME, LAST_NAME, VALID_EMAIL, VALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, "aa",
                        "usernameError", "Please enter a username between 3 and 32 characters", "usernameClass"),

                Arguments.of(VALID_FIRST_NAME, LAST_NAME, VALID_EMAIL, VALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, "a".repeat(33),
                        "usernameError", "Please enter a username between 3 and 32 characters", "usernameClass"),

                Arguments.of(VALID_FIRST_NAME, LAST_NAME, VALID_EMAIL, VALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, "INVALID!",
                        "usernameError", "Username must only include letters, numbers, hyphens or underscores.", "usernameClass"),
                Arguments.of(VALID_FIRST_NAME, LAST_NAME, VALID_EMAIL, VALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, "Not Valid",
                        "usernameError", "Username must only include letters, numbers, hyphens or underscores.", "usernameClass"),
                Arguments.of(VALID_FIRST_NAME, LAST_NAME, VALID_EMAIL, VALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, "Boo😂",
                        "usernameError", "Username must only include letters, numbers, hyphens or underscores.", "usernameClass")
        );
    }

    @Test
    void testSubmitEditProfileForm_emailExistsAndDoesntBelongToCurrentUser_returnEditProfileForm() {
        when(accountService.accountExists(VALID_EMAIL)).thenReturn(true);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("Different@gmail.com");
        String path = accountController.submitEditProfileForm(request, VALID_FIRST_NAME, LAST_NAME, VALID_EMAIL, "/ImagePath",VALID_STREET_ADDRESS, VALID_SUBURB, VALID_CITY, VALID_COUNTRY, VALID_POSTCODE, USERNAME, model);
        verify(model, times(1)).addAttribute(eq("emailError"), eq("This email address is already in use"));
        verify(model, times(1)).addAttribute(eq("emailClass"), eq("is-invalid"));
        verify(model).addAttribute(eq("account"), captor.capture());
        Account capturedAccount = captor.getValue();
        assertEquals(VALID_FIRST_NAME, capturedAccount.getFName());
        assertEquals(LAST_NAME, capturedAccount.getLName());
        assertEquals(VALID_EMAIL, capturedAccount.getEmail());
        assertEquals(VALID_STREET_ADDRESS, capturedAccount.getAddress().getStreetAddress());
        assertEquals(VALID_POSTCODE, capturedAccount.getAddress().getPostcode());
        assertEquals(VALID_CITY, capturedAccount.getAddress().getCity());
        assertEquals(VALID_COUNTRY, capturedAccount.getAddress().getCountry());
        assertEquals(VALID_SUBURB, capturedAccount.getAddress().getSuburb());
        assertEquals("editProfilePage", path);
    }

    @Test
    void testSubmitEditProfileForm_nonUniqueUsername_returnEditProfileForm() {
        when(accountService.accountExists(VALID_EMAIL)).thenReturn(true);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn(VALID_EMAIL);
        Mockito.when(accountService.isNotUniqueUsername(USERNAME, VALID_EMAIL)).thenReturn(true);

        String path = accountController.submitEditProfileForm(
                request,
                VALID_FIRST_NAME,
                LAST_NAME,
                VALID_EMAIL,
                "/ImagePath",
                VALID_STREET_ADDRESS,
                VALID_SUBURB,
                VALID_CITY,
                VALID_COUNTRY,
                VALID_POSTCODE,
                USERNAME,
                model
        );

        verify(model).addAttribute(eq("usernameError"), eq("Usernames must be unique"));
        verify(model).addAttribute(eq("usernameClass"), eq("is-invalid"));
        verify(model).addAttribute(eq("account"), captor.capture());

        Account capturedAccount = captor.getValue();
        assertEquals(VALID_FIRST_NAME, capturedAccount.getFName());
        assertEquals(LAST_NAME, capturedAccount.getLName());
        assertEquals(VALID_EMAIL, capturedAccount.getEmail());
        assertEquals(VALID_STREET_ADDRESS, capturedAccount.getAddress().getStreetAddress());
        assertEquals(VALID_POSTCODE, capturedAccount.getAddress().getPostcode());
        assertEquals(VALID_CITY, capturedAccount.getAddress().getCity());
        assertEquals(VALID_COUNTRY, capturedAccount.getAddress().getCountry());
        assertEquals(VALID_SUBURB, capturedAccount.getAddress().getSuburb());
        assertEquals(USERNAME, capturedAccount.getUsername());

        assertEquals("editProfilePage", path);
    }


    @Test
    void testSubmitConfirmationCodeForm_CorrectCode_SendToLoginPage() {
        String email = "bob@bob.com";
        String confirmationCode = "12345";
        Account account = new Account(email, "John", "Doe", "P@ssword1", USERNAME);
        account.setConfirmationCode(confirmationCode);
        account.grantAuthority("ROLE_UNCONFIRMED");

        Mockito.when(accountService.getCurrentUserEmail()).thenReturn(email);
        Mockito.when(accountService.getAccountByEmail(email)).thenReturn(account);
        Mockito.when(accountService.confirmAccount(account, confirmationCode, model)).thenReturn(true);
        Mockito.when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(authentication);
        Mockito.when(authentication.isAuthenticated()).thenReturn(true);

        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        HttpSession session = Mockito.mock(HttpSession.class);
        Mockito.when(request.getSession()).thenReturn(session);

        String result = accountController.submitConfirmationForm(request, confirmationCode, model, redirectAttributes);

        assertEquals("redirect:/login", result);
    }

    @Test
    void testSubmitConfirmationCodeForm_IncorrectCode_ReturnToConfirmationCodePage() {
        String email = "bob@bob.com";
        String confirmationCode = "abc12";
        String incorrectCode = "123ab";
        Account account = new Account(email, "John", "Doe", "password", USERNAME);
        account.setConfirmationCode(confirmationCode);

        Mockito.when(accountService.getCurrentUserEmail()).thenReturn(email);
        Mockito.when(accountService.getAccountByEmail(email)).thenReturn(account);
        Mockito.when(accountService.confirmAccount(account, incorrectCode, model)).thenReturn(false);

        String result = accountController.submitConfirmationForm(request, incorrectCode, model, redirectAttributes);

        assertEquals("confirmationPage", result);
        Mockito.verify(accountService).confirmAccount(account, incorrectCode, model);
        Mockito.verify(model).addAttribute(eq("code1"), eq('1'));
        Mockito.verify(model).addAttribute(eq("code2"), eq('2'));
        Mockito.verify(model).addAttribute(eq("code3"), eq('3'));
        Mockito.verify(model).addAttribute(eq("code4"), eq('a'));
        Mockito.verify(model).addAttribute(eq("code5"), eq('b'));
    }

    @Test
    void tryToAccessConfirmationCodePage_UserNotLoggedIn_RedirectToLoginPage() {
        Mockito.when(securityContext.getAuthentication()).thenReturn(null);
        SecurityContextHolder.setContext(securityContext);

        String result = accountController.confirmationPage();

        assertEquals("redirect:/login", result);
    }

    @Test
    void tryToAccessConfirmationCodePage_UserLoggedInAndAlreadyConfirmed_RedirectToLoginPage() {
        Mockito.when(securityContext.getAuthentication()).thenReturn(authentication);
        Mockito.when(authentication.isAuthenticated()).thenReturn(true);
        Mockito.when(authentication.getAuthorities()).thenReturn((Collection) Collections.singletonList(new SimpleGrantedAuthority("ROLE_CONFIRMED")));
        SecurityContextHolder.setContext(securityContext);
        when(authenticationService.checkUserAuthAndRole(authentication, "ROLE_UNCONFIRMED")).thenReturn(false);
        when(authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")).thenReturn(true);

        String result = accountController.confirmationPage();

        assertEquals("redirect:/main", result);
    }

    @Test
    void tryToAccessConfirmationCodePage_UserLoggedInNotConfirmed_TakeToConfirmationPage() {
        Mockito.when(securityContext.getAuthentication()).thenReturn(authentication);
        Mockito.when(authentication.isAuthenticated()).thenReturn(true);
        Mockito.when(authentication.getAuthorities()).thenReturn((Collection) Collections.singletonList(new SimpleGrantedAuthority("ROLE_UNCONFIRMED")));
        SecurityContextHolder.setContext(securityContext);
        when(authenticationService.checkUserAuthAndRole(authentication, "ROLE_UNCONFIRMED")).thenReturn(true);
        when(authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")).thenReturn(false);

        String result = accountController.confirmationPage();

        assertEquals("confirmationPage", result);
    }

    @Test
    void testSubmitConfirmationCodeForm_CodeNotLongEnough_ReturnToConfirmationCodePage() {
        String email = "bob@bob.com";
        String confirmationCode = "abc12";
        String incorrectCode = "123";
        Account account = new Account(email, "John", "Doe", "password", USERNAME);
        account.setConfirmationCode(confirmationCode);

        Mockito.when(accountService.getCurrentUserEmail()).thenReturn(email);
        Mockito.when(accountService.getAccountByEmail(email)).thenReturn(account);
        Mockito.when(accountService.confirmAccount(account, incorrectCode, model)).thenReturn(false);

        String result = accountController.submitConfirmationForm(request, incorrectCode, model, redirectAttributes);

        assertEquals("confirmationPage", result);
        Mockito.verify(accountService).confirmAccount(account, incorrectCode, model);
        Mockito.verify(model).addAttribute(eq("code1"), eq('1'));
        Mockito.verify(model).addAttribute(eq("code2"), eq('2'));
        Mockito.verify(model).addAttribute(eq("code3"), eq('3'));
        Mockito.verify(model).addAttribute(eq("code4"), eq(""));
        Mockito.verify(model).addAttribute(eq("code5"), eq(""));
    }

    @Test
    void testSubmitPasswordForm_newPasswordsDontMatch_returnEditPasswordForm() {
        Account account = new Account("john.doe@example.com", "John", "Doe", "password", USERNAME);
        String newPassword = "newPassword1!";
        String confirmPassword = "1anotherNewPassword!";

        Mockito.when(securityContext.getAuthentication()).thenReturn(authentication);
        Mockito.when(authentication.isAuthenticated()).thenReturn(true);
        Mockito.when(authentication.getAuthorities()).thenReturn((Collection) Collections.singletonList(new SimpleGrantedAuthority("ROLE_CONFIRMED")));

        Mockito.when(authentication.getName()).thenReturn("john.doe@example.com");
        Mockito.when(accountService.getAccountByEmail("john.doe@example.com")).thenReturn(account);
        Mockito.when(accountService.isValidPassword(account.getEmail(), VALID_PASSWORD)).thenReturn(true);
        Mockito.when(passwordValidator.validatePassword(newPassword, confirmPassword, model, account, false, false, false, false, false, true, true)).thenReturn(true);

        SecurityContextHolder.setContext(securityContext);

        String view = accountController.updatePassword(request, VALID_PASSWORD, newPassword, confirmPassword, model);
        verify(model).addAttribute("confirmPasswordError", "The new passwords do not match");
        verify(model).addAttribute("confirmPasswordClass", "is-invalid");
        assertEquals("editPasswordPage", view);
    }

    @Test
    void testSubmitPasswordForm_newPasswordWrongFormat_returnEditPasswordForm() {
        Account account = new Account("john.doe@example.com", "John", "Doe", "password", USERNAME);

        Mockito.when(securityContext.getAuthentication()).thenReturn(authentication);
        Mockito.when(authentication.isAuthenticated()).thenReturn(true);
        Mockito.when(authentication.getAuthorities()).thenReturn((Collection) Collections.singletonList(new SimpleGrantedAuthority("ROLE_CONFIRMED")));

        Mockito.when(authentication.getName()).thenReturn("john.doe@example.com");
        Mockito.when(accountService.getAccountByEmail("john.doe@example.com")).thenReturn(account);
        Mockito.when(accountService.isValidPassword(account.getEmail(), VALID_PASSWORD)).thenReturn(true);
        Mockito.when(passwordValidator.validatePassword(INVALID_PASSWORD, INVALID_PASSWORD, model, account, false, false, false, false, false, true, true)).thenReturn(true);

        SecurityContextHolder.setContext(securityContext);

        String view = accountController.updatePassword(request, VALID_PASSWORD, INVALID_PASSWORD, INVALID_PASSWORD, model);
        verify(model).addAttribute("passwordError", "Your password must be at least 8 characters long and include at least one uppercase letter, one lowercase letter, one number, and one special character.");
        verify(model).addAttribute("passwordClass", "is-invalid");
        assertEquals("editPasswordPage", view);
    }

    @Test
    void testSubmitPasswordForm_oldPasswordDoesntMatch_returnEditPasswordForm() {
        Account account = new Account("john.doe@example.com", "John", "Doe", "password", USERNAME);

        Mockito.when(securityContext.getAuthentication()).thenReturn(authentication);
        Mockito.when(authentication.isAuthenticated()).thenReturn(true);
        Mockito.when(authentication.getAuthorities()).thenReturn((Collection) Collections.singletonList(new SimpleGrantedAuthority("ROLE_CONFIRMED")));

        Mockito.when(authentication.getName()).thenReturn("john.doe@example.com");
        Mockito.when(accountService.getAccountByEmail("john.doe@example.com")).thenReturn(account);
        Mockito.when(accountService.isValidPassword(account.getEmail(), VALID_PASSWORD)).thenReturn(false);
        Mockito.when(passwordValidator.validatePassword(VALID_PASSWORD, VALID_PASSWORD, model, account, false, false, false, false, false, true, true)).thenReturn(true);

        SecurityContextHolder.setContext(securityContext);

        String view = accountController.updatePassword(request, VALID_PASSWORD, INVALID_PASSWORD, INVALID_PASSWORD, model);
        verify(model).addAttribute("oldPasswordError", "Your old password is incorrect");
        verify(model).addAttribute("oldPasswordClass", "is-invalid");
        assertEquals("editPasswordPage", view);
    }

    @Test
    void testUploadProfilePicture_jpgImage_updateSuccessful()  {
        MockMultipartFile jpgFile = new MockMultipartFile("image", "profile.jpg", "image/jpeg", "test image content".getBytes());
        Account account = new Account("jane@email.com", "Jane", "Doe", "P@ssword123", USERNAME);
        account.setId(123L);
        account.setProfilePicture("uploads/images/user_123.jpg"); // Simulating an existing profile picture

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("jane@email.com");
        when(accountService.getAccountByEmail("jane@email.com")).thenReturn(account);

        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getScheme()).thenReturn("http");
        when(request.getServerName()).thenReturn("localhost");
        when(request.getServerPort()).thenReturn(8080);
        when(request.getContextPath()).thenReturn("");

        ResponseEntity<Map<String, String>> response = accountController.uploadProfilePicture(jpgFile, request);

        assertEquals(200, response.getStatusCodeValue());
        verify(accountService).updateProfilePicture(account, "/images/user_123.jpg");
    }

    @Test
    void testUploadProfilePicture_svgImage_updateSuccessful() {
        MockMultipartFile svgFile = new MockMultipartFile("image", "profile.svg", "image/svg+xml", "test image content".getBytes());
        Account account = new Account("jane@email.com", "Jane", "Doe", "P@ssword123", USERNAME);
        account.setId(456L);
        account.setProfilePicture("uploads/images/user_456.svg");

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("jane@email.com");
        when(accountService.getAccountByEmail("jane@email.com")).thenReturn(account);

        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getScheme()).thenReturn("http");
        when(request.getServerName()).thenReturn("localhost");
        when(request.getServerPort()).thenReturn(8080);
        when(request.getContextPath()).thenReturn("");

        ResponseEntity<Map<String, String>> response = accountController.uploadProfilePicture(svgFile, request);

        assertEquals(200, response.getStatusCodeValue());
        verify(accountService).updateProfilePicture(account, "/images/user_456.svg");
    }

    @Test
    void testUploadProfilePicture_pngImage_updateSuccessful(){
        MockMultipartFile pngFile = new MockMultipartFile("image", "profile.png", "image/png", "test image content".getBytes());
        Account account = new Account("jane@email.com", "Jane", "Doe", "P@ssword123", USERNAME);
        account.setId(789L);
        account.setProfilePicture("uploads/images/user_789.png");

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("jane@email.com");
        when(accountService.getAccountByEmail("jane@email.com")).thenReturn(account);

        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getScheme()).thenReturn("http");
        when(request.getServerName()).thenReturn("localhost");
        when(request.getServerPort()).thenReturn(8080);
        when(request.getContextPath()).thenReturn("");

        ResponseEntity<Map<String, String>> response = accountController.uploadProfilePicture(pngFile, request);

        assertEquals(200, response.getStatusCodeValue());
        verify(accountService).updateProfilePicture(account, "/images/user_789.png");
    }

   @Test
    void testUploadProfilePicture_profilePictureExtensionIsInvalid_updateFailed() {
        MockMultipartFile file = new MockMultipartFile("image", "profile.bmp", "image/bmp", "test image content".getBytes());
        Account account = new Account("john.doe@example.com", "John", "Doe", "password",  USERNAME);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("john.doe@example.com");
        when(accountService.getAccountByEmail("john.doe@example.com")).thenReturn(account);

       HttpServletRequest request = mock(HttpServletRequest.class);
       when(request.getScheme()).thenReturn("http");
       when(request.getServerName()).thenReturn("localhost");
       when(request.getServerPort()).thenReturn(8080);
       when(request.getContextPath()).thenReturn("");

        ResponseEntity<Map<String, String>> response = accountController.uploadProfilePicture(file, request);
        assertEquals("Image must be of type png, jpg or svg", Objects.requireNonNull(response.getBody()).get("error"));
    }

    @Test
    void testUploadProfilePicture_profileIsTooBig_updateFailed() {
        final long TOO_BIG_FILE_SIZE = 10 * 1024 * 1024 + 1;

        MockMultipartFile file = new MockMultipartFile("image", "profile.jpg", "image/jpeg", new byte[(int) TOO_BIG_FILE_SIZE]);
        Account account = new Account("john.doe@example.com", "John", "Doe", "password", USERNAME);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("john.doe@example.com");
        when(accountService.getAccountByEmail("john.doe@example.com")).thenReturn(account);

        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getScheme()).thenReturn("http");
        when(request.getServerName()).thenReturn("localhost");
        when(request.getServerPort()).thenReturn(8080);
        when(request.getContextPath()).thenReturn("");

        ResponseEntity<Map<String, String>> response = accountController.uploadProfilePicture(file, request);
        assertEquals("Image must be less than 10MB", Objects.requireNonNull(response.getBody()).get("error"));
    }

    @Test
    void testUploadProfilePicture_emptyFile_updateFailed() {
        MockMultipartFile emptyFile = new MockMultipartFile("image", "profile.jpg", "image/jpeg", new byte[0]);
        Account account = new Account("john.doe@example.com", "John", "Doe", "password", USERNAME);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("john.doe@example.com");
        when(accountService.getAccountByEmail("john.doe@example.com")).thenReturn(account);

        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getScheme()).thenReturn("http");
        when(request.getServerName()).thenReturn("localhost");
        when(request.getServerPort()).thenReturn(8080);
        when(request.getContextPath()).thenReturn("");

        ResponseEntity<Map<String, String>> response = accountController.uploadProfilePicture(emptyFile, request);
        assertEquals("No file uploaded", Objects.requireNonNull(response.getBody()).get("error"));
    }

    @Test
    void testSubmitPasswordResetRequest_validEmailThatExistsEntered_successfullyCallsMethods() throws MessagingException {
        String email = "john.doe@uclive.ac.nz";
        Account account = new Account(email, "John", "Doe", "Password1!", USERNAME);

        Mockito.when(accountService.accountExists(email)).thenReturn(true);
        Mockito.when(accountService.getAccountByEmail(email)).thenReturn(account);

        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getScheme()).thenReturn("http");
        when(request.getServerName()).thenReturn("localhost");
        when(request.getServerPort()).thenReturn(8080);
        when(request.getContextPath()).thenReturn("");

        String view = assertDoesNotThrow(() -> accountController.submitPasswordResetRequest(email, model, request));
        Mockito.verify(accountService, times(1)).saveResetPasswordToken(eq(account), anyString());
        Mockito.verify(emailService, times(1)).sendResetPasswordEmail(eq(email), anyString());
        Mockito.verify(model).addAttribute("confirmationMessage", "An email was sent to the address if it was recognised");

        assertEquals("forgotPasswordPage", view);
    }

    @Test
    void testSubmitPasswordResetRequest_validEmailThatDoesntExistEntered_doestCallMethods() throws MessagingException {
        String email = "nonexistent@uclive.ac.nz";
        Mockito.when(accountService.accountExists(email)).thenReturn(false);

        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getScheme()).thenReturn("http");
        when(request.getServerName()).thenReturn("localhost");
        when(request.getServerPort()).thenReturn(8080);
        when(request.getContextPath()).thenReturn("");

        String view = assertDoesNotThrow(() -> accountController.submitPasswordResetRequest(email, model, request));

        Mockito.verify(accountService, Mockito.never()).getAccountByEmail(Mockito.anyString());
        Mockito.verify(accountService, Mockito.never()).saveResetPasswordToken(Mockito.any(Account.class), Mockito.anyString());
        Mockito.verify(emailService, Mockito.never()).sendResetPasswordEmail(Mockito.anyString(), Mockito.anyString());

        assertEquals("forgotPasswordPage", view);
    }

    @Test
    void testSubmitPasswordResetRequest_invalidEmailEntered_doesNotCallFurtherLogic() throws MessagingException {
        String invalidEmail = "invalid-email";
        EmailValidator emailValidator = Mockito.mock(EmailValidator.class);

        Mockito.when(accountService.accountExists(invalidEmail)).thenReturn(false);
        Mockito.when(emailValidator.validateEmail("invalid-email", false, model, "", false, false, false, false, false)).thenReturn(true);

        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getScheme()).thenReturn("http");
        when(request.getServerName()).thenReturn("localhost");
        when(request.getServerPort()).thenReturn(8080);
        when(request.getContextPath()).thenReturn("");

        String view = assertDoesNotThrow(() -> accountController.submitPasswordResetRequest(invalidEmail, model, request));

        Mockito.verify(accountService, Mockito.never()).getAccountByEmail(Mockito.anyString());
        Mockito.verify(accountService, Mockito.never()).saveResetPasswordToken(Mockito.any(Account.class), Mockito.anyString());
        Mockito.verify(emailService, Mockito.never()).sendResetPasswordEmail(Mockito.anyString(), Mockito.anyString());

        assertEquals("forgotPasswordPage", view);
    }

    @Test
    void testForgotPasswordPage_whenPageIsLoaded_clearsConfirmationMessage() {
        String viewName = accountController.forgotPasswordPage(model);
        assertEquals("forgotPasswordPage", viewName);
        verify(model).addAttribute("confirmationMessage", null);
    }

    @Test
    void testSubmitPasswordReset_TokenNotAssociatedWithAccount_methodsNotCalled() {
        String token = "invalid-token";
        Mockito.when(accountService.getAccountByResetPasswordToken(token)).thenReturn(null);

        accountController.submitPasswordReset(token,"newPassword1!", "newPassword1!", model, redirectAttributes);

        Mockito.verify(accountService, Mockito.never()).saveAccountWithNewPassword(Mockito.any(), Mockito.anyString());
        Mockito.verify(accountService, Mockito.never()).clearResetPasswordToken(Mockito.any());
    }

    @Test
    void testSubmitPasswordReset_TokenIsNull_methodsNotCalled() {
        String token = null;

        accountController.submitPasswordReset(token, "newPassword1!", "newPassword1!", model, redirectAttributes);

        Mockito.verify(accountService, Mockito.never()).saveAccountWithNewPassword(Mockito.any(), Mockito.anyString());
        Mockito.verify(accountService, Mockito.never()).clearResetPasswordToken(Mockito.any());
    }

    @Test
    void testSubmitPasswordReset_tokenAssociatedWithAccount_methodsCalled() throws MessagingException {
        String token = "valid-token";
        String newPassword = "NewPassword1!";
        String confirmPassword = "NewPassword1!";
        Account account = new Account("john.doe@example.com", "John", "Doe", "OldPassword1!", USERNAME);
        Account newAccount = new Account("john.doe@example.com", "John", "Doe", "NewPassword1!", USERNAME);

        Mockito.when(accountService.getAccountByResetPasswordToken(token)).thenReturn(account);
        Mockito.when(accountService.getAccountByEmail(account.getEmail())).thenReturn(newAccount);

        String view = accountController.submitPasswordReset(token, newPassword, confirmPassword, model, redirectAttributes);

        Mockito.verify(accountService).saveAccountWithNewPassword(account, newPassword);
        Mockito.verify(accountService).clearResetPasswordToken(newAccount);
        Mockito.verify(emailService).sendPasswordResetConfirmationEmail(newAccount.getEmail());
        assertEquals("redirect:/login", view);
    }

    @Test
    void testSubmitPasswordReset_PasswordValidationFails_ReturnsResetPasswordPage() {
        String token = "valid-token";
        String newPassword = "short";
        String confirmPassword = "short";
        Account account = new Account("john.doe@example.com", "John", "Doe", "OldPassword1!", USERNAME);

        Mockito.when(accountService.getAccountByResetPasswordToken(token)).thenReturn(account);
        Mockito.when(passwordValidator.validatePassword(newPassword, confirmPassword, model, account, false, false, false, false, false, true, true)).thenReturn(true);

        String viewName = accountController.submitPasswordReset(token, newPassword, confirmPassword, model, redirectAttributes);

        assertEquals("resetPasswordPage", viewName);
        Mockito.verify(model).addAttribute("token", token);
    }

    @Test
    void testResetPasswordPage_ValidToken_resetPasswordPageReturned() {
        String token = "valid-token";
        Account account = new Account("john.doe@example.com", "John", "Doe", "password", USERNAME);
        Mockito.when(accountService.getAccountByResetPasswordToken(token)).thenReturn(account);

        String viewName = accountController.resetPasswordPage(token, model, redirectAttributes);

        assertEquals("resetPasswordPage", viewName);
        Mockito.verify(model).addAttribute("token", token);
    }

    @Test
    void testResetPasswordPage_NullToken_loginPageReturned() {
        String token = null;

        String viewName = accountController.resetPasswordPage(token, model, redirectAttributes);

        assertEquals("redirect:/login", viewName);
        Mockito.verify(redirectAttributes).addFlashAttribute("tokenError", "Reset password link has expired");
    }

    @Test
    void testResetPasswordPage_InvalidToken_loginPageReturned() {
        String token = "invalid-token";
        Mockito.when(accountService.getAccountByResetPasswordToken(token)).thenReturn(null);

        String viewName = accountController.resetPasswordPage(token, model, redirectAttributes);

        assertEquals("redirect:/login", viewName);
        Mockito.verify(redirectAttributes).addFlashAttribute("tokenError", "Reset password link has expired");
    }

    @Test
    void testTogglePrivacy_UserExistsAndIsCurrentlyPrivate_ReturnsSuccessAndUpdatesAccount() {
        Account account = new Account("john.doe@example.com", "John", "Doe", "password", USERNAME);
        account.setId(1L);

        when(accountService.togglePrivacy(account)).thenReturn(false);
        when(accountService.getAccountById(account.getId())).thenReturn(account);

        ResponseEntity<Map<String, Object>> response = accountController.togglePrivacy(account.getId());

        assertNotNull(response.getBody());
        assertEquals(true, response.getBody().get("success"));
        assertEquals(false, response.getBody().get("isPrivate"));
    }

    @Test
    void testTogglePrivacy_UserExistsAndIsCurrentlyPublic_ReturnsSuccessAndUpdatesAccount() {
        Account account = new Account("john.doe@example.com", "John", "Doe", "password", USERNAME);
        account.setId(1L);

        when(accountService.togglePrivacy(account)).thenReturn(true);
        when(accountService.getAccountById(account.getId())).thenReturn(account);

        ResponseEntity<Map<String, Object>> response = accountController.togglePrivacy(account.getId());

        assertNotNull(response.getBody());
        assertEquals(true, response.getBody().get("success"));
        assertEquals(true, response.getBody().get("isPrivate"));
    }

    @Test
    void testTogglePrivacy_UserDoesNotExist_ReturnsFailed() {
        Long nonExistentAccountId = 999L;

        when(accountService.getAccountById(nonExistentAccountId)).thenReturn(null);

        ResponseEntity<Map<String, Object>> response = accountController.togglePrivacy(nonExistentAccountId);

        assertNotNull(response.getBody());
        assertEquals(false, response.getBody().get("success"));
        assertEquals(false, response.getBody().get("isPrivate"));
    }

    @Test
    void testOpenPublicProfilePage_privateAccount_throwsNotFound() {
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("viewer@example.com");

        when(authenticationService.checkUserAuthAndRole(authentication, "ROLE_UNCONFIRMED")).thenReturn(false);
        when(authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")).thenReturn(true);


        Account viewer = new Account("viewer@example.com", "View", "Er", "Pass123!", "vieweruser");
        viewer.setId(1L);
        Account target = new Account("target@example.com", "Tar", "Get", "Pass123!", "targetuser");
        target.setId(4L);
        target.setIsPrivate(true);

        when(accountService.getAccountByEmail("viewer@example.com")).thenReturn(viewer);
        when(accountService.getAccountById(4L)).thenReturn(target);

        SecurityContextHolder.setContext(securityContext);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> accountController.openPublicProfilePage(model, 4L, "feed", "profile"));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void testOpenPublicProfilePage_userNotConfirmed_redirectsToConfirmationPage() {
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("viewer@example.com");

        when(authenticationService.checkUserAuthAndRole(authentication, "ROLE_UNCONFIRMED")).thenReturn(true);
        when(authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")).thenReturn(false);

        String view = accountController.openPublicProfilePage(model, 4L, "feed", "profile");

        assertEquals("redirect:/confirmation", view);
    }

    @Test
    void testOpenPublicProfilePage_userNotLoggedIn_redirectsToLoginPage() {
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("viewer@example.com");

        when(authenticationService.checkUserAuthAndRole(authentication, "ROLE_UNCONFIRMED")).thenReturn(false);
        when(authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")).thenReturn(false);

        String view = accountController.openPublicProfilePage(model, 4L, "feed", "profile");

        assertEquals("redirect:/login", view);
    }

    @Test
    void testOpenPublicProfilePage_publicAccount_redirectsToPublicProfilePage() {
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("viewer@example.com");
        SecurityContextHolder.setContext(securityContext);

        when(authenticationService.checkUserAuthAndRole(authentication, "ROLE_UNCONFIRMED")).thenReturn(false);
        when(authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")).thenReturn(true);

        Account viewer = new Account("viewer@example.com", "View", "Er", "Pass123!", "vieweruser");
        viewer.setId(1L);
        Account target = new Account("target@example.com", "Tar", "Get", "Pass123!", "targetuser");
        target.setId(4L);
        target.setIsPrivate(false);


        when(accountService.getAccountByEmail("viewer@example.com")).thenReturn(target);
        when(accountService.getAccountById(4L)).thenReturn(target);

        String view = accountController.openPublicProfilePage(model, 4L, "feed", "profile");
        assertEquals("publicProfilePage", view);
        model.addAttribute("userOwnsAccount", false);

    }

    @Test
    void testOpenPublicProfilePage_yourAccountisPrivate_throwsNotFoundException() {
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("viewer@example.com");
        SecurityContextHolder.setContext(securityContext);

        when(authenticationService.checkUserAuthAndRole(authentication, "ROLE_UNCONFIRMED")).thenReturn(false);
        when(authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")).thenReturn(true);

        Account account1 = new Account("viewer@example.com", "View", "Er", "Pass123!", "vieweruser");
        account1.setId(4L);

        when(accountService.getAccountByEmail("viewer@example.com")).thenReturn(account1);
        when(accountService.getAccountById(4L)).thenReturn(account1);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> accountController.openPublicProfilePage(model, 4L, "feed", "profile")
        );

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        assertEquals("You do not have permission to view this profile", ex.getReason());
        model.addAttribute("userOwnsAccount", true);

    }

    @Test
    void testOpenPublicProfilePage_yourAccountIsPublic_returnsPublicProfilePage() {
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("viewer@example.com");
        SecurityContextHolder.setContext(securityContext);

        when(authenticationService.checkUserAuthAndRole(authentication, "ROLE_UNCONFIRMED")).thenReturn(false);
        when(authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")).thenReturn(true);

        Account account1 = new Account("viewer@example.com", "View", "Er", "Pass123!", "vieweruser");
        account1.setId(4L);
        account1.setIsPrivate(false);

        when(accountService.getAccountByEmail("viewer@example.com")).thenReturn(account1);
        when(accountService.getAccountById(4L)).thenReturn(account1);

        String view = accountController.openPublicProfilePage(model, 4L, "feed", "profile");
        assertEquals("publicProfilePage", view);
        verify(model).addAttribute("userOwnsAccount", true);
    }

}
