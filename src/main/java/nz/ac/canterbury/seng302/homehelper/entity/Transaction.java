package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;
import nz.ac.canterbury.seng302.homehelper.validation.ValidationLimits;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Entity class reflecting a transaction made
 */
@Entity
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "transaction_id")
    private long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private  Account account;

    @Column(name = "amount", nullable = false)
    private Long amount;

    @Column(name = "date", nullable = false)
    private String date;

    @Column(name = "time", nullable = false)
    private String time;

    @Column(name = "type", nullable = false)
    private TransactionType type;

    // Username of streamer for DONATION_TO or username of donator DONATION_FROM
    @Column(name = "username", length = ValidationLimits.MAX_USERNAME_LENGTH)
    private String username;

    @Column(name = "message", length = ValidationLimits.MAX_DONATION_MESSAGE_LENGTH)
    private String message;

    @Column(name = "transaction_date_time")
    private LocalDateTime transactionDateTime;

    public  Transaction() {
    }

    public Transaction(long id, Account account, Long amount, String date, String time, TransactionType type) {
        this.id = id;
        this.account = account;
        this.amount = amount;
        this.date = date;
        this.time = time;
        this.type = type;
    }

    public Transaction(long id, Account account, Long amount, String date, String time, TransactionType type, String username, String message) {
        this.id = id;
        this.account = account;
        this.amount = amount;
        this.date = date;
        this.time = time;
        this.type = type;
        this.username = username;
        this.message = message;
    }

    public long getId() {
        return id;
    }
    public void setId(long id) {
        this.id = id;
    }
    public Account getAccount() {
        return account;
    }
    public void setAccount(Account account) {
        this.account = account;
    }
    public Long getAmount() {
        return amount;
    }
    public void setAmount(Long amount) {
        this.amount = amount;
    }
    public String getDate() {
        return date;
    }
    public void setDate(String date) {
        this.date = date;
    }
    public String getTime() {
        return time;
    }
    public void setTime(String time) {
        this.time = time;
    }
    public TransactionType getType() {
        return type;
    }
    public void setType(TransactionType type) {
        this.type = type;
    }
    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
    }
    public String getMessage() {
        return message;
    }
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * Gets the full transaction date and time
     * @return LocalDateTime of the transaction
     */
    public LocalDateTime getTransactionDateTime() {
        return transactionDateTime;
    }

    /**
     * Sets the transaction date and time, and updates the date/time string fields
     * @param transactionDateTime the LocalDateTime to set
     */
    public void setTransactionDateTime(LocalDateTime transactionDateTime) {
        this.transactionDateTime = transactionDateTime;
        if (transactionDateTime != null) {
            this.date = transactionDateTime.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            this.time = transactionDateTime.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        }
    }
}