package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.AccountController;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.EmailService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Collections;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
public class AccountConfirmationIntegrationTest {

    @Autowired
    private AccountController accountController;

    private MockMvc mockMvc;

    @Autowired
    private AccountService accountService;

    @MockBean
    private EmailService emailService;

    @Autowired
    private AccountRepository accountRepository;

    @PostConstruct
    public void setupMockMvc() {
        mockMvc = MockMvcBuilders.standaloneSetup(accountController).build();
    }
    private static final int TIMEOUT = 10;
    @Test
    void accountExistsButNotConfirmed_CorrectCodeIsInputted_AccountIsCorrectlyConfirmedAndRoleAssigned() throws Exception {
        Account account = new Account("johndoe@gmail.com", "John", "Doe", "P@ssword1");
        accountService.addAccount(account);

        SecurityContext securityContext = Mockito.mock(SecurityContext.class);
        Authentication authentication = Mockito.mock(Authentication.class);
        User user = new User(account.getEmail(), account.getPassword(), Collections.singletonList(new SimpleGrantedAuthority("ROLE_UNCONFIRMED")));

        Mockito.when(authentication.getPrincipal()).thenReturn(user);
        Mockito.when(authentication.isAuthenticated()).thenReturn(true);
        Mockito.when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);

        mockMvc.perform(post("/submitConfirm")
                .param("code", account.getConfirmationCode()));

        Account confirmedAccount = accountRepository.findByEmail("johndoe@gmail.com");
        Assertions.assertNotNull(confirmedAccount);
        Assertions.assertTrue(confirmedAccount.isConfirmed());
        Assertions.assertTrue(confirmedAccount.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_CONFIRMED")));
    }

    @Test
    void accountExistsButNotConfirmed_IncorrectCodeIsInputted_AccountIsNotCorrectlyConfirmedAndRoleNotAssigned() throws Exception {
        Account account = new Account("scientology@gmail.com", "Tom", "Cruise", "P@ssword1");
        accountService.addAccount(account);

        SecurityContext securityContext = Mockito.mock(SecurityContext.class);
        Authentication authentication = Mockito.mock(Authentication.class);
        User user = new User(account.getEmail(), account.getPassword(), Collections.singletonList(new SimpleGrantedAuthority("ROLE_UNCONFIRMED")));

        Mockito.when(authentication.getPrincipal()).thenReturn(user);
        Mockito.when(authentication.isAuthenticated()).thenReturn(true);
        Mockito.when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);

        mockMvc.perform(post("/submitConfirm")
                .param("code", "!!!!!"));

        Account unconfirmedAccount = accountRepository.findByEmail("jahnnnndoe@gmail.com");
        Assertions.assertNotNull(unconfirmedAccount);
        Assertions.assertFalse(unconfirmedAccount.isConfirmed());
        Assertions.assertFalse(unconfirmedAccount.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_CONFIRMED")));
    }

    @Test
    void accountExistsButNotConfirmed_CodeForDifferentAccountIsInputted_AccountIsNotCorrectlyConfirmedAndRoleNotAssigned() throws Exception {
        Account account = new Account("jahnnnndoe@gmail.com", "John", "Doe", "P@ssword1");
        Account otherUnconfirmedAccount = new Account("bob@bob.com", "Bob", "Doe", "P@ssword1");
        accountService.addAccount(account);

        SecurityContext securityContext = Mockito.mock(SecurityContext.class);
        Authentication authentication = Mockito.mock(Authentication.class);
        User user = new User(account.getEmail(), account.getPassword(), Collections.singletonList(new SimpleGrantedAuthority("ROLE_UNCONFIRMED")));

        Mockito.when(authentication.getPrincipal()).thenReturn(user);
        Mockito.when(authentication.isAuthenticated()).thenReturn(true);
        Mockito.when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);

        mockMvc.perform(post("/submitConfirm")
                .param("code", otherUnconfirmedAccount.getConfirmationCode()));

        Account unconfirmedAccount = accountRepository.findByEmail("jahnnnndoe@gmail.com");
        Assertions.assertNotNull(unconfirmedAccount);
        Assertions.assertFalse(unconfirmedAccount.isConfirmed());
        Assertions.assertFalse(unconfirmedAccount.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_CONFIRMED")));
    }

    @Test
    void unconfirmedAccountIsDeletedAfterTimeout() throws InterruptedException {
        //TODO This test passes but it takes the entire 10 minutes to run. Can it be refactored to be faster?
        Account account = new Account("timeout@example.com", "Timeout", "User", "P@ssword1");
        account.grantAuthority("ROLE_UNCONFIRMED");
        accountService.addAccount(account);

        int testConfirmationTimeout = 1;
        accountService.verificationTimeoutStart(account.getId(), testConfirmationTimeout);
        int toMins = 60;
        int timeoutLeniency = 2;
        int toMillis = 1000;
        Thread.sleep((testConfirmationTimeout * toMins + timeoutLeniency) * toMillis);

        Account deletedAccount = accountRepository.findByEmail("timeout@example.com");
        Assertions.assertNull(deletedAccount);
    }

    @AfterEach
    public void resetSecurityContext() {
        SecurityContextHolder.clearContext();
    }
}