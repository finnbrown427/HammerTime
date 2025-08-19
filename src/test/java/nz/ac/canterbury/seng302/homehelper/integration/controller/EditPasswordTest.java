package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.AccountController;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.AddressService;
import nz.ac.canterbury.seng302.homehelper.service.EmailService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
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
    private AddressService addressService;

    @MockBean
    private EmailService emailService;

    //Manual setup of MockMvc
    @PostConstruct
    public void setupMockMvc() {mockMvc = MockMvcBuilders.standaloneSetup(accountController).build();}

    private static final String VALID_FIRST_NAME = "John";
    private static final String LAST_NAME = "Doe";
    private static final String VALID_EMAIL = "john.doe@uclive.ac.nz";
    private static final String VALID_OLD_PASSWORD = "P@ssword1";
    private static final String VALID_NEW_PASSWORD = "aA1!1111";
    private static final String STREET_ADDRESS = "12 Ilam road";
    private static final String SUBURB = "Redwood";
    private static final String CITY = "Christchurch";
    private static final String POSTCODE = "1234";
    private final String COUNTRY = "UK";
    private final String USERNAME = "spikehair";

    public Account retrievedUser;

    @BeforeEach
    public void setupUser() throws Exception {
        // First a user is registered
        mockMvc.perform(post("/register")
                .param("firstName", VALID_FIRST_NAME)
                .param("lastName", LAST_NAME)
                .param("username", VALID_EMAIL)
                .param("password", VALID_OLD_PASSWORD)
                .param("confirmPassword", VALID_OLD_PASSWORD)
                .param("streetAddress",STREET_ADDRESS)
                .param("suburb", SUBURB)
                .param("city", CITY)
                .param("country", COUNTRY)
                .param("postcode", POSTCODE)
                .param("accountUsername", USERNAME));
        // Check the account has been added to persistence and has correct values
        retrievedUser = accountService.getAccountByEmail(VALID_EMAIL);
        assertEquals(retrievedUser.getFName(), VALID_FIRST_NAME);
        assertEquals(retrievedUser.getLName(), LAST_NAME);

        SecurityContext securityContext = Mockito.mock(SecurityContext.class);
        Authentication authentication = Mockito.mock(Authentication.class);

        Mockito.when(authentication.getName()).thenReturn(VALID_EMAIL);
        Mockito.when(authentication.isAuthenticated()).thenReturn(true);
        Mockito.when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
    }

    @Test
    void submitForm_ValidInputs_UpdatesPassword() throws Exception {
        // prevents actual emails being sent when testing
        doNothing().when(emailService).sendEmail(anyString(), anyString(), anyString());
        String subject = "Password updated";
        String body = "Your password has been updated successfully";
        mockMvc.perform(post("/editPassword")
                .param( "oldPassword", VALID_OLD_PASSWORD)
                .param("newPassword", VALID_NEW_PASSWORD)
                .param("confirmPassword", VALID_NEW_PASSWORD))
                .andExpect(status().is3xxRedirection()) // Check for a redirection
                .andExpect(redirectedUrl("/editProfile"));
        assertTrue(accountService.isValidPassword(VALID_EMAIL, VALID_NEW_PASSWORD));
        verify(emailService, times(1)).sendEmail(
                eq(VALID_EMAIL),
                eq(subject),
                eq(body)
        );
    }

    // AI helped me write these parameterized tests.
    @ParameterizedTest
    @MethodSource("provideInvalidPasswordCombinations")
    void submitForm_InvalidInputs_doesntUpdatePassword(String oldPassword, String newPassword, String confirmPassword) throws Exception {
        // prevents actual emails being sent when testing
        doNothing().when(emailService).sendEmail(anyString(), anyString(), anyString());
        String subject = "Password updated";
        String body = "Your password has been updated successfully";
        ResultActions result = mockMvc.perform(post("/editPassword")
                        .param("oldPassword", oldPassword)
                        .param("newPassword", newPassword)
                        .param("confirmPassword", confirmPassword))
                .andExpect(MockMvcResultMatchers.status().is2xxSuccessful())
                .andExpect(MockMvcResultMatchers.view().name("editPasswordPage"));
        result.andExpect(status().is2xxSuccessful())
                .andExpect(view().name("editPasswordPage"));
        Account newAccount = accountService.getAccountByEmail(VALID_EMAIL);
        // Assert that the new password is invalid after submission
        assertFalse(accountService.isValidPassword(VALID_EMAIL, newPassword));
        assertTrue(accountService.isValidPassword(VALID_EMAIL, VALID_OLD_PASSWORD));
        verify(emailService, times(0)).sendEmail(
                eq(VALID_EMAIL),
                eq(subject),
                eq(body)
        );
    }

    private static Stream<Arguments> provideInvalidPasswordCombinations() {
        String INCORRECT_OLD_PASSWORD = "incorrectOldPassword";
        String EMPTY_PASSWORD = "";
        String DIFFERENT_PASSWORD = "differentPassword";
        String SHORT_PASSWORD = "short";
        String CONTAINS_PROFILE_DETAILS_PASSWORD = "JohnDoe123!";

        return Stream.of(
                Arguments.of(INCORRECT_OLD_PASSWORD, VALID_NEW_PASSWORD, VALID_NEW_PASSWORD),
                Arguments.of(VALID_OLD_PASSWORD, EMPTY_PASSWORD, VALID_NEW_PASSWORD),
                Arguments.of(VALID_OLD_PASSWORD, EMPTY_PASSWORD, EMPTY_PASSWORD),
                Arguments.of(EMPTY_PASSWORD, EMPTY_PASSWORD, EMPTY_PASSWORD),
                Arguments.of(VALID_OLD_PASSWORD, VALID_NEW_PASSWORD, EMPTY_PASSWORD),
                Arguments.of(VALID_OLD_PASSWORD, VALID_NEW_PASSWORD, DIFFERENT_PASSWORD),
                Arguments.of(VALID_OLD_PASSWORD, SHORT_PASSWORD, SHORT_PASSWORD),
                Arguments.of(VALID_OLD_PASSWORD, CONTAINS_PROFILE_DETAILS_PASSWORD, CONTAINS_PROFILE_DETAILS_PASSWORD)
        );
    }

}
