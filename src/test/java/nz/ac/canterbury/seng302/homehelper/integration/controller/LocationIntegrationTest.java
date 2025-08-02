package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.AccountController;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import nz.ac.canterbury.seng302.homehelper.service.AddressService;
import nz.ac.canterbury.seng302.homehelper.service.EmailService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
public class LocationIntegrationTest {
    @Autowired
    private AccountController accountController; //Autowire a real controller

    private MockMvc mockMvc;

    @MockBean
    private AddressService addressService;

    @MockBean
    private EmailService emailService;

    private static final String VALID_FIRST_NAME = "John";
    private static final String LAST_NAME = "Doe";
    private static final String VALID_PASSWORD = "P@ssword1";
    private static final String STREET_ADDRESS = "12 Ilam road";
    private static final String SUBURB = "Redwood";
    private static final String CITY = "Christchurch";
    private static final String COUNTRY = "USA";
    private static final String POSTCODE = "1234";
    private static final String INVALID_FIRST_NAME = "😂Brooooo ts name is not valid??";

    @Autowired
    private AccountRepository accountRepository; //Autowire a real service

    //Manual setup of MockMvc
    @PostConstruct
    public void setupMockMvc() {
        mockMvc = MockMvcBuilders.standaloneSetup(accountController).build();
    }

    @BeforeEach
    public void SetUp() {
        accountRepository.deleteAll();
    }

    @AfterEach
    public void tearDown() {
        accountRepository.deleteAll();
    }

