package nz.ac.canterbury.seng302.homehelper.unit.controller;

import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.controller.StreamController;
import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.StreamService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;

import static org.mockito.Mockito.*;

public class StreamControllerTest {
    private static StreamController streamController;
    private static StreamService streamServiceSpy;
    private static RenovationRecordService renovationRecordServiceSpy;
    private static AccountService accountServiceSpy;
    private static RedirectAttributes redirectAttributes;
    private static HttpServletRequest httpServletRequest;

    private MockMvc mockMvc;
    private Model model;
    private static final long accountId = 1L;
    private static final long renovationRecordId = 2L;

    private static RenovationRecord renovationRecord;
    private static List<Task> renovationTasks;
    private static List<Task> selectedTasks;

    private static final String VALID_STREAM_TITLE = "My amazing renovation stream";
    private static final String VALID_STREAM_DESCRIPTION = "This stream is about my new house";
    private static final String VALID_STREAM_GENRE = "Other";

    @BeforeEach
    public void setup () {
        renovationRecordServiceSpy = mock(RenovationRecordService.class);
        accountServiceSpy = mock(AccountService.class);
        streamServiceSpy = mock(StreamService.class);
        redirectAttributes = mock(RedirectAttributes.class);
        streamController = new StreamController(streamServiceSpy, renovationRecordServiceSpy, accountServiceSpy);
        model = mock(Model.class);

        Account mockAccount = mock(Account.class);
        when(mockAccount.getId()).thenReturn(accountId);
        when(mockAccount.getIsPrivate()).thenReturn(false);
        httpServletRequest = mock(HttpServletRequest.class);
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
    }


    @Test
    void testStartLiveStream_allValidValues_RedirectedAVCheckPage () {
        String viewname = streamController.submitStartStream(VALID_STREAM_TITLE, VALID_STREAM_DESCRIPTION, VALID_STREAM_GENRE, renovationRecord, selectedTasks, redirectAttributes, model);
        Assertions.assertEquals("redirect:/stream/check", viewname);
    }
    @Test
    void testStartLiveStream_validWithNoTasks_RedirectedAVCheckPage () {
        String viewname = streamController.submitStartStream(VALID_STREAM_TITLE, VALID_STREAM_DESCRIPTION, VALID_STREAM_GENRE, renovationRecord, null, redirectAttributes, model);
        Assertions.assertEquals("redirect:/stream/check", viewname);
    }

    @Test
    void testStartLiveStream_validWithNoRenovation_RedirectedAVCheckPage () {
        String viewname = streamController.submitStartStream(VALID_STREAM_TITLE, VALID_STREAM_DESCRIPTION, VALID_STREAM_GENRE, null, null, redirectAttributes, model);
        Assertions.assertEquals("redirect:/stream/check", viewname);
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
    void testToggleStreamTabOpen_StreamDoesExistButUserDoesNotOwnStream_HTTPStatusForbidden() {
        long streamId = 1L;

        Account mockAccount = mock(Account.class);
        when(mockAccount.getId()).thenReturn(accountId);
        when(accountServiceSpy.getCurrentUserEmail()).thenReturn("test@example.com");
        when(accountServiceSpy.getAccountByEmail("test@example.com")).thenReturn(mockAccount);
        when(streamServiceSpy.userOwnsStream(accountId, streamId)).thenReturn(false);

        ResponseEntity<Void> response = streamController.toggleStreamTabOpen(streamId);

        Assertions.assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        verify(streamServiceSpy, never()).setStreamTabOpen(any(), anyBoolean());
    }

    @Test
    void testToggleStreamTabOpen_StreamDoesNotExist_HTTPStatusForbidden() {
        long streamId = 1L;

        Account mockAccount = mock(Account.class);
        when(mockAccount.getId()).thenReturn(accountId);
        when(accountServiceSpy.getCurrentUserEmail()).thenReturn("test@example.com");
        when(accountServiceSpy.getAccountByEmail("test@example.com")).thenReturn(mockAccount);
        when(streamServiceSpy.userOwnsStream(accountId, streamId)).thenReturn(false);
        when(streamServiceSpy.getStreamById(streamId)).thenReturn(null);

        ResponseEntity<Void> response = streamController.toggleStreamTabOpen(streamId);

        Assertions.assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        verify(streamServiceSpy, never()).setStreamTabOpen(any(), anyBoolean());
    }

    @Test
    void testToggleStreamTabOpen_StreamExistsAndStreamTabCurrentlyOpen_HTTPStatusOkAndLivestreamTabOpenToggled(){
        Long streamId = 1L;

        Account mockAccount = mock(Account.class);
        when(mockAccount.getId()).thenReturn(accountId);
        when(accountServiceSpy.getCurrentUserEmail()).thenReturn("test@example.com");
        when(accountServiceSpy.getAccountByEmail("test@example.com")).thenReturn(mockAccount);
        when(streamServiceSpy.userOwnsStream(accountId, streamId)).thenReturn(true);

        Livestream livestream = mock(Livestream.class);
        when(streamServiceSpy.getStreamById(streamId)).thenReturn(livestream);
        when(livestream.getStreamTabOpen()).thenReturn(true);

        ResponseEntity<Void> response = streamController.toggleStreamTabOpen(streamId);

        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(streamServiceSpy).setStreamTabOpen(livestream, false);
    }

    @Test
    void testToggleStreamTabOpen_StreamExistsAndStreamTabCurrentlyClosed_HTTPStatusOkAndLivestreamTabOpenToggled(){
        Long streamId = 1L;

        Account mockAccount = mock(Account.class);
        when(mockAccount.getId()).thenReturn(accountId);
        when(accountServiceSpy.getCurrentUserEmail()).thenReturn("test@example.com");
        when(accountServiceSpy.getAccountByEmail("test@example.com")).thenReturn(mockAccount);
        when(streamServiceSpy.userOwnsStream(accountId, streamId)).thenReturn(true);

        Livestream livestream = mock(Livestream.class);
        when(streamServiceSpy.getStreamById(streamId)).thenReturn(livestream);
        when(livestream.getStreamTabOpen()).thenReturn(false);

        ResponseEntity<Void> response = streamController.toggleStreamTabOpen(streamId);

        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(streamServiceSpy).setStreamTabOpen(livestream, true);
    }
}
