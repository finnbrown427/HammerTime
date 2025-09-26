package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.Account;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


import java.util.List;


/**
 * User repository accessory using Spring's @Link{CrudRepository}.
 * These methods are provided without need for us to write implementation
 */
@Repository
public interface AccountRepository extends CrudRepository<Account, Long> {

    @Query("SELECT a FROM Account a where a.email = :email")
    Account findByEmail(@Param("email") String email);

    @Query("SELECT a FROM Account a where a.confirmationCode = :confirmationCode")
    Account findByConfirmationCode(String confirmationCode);

    @Query("SELECT a FROM Account a where a.resetPasswordToken = :resetPasswordToken")
    Account findByResetPasswordToken(String resetPasswordToken);

    @Query("SELECT a FROM Account a WHERE a.isPrivate = false AND LOWER(a.username) LIKE LOWER(CONCAT('%', :query, '%')) ORDER BY a.username ASC")
    List<Account> findPublicUsersByQuery(@Param("query") String query);

    @Query("""
    SELECT a FROM Account a
    WHERE a.isPrivate = false
      AND LOWER(a.username) LIKE LOWER(CONCAT('%', :query, '%'))
    ORDER BY a.username ASC
""")
    Page<Account> searchPublicUsersPageable(@Param("query") String query, Pageable pageable);
}

