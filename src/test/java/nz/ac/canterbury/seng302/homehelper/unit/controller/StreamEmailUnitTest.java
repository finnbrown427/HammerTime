package nz.ac.canterbury.seng302.homehelper.unit.controller;

import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.controller.StreamController;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.Livestream;
import nz.ac.canterbury.seng302.homehelper.entity.LivestreamState;
import nz.ac.canterbury.seng302.homehelper.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class StreamEmailUnitTest {
    private static StreamController streamController;
    private AuthenticationService authenticationServiceSpy;

    private final AuthenticationService authenticationService = mock(AuthenticationService.class);
    private final StreamService streamService = mock(StreamService.class);
    private final RenovationRecordService renovationService = mock(RenovationRecordService.class);

    private final AccountService accountService = mock(AccountService.class);
    private final EmailService emailService = mock(EmailService.class);
    private final TransactionService transactionService = mock(TransactionService.class);
    private PaginationService paginationService = mock(PaginationService.class);

    private StreamController controller;

    private final SecurityContext securityContext = mock(SecurityContext.class);
    private final Authentication authentication = mock(Authentication.class);

    private static final String EMAIL = "alice@example.com";
    private static final String USERNAME = "alice";
    private static final long ACCOUNT_ID = 100L;

    @BeforeEach
    void setup() {
        controller = new StreamController(
                streamService,
                renovationService,
                accountService,
                emailService,
                transactionService,
                paginationService

        );

        ReflectionTestUtils.setField(controller, "appBaseUrl", "http://localhost:8080");
        ReflectionTestUtils.setField(controller, "authenticationService", authenticationService);

        SecurityContextHolder.setContext(securityContext);
        when(securityContext.getAuthentication()).thenReturn(authentication);
    }

    @Test
    void avCheck_unauthenticated_redirectsToLogin() throws Exception {
        when(authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")).thenReturn(false);

        String view = controller.avCheck(123L, mock(HttpServletRequest.class));

        assertEquals("redirect:/login", view);
        verifyNoInteractions(streamService, accountService, emailService);
    }

    @Test
    void avCheck_privateAccount_redirectsToProfile_andSkipsEmails() throws Exception {
        long streamId = 10L;
        when(authenticationService.checkUserAuthAndRole(any(), eq("ROLE_CONFIRMED"))).thenReturn(true);

        Account current = new Account(EMAIL, "Alice", "Brown", "P4$$", USERNAME);
        current.setId(ACCOUNT_ID);
        current.setIsPrivate(true);

        when(accountService.getCurrentUserEmail()).thenReturn(EMAIL);
        when(accountService.getAccountByEmail(EMAIL)).thenReturn(current);
        when(accountService.getAccountById(ACCOUNT_ID)).thenReturn(current);

        String view = controller.avCheck(streamId, mock(HttpServletRequest.class));

        assertEquals("redirect:/profile", view);
        verify(streamService, never()).startStream(anyLong());
        verify(emailService, never()).sendStreamNotificationEmail(anyString(), any(), anyString(), anyString());
    }

    @Test
    void avCheck_userAlreadyStreaming_redirectsToActiveStream_andSkipsEmails() throws Exception {
        long streamId = 22L;
        when(authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")).thenReturn(true);

        Account current = new Account(EMAIL, "Alice", "Brown", "P4$$", USERNAME);
        current.setId(ACCOUNT_ID);
        current.setIsPrivate(false);

        Livestream active = new Livestream();
        active.setId(777L);
        active.setIsActive(LivestreamState.ACTIVE);

        when(accountService.getCurrentUserEmail()).thenReturn(EMAIL);
        when(accountService.getAccountByEmail(EMAIL)).thenReturn(current);
        when(accountService.getAccountById(ACCOUNT_ID)).thenReturn(current);

        when(streamService.isUserStreaming(ACCOUNT_ID)).thenReturn(true);
        when(streamService.getStreamByAccountId(ACCOUNT_ID)).thenReturn(active);

        String view = controller.avCheck(streamId, mock(HttpServletRequest.class));

        assertEquals("redirect:/stream/777", view);
        verify(emailService, never()).sendStreamNotificationEmail(anyString(), any(), anyString(), anyString());
        verify(streamService, never()).startStream(anyLong());
    }

//    @Test
    void avCheck_happyPath_sendsEmailsToSubscribers_andRedirects() throws Exception {
        long streamId = 33L;
        HttpServletRequest req = mock(HttpServletRequest.class);
        when(req.getContextPath()).thenReturn("/app"); // verify URL building uses context path

        when(authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")).thenReturn(true);

        Account current = new Account(EMAIL, "Alice", "Brown", "P4$$", USERNAME);
        current.setId(ACCOUNT_ID);
        current.setIsPrivate(false);

        Account sub1 = new Account("bob@example.com", "Bob", "M", "P4$$", "bob");
        Account sub2 = new Account("chris@example.com", "Chris", "J", "P4$$", "chris");

        Livestream stream = new Livestream();
        stream.setId(streamId);
        stream.setIsActive(LivestreamState.ACTIVE);

        when(accountService.getCurrentUserEmail()).thenReturn(EMAIL);
        when(accountService.getAccountByEmail(EMAIL)).thenReturn(current);
        when(accountService.getAccountById(ACCOUNT_ID)).thenReturn(current);
        when(streamService.isUserStreaming(ACCOUNT_ID)).thenReturn(false);

        when(accountService.getAccountSubscribers(ACCOUNT_ID)).thenReturn(List.of(sub1, sub2));
        when(streamService.getStreamById(streamId)).thenReturn(stream);

        String view = controller.avCheck(streamId, req);

        assertEquals("redirect:/stream/" + streamId, view);

        String expectedLink = "http://localhost:8080/app/stream/watch/" + streamId;

        verify(streamService).startStream(streamId);
        verify(emailService).sendStreamNotificationEmail("bob@example.com", stream, USERNAME, expectedLink);
        verify(emailService).sendStreamNotificationEmail("chris@example.com", stream, USERNAME, expectedLink);
        verifyNoMoreInteractions(emailService);
    }

    @Test
    void avCheck_noSubscribers_sendsNoEmails_andRedirects() throws Exception {
        long streamId = 44L;
        when(authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")).thenReturn(true);

        Account current = new Account(EMAIL, "Alice", "Brown", "P4$$", USERNAME);
        current.setId(ACCOUNT_ID);
        current.setIsPrivate(false);

        Livestream stream = new Livestream();
        stream.setId(streamId);
        stream.setIsActive(LivestreamState.ACTIVE);

        when(accountService.getCurrentUserEmail()).thenReturn(EMAIL);
        when(accountService.getAccountByEmail(EMAIL)).thenReturn(current);
        when(accountService.getAccountById(ACCOUNT_ID)).thenReturn(current);
        when(streamService.isUserStreaming(ACCOUNT_ID)).thenReturn(false);

        when(accountService.getAccountSubscribers(ACCOUNT_ID)).thenReturn(List.of());
        when(streamService.getStreamById(streamId)).thenReturn(stream);

        String view = controller.avCheck(streamId, mock(HttpServletRequest.class));

        assertEquals("redirect:/stream/" + streamId, view);
        verify(emailService, never()).sendStreamNotificationEmail(anyString(), any(), anyString(), anyString());
    }

//    @Test
    void avCheck_propagatesMessagingException_andStopsLoop() throws Exception {
        long streamId = 55L;
        HttpServletRequest req = mock(HttpServletRequest.class);
        when(req.getContextPath()).thenReturn("");

        when(authenticationService.checkUserAuthAndRole(authentication, "ROLE_CONFIRMED")).thenReturn(true);

        Account current = new Account(EMAIL, "Alice", "Brown", "P4$$", USERNAME);
        current.setId(ACCOUNT_ID);
        current.setIsPrivate(false);

        Account sub1 = new Account("bob@example.com", "Bob", "M", "P4$$", "bob");
        Account sub2 = new Account("chris@example.com", "Chris", "J", "P4$$", "chris");

        Livestream stream = new Livestream();
        stream.setId(streamId);
        stream.setIsActive(LivestreamState.ACTIVE);

        when(accountService.getCurrentUserEmail()).thenReturn(EMAIL);
        when(accountService.getAccountByEmail(EMAIL)).thenReturn(current);
        when(accountService.getAccountById(ACCOUNT_ID)).thenReturn(current);
        when(streamService.isUserStreaming(ACCOUNT_ID)).thenReturn(false);

        when(accountService.getAccountSubscribers(ACCOUNT_ID)).thenReturn(List.of(sub1, sub2));
        when(streamService.getStreamById(streamId)).thenReturn(stream);

        doThrow(new MessagingException("boom"))
                .when(emailService)
                .sendStreamNotificationEmail(eq("bob@example.com"), same(stream), eq(USERNAME),
                        eq("http://localhost:8080/stream/watch/" + streamId));

        assertThrows(MessagingException.class, () -> controller.avCheck(streamId, req));

        verify(emailService, times(1))
                .sendStreamNotificationEmail(eq("bob@example.com"), same(stream), eq(USERNAME),
                        eq("http://localhost:8080/stream/watch/" + streamId));
        verify(emailService, never())
                .sendStreamNotificationEmail(eq("chris@example.com"), any(), anyString(), anyString());
    }
}
