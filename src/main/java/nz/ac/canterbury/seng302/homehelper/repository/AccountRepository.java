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

    /**
     * Get all public accounts with pagination
     * @param pageable pagination parameters
     * @return paginated list of all public accounts
     */
    @Query("SELECT a FROM Account a WHERE a.isPrivate = false AND a.confirmed = true")
    Page<Account> findAllPublicAccounts(Pageable pageable);

}
