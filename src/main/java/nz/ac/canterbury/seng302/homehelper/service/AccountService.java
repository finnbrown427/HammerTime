package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.controller.AccountController;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;


/**
 * Service class for Users, defined by @link{Service} annotation/
 * This class links automatically with @Link{UserRepository}, see @link{Autowired} below
 */
@Service
@EnableScheduling
public class AccountService {
    private final AccountRepository ACCOUNT_REPOSITORY;
    private final PasswordEncoder PASSWORD_ENCODER;
    private static final String CONFIRMATION_CODE_CHARACTERS = "abcdefghijklmnopqrstuvwxyz0123456789";
    private static final int CONFIRMATION_CODE_LENGTH = 5;
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int TIMEOUT = 10;
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);



    @Autowired
    public AccountService(AccountRepository accountrepository) {
        this.ACCOUNT_REPOSITORY = accountrepository;
        this.PASSWORD_ENCODER = new BCryptPasswordEncoder();
    }

    /**
     * A method to retrieve a user's account in the database and validate a
     * plaintext password against the hashed password in the database.
     * If they don't match, false is returned
     * @param email user's email address to look up user in database
     * @param password user's plaintext passwords as entered in a login or edit password form
     * @return true if the password matches, false otherwise
     */
    public Boolean isValidPassword(String email, String password) {
        Account account = getAccount(email);
        String accountHashedPassword = account.getPassword();
        return PASSWORD_ENCODER.matches(password, accountHashedPassword);
    }

    /**
     * Gets user with inputted email from persistence
     * @param email email of user to retrieve
     * @return an account or null if no account exists
     */
    public Account getAccount(String email) {
        if (!(email == null || email.trim().isEmpty())) {
            return ACCOUNT_REPOSITORY.findByEmail(email);
        }
        return null;
    }

    /**
     * Gets user with inputted
     * @param id id of user to retrieve
     * @return an account or null if no account exists
     */
    public Account getAccountById(Long id) {
        if (id != null) {
            return ACCOUNT_REPOSITORY.findById(id).orElse(null);
        }
        return null;
    }

    /**
     * Gets all ids of users
     * co-pilot helped with this method
     * @return a list of ids of all users
     */
    public List<Long> getAllUserIds() {
        return StreamSupport.stream(ACCOUNT_REPOSITORY.findAll().spliterator(), false)
                .map(Account::getId)
                .collect(Collectors.toList());
    }

    /**
     * Gets user's confirmation status
     * @param id id of user to retrieve
     * @return confirmation status
     */
    public boolean isAccountConfirmed(Long id) {
        Account account = getAccountById(id);
        if (account != null) {
            return account.isConfirmed();
        }
        return false;
    }

    /**
     * Deletes an account with the given id
     * @param id id of the account to delete
     */
    public void deleteAccountById(Long id) {
        ACCOUNT_REPOSITORY.deleteById(id);
    }


    /**
     * Returns the current user's email address or null if they aren't authenticated
     * @return String email address
     */
    public String getCurrentUserEmail() {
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

    /**
     * Updates the user's details in the repository
     * @param firstName user's first name
     * @param lastName user's last name
     * @param newEmail user's new email address
     * @param oldEmail user's old email address, used to find user in database.
     * @return returns the newly created account
     */
    public Account updateAccount(String firstName, String lastName, String newEmail, String oldEmail) {
        ACCOUNT_REPOSITORY.updateAccountBy(firstName, lastName, newEmail, oldEmail);
        return this.getAccount(newEmail);
    }


    /**
     * Adds an account to persistence
     * @param account object to persist
     */
    public void addAccount(Account account) {
        account.setPassword(PASSWORD_ENCODER.encode(account.getPassword()));
        account.setCreatedTimestamp(LocalDateTime.now());

        String confirmationToken = getUniqueConfirmationCode();
        account.setConfirmationCode(confirmationToken);

        ACCOUNT_REPOSITORY.save(account);
    }

    /**
     * Checks if the account exists in DB
     * @param email the parameter we search by
     * @return true if account exists
     */
    public boolean accountExists(String email) {
        return !(getAccount(email) == null);
    }

    /**
     * Generates a random confirmation code that can then be used for user verification
     * @return a random string of length CONFIRMATION_CODE_LENGTH of a-z,1-9 characters
     */
    public String generateConfirmationCode() {
        StringBuilder code = new StringBuilder(CONFIRMATION_CODE_LENGTH);
        for (int i = 0; i < CONFIRMATION_CODE_LENGTH; i++) {
            int index = RANDOM.nextInt(CONFIRMATION_CODE_CHARACTERS.length());
            code.append(CONFIRMATION_CODE_CHARACTERS.charAt(index));
        }
        return code.toString();
    }

    public String getUniqueConfirmationCode() {
        String code = generateConfirmationCode();
        while (ACCOUNT_REPOSITORY.findByConfirmationCode(code) != null) {
            code = generateConfirmationCode();
        }
        return code;
    }

    public Account getAccountByConfirmationCode(String confirmationCode) {
        return ACCOUNT_REPOSITORY.findByConfirmationCode(confirmationCode);
    }

    /**
     * Checks if account has been confirmed from an email verification code that is linked to the account
     * @param account account to be checked
     * @param code verification code used to get the account matching the code (if any)
     * @return true if matches, otherwise false
     */
    public boolean confirmAccount(Account account, String code) {
        Account accountMatchingConfirmationCode = getAccountByConfirmationCode(code);

        if (accountMatchingConfirmationCode != null && Objects.equals(accountMatchingConfirmationCode.getId(), account.getId())) {
            account.setConfirmed(true);
            account.setConfirmationCode(null);
            account.revokeAuthority("ROLE_UNCONFIRMED");
            account.grantAuthority("ROLE_CONFIRMED");
            ACCOUNT_REPOSITORY.save(account);
            return true;
        }
        return false;
    }

    /**
     * Starts verification timeout, should be called after email sent
     */
    public void verificationTimeoutStart(long id) {
        // This starts the timeout for the user
        scheduler.schedule(() -> checkUnconfirmedUserTimeout(id), TIMEOUT, TimeUnit.MINUTES);
        // todo: testing
    }
    /**
     * Checks all users confirmation status and deletes unconfirmed users after 30 seconds
     */
    private void checkUnconfirmedUserTimeout(long id) {
        // Deletes the account (by id) that is unconfirmed after the timeout has run
        Account account = getAccountById(id);
        if (account.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_UNCONFIRMED"))) {
            deleteAccountById(id);
        }


        //todo: testing when these are implemented
        //todo: add error messages to the verification html
        //todo: confirm that this method is not repeatably called every {amount} of seconds


    }
}
