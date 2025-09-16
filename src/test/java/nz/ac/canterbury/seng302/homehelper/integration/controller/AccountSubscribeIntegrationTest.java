//package nz.ac.canterbury.seng302.homehelper.integration.controller;
//
//import nz.ac.canterbury.seng302.homehelper.entity.Account;
//import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.test.web.servlet.MockMvc;
//import org.springframework.transaction.annotation.Transactional;
//
//import static org.assertj.core.api.Assertions.assertThat;
//import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
//import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
//
//@SpringBootTest
//@AutoConfigureMockMvc
//@Transactional
//class AccountSubscribeIntegrationTest {
//
//    @Autowired private MockMvc mockMvc;
//    @Autowired private AccountRepository accountRepository;
//
//    private Account streamer;
//    private Account viewer;
//
//    private static final String STREAMER_EMAIL    = "streamer@example.com";
//    private static final String STREAMER_FNAME    = "Sam";
//    private static final String STREAMER_LNAME    = "Streamer";
//    private static final String STREAMER_PASSWORD = "password";
//    private static final String STREAMER_USERNAME = "streamer_1";
//
//    private static final String VIEWER_EMAIL    = "viewer@example.com";
//    private static final String VIEWER_FNAME    = "Vera";
//    private static final String VIEWER_LNAME    = "Viewer";
//    private static final String VIEWER_PASSWORD = "password";
//    private static final String VIEWER_USERNAME = "viewer_1";
//
//    @BeforeEach
//    void setUp() {
//        streamer = new Account(
//                STREAMER_EMAIL, STREAMER_FNAME, STREAMER_LNAME,
//                STREAMER_PASSWORD, STREAMER_USERNAME);
//        viewer = new Account(
//                VIEWER_EMAIL, VIEWER_FNAME, VIEWER_LNAME,
//                VIEWER_PASSWORD, VIEWER_USERNAME);
//
//        streamer = accountRepository.save(streamer);
//        viewer = accountRepository.save(viewer);
//    }
//
//    @Test
//    void viewerCanSubscribeToStreamer_updatesBothSides() throws Exception {
//        mockMvc.perform(post("/subscribe")
//                        .param("accountId", String.valueOf(streamer.getId()))
//                        .with(user(viewer.getUsername()).roles("CONFIRMED"))
//                        .with(csrf()))
//                .andExpect(status().isOk());
//
//        Account updatedStreamer = accountRepository.findById(streamer.getId()).orElseThrow();
//        Account updatedViewer   = accountRepository.findById(viewer.getId()).orElseThrow();
//
//        assertThat(updatedStreamer.getSubscribers())
//                .extracting(Account::getId)
//                .contains(viewer.getId());
//
//        assertThat(updatedViewer.getSubscribedAccounts())
//                .extracting(Account::getId)
//                .contains(streamer.getId());
//    }
//}
