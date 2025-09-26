package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.controller.StreamController;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.ChatMessage;
import nz.ac.canterbury.seng302.homehelper.entity.Livestream;
import nz.ac.canterbury.seng302.homehelper.entity.LivestreamState;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import nz.ac.canterbury.seng302.homehelper.repository.StreamRepository;
import nz.ac.canterbury.seng302.homehelper.websocket.StreamNotifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Service class for Livestream entities.
 */
@Service
@EnableScheduling
public class StreamService {
    private final StreamRepository streamRepository;
    private final AccountRepository accountRepository;

    private final Logger logger = LoggerFactory.getLogger(StreamService.class);
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    private final int TEN_MINUTE_TIMEOUT = 600;
    private final int NINE_MINUTE_TIMEOUT = 540;
    private final int MS_PER_S = 1000;
    private final StreamNotifier notifier;

    @Autowired
    public StreamService(StreamRepository streamRepository, AccountRepository accountRepository, StreamNotifier notifier) {
        this.streamRepository = streamRepository;
        this.accountRepository = accountRepository;
        this.notifier = notifier;
    }

    /**
     * Initialise a stream entity with a pending state
     * and start a timer to delete it if it isn't started.
     * @param stream stream object to save
     * @return newly created ID of stream
     */
    public Long initialiseStream(Livestream stream) {
        Long id = streamRepository.save(stream).getId();
        streamPendingTimeout(id, TEN_MINUTE_TIMEOUT);
        return id;
    }

    /**
     * Start timeout for a pending stream.
     * @param id ID of stream
     * @param timeoutSecs seconds to wait before checking stream status
     */
    public void streamPendingTimeout(long id, int timeoutSecs) {
        scheduler.schedule(() -> checkStreamPending(id), timeoutSecs, TimeUnit.SECONDS);
    }

    /**
     * Checks and deletes the stream if it is still pending.
     * @param id ID of stream to check
     */
    public void checkStreamPending(long id) {
        Livestream pendingStream = streamRepository.findById(id).orElse(null);
        if (pendingStream != null && pendingStream.getIsActive() == LivestreamState.PENDING) {
            streamRepository.delete(pendingStream);
            logger.info("Deleted pending stream with ID {}", id);
        }
    }

    /**
     * Changes state of livestream entity from pending to active.
     * @param streamId ID of stream to update
     */
    public void startStream(long streamId) {
        Livestream stream = streamRepository.findById(streamId).orElse(null);
        if (stream != null) {
            logger.info("Starting stream {}", stream.getStreamTitle());
            stream.setIsActive(LivestreamState.ACTIVE);
            stream.setStartTime(System.currentTimeMillis());
            streamRepository.save(stream);
        }
    }

    /**
     * Removes a stream from the database when the streamer ends the stream.
     * @param streamId ID of stream to update
     */
    public void endStream(long streamId) {
        notifier.handleEndStream(streamId);
        try {
            streamRepository.deleteById(streamId);
            logger.info("Deleted stream {}", streamId);
        } catch (EmptyResultDataAccessException | org.hibernate.StaleObjectStateException e) {
            logger.info("endStream: Stream {} was already deleted or stale", streamId);
        }
    }

    /**
     * Returns true if the user owns the livestream (userId matches stream's accountId).
     * @param userId ID of account to check
     * @param streamId ID of stream to check
     * @return true if user owns stream, false otherwise
     */
    public boolean userOwnsStream(Long userId, Long streamId) {
        Livestream livestream = streamRepository.findById(streamId).orElse(null);
        if (livestream == null || livestream.getAccount() == null) {
            return false;
        }
        return Objects.equals(livestream.getAccount().getId(), userId);
    }

    /**
     * Retrieve a stream by its ID.
     * @param streamId ID of stream to retrieve
     * @return Livestream if found, otherwise null
     */
    public Livestream getStreamById(long streamId) {
        return streamRepository.findById(streamId).orElse(null);
    }

    /**
     * Returns whether a user currently has an active stream
     * @param userId id of user to check
     * @return true if the user is streaming, false otherwise
     */
    public boolean isUserStreaming(long userId) {
        return streamRepository.existsByAccountIdAndIsActive(userId, LivestreamState.ACTIVE) || streamRepository.existsByAccountIdAndIsActive(userId, LivestreamState.PAUSED);
    }

    /**
     * Get the current count of active mock streams.
     * @return number of active streams
     */
    public int getCountOfMockStreams() {
        return streamRepository.countByIsMockData(true);
    }

    /**
     * Get a list of all active streams.
     * @return List of active Livestreams
     */
    public List<Livestream> getStreamsByGenre(String genre) {
        return streamRepository.findByStreamGenre(genre);
    }

    /**
     * Get the genre-specific streams for pagination
     * @return all genre-specific streams as a Page type
     */
    public Page<Livestream> getGenreSpecificLivestreams(String genre, Pageable pageable) {
        return streamRepository.findAllGenreSpecificStreams(genre, pageable);
    }

