package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.AccountController;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.EmailService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@AutoConfigureMockMvc
public class LoginAuthenticationTest {

    @Autowired
    private AccountController accountController;

    private MockMvc mockMvc;

    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private EmailService emailService;

    //Manual setup of MockMvc
    @PostConstruct
    public void setupMockMvc() {mockMvc = MockMvcBuilders.standaloneSetup(accountController).build();}

    private final String DEFAULT_EMAIl_1 = "john@example.com";
    private final String USER_FNAME_1 = "john";
    private final String USER_LNAME_1 = "j";
    private final String PASSWORD_1 = "P4$$word";
    private Account account;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private static final String USERNAME = "spikyhair";


    @Test
    void submitFormAuthenticatesUser_ValidInputs_LoginSuccessful() throws Exception {
        AccountService accountService = new AccountService(accountRepository, emailService);
        if ( !accountService.accountExists(DEFAULT_EMAIl_1)) {
            account = new Account(DEFAULT_EMAIl_1, USER_FNAME_1, USER_LNAME_1, PASSWORD_1, USERNAME);
            accountService.addAccount(account);
        }
        SecurityContextHolder.getContext().setAuthentication(null);
        mockMvc.perform(post("/login")
                .param("username", DEFAULT_EMAIl_1)
                .param("password", PASSWORD_1));

        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void submitFormAuthenticatesUser_invalidInputs_LoginUnsuccessful() throws Exception {
        account = Mockito.mock(Account.class);
        when(account.getPassword()).thenReturn(passwordEncoder.encode(PASSWORD_1));

        AccountService accountService = new AccountService(accountRepository, emailService);
        if ( !accountService.accountExists(DEFAULT_EMAIl_1)) {
            account = new Account(DEFAULT_EMAIl_1, USER_FNAME_1, USER_LNAME_1, PASSWORD_1, USERNAME);
            accountService.addAccount(account);
        }
        SecurityContextHolder.getContext().setAuthentication(null);
        mockMvc.perform(post("/login")
                .param("username", DEFAULT_EMAIl_1)
                .param("password", "invalidPassword"));

        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }
}
