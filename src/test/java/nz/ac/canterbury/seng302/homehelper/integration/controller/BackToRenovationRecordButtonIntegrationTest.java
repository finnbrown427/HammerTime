package nz.ac.canterbury.seng302.homehelper.integration.controller;

import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.TaskService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser
class BackToRenovationRecordButtonIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RenovationRecordService renovationRecordService;

    @Autowired
    private RenovationRecordRepository renovationRecordRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private TaskService taskService;


    private static final String ACCOUNT_EMAIL = "bob@email.com";
    private static final String ACCOUNT_FNAME = "bob";
    private static final String ACCOUNT_LNAME = "bobson";
    private static final String ACCOUNT_PASSWORD = "P4$$word";
    private static final String USERNAME = "spikyhair";
    private Account account;
    long testRenovationRecordId;

    @AfterEach
    void tearDown() {
        renovationRecordRepository.deleteAll();
        accountRepository.deleteAll();
    }

    @BeforeEach
    void setUp() {
        renovationRecordRepository.deleteAll();
        accountRepository.deleteAll();
        taskRepository.deleteAll();
        account = new Account(ACCOUNT_EMAIL, ACCOUNT_FNAME, ACCOUNT_LNAME, ACCOUNT_PASSWORD, USERNAME);
        accountRepository.save(account);
        RenovationRecord renovationRecord = new RenovationRecord("Public Renovation", "Renovation Record Description Goes Here", new ArrayList<>(), account, List.of());
        testRenovationRecordId = renovationRecordService.addRenovationRecord(renovationRecord);
        List<String> taskDescriptions = Arrays.asList("do stuff", "get into it", "fix that lightbulb", "how many engineers does it take to write an integration test?", "I love Seng302");
        List<String> taskNames = Arrays.asList("paint bathroom", "buy paint", "order supplies", "buy ladder");
        Random random = new Random();


        List<Task> tasks = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            Task task = new Task(renovationRecord, taskNames.get(random.nextInt(taskNames.size())), taskDescriptions.get(random.nextInt(taskDescriptions.size())), List.of(), LocalDate.now().plusDays(1));
            tasks.add(task);
            taskService.saveTask(task);
        }
        renovationRecord.setTasks(tasks);
        renovationRecordRepository.save(renovationRecord);
        account.setRenovationRecords(List.of(renovationRecord));
    }

    @Transactional
    @ParameterizedTest
    @WithMockUser(username = ACCOUNT_EMAIL, roles = "CONFIRMED")
    @CsvSource({
            "2, 4",
            "1, 6",
            "4, 5",
            "1, 10",
    })
    void testGoToTaskDetailsPageAndThenEditTaskPageAndThenBackToRenovationRecord_UsingSeveralPageAndPageSizeInputs_NavigatesToPageDisplayingTheChosenTaskOfRenovationRecordDetailsPageSuccessfully(int page, int pageSize) throws Exception {

        Task task = account.getRenovationRecords().get(0).getTasks().get((page * pageSize) - 1);
        Long taskId = task.getId();

        //navigate to task details page
        MvcResult result = mockMvc.perform(get("/taskDetails/" + taskId)
                        .with(csrf())
                        .param("page", String.valueOf(page))
                        .param("pageSize", String.valueOf(pageSize)))
                .andExpect(status().is2xxSuccessful())
                .andExpect(model().attributeExists("renovationRecord"))
                .andExpect(model().attribute("page", page))
                .andExpect(model().attribute("pageSize", pageSize))
                .andReturn();


        String content = result.getResponse().getContentAsString();
        assertTrue(content.contains("Edit Task"), "Expected HTML to contain 'Edit Task'");
        assertTrue(content.contains("Back to Renovation"), "Expected HTML to contain 'Back to Renovation'");

        //navigate to edit task page
        result = mockMvc.perform(get("/editRenovationTask/" + taskId + "?page=" + page + "&pageSize=" + pageSize + "&returnTo=taskDetails"))

                .andExpect(status().is2xxSuccessful())
                .andExpect(model().attribute("page", page))
                .andExpect(model().attribute("pageSize", pageSize))
                .andReturn();

        content = result.getResponse().getContentAsString();
        assertTrue(content.contains("Edit Renovation Task"), "Expected HTML to contain 'Edit Renovation Task'");
        assertTrue(content.contains("Cancel"), "Expected HTML to contain 'Cancel'");

        //navigate back to task details page
        result = mockMvc.perform(get("/taskDetails/" + taskId + "?page=" + page + "&pageSize=" + pageSize))
                .andExpect(status().is2xxSuccessful())
                .andExpect(model().attribute("page", page))
                .andExpect(model().attribute("pageSize", pageSize))
                .andReturn();


        content = result.getResponse().getContentAsString();
        assertTrue(content.contains("Edit Task"), "Expected HTML to contain 'Edit Task'");
        assertTrue(content.contains("Back to Renovation"), "Expected HTML to contain 'Back to Renovation'");

        //navigate back to renovation record
        result = mockMvc.perform(get("/" + testRenovationRecordId + "/renovationDetails?page=" + page + "&pageSize=" + pageSize))
                .andExpect(status().is2xxSuccessful())
                .andExpect(model().attribute("page", page))
                .andExpect(model().attribute("pageSize", pageSize))
                .andReturn();

        content = result.getResponse().getContentAsString();
        assertTrue(content.contains(task.getName()), "Expected HTML to contain " + task.getName());
        assertTrue(content.contains(task.getDescription()), "Expected HTML to contain " + task.getDescription());
    }

    @Transactional
    @ParameterizedTest
    @WithMockUser(username = ACCOUNT_EMAIL, roles = "CONFIRMED")
    @CsvSource({
            "-1, -4",
            "-10, -5",
            "-5, -10",
            "-7, -1",
    })
    void testGoBackToRenovationRecord_UsingInvalidPageAndPageSizeValues_NavigatesToDefaultPage(int page, int pageSize) throws Exception {
        int defaultPage = 1;
        int defaultPageSize = 9;
        //navigate to renovation record
        mockMvc.perform(get("/" + testRenovationRecordId + "/renovationDetails?page=" + page + "&pageSize=" + pageSize))
                .andExpect(status().is2xxSuccessful())
                .andExpect(model().attribute("page", defaultPage))
                .andExpect(model().attribute("pageSize", defaultPageSize))
                .andReturn();
    }

    @Test
    @WithMockUser(username = ACCOUNT_EMAIL, roles = "CONFIRMED")
    void testGoToTaskDetailsPage_PageAndPageSizeParametersAreProvided_ParametersCorrectlyAddedToModel() throws Exception {
        int page = 1;
        int pageSize = 10;

        Task task = account.getRenovationRecords().get(0).getTasks().get((page * pageSize) - 1);
        Long taskId = task.getId();

        mockMvc.perform(get("/taskDetails/" + taskId)
                        .with(csrf())
                        .param("page", String.valueOf(page))
                        .param("pageSize", String.valueOf(pageSize)))
                .andExpect(status().is2xxSuccessful())
                .andExpect(model().attributeExists("renovationRecord"))
                .andExpect(model().attribute("page", page))
                .andExpect(model().attribute("pageSize", pageSize))
                .andReturn();
    }

    @Test
    @WithMockUser(username = ACCOUNT_EMAIL, roles = "CONFIRMED")
    void testGoToTaskDetailsPage_PageAndPageSizeParametersAreNotProvided_DefaultValuesUsed() throws Exception {
        int page = 1;
        int pageSize = 10;

        Task task = account.getRenovationRecords().get(0).getTasks().get((page * pageSize) - 1);
        Long taskId = task.getId();

        int defaultPage = 0;
        int defaultPageSize = 0;

        mockMvc.perform(get("/taskDetails/" + taskId)
                        .with(csrf()))
                .andExpect(status().is2xxSuccessful())
                .andExpect(model().attributeExists("renovationRecord"))
                .andExpect(model().attribute("page", defaultPage))
                .andExpect(model().attribute("pageSize", defaultPageSize))
                .andReturn();
    }

    @Transactional
    @ParameterizedTest
    @WithMockUser(username = ACCOUNT_EMAIL, roles = "CONFIRMED")
    @CsvSource({
            "1, 2",
            "3, 4",
            "3, 6",
            "1, 10",
    })
    void testGoToTaskDetailsPageThenEditTaskPageAndThenBackToRenovationRecord_PageAndPageSizeParametersAreProvided_ParametersArePersistedThroughoutAndBackToRenovationRecordLinkIsCorrect(int page, int pageSize) throws Exception {
        Task task = account.getRenovationRecords().get(0).getTasks().get((page * pageSize) - 1);
        Long taskId = task.getId();

        //navigate to task details page
        mockMvc.perform(get("/taskDetails/" + taskId)
                        .with(csrf())
                        .param("page", String.valueOf(page))
                        .param("pageSize", String.valueOf(pageSize)))
                .andExpect(status().is2xxSuccessful())
                .andExpect(model().attributeExists("renovationRecord"))
                .andExpect(model().attribute("page", page))
                .andExpect(model().attribute("pageSize", pageSize))
                .andReturn();

        //navigate to edit task page
        mockMvc.perform(get("/editRenovationTask/" + taskId + "?page=" + page + "&pageSize=" + pageSize + "&returnTo=taskDetails"))
                .andExpect(status().is2xxSuccessful())
                .andExpect(model().attribute("page", page))
                .andExpect(model().attribute("pageSize", pageSize))
                .andReturn();

        //navigate back to task details page
        MvcResult result = mockMvc.perform(get("/taskDetails/" + taskId + "?page=" + page + "&pageSize=" + pageSize))
                .andExpect(status().is2xxSuccessful())
                .andExpect(model().attribute("page", page))
                .andExpect(model().attribute("pageSize", pageSize))
                .andReturn();

        String content = result.getResponse().getContentAsString();
        String expected = "<a href=\"../" + task.getRenovationRecord().getId()
                + "/renovationDetails?page=" + page
                + "&amp;pageSize=" + pageSize
                + "&amp;returnTo=&amp;date=" + task.getDate()
                + "\" class=\"btn back-button\">";

        System.out.println("Expected HREF: " + expected );

        assertTrue(content.contains(expected));
    }
}

