package nz.ac.canterbury.seng302.homehelper.unit.controller;

import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import nz.ac.canterbury.seng302.homehelper.controller.StreamController;
import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.EmailService;
import nz.ac.canterbury.seng302.homehelper.service.AuthenticationService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.StreamService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Path;
import java.util.*;

import static org.mockito.Mockito.*;

public class StreamControllerTest {
    private static StreamController streamController;
    private static StreamService streamServiceSpy;
    private static RenovationRecordService renovationRecordServiceSpy;
    private static EmailService emailServiceSpy;

    private static AccountService accountServiceSpy;
    private static RedirectAttributes redirectAttributes;
    private static HttpServletRequest httpServletRequest;
    private static HttpSession httpSession;

    private Model model;
    private static final long accountId = 1L;
    private static final long renovationRecordId = 2L;

    private static RenovationRecord renovationRecord;
    private static List<Task> renovationTasks;
    private static List<Task> selectedTasks;
    private AuthenticationService authenticationServiceSpy;

    private static final String VALID_STREAM_TITLE = "My amazing renovation stream";
    private static final String VALID_STREAM_DESCRIPTION = "This stream is about my new house";
    private static final String VALID_STREAM_GENRE = "Other";

    MockHttpServletRequest request = new MockHttpServletRequest();

    @BeforeEach
    public void setup () throws Exception {
        renovationRecordServiceSpy = mock(RenovationRecordService.class);
        accountServiceSpy = mock(AccountService.class);
        streamServiceSpy = mock(StreamService.class);
        redirectAttributes = mock(RedirectAttributes.class);
        streamController = new StreamController(streamServiceSpy, renovationRecordServiceSpy, accountServiceSpy, emailServiceSpy);
        model = mock(Model.class);

        Account mockAccount = mock(Account.class);
        when(mockAccount.getId()).thenReturn(accountId);
        when(mockAccount.getIsPrivate()).thenReturn(false);
        httpServletRequest = mock(HttpServletRequest.class);
        httpSession = mock(HttpSession.class);
        when(httpServletRequest.getSession()).thenReturn(httpSession);

        when(accountServiceSpy.getAccountById(anyLong())).thenReturn(mockAccount);

        when(accountServiceSpy.getCurrentUserEmail()).thenReturn("test@example.com");
        when(accountServiceSpy.getAccountByEmail("test@example.com")).thenReturn(mockAccount);

        Task task1 = new Task();
        task1.setName("Task1");
        task1.setId(1L);
        Task task2 = new Task();
        task2.setName("Task2");
        task2.setId(2L);
        renovationTasks = Arrays.asList(task1, task2);
        selectedTasks = List.of(task1);

        Room room = new Room();
        renovationRecord = new RenovationRecord("Test name", "Test description", List.of(room), mockAccount, renovationTasks);
        renovationRecord.setId(renovationRecordId);

        when(renovationRecordServiceSpy.getRenovationRecordById(renovationRecordId)).thenReturn(renovationRecord);
        Mockito.doNothing().when(streamServiceSpy).streamPauseTimeouts(any(Livestream.class));

        authenticationServiceSpy = mock(AuthenticationService.class);

        // Inject mock into private final field
        Field authServiceField = StreamController.class.getDeclaredField("authenticationService");
        authServiceField.setAccessible(true);
        authServiceField.set(streamController, authenticationServiceSpy);

    }


    @Test
    void testStartLiveStream_allValidValues_RedirectedAVCheckPage () {
        String viewname = streamController.submitStartStream(VALID_STREAM_TITLE, VALID_STREAM_DESCRIPTION, VALID_STREAM_GENRE, renovationRecord, selectedTasks, false, redirectAttributes, model);
        Assertions.assertEquals("redirect:/stream/check", viewname);
    }
    @Test
    void testStartLiveStream_validWithNoTasks_RedirectedAVCheckPage () {
        String viewname = streamController.submitStartStream(VALID_STREAM_TITLE, VALID_STREAM_DESCRIPTION, VALID_STREAM_GENRE, renovationRecord, null, false, redirectAttributes, model);
        Assertions.assertEquals("redirect:/stream/check", viewname);
    }

