package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.AccountController;
import nz.ac.canterbury.seng302.homehelper.controller.RenovationFormController;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import nz.ac.canterbury.seng302.homehelper.service.*;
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
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
public class AddressIntegrationTest {
    @Autowired
    private AccountController accountController;

    @Autowired
    private RenovationFormController renovationFormController;

    private MockMvc mockMvc;

    @Autowired
    private AddressService addressService;

    @Autowired
    private AccountService accountService;

    @Autowired
    private RenovationRecordService renovationRecordService;

    @Autowired
    private RenovationRecordRepository renovationRecordRepository;

    @Autowired
    private RoomService roomService;

    @Autowired
    private RoomRepository roomRepository;

    @MockBean
    private EmailService emailService;

    private static final String VALID_FIRST_NAME = "John";
    private static final String LAST_NAME = "Doe";
    private static final String VALID_PASSWORD = "P@ssword1";
    private static final String JACK_EMAIL = "jack@email.com";
    private static final String JOHNNY_EMAIL = "johnny@gmail.com";
    private static final String USERNAME = "MyNameJohn";
    private static final String STREET_ADDRESS = "12 Ilam road";
    private static final String INVALID_STREET_ADDRESS = "1234";
    private static final String SUBURB = "Redwood";
    private static final String CITY = "Christchurch";
    private static final String COUNTRY = "USA";
    private static final String POSTCODE = "1234";
    private static final String RENOVATION_NAME = "Kitchen Renovation";
    private static final String RENOVATION_DESCRIPTION = "Renovation of the kitchen area";

    @Autowired
    private AccountRepository accountRepository; //Autowire a real service

    //Manual setup of MockMvc
    @PostConstruct
    public void setupMockMvc() {
        mockMvc = MockMvcBuilders.standaloneSetup(accountController, renovationFormController).build();
    }

    @BeforeEach
    public void SetUp() {
        accountRepository.deleteAll();
        renovationRecordRepository.deleteAll();
        roomRepository.deleteAll();
    }

    @AfterEach
    public void tearDown() {
        accountRepository.deleteAll();
        renovationRecordRepository.deleteAll();
        roomRepository.deleteAll();
    }

    @Test
    @Transactional
    void attemptToRegisterNewAccount_NoAddressProvided_FormCanBeSubmittedAndAccountExists() throws Exception {
        // Perform the registration request
        mockMvc.perform(post("/register")
                .param("firstName", VALID_FIRST_NAME)
                .param("lastName", LAST_NAME)
                .param("username", JOHNNY_EMAIL)
                .param("password", VALID_PASSWORD)
                .param("confirmPassword", VALID_PASSWORD)
                .param("streetAddress", "")
                .param("suburb", "")
                .param("city", "")
                .param("country", "")
                .param("postcode", "")
                .param("accountUsername", USERNAME))
                .andExpect(status().is3xxRedirection());

        //Check the account has been added to persistence and has correct values
        Account retrievedUser = accountRepository.findByEmail(JOHNNY_EMAIL);
        Assertions.assertNotNull(retrievedUser);
        Assertions.assertEquals("John", retrievedUser.getFName());
        Assertions.assertEquals("Doe", retrievedUser.getLName());
        //Email doesn't need checking as retrieval was succesful (or test failed)
        Assertions.assertNotEquals("P@ssword1", retrievedUser.getPassword()); //get password shouldn't match as hashed

        // Verify that the email service was called with the correct parameters
        Mockito.verify(emailService, Mockito.times(1)).sendConfirmationEmail(Mockito.eq(JOHNNY_EMAIL), Mockito.eq(retrievedUser.getConfirmationCode()));
    }

    @Test
    @Transactional
    void attemptToRegisterNewAccount_AllLocationFieldsProvidedExceptStreetAddress_ValidationErrorsAndAccountNotCreated() throws Exception {
        // Perform the registration request
        mockMvc.perform(post("/register")
                .param("firstName", VALID_FIRST_NAME)
                .param("lastName", LAST_NAME)
                .param("username", JOHNNY_EMAIL)
                .param("password", VALID_PASSWORD)
                .param("confirmPassword", VALID_PASSWORD)
                .param("streetAddress", "")
                .param("suburb", SUBURB)
                .param("city", CITY)
                .param("country", COUNTRY)
                .param("postcode", POSTCODE)
                .param("accountUsername", USERNAME)
                )
                .andExpect(status().is2xxSuccessful());

        //Check the account has not been added to persistence
        Account retrievedUser = accountRepository.findByEmail(JOHNNY_EMAIL);
        Assertions.assertNull(retrievedUser);
    }

    @Test
    @Transactional
    void attemptToRegisterNewAccount_AllLocationFieldsProvidedExceptSuburb_FormCanBeSubmittedAndAccountExists() throws Exception {
        // Perform the registration request
        mockMvc.perform(post("/register")
                .param("firstName", VALID_FIRST_NAME)
                .param("lastName", LAST_NAME)
                .param("username", JOHNNY_EMAIL)
                .param("password", VALID_PASSWORD)
                .param("confirmPassword", VALID_PASSWORD)
                .param("streetAddress", STREET_ADDRESS)
                .param("suburb", "")
                .param("city", CITY)
                .param("country", COUNTRY)
                .param("postcode", POSTCODE)
                .param("accountUsername", USERNAME))
                .andExpect(status().is3xxRedirection());

        //Check the account has been added to persistence and has correct values
        Account retrievedUser = accountRepository.findByEmail(JOHNNY_EMAIL);
        Assertions.assertNotNull(retrievedUser);
    }

