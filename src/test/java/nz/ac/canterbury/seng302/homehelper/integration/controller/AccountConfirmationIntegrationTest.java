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

    private static final String USERNAME = "spikyhair";

    @PostConstruct
    public void setupMockMvc() {
        mockMvc = MockMvcBuilders.standaloneSetup(accountController).build();
    }

    @AfterEach
    public void clearDatabase() {
        accountRepository.deleteAll();
    }

    @Test
    void accountExistsButNotConfirmed_CorrectCodeIsInputted_AccountIsCorrectlyConfirmedAndRoleAssigned() throws Exception {
        Account account = new Account("johndoe@gmail.com", "John", "Doe", "P@ssword1", USERNAME);
        accountService.addAccount(account);

        SecurityContext securityContext = Mockito.mock(SecurityContext.class);
        Authentication authentication = Mockito.mock(Authentication.class);
        User user = new User(account.getEmail(), account.getPassword(), Collections.singletonList(new SimpleGrantedAuthority("ROLE_UNCONFIRMED")));

        Mockito.when(authentication.getPrincipal()).thenReturn(user);
        Mockito.when(authentication.isAuthenticated()).thenReturn(true);
        Mockito.when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);

        mockMvc.perform(post("/confirmation")
                .param("code", account.getConfirmationCode()));

        Account confirmedAccount = accountRepository.findByEmail("johndoe@gmail.com");
        Assertions.assertNotNull(confirmedAccount);
        Assertions.assertTrue(confirmedAccount.isConfirmed());
        Assertions.assertTrue(confirmedAccount.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_CONFIRMED")));
    }

    @Test
    void accountExistsButNotConfirmed_IncorrectCodeIsInputted_AccountIsNotCorrectlyConfirmedAndRoleNotAssigned() throws Exception {
        Account account = new Account("scientology@gmail.com", "Tom", "Cruise", "P@ssword1", USERNAME);
        accountService.addAccount(account);

        SecurityContext securityContext = Mockito.mock(SecurityContext.class);
        Authentication authentication = Mockito.mock(Authentication.class);
        User user = new User(account.getEmail(), account.getPassword(), Collections.singletonList(new SimpleGrantedAuthority("ROLE_UNCONFIRMED")));

        Mockito.when(authentication.getPrincipal()).thenReturn(user);
        Mockito.when(authentication.isAuthenticated()).thenReturn(true);
        Mockito.when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);

        mockMvc.perform(post("/confirmation")
                .param("code", "!!!!!"));

        Account unconfirmedAccount = accountRepository.findByEmail("scientology@gmail.com");
        Assertions.assertNotNull(unconfirmedAccount);
        Assertions.assertFalse(unconfirmedAccount.isConfirmed());
        Assertions.assertFalse(unconfirmedAccount.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_CONFIRMED")));
    }

    @Test
    void accountExistsButNotConfirmed_CodeForDifferentAccountIsInputted_AccountIsNotCorrectlyConfirmedAndRoleNotAssigned() throws Exception {
        Account account = new Account("jahnnnndoe@gmail.com", "John", "Doe", "P@ssword1", USERNAME);
        Account otherUnconfirmedAccount = new Account("bob@bob.com", "Bob", "Doe", "P@ssword1", USERNAME);
        accountService.addAccount(account);

        SecurityContext securityContext = Mockito.mock(SecurityContext.class);
        Authentication authentication = Mockito.mock(Authentication.class);
        User user = new User(account.getEmail(), account.getPassword(), Collections.singletonList(new SimpleGrantedAuthority("ROLE_UNCONFIRMED")));

        Mockito.when(authentication.getPrincipal()).thenReturn(user);
        Mockito.when(authentication.isAuthenticated()).thenReturn(true);
        Mockito.when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);

        mockMvc.perform(post("/confirmation")
                .param("code", otherUnconfirmedAccount.getConfirmationCode()));

        Account unconfirmedAccount = accountRepository.findByEmail("jahnnnndoe@gmail.com");
        Assertions.assertNotNull(unconfirmedAccount);
        Assertions.assertFalse(unconfirmedAccount.isConfirmed());
        Assertions.assertFalse(unconfirmedAccount.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_CONFIRMED")));
    }

    @Test
    void accountExistsButNotConfirmed_NoCodeInputtedAndTimeoutTimePassed_AccountIsDeleted() throws InterruptedException {
        Account account = new Account("timeoutDeleted@example.com", "Timeout", "User", "P@ssword1", USERNAME);
        account.grantAuthority("ROLE_UNCONFIRMED");
        accountService.addAccount(account);

        int testConfirmationTimeout = 5; // 5 sec timeout (though this represents a 10 minute timeout in the actual code)
        accountService.verificationTimeoutStart(account.getId(), testConfirmationTimeout);
        int timeoutLeniency = 2;
        int toMillis = 1000;
        Thread.sleep((testConfirmationTimeout + timeoutLeniency) * toMillis);

        Account deletedAccount = accountRepository.findByEmail("timeoutDeleted@example.com");
        Assertions.assertNull(deletedAccount);
    }

    @Test
    void accountExistsAndIsConfirmed_CorrectCodeInputtedAndTimeoutTimePassed_AccountIsNotDeleted() throws Exception {
        Account account = new Account("timeout@example.com", "Timeout", "User", "P@ssword1", USERNAME);
        accountService.addAccount(account);
        SecurityContext securityContext = Mockito.mock(SecurityContext.class);
        Authentication authentication = Mockito.mock(Authentication.class);
        User user = new User(account.getEmail(), account.getPassword(), Collections.singletonList(new SimpleGrantedAuthority("ROLE_UNCONFIRMED")));


        int testConfirmationTimeout = 5; // 5 sec timeout (though this represents a 10 minute timeout in the actual code)
        accountService.verificationTimeoutStart(account.getId(), testConfirmationTimeout);
        int timeoutLeniency = 2;
        int toMillis = 1000;

        Mockito.when(authentication.getPrincipal()).thenReturn(user);
        Mockito.when(authentication.isAuthenticated()).thenReturn(true);
        Mockito.when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);

        mockMvc.perform(post("/confirmation")
                .param("code", account.getConfirmationCode()));

        Thread.sleep((testConfirmationTimeout + timeoutLeniency) * toMillis);

        Account confirmedAccount = accountRepository.findByEmail("timeout@example.com");
        Assertions.assertNotNull(confirmedAccount);
        Assertions.assertTrue(confirmedAccount.isConfirmed());
        Assertions.assertTrue(confirmedAccount.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_CONFIRMED")));

    }

    @AfterEach
    public void resetSecurityContext() {
        SecurityContextHolder.clearContext();
    }
}