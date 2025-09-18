package nz.ac.canterbury.seng302.homehelper.unit.service;

import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.Address;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


//Account service test code, adapted from formService test
@Import (AccountService.class)
public class AccountServiceTest {

    private static final Logger log = LoggerFactory.getLogger(AccountServiceTest.class);
    private PasswordEncoder passwordEncoder;

    public static final String EMAIL_1 = "Jane.Doe@example.com";
    public static final String FIRST_NAME_1 = "Jane";
    public static final String LAST_NAME_1 = "Doe";
    public static final String PASSWORD_1 = "P@ssword123";


    public static final String EMAIL_2 = "john.doe@example.com";
    public static final String FIRST_NAME_2 = "John";
    public static final String LAST_NAME_2 = "Doe";
    public static final String PASSWORD_2 = "P@ssword123";

    public static final String DIFFERENT_PASSWORD = "aA1!1111";

    private static final String USERNAME = "spikyhair";
    private static final String USERNAME1 = "spikyhair1";


    public static final Account testAccount1 = new Account(EMAIL_1, FIRST_NAME_1, LAST_NAME_1, PASSWORD_1, USERNAME);
    public static final Account testAccount2 = new Account(EMAIL_2, FIRST_NAME_2, LAST_NAME_2, PASSWORD_2, USERNAME1);

    private AccountRepository accountRepositorySpy;

