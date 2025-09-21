package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.AccountController;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.Address;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import nz.ac.canterbury.seng302.homehelper.repository.AddressRepository;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.validation.ValidationLimits;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class EditProfileTest {

    @Autowired
    private AccountController accountController;

    @Autowired
    private AddressRepository addressRepository;

    private MockMvc mockMvc;

    @Autowired
    private AccountService accountService;

    @Autowired
    private AccountRepository accountRepository; // Mock the repository

    //Manual setup of MockMvc
    @PostConstruct
    public void setupMockMvc() {
        mockMvc = MockMvcBuilders.standaloneSetup(accountController).build();
    }

    @BeforeEach
    public void SetUp() {
        accountRepository.deleteAll();
        addressRepository.deleteAll();
    }

    @AfterEach
    public void tearDown() {
        accountRepository.deleteAll();
        addressRepository.deleteAll();
    }

    private static final String STREET_ADDRESS = "12 Ilam road";
    private static final String STREET_ADDRESS2 = "10 Clyde ave";

    private static final String SUBURB = "Redwood";
    private static final String SUBURB2 = "Brighton";

    private static final String CITY = "Christchurch";
    private static final String CITY2 = "Auckland";

    private static final String COUNTRY = "AMERICA";
    private static final String COUNTRY2 = "New Zealand";

    private static final String POSTCODE = "1234";

    private static final String JACK_EMAIL = "jackdoe@gmail.com";
    private static final String JOHN_EMAIL = "johndoe@gmail.com";
    private static final String JANE_EMAIL = "jane@gmail.com";
    private static final String JIM_EMAIL = "jim@gmail.com";
    private static final String TEST_PASSWORD = "P@ssword1";
    private static final String JOHN_FNAME = "john";
    private static final String DOE_LNAME = "Doe";
    private static final String USERNAME = "spikyhair";
    private static final String DIFFERENT_USERNAME = "theboss";
    private static final String INVALID_EMOJI_NAME = "Invalid😂Emoji";




    @Test
    @WithMockUser(username = JACK_EMAIL, password = TEST_PASSWORD, roles = "CONFIRMED")
    void submitForm_ValidInputs_EditsProfile() throws Exception {
        Account retrievedUser = new Account(JACK_EMAIL, JOHN_FNAME, DOE_LNAME, TEST_PASSWORD, USERNAME);
        retrievedUser.grantAuthority("ROLE_CONFIRMED");
        accountService.addAccount(retrievedUser);
        assertNull(retrievedUser.getAddress());

        MvcResult result;
        result = mockMvc.perform(get("/profile")
                        .with(user(JIM_EMAIL).roles("CONFIRMED"))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andReturn();
        Account account = (Account) Objects.requireNonNull(result.getModelAndView()).getModel().get("account");
        assertNotNull(account);
        assertNull(account.getAddress());
        assertEquals(JACK_EMAIL,account.getEmail());

        mockMvc.perform(post("/editProfile")
                        .with(user(JACK_EMAIL).roles("CONFIRMED"))
                        .with(csrf())
                        .param("firstName", "Jane")
                        .param("lastName", "Bleep")
                        .param("username", JIM_EMAIL)
                        .param("currentProfilePicturePath", retrievedUser.getProfilePicture())
                        .param("streetAddress", STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE)
                        .param("accountUsername", USERNAME))
                .andExpect(status().is3xxRedirection()) // Check for a redirection
                .andExpect(redirectedUrl("/profile"))
                .andReturn();

        result = mockMvc.perform(get("/profile")
                        .with(user(JIM_EMAIL).roles("CONFIRMED"))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andReturn();
        // Check the account has been updated
        Account editedAccount = accountService.getAccountByEmail(JIM_EMAIL);
        account = (Account) Objects.requireNonNull(result.getModelAndView()).getModel().get("account");
        assertNotNull(account);
        assertEquals(STREET_ADDRESS, account.getAddress().getStreetAddress());
        assertEquals(SUBURB, account.getAddress().getSuburb());
        assertEquals(CITY, account.getAddress().getCity());
        assertEquals(COUNTRY, account.getAddress().getCountry());
        assertEquals(POSTCODE, account.getAddress().getPostcode());
        assertEquals("Jane", editedAccount.getFName());
        assertEquals("Bleep", editedAccount.getLName());
        assertEquals(STREET_ADDRESS, editedAccount.getAddress().getStreetAddress());

        assertNotNull(editedAccount.getAddress());
        assertEquals(STREET_ADDRESS, editedAccount.getAddress().getStreetAddress());
        // ensure password and ID  haven't changed
        assertEquals(retrievedUser.getPassword(), editedAccount.getPassword());
        assertEquals(retrievedUser.getId(), editedAccount.getId());
    }

    @Test
    @WithMockUser(username = JACK_EMAIL, password = TEST_PASSWORD, roles = "CONFIRMED")
    void submitForm_ValidInputsEmptyAddress_EditsProfile() throws Exception {
        Account retrievedUser = new Account(JACK_EMAIL, JOHN_FNAME, DOE_LNAME, TEST_PASSWORD, USERNAME);
        accountService.addAccount(retrievedUser);
        assertNull(retrievedUser.getAddress());
        mockMvc.perform(post("/editProfile")
                        .param("firstName", "Jane")
                        .param("lastName", "Bleep")
                        .param("username", JIM_EMAIL)
                        .param("currentProfilePicturePath", retrievedUser.getProfilePicture())
                        .param("streetAddress", "")
                        .param("suburb", "")
                        .param("city", "")
                        .param("country", "")
                        .param("postcode", "")
                        .param("accountUsername", USERNAME)
                )
                .andExpect(status().is3xxRedirection()) // Check for a redirection
                .andExpect(redirectedUrl("/profile"));
        // Check the account has been updated
        Account editedAccount = accountService.getAccountByEmail(JIM_EMAIL);
        assertEquals("Jane", editedAccount.getFName());
        assertEquals("Bleep", editedAccount.getLName());

        assertNull(editedAccount.getAddress());
        // ensure password and ID  haven't changed
        assertEquals(retrievedUser.getPassword(), editedAccount.getPassword());
        assertEquals(retrievedUser.getId(), editedAccount.getId());
    }

    @Test
    @WithMockUser(username = JACK_EMAIL, password = TEST_PASSWORD, roles = "CONFIRMED")
    void submitForm_ExistingPreviousAddressWithValidInputs_EditsProfileAddress() throws Exception {
        Account retrievedUser = new Account(JACK_EMAIL, JOHN_FNAME, DOE_LNAME, TEST_PASSWORD, USERNAME);
        Address address = new Address(STREET_ADDRESS, SUBURB, CITY, COUNTRY, POSTCODE);
        retrievedUser.setAddress(address);
        accountService.addAccount(retrievedUser);

        mockMvc.perform(post("/editProfile")
                        .param("firstName", JOHN_FNAME)
                        .param("lastName", DOE_LNAME)
                        .param("username", JACK_EMAIL)
                        .param("currentProfilePicturePath", retrievedUser.getProfilePicture())
                        .param("streetAddress", STREET_ADDRESS2)
                        .param("suburb", SUBURB2)
                        .param("city", CITY2)
                        .param("country", COUNTRY2)
                        .param("postcode", POSTCODE)
                        .param("accountUsername", USERNAME))
                .andExpect(status().is3xxRedirection()) // Check for a redirection
                .andExpect(redirectedUrl("/profile"));
        // Check the account has been updated
        Account editedAccount = accountService.getAccountByEmail(JACK_EMAIL);
        assertNotNull(editedAccount.getAddress());

        assertNotEquals(STREET_ADDRESS, editedAccount.getAddress().getStreetAddress());
        assertNotEquals(SUBURB, editedAccount.getAddress().getSuburb());
        assertNotEquals(CITY, editedAccount.getAddress().getCity());
        assertNotEquals(COUNTRY, editedAccount.getAddress().getCountry());

        // ensure password and ID  haven't changed
        assertEquals(retrievedUser.getPassword(), editedAccount.getPassword());
        assertEquals(retrievedUser.getId(), editedAccount.getId());
    }

    @Test
    @Transactional
    void submitForm_InvalidInputs_DoesntEditProfile() throws Exception {
        //Form is submitted with valid data
        mockMvc.perform(post("/register")
                .param("firstName", JOHN_FNAME)
                .param("lastName", DOE_LNAME)
                .param("username", JOHN_EMAIL)
                .param("password", TEST_PASSWORD)
                .param("confirmPassword", TEST_PASSWORD)
                .param("streetAddress", STREET_ADDRESS)
                .param("suburb", SUBURB)
                .param("city", CITY)
                .param("country", COUNTRY)
                .param("postcode", POSTCODE)
                .param("accountUsername", USERNAME));
        // Check the account has been added to persistence and has correct values
        Account retrievedUser = accountService.getAccountByEmail(JOHN_EMAIL);
        mockMvc.perform(post("/editProfile")
                        .param("firstName", "")
                        .param("lastName", "Bleep")
                        .param("username", JANE_EMAIL)
                        .param("currentProfilePicturePath", retrievedUser.getProfilePicture())
                        .param("streetAddress", STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE)
                        .param("accountUsername", USERNAME))
                .andExpect(status().is2xxSuccessful())
                .andExpect(view().name("editProfilePage"));

        // Check the account hasn't been updated
        Account editedAccount = accountService.getAccountByEmail(JANE_EMAIL);
        assertNull(editedAccount);

        assertEquals(JOHN_EMAIL, retrievedUser.getEmail());
        assertEquals(DOE_LNAME, retrievedUser.getLName());
        assertEquals(JOHN_FNAME, retrievedUser.getFName());
    }

    @Test
    @Transactional
    void submitForm_InvalidEmojisFirstName_DoesntEditProfile() throws Exception {
        //Form is submitted with valid data
        mockMvc.perform(post("/register")
                .param("firstName", JOHN_FNAME)
                .param("lastName", DOE_LNAME)
                .param("username", JOHN_EMAIL)
                .param("password", TEST_PASSWORD)
                .param("confirmPassword", TEST_PASSWORD)
                .param("streetAddress", STREET_ADDRESS)
                .param("suburb", SUBURB)
                .param("city", CITY)
                .param("country", COUNTRY)
                .param("postcode", POSTCODE)
                .param("accountUsername", USERNAME));
        // Check the account has been added to persistence and has correct values
        Account retrievedUser = accountService.getAccountByEmail(JOHN_EMAIL);
        mockMvc.perform(post("/editProfile")
                        .param("firstName", INVALID_EMOJI_NAME)
                        .param("lastName", "Bleep")
                        .param("username", JANE_EMAIL)
                        .param("currentProfilePicturePath", retrievedUser.getProfilePicture())
                        .param("streetAddress", STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE)
                        .param("accountUsername", USERNAME))
                .andExpect(status().is2xxSuccessful())
                .andExpect(view().name("editProfilePage"));

        // Check the account hasn't been updated
        Account editedAccount = accountService.getAccountByEmail(JANE_EMAIL);
        assertNull(editedAccount);

        assertEquals(JOHN_EMAIL, retrievedUser.getEmail());
        assertEquals(DOE_LNAME, retrievedUser.getLName());
        assertEquals(JOHN_FNAME, retrievedUser.getFName());
    }

    @Test
    @Transactional
    void submitForm_InvalidEmojisLastName_DoesntEditProfile() throws Exception {
        //Form is submitted with valid data
        mockMvc.perform(post("/register")
                .param("firstName", JOHN_FNAME)
                .param("lastName", DOE_LNAME)
                .param("username", JOHN_EMAIL)
                .param("password", TEST_PASSWORD)
                .param("confirmPassword", TEST_PASSWORD)
                .param("streetAddress", STREET_ADDRESS)
                .param("suburb", SUBURB)
                .param("city", CITY)
                .param("country", COUNTRY)
                .param("postcode", POSTCODE)
                .param("accountUsername", USERNAME));
        // Check the account has been added to persistence and has correct values
        Account retrievedUser = accountService.getAccountByEmail(JOHN_EMAIL);
        mockMvc.perform(post("/editProfile")
                        .param("firstName", JOHN_FNAME)
                        .param("lastName", INVALID_EMOJI_NAME)
                        .param("username", JANE_EMAIL)
                        .param("currentProfilePicturePath", retrievedUser.getProfilePicture())
                        .param("streetAddress", STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE)
                        .param("accountUsername", USERNAME))
                .andExpect(status().is2xxSuccessful())
                .andExpect(view().name("editProfilePage"));

        // Check the account hasn't been updated
        Account editedAccount = accountService.getAccountByEmail(JANE_EMAIL);
        assertNull(editedAccount);

        assertEquals(JOHN_EMAIL, retrievedUser.getEmail());
        assertEquals(DOE_LNAME, retrievedUser.getLName());
        assertEquals(JOHN_FNAME, retrievedUser.getFName());
    }

    @Test
    @Transactional
    void submitForm_InvalidAddressInputsLengthExceeded_DoesntEditProfile() throws Exception {
        //Form is submitted with valid data
        mockMvc.perform(post("/register")
                .param("firstName", JOHN_FNAME)
                .param("lastName", DOE_LNAME)
                .param("username", JOHN_EMAIL)
                .param("password", TEST_PASSWORD)
                .param("confirmPassword", TEST_PASSWORD)
                .param("streetAddress", STREET_ADDRESS)
                .param("suburb", SUBURB)
                .param("city", CITY)
                .param("country", COUNTRY)
                .param("postcode", POSTCODE)
                .param("accountUsername", USERNAME));
        // Check the account has been added to persistence and has correct values
        Account retrievedUser = accountService.getAccountByEmail(JOHN_EMAIL);
        mockMvc.perform(post("/editProfile")
                        .param("firstName", JOHN_FNAME)
                        .param("lastName", DOE_LNAME)
                        .param("username", JANE_EMAIL)
                        .param("currentProfilePicturePath", retrievedUser.getProfilePicture())
                        .param("streetAddress", STREET_ADDRESS)
                        .param("suburb", "x".repeat(ValidationLimits.MAX_SUBURB_LENGTH + 1))
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE)
                        .param("accountUsername", USERNAME))
                .andExpect(status().is2xxSuccessful())
                .andExpect(view().name("editProfilePage"));

        // Check the account hasn't been updated
        Account editedAccount = accountService.getAccountByEmail(JANE_EMAIL);
        assertNull(editedAccount);

        assertEquals(JOHN_EMAIL, retrievedUser.getEmail());
        assertEquals(SUBURB, retrievedUser.getAddress().getSuburb());
    }

    @Test
    @Transactional
    void uploadProfilePicture_ValidFile_UpdatesProfilePicture() throws Exception {
        mockMvc.perform(post("/register")
                .param("firstName", JOHN_FNAME)
                .param("lastName", DOE_LNAME)
                .param("username", JOHN_EMAIL)
                .param("password", TEST_PASSWORD)
                .param("confirmPassword", TEST_PASSWORD)
                .param("streetAddress", STREET_ADDRESS)
                .param("suburb", SUBURB)
                .param("city", CITY)
                .param("country", COUNTRY)
                .param("postcode", POSTCODE)
                .param("accountUsername", USERNAME)
        );
        Account retrievedUser = accountService.getAccountByEmail(JOHN_EMAIL);
        assertNotNull(retrievedUser);

        MockMultipartFile imageFile = new MockMultipartFile(
                "image",
                "profile_picture.png",
                "image/png",
                "fake-image-content".getBytes()
        );

        mockMvc.perform(multipart("/image").file(imageFile)
                        .with(user(JOHN_EMAIL).roles("USER"))) // Mock authentication
                .andExpect(status().is2xxSuccessful())
                .andExpect(jsonPath("$.success").value("File uploaded successfully"));

        Account updatedUser = accountService.getAccountByEmail(JOHN_EMAIL);
        assertNotNull(updatedUser);
        assertNotSame("/images/profile_picture.png", updatedUser.getProfilePicture());
    }

    @Test
    void uploadProfilePicture_EmptyFile_ReturnsBadRequest() throws Exception {
        MockMultipartFile emptyFile = new MockMultipartFile(
                "image",
                "empty.png",
                "image/png",
                new byte[0]
        );
        mockMvc.perform(multipart("/image")
                        .file(emptyFile))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("No file uploaded"));
    }

    @Test
    void uploadProfilePicture_FileTooLarge_ReturnsBadRequest() throws Exception {
        byte[] largeFileContent = new byte[11 * 1024 * 1024];
        MockMultipartFile largeFile = new MockMultipartFile(
                "image",
                "large-file.png",
                "image/png",
                largeFileContent
        );
        mockMvc.perform(multipart("/image")
                        .file(largeFile))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Image must be less than 10MB"));
    }

    @Test
    void uploadProfilePicture_InvalidFileType_ReturnsBadRequest() throws Exception {
        byte[] invalidFileContent = new byte[1024];
        MockMultipartFile invalidFile = new MockMultipartFile(
                "image",
                "invalid-file.gif",
                "image/gif",
                invalidFileContent
        );
        mockMvc.perform(multipart("/image")
                        .file(invalidFile))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Image must be of type png, jpg or svg"));
    }

    @Test
    @WithMockUser(username = "jackdough@gmail.com", password = TEST_PASSWORD, roles = "CONFIRMED")
    void submitForm_WhitespaceValidInputs_EditsProfileAndRespectsWhitespacesInNames() throws Exception {
        Account retrievedUser = new Account("jackdough@gmail.com", JOHN_FNAME, DOE_LNAME, TEST_PASSWORD, USERNAME);
        accountService.addAccount(retrievedUser);

        mockMvc.perform(post("/editProfile")
                        .param("firstName", "    Jane    ")
                        .param("lastName", "    Bleep    ")
                        .param("username", "    jimmy@gmail.com    ")
                        .param("currentProfilePicturePath", retrievedUser.getProfilePicture())
                        .param("streetAddress", STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE)
                        .param("accountUsername", USERNAME)
                )
                .andExpect(status().is3xxRedirection()) // Check for a redirection
                .andExpect(redirectedUrl("/profile"));
        // Check the account has been updated
        Account editedAccount = accountService.getAccountByEmail("jimmy@gmail.com");
        assertEquals("    Jane    ", editedAccount.getFName());
        assertEquals("    Bleep    ", editedAccount.getLName());
        // ensure password and ID  haven't changed
        assertEquals(retrievedUser.getPassword(), editedAccount.getPassword());
        assertEquals(retrievedUser.getId(), editedAccount.getId());
    }

    @Test
    @WithMockUser(username = JACK_EMAIL, password = TEST_PASSWORD, roles = "CONFIRMED")
    void submitForm_EmptyEmailAddress_ReturnsError() throws Exception {
        Account retrievedUser = new Account(JACK_EMAIL, JOHN_FNAME, DOE_LNAME, TEST_PASSWORD, USERNAME);
        accountService.addAccount(retrievedUser);

        mockMvc.perform(post("/editProfile")
                        .param("firstName", "Jane")
                        .param("lastName", "Bleep")
                        .param("username", "")
                        .param("currentProfilePicturePath", retrievedUser.getProfilePicture())
                        .param("streetAddress", STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("accountUsername", USERNAME)
                        .param("postcode", POSTCODE)
                        .with(csrf()))
                .andExpect(status().is2xxSuccessful())
                .andExpect(view().name("editProfilePage"));
    }

    @Test
    @WithMockUser(username = JACK_EMAIL, password = TEST_PASSWORD, roles = "CONFIRMED")
    void submitForm_EmailAddressChanged_AccountEmailIsChangedSuccessfully() throws Exception {
        Account retrievedUser = new Account(JACK_EMAIL, JOHN_FNAME, DOE_LNAME, TEST_PASSWORD, USERNAME);
        accountService.addAccount(retrievedUser);

        mockMvc.perform(post("/editProfile")
                        .param("firstName", "Jane")
                        .param("lastName", "Bleep")
                        .param("username", JIM_EMAIL)
                        .param("currentProfilePicturePath", retrievedUser.getProfilePicture())
                        .param("streetAddress", STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE)
                        .param("accountUsername", USERNAME))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));

        // Check the account has been updated
        Account editedAccount = accountService.getAccountByEmail(JIM_EMAIL);
        assertNotNull(editedAccount);
        assertEquals(JIM_EMAIL, editedAccount.getEmail());
    }

    @Test
    @WithMockUser (username = JACK_EMAIL, password = TEST_PASSWORD, roles = "CONFIRMED")
    void submitForm_InvalidEmail_AddressFieldsNotCleared() throws Exception {
        Account retrievedUser = new Account(JACK_EMAIL, JOHN_FNAME, DOE_LNAME, TEST_PASSWORD, USERNAME);
        accountService.addAccount(retrievedUser);
        mockMvc.perform(post("/editProfile")
                        .param("firstName", JOHN_FNAME)
                        .param("lastName", DOE_LNAME)
                        .param("username", "invalid-email")
                        .param("currentProfilePicturePath", retrievedUser.getProfilePicture())
                        .param("streetAddress", STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE)
                        .param("accountUsername", USERNAME))

                //Check that the address fields are not cleared
                .andExpect(status().isOk())
                .andExpect(model().attribute("streetAddress", STREET_ADDRESS))
                .andExpect(model().attribute("suburb", SUBURB))
                .andExpect(model().attribute("city", CITY))
                .andExpect(model().attribute("country", COUNTRY))
                .andExpect(model().attribute("postcode", POSTCODE));
    }

    @Test
    void updateAccountPrivacy_AccountNotFound_ReturnsPrivacyNotToggled() throws Exception {
        Account account = new Account(JACK_EMAIL, JOHN_FNAME, DOE_LNAME, TEST_PASSWORD, USERNAME);
        account.setId(1L);
        accountService.addAccount(account);

        mockMvc.perform(post("/togglePrivacy")
                        .param("accountId", "9999") // Non-existent account ID
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.isPrivate").value(false));
    }

    @Test
    void updateAccountPrivacy_AccountExistsAndIsPrivate_ReturnsPrivacyToggled() throws Exception {
        Account account = new Account(JACK_EMAIL, JOHN_FNAME, DOE_LNAME, TEST_PASSWORD, USERNAME);
        account.setId(1L);
        account.setIsPrivate(true);
        accountService.addAccount(account);

        mockMvc.perform(post("/togglePrivacy")
                        .param("accountId", account.getId().toString())
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.isPrivate").value(false)); // Privacy should be toggled to false

        Account editedAccount = accountService.getAccountByEmail(JACK_EMAIL);
        assertNotNull(editedAccount);
        assertFalse(editedAccount.getIsPrivate());
    }

    @Test
    void updateAccountPrivacy_AccountExistsAndIsPublic_ReturnsPrivacyToggled() throws Exception {
        Account account = new Account(JACK_EMAIL, JOHN_FNAME, DOE_LNAME, TEST_PASSWORD, USERNAME);
        account.setId(1L);
        account.setIsPrivate(false);
        accountService.addAccount(account);

        mockMvc.perform(post("/togglePrivacy")
                        .param("accountId", account.getId().toString())
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.isPrivate").value(true)); // Privacy should be toggled to true

        Account editedAccount = accountService.getAccountByEmail(JACK_EMAIL);
        assertNotNull(editedAccount);
        assertTrue(editedAccount.getIsPrivate());
    }


    @Test
    @Transactional
    void submitForm_NonUniqueUsername_DoesntEditProfile() throws Exception {
        //Form is submitted with valid data
        mockMvc.perform(post("/register")
                .param("firstName", JOHN_FNAME)
                .param("lastName", DOE_LNAME)
                .param("username", JOHN_EMAIL)
                .param("password", TEST_PASSWORD)
                .param("confirmPassword", TEST_PASSWORD)
                .param("streetAddress", STREET_ADDRESS)
                .param("suburb", SUBURB)
                .param("city", CITY)
                .param("country", COUNTRY)
                .param("postcode", POSTCODE)
                .param("accountUsername", USERNAME));

        // Check the account has been added to persistence and has correct values
        Account retrievedUser = accountService.getAccountByEmail(JOHN_EMAIL);
        assertNotNull(retrievedUser);

        accountService.addAccount(new Account(JANE_EMAIL, JOHN_FNAME, DOE_LNAME, TEST_PASSWORD, DIFFERENT_USERNAME));

        mockMvc.perform(post("/editProfile")
                        .param("firstName", "Good Name")
                        .param("lastName", "Bleep")
                        .param("username", JOHN_EMAIL)
                        .param("currentProfilePicturePath", retrievedUser.getProfilePicture())
                        .param("streetAddress", STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE)
                        .param("accountUsername", DIFFERENT_USERNAME))
                .andExpect(status().is2xxSuccessful())
                .andExpect(view().name("editProfilePage"));


        assertEquals(JOHN_EMAIL, retrievedUser.getEmail());
        assertEquals(DOE_LNAME, retrievedUser.getLName());
        assertEquals(JOHN_FNAME, retrievedUser.getFName());
    }


}
