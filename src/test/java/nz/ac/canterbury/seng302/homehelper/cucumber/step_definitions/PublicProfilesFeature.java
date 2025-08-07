package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.After;
import io.cucumber.java.Before;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import nz.ac.canterbury.seng302.homehelper.cucumber.TestContext;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;

import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class PublicProfilesFeature {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountService accountService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TestContext context;

    private final String PRIVATE_IMAGE_URL = "/images/profile_public_private_icons/private.svg";
    private final String PUBLIC_IMAGE_URL = "/images/profile_public_private_icons/public.svg";

    @After
    @Before
    public void tearDown() {
        accountRepository.deleteAll();
    }

    @Given("the user is viewing the profile page")
    public void the_user_is_viewing_the_profile_page() throws Exception {
        context.setMvcResult(mockMvc.perform(get("/profile")
                .session(context.getSession())
                .with(csrf()))
                .andExpect(status().isOk())
                .andReturn());
    }

    @When("the user sets the profile visibility to {string}")
    public void the_user_sets_the_profile_visibility_to(String string) throws Exception {
        boolean isPrivate = stringToBooleanHelper(string);
        // Write code here that turns the phrase above into concrete actions
        Account account = accountService.getAccountById(context.getAccountId());

        context.setMvcResult(mockMvc.perform(post("/togglePrivacy")
                        .param("accountId", account.getId().toString())
                        .session(context.getSession())
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.isPrivate").value(isPrivate))
                .andReturn()); // Privacy should be toggled to false
    }

    @Then("the user should see an open lock icon")
    public void the_user_should_see_an_open_lock_icon () throws Exception {
        // Write code here that turns the phrase above into concrete actions
        context.setMvcResult(mockMvc.perform(get("/profile")
                        .session(context.getSession())
                        .with(csrf()))
                .andExpect(status().isOk())
                .andReturn());
        String pageContent = context.getMvcResult().getResponse().getContentAsString();
        Assertions.assertTrue(pageContent.contains(PUBLIC_IMAGE_URL));
    }

    @Then("the profile should be set to {string}")
    public void the_profile_should_be_set_to(String string) {
        boolean expectedIsPrivate = stringToBooleanHelper(string);
        // Write code here that turns the phrase above into concrete actions
        Account account = accountService.getAccountById(context.getAccountId());
        Assertions.assertEquals(expectedIsPrivate, account.getIsPrivate());
    }

    @Then("the user should see an closed lock icon")
    public void the_user_should_see_an_closed_lock_icon() throws Exception {
        context.setMvcResult(mockMvc.perform(get("/profile")
                        .session(context.getSession())
                        .with(csrf()))
                .andExpect(status().isOk())
                .andReturn());
        String pageContent = context.getMvcResult().getResponse().getContentAsString();
        Assertions.assertTrue(pageContent.contains(PRIVATE_IMAGE_URL));
    }


    //Converts String of true/false to the boolean value
    private Boolean stringToBooleanHelper(String string) {
        if (string.equalsIgnoreCase("public")) {
            return false;
        } else if (string.equalsIgnoreCase("private")) {
            return true;
        }
        throw new IllegalArgumentException("Invalid string: " + string);
    }
}
