package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.servlet.ServletException;
import nz.ac.canterbury.seng302.homehelper.controller.AgoraTokenController;
import nz.ac.canterbury.seng302.homehelper.controller.StreamController;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.Livestream;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import nz.ac.canterbury.seng302.homehelper.repository.StreamRepository;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.StreamService;
import nz.ac.canterbury.seng302.homehelper.service.TagService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.ResponseEntity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doReturn;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class StreamerDonationIntegrationTest {
    private static final String VALID_TITLE = "Valid Title";
    private static final String VALID_DESCRIPTION = "Valid Description";
    private static final String VALID_GENRE = "Valid Genre";

    private static final String TEST_EMAIL = "test@example.com";
    public static final String FNAME = "bob";
    public static final String LNAME = "bobson";
    public static final String PASSWORD = "password";
    public static final String USERNAME = "big_money_bob";
    public static final String DONATION_USERNAME = "bigger_muney_barry";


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
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);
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
        Account account = accountService.getAccountByEmail("bob@email.com");
        Livestream livestream = newLivestreamWithAccount(account);
        String donation = "50";

        mockMvc.perform(post("/handleStreamSideDonation")
                        .param("streamId", livestream.getId().toString())
                        .param("username", DONATION_USERNAME)
                        .param("amount", donation)
                        .param("message", "50 big ones!")
                        .with(csrf()))
                .andExpect(status().isOk());
        account = accountService.getAccountByEmail("bob@email.com");
        assertEquals(
                50,
                account.getWalletBalance(),
                "Streamer balance should be updated correctly"
        );

    }

    @Test
    @WithMockUser(roles = "CONFIRMED")
    void streamerWithWalletBalanceReceivesDonation_ValidDonationAmount_StreamerBalanceCorrectlyUpdated() throws Exception {
        Account account = accountService.getAccountByEmail("bob@email.com");
        int WALLET_BALANCE = 100;
        account.setWalletBalance(WALLET_BALANCE);
        Livestream livestream = newLivestreamWithAccount(account);
        String donation = "50";

        mockMvc.perform(post("/handleStreamSideDonation")
                        .param("streamId", livestream.getId().toString())
                        .param("username", DONATION_USERNAME)
                        .param("amount", donation)
                        .param("message", "More big ones!")
                        .with(csrf()))
                .andExpect(status().isOk());
        account = accountService.getAccountByEmail("bob@email.com");
        assertEquals(
                50 + WALLET_BALANCE,
                account.getWalletBalance(),
                "Streamer balance should be updated correctly"
        );

    }

    @Test
    @WithMockUser(roles = "CONFIRMED")
    void streamerReceivesDonation_NegativeDonationAmount_NegativeExceptionRaised() throws Exception {
        Account account = accountService.getAccountByEmail("bob@email.com");
        Livestream livestream = newLivestreamWithAccount(account);
        int startingBalance = account.getWalletBalance();

        // This is not our standard way of testing, but because the exception is triggered by the controller's call
        // to the service layer, this was the cleanest way to assert it's thrown.
        ServletException thrown = assertThrows(ServletException.class, () ->
                mockMvc.perform(post("/handleStreamSideDonation")
                                .param("streamId", livestream.getId().toString())
                                .param("username", DONATION_USERNAME)
                                .param("amount", "-50")
                                .param("message", "Should fail")
                                .with(csrf()))
                        .andReturn()
        );

        Throwable root = thrown;
        while (root.getCause() != null) root = root.getCause();

        assertEquals(IllegalArgumentException.class, root.getClass(),
                "Root cause should be IllegalArgumentException");
        assertEquals("Amount to add cannot be negative or zero", root.getMessage(),
                "Exception message should match");

        account = accountService.getAccountByEmail("bob@email.com");
        assertEquals(startingBalance, account.getWalletBalance(),
                "Balance should remain unchanged after failed donation");
    }

    @Test
    @WithMockUser(roles = "CONFIRMED")
    void streamerReceivesDonation_ZeroDonationAmount_ZeroExceptionRaised() throws Exception {
        Account account = accountService.getAccountByEmail("bob@email.com");
        Livestream livestream = newLivestreamWithAccount(account);
        int startingBalance = account.getWalletBalance();

        // This is not our standard way of testing, but because the exception is triggered by the controller's call
        // to the service layer, this was the cleanest way to assert it's thrown.
        ServletException thrown = assertThrows(ServletException.class, () ->
                mockMvc.perform(post("/handleStreamSideDonation")
                                .param("streamId", livestream.getId().toString())
                                .param("username", USERNAME)
                                .param("amount", "0")
                                .param("message", "Should fail")
                                .with(csrf()))
                        .andReturn()
        );

        Throwable root = thrown;
        while (root.getCause() != null) root = root.getCause();

        assertEquals(IllegalArgumentException.class, root.getClass(),
                "Root cause should be IllegalArgumentException");
        assertEquals("Amount to add cannot be negative or zero", root.getMessage(),
                "Exception message should match");

        account = accountService.getAccountByEmail("bob@email.com");
        assertEquals(startingBalance, account.getWalletBalance(),
                "Balance should remain unchanged after failed donation");
    }


    @Test
    @WithMockUser(roles = "CONFIRMED")
    void streamerReceivesDonation_TwoDonations_Accumulates() throws Exception {
        Account account = accountService.getAccountByEmail("bob@email.com");
        int start = account.getWalletBalance();
        Livestream livestream = newLivestreamWithAccount(account);

        mockMvc.perform(post("/handleStreamSideDonation")
                        .param("streamId", livestream.getId().toString())
                        .param("username", DONATION_USERNAME)
                        .param("amount", "30")
                        .param("message", "first")
                        .with(csrf()))
                .andExpect(status().isOk());

        mockMvc.perform(post("/handleStreamSideDonation")
                        .param("streamId", livestream.getId().toString())
                        .param("username", USERNAME)
                        .param("amount", "20")
                        .param("message", "second")
                        .with(csrf()))
                .andExpect(status().isOk());

        account = accountService.getAccountByEmail("bob@email.com");
        assertEquals(start + 50, account.getWalletBalance(), "Balance should accumulate");
    }

    @Test
    @WithMockUser(roles = "CONFIRMED")
    void streamerReceivesDonation_MissingCsrf_Forbidden() throws Exception {
        Account account = accountService.getAccountByEmail("bob@email.com");
        Livestream livestream = newLivestreamWithAccount(account);

        mockMvc.perform(post("/handleStreamSideDonation")
                        .param("streamId", livestream.getId().toString())
                        .param("username", DONATION_USERNAME)
                        .param("amount", "50")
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
                        .param("amount", "50")
                        .param("message", "Should 404")
                        .with(csrf()))
                .andExpect(status().isNotFound());
    }




}
