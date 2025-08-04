package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.AccountController;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.EmailService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.ui.Model;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
public class ResetPasswordTest {

    @Autowired
    private AccountController accountController;

    private MockMvc mockMvc;

    @Autowired
    private AccountService accountService;

    @Autowired
    private AccountRepository accountRepository;

    @MockBean
    private EmailService emailService;

    private Account account;
    private Model model;
    private String oldPasswordHash;
    private static final String USERNAME = "spikyhair";

    @PostConstruct
    public void setupMockMvc() {
        mockMvc = MockMvcBuilders.standaloneSetup(accountController).build();
    }

    @BeforeEach
    void setUp() {
        account = new Account("john.doe@example.com", "John", "Doe", "OldPassword1!", USERNAME);
        account.setResetPasswordToken(UUID.randomUUID().toString());
        accountService.addAccount(account);
        accountRepository.save(account);
        model = Mockito.mock(Model.class);
        oldPasswordHash = account.getPassword();
    }

    @AfterEach
    void tearDown() {
        accountRepository.deleteAll();
        Mockito.reset(emailService, model);
    }

    @Test
    void submitPasswordReset_validPasswordsAndToken_updatesPassword() throws Exception {
        oldPasswordHash = account.getPassword();
        mockMvc.perform(post("/resetPassword")
                        .param("token", account.getResetPasswordToken())
                        .param("newPassword", "NewPassword1!")
                        .param("confirmPassword", "NewPassword1!"))
                .andExpect(redirectedUrl("/login"));

        Account accountFromDB = accountRepository.findById(account.getId()).orElse(null);
        String passwordFromAccount = accountFromDB.getPassword();
        assertNotEquals(passwordFromAccount, oldPasswordHash);
    }

    @Test
    void submitPasswordReset_PasswordsMismatch_doesNotUpdatePassword() throws Exception {
        mockMvc.perform(post("/resetPassword")
                        .param("token", account.getResetPasswordToken())
                        .param("newPassword", "NewPassword1!")
                        .param("confirmPassword", "DifferentPassword1!"))
                .andExpect(view().name("resetPasswordPage"));

        Account accountFromDB = accountRepository.findById(account.getId()).orElse(null);
        String passwordFromAccount = accountFromDB.getPassword();
        assertEquals(passwordFromAccount, oldPasswordHash);
    }

    @Test
    void testSubmitPasswordReset_badPasswordForm_doesNotUpdatePassword() throws Exception {
        mockMvc.perform(post("/resetPassword")
                        .param("token", account.getResetPasswordToken())
                        .param("newPassword", "badpass")
                        .param("confirmPassword", "badpass"))
                .andExpect(view().name("resetPasswordPage"));

        Account accountFromDB = accountRepository.findById(account.getId()).orElse(null);
        String passwordFromAccount = accountFromDB.getPassword();
        assertEquals(passwordFromAccount, oldPasswordHash);
    }

    @Test
    void testSubmitPasswordReset_InvalidToken_doesNotUpdatePassword() throws Exception {
        mockMvc.perform(post("/resetPassword")
                        .param("token", "invalid-token")
                        .param("newPassword", "NewPassword1!")
                        .param("confirmPassword", "NewPassword1!"))
                .andExpect(redirectedUrl("/login"));

        Account accountFromDB = accountRepository.findById(account.getId()).orElse(null);
        String passwordFromAccount = accountFromDB.getPassword();
        assertEquals(passwordFromAccount, oldPasswordHash);
    }

    @Test
    void testSubmitPasswordReset_NullToken_doesNotUpdatePassword() throws Exception {
        mockMvc.perform(post("/resetPassword")
                        .param("token", "")
                        .param("newPassword", "NewPassword1!")
                        .param("confirmPassword", "NewPassword1!"))
                .andExpect(redirectedUrl("/login"));

        Account accountFromDB = accountRepository.findById(account.getId()).orElse(null);
        String passwordFromAccount = accountFromDB.getPassword();
        assertEquals(passwordFromAccount, oldPasswordHash);
    }

    @Test
    void testLoadPasswordResetPage_expiredToken_redirectsToLogin() throws Exception {
        int timeoutSecs = 2; // Set the timeout to 3 seconds for testing
        int timeoutLeniency = 1;
        int toMilliseconds = 1000;

        String token = UUID.randomUUID().toString();

        accountService.resetPasswordTokenTimeoutStart(token, timeoutSecs);

        Thread.sleep((timeoutSecs + timeoutLeniency) * toMilliseconds); // Wait for the token to expire

        mockMvc.perform(get("/resetPassword")
                .param("token", token)).andExpect(redirectedUrl("/login"));
    }
}