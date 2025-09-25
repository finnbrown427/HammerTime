package nz.ac.canterbury.seng302.homehelper.integration.controller;

import nz.ac.canterbury.seng302.homehelper.controller.AgoraTokenController;
import nz.ac.canterbury.seng302.homehelper.controller.StreamController;

import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import nz.ac.canterbury.seng302.homehelper.entity.Livestream;
import nz.ac.canterbury.seng302.homehelper.entity.LivestreamState;
import nz.ac.canterbury.seng302.homehelper.service.*;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import java.util.Arrays;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.springframework.data.domain.Page;


@WebMvcTest(StreamController.class)
public class StreamControllerIntegrationTest {

    private static final String VALID_TITLE = "Valid Title";
    private static final String VALID_DESCRIPTION = "Valid Description";
    private static final String VALID_GENRE = "Valid Genre";
    private static final String EMPTY_INPUT = "";

    private static final String TEST_EMAIL = "test@example.com";
    private static final String STREAMER_EMAIL = "streamer@example.com";
    public static final String FNAME = "bob";
    public static final String LNAME = "bobson";
    public static final String PASSWORD = "password";
    public static final String USERNAME = "test";
    public static final String KAICENAT = "kai";
    public static final String TITLE = "Test";
    public static final String DESCRIPTION = "This is a test livestream for renovation records.";
    public static final String GENRE = "Other";
    public static final String MOCK_FILE_PATH = "/test";
    public static final String THUMBNAIL_PATH = "/test";

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StreamService streamService;

    @MockBean
    private AccountService accountService;

    @MockBean
    private TagService tagService;

    @MockBean private AuthenticationService authenticationService;

    @MockBean private EmailService emailService;

    @MockBean private TransactionService transactionService;

    @Autowired
    private StreamController streamController;

    @MockBean
    private RenovationRecordService renovationRecordService;

    @MockBean
    private AgoraTokenController agoraTokenController;

    @BeforeEach
    void setup() {
        Map<String, Object> mockResponseBody = new HashMap<>();
        mockResponseBody.put("token", "fake-token");
        mockResponseBody.put("appId", "test-app-id");
        mockResponseBody.put("channelName", "test-channel");
        mockResponseBody.put("uid", 0);
        mockResponseBody.put("expireTime", 123456789);

        Mockito.doNothing().when(streamService).streamPauseTimeouts(any(Livestream.class));
        doReturn(ResponseEntity.ok(mockResponseBody))
                .when(agoraTokenController)
                .generateTokenGet(anyString(), anyInt(), anyString(), anyInt());

        org.springframework.test.util.ReflectionTestUtils
                .setField(streamController, "appBaseUrl", "http://localhost:8080");
    }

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
    void testStartLivestream_invalidGenre_returnsToStartStreamPageWithErrors() throws Exception {
        when(accountService.getAccountByEmail(anyString())).thenReturn(mock(nz.ac.canterbury.seng302.homehelper.entity.Account.class));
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
        livestream.setStartTime(System.currentTimeMillis());
        livestream.setId(streamId);
        livestream.setIsActive(LivestreamState.ACTIVE);

        when(streamService.userOwnsStream(any(Long.class), eq(streamId))).thenReturn(true);
        when(streamService.getStreamById(streamId)).thenReturn(livestream);
        when(streamService.isStreamInState(streamId, LivestreamState.PENDING)).thenReturn(false);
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
                .andExpect(redirectedUrl("/discoverLivestream"));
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
                .andExpect(redirectedUrl("/discoverLivestream"));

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

        Account account = new Account(TEST_EMAIL, FNAME, LNAME, PASSWORD, USERNAME);
        account.setId(1L);
        account.setIsPrivate(false);

        Livestream livestream = new Livestream(TITLE, DESCRIPTION, GENRE, null, account, List.of(), null, false);
        livestream.setMockFilePath(MOCK_FILE_PATH);
        livestream.setThumbnailPath(THUMBNAIL_PATH);
        livestream.setIsMockData(true);
        livestream.setIsActive(LivestreamState.ACTIVE);
        when(streamService.getStreamById(anyLong())).thenReturn(livestream);

        mockMvc.perform(get("/stream/watch/{streamId}", streamId)
                        .session(session)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("streamViewPage"));
    }