    @Test
    @Transactional
    void attemptToRegisterNewAccount_AllLocationFieldsProvidedExceptPostcode_ValidationErrorsAndAccountNotCreated() throws Exception {
        // Perform the registration request
        mockMvc.perform(post("/register")
                .param("firstName", VALID_FIRST_NAME)
                .param("lastName", LAST_NAME)
                .param("username", JOHNNY_EMAIL)
                .param("password", VALID_PASSWORD)
                .param("confirmPassword", VALID_PASSWORD)
                .param("streetAddress", "")
                .param("suburb", SUBURB)
                .param("city", CITY)
                .param("country", COUNTRY)
                .param("postcode", "")
                .param("accountUsername", USERNAME))
                .andExpect(status().is2xxSuccessful());

        //Check the account has not been added to persistence
        Account retrievedUser = accountRepository.findByEmail(JOHNNY_EMAIL);
        Assertions.assertNull(retrievedUser);
    }

    @Test
    @Transactional
    void attemptToRegisterNewAccount_AllLocationFieldsProvidedExceptCountry_ValidationErrorsAndAccountNotCreated() throws Exception {
        // Perform the registration request
        mockMvc.perform(post("/register")
                        .param("firstName", VALID_FIRST_NAME)
                        .param("lastName", LAST_NAME)
                        .param("username", JOHNNY_EMAIL)
                        .param("password", VALID_PASSWORD)
                        .param("confirmPassword", VALID_PASSWORD)
                        .param("streetAddress", "")
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", "")
                        .param("postcode", POSTCODE)
                        .param("accountUsername", USERNAME))
                .andExpect(status().is2xxSuccessful());

        //Check the account has not been added to persistence
        Account retrievedUser = accountRepository.findByEmail(JOHNNY_EMAIL);
        Assertions.assertNull(retrievedUser);
    }

    @Test
    @Transactional
    void attemptToRegisterNewAccount_AllLocationFieldsProvidedExceptCity_ValidationErrorsAndAccountNotCreated() throws Exception {
        // Perform the registration request
        mockMvc.perform(post("/register")
                        .param("firstName", VALID_FIRST_NAME)
                        .param("lastName", LAST_NAME)
                        .param("username", JOHNNY_EMAIL)
                        .param("password", VALID_PASSWORD)
                        .param("confirmPassword", VALID_PASSWORD)
                        .param("streetAddress", STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", "")
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE)
                        .param("accountUsername", USERNAME))
                .andExpect(status().is2xxSuccessful());

        //Check the account has not been added to persistence
        Account retrievedUser = accountRepository.findByEmail(JOHNNY_EMAIL);
        Assertions.assertNull(retrievedUser);
    }

    @Test
    @Transactional
    void attemptToRegisterNewAccount_AllLocationFieldsProvided_FormCanBeSubmittedAndAccountExists() throws Exception {
        // Perform the registration request
        mockMvc.perform(post("/register")
                        .param("firstName", VALID_FIRST_NAME)
                        .param("lastName", LAST_NAME)
                        .param("username", JOHNNY_EMAIL)
                        .param("password", VALID_PASSWORD)
                        .param("confirmPassword", VALID_PASSWORD)
                        .param("streetAddress", STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE)
                        .param("accountUsername", USERNAME))
                .andExpect(status().is3xxRedirection());

        //Check the account has not been added to persistence
        Account retrievedUser = accountRepository.findByEmail(JOHNNY_EMAIL);
        Assertions.assertNotNull(retrievedUser);
    }

    @ParameterizedTest
    @CsvSource({
            "123A-B Main St., Christchurch, 8011, Christchurch, New Zealand",
            "45 Queen's Road., Mt Eden, 1024, Auckland, New Zealand",
            "A, Suburb, 1234, City, Country",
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
    @Transactional
    void attemptToRegisterNewAccount_AllLocationFieldsProvided_FormCanBeSubmittedAndAccountExists(String streetAddress, String suburb, String postcode, String city, String country) throws Exception {
        // Perform the registration request
        mockMvc.perform(post("/register")
                        .param("firstName", VALID_FIRST_NAME)
                        .param("lastName", LAST_NAME)
                        .param("username", JOHNNY_EMAIL)
                        .param("password", VALID_PASSWORD)
                        .param("confirmPassword", VALID_PASSWORD)
                        .param("streetAddress", streetAddress)
                        .param("suburb", suburb)
                        .param("city", city)
                        .param("country", country)
                        .param("postcode", postcode)
                        .param("accountUsername", USERNAME))
                .andExpect(status().is3xxRedirection());

        //Check the account has not been added to persistence
        Account retrievedUser = accountRepository.findByEmail(JOHNNY_EMAIL);
        Assertions.assertNotNull(retrievedUser);
    }

    @Test
    @WithMockUser(username = JACK_EMAIL, password = VALID_PASSWORD, roles = "CONFIRMED")
    void attemptToEditAccount_NoAddressProvided_FormCanBeSubmittedAndAccountEdited() throws Exception {
        Account retrievedUser = new Account(JACK_EMAIL, VALID_FIRST_NAME, LAST_NAME, VALID_PASSWORD, USERNAME);
        retrievedUser.grantAuthority("ROLE_CONFIRMED");
        accountService.addAccount(retrievedUser);

        String newEmail = "jim@email.com";

        Account editedAccount = accountService.getAccountByEmail(newEmail);
        assertNull(editedAccount);

        mockMvc.perform(post("/editProfile")
                        .param("firstName", VALID_FIRST_NAME)
                        .param("lastName", LAST_NAME)
                        .param("username", newEmail)
                        .param("currentProfilePicturePath", retrievedUser.getProfilePicture())
                        .param("streetAddress", "")
                        .param("suburb", "")
                        .param("city", "")
                        .param("country", "")
                        .param("postcode", "")
                        .param("accountUsername", USERNAME))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));

        // Check the account has been updated
        editedAccount = accountService.getAccountByEmail(newEmail);
        assertNotNull(editedAccount);
        assertEquals(newEmail, editedAccount.getEmail());
    }

