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
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class EditProfileTest {

    @Autowired
    private AccountController accountController;

    private MockMvc mockMvc;

    @Autowired
    private AccountService accountService;

    @MockBean
    private EmailService emailService;

    @MockBean
    private AccountRepository accountRepository; // Mock the repository

    //Manual setup of MockMvc
    @PostConstruct
    public void setupMockMvc() {mockMvc = MockMvcBuilders.standaloneSetup(accountController).build();}

    @Test
    void submitForm_ValidInputs_EditsProfile() throws Exception {
        //Form is submitted with valid data
        mockMvc.perform(post("/register")
                .param("firstName", "John")
                .param("lastName", "Doe")
                .param("username", "johndoe@gmail.com")
                .param("password", "P@ssword1")
                .param("confirmPassword", "P@ssword1"));
        // Check the account has been added to persistence and has correct values
        Account retrievedUser = accountService.getAccount("johndoe@gmail.com");

        SecurityContext securityContext = Mockito.mock(SecurityContext.class);
        Authentication authentication = Mockito.mock(Authentication.class);

        Mockito.when(authentication.getPrincipal()).thenReturn(retrievedUser);
        Mockito.when(authentication.isAuthenticated()).thenReturn(true);
        Mockito.when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);

        // Mock update behavior
        Mockito.doAnswer(invocation -> {
            retrievedUser.setFName("Jane");
            retrievedUser.setLName("Bleep");
            retrievedUser.setEmail("jane@gmail.com");
            return retrievedUser;
        }).when(accountRepository).updateAccountBy("Jane", "Bleep", "jane@gmail.com", "johndoe@gmail.com");

        mockMvc.perform(post("/editProfile")
                .param("firstName", "Jane")
                .param("lastName", "Bleep")
                .param("emailAddress", "jane@gmail.com"))
                .andExpect(status().is3xxRedirection()) // Check for a redirection
                .andExpect(redirectedUrl("/profile"));
        // Check the account has been updated
        Account editedAccount = accountService.getAccount("jane@gmail.com");
        assertEquals("Jane", editedAccount.getFName());
        assertEquals("Bleep", editedAccount.getLName());
        // ensure password and ID  haven't changed
        assertEquals(retrievedUser.getPassword(), editedAccount.getPassword());
        assertEquals(retrievedUser.getId(), editedAccount.getId());
    }

    @Test
    void submitForm_InvalidInputs_DoesntEditProfile() throws Exception {
        //Form is submitted with valid data
        mockMvc.perform(post("/register")
                .param("firstName", "John")
                .param("lastName", "Doe")
                .param("username", "johndoe@gmail.com")
                .param("password", "P@ssword1")
                .param("confirmPassword", "P@ssword1"));
        // Check the account has been added to persistence and has correct values
        Account retrievedUser = accountService.getAccount("johndoe@gmail.com");
        mockMvc.perform(post("/editProfile")
                        .param("firstName", "")
                        .param("lastName", "Bleep")
                        .param("emailAddress", "jane@gmail.com"))
                        .andExpect(status().is2xxSuccessful())
                        .andExpect(view().name("editProfilePage"));
        // Check the account hasn't been updated
        Account editedAccount = accountService.getAccount("jane@gmail.com");
        assertNull(editedAccount);
        assertEquals("johndoe@gmail.com", retrievedUser.getEmail());
        assertEquals("Doe", retrievedUser.getLName());
        assertEquals("John", retrievedUser.getFName());
    }
}