    /**
     * This method calculates the pagination for the renovation details page.
     * It uses the import spring data pagination module/object to get the total number of pages and the current page number.
     * @param model the model to add attributes to
     * @param pagedStreams the paginated renovation records
     * @param baseUrl the base URL for pagination links
     */
    public void calculateStreamPagination(Model model, Page<Livestream> pagedStreams, String baseUrl) {
        int totalPages = pagedStreams.getTotalPages();
        int currentPage = pagedStreams.getNumber() + 1; // Page is 0-indexed
        int pageSize = pagedStreams.getSize();
        int totalElements = (int) pagedStreams.getTotalElements();

        if (totalPages == 0) {
            nz.ac.canterbury.seng302.homehelper.service.DisplayRenovationsService.setUpPagination(model, 0, 0, 0, baseUrl, pageSize);
            return;
        }

        nz.ac.canterbury.seng302.homehelper.service.DisplayRenovationsService.setUpPagination(model, totalElements, currentPage, totalPages, baseUrl, pageSize);
    }

    /**
     * Returns whether a user currently has a pending stream.
     * @param userId id of user to check
     * @return true if the user has a pending stream, false otherwise
     */
    public boolean isUserStreamPending(long userId) {
        return streamRepository.existsByAccountIdAndIsActive(userId, LivestreamState.PENDING);
    }

    /**
     * Returns the livestream that corresponds to the accountId
     * @param accountId id of account to check
     * @return the specific livestream object
     */
    public Livestream getStreamByAccountId(long accountId) {
         Optional<Livestream> livestream  = streamRepository.findByAccount_Id(accountId);
         return livestream.orElse(null);
    }

    /**
     * Checks if the given stream is in the given state
     * @param streamId stream to check
     * @param state state to compare the stream to
     * @return true if given stream is in the given state
     */
    public boolean isStreamInState(long streamId, LivestreamState state) {
        return streamRepository.existsByIdAndIsActive(streamId, state);
    }

    /**
     * Pauses a livestream by setting its state to pause.
     * @param livestream the livestream to pause
     */
    public void pauseStream(Livestream livestream) {
        Optional<Livestream> fresh = streamRepository.findById(livestream.getId());
        if (fresh.isEmpty()) {
            logger.info("pauseStream: Stream {} already deleted", livestream.getId());
            return;
        }
        Livestream existing = fresh.get();

        if (!streamRepository.existsById(existing.getId())) {
            logger.info("pauseStream: Stream {} was deleted before pause could be saved", existing.getId());
            return;
        }

        existing.setIsActive(LivestreamState.PAUSED);
        existing.setTimeOfPause(System.currentTimeMillis());

        try {
            streamRepository.save(existing);
            logger.info("Paused stream {}", livestream.getStreamTitle());
        } catch (EmptyResultDataAccessException | org.hibernate.StaleObjectStateException e) {
            logger.info("pauseStream: Stream {} was already deleted or stale during pause", livestream.getId());
        }

        streamPauseTimeouts(existing);
    }

    /**
     * Resumes a paused stream by setting its state back to active.
     * @param livestream the livestream to resume
     */
    public void resumeStream(Livestream livestream, int timePaused) {
        Optional<Livestream> fresh = streamRepository.findById(livestream.getId());
        if (fresh.isEmpty()) {
            logger.info("resumeStream: Stream {} already deleted", livestream.getId());
            return;
        }
        Livestream existing = fresh.get();
        if (!streamRepository.existsById(existing.getId())) {
            logger.info("resumeStream: Stream {} was deleted before resume could be saved", existing.getId());
            return;
        }
        existing.setIsActive(LivestreamState.ACTIVE);
        existing.setTimeOfPause(null);
        existing.setStartTime(existing.getStartTime() + timePaused);
        try {
            streamRepository.save(existing);
            logger.info("Resumed stream {}", livestream.getStreamTitle());
        } catch (EmptyResultDataAccessException | org.hibernate.StaleObjectStateException e) {
            logger.info("resumeStream: Stream {} was already deleted or stale during resume", livestream.getId());
        }
    }

    /**
     * Sets the stream tab open for a livestream.
     * This is used to indicate that the stream tab is currently open in the UI.
     * @param livestream the livestream to update
     * @param open true if the stream tab is open, false otherwise
     */
    public void setStreamTabOpen(Livestream livestream, boolean open) {
        livestream.setStreamTabOpen(open);
        streamRepository.save(livestream);
        logger.info("Set stream tab open for stream {}", livestream.getStreamTitle());
    }

