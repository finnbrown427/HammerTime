package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Service class for Users, defined by @link{Service} annotation/
 * This class links automatically with @Link{UserRepository}, see @link{Autowired} below
 */
@Service
public class AccountService {
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    public Boolean validateAccount(String email, String password) {
        Account account = accountRepository.findByEmail(email);
        String accountHashedPassword = account.getPassword();
        return passwordEncoder.matches(password, accountHashedPassword);
    }

    /**
     * Gets user with inputted email from persistence
     * @param email email of user to retrieve
     * @return an account or null if no account exists
     */
    public Account getAccount(String email) {
        if (!(email == null || email.trim().isEmpty())) {
            return accountRepository.findByEmail(email);
        }
        return null;
    }

    public String getCurrentUserAccount() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated() && !(authentication instanceof AnonymousAuthenticationToken)) {
            Object principal = authentication.getPrincipal();
            if (principal instanceof UserDetails) {
                return ((UserDetails) principal).getUsername();
            }
            return principal.toString();
        }
        return null;
    }

    public Account updateAccount(String firstName, String lastName, String newEmail, String oldEmail) {
        accountRepository.updateAccountBy(firstName, lastName, newEmail, oldEmail);
        return this.getAccount(newEmail);
    }


    /**
     * Adds an account to persistence
     * @param account object to persist
     */
    public void addAccount(Account account) {
        account.setPassword(passwordEncoder.encode(account.getPassword()));
        account.setCreatedTimestamp(LocalDateTime.now());

        // account.grantAuthority("ROLE_UNCONFIRMED"); TODO: bring this back when the rest of confirmation code validation is implemented
        account.grantAuthority("ROLE_CONFIRMED");

        accountRepository.save(account);
    }

    /**
     * Checks if the account exists in DB
     * @param email the parameter we search by
     * @return true if account exists
     */
    public boolean accountExists(String email) {
        return !(getAccount(email) == null);
    }
}
