package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.Livestream;
import nz.ac.canterbury.seng302.homehelper.entity.LivestreamState;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StreamRepository extends CrudRepository<Livestream, Long> {
    List<Livestream> getAllByStreamTitle(String streamTitle);

    @Query("SELECT s FROM Livestream s where s.id = :id")
    Optional<Livestream> findById(@Param("id") long id);

    boolean existsByAccountIdAndIsActive(long userId, LivestreamState isActive);
}
