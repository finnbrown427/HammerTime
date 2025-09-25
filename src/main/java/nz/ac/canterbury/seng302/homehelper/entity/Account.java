package nz.ac.canterbury.seng302.homehelper.entity;

import jakarta.persistence.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static nz.ac.canterbury.seng302.homehelper.validation.ValidationLimits.MAX_USERNAME_LENGTH;


/**
 * User class that connects to a custom authenticator
 * Taken from public seng resource basic security example - Morgan English 2023
 *
 */
@Entity
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String fname;

    @Column(nullable = true)
    private String lname;

    @Column
    private LocalDateTime createdTimestamp;

    @Column(nullable = false)
    private String password;

    @Column(nullable = true, unique = true)
    private String confirmationCode;

    @Column(nullable = true, unique = true)
    private String resetPasswordToken;

    @Column(nullable = false)
    private boolean confirmed = false;

    @Column(unique = true, nullable = false, length = MAX_USERNAME_LENGTH)
    private String username;

    @Column()
    @OneToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JoinColumn(name = "account_id")
    private List<Authority> accountRoles;

    @Column
    private String profilePicture;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name="address_id", referencedColumnName = "id")
    private Address address;

    @Column()
    @OneToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JoinColumn(name = "account_id")
    private List<RenovationRecord> renovationRecords;

    @ManyToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "account_subscribers",
            joinColumns = @JoinColumn(name = "account_id"),
            inverseJoinColumns = @JoinColumn(name = "subscriber_id")
    )
    private List<Account> subscribers = new ArrayList<>();

    @ManyToMany(mappedBy = "subscribers", fetch = FetchType.LAZY)
    private List<Account> subscribedAccounts = new ArrayList<>();

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "account_id")
    private List<Livestream> streams;

    @Column(nullable = false)
    private boolean isPrivate;

    @Column(nullable = true)
    private int walletBalance = 0;

    @OneToMany(mappedBy = "account", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private List<Transaction> transactions = new ArrayList<>();

    @Column(nullable = false)
    private boolean isMock;

    protected Account() {
        // JPA empty constructor
    }

    public Account(String email, String fname, String lname, String password, String username) {
        this.email = email;
        this.fname = fname;
        this.lname = lname;
        this.password = password;
        this.username = username;
        this.profilePicture = "/images/add_profile_image.png";
        this.isPrivate = true;
        this.subscribers = new ArrayList<>();
        this.subscribedAccounts = new ArrayList<>();
        this.isMock = false;
    }

    public Account(String email, String fname, String lname, String password, String username, boolean isMock) {
        this.email = email;
        this.fname = fname;
        this.lname = lname;
        this.password = password;
        this.username = username;
        this.profilePicture = "/images/add_profile_image.png";
        this.isPrivate = true;
        this.subscribers = new ArrayList<>();
        this.subscribedAccounts = new ArrayList<>();
        this.isMock = isMock;
    }

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setFName(String fname) {
        this.fname = fname;
    }

    public String getFName() {
        return fname;
    }

    public String getLName() {return lname; }

    public void setLName(String lname) {this.lname = lname;}

    public LocalDate getCreatedTimestamp() {
        return createdTimestamp.toLocalDate();
    }

    public List<RenovationRecord> getRenovationRecords() {
        return renovationRecords;
    }

    public void setRenovationRecords(List<RenovationRecord> renovationRecords) {
        this.renovationRecords = renovationRecords;
    }

    public void setSubscribers(List<Account> subscribers) {
        this.subscribers = subscribers;
    }

    public List<Account> getSubscribers() {
        return subscribers;
    }

    public void setSubscribedAccounts(List<Account> subscribedAccounts) {
        this.subscribedAccounts = subscribedAccounts;
    }
    public void addSubscriber(Account subscriber) {
        this.subscribers.add(subscriber);
    }

    public void addSubscribedAccount(Account subscribedAccount) {
        this.subscribedAccounts.add(subscribedAccount);
    }

    public int getNumberOfSubscribers() {return subscribers.size();}

    public List<Account> getSubscribedAccounts() {
        return subscribedAccounts;
    }

    public LocalDateTime getCreatedTimestampAsLocalDateTime() {
        return createdTimestamp;
    }

    public void setCreatedTimestamp(LocalDateTime createdTimestamp) {
        this.createdTimestamp = createdTimestamp;
    }

    public String getProfilePicture() { return profilePicture; }

    public void setProfilePicture(String profilePicture) { this.profilePicture = profilePicture; }

    public String getConfirmationCode() {
        return confirmationCode;
    }

    public void setConfirmationCode(String confirmationCode) {
        this.confirmationCode = confirmationCode;
    }

    public String getResetPasswordToken() {
        return resetPasswordToken;
    }

    public void setResetPasswordToken(String resetPasswordToken) {
        this.resetPasswordToken = resetPasswordToken;
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public void setConfirmed(boolean confirmed) {
        this.confirmed = confirmed;
    }

    public boolean getIsPrivate() {
        return isPrivate;
    }

    public void setIsPrivate(boolean isPrivate) {
        this.isPrivate = isPrivate;
    }

    public void setWalletBalance(int walletBalance) {
        this.walletBalance = walletBalance;
    }

    public int getWalletBalance() {
        return walletBalance;
    }

    @Override
    public String toString() {
        return "Account{" +
                "id=" + id +
                ", name='" + fname + " " + lname + '\'' +
                ", createdTimestamp=" + createdTimestamp +
                ", address=" + address +
                '}';
    }

    /**
     * Adds a authority to a users roles
     * @param authority authority to add to the list
     */
    public void grantAuthority(String authority) {
        if ( accountRoles == null ) {
            accountRoles = new ArrayList<>();
        }
        accountRoles.add(new Authority(authority));

    }

    /**
     * Removes an authority from a users list if it exists, else it remains unchanged
     * @param authority authority to remove from the list
     */
    public void revokeAuthority(String authority) {
        accountRoles.removeIf(auth -> auth.getRole().equals(authority));
    }

    /**
     * Grants a list of authorities to a user
     * @param roles list of authorities to grant
     */
    public void grantAuthorities(List<String> roles) {
        if ( accountRoles == null ) {
            accountRoles = new ArrayList<>();
        }
        for (String s: roles) {
            accountRoles.add(new Authority(s));
        }
    }

    /**
     * Returns a list of the users list of roles (authorities)
     * @return list of granted authorities for a user
     */
    public List<GrantedAuthority> getAuthorities(){
        List<GrantedAuthority> authorities = new ArrayList<>();
        this.accountRoles.forEach(authority -> authorities.add(new SimpleGrantedAuthority(authority.getRole())));
        return authorities;
    }

    public void setId(long id) {
        this.id = id;
    }

    /**
     * Returns the full name of the account (first name + last name)
     * @return the full name as a string
     */
    public String getName() {
        return fname + " " + lname;
    }

    public boolean isMock() {
        return isMock;
    }


}
