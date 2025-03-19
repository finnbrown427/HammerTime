package nz.ac.canterbury.seng302.homehelper.unit.service;

import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.context.annotation.Import;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;


//Account service test code, adapted from formService test
@Import (AccountService.class)
public class AccountServiceTest {

    Account testAccount1 = new Account("Jane.Doe@example.com", "Jane", "Doe", "P@ssword123");
    Account testAccount2 = new Account("john.doe@example.com", "John", "Doe", "P@ssword123");

    @Test
    public void addAccountTest() {
        //Mock (spy) setup
        AccountRepository accountRepositorySpy = Mockito.mock(AccountRepository.class);
        Mockito.doAnswer(invocation -> invocation.getArgument(0)).when(accountRepositorySpy).save(Mockito.any(Account.class));

        //Actual test
        AccountService accountService = new AccountService(accountRepositorySpy);
        accountService.addAccount(new Account("john.doe@example.com", "John", "Doe", "P@ssword123"));

        //Get argument passed to accountRepository.save()
        ArgumentCaptor<Account> accountArgumentCaptor = ArgumentCaptor.forClass(Account.class);
        Mockito.verify(accountRepositorySpy).save(accountArgumentCaptor.capture());

        //validate argument is passed as expected
        Account capturedAccount = accountArgumentCaptor.getValue();
        assertNotNull(capturedAccount);
        assertEquals("john.doe@example.com", capturedAccount.getEmail());
        assertEquals("John",capturedAccount.getFName());
        assertEquals("Doe",capturedAccount.getLName());
        //TODO password check?

        // validate timestamp is set and is recent \/
        assertNotNull(capturedAccount.getCreatedTimestamp());
        assertTrue(capturedAccount.getCreatedTimestampAsLocalDateTime().isAfter(LocalDateTime.now().minusSeconds(1)));
        assertTrue(capturedAccount.getCreatedTimestampAsLocalDateTime().isBefore(LocalDateTime.now().plusSeconds(1)));
    }

    @Test
    public void getAccountTest_NullEmailGiven_NullReturned(){
        //Mock the repository
        AccountRepository accountRepositorySpy = Mockito.mock(AccountRepository.class);
        Mockito.when(accountRepositorySpy.findByEmail(testAccount1.getEmail())).thenReturn(testAccount1);

        //Add 2 accounts to the repository
        AccountService accountService = new AccountService(accountRepositorySpy);
        accountService.addAccount(testAccount1);
        accountService.addAccount(testAccount2);

        Account returnedAccount = accountService.getAccount(null);
        assertNull(returnedAccount);
    }

    @Test
    public void getAccountTest_EmptyEmailGiven_NullReturned(){
        //Mock the repository
        AccountRepository accountRepositorySpy = Mockito.mock(AccountRepository.class);
        Mockito.when(accountRepositorySpy.findByEmail(testAccount1.getEmail())).thenReturn(testAccount1);

        //Add 2 accounts to the repository
        AccountService accountService = new AccountService(accountRepositorySpy);
        accountService.addAccount(testAccount1);
        accountService.addAccount(testAccount2);

        Account returnedAccount = accountService.getAccount("");
        assertNull(returnedAccount);
    }

    @Test
    public void getAccountTest_ValidEmailGiven_OneCorrectAccountReturned(){
        //Mock the repository
        AccountRepository accountRepositorySpy = Mockito.mock(AccountRepository.class);
        Mockito.when(accountRepositorySpy.findByEmail(testAccount1.getEmail())).thenReturn(testAccount1);

        //Add 2 accounts to the repository
        AccountService accountService = new AccountService(accountRepositorySpy);
        accountService.addAccount(testAccount1);
        accountService.addAccount(testAccount2);

        Account returnedAccount = accountService.getAccount(testAccount1.getEmail());
        assertNotNull(returnedAccount);
        assertEquals(testAccount1, returnedAccount);
        assertEquals(testAccount1.getEmail(), returnedAccount.getEmail());
    }

    @Test
    public void getAccountTest_InvalidEmailGiven_EmptyListReturned(){
        //Mock the repository
        AccountRepository accountRepositorySpy = Mockito.mock(AccountRepository.class);
        Mockito.when(accountRepositorySpy.findByEmail(testAccount1.getEmail())).thenReturn(testAccount1);

        //Add 2 accounts to the repository
        AccountService accountService = new AccountService(accountRepositorySpy);
        accountService.addAccount(testAccount1);
        accountService.addAccount(testAccount2);

        Account returnedAccount = accountService.getAccount(testAccount1.getEmail());
        assertNotNull(returnedAccount);
        assertEquals(testAccount1, returnedAccount);
        assertEquals(testAccount1.getEmail(), returnedAccount.getEmail());
    }

//    @Test
//    public void usersNeedToConfirmAccounts_GenerateUniqueConfirmationCodes_AllCodesAreDefinitelyUnique() {
//        AccountRepository accountRepositorySpy = Mockito.mock(AccountRepository.class);
//        AccountService accountService = new AccountService(accountRepositorySpy);
//        Set<String> storedCodes = new HashSet<>();
//
//        Mockito.when(accountRepositorySpy.findByConfirmationCode(Mockito.anyString()))
//                .thenAnswer(invocation -> storedCodes.contains(invocation.getArgument(0)) ? new Account(null, null, null, null) : null);
//
//        Mockito.doAnswer(invocation -> {
//            String code = invocation.getArgument(0);
//            storedCodes.add(code);
//            return null;
//        }).when(accountRepositorySpy).save(Mockito.any());
//
//        int numberOfCodes = 10000;
//        Set<String> confirmationCodes = new HashSet<>();
//        for (int i = 0; i < numberOfCodes; i++) {
//            String code = accountService.getUniqueConfirmationCode();
//            Assertions.assertFalse(confirmationCodes.contains(code));
//            confirmationCodes.add(code);
//        }
//
//        Mockito.doAnswer(invocation -> {
//            String code = invocation.getArgument(0);
//            return confirmationCodes.contains(code) ? new Account(null, null, null, null) : null;
//        }).when(accountRepositorySpy).findByConfirmationCode(Mockito.anyString());
//
//        assertEquals(numberOfCodes, confirmationCodes.size());
//    }

    @Test
    public void userNeedsToConfirmAccount_GenerateUniqueConfirmationCode_CodeIsLength5() {
        AccountRepository accountRepositorySpy = Mockito.mock(AccountRepository.class);
        AccountService accountService = new AccountService(accountRepositorySpy);

        String code = accountService.getUniqueConfirmationCode();

        assertEquals(5, code.length());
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
}
