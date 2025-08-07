package nz.ac.canterbury.seng302.homehelper.repository;

import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.Address;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;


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

}
