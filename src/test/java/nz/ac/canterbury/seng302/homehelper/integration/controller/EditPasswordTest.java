package nz.ac.canterbury.seng302.homehelper.integration.controller;


import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.AccountController;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.EmailService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class EditPasswordTest {

    @Autowired
    private AccountController accountController;

    private MockMvc mockMvc;

    @Autowired
    private AccountService accountService;

    @MockBean
    private EmailService emailService;

    //Manual setup of MockMvc
    @PostConstruct
    public void setupMockMvc() {mockMvc = MockMvcBuilders.standaloneSetup(accountController).build();}


    private final String VALID_FIRST_NAME = "John";
    private final String LAST_NAME = "Doe";
    private final String VALID_EMAIL = "john.doe@uclive.ac.nz";
    private final String VALID_OLD_PASSWORD = "P@ssword1";
    private final String VALID_NEW_PASSWORD = "aA1!1111";
    private final String INVALID_PASSWORD = "password";
    private static PasswordEncoder passwordEncoder;

    @BeforeAll
    public static void setup() {
        passwordEncoder = new BCryptPasswordEncoder();
    }

    @Test
    void submitForm_ValidInputs_UpdatesPassword() throws Exception {
        // First a user is registered
        mockMvc.perform(post("/register")
                .param("firstName", VALID_FIRST_NAME)
                .param("lastName", LAST_NAME)
                .param("username", VALID_EMAIL)
                .param("password", VALID_OLD_PASSWORD)
                .param("confirmPassword", VALID_OLD_PASSWORD));
        // Check the account has been added to persistence and has correct values
        Account retrievedUser = accountService.getAccount(VALID_EMAIL);
        mockMvc.perform(post("/editPassword")
                .param( "oldPassword", VALID_OLD_PASSWORD)
                .param("newPassword", VALID_NEW_PASSWORD)
                .param("confirmPassword", VALID_NEW_PASSWORD))
                .andExpect(status().is3xxRedirection()) // Check for a redirection
                .andExpect(redirectedUrl("/editProfile"));
        assertTrue(accountService.isValidPassword(VALID_EMAIL, VALID_NEW_PASSWORD));
    }

}
