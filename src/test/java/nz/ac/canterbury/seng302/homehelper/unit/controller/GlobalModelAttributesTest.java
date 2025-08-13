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

    @Test
    void isCurrentAccountStreaming_returnsTrueWhenAccountIsStreaming() {
        when(accountService.getCurrentUserEmail()).thenReturn("streamer@example.com");

        Account account = mock(Account.class);
        when(account.getId()).thenReturn(42L);
        when(accountService.getAccountByEmail("streamer@example.com")).thenReturn(account);
        when(streamService.isUserStreaming(42L)).thenReturn(true);

        boolean result = globalModelAttributes.isCurrentAccountStreaming();

        assertTrue(result);
        verify(streamService).isUserStreaming(42L);
    }

    @Test
    void isCurrentAccountStreaming_returnsFalseWhenAccountNotStreaming() {
        when(accountService.getCurrentUserEmail()).thenReturn("viewer@example.com");

        Account account = mock(Account.class);
        when(account.getId()).thenReturn(7L);
        when(accountService.getAccountByEmail("viewer@example.com")).thenReturn(account);
        when(streamService.isUserStreaming(7L)).thenReturn(false);

        boolean result = globalModelAttributes.isCurrentAccountStreaming();

        assertFalse(result);
        verify(streamService).isUserStreaming(7L);
    }

    @Test
    void isCurrentAccountStreaming_returnsFalseWhenNoCurrentUserEmail() {
        when(accountService.getCurrentUserEmail()).thenReturn(null);
        when(accountService.getAccountByEmail(null)).thenReturn(null);

        boolean result = globalModelAttributes.isCurrentAccountStreaming();

        assertFalse(result);
        verify(streamService, never()).isUserStreaming(anyLong());
    }

    @Test
    void isCurrentAccountStreaming_returnsFalseWhenAccountLookupReturnsNull() {
        when(accountService.getCurrentUserEmail()).thenReturn("ghost@example.com");
        when(accountService.getAccountByEmail("ghost@example.com")).thenReturn(null);

        boolean result = globalModelAttributes.isCurrentAccountStreaming();

        assertFalse(result);
        verify(streamService, never()).isUserStreaming(anyLong());
    }
}
