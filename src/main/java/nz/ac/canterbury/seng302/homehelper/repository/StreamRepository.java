package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.Livestream;
import nz.ac.canterbury.seng302.homehelper.entity.LivestreamState;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;

import java.util.List;

@Repository
public interface StreamRepository extends CrudRepository<Livestream, Long> {
    List<Livestream> findByStreamGenre(String streamGenre);

    boolean existsByAccountIdAndIsActive(long userId, LivestreamState isActive);

    Optional<Livestream> findByAccount_Id(long accountId);

    List<Livestream> findAllByAccount_Id(long accountId);

    int countByIsMockData(boolean isMockData);

    @Query("SELECT l from Livestream l WHERE l.streamGenre = :genre AND l.isActive != " +
            "nz.ac.canterbury.seng302.homehelper.entity.LivestreamState.PENDING ORDER BY l.id DESC")
    Page<Livestream> findAllGenreSpecificStreams(@Param("genre") String genre, Pageable pageable);

    boolean existsByIdAndIsActive(long id, LivestreamState isActive);



}
