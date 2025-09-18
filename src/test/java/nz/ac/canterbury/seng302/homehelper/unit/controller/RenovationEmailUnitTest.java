//package nz.ac.canterbury.seng302.homehelper.unit.controller;
//
//import jakarta.mail.MessagingException;
//import nz.ac.canterbury.seng302.homehelper.controller.RenovationFormController;
//import nz.ac.canterbury.seng302.homehelper.entity.Account;
//import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
//import nz.ac.canterbury.seng302.homehelper.service.*;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.assertThrows;
//import static org.mockito.Mockito.*;
//
//class RenovationEmailUnitTest {
//
//    AccountService accountService = mock(AccountService.class);
//    RenovationRecordService renovationRecordService = mock(RenovationRecordService.class);
//    RoomService roomService = mock(RoomService.class);
//    TaskService taskService = mock(TaskService.class);
//    AddressService addressService = mock(AddressService.class);
//    EmailService emailService = mock(EmailService.class);
//
//    RenovationFormController controller;
//
//    @BeforeEach
//    void setUp() {
//        controller = new RenovationFormController(
//                renovationRecordService, accountService, roomService, taskService, addressService, emailService);
//    }
//
//    @Test
//    void sendEmailAfterToggle_sendsToAllSubscribers() throws Exception {
//        Long recordId = 42L;
//
//        Account current = new Account();
//        current.setId(100L);
//        current.setUsername("alice");
//
//        Account sub1 = new Account();
//        Account sub2 = new Account();
//
//        RenovationRecord record = new RenovationRecord();
//        record.setId(recordId);
//        record.setName("Kitchen Splashback");
//
//        when(accountService.getCurrentUserEmail()).thenReturn("alice@homehelper.test");
//        when(accountService.getAccountByEmail("alice@homehelper.test")).thenReturn(current);
//        when(renovationRecordService.getRenovationRecordById(recordId)).thenReturn(record);
//        when(accountService.getAccountSubscribers(100L)).thenReturn(List.of(sub1, sub2));
//
//        controller.sendEmailAfterToggle(recordId);
//
//        verify(emailService).sendRenovationPublicEmail("bob@example.com", "alice", record);
//        verify(emailService).sendRenovationPublicEmail("chris@example.com", "alice", record);
//        verifyNoMoreInteractions(emailService);
//
//        verify(accountService).getCurrentUserEmail();
//        verify(accountService).getAccountByEmail("alice@homehelper.test");
//        verify(accountService).getAccountSubscribers(100L);
//        verify(renovationRecordService).getRenovationRecordById(recordId);
//    }
//
//    @Test
//    void sendEmailAfterToggle_noSubscribers_doesNothing() throws Exception {
//        Long recordId = 7L;
//
//        Account current = new Account("gho74@uclive.ac.nz",);
//        current.setId(200L);
//        current.setUsername("dave");
//
//        when(accountService.getCurrentUserEmail()).thenReturn("dave@x.test");
//        when(accountService.getAccountByEmail("dave@x.test")).thenReturn(current);
//        when(renovationRecordService.getRenovationRecordById(recordId)).thenReturn(new RenovationRecord());
//        when(accountService.getAccountSubscribers(200L)).thenReturn(List.of());
//
//        controller.sendEmailAfterToggle(recordId);
//
//        verify(emailService, never()).sendRenovationPublicEmail(anyString(), anyString(), any());
//    }
//
////    @Test
////    void sendEmailAfterToggle_propagatesMessagingException_andStopsLoop() throws Exception {
////        Long recordId = 5L;
////
////        Account current = new Account();
////        current.setId(300L);
////        current.setUsername("eve");
////
////        Account sub1 = new Account(); sub1.setEmail("first@example.com");
////        Account sub2 = new Account(); sub2.setEmail("second@example.com");
////
////        RenovationRecord record = new RenovationRecord();
////
////        when(accountService.getCurrentUserEmail()).thenReturn("eve@x.test");
////        when(accountService.getAccountByEmail("eve@x.test")).thenReturn(current);
////        when(renovationRecordService.getRenovationRecordById(recordId)).thenReturn(record);
////        when(accountService.getAccountSubscribers(300L)).thenReturn(List.of(sub1, sub2));
////
////        doThrow(new MessagingException("boom"))
////                .when(emailService).sendRenovationPublicEmail("first@example.com", "eve", record);
////
////        assertThrows(MessagingException.class, () -> controller.sendEmailAfterToggle(recordId));
////
////        // Only the first call attempted:
////        verify(emailService, times(1))
////                .sendRenovationPublicEmail("first@example.com", "eve", record);
////        verify(emailService, never())
////                .sendRenovationPublicEmail(eq("second@example.com"), anyString(), any());
////    }
//}
