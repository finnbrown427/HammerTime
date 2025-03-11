package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.authentication.CustomAuthenticationProvider;
import nz.ac.canterbury.seng302.homehelper.controller.LoginPageController;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@AutoConfigureMockMvc
public class LoginAuthenticationTest {

    @Autowired
    private LoginPageController loginPageController;

    private MockMvc mockMvc;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private CustomAuthenticationProvider customAuthenticationProvider;


    //Manual setup of MockMvc
    @PostConstruct
    public void setupMockMvc() {mockMvc = MockMvcBuilders.standaloneSetup(loginPageController).build();}

    private final String DEFAULT_EMAIl_1 = "john@example.com";
    private final String USER_FNAME_1 = "john";
    private final String USER_LNAME_1 = "j";
    private final String PASSWORD_1 = "P4$$word";
    private Account account;


    @Test
    void submitFormAuthenticatesUser_ValidInputs_LoginSuccessful() throws Exception {
        AccountService accountService = new AccountService(accountRepository);
        if ( !accountService.accountExists(DEFAULT_EMAIl_1)) {
            account = new Account(DEFAULT_EMAIl_1, USER_FNAME_1, USER_LNAME_1, PASSWORD_1);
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
        AccountService accountService = new AccountService(accountRepository);
        if ( !accountService.accountExists(DEFAULT_EMAIl_1)) {
            account = new Account(DEFAULT_EMAIl_1, USER_FNAME_1, USER_LNAME_1, PASSWORD_1);
            accountService.addAccount(account);
        }
        SecurityContextHolder.getContext().setAuthentication(null);
        mockMvc.perform(post("/login")
                .param("username", "another@email.com")
                .param("password", PASSWORD_1));

        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }
    }
