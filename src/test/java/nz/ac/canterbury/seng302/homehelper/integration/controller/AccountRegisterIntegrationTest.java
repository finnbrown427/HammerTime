package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;

import nz.ac.canterbury.seng302.homehelper.controller.AccountController;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import nz.ac.canterbury.seng302.homehelper.service.AddressService;
import nz.ac.canterbury.seng302.homehelper.service.EmailService;
import nz.ac.canterbury.seng302.homehelper.validation.ValidationLimits;
import org.junit.jupiter.api.*;

import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.ModelAndView;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
public class AccountRegisterIntegrationTest {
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
    private static final String USERNAME = "SpikyDude";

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
    void submitFormCreatesAccount_ValidInputs_EmailSentAndAccountExists() throws Exception {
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
                .param("postcode", POSTCODE)
                .param("accountUsername", USERNAME));

        //Check the account has been added to persistence and has correct values
        Account retrievedUser = accountRepository.findByEmail("johnnydepp@gmail.com");
        Assertions.assertNotNull(retrievedUser);
        Assertions.assertEquals("John", retrievedUser.getFName());
        Assertions.assertEquals("Doe", retrievedUser.getLName());
        //ensure the username is saved in lowercase
        Assertions.assertEquals(USERNAME.toLowerCase(), retrievedUser.getUsername());
        //Email doesn't need checking as retrieval was successful (or test failed)
        Assertions.assertNotEquals("P@ssword1", retrievedUser.getPassword()); //get password shouldn't match as hashed