    @Test
    void attemptToRegisterNewAccount_NoAddressProvided_FormCanBeSubmittedAndAccountExists() throws Exception {
        // Perform the registration request
        mockMvc.perform(post("/register")
                .param("firstName", VALID_FIRST_NAME)
                .param("lastName", LAST_NAME)
                .param("username", "johnnydepp@gmail.com")
                .param("password", VALID_PASSWORD)
                .param("confirmPassword", VALID_PASSWORD)
                .param("streetAddress", "")
                .param("suburb", "")
                .param("city", "")
                .param("country", "")
                .param("postcode", ""))
                .andExpect(status().is3xxRedirection());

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
    void attemptToRegisterNewAccount_AllLocationFieldsProvidedExceptStreetAddress_ValidationErrorsAndAccountNotCreated() throws Exception {
        // Perform the registration request
        mockMvc.perform(post("/register")
                .param("firstName", VALID_FIRST_NAME)
                .param("lastName", LAST_NAME)
                .param("username", "johnnydepp@gmail.com")
                .param("password", VALID_PASSWORD)
                .param("confirmPassword", VALID_PASSWORD)
                .param("streetAddress", "")
                .param("suburb", SUBURB)
                .param("city", CITY)
                .param("country", COUNTRY)
                .param("postcode", POSTCODE))
                .andExpect(status().is2xxSuccessful());

        //Check the account has not been added to persistence
        Account retrievedUser = accountRepository.findByEmail("johnnydepp@gmail.com");
        Assertions.assertNull(retrievedUser);
    }

    @Test
    void attemptToRegisterNewAccount_AllLocationFieldsProvidedExceptSuburb_FormCanBeSubmittedAndAccountExists() throws Exception {
        // Perform the registration request
        mockMvc.perform(post("/register")
                .param("firstName", VALID_FIRST_NAME)
                .param("lastName", LAST_NAME)
                .param("username", "johnnydepp@gmail.com")
                .param("password", VALID_PASSWORD)
                .param("confirmPassword", VALID_PASSWORD)
                .param("streetAddress", STREET_ADDRESS)
                .param("suburb", "")
                .param("city", CITY)
                .param("country", COUNTRY)
                .param("postcode", POSTCODE))
                .andExpect(status().is3xxRedirection());

        //Check the account has been added to persistence and has correct values
        Account retrievedUser = accountRepository.findByEmail("johnnydepp@gmail.com");
        Assertions.assertNotNull(retrievedUser);
    }

    @Test
    void attemptToRegisterNewAccount_AllLocationFieldsProvidedExceptPostcode_ValidationErrorsAndAccountNotCreated() throws Exception {
        // Perform the registration request
        mockMvc.perform(post("/register")
                .param("firstName", VALID_FIRST_NAME)
                .param("lastName", LAST_NAME)
                .param("username", "johnnydepp@gmail.com")
                .param("password", VALID_PASSWORD)
                .param("confirmPassword", VALID_PASSWORD)
                .param("streetAddress", "")
                .param("suburb", SUBURB)
                .param("city", CITY)
                .param("country", COUNTRY)
                .param("postcode", ""))
                .andExpect(status().is2xxSuccessful());

        //Check the account has not been added to persistence
        Account retrievedUser = accountRepository.findByEmail("johnnydepp@gmail.com");
        Assertions.assertNull(retrievedUser);
    }

    @Test
    void attemptToRegisterNewAccount_AllLocationFieldsProvidedExceptCountry_ValidationErrorsAndAccountNotCreated() throws Exception {
        // Perform the registration request
        mockMvc.perform(post("/register")
                        .param("firstName", VALID_FIRST_NAME)
                        .param("lastName", LAST_NAME)
                        .param("username", "johnnydepp@gmail.com")
                        .param("password", VALID_PASSWORD)
                        .param("confirmPassword", VALID_PASSWORD)
                        .param("streetAddress", "")
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", "")
                        .param("postcode", POSTCODE))
                .andExpect(status().is2xxSuccessful());

        //Check the account has not been added to persistence
        Account retrievedUser = accountRepository.findByEmail("johnnydepp@gmail.com");
        Assertions.assertNull(retrievedUser);
    }

    @Test
    void attemptToRegisterNewAccount_AllLocationFieldsProvidedExceptCity_ValidationErrorsAndAccountNotCreated() throws Exception {
        // Perform the registration request
        mockMvc.perform(post("/register")
                        .param("firstName", VALID_FIRST_NAME)
                        .param("lastName", LAST_NAME)
                        .param("username", "johnnydepp@gmail.com")
                        .param("password", VALID_PASSWORD)
                        .param("confirmPassword", VALID_PASSWORD)
                        .param("streetAddress", STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", "")
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE))
                .andExpect(status().is2xxSuccessful());

        //Check the account has not been added to persistence
        Account retrievedUser = accountRepository.findByEmail("johnnydepp@gmail.com");
        Assertions.assertNull(retrievedUser);
    }

    @Test
    void attemptToRegisterNewAccount_AllLocationFieldsProvided_FormCanBeSubmittedAndAccountExists() throws Exception {
        // Perform the registration request
        mockMvc.perform(post("/register")
                        .param("firstName", VALID_FIRST_NAME)
                        .param("lastName", LAST_NAME)
                        .param("username", "johnnydepp@gmail.com")
                        .param("password", VALID_PASSWORD)
                        .param("confirmPassword", VALID_PASSWORD)
                        .param("streetAddress", STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE))
                .andExpect(status().is3xxRedirection());

        //Check the account has not been added to persistence
        Account retrievedUser = accountRepository.findByEmail("johnnydepp@gmail.com");
        Assertions.assertNotNull(retrievedUser);
    }

    @ParameterizedTest
    @CsvSource({
            "123A-B Main St., Christchurch, 8011, Christchurch, New Zealand",
            "45 Queen's Road., Mt Eden, 1024, Auckland, New Zealand",
            "A, Suburb, 1234, City, Country",
            "1, Suburb, 1234, City, Country",
            "Main-St O'Connell Rd., Suburb, 1234, City, Country",

            "123 Main St, Christ-church, 8011, Christchurch, New Zealand",
            "45 Queen St, Mt O'Eden, 1024, Auckland, New Zealand",
            "123 Main St, A, 1234, City, Country",
            "123 Main St, Sub-urb O'Malley 123, 1234, City, Country",

            "123 Main St, Christchurch, 8011, Christ-church, New Zealand",
            "45 Queen St, Suburb, 1024, O'Auckland, New Zealand",
            "123 Main St, Suburb, 1234, A, Country",
            "123 Main St, Suburb, 1234, City-Town O'Malley, Country",

            "123 Main St, Christchurch, ABC123, Christchurch, New Zealand",
            "45 Queen St, Auckland, 12 34, Auckland, New Zealand",
            "123 Main St, Suburb, A B, City, Country",
            "123 Main St, Suburb, 1, City, Country",
            "123 Main St, Suburb, A, City, Country",

            "123 Main St, Christchurch, 8011, Christchurch, New-Zealand",
            "45 Queen St, Auckland, 1024, Auckland, O'Zealand",
            "123 Main St, Suburb, 1234, City, A B",
            "123 Main St, Suburb, 1234, City, A",
            "123 Main St, Suburb, 1234, City, United-Kingdom O'Brien",
    })
    void attemptToRegisterNewAccount_AllLocationFieldsProvided_FormCanBeSubmittedAndAccountExists(String streetAddress, String suburb, String postcode, String city, String country) throws Exception {
        // Perform the registration request
        mockMvc.perform(post("/register")
                        .param("firstName", VALID_FIRST_NAME)
                        .param("lastName", LAST_NAME)
                        .param("username", "johnnydepp@gmail.com")
                        .param("password", VALID_PASSWORD)
                        .param("confirmPassword", VALID_PASSWORD)
                        .param("streetAddress", streetAddress)
                        .param("suburb", suburb)
                        .param("city", city)
                        .param("country", country)
                        .param("postcode", postcode))
                .andExpect(status().is3xxRedirection());

        //Check the account has not been added to persistence
        Account retrievedUser = accountRepository.findByEmail("johnnydepp@gmail.com");
        Assertions.assertNotNull(retrievedUser);
    }
}
