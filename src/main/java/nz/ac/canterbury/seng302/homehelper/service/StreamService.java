package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.Livestream;
import nz.ac.canterbury.seng302.homehelper.entity.LivestreamState;
import nz.ac.canterbury.seng302.homehelper.repository.StreamRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Service class for Livestream entities, defined by the @link{Service} annotation
 * This class automatically links with @link{StreamRepository}
 */
@Service
public class StreamService {
    private final StreamRepository streamRepository;
    Logger logger = LoggerFactory.getLogger(StreamRepository.class);
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    private final int TEN_MINUTE_TIMEOUT = 600;

    @Autowired
    public StreamService(StreamRepository streamRepository) {
        this.streamRepository = streamRepository;
    }

    public Long initialiseStream(Livestream stream) {
        Long id = streamRepository.save(stream).getId();
        streamPendingTimeout(id, TEN_MINUTE_TIMEOUT);
        return id;
    }

    /**
     * Start timeout for a pending stream
     * @param id id of stream
     * @param timeoutSecs amount of seconds to wait
     */
    public void streamPendingTimeout(long id, int timeoutSecs) {
        scheduler.schedule(() -> checkStreamPending(id), timeoutSecs, TimeUnit.SECONDS);
    }

    /**
     * Checks and deletes the stream if it is pending
     * @param id id of stream to check
     */
    public void checkStreamPending(long id) {
        Livestream pendingStream = streamRepository.findById(id);
        if ((pendingStream != null) && pendingStream.getIsActive() == LivestreamState.PENDING) {
            streamRepository.delete(pendingStream);
        }
    }
}
