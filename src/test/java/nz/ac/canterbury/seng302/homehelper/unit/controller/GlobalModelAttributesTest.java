package nz.ac.canterbury.seng302.homehelper.unit.controller;

import nz.ac.canterbury.seng302.homehelper.configs.GlobalModelAttributes;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.StreamService;
import nz.ac.canterbury.seng302.homehelper.service.TagService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GlobalModelAttributesTest {

    private AccountService accountService;
    private StreamService streamService;
    private TagService tagService;
    private GlobalModelAttributes globalModelAttributes;

    @BeforeEach
    void setUp() {
        accountService = mock(AccountService.class);
        streamService = mock(StreamService.class);
        tagService = mock(TagService.class);

        globalModelAttributes = new GlobalModelAttributes(tagService, accountService, streamService);
    }

    @Test
    void testUserIsAuthenticatedAndAccountIsPrivate() {
        when(accountService.getCurrentUserEmail()).thenReturn("test@example.com");
        Account privateAccount = new Account("test@example.com", "John", "Doe", "pass", "uid");
        privateAccount.setIsPrivate(true);
        when(accountService.getAccountByEmail("test@example.com")).thenReturn(privateAccount);

        boolean result = globalModelAttributes.addAccountStatusToModel();

        assertTrue(result);
    }

    @Test
    void testUserIsAuthenticatedAndAccountIsPublic() {
        when(accountService.getCurrentUserEmail()).thenReturn("test@example.com");
        Account publicAccount = new Account("test@example.com", "Jane", "Doe", "pass", "uid");
        publicAccount.setIsPrivate(false);
        when(accountService.getAccountByEmail("test@example.com")).thenReturn(publicAccount);

        boolean result = globalModelAttributes.addAccountStatusToModel();

        assertFalse(result);
    }

    @Test
    void testUserNotAuthenticatedOrAccountMissingReturnsPrivateTrue() {
        when(accountService.getCurrentUserEmail()).thenReturn(null);
        when(accountService.getAccountByEmail(any())).thenReturn(null);

        boolean result = globalModelAttributes.addAccountStatusToModel();

        assertTrue(result);
    }
}
