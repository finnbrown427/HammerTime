package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;

import nz.ac.canterbury.seng302.homehelper.controller.AccountController;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.EmailService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;


import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
    void submitFormCreatesAccount_ValidInputs_AccountExists() throws Exception {
        //Form is submitted with valid data
        mockMvc.perform(post("/register")
                .param("firstName", "John")
                .param("lastName", "Doe")
                .param("username", "johndoe@gmail.com")
                .param("password", "P@ssword1")
                .param("confirmPassword", "P@ssword1"));
        //Check the account has been added to persistence and has correct values
        Account retrievedUser = accountRepository.findByEmail("johndoe@gmail.com");
        Assertions.assertEquals("John", retrievedUser.getFName());
        Assertions.assertEquals("Doe", retrievedUser.getLName());
        //Email doesn't need checking as retrieval was succesful (or test failed)
        Assertions.assertNotEquals("P@ssword1", retrievedUser.getPassword()); //get password shouldn't match as hashed
    }

    @Test
    void submitFormCreatesAccount_InvalidInputs_AccountExists() throws Exception {
        //Form is submitted with valid data
        mockMvc.perform(post("/register")
                .param("firstName", "")
                .param("lastName", "Doe")
                .param("username", "janedoe@gmail.com")
                .param("password", "P@ssword1")
                .param("confirmPassword", "P@ssword1"));
        //Check the account has not been added to persistence as invalid first name
        Account retrievedUser = accountRepository.findByEmail("janedoe@gmail.com");
        Assertions.assertNull(retrievedUser);
    }

}