    @Test
    void testStartLiveStream_validWithNoRenovation_RedirectedAVCheckPage () {
        String viewname = streamController.submitStartStream(VALID_STREAM_TITLE, VALID_STREAM_DESCRIPTION, VALID_STREAM_GENRE, null, null, false, redirectAttributes, model);
        Assertions.assertEquals("redirect:/stream/check", viewname);
    }

    @Test
    void testStartLiveStream_streamIsPending_RedirectedToAVCheckPage () {
        Livestream pendingStream = new Livestream();
        pendingStream.setIsActive(LivestreamState.PENDING);
        pendingStream.setId(renovationRecordId);

        when(streamServiceSpy.isUserStreamPending(accountId)).thenReturn(true);
        when(streamServiceSpy.getStreamByAccountId(anyLong())).thenReturn(pendingStream);


        String viewname = streamController.submitStartStream(VALID_STREAM_TITLE, VALID_STREAM_DESCRIPTION, VALID_STREAM_GENRE, renovationRecord, selectedTasks, false, redirectAttributes, model);
        Assertions.assertEquals("redirect:/stream/check?streamId=" + pendingStream.getId(), viewname);
    }

    @Test
    void testStartLiveStream_streamIsActive_RedirectedToLiveStreamPage () {
        Livestream activeStream = new Livestream();
        activeStream.setIsActive(LivestreamState.ACTIVE);
        activeStream.setId(renovationRecordId);

        when(streamServiceSpy.isUserStreaming(accountId)).thenReturn(true);
        when(streamServiceSpy.getStreamByAccountId(anyLong())).thenReturn(activeStream);

        String viewname = streamController.submitStartStream(VALID_STREAM_TITLE, VALID_STREAM_DESCRIPTION, VALID_STREAM_GENRE, renovationRecord, selectedTasks, false, redirectAttributes, model);
        Assertions.assertEquals("redirect:/stream/" + activeStream.getId(), viewname);
    }

    @Test
    void testEndStream_invalidStreamIdThatDoesNotExist_RedirectedToStartLivestreamPage() {
        long streamId = 1L;

        String viewName = streamController.stopStream(streamId, httpServletRequest);
        Assertions.assertEquals("redirect:/startLivestream", viewName);
    }

    @Test
    void testEndStream_validStreamIdThatExists_RedirectedToStartLivestreamPage() {
        long streamId = 1L;

        doNothing().when(streamServiceSpy).endStream(streamId);

        String viewName = streamController.stopStream(streamId, httpServletRequest);
        Assertions.assertEquals("redirect:/startLivestream", viewName);
    }

    @Test
    void testEndStream_userDoesNotOwnStream_RedirectedToStartLivestreamPage() {
        long streamId = 1L;

        when(streamServiceSpy.userOwnsStream(accountId, streamId)).thenReturn(false);

        String viewName = streamController.stopStream(streamId, httpServletRequest);
        Assertions.assertEquals("redirect:/startLivestream", viewName);
    }


    @Test
    void testPauseStream_StreamDoesExistButUserDoesNotOwnStream_HTTPStatusForbidden() {
        long streamId = 1L;
        int timeSpentPaused = 0;

        Account mockAccount = mock(Account.class);
        when(mockAccount.getId()).thenReturn(accountId);
        when(accountServiceSpy.getCurrentUserEmail()).thenReturn("test@example.com");
        when(accountServiceSpy.getAccountByEmail("test@example.com")).thenReturn(mockAccount);
        when(streamServiceSpy.userOwnsStream(accountId, streamId)).thenReturn(false);

        ResponseEntity<Void> response = streamController.pauseStream(streamId, timeSpentPaused);

        Assertions.assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        verify(streamServiceSpy, never()).pauseStream(any());
        verify(streamServiceSpy, never()).resumeStream(any(), anyInt());
    }

