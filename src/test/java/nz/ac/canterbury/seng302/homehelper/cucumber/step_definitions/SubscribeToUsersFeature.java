package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
@Transactional
public class SubscribeToUsersFeature {
    @Autowired private MockMvc mockMvc;
    @Autowired private AccountRepository accountRepository;

    private Account streamer;
    private ResultActions profilePageResult;

    @And("I subscribe to multiple users")
    @WithMockUser(username = "inaya@example.com", roles = "CONFIRMED")
    public void iSubscribeToMultipleUsers() throws Exception {
        streamer = accountRepository.findByEmail("inaya@example.com");

        List<Account> viewers = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            Account v = new Account(
                    "viewer" + i + "@example.com",
                    "Viewer" + i,
                    "Test",
                    "password",
                    "viewer_" + i
            );
            v.setProfilePicture("/images/profiles/viewer_" + i + ".png");
            viewers.add(accountRepository.save(v));
        }
        for (Account v : viewers) {
            mockMvc.perform(post("/subscribe")
                            .param("accountId", String.valueOf(streamer.getId()))
                            .with(user(v.getEmail()).roles("CONFIRMED"))
                            .with(csrf()))
                    .andExpect(status().isOk());
        }
        Account updatedStreamer = accountRepository.findById(streamer.getId()).orElseThrow();

        List<Long> subscriberIds = updatedStreamer.getSubscribers()
                .stream()
                .map(Account::getId)
                .toList();

        assertThat(subscriberIds)
                .containsExactlyInAnyOrderElementsOf(viewers.stream().map(Account::getId).toList());
        assertThat(subscriberIds).doesNotHaveDuplicates();
        assertThat(subscriberIds).hasSize(5);
    }

    @When("I am on the {string} tab in my profile")
    @WithMockUser(username = "inaya@example.com", roles = "CONFIRMED")
    public void iAmOnTheTabInMyProfile(String arg0) throws Exception {
        profilePageResult = mockMvc.perform(
                get("/profile").with(user("inaya@example.com").roles("CONFIRMED"))
        ).andExpect(status().isOk());
    }

    @Then("I should see a list of users \\(with usernames and profile pictures) that I have subscribed to")
    public void iShouldSeeAListOfUsersThatIHaveSubscribedTo() throws Exception {
        for (int i = 1; i <= 5; i++) {
            profilePageResult.andExpect(content().string(
                    org.hamcrest.Matchers.containsString("/images/profiles/viewer_" + i + ".png")
            ));
            profilePageResult.andExpect(content().string(
                    org.hamcrest.Matchers.containsString("@viewer_" + i)
            ));
        }
    }

}
