package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.Livestream;
import nz.ac.canterbury.seng302.homehelper.entity.LivestreamState;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface StreamRepository extends CrudRepository<Livestream, Long> {
    boolean existsByAccountIdAndIsActive(long userId, LivestreamState isActive);

    Optional<Livestream> findByAccount_Id(long accountId);
}
