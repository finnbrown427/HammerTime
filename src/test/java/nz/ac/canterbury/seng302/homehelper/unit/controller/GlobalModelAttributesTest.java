package nz.ac.canterbury.seng302.homehelper.unit.controller;

import nz.ac.canterbury.seng302.homehelper.configs.GlobalModelAttributes;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.AuthenticationService;
import nz.ac.canterbury.seng302.homehelper.service.StreamService;
import nz.ac.canterbury.seng302.homehelper.service.TagService;
import org.junit.jupiter.api.*;
import org.mockito.MockedStatic;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GlobalModelAttributesTest {

    private AccountService accountService;
    private StreamService streamService;
    private TagService tagService;
    private AuthenticationService authenticationService;
    private GlobalModelAttributes globalModelAttributes;

    private SecurityContext securityContext;
    private Authentication auth;
    private MockedStatic<SecurityContextHolder> mockedContextHolder;

    @BeforeEach
    void setUp() {
        accountService = mock(AccountService.class);
        tagService = mock(TagService.class);
        authenticationService = mock(AuthenticationService.class);
        globalModelAttributes = new GlobalModelAttributes(tagService, accountService, streamService);

        securityContext = mock(SecurityContext.class);
        auth = mock(Authentication.class);

        mockedContextHolder = mockStatic(SecurityContextHolder.class);
        mockedContextHolder.when(SecurityContextHolder::getContext).thenReturn(securityContext);
    }

    @AfterEach
    void tearDown() {
        mockedContextHolder.close();
    }

    @Test
    void testUserIsAuthenticatedAndAccountIsPrivate() {
        when(securityContext.getAuthentication()).thenReturn(auth);
        when(authenticationService.checkUserAuthAndRole(auth, "ROLE_CONFIRMED")).thenReturn(true);
        when(accountService.getCurrentUserEmail()).thenReturn("test@example.com");

        Account privateAccount = new Account("test@example.com", "John", "Doe", "pass", "uid");
        privateAccount.setIsPrivate(true);
        when(accountService.getAccountByEmail("test@example.com")).thenReturn(privateAccount);

        injectAuthService(globalModelAttributes, authenticationService);

        boolean result = globalModelAttributes.addAccountStatusToModel();
        assertTrue(result);
    }

    @Test
    void testUserIsAuthenticatedAndAccountIsPublic() {
        when(securityContext.getAuthentication()).thenReturn(auth);
        when(authenticationService.checkUserAuthAndRole(auth, "ROLE_CONFIRMED")).thenReturn(true);
        when(accountService.getCurrentUserEmail()).thenReturn("test@example.com");

        Account publicAccount = new Account("test@example.com", "Jane", "Doe", "pass", "uid");
        publicAccount.setIsPrivate(false);
        when(accountService.getAccountByEmail("test@example.com")).thenReturn(publicAccount);

        injectAuthService(globalModelAttributes, authenticationService);

        boolean result = globalModelAttributes.addAccountStatusToModel();
        assertFalse(result);
    }

    @Test
    void testUserIsNotAuthenticated() {
        when(securityContext.getAuthentication()).thenReturn(mock(AnonymousAuthenticationToken.class));
        when(authenticationService.checkUserAuthAndRole(any(), eq("ROLE_CONFIRMED"))).thenReturn(false);

        injectAuthService(globalModelAttributes, authenticationService);

        boolean result = globalModelAttributes.addAccountStatusToModel();

        assertTrue(result);
    }


    // Helper method to inject the mocked authService - since it's not injected in constructor
    // ChatGPT helped with this method
    private void injectAuthService(GlobalModelAttributes obj, AuthenticationService authService) {
        try {
            var field = GlobalModelAttributes.class.getDeclaredField("authenticationService");
            field.setAccessible(true);
            field.set(obj, authService);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