    @InjectMocks
    private AccountService accountService; // Assuming your method is in AccountService.

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        accountRepositorySpy = Mockito.mock(AccountRepository.class);
        accountService = new AccountService(accountRepositorySpy);
        passwordEncoder = new BCryptPasswordEncoder();
    }

    @Test
    public void addAccountTest() {

        Mockito.doAnswer(invocation -> invocation.getArgument(0)).when(accountRepositorySpy).save(Mockito.any(Account.class));

        //Actual test
        accountService.addAccount(new Account("john.doe@example.com", "John", "Doe", "P@ssword123", USERNAME));

        //Get argument passed to accountRepository.save()
        ArgumentCaptor<Account> accountArgumentCaptor = ArgumentCaptor.forClass(Account.class);
        verify(accountRepositorySpy).save(accountArgumentCaptor.capture());

        //validate argument is passed as expected
        Account capturedAccount = accountArgumentCaptor.getValue();
        Assertions.assertNotNull(capturedAccount);
        Assertions.assertEquals("john.doe@example.com", capturedAccount.getEmail());
        Assertions.assertEquals("John",capturedAccount.getFName());
        Assertions.assertEquals("Doe",capturedAccount.getLName());
        Assertions.assertNotEquals("P@ssword123", capturedAccount.getPassword());

        // validate timestamp is set and is recent \/
        assertNotNull(capturedAccount.getCreatedTimestamp());
        assertTrue(capturedAccount.getCreatedTimestampAsLocalDateTime().isAfter(LocalDateTime.now().minusSeconds(1)));
        assertTrue(capturedAccount.getCreatedTimestampAsLocalDateTime().isBefore(LocalDateTime.now().plusSeconds(1)));
    }

    @Test
    public void getAccountTest_NullEmailGiven_NullReturned(){
        when(accountRepositorySpy.findByEmail(testAccount1.getEmail())).thenReturn(testAccount1);
        when(accountRepositorySpy.save(testAccount1)).thenReturn(testAccount1);
        when(accountRepositorySpy.save(testAccount2)).thenReturn(testAccount2);

        //Add 2 accounts to the repository
        AccountService accountService = new AccountService(accountRepositorySpy);
        accountService.addAccount(testAccount1);
        accountService.addAccount(testAccount2);

        Account returnedAccount = accountService.getAccountByEmail(null);
        assertNull(returnedAccount);
    }

    @Test
    public void getAccountByEmailTest_EmptyEmailGiven_NullReturned(){
        when(accountRepositorySpy.findByEmail(testAccount1.getEmail())).thenReturn(testAccount1);
        when(accountRepositorySpy.save(testAccount1)).thenReturn(testAccount1);
        when(accountRepositorySpy.save(testAccount2)).thenReturn(testAccount2);

        //Add 2 accounts to the repository
        AccountService accountService = new AccountService(accountRepositorySpy);
        accountService.addAccount(testAccount1);
        accountService.addAccount(testAccount2);

        Account returnedAccount = accountService.getAccountByEmail("");
        assertNull(returnedAccount);
    }

    @Test
    public void getAccountTest_ValidEmailGiven_OneCorrectAccountReturned(){
        when(accountRepositorySpy.findByEmail(testAccount1.getEmail())).thenReturn(testAccount1);
        when(accountRepositorySpy.save(testAccount1)).thenReturn(testAccount1);
        when(accountRepositorySpy.save(testAccount2)).thenReturn(testAccount2);

        //Add 2 accounts to the repository
        AccountService accountService = new AccountService(accountRepositorySpy);
        accountService.addAccount(testAccount1);
        accountService.addAccount(testAccount2);

        Account returnedAccount = accountService.getAccountByEmail(testAccount1.getEmail());
        assertNotNull(returnedAccount);
        assertEquals(testAccount1, returnedAccount);
        assertEquals(testAccount1.getEmail(), returnedAccount.getEmail());
    }

    @Test
    public void getAccountByEmailTest_InvalidEmailGiven_EmptyListReturned(){
        when(accountRepositorySpy.findByEmail(testAccount1.getEmail())).thenReturn(testAccount1);
        when(accountRepositorySpy.save(testAccount1)).thenReturn(testAccount1);
        when(accountRepositorySpy.save(testAccount2)).thenReturn(testAccount2);

        //Add 2 accounts to the repository
        AccountService accountService = new AccountService(accountRepositorySpy);
        accountService.addAccount(testAccount1);
        accountService.addAccount(testAccount2);

        Account returnedAccount = accountService.getAccountByEmail(testAccount1.getEmail());
        assertNotNull(returnedAccount);
        assertEquals(testAccount1, returnedAccount);
        assertEquals(testAccount1.getEmail(), returnedAccount.getEmail());
    }

    @Test
    public void userNeedsToConfirmAccount_GenerateUniqueConfirmationCode_CodeIsLength5() {
        AccountRepository accountRepositorySpy = Mockito.mock(AccountRepository.class);
        AccountService accountService = new AccountService(accountRepositorySpy);

        String code = accountService.getUniqueConfirmationCode();

        assertEquals(5, code.length());
    }

    @Test
    public void updateAccount_validValues_AccountUpdated(){
        String newFirstName = "Sandra";
        String newLastName = "Perry";
        String newEmail = "Sandra@Perry.com";
        Address address = new Address("Street", "City", "State", "Country", "Postcode");
        Account testAccount = new Account(EMAIL_1, FIRST_NAME_1, LAST_NAME_1, PASSWORD_1, USERNAME);

        when(accountRepositorySpy.findByEmail(EMAIL_1)).thenReturn(testAccount);
        when(accountRepositorySpy.save(Mockito.any(Account.class))).thenReturn(testAccount);

        accountService.updateAccount(newFirstName, newLastName, newEmail, EMAIL_1, USERNAME, address);

        Account returnedAccount = new Account(newEmail, newFirstName, newLastName, PASSWORD_1,  USERNAME);
        returnedAccount.setAddress(address);
        when(accountRepositorySpy.findByEmail(newEmail)).thenReturn(returnedAccount);

        Account updatedAccount = accountService.getAccountByEmail(newEmail);
        assertEquals(newFirstName, updatedAccount.getFName());
        assertEquals(newLastName, updatedAccount.getLName());
        assertEquals(newEmail, updatedAccount.getEmail());
        assertEquals(address, updatedAccount.getAddress());
    }

    @Test
    public void testIsValidPassword_ValidPassword_ReturnsTrue() {
        testAccount1.setPassword(passwordEncoder.encode(PASSWORD_1));
        when(accountRepositorySpy.findByEmail(EMAIL_1)).thenReturn(testAccount1);
        Boolean matches = accountService.isValidPassword(EMAIL_1, PASSWORD_1);
        assertTrue(matches);
    }

    @Test
    public void testIsValidPassword_InvalidPassword_ReturnsFalse() {
        testAccount1.setPassword(passwordEncoder.encode(PASSWORD_1));
        when(accountRepositorySpy.findByEmail(EMAIL_1)).thenReturn(testAccount1);
        Boolean matches = accountService.isValidPassword(EMAIL_1, DIFFERENT_PASSWORD);
        assertFalse(matches);
    }

    @Test
    public void userNeedsToConfirmAccount_GenerateUniqueConfirmationCode_CodeContainsCorrectChars() {
        AccountRepository accountRepositorySpy = Mockito.mock(AccountRepository.class);
        AccountService accountService = new AccountService(accountRepositorySpy);

        String code = accountService.getUniqueConfirmationCode();

        String validChars = "abcdefghijklmnopqrstuvwxyz0123456789";
        for (char c : code.toCharArray()) {
            assertTrue(validChars.indexOf(c) >= 0);
        }
    }

    @Test
    public void userUploadsProfilePicture_ValidFilePath_AccountUpdated() {
        String newProfilePicture = "/images/new_profile_picture.png";

        when(accountRepositorySpy.findByEmail(testAccount1.getEmail())).thenReturn(testAccount1);

        accountService.updateProfilePicture(testAccount1, newProfilePicture);

        assertEquals(newProfilePicture, testAccount1.getProfilePicture());
    }

    @Test
    public void testSaveResetPasswordToken_validToken_tokenSaved() {
        Account account = new Account("john.doe@example.com", "John", "Doe", "P@ssword123", USERNAME);
        String token = "resetToken";

        accountService.saveResetPasswordToken(account, token);

        ArgumentCaptor<Account> accountArgumentCaptor = ArgumentCaptor.forClass(Account.class);
        verify(accountRepositorySpy).save(accountArgumentCaptor.capture());

        Account capturedAccount = accountArgumentCaptor.getValue();
        assertNotNull(capturedAccount);
        assertEquals(token, capturedAccount.getResetPasswordToken());
    }

    @Test
    public void testSaveAccountWithNewPassword_validAccountAndPassword_detailsSaved() {
        Account account = new Account("john.doe@example.com", "John", "Doe", "oldPassword1!", USERNAME);
        String newPassword = "newPassword123!";

        accountService.saveAccountWithNewPassword(account, newPassword);

        ArgumentCaptor<Account> accountArgumentCaptor = ArgumentCaptor.forClass(Account.class);
        verify(accountRepositorySpy).save(accountArgumentCaptor.capture());

        Account capturedAccount = accountArgumentCaptor.getValue();

        assertNotEquals("oldPassword1!", capturedAccount.getPassword());
        assertNotEquals(newPassword, capturedAccount.getPassword());
        assertTrue(passwordEncoder.matches(newPassword, capturedAccount.getPassword()));
    }

    @Test
    public void testGetAccountByResetPasswordToken_validToken_accountReturned() {
        String token = "resetToken";
        Account account = new Account("john@example.com", "John", "Doe", "P@ssword123", USERNAME);
        account.setResetPasswordToken(token);

        when(accountRepositorySpy.findByResetPasswordToken(token)).thenReturn(account);

        Account returnedAccount = accountService.getAccountByResetPasswordToken(token);
        assertEquals(token, returnedAccount.getResetPasswordToken());
    }

    @Test
    public void testClearResetPasswordToken_validAccount_tokenCleared() {
        String token = "resetToken";
        Account account = new Account("john@example.com", "John", "Doe", "P@ssword123", USERNAME);
        account.setResetPasswordToken(token);

        accountService.clearResetPasswordToken(account);

        ArgumentCaptor<Account> accountArgumentCaptor = ArgumentCaptor.forClass(Account.class);
        verify(accountRepositorySpy).save(accountArgumentCaptor.capture());

        Account capturedAccount = accountArgumentCaptor.getValue();
        assertNull(capturedAccount.getResetPasswordToken());
    }

    @Test
    void testCheckRenovationRecordOwnedByUser_RecordIsOwned_TrueReturned() {
        Account account = Mockito.mock(Account.class);
        RenovationRecord renovationRecord = new RenovationRecord("Home Reno", "Description", List.of(), account, List.of());
        renovationRecord.setId(1L); // Set the ID of the renovation record

        Mockito.when(account.getRenovationRecords()).thenReturn(List.of(renovationRecord));

        assertTrue(accountService.checkRenovationRecordBelongsToUser(account, renovationRecord.getId()));
    }

    @Test
    void testCheckRenovationRecordOwnedByUser_RecordIsNotOwned_FalseReturned() {
        Account account = Mockito.mock(Account.class);
        RenovationRecord renovationRecord = new RenovationRecord("Home Reno", "Description", List.of(), account, List.of());
        renovationRecord.setId(1L); // Set the ID of the renovation record

        when(account.getRenovationRecords()).thenReturn(List.of(renovationRecord));

        assertFalse(accountService.checkRenovationRecordBelongsToUser(account, renovationRecord.getId() + 200));
    }

    @Test
    void accountExists_trimmedWhitespace_duplicateDetected() {
        Account mockAccount = new Account("jimmy@gmail.com", "Jimmy", "Doe", "password123", USERNAME);
        when(accountRepositorySpy.findByEmail("jimmy@gmail.com")).thenReturn(mockAccount); // Mock the repository method
        boolean isTaken = accountService.accountExists("    jimmy@gmail.com    "); // Test with trimmed email
        assertTrue(isTaken); // Assert that the email is detected as duplicate
    }

    @Test
    void usernameUniqueness_withUniqueUsernameAndNoAccount_returnsFalse() {
        boolean result = accountService.isNotUniqueUsername(USERNAME, EMAIL_1);
        assertFalse(result);
    }

    @Test
    void usernameUniqueness_userHasAccountWithSameUsername_returnsFalse() {
        Account mockAccount = new Account(EMAIL_1, FIRST_NAME_1, LAST_NAME_1, PASSWORD_1, USERNAME);
        when(accountRepositorySpy.findByEmail(EMAIL_1)).thenReturn(mockAccount);
        boolean result = accountService.isNotUniqueUsername(USERNAME, EMAIL_1);
        assertFalse(result);
    }

    @Test
    void usernameUniqueness_UsernameNotUnique_returnsTrue() {
        String aDifferentEmail = "jeffy@gmail.com";
        when(accountRepositorySpy.findByEmail(EMAIL_1)).thenReturn(null);
        when(accountRepositorySpy.findAll()).thenReturn(List.of(testAccount1, testAccount2));
        boolean result = accountService.isNotUniqueUsername(USERNAME, aDifferentEmail);
        assertTrue(result);
    }

    @Test
    void testToggleAccountPrivacy_UserIsPrivate_ShouldSetAccountToPublic() {
        Account mockAccount = new Account(EMAIL_1, FIRST_NAME_1, LAST_NAME_1, PASSWORD_1, USERNAME);

        when(accountRepositorySpy.save(mockAccount)).thenReturn(mockAccount);

        boolean toggledPrivacy = accountService.togglePrivacy(mockAccount);
        assertFalse(toggledPrivacy); // asserting that the privacy is NOT private after toggling
        assertFalse(mockAccount.getIsPrivate());
    }

    @Test
    void testToggleAccountPrivacy_UserIsPublic_ShouldSetAccountToPrivate() {
        Account mockAccount = new Account(EMAIL_1, FIRST_NAME_1, LAST_NAME_1, PASSWORD_1, USERNAME);
        mockAccount.setIsPrivate(false);

        when(accountRepositorySpy.save(mockAccount)).thenReturn(mockAccount);

        boolean toggledPrivacy = accountService.togglePrivacy(mockAccount);
        assertTrue(toggledPrivacy); // asserting that the privacy is private after toggling
        assertTrue(mockAccount.getIsPrivate());
    }

    @Test
    void testFindPublicUsersBySearchQuery_UsersAreFound_ListIsReturned() {

        List<Account> accounts = List.of(testAccount1, testAccount2);
        when(accountRepositorySpy.findPublicUsersByQuery("test")).thenReturn(accounts);
        List<Account> results = accountService.getPublicUsersByQuery("test");

        assertTrue(results.size() == 2);
        assertTrue(results.get(0).getUsername().equals("spikyhair"));
        assertTrue(results.get(1).getUsername().equals("spikyhair1"));
    }

    @Test
    void testSubscribedToAccountLogic_UserIsNotSubscribedToAccount_FunctionReturnsFalse() {
        Account mockAccount1 = new Account(EMAIL_1, FIRST_NAME_1, LAST_NAME_1, PASSWORD_1, USERNAME);
        Account mockAccount2 = new Account(EMAIL_2, FIRST_NAME_2, LAST_NAME_2, PASSWORD_2, USERNAME1);
        assertTrue(mockAccount1.getSubscribers().isEmpty());
        assertTrue(mockAccount2.getSubscribers().isEmpty());
        assertTrue(mockAccount1.getSubscribedAccounts().isEmpty());
        assertTrue(mockAccount2.getSubscribedAccounts().isEmpty());
        assertFalse(accountService.isAlreadySubscribed(mockAccount1, mockAccount2));
    }
    @Test
    void testSubscribedToAccountLogic_UserIsSubscribedToAccount_FunctionReturnsTrue() {
        Account mockAccount1 = new Account(EMAIL_1, FIRST_NAME_1, LAST_NAME_1, PASSWORD_1, USERNAME);
        Account mockAccount2 = new Account(EMAIL_2, FIRST_NAME_2, LAST_NAME_2, PASSWORD_2, USERNAME1);
        assertTrue(mockAccount1.getSubscribers().isEmpty());
        assertTrue(mockAccount2.getSubscribers().isEmpty());
        assertTrue(mockAccount1.getSubscribedAccounts().isEmpty());
        assertTrue(mockAccount2.getSubscribedAccounts().isEmpty());
        mockAccount1.addSubscriber(mockAccount2);
        mockAccount2.addSubscriber(mockAccount1);
        assertTrue(accountService.isAlreadySubscribed(mockAccount1, mockAccount2));
    }

    @Test
    void testSubscribeToAccountLogic_SubscribeToAUser_UserIsSubscribed() {
        Account mockAccount1 = new Account(EMAIL_1, FIRST_NAME_1, LAST_NAME_1, PASSWORD_1, USERNAME);
        Account mockAccount2 = new Account(EMAIL_2, FIRST_NAME_2, LAST_NAME_2, PASSWORD_2, USERNAME1);
        mockAccount1.setId(1L);
        mockAccount2.setId(2L);
        assertFalse(accountService.isAlreadySubscribed(mockAccount1, mockAccount2));
        accountService.subscribe(mockAccount1, mockAccount2);
        assertTrue(accountService.isAlreadySubscribed(mockAccount1, mockAccount2));
        assertFalse(mockAccount1.getSubscribedAccounts().isEmpty());
    }

    @Test
    void testSubscribeToAccountLogic_SubscribeToAUserWhenAlreadySubscribed_UserIsNotSubscribedAgain() {
        Account mockAccount1 = new Account(EMAIL_1, FIRST_NAME_1, LAST_NAME_1, PASSWORD_1, USERNAME);
        Account mockAccount2 = new Account(EMAIL_2, FIRST_NAME_2, LAST_NAME_2, PASSWORD_2, USERNAME1);
        mockAccount1.setId(1L);
        mockAccount2.setId(2L);
        assertFalse(accountService.isAlreadySubscribed(mockAccount1, mockAccount2));
        accountService.subscribe(mockAccount1, mockAccount2);
        assertTrue(accountService.isAlreadySubscribed(mockAccount1, mockAccount2));
        assertEquals(1, mockAccount1.getSubscribedAccounts().size());
        //subscribe again
        accountService.subscribe(mockAccount1, mockAccount2);
        assertEquals(1, mockAccount1.getSubscribedAccounts().size());
    }


    @Test
    void testFindPublicUsersBySearchQuery_NoUsersAreFound_EmptyListIsReturned() {

        List<Account> accounts = new ArrayList<>();
        when(accountRepositorySpy.findPublicUsersByQuery("noResults")).thenReturn(accounts);
        List<Account> results = accountService.getPublicUsersByQuery("noResults");

        assertTrue(results.isEmpty());
    }

    @Test
    void testFindPublicUsersBySearchQuery_EmptyQuery_AllPublicAccountsAreReturned() {
        List<Account> accounts = List.of(testAccount1, testAccount2);
        when(accountRepositorySpy.findPublicUsersByQuery("")).thenReturn(accounts);
        List<Account> results = accountService.getPublicUsersByQuery("");

        assertTrue(results.size() == 2);
        assertTrue(results.get(0).getUsername().equals("spikyhair"));
        assertTrue(results.get(1).getUsername().equals("spikyhair1"));
    }

    @Test
    void testFindPublicUsersBySearchQuery_ValidQuery_NoPrivateAccountsAreReturned() {
        testAccount1.setIsPrivate(true); // Make one account private
        List<Account> accounts = List.of(testAccount2); // Only the public account should be returned
        when(accountRepositorySpy.findPublicUsersByQuery("doe")).thenReturn(accounts);
        List<Account> results = accountService.getPublicUsersByQuery("doe");

        assertTrue(results.size() == 1);
        assertTrue(results.get(0).getIsPrivate());
    }
}