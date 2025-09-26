package nz.ac.canterbury.seng302.homehelper.unit.controller;

import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.controller.RenovationFormController;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class RenovationEmailUnitTest {
    public static final String EMAIL_1 = "Jane.Doe@example.com";
    public static final String FIRST_NAME_1 = "Jane";
    public static final String LAST_NAME_1 = "Doe";
    public static final String PASSWORD_1 = "P@ssword123";

    public static final String EMAIL_2 = "john.doe@example.com";
    public static final String FIRST_NAME_2 = "John";
    public static final String LAST_NAME_2 = "Doe";
    public static final String PASSWORD_2 = "P@ssword123";

    public static final String EMAIL_3 = "kurt.doe@example.com";
    public static final String FIRST_NAME_3 = "Kurtis";
    public static final String LAST_NAME_3 = "Cobain";
    public static final String PASSWORD_3 = "P@ssword123";

    private static final String USERNAME_1 = "spikyhair";
    private static final String USERNAME_2 = "spikyhair1";
    private static final String USERNAME_3 = "lalalala";

    private static final String RENO_TITLE = "Mansion";
    private static final String RENO_DESC = "Mansion";

    AccountService accountService = mock(AccountService.class);
    RenovationRecordService renovationRecordService = mock(RenovationRecordService.class);
    RoomService roomService = mock(RoomService.class);
    TaskService taskService = mock(TaskService.class);
    AddressService addressService = mock(AddressService.class);
    EmailService emailService = mock(EmailService.class);

    RenovationFormController controller;

    @BeforeEach
    void setUp() {
        controller = new RenovationFormController(
                renovationRecordService, accountService, roomService, taskService, addressService, emailService);
        ReflectionTestUtils.setField(controller, "appBaseUrl", "http://localhost");
    }

    @Test
    void sendEmailAfterToggle_sendsToAllSubscribers() throws Exception {
        Long recordId = 42L;

        Account current = new Account(EMAIL_1, FIRST_NAME_1, LAST_NAME_1, PASSWORD_1, USERNAME_1);
        current.setIsPrivate(false);
        current.setId(100L);

        Account sub1 = new Account(EMAIL_1, FIRST_NAME_1, LAST_NAME_1, PASSWORD_1, USERNAME_1);
        Account sub2 = new Account(EMAIL_2, FIRST_NAME_2, LAST_NAME_2, PASSWORD_2, USERNAME_2);

        RenovationRecord renovationRecord = new RenovationRecord(RENO_TITLE,
                RENO_DESC, null, current, null);
        renovationRecord.setId(recordId);

        HttpServletRequest mockRequest = mock(HttpServletRequest.class);
        when(mockRequest.getContextPath()).thenReturn("");

        when(accountService.getCurrentUserEmail()).thenReturn(EMAIL_1);
        when(accountService.getAccountByEmail(EMAIL_1)).thenReturn(current);
        when(renovationRecordService.getRenovationRecordById(recordId)).thenReturn(renovationRecord);
        when(accountService.getAccountSubscribers(100L)).thenReturn(List.of(sub1, sub2));

        controller.sendEmailAfterToggle(recordId, mockRequest);

        verify(emailService).sendRenovationPublicEmail(eq(EMAIL_1), eq(current.getUsername()), eq(renovationRecord), anyString());
        verify(emailService).sendRenovationPublicEmail(eq(EMAIL_2), eq(current.getUsername()), eq(renovationRecord), anyString());
        verifyNoMoreInteractions(emailService);

        verify(accountService).getCurrentUserEmail();
        verify(accountService).getAccountByEmail(EMAIL_1);
        verify(accountService).getAccountSubscribers(100L);
        verify(renovationRecordService).getRenovationRecordById(recordId);
    }

    @Test
    void sendEmailAfterToggle_noSubscribers_doesNothing() throws Exception {
        Long recordId = 7L;

        Account current = new Account(EMAIL_1, FIRST_NAME_1, LAST_NAME_1, PASSWORD_1, USERNAME_1);
        current.setId(200L);

        RenovationRecord renovationRecord = new RenovationRecord(RENO_TITLE,
                RENO_DESC, null, current, null);

        HttpServletRequest mockRequest = mock(HttpServletRequest.class);
        when(mockRequest.getContextPath()).thenReturn("");

        when(accountService.getCurrentUserEmail()).thenReturn(EMAIL_1);
        when(accountService.getAccountByEmail(EMAIL_1)).thenReturn(current);
        when(renovationRecordService.getRenovationRecordById(recordId)).thenReturn(renovationRecord);
        when(accountService.getAccountSubscribers(200L)).thenReturn(List.of());

        controller.sendEmailAfterToggle(recordId, mockRequest);

        verify(emailService, never()).sendRenovationPublicEmail(anyString(), anyString(), any(), any());
    }

    @Test
    void sendEmailAfterToggle_propagatesMessagingException_andStopsLoop() throws Exception {
        Long recordId = 5L;

        Account current = new Account(EMAIL_3, FIRST_NAME_3, LAST_NAME_3, PASSWORD_3, USERNAME_3); // username "lalalala"
        current.setIsPrivate(false);
        current.setId(300L);

        Account sub1 = new Account(EMAIL_1, FIRST_NAME_1, LAST_NAME_1, PASSWORD_1, USERNAME_1);
        Account sub2 = new Account(EMAIL_2, FIRST_NAME_2, LAST_NAME_2, PASSWORD_2, USERNAME_2);

        RenovationRecord renovationRecord = new RenovationRecord(RENO_TITLE,
                RENO_DESC, null, current, null);

        HttpServletRequest mockRequest = mock(HttpServletRequest.class);
        when(mockRequest.getContextPath()).thenReturn("");

        when(accountService.getCurrentUserEmail()).thenReturn(EMAIL_3);
        when(accountService.getAccountByEmail(EMAIL_3)).thenReturn(current);
        when(renovationRecordService.getRenovationRecordById(recordId)).thenReturn(renovationRecord);
        when(accountService.getAccountSubscribers(300L)).thenReturn(List.of(sub1, sub2));

        doThrow(new MessagingException("boom"))
                .when(emailService)
                .sendRenovationPublicEmail(eq(EMAIL_1), eq(current.getUsername()), eq(renovationRecord), anyString());

        assertThrows(MessagingException.class, () -> controller.sendEmailAfterToggle(recordId, mockRequest));

        verify(emailService, times(1))
                .sendRenovationPublicEmail(eq(EMAIL_1), eq(current.getUsername()), eq(renovationRecord), anyString());

        verify(emailService, never())
                .sendRenovationPublicEmail(eq(EMAIL_2), anyString(), any(), any());
    }
}
