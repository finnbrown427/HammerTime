package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.Transaction;
import nz.ac.canterbury.seng302.homehelper.entity.TransactionType;
import nz.ac.canterbury.seng302.homehelper.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Service class for Transactions.
 */
@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");

    @Autowired
    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }


    /**
     * Makes two donation transactions: one for the donor and one for the streamer.
     * @param donor          The account of the donor.
     * @param streamer       The account of the streamer.
     * @param donationAmount The amount donated.
     * @param message        The message attached to the donation.
     */
    public void makeDonationTransaction(Account donor, Account streamer, Long donationAmount, String message) {
        String date = LocalDate.now().toString();
        String time = LocalTime.now().format(timeFormatter);

        Transaction donorsTransaction = new Transaction();
        donorsTransaction.setAccount(donor);
        donorsTransaction.setAmount(-donationAmount);
        donorsTransaction.setDate(date);
        donorsTransaction.setTime(time);
        donorsTransaction.setType(TransactionType.DONATION_TO);
        donorsTransaction.setUsername(streamer.getUsername());
        donorsTransaction.setMessage(message);
        transactionRepository.save(donorsTransaction);

        Transaction streamersTransaction = new Transaction();
        streamersTransaction.setAccount(streamer);
        streamersTransaction.setAmount(donationAmount);
        streamersTransaction.setDate(date);
        streamersTransaction.setTime(time);
        streamersTransaction.setType(TransactionType.DONATION_FROM);
        streamersTransaction.setUsername(donor.getUsername());
        streamersTransaction.setMessage(message);
        transactionRepository.save(streamersTransaction);
    }

    /**
     * Makes a top-up transaction for the given account.
     * @param account     The account to top up.
     * @param topUpAmount The amount to top up.
     */
    public void makeTopUpTransaction(Account account, Long topUpAmount) {
        String date = LocalDate.now().toString();
        String time = LocalTime.now().format(timeFormatter);
        Long dollarAmount = topUpAmount / 100;

        Transaction topUpTransaction = new Transaction();
        topUpTransaction.setAccount(account);
        topUpTransaction.setAmount(dollarAmount);
        topUpTransaction.setDate(date);
        topUpTransaction.setTime(time);
        topUpTransaction.setType(TransactionType.TOPUP);
        transactionRepository.save(topUpTransaction);
    }

    public List<Transaction> getAllTransactions(Long accountId) {
        return  transactionRepository.findByAccountId(accountId);
    }

    public void createMockTransactions(Account userAccount, Account other) {
        // Top-ups
        makeTopUpTransaction(userAccount, 15L);
        makeTopUpTransaction(userAccount, 25L);
        makeTopUpTransaction(other, 30L);
        makeTopUpTransaction(other, 50L);

// Donations from user to other
        makeDonationTransaction(userAccount, other, 65L, "You deserve it!");
        makeDonationTransaction(userAccount, other, 105L, "You rock!!");

// Donations from other to user
        makeDonationTransaction(other, userAccount, 15L, "You love it!");
        makeDonationTransaction(other, userAccount, 45L, "Keep it up!");
        makeDonationTransaction(other, userAccount, 75L, "Amazing!");

// Additional transactions for variety
        makeTopUpTransaction(userAccount, 40L);
        makeTopUpTransaction(other, 60L);

        makeDonationTransaction(userAccount, other, 85L, "Thanks for everything!");
        makeDonationTransaction(other, userAccount, 55L, "Much appreciated!");

    }
}
