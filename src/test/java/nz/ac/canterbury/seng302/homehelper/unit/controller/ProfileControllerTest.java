package nz.ac.canterbury.seng302.homehelper.unit.controller;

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

import java.time.LocalDate;
import java.util.Collection;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ProfileControllerTest {
    private AccountService accountService;
    private AccountController profilePageController;
    private Model model;
    private Authentication authentication;
    private SecurityContext securityContext;
    private Account account;
    private AuthenticationManager authenticationManager;

    @BeforeEach
    void setUp() {
        accountService = Mockito.mock(AccountService.class);
        authenticationManager = Mockito.mock(AuthenticationManager.class);
        profilePageController = new AccountController(accountService, authenticationManager);
        model = Mockito.mock(Model.class);
        authentication = Mockito.mock(Authentication.class);
        securityContext = Mockito.mock(SecurityContext.class);
        account = Mockito.mock(Account.class);
    }

    @Test
    void userRegistered_AllValidDetailsProvided_HtmlReflectsDetails() {
        Mockito.when(account.getFName()).thenReturn("John");
        Mockito.when(account.getLName()).thenReturn("Doe");
        Mockito.when(account.getEmail()).thenReturn("john.doe@example.com");
        Mockito.when(account.getCreatedTimestamp()).thenReturn(LocalDate.of(2025, 1, 1));

        Mockito.when(securityContext.getAuthentication()).thenReturn(authentication);
        Mockito.when(authentication.isAuthenticated()).thenReturn(true);
        Mockito.when(authentication.getAuthorities()).thenReturn((Collection) Collections.singletonList(new SimpleGrantedAuthority("ROLE_AUTHENTICATED")));

        Mockito.when(authentication.getName()).thenReturn("john.doe@example.com");
        Mockito.when(accountService.getAccount("john.doe@example.com")).thenReturn(account);

        SecurityContextHolder.setContext(securityContext);

        String viewName = profilePageController.profilePage(model);

        Assertions.assertEquals("profilePage", viewName);
        Mockito.verify(model).addAttribute("fNameText", "John");
        Mockito.verify(model).addAttribute("lNameText", "Doe");
        Mockito.verify(model).addAttribute("emailText", "john.doe@example.com");
        Mockito.verify(model).addAttribute("createdTimestampText", LocalDate.of(2025, 1, 1));
    }

    @Test
    void userRegistered_NoLastName_HtmlReflectsDetails() {
        Mockito.when(account.getFName()).thenReturn("John");
        Mockito.when(account.getLName()).thenReturn(null);
        Mockito.when(account.getEmail()).thenReturn("john.doe@example.com");
        Mockito.when(account.getCreatedTimestamp()).thenReturn(LocalDate.of(2025, 1, 1));

        Mockito.when(securityContext.getAuthentication()).thenReturn(authentication);
        Mockito.when(authentication.isAuthenticated()).thenReturn(true);
        Mockito.when(authentication.getAuthorities()).thenReturn((Collection) Collections.singletonList(new SimpleGrantedAuthority("ROLE_AUTHENTICATED"))); // Assume logged in

        Mockito.when(authentication.getName()).thenReturn("john.doe@example.com");
        Mockito.when(accountService.getAccount("john.doe@example.com")).thenReturn(account);

        SecurityContextHolder.setContext(securityContext);

        String viewName = profilePageController.profilePage(model);

        Assertions.assertEquals("profilePage", viewName);
        Mockito.verify(model).addAttribute("fNameText", "John");
        Mockito.verify(model).addAttribute("lNameText", null);
        Mockito.verify(model).addAttribute("emailText", "john.doe@example.com");
        Mockito.verify(model).addAttribute("createdTimestampText", LocalDate.of(2025, 1, 1));
    }

    @Test
    void userRegistered_AccentedText_HtmlReflectsDetails() {
        Mockito.when(account.getFName()).thenReturn("Jòhn");
        Mockito.when(account.getLName()).thenReturn(null);
        Mockito.when(account.getEmail()).thenReturn("jòhn.doe@example.com");
        Mockito.when(account.getCreatedTimestamp()).thenReturn(LocalDate.of(2025, 1, 1));

        Mockito.when(securityContext.getAuthentication()).thenReturn(authentication);
        Mockito.when(authentication.isAuthenticated()).thenReturn(true);
        Mockito.when(authentication.getAuthorities()).thenReturn((Collection) Collections.singletonList(new SimpleGrantedAuthority("ROLE_AUTHENTICATED")));

        Mockito.when(authentication.getName()).thenReturn("john.doe@example.com");
        Mockito.when(accountService.getAccount("john.doe@example.com")).thenReturn(account);

        SecurityContextHolder.setContext(securityContext);

        String viewName = profilePageController.profilePage(model);

        Assertions.assertEquals("profilePage", viewName);
        Mockito.verify(model).addAttribute("fNameText", "Jòhn");
        Mockito.verify(model).addAttribute("lNameText", null);
        Mockito.verify(model).addAttribute("emailText", "jòhn.doe@example.com");
        Mockito.verify(model).addAttribute("createdTimestampText", LocalDate.of(2025, 1, 1));
    }

    @Test
    void noUserProvided_profileNavigatedTo_HtmlReflectsDetails() {
        Mockito.when(securityContext.getAuthentication()).thenReturn(authentication);
        Mockito.when(authentication.isAuthenticated()).thenReturn(true);
        Mockito.when(authentication.getAuthorities()).thenReturn((Collection) Collections.singletonList(new SimpleGrantedAuthority("ROLE_AUTHENTICATED")));

        Mockito.when(authentication.getName()).thenReturn("john.doe@example.com");
        Mockito.when(accountService.getAccount("john.doe@example.com")).thenReturn(account);

        SecurityContextHolder.setContext(securityContext);

        String viewName = profilePageController.profilePage(model);

        Assertions.assertEquals("profilePage", viewName);
        Mockito.verify(model).addAttribute("fNameText", null);
        Mockito.verify(model).addAttribute("lNameText", null);
        Mockito.verify(model).addAttribute("emailText", null);
        Mockito.verify(model).addAttribute("createdTimestampText", null);
    }

    @Test
    void userNotAuthenticated_NavigatesToProfilePage_NotAllowed() {
        Mockito.when(securityContext.getAuthentication()).thenReturn(authentication);
        Mockito.when(authentication.isAuthenticated()).thenReturn(false);

        SecurityContextHolder.setContext(securityContext);

        String viewName = profilePageController.profilePage(model);

        Assertions.assertEquals("redirect:/home", viewName);
        Mockito.verify(model, Mockito.never()).addAttribute(Mockito.anyString(), Mockito.any());
    }

    @Test
    void userAuthenticationDoesNotExist_NavigatesToProfilePage_NotAllowed() {
        Mockito.when(securityContext.getAuthentication()).thenReturn(null);

        SecurityContextHolder.setContext(securityContext);

        String viewName = profilePageController.profilePage(model);

        Assertions.assertEquals("redirect:/home", viewName);
        Mockito.verify(model, Mockito.never()).addAttribute(Mockito.anyString(), Mockito.any());
    }

    @Test
    void unconfirmedUser_NavigatesToProfilePage_UserRedirectedToConfirmationPage() {
        Mockito.when(securityContext.getAuthentication()).thenReturn(authentication);
        Mockito.when(authentication.isAuthenticated()).thenReturn(true);
        Mockito.when(authentication.getAuthorities()).thenReturn((Collection) Collections.singletonList(new SimpleGrantedAuthority("ROLE_UNAUTHENTICATED")));

        SecurityContextHolder.setContext(securityContext);

        String viewName = profilePageController.profilePage(model);

        Assertions.assertEquals("redirect:/confirmation", viewName);
    }

}
