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
import java.util.stream.Collectors;

/**
 * Service class for Transactions.
 */
@Service
public class TransactionService {
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final TransactionRepository transactionRepository;
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");

    @Autowired
    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    /**
     * Pads single digit days and months in a date string with leading zeros.
     * @param date the date string in "d/M/yyyy" or "dd/MM/yyyy" format
     * @return the padded date string in "dd/MM/yyyy" format
     */
    private String padDateString(String date) {
        if (date == null || date.isEmpty()) {
            return date;
        }

        String[] parts = date.split("/");
        if (parts.length == 3) {
            // Pad day and month with leading zeros if needed
            String day = parts[0].length() == 1 ? "0" + parts[0] : parts[0];
            String month = parts[1].length() == 1 ? "0" + parts[1] : parts[1];
            String year = parts[2];
            return day + "/" + month + "/" + year;
        }
        return date;
    }

    /**
     * A helper function to filter transactions by daterange and type
     * @param transactions list of all transactions
     * @param fromDate from date
     * @param toDate to date
     * @param transactionType type of transactions
     * @return a list of filtered transactions
     */
    public List<Transaction> filter(List<Transaction> transactions, String fromDate, String toDate, String transactionType) {
        List<Transaction> result = transactions;

        if ((fromDate != null && !fromDate.isEmpty()) || (toDate != null && !toDate.isEmpty())) {
            result = result.stream().filter(t -> {
                LocalDate transactionDate = LocalDate.parse(padDateString(t.getDate()), formatter);

                boolean matchesFromDate = true;
                boolean matchesToDate = true;

                if (fromDate != null && !fromDate.isEmpty()) {
                    LocalDate from = LocalDate.parse(padDateString(fromDate), formatter);
                    matchesFromDate = !transactionDate.isBefore(from);
                }

                if (toDate != null && !toDate.isEmpty()) {
                    LocalDate to = LocalDate.parse(padDateString(toDate), formatter);
                    matchesToDate = !transactionDate.isAfter(to);
                }

                return matchesFromDate && matchesToDate;
            }).collect(Collectors.toList());
        }
        if (transactionType != null) {
            result = result.stream().filter(t -> t.getType().getValue() == Integer.parseInt(transactionType)).collect(Collectors.toList());
        }
        return result;
    }


    /**
     * Makes two donation transactions: one for the donor and one for the streamer.
     * @param donor          The account of the donor.
     * @param streamer       The account of the streamer.
     * @param donationAmount The amount donated.
     * @param message        The message attached to the donation.
     * @return The donor's transaction (negative amount)
     */
    public Transaction makeDonationTransaction(Account donor, Account streamer, Long donationAmount, String message) {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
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

        return donorsTransaction;
    }

    /**
     * Makes a top-up transaction for the given account.
     * @param account     The account to top up.
     * @param topUpAmount The amount to top up.
     * @return The created transaction
     */
    public Transaction makeTopUpTransaction(Account account, Long topUpAmount) {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        String time = LocalTime.now().format(timeFormatter);
        Long dollarAmount = topUpAmount / 100;

        Transaction topUpTransaction = new Transaction();
        topUpTransaction.setAccount(account);
        topUpTransaction.setAmount(dollarAmount);
        topUpTransaction.setDate(date);
        topUpTransaction.setTime(time);
        topUpTransaction.setType(TransactionType.TOPUP);
        transactionRepository.save(topUpTransaction);

        return topUpTransaction;
    }

    /**
     * Saves a transaction to the database.
     * @param transaction The transaction to save
     * @return The saved transaction
     */
    public Transaction saveTransaction(Transaction transaction) {
        return transactionRepository.save(transaction);
    }

    /**
     * This calls the repository to get all transactions associated with this account sorted by date and time descending (latest first)
     * @param accountId the account we are searching for
     * @return List of transactions sorted from newest to oldest
     */
    public List<Transaction> getAllTransactions(Long accountId) {
        List<Transaction> transactions = transactionRepository.findByAccountId(accountId);

        // sort by transactionDateTime if available otherwise by parsed date and time strings
        transactions.sort((t1, t2) -> {
            if (t1.getTransactionDateTime() != null && t2.getTransactionDateTime() != null) {
                return t2.getTransactionDateTime().compareTo(t1.getTransactionDateTime());
            }

            // parse date strings "dd/MM/yyyy" for proper chronological comparison
            try {
                DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                LocalDate date1 = LocalDate.parse(t1.getDate(), dateFormatter);
                LocalDate date2 = LocalDate.parse(t2.getDate(), dateFormatter);

                int dateCompare = date2.compareTo(date1); // Newest first
                if (dateCompare != 0) {
                    return dateCompare;
                }

                // If dates are equal compare times
                LocalTime time1 = LocalTime.parse(t1.getTime(), timeFormatter);
                LocalTime time2 = LocalTime.parse(t2.getTime(), timeFormatter);
                return time2.compareTo(time1); // Newest first

            } catch (Exception e) {
                // Fallback to string comparison if parsing fails
                int dateCompare = t2.getDate().compareTo(t1.getDate());
                if (dateCompare != 0) {
                    return dateCompare;
                }
                return t2.getTime().compareTo(t1.getTime());
            }
        });

        return transactions;
    }
}
