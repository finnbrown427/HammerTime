package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.Livestream;
import nz.ac.canterbury.seng302.homehelper.repository.StreamRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Service class for Livestream entities, defined by the @link{Service} annotation
 * This class automatically links with @link{StreamRepository}
 */
@Service
public class StreamService {
    private final StreamRepository streamRepository;
    Logger logger = LoggerFactory.getLogger(StreamRepository.class);

    @Autowired
    public StreamService(StreamRepository streamRepository) {
        this.streamRepository = streamRepository;
    }

    public void save(Livestream stream) {
        streamRepository.save(stream);
    }
}
