package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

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

    @Query("SELECT f FROM RenovationRecord f WHERE f.account.id = :accountID")
    List<RenovationRecord> findByAccount(@Param("accountID") long accountID);

//    @Query("SELECT f FROM RenovationRecord f WHERE LOWER(f.name) LIKE LOWER(CONCAT('%', :name, '%')) AND f.account.id= :accountId")
//    List<RenovationRecord> findByNameContainingIgnoreCase(@Param("name") String name, @Param("accountID") long accountID);


}
