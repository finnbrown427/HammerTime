package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.servlet.ServletException;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.Livestream;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import nz.ac.canterbury.seng302.homehelper.repository.StreamRepository;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class StreamerDonationIntegrationTest {
    private static final String VALID_TITLE = "Valid Title";
    private static final String VALID_DESCRIPTION = "Valid Description";
    public static final String VALID_GENRE = "Other";

    private static final String TEST_EMAIL = "test@example.com";
    private static final String BOB_EMAIL = "bob@email.com";
    public static final String FNAME = "bob";
    public static final String LNAME = "bobson";
    public static final String PASSWORD = "password";
    public static final String USERNAME = "big_money_bob";
    public static final String DONATION_USERNAME = "bigger_muney_barry";

    // Donation amount constants
    private static final String STANDARD_DONATION_AMOUNT = "50";
    private static final int STANDARD_DONATION_VALUE = 50;
    private static final String NEGATIVE_DONATION_AMOUNT = "-50";
    private static final String ZERO_DONATION_AMOUNT = "0";
    private static final String FIRST_DONATION_AMOUNT = "30";
    private static final int FIRST_DONATION_VALUE = 30;
    private static final String SECOND_DONATION_AMOUNT = "20";
    private static final int SECOND_DONATION_VALUE = 20;
    private static final int TOTAL_ACCUMULATED_DONATION = FIRST_DONATION_VALUE + SECOND_DONATION_VALUE;

    // Wallet balance constants
    private static final int INITIAL_WALLET_BALANCE = 100;

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AccountService accountService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private StreamRepository streamRepository;


    @BeforeEach
    void setup() {
        Account account = new Account(TEST_EMAIL, FNAME, LNAME, PASSWORD, USERNAME);
        accountRepository.save(account);
        Mockito.when(accountService.getAccountByEmail(BOB_EMAIL)).thenReturn(account);
    }

    /**
     * Helper test method to create a new livestream with a given account.
     * @return the created livestream
     */
    private Livestream newLivestreamWithAccount(Account account) {
        Livestream stream = new Livestream();
        stream.setAccount(account);
        stream.setStreamTitle(VALID_TITLE);
        stream.setStreamDescription(VALID_DESCRIPTION);
        stream.setStreamGenre(VALID_GENRE);
        return streamRepository.save(stream);
    }
    
    @Test
    @WithMockUser(roles = "CONFIRMED")
    void streamerReceivesDonation_ValidDonationAmount_StreamerBalanceCorrectlyUpdated() throws Exception {
        Account account = accountService.getAccountByEmail(BOB_EMAIL);
        Livestream livestream = newLivestreamWithAccount(account);

        mockMvc.perform(post("/handleStreamSideDonation")
                        .param("streamId", livestream.getId().toString())
                        .param("username", DONATION_USERNAME)
                        .param("amount", STANDARD_DONATION_AMOUNT)
                        .param("message", "50 big ones!")
                        .with(csrf()))
                .andExpect(status().isOk());
        account = accountService.getAccountByEmail(BOB_EMAIL);
        assertEquals(
                STANDARD_DONATION_VALUE,
                account.getWalletBalance(),
                "Streamer balance should be updated correctly"
        );

    }

    @Test
    @WithMockUser(roles = "CONFIRMED")
    void streamerWithWalletBalanceReceivesDonation_ValidDonationAmount_StreamerBalanceCorrectlyUpdated() throws Exception {
        Account account = accountService.getAccountByEmail(BOB_EMAIL);
        account.setWalletBalance(INITIAL_WALLET_BALANCE);
        Livestream livestream = newLivestreamWithAccount(account);

        mockMvc.perform(post("/handleStreamSideDonation")
                        .param("streamId", livestream.getId().toString())
                        .param("username", DONATION_USERNAME)
                        .param("amount", STANDARD_DONATION_AMOUNT)
                        .param("message", "More big ones!")
                        .with(csrf()))
                .andExpect(status().isOk());
        account = accountService.getAccountByEmail(BOB_EMAIL);
        assertEquals(
                STANDARD_DONATION_VALUE + INITIAL_WALLET_BALANCE,
                account.getWalletBalance(),
                "Streamer balance should be updated correctly"
        );

    }

    @Test
    @WithMockUser(roles = "CONFIRMED")
    void streamerReceivesDonation_NegativeDonationAmount_NegativeExceptionRaised() {
        Account account = accountService.getAccountByEmail(BOB_EMAIL);
        Livestream livestream = newLivestreamWithAccount(account);
        int startingBalance = account.getWalletBalance();

        // This is not our standard way of testing, but because the exception is triggered by the controller's call
        // to the service layer, this was the cleanest way to assert it's thrown.
        assertThrows(ServletException.class, () ->
                mockMvc.perform(post("/handleStreamSideDonation")
                                .param("streamId", livestream.getId().toString())
                                .param("username", DONATION_USERNAME)
                                .param("amount", NEGATIVE_DONATION_AMOUNT)
                                .param("message", "Should fail")
                                .with(csrf()))
                        .andReturn()
        );

        account = accountService.getAccountByEmail(BOB_EMAIL);
        assertEquals(startingBalance, account.getWalletBalance(),
                "Balance should remain unchanged after failed donation");
    }

    @Test
    @WithMockUser(roles = "CONFIRMED")
    void streamerReceivesDonation_ZeroDonationAmount_ZeroExceptionRaised() {
        Account account = accountService.getAccountByEmail(BOB_EMAIL);
        Livestream livestream = newLivestreamWithAccount(account);
        int startingBalance = account.getWalletBalance();

        // This is not our standard way of testing, but because the exception is triggered by the controller's call
        // to the service layer, this was the cleanest way to assert it's thrown.
        assertThrows(ServletException.class, () ->
                mockMvc.perform(post("/handleStreamSideDonation")
                                .param("streamId", livestream.getId().toString())
                                .param("username", USERNAME)
                                .param("amount", ZERO_DONATION_AMOUNT)
                                .param("message", "Should fail")
                                .with(csrf()))
                        .andReturn()
        );

        account = accountService.getAccountByEmail(BOB_EMAIL);
        assertEquals(startingBalance, account.getWalletBalance(),
                "Balance should remain unchanged after failed donation");
    }


    @Test
    @WithMockUser(roles = "CONFIRMED")
    void streamerReceivesDonation_TwoDonations_Accumulates() throws Exception {
        Account account = accountService.getAccountByEmail(BOB_EMAIL);
        int start = account.getWalletBalance();
        Livestream livestream = newLivestreamWithAccount(account);

        mockMvc.perform(post("/handleStreamSideDonation")
                        .param("streamId", livestream.getId().toString())
                        .param("username", DONATION_USERNAME)
                        .param("amount", FIRST_DONATION_AMOUNT)
                        .param("message", "first")
                        .with(csrf()))
                .andExpect(status().isOk());

        mockMvc.perform(post("/handleStreamSideDonation")
                        .param("streamId", livestream.getId().toString())
                        .param("username", USERNAME)
                        .param("amount", SECOND_DONATION_AMOUNT)
                        .param("message", "second")
                        .with(csrf()))
                .andExpect(status().isOk());

        account = accountService.getAccountByEmail(BOB_EMAIL);
        assertEquals(start + TOTAL_ACCUMULATED_DONATION, account.getWalletBalance(), "Balance should accumulate");
    }

    @Test
    @WithMockUser(roles = "CONFIRMED")
    void streamerReceivesDonation_MissingCsrf_Forbidden() throws Exception {
        Account account = accountService.getAccountByEmail(BOB_EMAIL);
        Livestream livestream = newLivestreamWithAccount(account);

        mockMvc.perform(post("/handleStreamSideDonation")
                        .param("streamId", livestream.getId().toString())
                        .param("username", DONATION_USERNAME)
                        .param("amount", STANDARD_DONATION_AMOUNT)
                        .param("message", "No CSRF"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "CONFIRMED")
    void streamerReceivesDonation_StreamHasNoAccount_404() throws Exception {
        Livestream stream = new Livestream();
        stream.setAccount(null);
        stream.setStreamTitle("No owner");
        stream.setStreamDescription("No owner");
        stream.setStreamGenre("Other");
        stream = streamRepository.save(stream);

        mockMvc.perform(post("/handleStreamSideDonation")
                        .param("streamId", stream.getId().toString())
                        .param("username", DONATION_USERNAME)
                        .param("amount", STANDARD_DONATION_AMOUNT)
                        .param("message", "Should 404")
                        .with(csrf()))
                .andExpect(status().isNotFound());
    }




}