    @Test
    void testPauseStream_StreamIsActive_PausesStreamAndReturnsOK() {
        long streamId = 2L;
        int timeSpentPaused = 0;

        Livestream livestream = mock(Livestream.class);

        Account mockAccount = mock(Account.class);
        when(mockAccount.getId()).thenReturn(accountId);
        when(accountServiceSpy.getCurrentUserEmail()).thenReturn("test@example.com");
        when(accountServiceSpy.getAccountByEmail("test@example.com")).thenReturn(mockAccount);
        when(streamServiceSpy.userOwnsStream(accountId, streamId)).thenReturn(true);
        when(streamServiceSpy.getStreamById(streamId)).thenReturn(livestream);
        when(livestream.getIsActive()).thenReturn(LivestreamState.ACTIVE);

        ResponseEntity<Void> response = streamController.pauseStream(streamId, timeSpentPaused);

        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(streamServiceSpy).pauseStream(livestream);
        verify(streamServiceSpy, never()).resumeStream(any(), anyInt());
    }

    @Test
    void testPauseStream_StreamDoesNotExist_HTTPStatusForbidden() {
        long streamId = 1L;
        int timeSpentPaused = 0;

        Account mockAccount = mock(Account.class);
        when(mockAccount.getId()).thenReturn(accountId);
        when(accountServiceSpy.getCurrentUserEmail()).thenReturn("test@example.com");
        when(accountServiceSpy.getAccountByEmail("test@example.com")).thenReturn(mockAccount);
        when(streamServiceSpy.userOwnsStream(accountId, streamId)).thenReturn(false);

        ResponseEntity<Void> response = streamController.pauseStream(streamId, timeSpentPaused);

        Assertions.assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        verify(streamServiceSpy, never()).pauseStream(any());
        verify(streamServiceSpy, never()).resumeStream(any(), anyInt());
    }

    @Test
    void testPauseStream_StreamIsPaused_ResumesStreamAndReturnsOK() {
        long streamId = 3L;
        int timeSpentPaused = 0;

        Livestream livestream = mock(Livestream.class);

        Account mockAccount = mock(Account.class);
        when(mockAccount.getId()).thenReturn(accountId);
        when(accountServiceSpy.getCurrentUserEmail()).thenReturn("test@example.com");
        when(accountServiceSpy.getAccountByEmail("test@example.com")).thenReturn(mockAccount);
        when(streamServiceSpy.userOwnsStream(accountId, streamId)).thenReturn(true);
        when(streamServiceSpy.getStreamById(streamId)).thenReturn(livestream);
        when(livestream.getIsActive()).thenReturn(LivestreamState.PAUSED);

        ResponseEntity<Void> response = streamController.pauseStream(streamId, timeSpentPaused);

        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(streamServiceSpy).resumeStream(livestream, timeSpentPaused);
        verify(streamServiceSpy, never()).pauseStream(any());
    }

    @Test
    void testPauseStream_StreamNotFoundOrInvalidState_ReturnsNotFound() {
        long streamId = 4L;
        int timeSpentPaused = 0;

        Livestream livestream = mock(Livestream.class);

        Account mockAccount = mock(Account.class);
        when(mockAccount.getId()).thenReturn(accountId);
        when(accountServiceSpy.getCurrentUserEmail()).thenReturn("test@example.com");
        when(accountServiceSpy.getAccountByEmail("test@example.com")).thenReturn(mockAccount);
        when(streamServiceSpy.userOwnsStream(accountId, streamId)).thenReturn(true);
        when(streamServiceSpy.getStreamById(streamId)).thenReturn(livestream);
        // invalid state (not active or paused)
        when(livestream.getIsActive()).thenReturn(LivestreamState.TIMED_OUT);

        ResponseEntity<Void> response = streamController.pauseStream(streamId, timeSpentPaused);

        Assertions.assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(streamServiceSpy, never()).pauseStream(any());
        verify(streamServiceSpy, never()).resumeStream(any(), anyInt());
    }

