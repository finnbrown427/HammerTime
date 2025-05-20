package nz.ac.canterbury.seng302.homehelper.repository;

import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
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
    List<RenovationRecord> findByIsPublicTrueOrderByCreatedTimestampDesc();

    // Add this method to enable pagination for public records
    @Query("SELECT r FROM RenovationRecord r WHERE r.isPublic = true ORDER BY r.createdTimestamp DESC")
    Page<RenovationRecord> findByIsPublicTrueOrderByCreatedTimestampDesc(Pageable pageable);

    @Query("SELECT DISTINCT r FROM RenovationRecord r " +
            "WHERE r.isPublic = true OR r.account.id = :accountId")
    Page<RenovationRecord> findAllOwnedOrPublicRecords(@Param("accountId") Long accountId, Pageable pageable);


    @Query("SELECT f FROM RenovationRecord f WHERE f.account.id = :accountID")
    List<RenovationRecord> findByAccount(@Param("accountID") long accountID);

    @Modifying
    @Transactional
    @Query("UPDATE RenovationRecord r SET " +
            "r.renovationDescription = COALESCE(:description, r.renovationDescription), " +
            "r.name = COALESCE(:name, r.name) " +
            "WHERE r.id = :id")
    void update(@Param("description") String description, @Param("name") String name, @Param("id") long id);

    // ChatGPT helped fix this SQL query
    @Query("SELECT r FROM RenovationRecord r WHERE r.account.id = :accountId AND " +
            "(LOWER(r.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(r.renovationDescription) LIKE LOWER(CONCAT('%', :query, '%')))")
    List<RenovationRecord> findByAccountIdAndQuery(@Param("accountId") Long accountId,
                                                   @Param("query") String query);

    @Query("SELECT r from RenovationRecord r WHERE r.isPublic = true AND" +
            "(LOWER(r.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(r.renovationDescription) LIKE LOWER(CONCAT('%', :query, '%')))")
    List<RenovationRecord> findByPublicAndQuery(@Param("query") String query);

    @Query("SELECT r FROM RenovationRecord r WHERE r.account.id = :accountId AND " +
            "(LOWER(r.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(r.renovationDescription) LIKE LOWER(CONCAT('%', :query, '%')))")
    Page<RenovationRecord> findByAccountIdAndQuery(@Param("accountId") Long accountId,
                                                   @Param("query") String query,
                                                   Pageable pageable);

    @Query("SELECT r FROM RenovationRecord r WHERE r.isPublic = true AND " +
            "(LOWER(r.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(r.renovationDescription) LIKE LOWER(CONCAT('%', :query, '%')))")
    Page<RenovationRecord> findByPublicAndQuery(@Param("query") String query,
                                                Pageable pageable);

    @Query("SELECT r FROM RenovationRecord r JOIN r.tags t WHERE r.account.id = :accountId AND " +
            "LOWER(t.name) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<RenovationRecord> findByAccountIdAndTagQuery(@Param("accountId") Long accountId,
                                                      @Param("query") String tagQuery);

    @Query("SELECT r FROM RenovationRecord r JOIN r.tags t WHERE r.isPublic = true AND " +
            "LOWER(t.name) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<RenovationRecord> findByPublicAndTagQuery(@Param("query") String tagQuery);

    long countByAccountAndIsPublic(Account account, boolean isPublic);
}
