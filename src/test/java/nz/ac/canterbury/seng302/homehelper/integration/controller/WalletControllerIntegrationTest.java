package nz.ac.canterbury.seng302.homehelper.integration.controller;

import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.EmailService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import static org.hamcrest.Matchers.containsString;
import org.springframework.boot.test.mock.mockito.SpyBean;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@EnableAsync
public class WalletControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountService accountService;

    @Autowired
    private AccountRepository accountRepository;

    @SpyBean
    private EmailService emailService;

    private static final String JACK_EMAIL = "jackdoe@gmail.com";
    private static final String TEST_PASSWORD = "P@ssword1";
    private static final String JOHN_FNAME = "john";
    private static final String DOE_LNAME = "Doe";
    private static final String USERNAME = "spikyhair";

    @BeforeEach
    void setUp() throws Exception {
        reset(emailService); // Reset spy interactions and stubbings
        doNothing().when(emailService).sendEmail(anyString(), anyString(), anyString());
        accountRepository.deleteAll();
    }

    @ParameterizedTest
    @CsvSource({
            "100, 1, 1.00",
            "200, 2, 2.00",
            "700, 7, 7.00"
    })
    @WithMockUser(username = JACK_EMAIL, password = TEST_PASSWORD, roles = "CONFIRMED")
    void testWalletUpdate_SubmitWalletRequest_CorrectAmountIsOnProfile(
            int amount, int expectedDollars, String expectedFormatted
    ) throws Exception {
        Account user = new Account(JACK_EMAIL, JOHN_FNAME, DOE_LNAME, TEST_PASSWORD, USERNAME);
        user.grantAuthority("ROLE_CONFIRMED");
        accountService.addAccount(user);

        assertNull(user.getAddress());
        assertEquals(0L, user.getWalletBalance());

        mockMvc.perform(post("/updateWalletBalance")
                        .param("amount", String.valueOf(amount))
                        .with(csrf()))
                .andExpect(status().isOk());

        Account updated = accountService.getAccountByEmail(JACK_EMAIL);
        assertEquals(expectedDollars, updated.getWalletBalance());

        mockMvc.perform(get("/profile"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("accountBalance", expectedDollars))
                .andExpect(content().string(containsString("Wallet Balance: $<span>" + expectedFormatted)));
    }

    @Test
    @WithMockUser(username = JACK_EMAIL, password = TEST_PASSWORD, roles = "CONFIRMED")
    void testWalletUpdate_MultipleUpdate_AmountCorrectlyAccumulates() throws Exception {
        Account user = new Account(JACK_EMAIL, JOHN_FNAME, DOE_LNAME, TEST_PASSWORD, USERNAME);
        user.grantAuthority("ROLE_CONFIRMED");
        accountService.addAccount(user);
        int amount1 = 100;
        int amount2 = 300;

        mockMvc.perform(post("/updateWalletBalance").param("amount", Integer.toString(amount1)).with(csrf()))
                .andExpect(status().isOk());
        mockMvc.perform(post("/updateWalletBalance").param("amount", Integer.toString(amount2)).with(csrf()))
                .andExpect(status().isOk());

        Account updated = accountService.getAccountByEmail(JACK_EMAIL);
        assertEquals(4L, updated.getWalletBalance());

        mockMvc.perform(get("/profile"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("accountBalance", 4))
                .andExpect(content().string(containsString("Wallet Balance: $<span>4.00")));
    }

    @Test
    @WithMockUser(username = JACK_EMAIL, password = TEST_PASSWORD, roles = "CONFIRMED")
    void postWithoutCsrf_IsForbidden() throws Exception {
        Account user = new Account(JACK_EMAIL, JOHN_FNAME, DOE_LNAME, TEST_PASSWORD, USERNAME);
        user.grantAuthority("ROLE_CONFIRMED");
        accountService.addAccount(user);

        mockMvc.perform(post("/updateWalletBalance")
                        .param("amount", "100"))
                .andExpect(status().isForbidden());

        assertEquals(0L, accountService.getAccountByEmail(JACK_EMAIL).getWalletBalance());
    }

    @Test
    @WithMockUser(username = JACK_EMAIL, password = TEST_PASSWORD, roles = "CONFIRMED")
    void testUpdateWalletBalance_ValidAmount_SendsEmail() throws Exception {
        Account user = new Account(JACK_EMAIL, JOHN_FNAME, DOE_LNAME, TEST_PASSWORD, USERNAME);
        user.grantAuthority("ROLE_CONFIRMED");
        accountService.addAccount(user);

        long topUpAmount = 1000L;
        long balance = 1000L;

        String subject = "Top Up Confirmation";
        String body = "Your top up was successful" +
                "<br><br>Top up amount: " + String.format("$%.2f", (double) topUpAmount/100)
                + "<br>New Balance: " + String.format("$%.2f", (double) balance/100);


        mockMvc.perform(post("/updateWalletBalance").param("amount", String.valueOf(topUpAmount)).with(csrf()))
                .andExpect(status().isOk());

        verify(emailService, times(1)).sendEmail(
                eq(JACK_EMAIL),
                eq(subject),
                eq(body)
        );
    }

    @Test
    @WithMockUser(username = JACK_EMAIL, password = TEST_PASSWORD, roles = "CONFIRMED")
    void testUpdateWalletBalance_ValidAmounts_SendsEmailsWithUpdatedAmount() throws Exception {
        Account user = new Account(JACK_EMAIL, JOHN_FNAME, DOE_LNAME, TEST_PASSWORD, USERNAME);
        user.grantAuthority("ROLE_CONFIRMED");
        accountService.addAccount(user);

        long topUpAmount = 1000L;
        long topUpAmount2 = 2000L;
        long balance = 1000L;
        long balance2 = 3000L;

        String subject = "Top Up Confirmation";
        String body = "Your top up was successful" +
                "<br><br>Top up amount: " + String.format("$%.2f", (double) topUpAmount/100)
                + "<br>New Balance: " + String.format("$%.2f", (double) balance/100);


        mockMvc.perform(post("/updateWalletBalance").param("amount", String.valueOf(topUpAmount)).with(csrf()))
                .andExpect(status().isOk());

        verify(emailService, times(1)).sendEmail(
                eq(JACK_EMAIL),
                eq(subject),
                eq(body)
        );

        String updatedBody = "Your top up was successful" +
                "<br><br>Top up amount: " + String.format("$%.2f", (double) topUpAmount2/100)
                + "<br>New Balance: " + String.format("$%.2f", (double) balance2/100);

        mockMvc.perform(post("/updateWalletBalance").param("amount", String.valueOf(topUpAmount2)).with(csrf()))
                .andExpect(status().isOk());

        verify(emailService, times(1)).sendEmail(
                eq(JACK_EMAIL),
                eq(subject),
                eq(updatedBody)
        );
    }





}
