package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.AccountController;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.Address;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import nz.ac.canterbury.seng302.homehelper.repository.AddressRepository;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.AddressService;
import nz.ac.canterbury.seng302.homehelper.service.EmailService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class EditProfileTest {

    @Autowired
    private AccountController accountController;

    @Autowired
    private AddressService addressService;

    @Autowired
    private AddressRepository addressRepository;

    private MockMvc mockMvc;

    @Autowired
    private AccountService accountService;

    @MockBean
    private EmailService emailService;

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



    @Test
    @WithMockUser(username = "jackdoe@gmail.com", password = "P@ssword1", roles = "CONFIRMED")
    void submitForm_ValidInputs_EditsProfile() throws Exception {
        Account retrievedUser = new Account("jackdoe@gmail.com", "John", "Doe", "P@ssword1");
        accountService.addAccount(retrievedUser);
        assertNull(retrievedUser.getAddress());
        mockMvc.perform(post("/editProfile")
                        .param("firstName", "Jane")
                        .param("lastName", "Bleep")
                        .param("emailAddress", "jim@gmail.com")
                        .param("currentProfilePicturePath", retrievedUser.getProfilePicture())
                        .param("streetAddress", STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY))
                .andExpect(status().is3xxRedirection()) // Check for a redirection
                .andExpect(redirectedUrl("/profile"));
        // Check the account has been updated
        Account editedAccount = accountService.getAccountByEmail("jim@gmail.com");
        assertEquals("Jane", editedAccount.getFName());
        assertEquals("Bleep", editedAccount.getLName());

        assertNotNull(editedAccount.getAddress());
        assertEquals(STREET_ADDRESS, editedAccount.getAddress().getStreetAddress());
        // ensure password and ID  haven't changed
        assertEquals(retrievedUser.getPassword(), editedAccount.getPassword());
        assertEquals(retrievedUser.getId(), editedAccount.getId());
    }

    @Test
    @WithMockUser(username = "jackdoe@gmail.com", password = "P@ssword1", roles = "CONFIRMED")
    void submitForm_ExistingPreviousAddressWithValidInputs_EditsProfileAddress() throws Exception {
        Account retrievedUser = new Account("jackdoe@gmail.com", "John", "Doe", "P@ssword1");
        Address address = new Address(STREET_ADDRESS, SUBURB, CITY, COUNTRY, "MOCKPOSTCODE");
        retrievedUser.setAddress(address);
        accountService.addAccount(retrievedUser);

        mockMvc.perform(post("/editProfile")
                        .param("firstName", "John")
                        .param("lastName", "Doe")
                        .param("emailAddress", "jackdoe@gmail.com")
                        .param("currentProfilePicturePath", retrievedUser.getProfilePicture())
                        .param("streetAddress", STREET_ADDRESS2)
                        .param("suburb", SUBURB2)
                        .param("city", CITY2)
                        .param("country", COUNTRY2))
                .andExpect(status().is3xxRedirection()) // Check for a redirection
                .andExpect(redirectedUrl("/profile"));
        // Check the account has been updated
        Account editedAccount = accountService.getAccountByEmail("jackdoe@gmail.com");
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
                .param("firstName", "John")
                .param("lastName", "Doe")
                .param("username", "johndoe@gmail.com")
                .param("password", "P@ssword1")
                .param("confirmPassword", "P@ssword1")
                .param("streetAddress", STREET_ADDRESS)
                .param("suburb", SUBURB)
                .param("city", CITY)
                .param("country", COUNTRY));
        // Check the account has been added to persistence and has correct values
        Account retrievedUser = accountService.getAccountByEmail("johndoe@gmail.com");
        mockMvc.perform(post("/editProfile")
                        .param("firstName", "")
                        .param("lastName", "Bleep")
                        .param("emailAddress", "jane@gmail.com")
                        .param("currentProfilePicturePath", retrievedUser.getProfilePicture())
                        .param("streetAddress", STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY))
                .andExpect(status().is2xxSuccessful())
                .andExpect(view().name("editProfilePage"));

        // Check the account hasn't been updated
        Account editedAccount = accountService.getAccountByEmail("jane@gmail.com");
        assertNull(editedAccount);

        assertEquals("johndoe@gmail.com", retrievedUser.getEmail());
        assertEquals("Doe", retrievedUser.getLName());
        assertEquals("John", retrievedUser.getFName());
    }

    @Test
    @Transactional
    void uploadProfilePicture_ValidFile_UpdatesProfilePicture() throws Exception {
        mockMvc.perform(post("/register")
                .param("firstName", "John")
                .param("lastName", "Doe")
                .param("username", "johndoe@gmail.com")
                .param("password", "P@ssword1")
                .param("confirmPassword", "P@ssword1")
                .param("streetAddress", STREET_ADDRESS)
                .param("suburb", SUBURB)
                .param("city", CITY)
                .param("country", COUNTRY));
        Account retrievedUser = accountService.getAccountByEmail("johndoe@gmail.com");
        assertNotNull(retrievedUser);

        MockMultipartFile imageFile = new MockMultipartFile(
                "image",
                "profile_picture.png",
                "image/png",
                "fake-image-content".getBytes()
        );

        mockMvc.perform(multipart("/image").file(imageFile)
                        .with(user("johndoe@gmail.com").roles("USER"))) // Mock authentication
                .andExpect(status().is2xxSuccessful())
                .andExpect(jsonPath("$.success").value("File uploaded successfully"));

        Account updatedUser = accountService.getAccountByEmail("johndoe@gmail.com");
        assertNotNull(updatedUser);
        assertFalse(updatedUser.getProfilePicture() == "/images/profile_picture.png");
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
    @WithMockUser(username = "jackdough@gmail.com", password = "P@ssword1", roles = "CONFIRMED")
    void submitForm_WhitespaceValidInputs_EditsProfile() throws Exception {
        Account retrievedUser = new Account("jackdough@gmail.com", "John", "Doe", "P@ssword1");
        accountService.addAccount(retrievedUser);

        mockMvc.perform(post("/editProfile")
                        .param("firstName", "    Jane    ")
                        .param("lastName", "    Bleep    ")
                        .param("emailAddress", "    jimmy@gmail.com    ")
                        .param("currentProfilePicturePath", retrievedUser.getProfilePicture())
                        .param("streetAddress", STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY))
                .andExpect(status().is3xxRedirection()) // Check for a redirection
                .andExpect(redirectedUrl("/profile"));
        // Check the account has been updated
        Account editedAccount = accountService.getAccountByEmail("jimmy@gmail.com");
        assertEquals("Jane", editedAccount.getFName());
        assertEquals("Bleep", editedAccount.getLName());
        // ensure password and ID  haven't changed
        assertEquals(retrievedUser.getPassword(), editedAccount.getPassword());
        assertEquals(retrievedUser.getId(), editedAccount.getId());
    }

}

