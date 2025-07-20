package nz.ac.canterbury.seng302.homehelper.integration.controller;

import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.TaskService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc
class BackToRenovationRecordButtonIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RenovationRecordService renovationRecordService; // Autowire a real service

    @Autowired
    private RenovationRecordRepository renovationRecordRepository;

    @MockBean
    private AccountService accountService; // Mock the account service

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TaskService taskService;
    private static final String RENOVATION_NAME = "House";
    private static final String RENOVATION_DESCRIPTION = "Living room renovation";
    private static final String ACCOUNT_EMAIL = "bob@email.com";
    private static final String ACCOUNT_FNAME = "bob";
    private static final String ACCOUNT_LNAME = "bobson";
    private static final String ACCOUNT_PASSWORD = "P4$$word";
    private Account account;
    private RenovationRecord renovationRecord;

    @AfterEach
    void tearDown() {
        renovationRecordRepository.deleteAll();
        accountRepository.deleteAll();
    }

    @BeforeEach
    void setUp() {
        account = new Account(ACCOUNT_EMAIL, ACCOUNT_FNAME, ACCOUNT_LNAME, ACCOUNT_PASSWORD);
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn(ACCOUNT_EMAIL);
        Mockito.when(accountService.getAccountByEmail(ACCOUNT_EMAIL)).thenReturn(account);
    }

    private void addTestPublicData(Account account) {
        List<String> taskDescriptions = Arrays.asList("do stuff", "get into it", "fix that lightbulb", "how many engineers does it take to write an integration test?", "I love Seng302");
        List<String> taskNames = Arrays.asList("paint bathroom", "buy paint", "order supplies", "buy ladder");
        Random random = new Random();

        renovationRecord = new RenovationRecord("Public Renovation", "Renovation Record Description Goes Here", new ArrayList<>(), account, List.of());
        List<Task> tasks = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            Task task = new Task(renovationRecord, taskNames.get(random.nextInt(taskNames.size())), taskDescriptions.get(random.nextInt(taskDescriptions.size())), List.of(), LocalDate.now().plusDays(1));
            tasks.add(task);
            taskService.saveTask(task);
        }
        renovationRecord.setTasks(tasks);

        renovationRecord.setIsPublic(true);
        LocalDate baseDate = LocalDate.now().minusDays(1); // yesterday
        LocalDateTime dateTime = baseDate.atStartOfDay()
                .plusHours(random.nextInt(24))
                .plusMinutes(random.nextInt(60))
                .plusSeconds(random.nextInt(60));
        renovationRecord.setCreatedTimestamp(dateTime);

        renovationRecordService.save(renovationRecord);
        account.setRenovationRecords(List.of(renovationRecord));
        accountRepository.save(account);
        }


    @Test
    @WithMockUser(username = ACCOUNT_EMAIL, roles = "CONFIRMED")
    void testGoToTaskDetailsPageAndThenEditTaskPageAndThenBackToRenovationRecord_StartingFromPage2WithPageSize4_NavigatesToPageTwoOfRenovationRecordDetailsPageSuccessfully() throws Exception {
//        // Create a renovation record
//        RenovationRecord renovationRecord = new RenovationRecord(RENOVATION_NAME, RENOVATION_DESCRIPTION, new ArrayList<>(), account, List.of());
//        renovationRecord.setIsPublic(true);
//        renovationRecordService.save(renovationRecord);

        // Add test public data
        addTestPublicData(account);

        int page = 2;
        int pageSize = 4;

        MvcResult result = mockMvc.perform(get("/taskDetails/" + renovationRecord.getTasks().get(4).getId())
                                                   .param("page", String.valueOf(page))
                                                   .param("pageSize", String.valueOf(pageSize)))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("renovationRecord"))
                .andExpect(model().attribute("page", page))
                .andExpect(model().attribute("pageSize", pageSize))
                .andReturn();

        String content = result.getResponse().getContentAsString();
        assertTrue(content.contains("Edit Task"), "Expected HTML to contain 'Edit Task'");
        assertTrue(content.contains("Back to Renovation"), "Expected HTML to contain 'Back to Renovation'");
    }

}

