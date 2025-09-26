package nz.ac.canterbury.seng302.homehelper.unit.service;

import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.Transaction;
import nz.ac.canterbury.seng302.homehelper.entity.TransactionType;
import nz.ac.canterbury.seng302.homehelper.repository.TransactionRepository;
import nz.ac.canterbury.seng302.homehelper.service.TransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class TransactionServiceTest {
    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private TransactionService transactionService;

    private final int CENTS_CONVERSION = 100;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void makeDonationTransaction_savesTwoTransactionsWithCorrectFields() {
        Account donor = new Account("donor@example.com", "Donor", "User", "pass", "donorUser");
        donor.setId(1L);
        Account streamer = new Account("streamer@example.com", "Streamer", "User", "pass", "streamerUser");
        streamer.setId(2L);
        Long donationAmount = 67L;
        String message = "six sevennnnnnnn 😜😜";

        transactionService.makeDonationTransaction(donor, streamer, donationAmount, message);

        ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
        verify(transactionRepository, times(2)).save(captor.capture());
        var transactions = captor.getAllValues();

        Transaction donorTransaction = transactions.stream().filter(t -> t.getAccount().equals(donor)).findFirst().orElse(null);
        assertNotNull(donorTransaction);
        assertEquals(-donationAmount, donorTransaction.getAmount());
        assertEquals(TransactionType.DONATION_TO, donorTransaction.getType());
        assertEquals(streamer.getUsername(), donorTransaction.getUsername());
        assertEquals(message, donorTransaction.getMessage());

        Transaction streamerTransaction = transactions.stream().filter(t -> t.getAccount().equals(streamer)).findFirst().orElse(null);
        assertNotNull(streamerTransaction);
        assertEquals(donationAmount, streamerTransaction.getAmount());
        assertEquals(TransactionType.DONATION_FROM, streamerTransaction.getType());
        assertEquals(donor.getUsername(), streamerTransaction.getUsername());
        assertEquals(message, streamerTransaction.getMessage());
    }

    @Test
    void makeTopUpTransaction_savesTopUpTransactionWithCorrectFields() {
        Account account = new Account("user@example.com", "User", "Test", "pass", "userTest");
        account.setId(3L);
        Long topUpAmount = 67L * CENTS_CONVERSION;

        transactionService.makeTopUpTransaction(account, topUpAmount);

        ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
        verify(transactionRepository).save(captor.capture());
        Transaction transaction = captor.getValue();

        assertEquals(account, transaction.getAccount());
        assertEquals(topUpAmount / CENTS_CONVERSION, transaction.getAmount());
        assertEquals(TransactionType.TOPUP, transaction.getType());
    }
}