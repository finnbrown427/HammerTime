package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.Livestream;
import nz.ac.canterbury.seng302.homehelper.entity.LivestreamState;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

import java.util.List;

@Repository
public interface StreamRepository extends CrudRepository<Livestream, Long> {
    List<Livestream> findByStreamGenre(String streamGenre);

    boolean existsByAccountIdAndIsActive(long userId, LivestreamState isActive);

    Optional<Livestream> findByAccount_Id(long accountId);

    int countByIsMockData(boolean isMockData);

    boolean existsByIdAndIsActive(long id, LivestreamState isActive);
}