    @Test
    @WithMockUser(username = JACK_EMAIL, password = VALID_PASSWORD, roles = "CONFIRMED")
    void attemptToEditAccount_AllLocationFieldsProvidedExceptStreetAddress_ValidationErrorsAndAccountNotEdited() throws Exception {
        Account retrievedUser = new Account(JACK_EMAIL, VALID_FIRST_NAME, LAST_NAME, VALID_PASSWORD, USERNAME);
        retrievedUser.grantAuthority("ROLE_CONFIRMED");
        accountService.addAccount(retrievedUser);

        mockMvc.perform(post("/editProfile")
                        .param("firstName", VALID_FIRST_NAME)
                        .param("lastName", LAST_NAME)
                        .param("username", JACK_EMAIL)
                        .param("accountUsername", USERNAME)
                        .param("currentProfilePicturePath", retrievedUser.getProfilePicture())
                        .param("streetAddress", "")
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE)
                        .param("accountUsername", USERNAME))
                .andExpect(status().is2xxSuccessful());

        Account editedAccount = accountService.getAccountByEmail(JACK_EMAIL);
        assertNull(editedAccount.getAddress());
    }

    @Test
    @WithMockUser(username = JACK_EMAIL, password = VALID_PASSWORD, roles = "CONFIRMED")
    void attemptToEditAccount_AllLocationFieldsProvidedExceptCountry_ValidationErrorsAndAccountNotEdited() throws Exception {
        Account retrievedUser = new Account(JACK_EMAIL, VALID_FIRST_NAME, LAST_NAME, VALID_PASSWORD, USERNAME);
        accountService.addAccount(retrievedUser);

        mockMvc.perform(post("/editProfile")
                        .param("firstName", VALID_FIRST_NAME)
                        .param("lastName", LAST_NAME)
                        .param("username", JACK_EMAIL)
                        .param("currentProfilePicturePath", retrievedUser.getProfilePicture())
                        .param("streetAddress", STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", "")
                        .param("postcode", POSTCODE)
                        .param("accountUsername", USERNAME))
                .andExpect(status().is2xxSuccessful());

        Account editedAccount = accountService.getAccountByEmail(JACK_EMAIL);
        assertNull(editedAccount.getAddress());
    }

    @Test
    @WithMockUser(username = JACK_EMAIL, password = VALID_PASSWORD, roles = "CONFIRMED")
    void attemptToEditAccount_AllLocationFieldsProvidedExceptPostcode_ValidationErrorsAndAccountNotEdited() throws Exception {
        Account retrievedUser = new Account(JACK_EMAIL, VALID_FIRST_NAME, LAST_NAME, VALID_PASSWORD, USERNAME);
        accountService.addAccount(retrievedUser);

        mockMvc.perform(post("/editProfile")
                        .param("firstName", VALID_FIRST_NAME)
                        .param("lastName", LAST_NAME)
                        .param("username", JACK_EMAIL)
                        .param("currentProfilePicturePath", retrievedUser.getProfilePicture())
                        .param("streetAddress", STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", "")
                        .param("accountUsername", USERNAME))
                .andExpect(status().is2xxSuccessful());

        Account editedAccount = accountService.getAccountByEmail(JACK_EMAIL);
        assertNull(editedAccount.getAddress());
    }

    @Test
    @WithMockUser(username = JACK_EMAIL, password = VALID_PASSWORD, roles = "CONFIRMED")
    void attemptToEditAccount_AllLocationFieldsProvidedExceptCity_ValidationErrorsAndAccountNotEdited() throws Exception {
        Account retrievedUser = new Account(JACK_EMAIL, VALID_FIRST_NAME, LAST_NAME, VALID_PASSWORD, USERNAME);
        accountService.addAccount(retrievedUser);

        mockMvc.perform(post("/editProfile")
                        .param("firstName", VALID_FIRST_NAME)
                        .param("lastName", LAST_NAME)
                        .param("username", JACK_EMAIL)
                        .param("currentProfilePicturePath", retrievedUser.getProfilePicture())
                        .param("streetAddress", STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", "")
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE)
                        .param("accountUsername", USERNAME))
                .andExpect(status().is2xxSuccessful());

        Account editedAccount = accountService.getAccountByEmail(JACK_EMAIL);
        assertNull(editedAccount.getAddress());
    }

    @Test
    @WithMockUser(username = JACK_EMAIL, password = VALID_PASSWORD, roles = "CONFIRMED")
    void attemptToEditAccount_AllLocationFieldsProvidedExceptSuburb_FormCanBeSubmittedAndAccountEdited() throws Exception {
        Account retrievedUser = new Account(JACK_EMAIL, VALID_FIRST_NAME, LAST_NAME, VALID_PASSWORD, USERNAME);
        retrievedUser.grantAuthority("ROLE_CONFIRMED");
        accountService.addAccount(retrievedUser);

        mockMvc.perform(post("/editProfile")
                        .param("firstName", VALID_FIRST_NAME)
                        .param("lastName", LAST_NAME)
                        .param("username", JACK_EMAIL)
                        .param("currentProfilePicturePath", retrievedUser.getProfilePicture())
                        .param("streetAddress", STREET_ADDRESS)
                        .param("suburb", "")
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE)
                        .param("accountUsername", USERNAME))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));

        Account editedAccount = accountService.getAccountByEmail(JACK_EMAIL);
        assertNotNull(editedAccount.getAddress());
        assertEquals(STREET_ADDRESS, editedAccount.getAddress().getStreetAddress());
    }

    @ParameterizedTest
    @CsvSource({
            "123A-B Main St., Christchurch, 8011, Christchurch, New Zealand",
            "45 Queen's Road., Mt Eden, 1024, Auckland, New Zealand",
            "A, Suburb, 1234, City, Country",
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
    @WithMockUser(username = JACK_EMAIL, password = VALID_PASSWORD, roles = "CONFIRMED")
    void attemptToEditAccount_AllLocationFieldsProvided_FormCanBeSubmittedAndAccountEdited(String streetAddress, String suburb, String postcode, String city, String country) throws Exception {
        Account retrievedUser = new Account(JACK_EMAIL, VALID_FIRST_NAME, LAST_NAME, VALID_PASSWORD, USERNAME);
        retrievedUser.grantAuthority("ROLE_CONFIRMED");
        accountService.addAccount(retrievedUser);

        mockMvc.perform(post("/editProfile")
                        .param("firstName", VALID_FIRST_NAME)
                        .param("lastName", LAST_NAME)
                        .param("username", JACK_EMAIL)
                        .param("currentProfilePicturePath", retrievedUser.getProfilePicture())
                        .param("streetAddress", streetAddress)
                        .param("suburb", suburb)
                        .param("city", city)
                        .param("country", country)
                        .param("postcode", postcode)
                        .param("accountUsername", USERNAME))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));

        Account editedAccount = accountService.getAccountByEmail(JACK_EMAIL);
        assertNotNull(editedAccount.getAddress());
        assertEquals(streetAddress, editedAccount.getAddress().getStreetAddress());
        assertEquals(suburb, editedAccount.getAddress().getSuburb());
        assertEquals(city, editedAccount.getAddress().getCity());
        assertEquals(country, editedAccount.getAddress().getCountry());
        assertEquals(postcode, editedAccount.getAddress().getPostcode());
    }

    @Test
    @WithMockUser(username = JACK_EMAIL, password = VALID_PASSWORD, roles = "CONFIRMED")
    void attemptToCreateRenovationRecord_NoLocationFieldsProvided_FormCanBeSubmittedAndRecordExists() throws Exception {
        Account retrievedUser = new Account(JACK_EMAIL, VALID_FIRST_NAME, LAST_NAME, VALID_PASSWORD, USERNAME);
        accountRepository.save(retrievedUser);

        Room room1 = new Room();
        room1.setName("Living Room");
        Room room2 = new Room();
        room2.setName("Bedroom");

        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.post("/createRenovationRecord")
                        .param("name", RENOVATION_NAME)
                        .param("renovationDescription", RENOVATION_DESCRIPTION)
                        .param("rooms", room1.getName(), room2.getName())
                        .param("streetAddress", "")
                        .param("suburb", "")
                        .param("city", "")
                        .param("country", "")
                        .param("postcode", "")
                        .param("accountUsername", USERNAME))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        List<RenovationRecord> renovationRecords = renovationRecordService.getAllRenovationRecords(); // Gets the most recent record
        RenovationRecord capturedFormResult = renovationRecords.get(renovationRecords.size() - 1);
        Assertions.assertEquals(RENOVATION_NAME, capturedFormResult.getName());
        Assertions.assertEquals(RENOVATION_DESCRIPTION, capturedFormResult.getRenovationDescription());
        Assertions.assertEquals(2, capturedFormResult.getRooms().size());
        Assertions.assertEquals("Living Room", capturedFormResult.getRooms().get(0).getName());
        Assertions.assertEquals("Bedroom", capturedFormResult.getRooms().get(1).getName());

        Assertions.assertEquals("/" + capturedFormResult.getId() + "/renovationDetails", result.getResponse().getRedirectedUrl());

        Assertions.assertNull(capturedFormResult.getAddress());
    }

    @Test
    @WithMockUser(username = JACK_EMAIL, password = VALID_PASSWORD, roles = "CONFIRMED")
    void attemptToCreateRenovationRecord_AllLocationFieldsProvidedExceptStreetAddress_ValidationErrorsAndRecordNotCreated() throws Exception {
        Account retrievedUser = new Account(JACK_EMAIL, VALID_FIRST_NAME, LAST_NAME, VALID_PASSWORD, USERNAME);
        accountRepository.save(retrievedUser);

        Room room1 = new Room();
        room1.setName("Living Room");
        Room room2 = new Room();
        room2.setName("Bedroom");

        mockMvc.perform(MockMvcRequestBuilders.post("/createRenovationRecord")
                        .param("name", RENOVATION_NAME)
                        .param("renovationDescription", RENOVATION_DESCRIPTION)
                        .param("rooms", room1.getName(), room2.getName())
                        .param("streetAddress", "")
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE)
                        .param("accountUsername", USERNAME))
                .andExpect(status().is2xxSuccessful());
    }

    @Test
    @WithMockUser(username = JACK_EMAIL, password = VALID_PASSWORD, roles = "CONFIRMED")
    void attemptToCreateRenovationRecord_AllLocationFieldsProvidedExceptCountry_ValidationErrorsAndRecordNotCreated() throws Exception {
        Account retrievedUser = new Account(JACK_EMAIL, VALID_FIRST_NAME, LAST_NAME, VALID_PASSWORD, USERNAME);
        accountRepository.save(retrievedUser);

        Room room1 = new Room();
        room1.setName("Living Room");
        Room room2 = new Room();
        room2.setName("Bedroom");

        mockMvc.perform(MockMvcRequestBuilders.post("/createRenovationRecord")
                        .param("name", RENOVATION_NAME)
                        .param("renovationDescription", RENOVATION_DESCRIPTION)
                        .param("rooms", room1.getName(), room2.getName())
                        .param("streetAddress", STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", "")
                        .param("postcode", POSTCODE)
                        .param("accountUsername", USERNAME))
                .andExpect(status().is2xxSuccessful());
    }

    @Test
    @WithMockUser(username = JACK_EMAIL, password = VALID_PASSWORD, roles = "CONFIRMED")
    void attemptToCreateRenovationRecord_AllLocationFieldsProvidedExceptPostcode_ValidationErrorsAndRecordNotCreated() throws Exception {
        Account retrievedUser = new Account(JACK_EMAIL, VALID_FIRST_NAME, LAST_NAME, VALID_PASSWORD, USERNAME);
        accountRepository.save(retrievedUser);

        Room room1 = new Room();
        room1.setName("Living Room");
        Room room2 = new Room();
        room2.setName("Bedroom");

        mockMvc.perform(MockMvcRequestBuilders.post("/createRenovationRecord")
                        .param("name", RENOVATION_NAME)
                        .param("renovationDescription", RENOVATION_DESCRIPTION)
                        .param("rooms", room1.getName(), room2.getName())
                        .param("streetAddress", STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", "")
                        .param("accountUsername", USERNAME))
                .andExpect(status().is2xxSuccessful());
    }

    @Test
    @WithMockUser(username = JACK_EMAIL, password = VALID_PASSWORD, roles = "CONFIRMED")
    void attemptToCreateRenovationRecord_AllLocationFieldsProvidedExceptCity_ValidationErrorsAndRecordNotCreated() throws Exception {
        Account retrievedUser = new Account(JACK_EMAIL, VALID_FIRST_NAME, LAST_NAME, VALID_PASSWORD, USERNAME);
        accountRepository.save(retrievedUser);

        Room room1 = new Room();
        room1.setName("Living Room");
        Room room2 = new Room();
        room2.setName("Bedroom");

        mockMvc.perform(MockMvcRequestBuilders.post("/createRenovationRecord")
                        .param("name", RENOVATION_NAME)
                        .param("renovationDescription", RENOVATION_DESCRIPTION)
                        .param("rooms", room1.getName(), room2.getName())
                        .param("streetAddress", STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", "")
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE)
                        .param("accountUsername", USERNAME))
                .andExpect(status().is2xxSuccessful());
    }

    @Test
    @WithMockUser(username = JACK_EMAIL, password = VALID_PASSWORD, roles = "CONFIRMED")
    void attemptToCreateRenovationRecord_AllLocationFieldsProvidedExceptSuburb_FormCanBeSubmittedAndRecordExists() throws Exception {
        Account retrievedUser = new Account(JACK_EMAIL, VALID_FIRST_NAME, LAST_NAME, VALID_PASSWORD, USERNAME);
        accountRepository.save(retrievedUser);

        Room room1 = new Room();
        room1.setName("Living Room");
        Room room2 = new Room();
        room2.setName("Bedroom");

        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.post("/createRenovationRecord")
                        .param("name", RENOVATION_NAME)
                        .param("renovationDescription", RENOVATION_DESCRIPTION)
                        .param("rooms", room1.getName(), room2.getName())
                        .param("streetAddress", STREET_ADDRESS)
                        .param("suburb", "")
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE)
                        .param("accountUsername", USERNAME))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        List<RenovationRecord> renovationRecords = renovationRecordService.getAllRenovationRecords(); // Gets the most recent record
        RenovationRecord capturedFormResult = renovationRecords.get(renovationRecords.size() - 1);
        Assertions.assertEquals(RENOVATION_NAME, capturedFormResult.getName());
        Assertions.assertEquals(RENOVATION_DESCRIPTION, capturedFormResult.getRenovationDescription());
        Assertions.assertEquals(2, capturedFormResult.getRooms().size());
        Assertions.assertEquals("Living Room", capturedFormResult.getRooms().get(0).getName());
        Assertions.assertEquals("Bedroom", capturedFormResult.getRooms().get(1).getName());

        Assertions.assertEquals("/" + capturedFormResult.getId() + "/renovationDetails", result.getResponse().getRedirectedUrl());

        Assertions.assertNotNull(capturedFormResult.getAddress());
    }

    @ParameterizedTest
    @CsvSource({
            "123A-B Main St., Christchurch, 8011, Christchurch, New Zealand",
            "45 Queen's Road., Mt Eden, 1024, Auckland, New Zealand",
            "A, Suburb, 1234, City, Country",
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
    @WithMockUser(username = JACK_EMAIL, password = VALID_PASSWORD, roles = "CONFIRMED")
    void attemptToCreateRenovationRecord_AllLocationFieldsProvided_FormCanBeSubmittedAndRecordExists(String streetAddress, String suburb, String postcode, String city, String country) throws Exception {
        Account retrievedUser = new Account(JACK_EMAIL, VALID_FIRST_NAME, LAST_NAME, VALID_PASSWORD, USERNAME);
        accountRepository.save(retrievedUser);

        Room room1 = new Room();
        room1.setName("Living Room");
        Room room2 = new Room();
        room2.setName("Bedroom");

        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.post("/createRenovationRecord")
                        .param("name", RENOVATION_NAME)
                        .param("renovationDescription", RENOVATION_DESCRIPTION)
                        .param("rooms", room1.getName(), room2.getName())
                        .param("streetAddress", streetAddress)
                        .param("suburb", suburb)
                        .param("city", city)
                        .param("country", country)
                        .param("postcode", postcode)
                        .param("accountUsername", USERNAME))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        List<RenovationRecord> renovationRecords = renovationRecordService.getAllRenovationRecords(); // Gets the most recent record
        RenovationRecord capturedFormResult = renovationRecords.get(renovationRecords.size() - 1);
        Assertions.assertEquals(RENOVATION_NAME, capturedFormResult.getName());
        Assertions.assertEquals(RENOVATION_DESCRIPTION, capturedFormResult.getRenovationDescription());
        Assertions.assertEquals(2, capturedFormResult.getRooms().size());
        Assertions.assertEquals("Living Room", capturedFormResult.getRooms().get(0).getName());
        Assertions.assertEquals("Bedroom", capturedFormResult.getRooms().get(1).getName());

        Assertions.assertEquals("/" + capturedFormResult.getId() + "/renovationDetails", result.getResponse().getRedirectedUrl());

        Assertions.assertNotNull(capturedFormResult.getAddress());
    }

    @Test
    @WithMockUser(username = JACK_EMAIL, password = VALID_PASSWORD, roles = "CONFIRMED")
    void attemptToEditRenovationRecord_NoLocationFieldsProvided_FormCanBeSubmittedAndRecordEdited() throws Exception {
        Account retrievedUser = new Account(JACK_EMAIL, VALID_FIRST_NAME, LAST_NAME, VALID_PASSWORD, USERNAME);
        accountRepository.save(retrievedUser);

        RenovationRecord renovationRecord = new RenovationRecord(RENOVATION_NAME, RENOVATION_DESCRIPTION, List.of(), retrievedUser, List.of());
        renovationRecordRepository.save(renovationRecord);

        Room room1 = new Room();
        room1.setName("Living Room");
        room1.setRenovationRecord(renovationRecord);
        Room room2 = new Room();
        room2.setName("Bedroom");
        room2.setRenovationRecord(renovationRecord);
        List<Room> roomList = List.of(room1, room2);
        roomService.saveRoomList(roomList);

        List<Room> rooms = (List<Room>) roomRepository.findAll();
        List<String> roomParams = rooms.stream()
                .map(room -> room.getName() + ":" + room.getId())
                .toList();

        Long existingRenovationRecordId = renovationRecord.getId();

        mockMvc.perform(post("/editRenovationRecord/{id}/update", existingRenovationRecordId)
                        .param("id", renovationRecord.getId().toString())
                        .param("name", RENOVATION_NAME)
                        .param("renovationDescription", RENOVATION_DESCRIPTION)
                        .param("rooms", roomParams.get(0), roomParams.get(1))
                        .param("originalName", "John")
                        .param("streetAddress","")
                        .param("suburb", "")
                        .param("city", "")
                        .param("country", "")
                        .param("postcode", "")
                        .param("accountUsername", USERNAME))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/" + existingRenovationRecordId + "/renovationDetails?isSearching=false"));
        RenovationRecord updatedRenovationRecord = renovationRecordService.getRenovationRecordById(existingRenovationRecordId);
        Assertions.assertEquals(RENOVATION_NAME, updatedRenovationRecord.getName());
        Assertions.assertEquals(RENOVATION_DESCRIPTION, updatedRenovationRecord.getRenovationDescription());
        Assertions.assertEquals(2, updatedRenovationRecord.getRooms().size());

        List<String> roomNames = updatedRenovationRecord.getRooms().stream()
                .map(Room::getName)
                .toList();
        Assertions.assertTrue(roomNames.contains("Living Room"));
        Assertions.assertTrue(roomNames.contains("Bedroom"));

        Assertions.assertNull(updatedRenovationRecord.getAddress());
    }

    @Test
    @WithMockUser(username = JACK_EMAIL, password = VALID_PASSWORD, roles = "CONFIRMED")
    void attemptToEditRenovationRecord_AllLocationFieldsProvidedExceptStreetAddress_ValidationErrorsAndRecordNotEdited() throws Exception {
        Account retrievedUser = new Account(JACK_EMAIL, VALID_FIRST_NAME, LAST_NAME, VALID_PASSWORD, USERNAME);
        accountRepository.save(retrievedUser);

        RenovationRecord renovationRecord = new RenovationRecord(RENOVATION_NAME, RENOVATION_DESCRIPTION, List.of(), retrievedUser, List.of());
        renovationRecordRepository.save(renovationRecord);

        Room room1 = new Room();
        room1.setName("Living Room");
        room1.setRenovationRecord(renovationRecord);
        Room room2 = new Room();
        room2.setName("Bedroom");
        room2.setRenovationRecord(renovationRecord);
        List<Room> roomList = List.of(room1, room2);
        roomService.saveRoomList(roomList);

        List<Room> rooms = (List<Room>) roomRepository.findAll();
        List<String> roomParams = rooms.stream()
                .map(room -> room.getName() + ":" + room.getId())
                .toList();

        Long existingRenovationRecordId = renovationRecord.getId();

        mockMvc.perform(post("/editRenovationRecord/{id}/update", existingRenovationRecordId)
                        .param("id", renovationRecord.getId().toString())
                        .param("name", RENOVATION_NAME)
                        .param("renovationDescription", RENOVATION_DESCRIPTION)
                        .param("rooms", roomParams.get(0), roomParams.get(1))
                        .param("originalName", "John")
                        .param("streetAddress","")
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE)
                        .param("accountUsername", USERNAME))
                .andExpect(status().is2xxSuccessful());
    }

    @Test
    @WithMockUser(username = JACK_EMAIL, password = VALID_PASSWORD, roles = "CONFIRMED")
    void attemptToEditRenovationRecord_AllLocationFieldsProvidedExceptCountry_ValidationErrorsAndRecordNotEdited() throws Exception {
        Account retrievedUser = new Account(JACK_EMAIL, VALID_FIRST_NAME, LAST_NAME, VALID_PASSWORD, USERNAME);
        accountRepository.save(retrievedUser);

        RenovationRecord renovationRecord = new RenovationRecord(RENOVATION_NAME, RENOVATION_DESCRIPTION, List.of(), retrievedUser, List.of());
        renovationRecordRepository.save(renovationRecord);

        Room room1 = new Room();
        room1.setName("Living Room");
        room1.setRenovationRecord(renovationRecord);
        Room room2 = new Room();
        room2.setName("Bedroom");
        room2.setRenovationRecord(renovationRecord);
        List<Room> roomList = List.of(room1, room2);
        roomService.saveRoomList(roomList);

        List<Room> rooms = (List<Room>) roomRepository.findAll();
        List<String> roomParams = rooms.stream()
                .map(room -> room.getName() + ":" + room.getId())
                .toList();

        Long existingRenovationRecordId = renovationRecord.getId();

        mockMvc.perform(post("/editRenovationRecord/{id}/update", existingRenovationRecordId)
                        .param("id", renovationRecord.getId().toString())
                        .param("name", RENOVATION_NAME)
                        .param("renovationDescription", RENOVATION_DESCRIPTION)
                        .param("rooms", roomParams.get(0), roomParams.get(1))
                        .param("originalName", "John")
                        .param("streetAddress",STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", "")
                        .param("postcode", POSTCODE)
                        .param("accountUsername", USERNAME))
                .andExpect(status().is2xxSuccessful());
    }

    @Test
    @WithMockUser(username = JACK_EMAIL, password = VALID_PASSWORD, roles = "CONFIRMED")
    void attemptToEditRenovationRecord_AllLocationFieldsProvidedExceptPostcode_ValidationErrorsAndRecordNotEdited() throws Exception {
        Account retrievedUser = new Account(JACK_EMAIL, VALID_FIRST_NAME, LAST_NAME, VALID_PASSWORD, USERNAME);
        accountRepository.save(retrievedUser);

        RenovationRecord renovationRecord = new RenovationRecord(RENOVATION_NAME, RENOVATION_DESCRIPTION, List.of(), retrievedUser, List.of());
        renovationRecordRepository.save(renovationRecord);

        Room room1 = new Room();
        room1.setName("Living Room");
        room1.setRenovationRecord(renovationRecord);
        Room room2 = new Room();
        room2.setName("Bedroom");
        room2.setRenovationRecord(renovationRecord);
        List<Room> roomList = List.of(room1, room2);
        roomService.saveRoomList(roomList);

        List<Room> rooms = (List<Room>) roomRepository.findAll();
        List<String> roomParams = rooms.stream()
                .map(room -> room.getName() + ":" + room.getId())
                .toList();

        Long existingRenovationRecordId = renovationRecord.getId();

        mockMvc.perform(post("/editRenovationRecord/{id}/update", existingRenovationRecordId)
                        .param("id", renovationRecord.getId().toString())
                        .param("name", RENOVATION_NAME)
                        .param("renovationDescription", RENOVATION_DESCRIPTION)
                        .param("rooms", roomParams.get(0), roomParams.get(1))
                        .param("originalName", "John")
                        .param("streetAddress",STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", "")
                        .param("accountUsername", USERNAME))
                .andExpect(status().is2xxSuccessful());
    }

    @Test
    @WithMockUser(username = JACK_EMAIL, password = VALID_PASSWORD, roles = "CONFIRMED")
    void attemptToEditRenovationRecord_AllLocationFieldsProvidedExceptCity_ValidationErrorsAndRecordNotEdited() throws Exception {
        Account retrievedUser = new Account(JACK_EMAIL, VALID_FIRST_NAME, LAST_NAME, VALID_PASSWORD, USERNAME);
        accountRepository.save(retrievedUser);

        RenovationRecord renovationRecord = new RenovationRecord(RENOVATION_NAME, RENOVATION_DESCRIPTION, List.of(), retrievedUser, List.of());
        renovationRecordRepository.save(renovationRecord);

        Room room1 = new Room();
        room1.setName("Living Room");
        room1.setRenovationRecord(renovationRecord);
        Room room2 = new Room();
        room2.setName("Bedroom");
        room2.setRenovationRecord(renovationRecord);
        List<Room> roomList = List.of(room1, room2);
        roomService.saveRoomList(roomList);

        List<Room> rooms = (List<Room>) roomRepository.findAll();
        List<String> roomParams = rooms.stream()
                .map(room -> room.getName() + ":" + room.getId())
                .toList();

        Long existingRenovationRecordId = renovationRecord.getId();

        mockMvc.perform(post("/editRenovationRecord/{id}/update", existingRenovationRecordId)
                        .param("id", renovationRecord.getId().toString())
                        .param("name", RENOVATION_NAME)
                        .param("renovationDescription", RENOVATION_DESCRIPTION)
                        .param("rooms", roomParams.get(0), roomParams.get(1))
                        .param("originalName", "John")
                        .param("streetAddress",STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", "")
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE)
                        .param("accountUsername", USERNAME))
                .andExpect(status().is2xxSuccessful());
    }

    @Test
    @WithMockUser(username = JACK_EMAIL, password = VALID_PASSWORD, roles = "CONFIRMED")
    void attemptToEditRenovationRecord_AllLocationFieldsProvidedExceptSuburb_FormCanBeSubmittedAndRecordEdited() throws Exception {
        Account retrievedUser = new Account(JACK_EMAIL, VALID_FIRST_NAME, LAST_NAME, VALID_PASSWORD, USERNAME);
        accountRepository.save(retrievedUser);

        RenovationRecord renovationRecord = new RenovationRecord(RENOVATION_NAME, RENOVATION_DESCRIPTION, List.of(), retrievedUser, List.of());
        renovationRecordRepository.save(renovationRecord);

        Room room1 = new Room();
        room1.setName("Living Room");
        room1.setRenovationRecord(renovationRecord);
        Room room2 = new Room();
        room2.setName("Bedroom");
        room2.setRenovationRecord(renovationRecord);
        List<Room> roomList = List.of(room1, room2);
        roomService.saveRoomList(roomList);

        List<Room> rooms = (List<Room>) roomRepository.findAll();
        List<String> roomParams = rooms.stream()
                .map(room -> room.getName() + ":" + room.getId())
                .toList();

        Long existingRenovationRecordId = renovationRecord.getId();

        mockMvc.perform(post("/editRenovationRecord/{id}/update", existingRenovationRecordId)
                        .param("id", renovationRecord.getId().toString())
                        .param("name", RENOVATION_NAME)
                        .param("renovationDescription", RENOVATION_DESCRIPTION)
                        .param("rooms", roomParams.get(0), roomParams.get(1))
                        .param("originalName", "John")
                        .param("streetAddress",STREET_ADDRESS)
                        .param("suburb", "")
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE)
                        .param("accountUsername", USERNAME))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/" + existingRenovationRecordId + "/renovationDetails?isSearching=false"));

        RenovationRecord updatedRenovationRecord = renovationRecordService.getRenovationRecordById(existingRenovationRecordId);
        assertNotNull(updatedRenovationRecord.getAddress());
        assertEquals(STREET_ADDRESS, updatedRenovationRecord.getAddress().getStreetAddress());
        assertEquals("", updatedRenovationRecord.getAddress().getSuburb());
        assertEquals(CITY, updatedRenovationRecord.getAddress().getCity());
        assertEquals(COUNTRY, updatedRenovationRecord.getAddress().getCountry());
        assertEquals(POSTCODE, updatedRenovationRecord.getAddress().getPostcode());
    }

    @ParameterizedTest
    @CsvSource({
            "123A-B Main St., Christchurch, 8011, Christchurch, New Zealand",
            "45 Queen's Road., Mt Eden, 1024, Auckland, New Zealand",
            "A, Suburb, 1234, City, Country",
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
    @WithMockUser(username = JACK_EMAIL, password = VALID_PASSWORD, roles = "CONFIRMED")
    void attemptToEditRenovationRecord_AllLocationFieldsProvided_FormCanBeSubmittedAndRecordEdited(String streetAddress, String suburb, String postcode, String city, String country) throws Exception {
        Account retrievedUser = new Account(JACK_EMAIL, VALID_FIRST_NAME, LAST_NAME, VALID_PASSWORD, USERNAME);
        accountRepository.save(retrievedUser);

        RenovationRecord renovationRecord = new RenovationRecord(RENOVATION_NAME, RENOVATION_DESCRIPTION, List.of(), retrievedUser, List.of());
        renovationRecordRepository.save(renovationRecord);

        Room room1 = new Room();
        room1.setName("Living Room");
        room1.setRenovationRecord(renovationRecord);
        Room room2 = new Room();
        room2.setName("Bedroom");
        room2.setRenovationRecord(renovationRecord);
        List<Room> roomList = List.of(room1, room2);
        roomService.saveRoomList(roomList);

        List<Room> rooms = (List<Room>) roomRepository.findAll();
        List<String> roomParams = rooms.stream()
                .map(room -> room.getName() + ":" + room.getId())
                .toList();

        Long existingRenovationRecordId = renovationRecord.getId();

        mockMvc.perform(post("/editRenovationRecord/{id}/update", existingRenovationRecordId)
                        .param("id", renovationRecord.getId().toString())
                        .param("name", RENOVATION_NAME)
                        .param("renovationDescription", RENOVATION_DESCRIPTION)
                        .param("rooms", roomParams.get(0), roomParams.get(1))
                        .param("originalName", "John")
                        .param("streetAddress",streetAddress)
                        .param("suburb", suburb)
                        .param("city", city)
                        .param("country", country)
                        .param("postcode", postcode)
                        .param("accountUsername", USERNAME))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/" + existingRenovationRecordId + "/renovationDetails?isSearching=false"));

        RenovationRecord updatedRenovationRecord = renovationRecordService.getRenovationRecordById(existingRenovationRecordId);
        assertNotNull(updatedRenovationRecord.getAddress());
        assertEquals(updatedRenovationRecord.getAddress().getStreetAddress(), streetAddress);
        assertEquals(updatedRenovationRecord.getAddress().getSuburb(), suburb);
        assertEquals(updatedRenovationRecord.getAddress().getCity(), city);
        assertEquals(updatedRenovationRecord.getAddress().getCountry(), country);
        assertEquals(updatedRenovationRecord.getAddress().getPostcode(), postcode);
    }

    void attemptToEditRenovationRecord_AllLocationFieldsProvidedWithStreetJustNumbers_Rejected(String streetAddress, String suburb, String postcode, String city, String country) throws Exception {
        Account retrievedUser = new Account(JACK_EMAIL, VALID_FIRST_NAME, LAST_NAME, VALID_PASSWORD, USERNAME);
        accountRepository.save(retrievedUser);

        RenovationRecord renovationRecord = new RenovationRecord(RENOVATION_NAME, RENOVATION_DESCRIPTION, List.of(), retrievedUser, List.of());
        renovationRecordRepository.save(renovationRecord);

        Room room1 = new Room();
        room1.setName("Living Room");
        room1.setRenovationRecord(renovationRecord);
        Room room2 = new Room();
        room2.setName("Bedroom");
        room2.setRenovationRecord(renovationRecord);
        List<Room> roomList = List.of(room1, room2);
        roomService.saveRoomList(roomList);

        List<Room> rooms = (List<Room>) roomRepository.findAll();
        List<String> roomParams = rooms.stream()
                .map(room -> room.getName() + ":" + room.getId())
                .toList();

        Long existingRenovationRecordId = renovationRecord.getId();
        String previousStreet = renovationRecord.getAddress().getStreetAddress();

        mockMvc.perform(post("/editRenovationRecord/{id}/update", existingRenovationRecordId)
                        .param("id", renovationRecord.getId().toString())
                        .param("name", RENOVATION_NAME)
                        .param("renovationDescription", RENOVATION_DESCRIPTION)
                        .param("rooms", roomParams.get(0), roomParams.get(1))
                        .param("originalName", "John")
                        .param("streetAddress", INVALID_STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", "")
                        .param("postcode", POSTCODE)
                        .param("accountUsername", USERNAME))
                .andExpect(status().is2xxSuccessful());

        assertEquals(previousStreet, renovationRecord.getAddress().getStreetAddress());
        assertNotEquals(renovationRecord.getAddress().getSuburb(), INVALID_STREET_ADDRESS);
    }
}
