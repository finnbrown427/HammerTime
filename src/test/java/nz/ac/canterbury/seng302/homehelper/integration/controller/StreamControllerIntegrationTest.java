package nz.ac.canterbury.seng302.homehelper.integration.controller;


import jakarta.servlet.http.HttpServletRequest;
import nz.ac.canterbury.seng302.homehelper.controller.StreamController;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import nz.ac.canterbury.seng302.homehelper.entity.Livestream;
import nz.ac.canterbury.seng302.homehelper.service.*;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StreamController.class)
public class StreamControllerIntegrationTest {

    private static final String VALID_TITLE = "Valid Title";
    private static final String VALID_DESCRIPTION = "Valid Description";
    private static final String VALID_GENRE = "Valid Genre";
    private static final String EMPTY_INPUT = "";

    private static final String TEST_EMAIL = "test@example.com";

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StreamService streamService;

    @MockBean
    private AccountService accountService;

    @MockBean
    private TagService tagService;

    @Autowired
    private StreamController streamController;

    @MockBean
    private RenovationRecordService renovationRecordService;

    @Test
    @WithMockUser(roles = "CONFIRMED")
    void testStartLivestream_validInputs_redirectsToLivestreamPage() throws Exception {
        when(accountService.getCurrentUserEmail()).thenReturn(TEST_EMAIL);
        when(accountService.getAccountByEmail(anyString())).thenReturn(mock(Account.class));
        when(streamService.initialiseStream(any())).thenReturn(1L);

        Account mockAccount = mock(Account.class);
        when(accountService.getAccountById(anyLong())).thenReturn(mockAccount);
        when(mockAccount.getIsPrivate()).thenReturn(false);

        mockMvc.perform(post("/startLiveStream")
                        .param("title", VALID_TITLE)
                        .param("streamDescription", VALID_DESCRIPTION)
                        .param("genre", VALID_GENRE)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/stream/check?streamId=*"));
    }
    @Test
    @WithMockUser(roles = "CONFIRMED")
    void testStartLivestream_invalidTitle_returnsToStartStreamPageWithErrors() throws Exception {
        when(accountService.getCurrentUserEmail()).thenReturn(TEST_EMAIL);
        when(accountService.getAccountByEmail(anyString())).thenReturn(mock(Account.class));

        Account mockAccount = mock(Account.class);
        when(accountService.getAccountById(anyLong())).thenReturn(mockAccount);
        when(mockAccount.getIsPrivate()).thenReturn(false);

        mockMvc.perform(post("/startLiveStream")
                        .param("title", EMPTY_INPUT)
                        .param("streamDescription", VALID_DESCRIPTION)
                        .param("genre", VALID_GENRE)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("startLivestreamPage"))
                .andExpect(model().attribute("title", EMPTY_INPUT))
                .andExpect(model().attribute("description", VALID_DESCRIPTION))
                .andExpect(model().attribute("selectedGenre", VALID_GENRE));

    }

    @Test
    @WithMockUser(roles = "CONFIRMED")
    void testStartLivestream_invalidDescription_returnsToStartStreamPageWithErrors() throws Exception {
        when(accountService.getCurrentUserEmail()).thenReturn(TEST_EMAIL);
        when(accountService.getAccountByEmail(anyString())).thenReturn(mock(Account.class));

        Account mockAccount = mock(Account.class);
        when(accountService.getAccountById(anyLong())).thenReturn(mockAccount);
        when(mockAccount.getIsPrivate()).thenReturn(false);

        mockMvc.perform(post("/startLiveStream")
                        .param("title", VALID_TITLE)
                        .param("streamDescription", EMPTY_INPUT)
                        .param("genre", VALID_GENRE)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("startLivestreamPage"))
                .andExpect(model().attribute("title", VALID_TITLE))
                .andExpect(model().attribute("description", EMPTY_INPUT))
                .andExpect(model().attribute("selectedGenre", VALID_GENRE));
    }

    @Test
    @WithMockUser(roles = "CONFIRMED")
    void testStartLivestream_invalidGenre_returnsToStartStreamPageWithErrors() throws Exception {when(accountService.getAccountByEmail(anyString())).thenReturn(mock(nz.ac.canterbury.seng302.homehelper.entity.Account.class));
        when(accountService.getCurrentUserEmail()).thenReturn(TEST_EMAIL);
        when(accountService.getAccountByEmail(anyString())).thenReturn(mock(Account.class));

        Account mockAccount = mock(Account.class);
        when(accountService.getAccountById(anyLong())).thenReturn(mockAccount);
        when(mockAccount.getIsPrivate()).thenReturn(false);

        mockMvc.perform(post("/startLiveStream")
                        .param("title", VALID_TITLE)
                        .param("streamDescription", VALID_DESCRIPTION)
                        .param("genre", EMPTY_INPUT)
                        .with(csrf())) // Invalid genre
                .andExpect(status().isOk())
                .andExpect(view().name("startLivestreamPage"))
                .andExpect(model().attribute("title", VALID_TITLE))
                .andExpect(model().attribute("description", VALID_DESCRIPTION))
                .andExpect(model().attribute("selectedGenre", EMPTY_INPUT));
    }

    @Test
    @WithMockUser(roles = "CONFIRMED")
    void testStartLivestream_invalidTitleAndDescription_returnsToStartStreamPageWithErrors() throws Exception {
        when(accountService.getCurrentUserEmail()).thenReturn(TEST_EMAIL);
        when(accountService.getAccountByEmail(anyString())).thenReturn(mock(Account.class));

        Account mockAccount = mock(Account.class);
        when(accountService.getAccountById(anyLong())).thenReturn(mockAccount);
        when(mockAccount.getIsPrivate()).thenReturn(false); // or whatever your test requires

        mockMvc.perform(post("/startLiveStream")
                        .param("title", EMPTY_INPUT)
                        .param("streamDescription", EMPTY_INPUT)
                        .param("genre", VALID_GENRE)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("startLivestreamPage"))
                .andExpect(model().attribute("title", EMPTY_INPUT))
                .andExpect(model().attribute("description", EMPTY_INPUT))
                .andExpect(model().attribute("selectedGenre", VALID_GENRE));
    }

    @Test
    @WithMockUser(roles = "CONFIRMED")
    void testAVCheck_UserDoesNotOwnRecord_RedirectsToStartStream() throws Exception {
        when(accountService.getCurrentUserEmail()).thenReturn(TEST_EMAIL);
        when(accountService.getAccountByEmail(anyString())).thenReturn(mock(Account.class));
        Account mockAccount = mock(Account.class);
        when(accountService.getAccountById(anyLong())).thenReturn(mockAccount);
        when(mockAccount.getIsPrivate()).thenReturn(false);

        long livestreamId = 1L;
        when(streamService.userOwnsStream(any(Long.class), eq(livestreamId))).thenReturn(false);

        mockMvc.perform(get("/stream/check")
                        .param("streamId", Long.toString(livestreamId))
                        .with(csrf()))
                .andExpect(redirectedUrl("/startLivestream"));
    }

    @Test
    @WithMockUser(roles = "CONFIRMED")
    void testAVCheck_userDoesOwnRecord_TemplateReturned() throws Exception {
        when(accountService.getCurrentUserEmail()).thenReturn(TEST_EMAIL);
        when(accountService.getAccountByEmail(anyString())).thenReturn(mock(Account.class));
        Account mockAccount = mock(Account.class);
        when(accountService.getAccountById(anyLong())).thenReturn(mockAccount);
        when(mockAccount.getIsPrivate()).thenReturn(false);

        long streamId = 2L;
        when(streamService.userOwnsStream(any(Long.class), eq(streamId))).thenReturn(true);

        mockMvc.perform(get("/stream/check")
                        .with(csrf())
                        .param("streamId", Long.toString(streamId)))
                .andExpect(status().isOk()).andExpect(view().name("av-check"));
    }
    @Test
    @WithMockUser(roles = "CONFIRMED")
    void testStream_userDoesNotOwnRecord_RedirectToStartStream() throws Exception {
        when(accountService.getCurrentUserEmail()).thenReturn(TEST_EMAIL);
        when(accountService.getAccountByEmail(anyString())).thenReturn(mock(Account.class));
        long streamId = 2L;
        when(streamService.userOwnsStream(any(Long.class), eq(streamId))).thenReturn(false);

        mockMvc.perform(get("/stream/{streamId}", streamId)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/startLivestream"));
    }
    @Test
    @WithMockUser(roles = "CONFIRMED")
    void testStream_userDoesOwnRecord_NoChange() throws Exception {
        when(accountService.getCurrentUserEmail()).thenReturn(TEST_EMAIL);
        when(accountService.getAccountByEmail(anyString())).thenReturn(mock(Account.class));
        long streamId = 2L;
        Livestream livestream = new Livestream();

        when(streamService.userOwnsStream(any(Long.class), eq(streamId))).thenReturn(true);
        when(streamService.getStreamById(streamId)).thenReturn(livestream);
        mockMvc.perform(get("/stream/{streamId}", streamId)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("activeLivestreamPage"));
    }

    @Test
    @WithMockUser(roles = "CONFIRMED")
    void testStopStream_UserDoesNotOwnStream_RedirectedToStartStream() throws Exception {
        long streamId = 2L;

        when(accountService.getCurrentUserEmail()).thenReturn(TEST_EMAIL);
        when(accountService.getAccountByEmail(anyString())).thenReturn(mock(Account.class));
        when(streamService.userOwnsStream(any(Long.class), eq(streamId))).thenReturn(false);

        mockMvc.perform(post("/stream/stop")
                        .param("streamId", String.valueOf(streamId))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/startLivestream"));
    }

    @Test
    @WithMockUser(roles = "CONFIRMED")
    void testStopStream_StreamDoesNotExist_NoErrorThrownAndUserIsRedirectedToMainPage() throws Exception {
        long streamId = 2L;

        when(accountService.getCurrentUserEmail()).thenReturn(TEST_EMAIL);
        when(accountService.getAccountByEmail(anyString())).thenReturn(mock(Account.class));
        when(streamService.userOwnsStream(any(Long.class), eq(streamId))).thenReturn(true);

        mockMvc.perform(post("/stream/stop")
                        .param("streamId", String.valueOf(streamId))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/main"));
    }

    @Test
    @WithMockUser(roles = "CONFIRMED")
    void testStopStream_UserOwnsStream_StreamIsDeletedAndUserIsRedirectedToMainPageWithBannerAppearing() throws Exception {
        long streamId = 2L;
        MockHttpSession session = new MockHttpSession();

        when(accountService.getCurrentUserEmail()).thenReturn(TEST_EMAIL);
        when(accountService.getAccountByEmail(anyString())).thenReturn(mock(Account.class));
        when(streamService.userOwnsStream(any(Long.class), eq(streamId))).thenReturn(true);

        mockMvc.perform(post("/stream/stop")
                        .param("streamId", String.valueOf(streamId))
                        .session(session)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/main"));

        assertEquals("Recording stopped successfully.", session.getAttribute("mainBannerMessage"));

        verify(streamService, times(1)).endStream(streamId);
    }

    @Test
    void testStopStream_NotAuthenticated_UnauthorisedErrorDisplayed() throws Exception {
        long streamId = 2L;

        mockMvc.perform(post("/stream/stop")
                        .param("streamId", String.valueOf(streamId))
                        .with(csrf()))
                .andExpect(status().is4xxClientError()); // Expecting 401 Unauthorized

    }

    @Test
    @WithMockUser()
    void testNavigateToViewStreamPage_UserIsNotSignedIn_UserIsDirectedToLoginPage() throws Exception {
        long streamId = 2L;
        when(accountService.getCurrentUserEmail()).thenReturn(TEST_EMAIL);
        when(accountService.getAccountByEmail(anyString())).thenReturn(mock(Account.class));
        when(streamService.userOwnsStream(any(Long.class), eq(streamId))).thenReturn(false);

        mockMvc.perform(get("/stream/watch/{streamId}", streamId)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(roles = "CONFIRMED")
    void testNavigateToViewStreamPage_UserIsSignedIn_UserIsDirectedToViewStreamPage() throws Exception {
        long streamId = 2L;
        MockHttpSession session = new MockHttpSession();
        when(accountService.getCurrentUserEmail()).thenReturn(TEST_EMAIL);
        when(accountService.getAccountByEmail(anyString())).thenReturn(mock(Account.class));
        when(streamService.userOwnsStream(any(Long.class), eq(streamId))).thenReturn(false);

        mockMvc.perform(get("/stream/watch/{streamId}", streamId)
                        .session(session)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("streamViewPage"));
    }
}