        // Verify that the email service was called with the correct parameters
        Mockito.verify(emailService, Mockito.times(1)).sendConfirmationEmail(Mockito.eq("johnnydepp@gmail.com"), Mockito.eq(retrievedUser.getConfirmationCode()));
    }

    @Test
    void submitFormCreatesAccount_ValidInputsNoAddress_EmailSentAndAccountExists() throws Exception {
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
                .param("postcode", "")
                .param("accountUsername", USERNAME));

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
                .param("confirmPassword", "P@ssword1")
                .param("streetAddress", STREET_ADDRESS)
                .param("suburb", SUBURB)
                .param("city", CITY)
                .param("postcode", POSTCODE)
                .param("accountUsername", USERNAME));
        //Check the account has not been added to persistence as invalid first name
        Account retrievedUser = accountRepository.findByEmail("janedoe@gmail.com");
        Assertions.assertNull(retrievedUser);

        Mockito.verify(emailService, Mockito.times(0)).sendConfirmationEmail(Mockito.eq("janedoe@gmail.com"), Mockito.anyString());
    }

    @Test
    void submitFormCreatesAccount_InvalidEmojiInLastName_AccountDoesNotExistAndEmailNotSent() throws Exception {
        //Form is submitted with invalid data
        mockMvc.perform(post("/register")
                .param("firstName", "John")
                .param("lastName", INVALID_FIRST_NAME)
                .param("username", "janedoe@gmail.com")
                .param("password", "P@ssword1")
                .param("confirmPassword", "P@ssword1")
                .param("streetAddress", STREET_ADDRESS)
                .param("suburb", SUBURB)
                .param("city", CITY)
                .param("postcode", POSTCODE)
                .param("accountUsername", USERNAME));
        //Check the account has not been added to persistence as invalid first name
        Account retrievedUser = accountRepository.findByEmail("janedoe@gmail.com");
        Assertions.assertNull(retrievedUser);

        Mockito.verify(emailService, Mockito.times(0)).sendConfirmationEmail(Mockito.eq("janedoe@gmail.com"), Mockito.anyString());
    }

    @Test
    void submitFormCreatesAccount_InvalidFormData2_AccountDoesNotExistAndEmailNotSent() throws Exception {
        //Form is submitted with invalid data
        mockMvc.perform(post("/register")
                .param("firstName", "  ")
                .param("lastName", "  ")
                .param("username", "janeoe@gmail.com")
                .param("password", "P@ssword2")
                .param("confirmPassword", "P@ssword2")
                .param("streetAddress", "12 Ilam Road")
                .param("suburb", "Redwood")
                .param("city", CITY)
                .param("postcode", POSTCODE)
                .param("accountUsername", USERNAME));
        //Check the account has not been added to persistence as invalid first name
        Account retrievedUser = accountRepository.findByEmail("janeoe@gmail.com");
        Assertions.assertNull(retrievedUser);

        Mockito.verify(emailService, Mockito.times(0)).sendConfirmationEmail(Mockito.eq("janeoe@gmail.com"), Mockito.anyString());
    }

    @Test
    void submitFormCreatesAccount_validAddressData_AddressCreatedAndAccountCreatedAndEmailSent() throws Exception {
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
                .param("postcode", POSTCODE)
                .param("accountUsername", USERNAME));

        //Check the account has been added to persistence and has correct values
        Account retrievedUser = accountRepository.findByEmail("johnnydepp@gmail.com");
        Assertions.assertNotNull(retrievedUser);
        Assertions.assertEquals("John", retrievedUser.getFName());
        Assertions.assertEquals("Doe", retrievedUser.getLName());
        //Email doesn't need checking as retrieval was succesful (or test failed)
        Assertions.assertNotEquals("P@ssword1", retrievedUser.getPassword()); //get password shouldn't match as hashed

        // Verify that the email service was called with the correct parameters
        Mockito.verify(emailService, Mockito.times(1)).sendConfirmationEmail(Mockito.eq("johnnydepp@gmail.com"), Mockito.eq(retrievedUser.getConfirmationCode()));
        Mockito.verify(addressService, Mockito.times(1)).save(Mockito.eq(null), Mockito.eq(STREET_ADDRESS), Mockito.eq(SUBURB), Mockito.eq(CITY), Mockito.eq(COUNTRY), Mockito.eq(POSTCODE));
    }

    @Test
    void submitRegistrationForm_invalidAddressData_AccountNotCreated() throws Exception {
        // Perform the registration request
        mockMvc.perform(post("/register")
                .param("firstName", VALID_FIRST_NAME)
                .param("lastName", LAST_NAME)
                .param("username", "johnnydepp2@gmail.com")
                .param("password", VALID_PASSWORD)
                .param("confirmPassword", VALID_PASSWORD)
                .param("streetAddress", "x".repeat(ValidationLimits.MAX_STREET_ADDRESS_LENGTH + 1))
                .param("suburb", SUBURB)
                .param("city", CITY)
                .param("country", COUNTRY)
                .param("postcode", POSTCODE)
                .param("accountUsername", USERNAME));

        //Check the account has been added to persistence and has correct values
        Account retrievedUser = accountRepository.findByEmail("johnnydepp2@gmail.com");
        Assertions.assertNull(retrievedUser);

        Mockito.verify(emailService, Mockito.times(0)).sendConfirmationEmail(Mockito.eq("johnnydepp2@gmail.com"), Mockito.anyString());

    }

    @Test
    void submitRegistrationForm_invalidUsernameFormat_AccountNotCreated() throws Exception {

        String invalidUsername = "%invalid%";
        // Perform the registration request
        mockMvc.perform(post("/register")
                .param("firstName", VALID_FIRST_NAME)
                .param("lastName", LAST_NAME)
                .param("username", "johnnydepp2@gmail.com")
                .param("password", VALID_PASSWORD)
                .param("confirmPassword", VALID_PASSWORD)
                .param("streetAddress", "x".repeat(ValidationLimits.MAX_STREET_ADDRESS_LENGTH + 1))
                .param("suburb", SUBURB)
                .param("city", CITY)
                .param("country", COUNTRY)
                .param("postcode", POSTCODE)
                .param("accountUsername", invalidUsername));

        //Check the account has been added to persistence and has correct values
        Account retrievedUser = accountRepository.findByEmail("johnnydepp2@gmail.com");
        Assertions.assertNull(retrievedUser);

        Mockito.verify(emailService, Mockito.times(0)).sendConfirmationEmail(Mockito.eq("johnnydepp2@gmail.com"), Mockito.anyString());

    }

    @Test
    void submitRegistrationForm_InvalidFirstName_AddressFieldsNotCleared() throws Exception {
        String streetAddress = STREET_ADDRESS;
        String suburb = SUBURB;
        String city = CITY;
        String country = COUNTRY;
        String postcode = POSTCODE;

        MvcResult mvcResult = mockMvc.perform(post("/register")
                        .param("firstName", INVALID_FIRST_NAME)
                        .param("lastName", LAST_NAME)
                        .param("username", "addressnotcleared@gmail.com")
                        .param("password", VALID_PASSWORD)
                        .param("confirmPassword", VALID_PASSWORD)
                        .param("streetAddress", streetAddress)
                        .param("suburb", suburb)
                        .param("city", city)
                        .param("country", country)
                        .param("postcode", postcode)
                        .param("accountUsername", USERNAME))
                .andExpect(result -> {
                    String view = result.getResponse().getForwardedUrl();
                    Assertions.assertTrue(view != null && view.contains("registrationPage"));
                })
                .andReturn();

        // Ensure account not created
        Account retrievedUser = accountRepository.findByEmail("addressnotcleared@gmail.com");
        Assertions.assertNull(retrievedUser);
        Mockito.verify(emailService, Mockito.times(0)).sendConfirmationEmail(Mockito.eq("addressnotcleared@gmail.com"), Mockito.anyString());

        // Check address fields are not cleared
        ModelAndView mav = mvcResult.getModelAndView();
        Assertions.assertNotNull(mav);
        Assertions.assertEquals(streetAddress, mav.getModel().get("streetAddress"));
        Assertions.assertEquals(suburb, mav.getModel().get("suburb"));
        Assertions.assertEquals(city, mav.getModel().get("city"));
        Assertions.assertEquals(country, mav.getModel().get("country"));
        Assertions.assertEquals(postcode, mav.getModel().get("postcode"));
    }



}
