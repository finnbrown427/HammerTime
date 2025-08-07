package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.Livestream;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StreamRepository extends CrudRepository<Livestream, Long> {
    List<Livestream> getAllByStreamTitle(String streamTitle);

    List<Livestream> findByStreamGenre(String streamGenre);
}