    @Test
    public void testAvCheck_UserAlreadyStreaming_ShouldRedirectToExistingStream() throws MessagingException {
        // Arrange
        long streamIdParam = 123L;
        long existingStreamId = 999L;

        // Mock authentication context
        Authentication mockAuth = mock(Authentication.class);
        SecurityContext mockContext = mock(SecurityContext.class);
        SecurityContextHolder.setContext(mockContext);
        when(mockContext.getAuthentication()).thenReturn(mockAuth);

        // Mock authentication service method to allow user through
        when(authenticationServiceSpy.checkUserAuthAndRole(any(), eq("ROLE_CONFIRMED"))).thenReturn(true);

        // Mock account service to return user account
        Account mockAccount = mock(Account.class);
        when(mockAccount.getId()).thenReturn(accountId);
        when(mockAccount.getIsPrivate()).thenReturn(false);
        when(accountServiceSpy.getCurrentUserEmail()).thenReturn("test@example.com");
        when(accountServiceSpy.getAccountByEmail("test@example.com")).thenReturn(mockAccount);
        when(accountServiceSpy.getAccountById(accountId)).thenReturn(mockAccount);

        // Simulate user is already streaming
        when(streamServiceSpy.isUserStreaming(accountId)).thenReturn(true);
        Livestream existingStream = new Livestream();
        existingStream.setId(existingStreamId);
        when(streamServiceSpy.getStreamByAccountId(accountId)).thenReturn(existingStream);

        // Act
        String result = streamController.avCheck(streamIdParam, request);

        // Assert
        Assertions.assertEquals("redirect:/stream/" + existingStreamId, result);
        verify(streamServiceSpy, never()).startStream(anyLong());
    }


    @Test
    void testDonate_StreamDoesNotExist_ReturnsNotFound() {
        long streamId = 1L;
        long amount = 10L;

        when(streamServiceSpy.getStreamById(streamId)).thenReturn(null);

        ResponseEntity<Void> response = streamController.donate(streamId, amount, "Great stream!");

        Assertions.assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(streamServiceSpy, never()).addDonationToStream(anyLong(), anyLong(), anyString(), any(Account.class));
    }

    @Test
    void testDonate_StreamExists_AddsDonationAndReturnsOK() {
        long streamId = 2L;
        long amount = 10L;

        Livestream livestream = mock(Livestream.class);
        when(livestream.isDonationsEnabled()).thenReturn(true);
        Account donor = mock(Account.class);
        Account streamer = mock(Account.class);
        livestream.setAccount(streamer);

        when(livestream.getAccount()).thenReturn(streamer);

        when(streamServiceSpy.getStreamById(streamId)).thenReturn(livestream);
        when(accountServiceSpy.getCurrentUserEmail()).thenReturn("test@example.com");
        when(accountServiceSpy.getAccountByEmail("test@example.com")).thenReturn(donor);

        doNothing().when(accountServiceSpy).updateWalletBalance(anyLong(), anyLong());
        doNothing().when(streamServiceSpy).addDonationToStream(streamId, amount, "Great stream!", donor);

        ResponseEntity<Void> response = streamController.donate(streamId, amount, "Great stream!");
        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(streamServiceSpy).addDonationToStream(streamId, amount, "Great stream!", donor);
    }

    @Test
    void testDonate_ValidAmountValidStream_WalletUpdatedAndDonationAdded() {
        long streamId = 2L;
        long amount = 10L;
        String donationMessage = "Great stream!";

        Livestream livestream = mock(Livestream.class);
        when(livestream.isDonationsEnabled()).thenReturn(true);
        Account donor = mock(Account.class);
        Account streamer = mock(Account.class);
        when(donor.getId()).thenReturn(accountId);

        when(livestream.getAccount()).thenReturn(streamer);

        when(streamServiceSpy.getStreamById(streamId)).thenReturn(livestream);
        when(accountServiceSpy.getCurrentUserEmail()).thenReturn("test@example.com");
        when(accountServiceSpy.getAccountByEmail("test@example.com")).thenReturn(donor);

        doNothing().when(accountServiceSpy).updateWalletBalance(anyLong(), anyLong());
        doNothing().when(streamServiceSpy).addDonationToStream(streamId, amount, donationMessage, donor);

        ResponseEntity<Void> response = streamController.donate(streamId, amount, donationMessage);

        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(accountServiceSpy).updateWalletBalance(accountId, -amount * 100); // negative for deduction, converted to cents
        verify(streamServiceSpy).addDonationToStream(streamId, amount, donationMessage, donor);
    }

