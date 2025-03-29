package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;

import jakarta.servlet.http.HttpServletRequest;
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
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
public class AccountRegisterIntegrationTest {
    @Autowired
    private AccountController accountController; //Autowire a real controller

    private MockMvc mockMvc;

    @Autowired
    private AccountService accountService; //Autowire a real service

    @MockBean
    private EmailService emailService;
    private HttpServletRequest request;

    @MockBean
    private AccountService accountServiceMock;

    @MockBean
    private AuthenticationManager authenticationManager;

    private final String VALID_FIRST_NAME = "John";
    private final String LAST_NAME = "Doe";
    private final String VALID_EMAIL = "john.doe@example.com";
    private final String VALID_PASSWORD = "P@ssword1";
    @Autowired
    private AccountRepository accountRepository; //Autowire a real service

    //Manual setup of MockMvc
    @PostConstruct
    public void setupMockMvc() {mockMvc = MockMvcBuilders.standaloneSetup(accountController).build();}


    @Test
    void submitFormCreatesAccount_ValidInputs_EmailSentAndAccountExists() throws Exception {
        // Perform the registration request
        mockMvc.perform(post("/register")
                .param("firstName", "John")
                .param("lastName", "Doe")
                .param("username", "johnnydepp@gmail.com")
                .param("password", "P@ssword1")
                .param("confirmPassword", "P@ssword1"));
        //Check the account has been added to persistence and has correct values
        Account retrievedUser = accountRepository.findByEmail("johnnydepp@gmail.com");
        Assertions.assertNotNull(retrievedUser);
        Assertions.assertEquals("John", retrievedUser.getFName());
        Assertions.assertEquals("Doe", retrievedUser.getLName());
        //Email doesn't need checking as retrieval was succesful (or test failed)
        Assertions.assertNotEquals("P@ssword1", retrievedUser.getPassword()); //get password shouldn't match as hashed

        // Verify that the email service was called with the correct parameters
        Mockito.verify(emailService, Mockito.times(1)).sendConfirmationEmail(Mockito.eq("johnnydepp@gmail.com"), Mockito.eq(retrievedUser.getConfirmationCode()));
    }

    @Test
    void submitFormCreatesAccount_InvalidFormData_AccountDoesNotExistAndEmailNotSent() throws Exception {
        //Form is submitted with invalid data
        mockMvc.perform(post("/register")
                .param("firstName", "")
                .param("lastName", "Doe")
                .param("username", "janedoe@gmail.com")
                .param("password", "P@ssword1")
                .param("confirmPassword", "P@ssword1"));
        //Check the account has not been added to persistence as invalid first name
        Account retrievedUser = accountRepository.findByEmail("janedoe@gmail.com");
        Assertions.assertNull(retrievedUser);

        Mockito.verify(emailService, Mockito.times(0)).sendConfirmationEmail(Mockito.eq("janedoe@gmail.com"), Mockito.anyString());
    }

    @Test
    //FAILING TEST CHECK ISSUES WITH BEFORE TIMEOUT CALL GET ID IN ACCOUNT CONTROLLER
    //TEST IS SAME AS UNIT TEST WITH SAME NAME AS WAS TRYING BOTH TYPES
    public void testSubmitForm_validCredentialsEntered_redirectToConfirmationPageAndStartTimeout() throws Exception {
        when(accountServiceMock.accountExists("test@example.com")).thenReturn(false);

        Authentication authentication = mock(Authentication.class);
        when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(authentication);


        mockMvc.perform(post("/register")
                        .param("firstName", "John")
                        .param("lastName", "Doe")
                        .param("username", "test@example.com")
                        .param("password", "P@ssword1")
                        .param("confirmPassword", "P@ssword1"))
                .andExpect(status().isOk())  // Expecting redirection after success
                .andExpect(redirectedUrl("/confirmation"));  // Redirect to confirmation page



        verify(accountServiceMock, times(1)).addAccount(any(Account.class));
        verify(emailService, times(1)).sendConfirmationEmail(eq("test@example.com"), anyString());
    }
}
