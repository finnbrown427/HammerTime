package nz.ac.canterbury.seng302.homehelper.integration.controller;

import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TagRepository;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class DisplayRenovationsControllerIUsersIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountService accountService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private RenovationRecordRepository renovationRecordRepository;

    @Autowired
    private TagRepository tagRepository;

    private static final String ACCOUNT_EMAIL = "bob@email.com";
    private static final String ACCOUNT_EMAIL_2 = "joe@email.com";
    private static final String ACCOUNT_EMAIL_3 = "alice@email.com";
    private static final String ACCOUNT_EMAIL_4 = "charlie@email.com";
    private static final String ACCOUNT_EMAIL_5 = "diana@email.com";
    private static final String ACCOUNT_FNAME = "bob";
    private static final String ACCOUNT_FNAME_2 = "joe";
    private static final String ACCOUNT_FNAME_3 = "Alice";
    private static final String ACCOUNT_FNAME_4 = "Charlie";
    private static final String ACCOUNT_FNAME_5 = "Diana";
    private static final String ACCOUNT_LNAME = "bobson";
    private static final String ACCOUNT_LNAME_2 = "joeson";
    private static final String ACCOUNT_LNAME_3 = "Johnson";
    private static final String ACCOUNT_LNAME_4 = "Brown";
    private static final String ACCOUNT_LNAME_5 = "Wilson";
    private static final String ACCOUNT_PASSWORD = "P4$$word";
    private static final String USERNAME = "spikyhair";
    private static final String USERNAME_2 = "testerName";
    private static final String USERNAME_3 = "alicegamer";
    private static final String USERNAME_4 = "charlieawesome";
    private static final String USERNAME_5 = "dianaartist";
    private static final String EMPTY_QUERY = "";
    private static final String VALID_USERNAME_QUERY_2 = "a";
    private static final String INVALID_USERNAME_QUERY = "sixseven";

    private Account account;
    private Account account2;
    private Account account3;
    private Account account4;
    private Account account5;

    @AfterEach
    void tearDown() {
        renovationRecordRepository.deleteAll();
        accountRepository.deleteAll();
        tagRepository.deleteAll();
    }

    @BeforeEach
    void setUp() {
        account = new Account(ACCOUNT_EMAIL, ACCOUNT_FNAME, ACCOUNT_LNAME, ACCOUNT_PASSWORD, USERNAME);
        accountRepository.save(account);
        account2 = new Account(ACCOUNT_EMAIL_2, ACCOUNT_FNAME_2, ACCOUNT_LNAME_2, ACCOUNT_PASSWORD, USERNAME_2);
        accountRepository.save(account2);

        account3 = new Account(ACCOUNT_EMAIL_3, ACCOUNT_FNAME_3, ACCOUNT_LNAME_3, ACCOUNT_PASSWORD, USERNAME_3);
        account4 = new Account(ACCOUNT_EMAIL_4, ACCOUNT_FNAME_4, ACCOUNT_LNAME_4, ACCOUNT_PASSWORD, USERNAME_4);
        account5 = new Account(ACCOUNT_EMAIL_5, ACCOUNT_FNAME_5, ACCOUNT_LNAME_5, ACCOUNT_PASSWORD, USERNAME_5);
        accountRepository.save(account3);
        accountRepository.save(account4);
        accountRepository.save(account5);
    }


    @Test
    void testSearchUsersByQuery_UsersMatchQuery_ReturnsMatchingResults() {
        // Make sure the accounts are public so they can be found by the search
        account.setIsPrivate(false);
        account2.setIsPrivate(false);
        accountRepository.save(account);
        accountRepository.save(account2);

        List<Account> accounts = accountRepository.findPublicUsersByQuery(VALID_USERNAME_QUERY_2);

        List<String> usernames = new ArrayList<>(accounts.stream()
                .map(Account::getUsername)
                .toList());
        assertEquals(2, accounts.size());
        assertTrue(usernames.contains("spikyhair"));
        assertTrue(usernames.contains("testerName"));
        usernames.sort(String::compareTo);
        assertEquals("spikyhair", usernames.get(0));
        assertEquals("testerName", usernames.get(1));
    }

    @Test
    void testSearchUsersByQuery_UsersDoNotMatchQuery_ReturnsNoResults() {
        // Make sure the accounts are public so they can be found by the search
        account.setIsPrivate(false);
        account2.setIsPrivate(false);
        accountRepository.save(account);
        accountRepository.save(account2);

        List<Account> accounts = accountRepository.findPublicUsersByQuery(INVALID_USERNAME_QUERY);

        assertEquals(0, accounts.size());
    }

    @Test
    void testSearchUsersByQuery_PrivateAndPublicAccountsExist_OnlyPublicAccountsAreReturned() {
        account.setIsPrivate(false);
        Account publicAccount = accountRepository.save(account);
        account2.setIsPrivate(true);
        Account privateAccount = accountRepository.save(account2);

        accountRepository.save(publicAccount);
        accountRepository.save(privateAccount);

        List<Account> accounts = accountRepository.findPublicUsersByQuery(EMPTY_QUERY);

        List<String> usernames = accounts.stream()
                .map(Account::getUsername)
                .toList();

        assertTrue(usernames.contains(USERNAME));
        assertFalse(usernames.contains(USERNAME_2));
        assertEquals(1, accounts.size());
    }

    @Test
    @Transactional
    @WithMockUser(username = "bob@email.com", roles = "CONFIRMED")
    void testSearchUsersByQuery_PrivateAndPublicAccountsExist_MvcOnlyPublicAccountsAreReturned() throws Exception {
        account.setIsPrivate(false);
        account2.setIsPrivate(true);
        account3.setIsPrivate(false);
        account4.setIsPrivate(false);
        account5.setIsPrivate(true);
        // Bob, Alice and Charlie are public, Joe and Diana are private
        accountRepository.save(account);
        accountRepository.save(account2);
        accountRepository.save(account3);
        accountRepository.save(account4);
        accountRepository.save(account5);

        MvcResult result = mockMvc.perform(get("/renovationSearchResultsPage")
                        .param("query", EMPTY_QUERY))
                .andExpect(status().isOk())
                .andExpect(view().name("renovationSearchResultsPage"))
                .andExpect(model().attributeExists("pagedUsers"))
                .andReturn();

        @SuppressWarnings("unchecked")
        Page<Account> pagedUsers = (Page<Account>) result.getModelAndView().getModel().get("pagedUsers");
        List<Account> accounts = pagedUsers.getContent();

        List<String> usernames = accounts.stream()
                .map(Account::getUsername)
                .toList();

        assertEquals(3, accounts.size());
        assertTrue(usernames.contains(USERNAME));
        assertTrue(usernames.contains(USERNAME_3));
        assertTrue(usernames.contains(USERNAME_4));
        assertFalse(usernames.contains(USERNAME_2));
        assertFalse(usernames.contains(USERNAME_5));

        // alphabetical ordering
        assertEquals(USERNAME_3, usernames.get(0));
        assertEquals(USERNAME_4, usernames.get(1));
        assertEquals(USERNAME, usernames.get(2));
    }
}
