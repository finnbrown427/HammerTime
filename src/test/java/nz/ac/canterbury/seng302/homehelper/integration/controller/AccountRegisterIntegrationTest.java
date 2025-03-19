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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;


import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
public class AccountRegisterIntegrationTest {
    @Autowired
    private AccountController accountController; //Autowire a real controller

    private MockMvc mockMvc;

    @Autowired
    private AccountService accountService; //Autowire a real service

    @MockBean
    private EmailService emailService;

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
                .param("username", "johndoe@gmail.com")
                .param("password", "P@ssword1")
                .param("confirmPassword", "P@ssword1"));
        //Check the account has been added to persistence and has correct values
        Account retrievedUser = accountRepository.findByEmail("johndoe@gmail.com");
        Assertions.assertNotNull(retrievedUser);
        Assertions.assertEquals("John", retrievedUser.getFName());
        Assertions.assertEquals("Doe", retrievedUser.getLName());
        //Email doesn't need checking as retrieval was succesful (or test failed)
        Assertions.assertNotEquals("P@ssword1", retrievedUser.getPassword()); //get password shouldn't match as hashed

        // Verify that the email service was called with the correct parameters
        Mockito.verify(emailService, Mockito.times(1)).sendConfirmationEmail(Mockito.eq("johndoe@gmail.com"), Mockito.eq(retrievedUser.getConfirmationCode()));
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

    @AfterEach
    void tearDown() {
        Mockito.reset(emailService);
    }
}
