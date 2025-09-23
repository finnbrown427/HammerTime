package nz.ac.canterbury.seng302.homehelper.service;

import jakarta.mail.MessagingException;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.Address;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import  nz.ac.canterbury.seng302.homehelper.service.EmailService;
import org.springframework.data.domain.Pageable;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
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
    private final AccountRepository accountRepository;
    private EmailService EMAIL_SERVICE;
    private static final String CONFIRMATION_CODE_CHARACTERS = "abcdefghijklmnopqrstuvwxyz0123456789";
    private static final int CONFIRMATION_CODE_LENGTH = 5;
    private static final SecureRandom RANDOM = new SecureRandom();
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    @Autowired
    public AccountService(AccountRepository accountrepository, EmailService emailService, AccountRepository accountRepository) {
        this.ACCOUNT_REPOSITORY = accountrepository;
        this.PASSWORD_ENCODER = new BCryptPasswordEncoder();
        this.EMAIL_SERVICE = emailService;
        this.accountRepository = accountRepository;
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
        Account account = getAccountByEmail(email);
        String accountHashedPassword = account.getPassword();
        return PASSWORD_ENCODER.matches(password, accountHashedPassword);
    }

    /**
     * Gets user with inputted email from persistence
     * @param email email of user to retrieve
     * @return an account or null if no account exists
     */
    public Account getAccountByEmail(String email) {
        if (!(email == null || email.trim().isEmpty())) {
            return ACCOUNT_REPOSITORY.findByEmail(email);
        }
        return null;
    }

    /**
     * Temporary method to create a mock donor account to make mock transactions
     * @return donor account
     */
   public Account createMockAccount() {
        Account donorAccount = null;
        donorAccount = getAccountByEmail("donor@donor.com");
        if (donorAccount == null) {
            donorAccount =  new Account("donor@donor.com", "johnthegoat", "", "aA1!1111", "@john_the_goat");
            return accountRepository.save(donorAccount);
        }
        return donorAccount;
   }

    /**
     * Gets user with inputted id from persistence
     * @param id email of user to retrieve
     * @return an account or null if no account exists
     */
    public Account getAccountById(Long id) {
        if (id == null) {
            return null;
        }
        return ACCOUNT_REPOSITORY.findById(id).orElse(null);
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
     * @param address updated address object to store
     * @return returns the newly created account
     */
    @Transactional
    public Account updateAccount(String firstName, String lastName, String newEmail, String oldEmail, String username, Address address) {
        Account account = getAccountByEmail(oldEmail); // Have to update account within the method rather than repository so changes are reflected in cached data
        if (account != null) {
            account.setFName(firstName);
            account.setLName(lastName);
            account.setEmail(newEmail);
            account.setAddress(address);
            account.setUsername(username);
            ACCOUNT_REPOSITORY.save(account);
        }
        return account;
    }

    /**
     * sets the User's new password and saves the account to the database
     * @param account User's account
     * @param newPassword User's new password in plain text
     */
    public void saveAccountWithNewPassword(Account account, String newPassword) {
        account.setPassword(PASSWORD_ENCODER.encode(newPassword));
        ACCOUNT_REPOSITORY.save(account);
    }

    /**
     * Deletes address from an account
     * @param account account to delete address from
     */
    public void deleteAddressFromAccount (Account account) {
        account.setAddress(null);
        ACCOUNT_REPOSITORY.save(account);
    }


    /**
     * Adds an account to persistence
     * @param account object to persist
     * @return returns the id of the newly created account
     */
    public Long addAccount(Account account) {
        account.setPassword(PASSWORD_ENCODER.encode(account.getPassword()));
        account.setCreatedTimestamp(LocalDateTime.now());
        String confirmationToken = getUniqueConfirmationCode();
        account.setConfirmationCode(confirmationToken);

        return ACCOUNT_REPOSITORY.save(account).getId();
    }

    /**
     * Trims the email
     * Checks if the account exists in DB
     * @param email the parameter we search by
     * @return true if account exists
     */
    public boolean accountExists(String email) {
        if (email != null) {
            email = email.trim();
        }
        return !(getAccountByEmail(email) == null);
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

    /**
     * Generates a unique confirmation code that is not already in use
     * @return a unique confirmation code
     */
    public String getUniqueConfirmationCode() {
        String code = generateConfirmationCode();
        while (ACCOUNT_REPOSITORY.findByConfirmationCode(code) != null) {
            code = generateConfirmationCode();
        }
        return code;
    }

    /**
     * Gets an account by the confirmation code
     * @param confirmationCode the code to search by
     * @return the account if it exists, otherwise null
     */
    public Account getAccountByConfirmationCode(String confirmationCode) {
        return ACCOUNT_REPOSITORY.findByConfirmationCode(confirmationCode);
    }

    /**
     * Checks if account has been confirmed from an email verification code that is linked to the account
     * @param account account to be checked
     * @param code verification code used to get the account matching the code (if any)
     * @return true if matches, otherwise false
     */
    public boolean confirmAccount(Account account, String code, Model model) {
        Account accountMatchingConfirmationCode = getAccountByConfirmationCode(code);

        if (accountMatchingConfirmationCode != null && Objects.equals(accountMatchingConfirmationCode.getId(), account.getId())) {
            account.setConfirmed(true);
            account.setConfirmationCode(null);
            account.revokeAuthority("ROLE_UNCONFIRMED");
            account.grantAuthority("ROLE_CONFIRMED");
            ACCOUNT_REPOSITORY.save(account);
            return true;
        }

        List<String> codeInputs = Arrays.asList("code1Class", "code2Class", "code3Class", "code4Class", "code5Class");
        for (String codeInput : codeInputs) {
            model.addAttribute(codeInput, "custom-is-invalid");
        }

        model.addAttribute("codeError", "Signup code invalid");

        return false;
    }

    /**
      * Starts verification timeout, should be called after email sent
      * @param id the id of the user
      * @param timeoutSecs the timeout duration in seconds
      */
    public void verificationTimeoutStart(long id, int timeoutSecs) {
        // This starts the timeout for the user
        scheduler.schedule(() -> checkUnconfirmedUserTimeout(id), timeoutSecs, TimeUnit.SECONDS);
    }
    /**
     * Checks all users confirmation status and deletes unconfirmed users after 30 seconds
     * @param id the id of the user
     */
    private void checkUnconfirmedUserTimeout(long id) {
        // Deletes the account (by id) that is unconfirmed after the timeout has run
        Account account = getAccountById(id);
        if (account.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_UNCONFIRMED"))) {
            deleteAccountById(id);
        }
    }

    /**
     * Starts the reset password token timeout
     * @param token the token to start the timeout for
     * @param timeoutSecs the timeout duration in seconds
     */
    public void resetPasswordTokenTimeoutStart(String token, int timeoutSecs) {
        scheduler.schedule(() -> checkResetPasswordTokenTimeout(token), timeoutSecs, TimeUnit.SECONDS);
    }

    /**
     * Checks if the reset password token has timed out and clears it if it has
     * @param token the token to check
     */
    public void checkResetPasswordTokenTimeout(String token) {
        Account account = getAccountByResetPasswordToken(token);
        if (account != null) {
            clearResetPasswordToken(account);
        }
    }

    /**
     * Saves a reset password token to the account
     * @param account account to save the token to
     * @param token the token to save
     */
    public void saveResetPasswordToken(Account account, String token) {
        account.setResetPasswordToken(token);
        ACCOUNT_REPOSITORY.save(account);
    }
    /**
     * Updates the user's details in the repository
     * @param account user's first name
     * @param profilePicture user's last name
     */
    public void updateProfilePicture(Account account, String profilePicture) {
        account.setProfilePicture(profilePicture);
        ACCOUNT_REPOSITORY.save(account);
    }



    /**
     * Gets an account by the reset password token
     * @param token the token to search by
     * @return the account if it exists, otherwise null
     */
    public Account getAccountByResetPasswordToken(String token) {
        return ACCOUNT_REPOSITORY.findByResetPasswordToken(token);
    }

    /**
     * Clears the reset password token from the account
     * @param account account to clear the token from
     */
    public void clearResetPasswordToken(Account account) {
        account.setResetPasswordToken(null);
        ACCOUNT_REPOSITORY.save(account);
    }

    /**
     * Checks if renovation record belongs to the user
     * @param account the account to check
     * @param renovationId the renovation record id to check
     * @return true if the renovation record belongs to the user, false otherwise
     */
    public boolean checkRenovationRecordBelongsToUser(Account account, Long renovationId) {
        return account.getRenovationRecords().stream().anyMatch(renovationRecord -> renovationRecord.getId().equals(renovationId));
    }

    /**
     * Checks if a user is currently authenticated (logged in).
     * @return true if a user is authenticated, false otherwise
     */
    public boolean isUserLoggedIn() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
    }

    /**
     * Return true if the username is taken by any account that isn't the one identified by the email
     * @param newUsername the new username to check for uniqueness
     * @param email user's email address to verify whether their account already exists and if the chosen new username matches their old username
     * @return true if the username is not unique.
     */
    public boolean isNotUniqueUsername(String newUsername, String email) {
        Account account = getAccountByEmail(email);

        // Check username uniqueness against all accounts except current one
        Iterable<Account> accounts = ACCOUNT_REPOSITORY.findAll();

        return StreamSupport.stream(accounts.spliterator(), false)
                .anyMatch(a -> a.getUsername().equals(newUsername) &&
                        (account == null || !a.getEmail().equals(account.getEmail())));
    }
    /**
     * Toggles a users stored privacy value
     * @param account the account to toggle
     * @return updated privacy boolean value
     */
    public boolean togglePrivacy(Account account) {
        boolean newPrivacy = !account.getIsPrivate();
        account.setIsPrivate(newPrivacy);
        ACCOUNT_REPOSITORY.save(account);
        return newPrivacy;
    }

    /**
     * Updates the wallet balance of the user with the given account ID by the specified amount.
     * @param accountID the ID of the account to update
     * @param amount the amount to add to the wallet balance
     */
    public void updateWalletBalance(Long accountID, Long amount) {
        amount = amount / 100;
        Account account = getAccountById(accountID);
        if (account != null) {
            account.setWalletBalance(account.getWalletBalance() + amount.intValue());
            ACCOUNT_REPOSITORY.save(account);
        }
    }

    /**
     * Gets the list of subscribers for a user account
     * @param accountId the ID of the account to get subscribers for
     * @return list of subscriber accounts or empty list if none
     */
    public List<Account> getAccountSubscribers(Long accountId) {
        Account account = getAccountById(accountId);
        if (account != null && account.getSubscribers() != null) {
            return account.getSubscribers();
        }
        return new ArrayList<>();
    }

    /**
     * Gets the count of subscribers for a user account
     * @param accountId the ID of the account to count subscribers for
     * @return the number of subscribers
     */
    public int getSubscriberCount(Long accountId) {
        return getAccountSubscribers(accountId).size();
    }

    /**
     * Gets the list of accounts that the user is subscribed to
     * @param accountId the ID of the account to get subscriptions for
     * @return list of accounts the user is subscribed to or empty list if none
     */
    public List<Account> getAccountSubscriptions(Long accountId) {
        Account account = getAccountById(accountId);
        if (account != null && account.getSubscribedAccounts() != null) {
            return account.getSubscribedAccounts();
        }
        return new ArrayList<>();
    }

    /**
     * Gets the count of accounts the user is subscribed to
     * @param accountId the ID of the account to count subscriptions for
     * @return the number of subscriptions
     */
    public int getSubscriptionCount(Long accountId) {
        return getAccountSubscriptions(accountId).size();
    }

    /**
     * Subscribe to a user by first checking we aren't already subscribed and then adding the subscribed user to subscribed list and subscriber to the subscribed account's list.
     * @param currentUser logged in user's account
     * @param accountToSubscribeTo user to subscribe to
     */
    public void subscribe(Account currentUser, Account accountToSubscribeTo) {
        boolean alreadySubscribed = isAlreadySubscribed(currentUser, accountToSubscribeTo);
        if (!alreadySubscribed && (!Objects.equals(currentUser.getId(), accountToSubscribeTo.getId()))) {
            accountToSubscribeTo.addSubscriber(currentUser);
            currentUser.addSubscribedAccount(accountToSubscribeTo);
            ACCOUNT_REPOSITORY.save(accountToSubscribeTo);
            ACCOUNT_REPOSITORY.save(currentUser);
            try {
                EMAIL_SERVICE.sendSubscribeConfirmationEmail(currentUser.getEmail(), accountToSubscribeTo.getUsername());
            } catch (MessagingException e) {}
        }
    }

    /**
     * returns true if the subscriber is already on the subscribed list of the other account
     * @param subscriber logged in user's account
     * @param accountToSubscribeTo user to subscribe to
     * @return true if already subscribed
     */
    public boolean isAlreadySubscribed(Account subscriber, Account accountToSubscribeTo) {
        return accountToSubscribeTo.getSubscribers().stream().anyMatch(a -> Objects.equals(a.getId(), subscriber.getId()));
    }


    /**
     * Search for public accounts - MOCK IMPLEMENTATION
     * Returns all public accounts regardless of query for testing purposes
     * @param query the search query (ignored in mock implementation)
     * @param pageable pagination parameters (ignored for now)
     * @return list of all public accounts without pagination
     */
    public List<Account> searchPublicAccounts(String query, Pageable pageable) {
        return (List<Account>) ACCOUNT_REPOSITORY.findAllPublicAccounts();
    }

}
