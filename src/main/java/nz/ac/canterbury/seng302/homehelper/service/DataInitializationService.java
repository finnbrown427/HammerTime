package nz.ac.canterbury.seng302.homehelper.service;

import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.Address;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * Service for initializing user mock data for testing and development
 */
@Service
public class DataInitializationService {

    private final AccountRepository accountRepository;
    private final AccountService accountService;

    @Autowired
    public DataInitializationService(AccountRepository accountRepository, AccountService accountService) {
        this.accountRepository = accountRepository;
        this.accountService = accountService;
    }

    /**
     * Initializes mock data when the application starts
     */
    @PostConstruct
    public void initializeMockData() {
        // Only create mock data if there are fewer than 10 accounts in the database
        long accountCount = accountRepository.count();
        if (accountCount < 10) {
            createMockAccounts();
        }
    }

    /**
     * Creates mock user accounts for testing user search functionality
     * This is a AI, ChatGPT helped with generating the data
     */
    private void createMockAccounts() {
        List<MockUserData> mockUsers = Arrays.asList(
            new MockUserData("mike.oxford@example.com", "Mike", "Oxford", "oxfordcomma", "789 Pineapple Rd", "Fendalton Heights", "Christchurch", "8052", "New Zealand"),
            new MockUserData("peter.file@example.com", "Peter", "File", "pdf_expert", "321 Elm Street of Doom", "Merivale", "Christchurch", "8014", "New Zealand"),
            new MockUserData("binn.frown@example.com", "Binn", "Frown", "perma_sadz", "654 Tip Top Bop Dr", "Ilam", "Christchurch", "8053", "New Zealand"),
            new MockUserData("alice.myglocktrim@example.com", "Alice", "Myglocktrim", "trim4days", "987 Cedar Shake Ln", "Upper Riccarton", "Christchurch", "8041", "New Zealand"),
            new MockUserData("goredan.@famewood.com", "Goredan", "Famewood", "fame_not_found", "147 Birch N’ Chips Way", "Papanui", "Christchurch", "8052", "New Zealand"),
            new MockUserData("kayleb.poocers@example.com", "Kayleb", "Poocers", "tootpooc", "258 Willow Pillow St", "St Albans", "Christchurch", "8014", "New Zealand"),
            new MockUserData("stefan.leasedvan@example.com", "Stefan", "Leasedvan", "van_down_by_river", "369 Spruce Goose Ave", "Addington", "Christchurch", "8024", "New Zealand"),
            new MockUserData("wack.gurupiller@example.com", "Wack", "Gurupiller", "gurugonewild", "741 Aspen Disco Blvd", "Burnside", "Christchurch", "8053", "New Zealand"),
            new MockUserData("juuliyuh.claude@example.com", "Juuliyuh", "Claude", "vapequeen420", "852 Poplar St", "Redwood", "Christchurch", "8051", "New Zealand"),
            new MockUserData("sophia.thomas@example.com", "Sophia", "Thomas", "teapartyqueen", "963 Chestnut Roast Dr", "Bishopdale", "Christchurch", "8051", "New Zealand"),
            new MockUserData("alexander.jackson@example.com", "Alexander", "Jackson", "jaxxonwaxon", "159 Walnut Waffle Ln", "Northcote", "Christchurch", "8052", "New Zealand"),
            new MockUserData("mia.white@example.com", "Mia", "White", "latteprincess", "357 Hickory Dickory Way", "Cashmere", "Christchurch", "8022", "New Zealand"),
            new MockUserData("benjamin.harris@example.com", "Benjamin", "Harris", "benjiboi3000oioioioioiooioioioioioioiioioioioio", "468 Sycamore Scone St", "Woolston", "Christchurch", "8023", "New Zealand")
        );

        for (MockUserData userData : mockUsers) {
            if (!accountService.accountExists(userData.email)) {
                createMockAccount(userData);
            }
        }
    }

    /**
     * Creates a single mock account with the provided data
     */
    private void createMockAccount(MockUserData userData) {
        try {
            Account account = new Account(userData.email, userData.firstName, userData.lastName, "Password123!", userData.username);

            account.setConfirmed(true);
            account.setIsPrivate(false);
            account.setCreatedTimestamp(LocalDateTime.now().minusDays((long) (Math.random() * 365))); // Random creation date within last year

            account.setProfilePicture("/images/add_profile_image.png");

            Address address = new Address(userData.streetAddress, userData.suburb, userData.city, userData.country, userData.postcode);
            account.setAddress(address);

            Long accountId = accountService.addAccount(account);

            // Get the saved account and update its confirmation status
            Account savedAccount = accountService.getAccountById(accountId);
            if (savedAccount != null) {
                savedAccount.setConfirmed(true);
                savedAccount.revokeAuthority("ROLE_UNCONFIRMED");
                savedAccount.grantAuthority("ROLE_CONFIRMED");
                accountRepository.save(savedAccount);
            }

        } catch (Exception e) {
            System.err.println("Failed to create mock account for " + userData.email + ": " + e.getMessage());
        }
    }

    /**
     * Data class to hold mock user information
     */
    private static class MockUserData {
        final String email;
        final String firstName;
        final String lastName;
        final String username;
        final String streetAddress;
        final String suburb;
        final String city;
        final String postcode;
        final String country;

        MockUserData(String email, String firstName, String lastName, String username,
                    String streetAddress, String suburb, String city, String postcode, String country) {
            this.email = email;
            this.firstName = firstName;
            this.lastName = lastName;
            this.username = username;
            this.streetAddress = streetAddress;
            this.suburb = suburb;
            this.city = city;
            this.postcode = postcode;
            this.country = country;
        }
    }
}
