package nz.ac.canterbury.seng302.homehelper.unit.service;


import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceWalletTest {

    @Mock
    AccountRepository accountRepository;

    @Spy
    @InjectMocks
    AccountService accountService;

    @Test
    void updateWalletBalance_existingAccount_addsConvertedDollars_andSaves() {
        Account acct = new Account("a@b.c", "A", "B", "p", "u");
        acct.setWalletBalance(1_000);

        doReturn(acct).when(accountService).getAccountById(42L);

        accountService.updateWalletBalance(42L, 500L); // 500c -> $5

        assertThat(acct.getWalletBalance()).isEqualTo(1_005);
        verify(accountRepository).save(acct);
    }

    @Test
    void updateWalletBalance_existingAccount_99cAddsZeroDollars_dueToIntegerDivision() {
        Account acct = new Account("a@b.c", "A", "B", "p", "u");
        acct.setWalletBalance(1_000);

        doReturn(acct).when(accountService).getAccountById(42L);

        accountService.updateWalletBalance(42L, 99L); // 99/100 -> 0

        assertThat(acct.getWalletBalance()).isEqualTo(1_000);
        verify(accountRepository).save(acct); // still saved
    }

    @Test
    void updateWalletBalance_negativeAmount_debitsBalance() {
        Account acct = new Account("a@b.c", "A", "B", "p", "u");
        acct.setWalletBalance(1_000);

        doReturn(acct).when(accountService).getAccountById(42L);

        accountService.updateWalletBalance(42L, -250L); // -250c -> -$2

        assertThat(acct.getWalletBalance()).isEqualTo(998);
        verify(accountRepository).save(acct);
    }

    @Test
    void updateWalletBalance_nullAccount_doesNotSave() {
        doReturn(null).when(accountService).getAccountById(99L);

        accountService.updateWalletBalance(99L, 500L);

        verify(accountRepository, never()).save(any());
    }
}
