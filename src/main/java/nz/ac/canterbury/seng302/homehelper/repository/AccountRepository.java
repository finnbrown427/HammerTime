package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.Address;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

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

    @Query("SELECT (a.username, a.profilePicture, a.subscribers) " +
            "FROM Account a " +
            "WHERE a.isPrivate = false " +
            "AND LOWER(a.username) LIKE LOWER(CONCAT('%', :query, '%')) " +
            "ORDER BY a.username ASC")
    List<Account> findPublicUsersByQuery(@Param("searchTerm") String query);
}
