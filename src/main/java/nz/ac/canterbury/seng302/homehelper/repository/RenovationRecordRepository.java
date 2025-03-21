package nz.ac.canterbury.seng302.homehelper.repository;

import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * RenovationRecord repository accessor using Spring's @link{CrudRepository}.
 * These (basic) methods are provided for us without the need to write our own implementations
 */
@Repository
public interface RenovationRecordRepository extends CrudRepository<RenovationRecord, Long> {
    Optional<RenovationRecord> findById(long id);
    List<RenovationRecord> findAll();

    @Query("SELECT f FROM RenovationRecord f WHERE LOWER(f.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<RenovationRecord> findByNameContainingIgnoreCase(@Param("name") String name);

//    @Modifying
//    @Transactional
//    @Query("insert into renovation_record r (account_id, created_timestamp, renovation_description, name) values(r.account_id = :id, r.timestamp = :timestamp, r.renovation_description = description, r.name = name"))
//    void addRenovationRecord(@Param("account_id") Long account_id, @Param("timestamp") LocalDateTime timestamp, @Param("description") String description, @Param("name") String name);


}
