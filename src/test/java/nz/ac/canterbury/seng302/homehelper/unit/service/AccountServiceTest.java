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
import java.util.Arrays;
import java.util.List;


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
        Assertions.assertNotNull(capturedAccount);
        Assertions.assertEquals("john.doe@example.com", capturedAccount.getEmail());
        Assertions.assertEquals("John",capturedAccount.getFName());
        Assertions.assertEquals("Doe",capturedAccount.getLName());
        //TODO password check?

        // validate timestamp is set and is recent \/
        Assertions.assertNotNull(capturedAccount.getCreatedTimestamp());
        Assertions.assertTrue(capturedAccount.getCreatedTimestampAsLocalDateTime().isAfter(LocalDateTime.now().minusSeconds(1)));
        Assertions.assertTrue(capturedAccount.getCreatedTimestampAsLocalDateTime().isBefore(LocalDateTime.now().plusSeconds(1)));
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
        Assertions.assertNull(returnedAccount);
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
        Assertions.assertNull(returnedAccount);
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
        Assertions.assertNotNull(returnedAccount);
        Assertions.assertEquals(testAccount1, returnedAccount);
        Assertions.assertEquals(testAccount1.getEmail(), returnedAccount.getEmail());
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
        Assertions.assertNotNull(returnedAccount);
        Assertions.assertEquals(testAccount1, returnedAccount);
        Assertions.assertEquals(testAccount1.getEmail(), returnedAccount.getEmail());
    }

}
