package nz.ac.canterbury.seng302.homehelper.integration.controller;

import nz.ac.canterbury.seng302.homehelper.controller.StreamController;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.Livestream;
import nz.ac.canterbury.seng302.homehelper.entity.LivestreamState;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import nz.ac.canterbury.seng302.homehelper.repository.StreamRepository;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.StreamService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@AutoConfigureMockMvc
@SpringBootTest
@WithMockUser
public class  StreamPaginationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AccountService accountService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private StreamRepository streamRepository;

    private static final String TEST_EMAIL = "test@example.com";
    public static final String FNAME = "bob";
    public static final String LNAME = "bobson";
    public static final String PASSWORD = "password";
    public static final String USERNAME = "test";
    public static final String STREAM_DESCRIPTION = "This is a test livestream for renovation records.";

    @BeforeEach
    void setUp() {
        streamRepository.deleteAll();
        accountRepository.deleteAll();
    }

    private Livestream createMockStream(String title, String category, String videoPath, String thumbnailPath, Account account) {
        Livestream stream = new Livestream(title, STREAM_DESCRIPTION, category, null, account, List.of(), null, false);
        stream.setMockFilePath(videoPath);
        stream.setThumbnailPath(thumbnailPath);
        stream.setIsMockData(true);
        stream.setIsActive(LivestreamState.ACTIVE);
        streamRepository.save(stream);
        return stream;
    }

    @ParameterizedTest
    @WithMockUser(roles = "CONFIRMED")
    @CsvSource({
            "1, 4",
            "2, 5",
            "1, 8",
            "3, 6",
            "40, 2",
            "5, 10"
    })
    void testStreamPagination_ValidPaginationNumbersAndSize_StreamTitleIsDisplayedOnCorrectPage(int page, int pageSize) throws Exception {
        String genre = "DIY Tutorial";
        when(accountService.getCurrentUserEmail()).thenReturn(TEST_EMAIL);
        when(accountService.getAccountByEmail(anyString())).thenReturn(mock(Account.class));
        Account account2 = new Account(TEST_EMAIL, FNAME, LNAME, PASSWORD, USERNAME);
        accountRepository.save(account2);
        List<Livestream> streams = new ArrayList<>();
        int j = 1;
        for (int i = 1; i <= 100; i++) {
            streams.addAll(
                    List.of(
                            createMockStream("Example DIY Stream" + j++, genre, "/videos/Bigfoot_DIY_1.mp4", "/images/example_stream_thumbnails/Bigfoot_DIY.png", account2),
                            createMockStream("Example DIY Stream"+ j++, genre, "/videos/Bigfoot_DIY_2.mp4", "/images/example_stream_thumbnails/Bigfoot_DIY_2.png", account2),
                            createMockStream("Example DIY Stream"+ j++, genre, "/videos/Bigfoot_DIY_3.mp4", "/images/example_stream_thumbnails/Bigfoot_DIY_3.png", account2),
                            createMockStream("Example DIY Stream"+ j++, genre, "/videos/Bigfoot_DIY_4.mp4", "/images/example_stream_thumbnails/Bigfoot_DIY_4.png", account2)
                    )
            );
        }
        streams = streams.stream().sorted(Comparator.comparing(Livestream::getId).reversed()).toList();

        mockMvc.perform(get("/discoverLivestreamGenreSpecific")
                        .with(csrf())
                        .param("genre", genre)
                        .param("page", String.valueOf(page))
                        .param("pageSize", String.valueOf(pageSize)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(streams.get((page*pageSize) - 1).getStreamTitle())));
    }

    @ParameterizedTest
    @WithMockUser(roles = "CONFIRMED")
    @CsvSource({
            "-1, -4",
            "0, 0",
            "-1, -5",
            "-90, 0",
            "-1, -5"
    })
    void testStreamPagination_NegativeOrZeroPaginationNumbers_DefaultPageAndPageSizeAreDisplayed(int page, int pageSize) throws Exception {
        String genre = "DIY Tutorial";
        when(accountService.getCurrentUserEmail()).thenReturn(TEST_EMAIL);
        when(accountService.getAccountByEmail(anyString())).thenReturn(mock(Account.class));
        Account account2 = new Account(TEST_EMAIL, FNAME, LNAME, PASSWORD, USERNAME);
        accountRepository.save(account2);
        List<Livestream> streams = new ArrayList<>();
        int j = 1;
        for (int i = 1; i <= 100; i++) {
            streams.addAll(
                    List.of(
                            createMockStream("Example DIY Stream" + j++, genre, "/videos/Bigfoot_DIY_1.mp4", "/images/example_stream_thumbnails/Bigfoot_DIY.png", account2),
                            createMockStream("Example DIY Stream"+ j++, genre, "/videos/Bigfoot_DIY_2.mp4", "/images/example_stream_thumbnails/Bigfoot_DIY_2.png", account2),
                            createMockStream("Example DIY Stream"+ j++, genre, "/videos/Bigfoot_DIY_3.mp4", "/images/example_stream_thumbnails/Bigfoot_DIY_3.png", account2),
                            createMockStream("Example DIY Stream"+ j++, genre, "/videos/Bigfoot_DIY_4.mp4", "/images/example_stream_thumbnails/Bigfoot_DIY_4.png", account2)
                    )
            );
        }
        streams = streams.stream().sorted(Comparator.comparing(Livestream::getId).reversed()).toList();
        int expectedPage = 1;
        int expectedPageSize = 10;

        mockMvc.perform(get("/discoverLivestreamGenreSpecific")
                        .with(csrf())
                        .param("genre", genre)
                        .param("page", String.valueOf(page))
                        .param("pageSize", String.valueOf(pageSize)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(streams.get(( expectedPage * expectedPageSize) - 1).getStreamTitle())));
    }

    @ParameterizedTest
    @WithMockUser(roles = "CONFIRMED")
    @CsvSource({
            "1000, 4",
            "230, 6",
            "8000, 5",
            "600, 20",
            "34000, 8"
    })
    void testStreamPagination_LargerThanAvailablePagesPaginationNumbers_LastPageIsDisplayed(int page, int pageSize) throws Exception {
        String genre = "DIY Tutorial";
        when(accountService.getCurrentUserEmail()).thenReturn(TEST_EMAIL);
        when(accountService.getAccountByEmail(anyString())).thenReturn(mock(Account.class));
        Account account2 = new Account(TEST_EMAIL, FNAME, LNAME, PASSWORD, USERNAME);
        accountRepository.save(account2);
        List<Livestream> streams = new ArrayList<>();
        int j = 1;
        for (int i = 1; i <= 100; i++) {
            streams.addAll(
                    List.of(
                            createMockStream("Example DIY Stream" + j++, genre, "/videos/Bigfoot_DIY_1.mp4", "/images/example_stream_thumbnails/Bigfoot_DIY.png", account2),
                            createMockStream("Example DIY Stream"+ j++, genre, "/videos/Bigfoot_DIY_2.mp4", "/images/example_stream_thumbnails/Bigfoot_DIY_2.png", account2),
                            createMockStream("Example DIY Stream"+ j++, genre, "/videos/Bigfoot_DIY_3.mp4", "/images/example_stream_thumbnails/Bigfoot_DIY_3.png", account2),
                            createMockStream("Example DIY Stream"+ j++, genre, "/videos/Bigfoot_DIY_4.mp4", "/images/example_stream_thumbnails/Bigfoot_DIY_4.png", account2)
                    )
            );
        }
        streams = streams.stream().sorted(Comparator.comparing(Livestream::getId).reversed()).toList();


        mockMvc.perform(get("/discoverLivestreamGenreSpecific")
                        .with(csrf())
                        .param("genre", genre)
                        .param("page", String.valueOf(page))
                        .param("pageSize", String.valueOf(pageSize)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(streams.getLast().getStreamTitle())));
    }
}