    @Test
    void testdonate_StreamDoesNotExist_ReturnsNotFound() {
        long streamId = 99L;
        Long amount = 100L;
        String message = "Thanks for donating!";

        when(streamServiceSpy.getStreamById(streamId)).thenReturn(null);

        ResponseEntity<Void> response = streamController.donate(streamId, amount , message);

        Assertions.assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(streamServiceSpy, never()).updateStreamerBalance(any(Account.class), anyInt());
    }

    @Test
    void testdonate_StreamerAccountNull_ReturnsNotFound() {
        long streamId = 99L;
        long amount = 100L;
        String message = "Thanks for donating!";

        Livestream livestream = mock(Livestream.class);
        when(streamServiceSpy.getStreamById(streamId)).thenReturn(livestream);
        when(livestream.getAccount()).thenReturn(null);

        ResponseEntity<Void> response = streamController.donate(streamId, amount, message);

        Assertions.assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(streamServiceSpy, never()).updateStreamerBalance(any(), anyInt());
    }

    @Test
    void testdonate_NegativeAmount_ThrowsException() {
        long streamId = 5L;
        long amount = -50L;
        String message = "Negative donation";

        Livestream livestream = mock(Livestream.class);
        when(livestream.isDonationsEnabled()).thenReturn(true);
        Account streamer = mock(Account.class);

        when(streamServiceSpy.getStreamById(streamId)).thenReturn(livestream);
        when(livestream.getAccount()).thenReturn(streamer);

        doThrow(new IllegalArgumentException("Amount to add cannot be negative or zero"))
                .when(streamServiceSpy).updateStreamerBalance(streamer, (int) amount);

        Assertions.assertThrows(IllegalArgumentException.class, () ->
            streamController.donate(streamId, amount, message));
        verify(streamServiceSpy).updateStreamerBalance(streamer, (int) amount);
    }

    @Test
    void testdonate_SuccessfulDonation_WalletUpdated() {
        long streamId = 5L;
        Long amount = 100L;
        String message = "Thanks for donating!";

        Livestream livestream = mock(Livestream.class);
        when(livestream.isDonationsEnabled()).thenReturn(true);
        Account streamer = mock(Account.class);
        when(streamer.getWalletBalance()).thenReturn(50);

        when(streamServiceSpy.getStreamById(streamId)).thenReturn(livestream);
        when(livestream.getAccount()).thenReturn(streamer);

        doNothing().when(streamServiceSpy).updateStreamerBalance(streamer, amount.intValue());

        ResponseEntity<Void> response = streamController.donate(streamId, amount, message);

        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(streamServiceSpy).updateStreamerBalance(streamer, amount.intValue());
        verify(streamServiceSpy, times(1)).getStreamById(streamId);
        verify(livestream, times(1)).getAccount();
    }



    @Test
    void testSendChatMessage_LiveStreamExists_MessageSentAndReturnsOK() {
        long streamId = 5L;
        String messageContent = "Hello, world!";

        Livestream livestream = mock(Livestream.class);

        // Mock authentication context
        Authentication mockAuth = mock(Authentication.class);
        SecurityContext mockContext = mock(SecurityContext.class);
        SecurityContextHolder.setContext(mockContext);
        when(mockContext.getAuthentication()).thenReturn(mockAuth);

        // Mock authentication service method to allow user through
        when(authenticationServiceSpy.checkUserAuthAndRole(any(), eq("ROLE_CONFIRMED"))).thenReturn(true);

        Account mockAccount = mock(Account.class);
        when(mockAccount.getId()).thenReturn(accountId);
        when(accountServiceSpy.getCurrentUserEmail()).thenReturn("");
        when(accountServiceSpy.getAccountByEmail("")).thenReturn(mockAccount);
        when(streamServiceSpy.getStreamById(streamId)).thenReturn(livestream);
        when(livestream.getIsActive()).thenReturn(LivestreamState.ACTIVE);

        ResponseEntity<Void> response = streamController.sendMessage(streamId, messageContent);

        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(streamServiceSpy).addChatMessage(livestream, mockAccount, messageContent);
    }

