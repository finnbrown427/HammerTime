package nz.ac.canterbury.seng302.homehelper.unit.controller;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.controller.LoginPageController;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.ui.Model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;

public class LoginPageControllerTest {

    private LoginPageController loginPageController;
    private AuthenticationManager authenticationManager;
    private AccountService accountService;
    private Model model;
    private HttpServletRequest request;

    @BeforeEach
    void setUp() {
        accountService = Mockito.mock(AccountService.class);
        accountService.addAccount(new Account("jane@email.com", "Jane", "Doe", "P@ssword123"));
        authenticationManager = Mockito.mock(AuthenticationManager.class);
        loginPageController = new LoginPageController(accountService, authenticationManager);
        model = Mockito.mock(Model.class);
        request = Mockito.mock(HttpServletRequest.class);
    }

    @Test
    void testLoginTemplate() {
        assertEquals("loginPage", loginPageController.getLoginTemplate());
    }

    @Test
    void testSubmitForm_blankEmailEntered_returnLoginPageUnsuccessful() {
        String userDetails = loginPageController.submitLoginForm(request, "", "", model);
        verify(model).addAttribute("emailError", "Email address must be in the form 'jane@doe.nz'");
        verify(model).addAttribute("emailClass", "is-invalid");
        assertEquals("loginPage", userDetails);
    }

    @Test
    void testSubmitForm_invalidEmailEntered_returnLoginPageUnsuccessful() {
        String userDetails = loginPageController.submitLoginForm(request, "a!bad?email@blah.test", "S0meVal!dPassword", model);
        verify(model).addAttribute("emailError", "Email address must be in the form 'jane@doe.nz'");
        verify(model).addAttribute("emailClass", "is-invalid");
        assertEquals("loginPage", userDetails);
    }

    @Test
    void testSubmitForm_nonExistentEmailEntered_returnLoginPageUnsuccessful() {
        String userDetails = loginPageController.submitLoginForm(request, "aGoodButNonExistent@email.com", "S0meVal!dPassword", model);
        verify(model).addAttribute("generalError", "The email address is unknown, or the password is invalid");
        verify(model).addAttribute("emailClass", "is-invalid");
        verify(model).addAttribute("passwordClass", "is-invalid");
        assertEquals("loginPage", userDetails);
    }

    @Test
    void testSubmitForm_incorrectPasswordEmailEntered_returnLoginPageUnsuccessful() {
        String userDetails = loginPageController.submitLoginForm(request, "jane@email.com", "WrongPassword", model); // jane@email.com is an existing account, but the password is incorrect
        verify(model).addAttribute("generalError", "The email address is unknown, or the password is invalid");
        verify(model).addAttribute("emailClass", "is-invalid");
        verify(model).addAttribute("passwordClass", "is-invalid");
        assertEquals("loginPage", userDetails);
    }

}