    @Test
    @WithMockUser()
    void testDiscoverLivestreams_NotAuthenticated_RedirectsToLoginPage() throws Exception {
        mockMvc.perform(get("/discoverLivestream"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(roles = "CONFIRMED")
    void testDiscoverLivestreams_AuthenticatedWithNoStreamsInDatabase_ModelContainsHashMapWithEmptyStreamListsAndAllGenres() throws Exception {
        when(accountService.getCurrentUserEmail()).thenReturn(TEST_EMAIL);
        when(accountService.getAccountByEmail(anyString())).thenReturn(mock(Account.class));

        MvcResult result = mockMvc.perform(get("/discoverLivestream"))
                .andExpect(status().isOk())
                .andExpect(view().name("discoverLivestream"))
                .andExpect(model().attributeExists("genreStreams"))
                .andExpect(model().attributeExists("genres"))
                .andReturn();

        Map<String, List<Livestream>> genreStreams = (Map<String, List<Livestream>>) result.getModelAndView().getModel().get("genreStreams");

        assertEquals(11, genreStreams.size());
        assertTrue(genreStreams.values().stream().allMatch(List::isEmpty));
    }

    @Test
    @WithMockUser(roles = "CONFIRMED")
    void testDiscoverLivestreams_AuthenticatedWithActiveStreamsInDatabase_ModelContainsHashMapWithStreamsAndAllGenres() throws Exception {
        when(accountService.getCurrentUserEmail()).thenReturn(TEST_EMAIL);
        when(accountService.getAccountByEmail(anyString())).thenReturn(mock(Account.class));

        Account account = new Account(TEST_EMAIL, FNAME, LNAME, PASSWORD, USERNAME);

        Livestream livestream1 = new Livestream(TITLE, DESCRIPTION, GENRE, null, account, List.of(), null, false);
        livestream1.setMockFilePath(MOCK_FILE_PATH);
        livestream1.setThumbnailPath(THUMBNAIL_PATH);
        livestream1.setIsMockData(true);
        livestream1.setIsActive(LivestreamState.ACTIVE);

        when(streamService.getStreamsByGenre(GENRE)).thenReturn(List.of(livestream1));

        MvcResult result = mockMvc.perform(get("/discoverLivestream"))
                .andExpect(status().isOk())
                .andExpect(view().name("discoverLivestream"))
                .andExpect(model().attributeExists("genreStreams"))
                .andExpect(model().attributeExists("genres"))
                .andReturn();

        Map<String, List<Livestream>> genreStreams = (Map<String, List<Livestream>>) result.getModelAndView().getModel().get("genreStreams");

        assertEquals(11, genreStreams.size());
        assertTrue(genreStreams.values().stream().anyMatch(list -> list.size() == 1));
    }

    @Test
    @WithMockUser
    void testDiscoverGenreSpecificLivestreams_NotAuthenticated_RedirectsToLoginPage() throws Exception {
        mockMvc.perform(get("/discoverLivestreamGenreSpecific?genre=" + GENRE))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(roles = "CONFIRMED")
    void testDiscoverGenreSpecificLivestreams_AuthenticatedWithNoStreamsInDatabase_ModelContainsEmptyStreamList() throws Exception {
        when(accountService.getCurrentUserEmail()).thenReturn(TEST_EMAIL);
        when(accountService.getAccountByEmail(anyString())).thenReturn(mock(Account.class));

        MvcResult result = mockMvc.perform(get("/discoverLivestreamGenreSpecific")
                        .param("genre", GENRE))
                .andExpect(status().isOk())
                .andExpect(view().name("discoverLivestreamGenreSpecific"))
                .andExpect(model().attribute("genreStreams", nullValue()))
                .andReturn();

        List<Livestream> livestreams = (List<Livestream>) result.getModelAndView().getModel().get("genreStreams");

        assertNull(livestreams);
    }

    @Test
    @WithMockUser(roles = "CONFIRMED")
    void testDiscoverGenreSpecificLivestreams_AuthenticatedWithActiveStreamsInDatabase_ModelContainsStreams() throws Exception {
        when(accountService.getCurrentUserEmail()).thenReturn(TEST_EMAIL);
        when(accountService.getAccountByEmail(anyString())).thenReturn(mock(Account.class));

        Account account = new Account(TEST_EMAIL, FNAME, LNAME, PASSWORD, USERNAME);

        Livestream livestream1 = new Livestream(TITLE, DESCRIPTION, GENRE, null, account, List.of(), null, false);
        livestream1.setMockFilePath(MOCK_FILE_PATH);
        livestream1.setThumbnailPath(THUMBNAIL_PATH);
        livestream1.setIsMockData(true);
        livestream1.setIsActive(LivestreamState.ACTIVE);
        Page<Livestream> livestreamPage = new PageImpl<>(Arrays.asList(livestream1));

        when(streamService.getGenreSpecificLivestreams(anyString(), any(Pageable.class))).thenReturn(livestreamPage);

        MvcResult result = mockMvc.perform(get("/discoverLivestreamGenreSpecific")
                        .param("genre", GENRE))
                .andExpect(status().isOk())
                .andExpect(view().name("discoverLivestreamGenreSpecific"))
                .andExpect(model().attributeExists("genreStreams"))
                .andReturn();

        Page<Livestream> genreStreamsPage = (Page<Livestream>) result.getModelAndView().getModel().get("genreStreams");

        assertNotNull(genreStreamsPage);
        assertEquals(1, genreStreamsPage.getContent().size());
    }

    @Test
    @WithMockUser(roles = "CONFIRMED")
    void testStartLivestream_PendingStreamExists_RedirectedToAVCheck() throws Exception {
        when(accountService.getCurrentUserEmail()).thenReturn(TEST_EMAIL);
        Account account = new Account(TEST_EMAIL, FNAME, LNAME, PASSWORD, USERNAME);
        account.setId(1L);
        account.setIsPrivate(false);
        when(accountService.getAccountByEmail(anyString())).thenReturn(account);
        when(streamService.isUserStreaming(account.getId())).thenReturn(false);
        when(streamService.isUserStreamPending(account.getId())).thenReturn(true);


        Livestream livestream1 = new Livestream(TITLE, DESCRIPTION, GENRE, null, account, List.of(), null, false);
        livestream1.setIsActive(LivestreamState.PENDING);
        when(streamService.getStreamByAccountId(1L)).thenReturn(livestream1);

        mockMvc.perform(get("/startLivestream"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/stream/check?streamId=" + livestream1.getId()));

    }

    @Test
    @WithMockUser(roles = "CONFIRMED")
    void testStartLivestream_ActiveStreamExists_RedirectedToStream() throws Exception {
        when(accountService.getCurrentUserEmail()).thenReturn(TEST_EMAIL);
        Account account = new Account(TEST_EMAIL, FNAME, LNAME, PASSWORD, USERNAME);
        account.setId(1L);
        account.setIsPrivate(false);
        when(accountService.getAccountByEmail(anyString())).thenReturn(account);
        when(streamService.isUserStreaming(account.getId())).thenReturn(true);


        Livestream livestream1 = new Livestream(TITLE, DESCRIPTION, GENRE, null, account, List.of(), null, false);
        livestream1.setIsActive(LivestreamState.ACTIVE);
        when(streamService.getStreamByAccountId(1L)).thenReturn(livestream1);

        mockMvc.perform(get("/startLivestream"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/stream/" + livestream1.getId()));

    }

    @Test
    @WithMockUser(roles = "CONFIRMED")
    void testPauseStream_UserDoesNotOwnStream_HTTPStatusForbiddenReturned() throws Exception {
        long streamId = 1L;
        int timeSpentPaused = 0;
        MockHttpSession session = new MockHttpSession();

        when(accountService.getCurrentUserEmail()).thenReturn(TEST_EMAIL);
        when(accountService.getAccountByEmail(anyString())).thenReturn(mock(Account.class));
        when(streamService.userOwnsStream(any(Long.class), eq(streamId))).thenReturn(false);

        mockMvc.perform(post("/stream/toggle-pause")
                        .param("streamId", String.valueOf(streamId))
                        .param("timePaused", String.valueOf(timeSpentPaused))
                        .session(session)
                        .with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "CONFIRMED")
    void testPauseStream_UserOwnsStreamAndStreamIsNotPaused_StreamIsPausedAndOKReturned() throws Exception {
        long streamId = 2L;
        int timeSpentPaused = 0;
        MockHttpSession session = new MockHttpSession();
        Livestream livestream = mock(Livestream.class);

        when(accountService.getCurrentUserEmail()).thenReturn(TEST_EMAIL);
        when(accountService.getAccountByEmail(anyString())).thenReturn(mock(Account.class));
        when(streamService.userOwnsStream(any(Long.class), eq(streamId))).thenReturn(true);
        when(streamService.getStreamById(streamId)).thenReturn(livestream);
        when(livestream.getIsActive()).thenReturn(LivestreamState.ACTIVE);

        mockMvc.perform(post("/stream/toggle-pause")
                        .param("streamId", String.valueOf(streamId))
                        .param("timePaused", String.valueOf(timeSpentPaused))
                        .session(session)
                        .with(csrf()))
                .andExpect(status().isOk());

        verify(streamService, times(1)).pauseStream(livestream);
        verify(streamService, never()).resumeStream(any(), anyInt());
    }

    @Test
    @WithMockUser(roles = "CONFIRMED")
    void testPauseStream_UserOwnsStreamAndStreamIsPaused_StreamIsResumedAndOKReturned() throws Exception {
        long streamId = 3L;
        int timeSpentPaused = 0;
        MockHttpSession session = new MockHttpSession();
        Livestream livestream = mock(Livestream.class);

        when(accountService.getCurrentUserEmail()).thenReturn(TEST_EMAIL);
        when(accountService.getAccountByEmail(anyString())).thenReturn(mock(Account.class));
        when(streamService.userOwnsStream(any(Long.class), eq(streamId))).thenReturn(true);
        when(streamService.getStreamById(streamId)).thenReturn(livestream);
        when(livestream.getIsActive()).thenReturn(LivestreamState.PAUSED);

        mockMvc.perform(post("/stream/toggle-pause")
                        .param("streamId", String.valueOf(streamId))
                        .param("timePaused", String.valueOf(timeSpentPaused))
                        .session(session)
                        .with(csrf()))
                .andExpect(status().isOk());

        verify(streamService, times(1)).resumeStream(livestream, timeSpentPaused);
        verify(streamService, never()).pauseStream(any());
    }

    @Test
    @WithMockUser(roles = "CONFIRMED")
    void testPauseStream_UserOwnsStreamAndStreamIsPending_StreamIsNotPausedAndNotFoundReturned() throws Exception {
        long streamId = 4L;
        int timeSpentPaused = 0;
        MockHttpSession session = new MockHttpSession();
        Livestream livestream = mock(Livestream.class);

        when(accountService.getCurrentUserEmail()).thenReturn(TEST_EMAIL);
        when(accountService.getAccountByEmail(anyString())).thenReturn(mock(Account.class));
        when(streamService.userOwnsStream(any(Long.class), eq(streamId))).thenReturn(true);
        when(streamService.getStreamById(streamId)).thenReturn(livestream);
        when(livestream.getIsActive()).thenReturn(LivestreamState.PENDING);

        mockMvc.perform(post("/stream/toggle-pause")
                        .param("streamId", String.valueOf(streamId))
                        .param("timePaused", String.valueOf(timeSpentPaused))
                        .session(session)
                        .with(csrf()))
                .andExpect(status().isNotFound());

        verify(streamService, never()).pauseStream(any());
        verify(streamService, never()).resumeStream(any(), anyInt());
    }

    @Test
    void testSendChatMessage_UserIsNotSignedIn_ReturnsUnauthorisedAndNoMessageSent() throws Exception {
        long streamId = 1L;

        mockMvc.perform(post("/stream/" + streamId + "/chat")
                        .param("message", "Hello world")
                        .with(csrf()))
                .andExpect(status().isUnauthorized());

        verify(streamService, never()).addChatMessage(any(Livestream.class), any(Account.class), anyString());
    }

    @Test
    @WithMockUser(roles = "CONFIRMED")
    void testSendChatMessage_UserIsSignedInAndStreamDoesNotExist_ReturnsNotFoundAndNoMessageSent() throws Exception {
        long streamId = 2L;
        when(accountService.getCurrentUserEmail()).thenReturn(TEST_EMAIL);
        when(accountService.getAccountByEmail(TEST_EMAIL)).thenReturn(mock(Account.class));
        when(streamService.getStreamById(streamId)).thenReturn(null);

        mockMvc.perform(post("/stream/" + streamId + "/chat")
                        .param("message", "Hello world")
                        .with(csrf()))
                .andExpect(status().isNotFound());

        verify(streamService, never()).addChatMessage(any(Livestream.class), any(Account.class), anyString());
    }

    @Test
    @WithMockUser(roles = "CONFIRMED")
    void testSendChatMessage_UserIsSignedInAndStreamExists_MessageIsSentAndOKReturned() throws Exception {
        long streamId = 3L;
        long accountId = 1L;
        String message = "Hello world";

        Account account = new Account(TEST_EMAIL, FNAME, LNAME, PASSWORD, USERNAME);
        account.setId(accountId);
        account.setIsPrivate(false);

        when(accountService.getCurrentUserEmail()).thenReturn(TEST_EMAIL);
        when(accountService.getAccountByEmail(anyString())).thenReturn(account);
        when(accountService.getAccountById(anyLong())).thenReturn(account);

        Livestream livestream = new Livestream();
        livestream.setId(streamId);
        livestream.setIsActive(LivestreamState.ACTIVE);
        when(streamService.getStreamById(streamId)).thenReturn(livestream);

        mockMvc.perform(post("/stream/" + streamId + "/chat")
                        .param("message", "Hello world")
                        .with(csrf()))
                .andExpect(status().isOk());

        verify(streamService, times(1)).addChatMessage(eq(livestream), eq(account), eq(message));
    }

    @Test
    @WithMockUser(roles = "CONFIRMED")
    void testDonateMessage_ValidDonation_SuccessfullySentAndHighlightedInChat() throws Exception {
        long streamId = 1L;
        long donationAmount = 10;
        String donationMessage = "Great stream!";

        Account streamerAccount = new Account(STREAMER_EMAIL, FNAME, LNAME, PASSWORD, KAICENAT);
        Account mockAccount = new Account(TEST_EMAIL, FNAME, LNAME, PASSWORD, USERNAME);
        mockAccount.setId(1L);

        Livestream livestream = new Livestream();
        livestream.setId(streamId);
        livestream.setAccount(streamerAccount);
        livestream.setIsActive(LivestreamState.ACTIVE);
        livestream.setDonationsEnabled(true);

        when(accountService.getCurrentUserEmail()).thenReturn(TEST_EMAIL);
        when(accountService.getAccountByEmail(TEST_EMAIL)).thenReturn(mockAccount);
        when(streamService.getStreamById(streamId)).thenReturn(livestream);

        mockMvc.perform(post("/donate")
                        .param("streamId", String.valueOf(streamId))
                        .param("amount", String.valueOf(donationAmount))
                        .param("message", donationMessage)
                        .with(csrf()))
                .andExpect(status().isOk());

        verify(accountService).updateWalletBalance(mockAccount.getId(), -donationAmount * 100);
        verify(streamService).addDonationToStream(streamId, donationAmount, donationMessage, mockAccount);

        String expectedChatMessage = mockAccount.getUsername() + " donated $" + donationAmount + " to streamer! \n\"" + donationMessage + "\"";
        verify(streamService).addChatMessage(livestream, mockAccount, expectedChatMessage, true);
    }


    @Test
    @WithMockUser(roles = "CONFIRMED")
    void avCheck_happyPath_sendsEmailsAndRedirects() throws Exception {
        long streamId = 33L;
        long accountId = 100L;

        when(authenticationService.checkUserAuthAndRole(any(), eq("ROLE_CONFIRMED"))).thenReturn(true);

        when(accountService.getCurrentUserEmail()).thenReturn(TEST_EMAIL);
        Account acc = new Account(TEST_EMAIL, FNAME, LNAME, PASSWORD, USERNAME);
        acc.setId(accountId);
        acc.setIsPrivate(false);
        when(accountService.getAccountByEmail(TEST_EMAIL)).thenReturn(acc);
        when(accountService.getAccountById(accountId)).thenReturn(acc);

        when(streamService.isUserStreaming(accountId)).thenReturn(false);

        Livestream stream = new Livestream();
        stream.setId(streamId);
        stream.setIsActive(LivestreamState.ACTIVE);
        when(streamService.getStreamById(streamId)).thenReturn(stream);

        Account sub1 = new Account("bob@example.com", "Bob", "M", "P4$$", "bob");
        Account sub2 = new Account("chris@example.com", "Chris", "J", "P4$$", "chris");
        when(accountService.getAccountSubscribers(accountId)).thenReturn(List.of(sub1, sub2));

        mockMvc.perform(post("/stream/check")
                        .param("streamId", String.valueOf(streamId))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/stream/" + streamId));


        verify(streamService).startStream(streamId);

        String expectedLink = "http://localhost:8080/stream/watch/" + streamId;
        verify(emailService).sendStreamNotificationEmail("bob@example.com", stream, USERNAME, expectedLink);
        verify(emailService).sendStreamNotificationEmail("chris@example.com", stream, USERNAME, expectedLink);
        verifyNoMoreInteractions(emailService);
    }

    @Test
    @WithMockUser(roles = "CONFIRMED")
    void avCheck_noSubscribers_noEmails_StillRedirects() throws Exception {
        long streamId = 44L;
        long accountId = 200L;

        when(authenticationService.checkUserAuthAndRole(any(), eq("ROLE_CONFIRMED"))).thenReturn(true);
        when(accountService.getCurrentUserEmail()).thenReturn(TEST_EMAIL);

        Account acc = new Account(TEST_EMAIL, FNAME, LNAME, PASSWORD, USERNAME);
        acc.setId(accountId);
        acc.setIsPrivate(false);
        when(accountService.getAccountByEmail(TEST_EMAIL)).thenReturn(acc);
        when(accountService.getAccountById(accountId)).thenReturn(acc);

        when(streamService.isUserStreaming(accountId)).thenReturn(false);
        when(accountService.getAccountSubscribers(accountId)).thenReturn(List.of());

        Livestream stream = new Livestream();
        stream.setId(streamId);
        stream.setIsActive(LivestreamState.ACTIVE);
        when(streamService.getStreamById(streamId)).thenReturn(stream);

        mockMvc.perform(post("/stream/check")
                        .param("streamId", String.valueOf(streamId))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/stream/" + streamId));

        verify(emailService, never()).sendStreamNotificationEmail(anyString(), any(), anyString(), anyString());
    }

    @Test
    @WithMockUser(roles = "CONFIRMED")
    void avCheck_userAlreadyStreaming_redirectsToActiveStream_skipsEmails() throws Exception {
        long streamId = 22L;
        long accountId = 100L;

        when(authenticationService.checkUserAuthAndRole(any(), eq("ROLE_CONFIRMED"))).thenReturn(true);
        when(accountService.getCurrentUserEmail()).thenReturn(TEST_EMAIL);

        Account acc = new Account(TEST_EMAIL, FNAME, LNAME, PASSWORD, USERNAME);
        acc.setId(accountId);
        acc.setIsPrivate(false);
        when(accountService.getAccountByEmail(TEST_EMAIL)).thenReturn(acc);
        when(accountService.getAccountById(accountId)).thenReturn(acc);

        when(streamService.isUserStreaming(accountId)).thenReturn(true);
        Livestream active = new Livestream();
        active.setId(777L);
        active.setIsActive(LivestreamState.ACTIVE);
        when(streamService.getStreamByAccountId(accountId)).thenReturn(active);

        mockMvc.perform(post("/stream/check")
                        .param("streamId", String.valueOf(streamId))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/stream/777"));

        verify(emailService, never()).sendStreamNotificationEmail(anyString(), any(), anyString(), anyString());
        verify(streamService, never()).startStream(anyLong());
    }
}
