package nz.ac.canterbury.seng302.homehelper.integration.controller;

import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser // if authentication is needed
class RenovationTaskPaginationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaskRepository taskRepository;
    @Autowired
    private RenovationRecordRepository renovationRecordRepository;
    @Autowired
    private AccountRepository accountRepository;
    @MockBean
    private AccountService accountService; // Mock the account service
    @Autowired
    private RenovationRecordService renovationRecordService;
    @MockBean
    private TaskService taskService;
    private static final String USERNAME = "spikyhair";
    private static final String TASK_NAME = "Bathroom tiles";
    private static final String TASK_DESCRIPTION = "New tiles in bathroom";


    long testRenovationRecordId;

    @BeforeEach
    void setUp() {
        renovationRecordRepository.deleteAll();
        accountRepository.deleteAll();
        taskRepository.deleteAll();

        Account account = new Account("bob@email.com", "bob", "bobson", "password", USERNAME);
        accountRepository.save(account);

        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        RenovationRecord renovationRecord = new RenovationRecord("John", "Living room renovation", List.of(), account, List.of());
        renovationRecordRepository.save(renovationRecord);

        testRenovationRecordId = renovationRecord.getId();
    }

    @ParameterizedTest
    @CsvSource({
            "1, 4",
            "2, 5",
            "1, 8",
            "3, 6",
            "100, 2",
            "5, 10"
    })
    void testUpdateTask_ValidPaginationPageNumberAndSize_RedirectsToCorrectPage(int page, int pageSize) throws Exception {
        Long testTaskID = 52L;
        Task task = new Task();
        task.setName("Old Name");
        task.setDescription("Old Description");
        task.setId(testTaskID);
        task.setRenovationRecord(renovationRecordService.getRenovationRecordById(testRenovationRecordId));
        taskRepository.save(task);

        given(taskService.getTaskById(testTaskID)).willReturn(task);

        mockMvc.perform(post("/editRenovationTask/" + testTaskID + "/update")
                        .with(csrf())
                        .param("name", TASK_NAME)
                        .param("taskDescription", TASK_DESCRIPTION)
                        .param("roomSelection", (String) null)
                        .param("taskDueDate", "")
                        .param("page", String.valueOf(page))
                        .param("pageSize", String.valueOf(pageSize)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/" + testRenovationRecordId  + "/renovationDetails" + "?page=" + page + "&pageSize=" + pageSize + "&isSearching=false"));
    }

    @ParameterizedTest
    @CsvSource({
            "-1, 4",
            "0, 4",
            "1, -5",
            "1, 0",
            "-1, -5",

    })
    void testUpdateTask_InvalidNegativePaginationValues_SuccessfulRedirection(int page, int pageSize) throws Exception {
        Long taskID = 30L;
        Task task = new Task();
        task.setName("Old Name");
        task.setDescription("Old Description");
        task.setId(taskID);
        task.setRenovationRecord(renovationRecordService.getRenovationRecordById(testRenovationRecordId));
        taskRepository.save(task);

        given(taskService.getTaskById(taskID)).willReturn(task);

        mockMvc.perform(post("/editRenovationTask/" + taskID + "/update")
                        .with(csrf())
                        .param("name", TASK_NAME)
                        .param("taskDescription", TASK_DESCRIPTION)
                        .param("roomSelection", (String) null)
                        .param("taskDueDate", "")
                        .param("page", String.valueOf(page))
                        .param("pageSize", String.valueOf(pageSize)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/" + testRenovationRecordId + "/renovationDetails" + "?page=" + page + "&pageSize=" + pageSize + "&isSearching=false"));
    }

    @Test
    void testTaskUpdateValidationError_EmptyNameAndValidPaginationValues_PreservesPageNumberAndSize() throws Exception {
        Task task = new Task();
        task.setName("Old Name");
        task.setDescription("Old Description");
        task.setId(2L);
        task.setRenovationRecord(renovationRecordService.getRenovationRecordById(testRenovationRecordId));
        taskRepository.save(task);

        given(taskService.getTaskById(2L)).willReturn(task);

        given(taskService.getTaskById(52L)).willReturn(task);
        mockMvc.perform(post("/editRenovationTask/52/update")
                        .with(csrf())
                        .param("name", "")
                        .param("taskDescription", TASK_DESCRIPTION)
                        .param("taskDueDate", "")
                        .param("page", "3")
                        .param("pageSize", "6"))
                .andExpect(status().isOk())
                .andExpect(view().name("editRenovationTaskPage"))
                .andExpect(model().attribute("page", 3))
                .andExpect(model().attribute("pageSize", 6))
                .andExpect(model().attributeExists("nameError"));
    }

    @Test
    void testUpdateTask_InvalidNegativePaginationValues_12122() throws Exception {
        Long taskId = 30L;
        Task task = new Task();
        task.setName("Old Name");
        task.setDescription("Old Description");
        task.setId(taskId);
        task.setRenovationRecord(renovationRecordService.getRenovationRecordById(testRenovationRecordId));
        taskRepository.save(task);

        given(taskService.getTaskById(taskId)).willReturn(task);

        mockMvc.perform(post("/editRenovationTask/" + taskId + "/update")
                        .with(csrf())
                        .param("name", TASK_NAME)
                        .param("taskDescription", TASK_DESCRIPTION)
                        .param("roomSelection", (String) null)
                        .param("taskDueDate", "")
                   )
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/" + testRenovationRecordId  + "/renovationDetails" + "?page=" + 0 + "&pageSize=" + 0 + "&isSearching=false"));    }



}