    @Test
    void testSendChatMessage_LiveStreamDoesNotExist_ReturnsNotFound() {
        long streamId = 6L;
        String messageContent = "Hello, world!";

        // Mock authentication context
        Authentication mockAuth = mock(Authentication.class);
        SecurityContext mockContext = mock(SecurityContext.class);
        SecurityContextHolder.setContext(mockContext);
        when(mockContext.getAuthentication()).thenReturn(mockAuth);

        // Mock authentication service method to allow user through
        when(authenticationServiceSpy.checkUserAuthAndRole(any(), eq("ROLE_CONFIRMED"))).thenReturn(true);

        when(streamServiceSpy.getStreamById(streamId)).thenReturn(null);

        ResponseEntity<Void> response = streamController.sendMessage(streamId, messageContent);

        Assertions.assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(streamServiceSpy, never()).addChatMessage(any(), any(), anyString());
    }

    @Test
    void testUploadStreamThumbnail_ValidThumbnail_LivestreamPathChanges() {
        String defaultThumbnailPath = "/images/hammer-time-logo.png";
        Long streamId = 2L;
        Livestream livestream = new Livestream(VALID_STREAM_TITLE, VALID_STREAM_DESCRIPTION, VALID_STREAM_GENRE, null, null, null, null, false);
        livestream.setId(streamId);
        Assertions.assertEquals(defaultThumbnailPath, livestream.getThumbnailPath());
        String expectedFileName = "livestream_" + streamId + ".png";
        String expectedFilePath = "/images/" + expectedFileName;
        MockMultipartFile pngFile = new MockMultipartFile("image", expectedFileName, "image/png", "test image content".getBytes());

        when(streamServiceSpy.getStreamById(streamId)).thenReturn(livestream);

        doAnswer(invocation -> {
            Livestream ls = invocation.getArgument(0);
            String path = invocation.getArgument(1);
            ls.setThumbnailPath(path);  // simulate effect without saving
            return null;
        }).when(streamServiceSpy).updateStreamThumbnailPath(any(Livestream.class), anyString());

        ResponseEntity<Map<String, String>> result = streamController.uploadStreamThumbnail(pngFile, streamId);

        Assertions.assertEquals(HttpStatus.OK, result.getStatusCode());
        Assertions.assertEquals(expectedFilePath, livestream.getThumbnailPath()); //after update

    }
    @Test
    void testUploadStreamThumbnail_FileSaveFails_ReturnsInternalServerError() throws Exception {
        Long streamId = 5L;
        Livestream livestream = new Livestream(VALID_STREAM_TITLE, VALID_STREAM_DESCRIPTION, VALID_STREAM_GENRE, null, null, null, null, false);
        livestream.setId(streamId);
        livestream.setThumbnailPath("/images/old-thumb.png");

        MockMultipartFile pngFile = new MockMultipartFile(
                "image",
                "livestream_" + streamId + ".png",
                "image/png",
                "corrupt image".getBytes()
        );

        when(streamServiceSpy.getStreamById(streamId)).thenReturn(livestream);

        // Simulate failure on transfer
        MockMultipartFile failingFile = spy(pngFile);
        doThrow(new IOException("Disk error"))
                .when(failingFile).transferTo(any(Path.class));

        ResponseEntity<Map<String, String>> result =
                streamController.uploadStreamThumbnail(failingFile, streamId);

        Assertions.assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, result.getStatusCode());
        Assertions.assertTrue(Objects.requireNonNull(result.getBody()).containsKey("error"));
        Assertions.assertEquals("/images/old-thumb.png", livestream.getThumbnailPath(),
                "Thumbnail path should remain unchanged on failure");
    }

    @Test
    void testUploadStreamThumbnail_LivestreamNotFound_ReturnsNotFound() {
        long streamId = 999L;
        MockMultipartFile pngFile = new MockMultipartFile(
                "image",
                "livestream_" + streamId + ".png",
                "image/png",
                "test image content".getBytes()
        );

        // Simulate streamService not finding the stream
        when(streamServiceSpy.getStreamById(streamId)).thenReturn(null);

        ResponseEntity<Map<String, String>> result =
                streamController.uploadStreamThumbnail(pngFile, streamId);

        Assertions.assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
        Assertions.assertTrue(Objects.requireNonNull(result.getBody()).containsKey("error"));
        Assertions.assertEquals("Livestream not found", result.getBody().get("error"));
    }


}
