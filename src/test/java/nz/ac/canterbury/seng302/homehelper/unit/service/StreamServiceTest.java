package nz.ac.canterbury.seng302.homehelper.unit.service;

import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.Livestream;
import nz.ac.canterbury.seng302.homehelper.entity.LivestreamState;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import nz.ac.canterbury.seng302.homehelper.repository.StreamRepository;
import nz.ac.canterbury.seng302.homehelper.service.StreamService;
import nz.ac.canterbury.seng302.homehelper.websocket.StreamNotifier;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.context.annotation.Import;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@Import(StreamService.class)
public class StreamServiceTest {

    private StreamRepository streamRepositorySpy;
    private StreamService streamService;
    private AccountRepository accountRepositorySpy;
    private StreamNotifier notifierSpy;

    private static final long DONATION_AMOUNT = 50;
    private static final Account STREAMER_ACCOUNT = new Account("kai@cent.com", "Kai", "Streamer", "password", "kaiturbulance");
    private static final String VALID_TITLE = "Valid Title";
    private static final String VALID_DESCRIPTION = "Valid Description";
    private static final String VALID_GENRE = "Valid Genre";
    private static final Integer WALLET_BALANCE = 100;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        streamRepositorySpy = Mockito.mock(StreamRepository.class);
        accountRepositorySpy = Mockito.mock(AccountRepository.class);
        notifierSpy = mock(StreamNotifier.class);
        streamService = spy(new StreamService(streamRepositorySpy, accountRepositorySpy, notifierSpy));
        Mockito.doNothing().when(streamService).streamPauseTimeouts(any(Livestream.class));
    }

    @Test
    void initStreamTest() {
        Mockito.doNothing().when(streamService).streamPendingTimeout(any(Long.class), any(Integer.class));
        Livestream stream = new Livestream();
        Livestream savedStream = new Livestream();
        savedStream.setId(1L);
        Mockito.when(streamRepositorySpy.save(stream)).thenReturn(savedStream);
        Long id = streamService.initialiseStream(stream);
        assertEquals(1L, id);
        Mockito.verify(streamRepositorySpy, Mockito.times(1)).save(stream);
        Mockito.verify(streamService).streamPendingTimeout(any(Long.class), any(Integer.class));
    }

    @Test
    void checkStreamPendingTest_StreamPending_StreamDeleted() {
        Livestream stream = new Livestream();
        stream.setIsActive(LivestreamState.PENDING);
        stream.setId(1L);
        when(streamRepositorySpy.findById(1L)).thenReturn(Optional.of(stream));
        streamService.checkStreamPending(1L);
        Mockito.verify(streamRepositorySpy, Mockito.times(1)).delete(stream);
    }

    @Test
    void checkStreamPendingTest_StreamActive_StreamNotDeleted() {
        Livestream stream = new Livestream();
        stream.setIsActive(LivestreamState.ACTIVE);
        stream.setId(1L);
        when(streamRepositorySpy.findById(1L)).thenReturn(Optional.of(stream));
        streamService.checkStreamPending(1L);
        Mockito.verify(streamRepositorySpy, Mockito.times(0)).delete(stream);
    }

    @Test
    void testStartStream_validId_StreamSetActive(){
        Livestream stream = new Livestream();
        stream.setIsActive(LivestreamState.PENDING);
        stream.setId(1L);
        when(streamRepositorySpy.findById(1L)).thenReturn(Optional.of(stream));
        streamService.startStream(1L);
        assertEquals(LivestreamState.ACTIVE, stream.getIsActive());
    }

    @Test
    void testUserOwnsStream_validStreamIdAndAccountMatches_ReturnTrue(){
        Livestream stream = new Livestream();
        stream.setId(1L);
        Account account = new Account("email", "fname", "lname", "password", "username");
        account.setId(2L);
        stream.setAccount(account);
        when(streamRepositorySpy.findById(anyLong())).thenReturn(Optional.of(stream));
        boolean isOwner = streamService.userOwnsStream(account.getId(), 1L);
        Assertions.assertTrue(isOwner);
    }

    @Test
    void testUserOwnsStream_invalidStreamId_ReturnFalse(){
        Livestream stream = new Livestream();
        stream.setId(1L);
        Account account = new Account("email", "fname", "lname", "password", "username");
        account.setId(2L);
        stream.setAccount(account);

        when(streamRepositorySpy.findById(1L)).thenReturn(Optional.of(stream));
        Assertions.assertFalse(streamService.userOwnsStream(account.getId(), 9L));
    }

    @Test
    void testUserOwnsStream_validStreamIdAndAccountNoMatch_ReturnFalse(){
        Livestream stream = new Livestream();
        stream.setId(1L);
        Account account = new Account("email", "fname", "lname", "password", "username");
        account.setId(2L);
        stream.setAccount(account);
        when(streamRepositorySpy.findById(1L)).thenReturn(Optional.of(stream));
        Assertions.assertFalse(streamService.userOwnsStream(3L, stream.getId()));
    }
    
    @Test
    void testEndStream_validStreamId_StreamDeleted() {
        Livestream stream = new Livestream();
        stream.setId(1L);
        when(streamRepositorySpy.findById(1L)).thenReturn(Optional.of(stream));
        streamService.endStream(1L);

        Mockito.verify(notifierSpy, times(1)).handleEndStream(stream.getId());
        Mockito.verify(streamRepositorySpy, Mockito.times(1)).delete(stream);
    }

    @Test
    void testEndStream_invalidStreamId_StreamNotDeleted() {
        when(streamRepositorySpy.findById(1L)).thenReturn(Optional.empty());
        streamService.endStream(1L);
        Mockito.verify(notifierSpy, times(0)).handleEndStream(anyLong());
        Mockito.verify(streamRepositorySpy, Mockito.times(0)).delete(any(Livestream.class));
    }

    @Test
    void testPauseStream_validLivestream_StreamIsThenPaused() {
        Livestream stream = new Livestream();
        stream.setId(1L);
        stream.setIsActive(LivestreamState.ACTIVE);
        when(streamRepositorySpy.findById(1L)).thenReturn(Optional.of(stream));

        streamService.pauseStream(stream);

        assertEquals(LivestreamState.PAUSED, stream.getIsActive());
        Mockito.verify(streamRepositorySpy, Mockito.times(1)).save(stream);
    }

    @Test
    void testResumeStream_validLivestream_StreamIsThenResumed() {
        int timeSpentPaused = 0;

        Livestream stream = new Livestream();
        stream.setId(1L);
        stream.setIsActive(LivestreamState.PAUSED);
        stream.setStartTime(timeSpentPaused);
        when(streamRepositorySpy.findById(1L)).thenReturn(Optional.of(stream));

        streamService.resumeStream(stream, timeSpentPaused);

        assertEquals(LivestreamState.ACTIVE, stream.getIsActive());
        Mockito.verify(streamRepositorySpy, Mockito.times(1)).save(stream);
    }

    @Test
    void testToggleStreamTabOpen_validStreamAndTabCurrentlyClosed_StreamTabIsOpened() {
        Livestream stream = new Livestream();
        stream.setId(1L);
        stream.setIsActive(LivestreamState.ACTIVE);
        when(streamRepositorySpy.findById(1L)).thenReturn(Optional.of(stream));

        streamService.setStreamTabOpen(stream, true);

        Assertions.assertTrue(stream.getStreamTabOpen());
        Mockito.verify(streamRepositorySpy, Mockito.times(1)).save(stream);
    }

    @Test
    void testToggleStreamTabOpen_validStreamAndTabCurrentlyOpen_StreamTabIsClosed() {
        Livestream stream = new Livestream();
        stream.setId(1L);
        stream.setIsActive(LivestreamState.ACTIVE);
        stream.setStreamTabOpen(true);
        when(streamRepositorySpy.findById(1L)).thenReturn(Optional.of(stream));

        streamService.setStreamTabOpen(stream, false);

        Assertions.assertFalse(stream.getStreamTabOpen());
        Mockito.verify(streamRepositorySpy, Mockito.times(1)).save(stream);
    }

    @Test
    void testCheckStreamPauseBannerWarning_streamDoesNotExist_handlerNotInvoked(){
        when(streamRepositorySpy.findById(1L)).thenReturn(Optional.empty());
        streamService.checkStreamPauseBannerWarning(2L);
        Mockito.verify(notifierSpy, Mockito.times(0)).updateStreamerWithPauseWarningBanner(1L);
    }

    @Test
    void checkStreamPauseBannerWarning_streamPausedLongEnough_sendsWarningBanner() {
        Livestream stream = new Livestream();
        stream.setId(1L);

        // Simulate the stream was paused 10 minutes ago
        long tenMinutesAgo = System.currentTimeMillis() - (10 * 60 * 1000);
        stream.setTimeOfPause(tenMinutesAgo);

        when(streamRepositorySpy.findById(1L)).thenReturn(Optional.of(stream));

        streamService.checkStreamPauseBannerWarning(1L);

        Mockito.verify(notifierSpy, Mockito.times(1)).updateStreamerWithPauseWarningBanner(1L);
    }

    @Test
    void testCheckStreamPauseTimeout_streamDoesNotExist_handlerNotInvoked(){
        when(streamRepositorySpy.findById(1L)).thenReturn(Optional.empty());
        streamService.checkStreamPauseTimeout(2L);
        Mockito.verify(notifierSpy, Mockito.times(0)).updateStreamerWithStreamEnd(any(Long.class));
    }

    @Test
    void checkStreamPauseTimeout_streamPausedLongEnough_sendsWarningBanner() {
        Livestream stream = new Livestream();
        stream.setId(1L);

        // Simulate the stream was paused 20 minutes ago
        long twentyMinutesAgo = System.currentTimeMillis() - (20 * 60 * 1000);
        stream.setTimeOfPause(twentyMinutesAgo);

        when(streamRepositorySpy.findById(1L)).thenReturn(Optional.of(stream));

        streamService.checkStreamPauseTimeout(1L);

        Mockito.verify(notifierSpy, Mockito.times(1)).updateStreamerWithStreamEnd(any(Long.class));
    }

    @Test
    void checkStreamPauseBannerWarning_streamNotPausedLongEnough_sendsWarningBanner() {
        Livestream stream = new Livestream();
        stream.setId(1L);

        // Simulate the stream was paused 5 minutes ago
        long fiveMinutesAgo = System.currentTimeMillis() - (5 * 60 * 1000);
        stream.setTimeOfPause(fiveMinutesAgo);

        when(streamRepositorySpy.findById(1L)).thenReturn(Optional.of(stream));

        streamService.checkStreamPauseBannerWarning(1L);

        Mockito.verify(notifierSpy, Mockito.times(0)).updateStreamerWithPauseWarningBanner(any(Long.class));
    }

    @Test
    void checkStreamPauseTimeout_streamNotPausedLongEnough_sendsWarningBanner() {
        Livestream stream = new Livestream();
        stream.setId(1L);

        // Simulate the stream was paused 5 minutes ago
        long fiveMinutesAgo = System.currentTimeMillis() - (5 * 60 * 1000);
        stream.setTimeOfPause(fiveMinutesAgo);

        when(streamRepositorySpy.findById(1L)).thenReturn(Optional.of(stream));

        streamService.checkStreamPauseTimeout(1L);

        Mockito.verify(notifierSpy, Mockito.times(0)).updateStreamerWithStreamEnd(any(Long.class));
    }

    @Test
    void testStreamerDonation_ValidAmountAndStream_StreamersWalletIncreased(){
        Livestream livestream = new Livestream();
        livestream.setId(1L);
        livestream.setAccount(STREAMER_ACCOUNT);
        livestream.setStreamTitle(VALID_TITLE);
        livestream.setStreamDescription(VALID_DESCRIPTION);
        livestream.setStreamGenre(VALID_GENRE);

        when(streamRepositorySpy.save(any(Livestream.class))).thenReturn(livestream);

        STREAMER_ACCOUNT.setId(2L);
        STREAMER_ACCOUNT.setWalletBalance(WALLET_BALANCE);

        streamService.updateStreamerBalance(STREAMER_ACCOUNT, (int) DONATION_AMOUNT);

        assertEquals(WALLET_BALANCE+ (int) DONATION_AMOUNT, STREAMER_ACCOUNT.getWalletBalance());
        Mockito.verify(accountRepositorySpy, Mockito.times(1)).save(STREAMER_ACCOUNT);
    }

    @Test
    void testStreamerDonation_InvalidAmount_ThrowsException(){
        Livestream livestream = new Livestream();
        livestream.setId(1L);
        livestream.setAccount(STREAMER_ACCOUNT);
        livestream.setStreamTitle(VALID_TITLE);
        livestream.setStreamDescription(VALID_DESCRIPTION);
        livestream.setStreamGenre(VALID_GENRE);

        when(streamRepositorySpy.save(any(Livestream.class))).thenReturn(livestream);

        STREAMER_ACCOUNT.setId(2L);
        STREAMER_ACCOUNT.setWalletBalance(WALLET_BALANCE);

        assertThrows(IllegalArgumentException.class, () -> {
            streamService.updateStreamerBalance(STREAMER_ACCOUNT, -WALLET_BALANCE);
        });

        assertEquals(WALLET_BALANCE, STREAMER_ACCOUNT.getWalletBalance());
        Mockito.verify(accountRepositorySpy, Mockito.times(0)).save(STREAMER_ACCOUNT);
    }

}
