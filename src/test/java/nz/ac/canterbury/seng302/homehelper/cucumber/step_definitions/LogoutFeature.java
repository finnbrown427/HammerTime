package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.ui.Model;
import org.springframework.web.servlet.ModelAndView;

import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class LogoutFeature {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private AccountService accountService;
    private Model model;
    private MvcResult result;

    @Given("I create a new user with first name {string}, last name {string}, email {string} and password {string}")
    public void i_create_a_new_user(String firstName, String lastName, String email, String password) {
        Account account = new Account(email, firstName, lastName, password);
        accountService.addAccount(account);
    }

    @And("I confirm the account by inputting the confirmation code sent to {string}")
    public void i_successfully_confirm_the_account(String emailAddress) {
        Account account = accountService.getAccountByEmail(emailAddress);
        account.grantAuthority("ROLE_CONFIRMED");
        String confirmationCode = account.getConfirmationCode();
        accountService.confirmAccount(account, confirmationCode, null);
    }

    @When("I successfully log into user {string} with password {string}")
    public void i_successfully_log_into_user(String username, String password) throws Exception {
        result = mockMvc.perform(post("/login")
                        .param("username", username)
                        .param("password", password).with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        assertEquals("/confirmation", result.getResponse().getRedirectedUrl());
    }

    @Then("I can see a button called 'Log Out'")
    public void i_can_see_a_button_called_log_out() throws Exception {
        Account account = accountService.getAccountByEmail("bob@bobson.com");

        MvcResult mvcResult = mockMvc.perform(get("/main")
                        .with(csrf())
                        .with(user(account.getEmail()).roles("CONFIRMED"))) // simulate login
                .andExpect(status().isOk())
                .andReturn();

        String html = mvcResult.getResponse().getContentAsString();
        assertTrue(html.contains("Log Out"));
    }
}
