package nz.ac.canterbury.seng302.homehelper.integration.controller;

import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AccountSubscribeIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private AccountRepository accountRepository;

    private Account streamer;
    private Account viewer;

    private static final String STREAMER_EMAIL = "streamer@example.com";
    private static final String STREAMER_FNAME = "Sam";
    private static final String STREAMER_LNAME = "Streamer";
    private static final String STREAMER_PASSWORD = "password";
    private static final String STREAMER_USERNAME = "streamer_1";

    private static final String VIEWER_EMAIL = "viewer@example.com";
    private static final String VIEWER_FNAME = "Vera";
    private static final String VIEWER_LNAME = "Viewer";
    private static final String VIEWER_PASSWORD = "password";
    private static final String VIEWER_USERNAME = "viewer_1";

    @BeforeEach
    void setUp() {
        streamer = new Account(STREAMER_EMAIL, STREAMER_FNAME, STREAMER_LNAME,STREAMER_PASSWORD, STREAMER_USERNAME);
        viewer = new Account(VIEWER_EMAIL, VIEWER_FNAME, VIEWER_LNAME, VIEWER_PASSWORD, VIEWER_USERNAME);

        streamer = accountRepository.save(streamer);
        viewer = accountRepository.save(viewer);
    }

    @Test
    @WithMockUser(username = "viewer@example.com", roles = "CONFIRMED")
    void testSubscribeLogic_ValidViewerSubscriptionToStreamer_UpdatesBothSides() throws Exception {
        mockMvc.perform(post("/subscribe")
                        .param("accountId", String.valueOf(streamer.getId()))
                        .with(csrf()))
                .andExpect(status().isOk());

        Account updatedStreamer = accountRepository.findById(streamer.getId()).orElseThrow();
        Account updatedViewer = accountRepository.findById(viewer.getId()).orElseThrow();

        assertThat(updatedStreamer.getSubscribers())
                .extracting(Account::getId)
                .contains(viewer.getId());

        assertThat(updatedViewer.getSubscribedAccounts())
                .extracting(Account::getId)
                .contains(streamer.getId());
    }

    @Test
    @WithMockUser(username = "viewer@example.com", roles = "CONFIRMED")
    void testSubscribeLogic_ValidViewerSubscriptionToStreamerSubscribesTwice_OnlyInListOnce() throws Exception {
        mockMvc.perform(post("/subscribe")
                        .param("accountId", String.valueOf(streamer.getId()))
                        .with(csrf()))
                .andExpect(status().isOk());

        mockMvc.perform(post("/subscribe")
                        .param("accountId", String.valueOf(streamer.getId()))
                        .with(csrf()))
                .andExpect(status().isOk());

        Account updatedStreamer = accountRepository.findById(streamer.getId()).orElseThrow();
        Account updatedViewer = accountRepository.findById(viewer.getId()).orElseThrow();

        var streamerSubscriberIds = updatedStreamer.getSubscribers()
                .stream().map(Account::getId).toList();
        assertThat(streamerSubscriberIds).filteredOn(id -> id.equals(viewer.getId())).hasSize(1);

        var viewerSubscribedIds = updatedViewer.getSubscribedAccounts()
                .stream().map(Account::getId).toList();
        assertThat(viewerSubscribedIds).filteredOn(id -> id.equals(streamer.getId())).hasSize(1);
    }

    @Test
    @WithMockUser(username = "viewer1@example.com", roles = "CONFIRMED")
    void testSubscribeLogic_MultipleViewersSubscribing_PopulatesStreamerList() throws Exception {
        List<Account> viewers = new ArrayList<>();
        for (int i = 2; i <= 6; i++) {
            Account v = new Account(
                    "viewer" + i + "@example.com",
                    "Viewer" + i,
                    "Test",
                    "password",
                    "viewer_" + i
            );
            viewers.add(accountRepository.save(v));
        }

        for (Account v : viewers) {
            mockMvc.perform(post("/subscribe")
                            .param("accountId", String.valueOf(streamer.getId()))
                            .with(user(v.getEmail()).roles("CONFIRMED")) // change to .with(user(v.getUsername())) if you authenticate by username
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


}