    /**
     * Starts the two timeouts for when a stream is paused
     * One will show a banner warning, the other removes the stream after
     * a 10-minute pause
     * @param livestream the livestream to set up schedulers for
     */
    public void streamPauseTimeouts(Livestream livestream) {
        scheduler.schedule(() -> checkStreamPauseBannerWarning(livestream.getId()), NINE_MINUTE_TIMEOUT, TimeUnit.SECONDS);

        scheduler.schedule(() -> {
            try {
                checkStreamPauseTimeout(livestream.getId());
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }, TEN_MINUTE_TIMEOUT, TimeUnit.SECONDS);
    }

    /**
     * This function checks if the current time has been longer than 9 minutes
     * If so, tells the streamer to display a warning banner
     * @param streamId Livestream to check
     */
    public void checkStreamPauseBannerWarning(Long streamId) {
        Livestream livestream = streamRepository.findById(streamId).orElse(null);
        if (livestream != null && livestream.getTimeOfPause() != null) {
            if (System.currentTimeMillis() >= livestream.getTimeOfPause() + (NINE_MINUTE_TIMEOUT * MS_PER_S)) {
                notifier.updateStreamerWithPauseWarningBanner(livestream.getId());
            }
        }
    }

    /**
     * This function checks if the current time has been longer than 10 minutes
     * If so, tells the streamer to end stream
     * @param streamId Livestream to check
     */
    public void checkStreamPauseTimeout(Long streamId) throws InterruptedException {
        Livestream livestream = streamRepository.findById(streamId).orElse(null);
        if (livestream != null && livestream.getTimeOfPause() != null) {
            if (System.currentTimeMillis() >= livestream.getTimeOfPause() + (TEN_MINUTE_TIMEOUT * MS_PER_S)) {
                notifier.updateStreamerWithStreamEnd(livestream.getId());

                int twoSecondTimeout = 2;
                Thread.sleep(twoSecondTimeout * MS_PER_S);
                endStream(livestream.getId());
            }
        }
    }

    /**
     * Sets the stream as errored, which is used to indicate that there has been an issue with the stream.
     * @param livestream the livestream to update
     * @param isErrored true if the stream is errored, false otherwise
     */
    public void setStreamErrored(Livestream livestream, boolean isErrored) {
        Optional<Livestream> fresh = streamRepository.findById(livestream.getId());
        if (fresh.isEmpty()) {
            logger.info("setStreamErrored: Stream {} already deleted", livestream.getId());
            return;
        }
        Livestream existing = fresh.get();

        if (!streamRepository.existsById(existing.getId())) {
            logger.info("setStreamErrored: Stream {} was deleted before errored could be saved", existing.getId());
            return;
        }

        existing.setErrored(isErrored);
        try {
            streamRepository.save(existing);
        } catch (EmptyResultDataAccessException | org.hibernate.StaleObjectStateException e) {
            logger.info("setStreamErrored: Stream {} was already deleted or stale during setErrored", livestream.getId());
        }
    }

    /**
     * Adds a donation to the stream and notifies viewers and streamer of the new donation.
     * @param streamId ID of the stream to add the donation to
     * @param amount Amount of the donation
     * @param message Message associated with the donation
     * @param donor Account of the donor
     */
    public void addDonationToStream(Long streamId, Long amount, String message, Account donor) {
        notifier.updateViewersAndStreamerWithNewDonation(streamId, amount, message, donor);
    }

    /**
     * Adds a chat message to a livestream and notifies all viewers of the new message.
     * @param livestream the livestream to add the message to
     * @param account the account sending the message
     * @param message the content of the message
     * @param donation boolean indicating whether the message should be highlighted
     */
    public void addChatMessage(Livestream livestream, Account account, String message, boolean donation) {
        ChatMessage chatMessage = new ChatMessage(livestream, account, message, donation);
        livestream.getMessages().add(chatMessage);
        streamRepository.save(livestream);

        notifier.sendChatMessage(livestream.getId(), chatMessage);
    }

    /**
     * Adds a chat message (not for a donation) to a livestream and notifies all viewers of the new message.
     * @param livestream the livestream to add the message to
     * @param account the account sending the message
     * @param message the content of the message
     */
    public void addChatMessage(Livestream livestream, Account account, String message) {
        addChatMessage(livestream, account, message, false);
    }

    /**
     * Updates the streamer's balance by adding the specified amount.
     * @param streamer Account of the streamer
     * @param amount Amount to add to the streamer's balance (in dollars)
     */
    public void updateStreamerBalance(Account streamer, int amount) {
        if (amount <= 0){
            throw new IllegalArgumentException("Amount to add cannot be negative or zero");
        }
        streamer.setWalletBalance(streamer.getWalletBalance() + amount);
        logger.info("Updated streamer {} balance by ${}", streamer.getUsername(), amount);
        accountRepository.save(streamer);
    }

    /**
     *
     * Updates the thumbnail to the given path
     * @param livestream livestream to update
     * @param path path of image to update
     */
    public void updateStreamThumbnailPath (Livestream livestream, String path) {
        livestream.setThumbnailPath(path);
        streamRepository.save(livestream);
    }

    /**
     *
     */
    public List<Livestream> getSubscribedStreams(List<Account> subscribedAccounts) {
        List<Livestream> result = new ArrayList<>();

        for (Account acc : subscribedAccounts) {
            List<Livestream> streams = streamRepository.findAllByAccount_Id(acc.getId());
            if (streams != null) result.addAll(streams);
        }

        return result.stream()
                .filter(ls -> ls.getIsActive() != LivestreamState.PENDING)
                .sorted(Comparator.comparing(Livestream::getId).reversed())
                .toList();
    }

}
