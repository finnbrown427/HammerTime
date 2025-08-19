package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.RenovationFormController;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import nz.ac.canterbury.seng302.homehelper.service.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;


import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
public class RenovationFormControllerTaskIntegrationTest {
    private MockMvc mockMvc;
    private Account account;
    private RenovationRecord renovationRecord;
    private Long existingRenovationRecordId;
    private Long existingTaskId;
    private List<Long> roomList;

    private static final String VALID_TASK_NAME = "Bathroom tiles";
    private static final String VALID_TASK_NAME2 = "Bathroom floor";
    private static final String INVALID_TASK_NAME = "!@#$%^&*";
    private static final String INVALID_EMOJI_TASK_NAME = "👁️😢😡🥶😓";
    private static final String VALID_TASK_DESCRIPTION = "New tiles in bathroom";
    private static final String VALID_TASK_DESCRIPTION2 = "New roof in bathroom";
    private static final String VALID_EMOJI_TASK_DESCRIPTION = "😛😩🤭🌚🧌️";
    private static final String VALID_TASK_DUE_DATE = "2025-11-10";
    private static final String ACCOUNT_EMAIL = "bob@email.com";
    private static final String ACCOUNT_FNAME = "bob";
    private static final String ACCOUNT_LNAME = "bobson";
    private static final String ACCOUNT_PASSWORD = "password";
    private static final String RENO_NAME = "House";
    private static final String RENO_DESCRIPTION = "Living room renovation";
    private static final String ROOM_NAME1 = "Living Room";
    private static final String ROOM_NAME2 = "Bedroom";
    private static final String DETAILS_TAB = "details";
    private static final String CALENDAR_TAB = "calendar";

    @Autowired
    private RenovationRecordRepository renovationRecordRepository;

    @MockBean
    private AccountService accountService; // Mock the account service

    @Autowired
    private AccountRepository accountRepository;


    @Autowired
    private RenovationRecordService renovationRecordService;
    @Autowired
    private RoomService roomService;
    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private TaskService taskService;

    @Autowired
    private RenovationFormController renovationFormController;

    private static final String USERNAME = "spikyhair";


    // Set up MockMvc manually
    @PostConstruct
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(renovationFormController).build();
    }

    @AfterEach
    void tearDown() {
        renovationRecordRepository.deleteAll();
        roomRepository.deleteAll();
        accountRepository.deleteAll();
    }

    @BeforeEach
    void setUp() {
        account = new Account(ACCOUNT_EMAIL, ACCOUNT_FNAME, ACCOUNT_LNAME, ACCOUNT_PASSWORD, USERNAME);
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn(ACCOUNT_EMAIL);
        Mockito.when(accountService.getAccountByEmail(ACCOUNT_EMAIL)).thenReturn(account);

        renovationRecord = new RenovationRecord(RENO_NAME, RENO_DESCRIPTION, List.of(), account, List.of());
        renovationRecordRepository.save(renovationRecord);

        Room room1 = new Room();
        room1.setName(ROOM_NAME1);
        room1.setRenovationRecord(renovationRecord);
        Room room2 = new Room();
        room2.setName(ROOM_NAME2);
        room2.setRenovationRecord(renovationRecord);
        roomService.saveRoom(room1);
        roomService.saveRoom(room2);
        roomList = List.of(room1.getId(), room2.getId());

        existingRenovationRecordId = renovationRecord.getId();

        Task task = new Task(renovationRecord, VALID_TASK_NAME, VALID_TASK_DESCRIPTION, List.of(room1, room2), LocalDate.of(25, 11, 10));
        taskService.saveTask(task);
        existingTaskId = task.getId();
    }

    @Test
    @WithMockUser(roles = "CONFIRMED")
    void testGetCreateRenovationRecordTask_RenovationExists_CorrectDataDisplayed() throws Exception {
        Mockito.when(accountService.checkRenovationRecordBelongsToUser(account, existingRenovationRecordId))
                .thenReturn(true);

        mockMvc.perform(get("/createRenovationTask/{id}", existingRenovationRecordId))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("rooms"))
                .andExpect(model().attributeExists("renovationRecord"))
                .andExpect(model().attribute("selectedRooms", new ArrayList<>()));
    }

    @Test
    void testCreateRenovationRecordTask_NoDueDateOrRoomsSelected_UserRedirectedAndTaskCreated() throws Exception {
        mockMvc.perform(post("/createRenovationTask/{id}", existingRenovationRecordId)
                        .param("name", VALID_TASK_NAME)
                        .param("taskDescription", VALID_TASK_DESCRIPTION)
                        .param("roomSelection", (String) null)
                        .param("taskDueDate", "")
                        .param("returnTo", DETAILS_TAB))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/" + existingRenovationRecordId + "/renovationDetails?tab=" + DETAILS_TAB + "&isSearching=false"));

        RenovationRecord updatedRenovationRecord = renovationRecordService.getRenovationRecordById(existingRenovationRecordId);
        Long newTaskId = updatedRenovationRecord.getTasks().getLast().getId();
        Task newTask = taskService.getTaskWithRooms(newTaskId);
        Assertions.assertEquals(VALID_TASK_NAME, newTask.getName());
        Assertions.assertEquals(VALID_TASK_DESCRIPTION, newTask.getDescription());
        Assertions.assertNull(newTask.getDate());
        Assertions.assertEquals(0, newTask.getRooms().size());
    }

    @Test
    void testCreateRenovationRecordTask_InvalidInputs_UserNotRedirected() throws Exception { // Or error messages?
        mockMvc.perform(MockMvcRequestBuilders.post("/createRenovationTask/{id}", existingRenovationRecordId)
                        .param("name", (String) null)
                        .param("renovationDescription", (String) null)
                        .param("rooms", (String) null))
                .andExpect(status().is4xxClientError())
                .andExpect(redirectedUrl(null));
    }


    @Test
    void testCreateRenovationRecordTask_AllInputsProvidedAndValid_UserRedirectedAndTaskCreated() throws Exception {
        mockMvc.perform(post("/createRenovationTask/{id}", existingRenovationRecordId)
                        .param("name", VALID_TASK_NAME)
                        .param("taskDescription", VALID_TASK_DESCRIPTION)
                        .param("roomSelection", roomList.get(0).toString(), roomList.get(1).toString())
                        .param("taskDueDate", VALID_TASK_DUE_DATE)
                        .param("returnTo", DETAILS_TAB))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/" + existingRenovationRecordId + "/renovationDetails?tab=" + DETAILS_TAB + "&isSearching=false"));

        RenovationRecord updatedRenovationRecord = renovationRecordService.getRenovationRecordById(existingRenovationRecordId);
        Long newTaskId = updatedRenovationRecord.getTasks().getLast().getId();
        Task newTask = taskService.getTaskWithRooms(newTaskId);
        Assertions.assertEquals(VALID_TASK_NAME, newTask.getName());
        Assertions.assertEquals(VALID_TASK_DESCRIPTION, newTask.getDescription());
        Assertions.assertEquals(VALID_TASK_DUE_DATE, newTask.getDate().toString());
        Assertions.assertEquals(2, newTask.getRooms().size());
    }

    @Test
    void testEditRenovationRecordTask_AllInputsProvidedAndValid_UserRedirectedAndTaskUpdated() throws Exception {
        Task task = new Task(renovationRecord, VALID_TASK_NAME, VALID_TASK_DESCRIPTION, null, null);
        taskService.saveTask(task);
        mockMvc.perform(post("/editRenovationTask/{id}/update", existingTaskId)
                        .param("name", VALID_TASK_NAME2)
                        .param("taskDescription", VALID_TASK_DESCRIPTION2)
                        .param("roomSelection", roomList.get(0).toString(), roomList.get(1).toString())
                        .param("taskDueDate", VALID_TASK_DUE_DATE))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/" + renovationRecord.getId()  + "/renovationDetails" + "?page=" + 0 + "&pageSize=" + 0 + "&isSearching=false"));

        Task updatedTask = taskService.getTaskWithRooms(existingTaskId);
        Assertions.assertEquals(VALID_TASK_NAME2, updatedTask.getName());
        Assertions.assertEquals(VALID_TASK_DESCRIPTION2, updatedTask.getDescription());
        Assertions.assertEquals(VALID_TASK_DUE_DATE, updatedTask.getDate().toString());
        Assertions.assertEquals(2, updatedTask.getRooms().size());
    }

    @Test
    void testEditRenovationRecordTask_NoDueDateOrRoomsSelected_UserRedirectedAndTaskUpdated() throws Exception {
        Long renovationId = renovationRecord.getId();
        mockMvc.perform(post("/editRenovationTask/{id}/update", existingTaskId)
                        .param("name", VALID_TASK_NAME2)
                        .param("taskDescription", VALID_TASK_DESCRIPTION2)
                        .param("roomSelection", (String) null)
                        .param("taskDueDate", ""))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/" + renovationRecord.getId()  + "/renovationDetails" + "?page=" + 0 + "&pageSize=" + 0 + "&isSearching=false"));

        Task updatedTask = taskService.getTaskWithRooms(existingTaskId);
        Assertions.assertEquals(VALID_TASK_NAME2, updatedTask.getName());
        Assertions.assertEquals(VALID_TASK_DESCRIPTION2, updatedTask.getDescription());
        Assertions.assertNull(updatedTask.getDate());
        Assertions.assertEquals(0, updatedTask.getRooms().size());
    }

    @Test
    void testEditRenovationRecordTask_FieldsInvalid_UserNotRedirectedAndTaskNotUpdated() throws Exception {
        mockMvc.perform(post("/editRenovationTask/{id}/update", existingTaskId)
                        .param("name", INVALID_TASK_NAME)
                        .param("renovationDescription", (String) null)
                        .param("rooms", (String) null))
                .andExpect(status().is4xxClientError())
                .andExpect(redirectedUrl(null));

        Task updatedTask = taskService.getTaskWithRooms(existingTaskId);
        Assertions.assertEquals(VALID_TASK_NAME, updatedTask.getName());
        Assertions.assertEquals(VALID_TASK_DESCRIPTION, updatedTask.getDescription());
        Assertions.assertEquals(2, updatedTask.getRooms().size());
    }

    @Test
    void testEditRenovationRecordTask_FieldsEmpty_UserNotRedirectedAndTaskNotUpdated() throws Exception {
        mockMvc.perform(post("/editRenovationTask/{id}/update", existingTaskId)
                        .param("name", (String) null)
                        .param("renovationDescription", (String) null)
                        .param("rooms", (String) null))
                .andExpect(status().is4xxClientError())
                .andExpect(redirectedUrl(null));

        Task updatedTask = taskService.getTaskWithRooms(existingTaskId);
        Assertions.assertEquals(VALID_TASK_NAME, updatedTask.getName());
        Assertions.assertEquals(VALID_TASK_DESCRIPTION, updatedTask.getDescription());
        Assertions.assertEquals(2, updatedTask.getRooms().size());
    }


    @Test
    void testCreateRenovationRecordTask_EmojisInDescription_UserRedirectedAndTaskCreated() throws Exception {
        mockMvc.perform(post("/createRenovationTask/{id}", existingRenovationRecordId)
                        .param("name", VALID_TASK_NAME)
                        .param("taskDescription", VALID_EMOJI_TASK_DESCRIPTION)
                        .param("roomSelection", roomList.get(0).toString(), roomList.get(1).toString())
                        .param("taskDueDate", VALID_TASK_DUE_DATE)
                        .param("returnTo", DETAILS_TAB))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/" + existingRenovationRecordId + "/renovationDetails?tab=" + DETAILS_TAB + "&isSearching=false"));

        RenovationRecord updatedRenovationRecord = renovationRecordService.getRenovationRecordById(existingRenovationRecordId);
        Long newTaskId = updatedRenovationRecord.getTasks().getLast().getId();
        Task newTask = taskService.getTaskWithRooms(newTaskId);
        Assertions.assertEquals(VALID_TASK_NAME, newTask.getName());
        Assertions.assertEquals(VALID_EMOJI_TASK_DESCRIPTION, newTask.getDescription());
        Assertions.assertEquals(VALID_TASK_DUE_DATE, newTask.getDate().toString());
        Assertions.assertEquals(2, newTask.getRooms().size());
    }

    @Test
    void testEditRenovationRecordTask_EmojisInDescription_UserRedirectedAndTaskUpdated() throws Exception {
        Task task = new Task(renovationRecord, VALID_TASK_NAME, VALID_TASK_DESCRIPTION, null, null);
        taskService.saveTask(task);
        mockMvc.perform(post("/editRenovationTask/{id}/update", existingTaskId)
                        .param("name", VALID_TASK_NAME2)
                        .param("taskDescription", VALID_TASK_DESCRIPTION2)
                        .param("roomSelection", roomList.get(0).toString(), roomList.get(1).toString())
                        .param("taskDueDate", VALID_TASK_DUE_DATE))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/" + renovationRecord.getId()  + "/renovationDetails" + "?page=" + 0 + "&pageSize=" + 0 + "&isSearching=false"));

        Task updatedTask = taskService.getTaskWithRooms(existingTaskId);
        Assertions.assertEquals(VALID_TASK_NAME2, updatedTask.getName());
        Assertions.assertEquals(VALID_TASK_DESCRIPTION2, updatedTask.getDescription());
        Assertions.assertEquals(VALID_TASK_DUE_DATE, updatedTask.getDate().toString());
        Assertions.assertEquals(2, updatedTask.getRooms().size());
    }

    @Test
    void testCreateRenovationRecordTask_EmojisInName_UserNotRedirected() throws Exception {
        mockMvc.perform(post("/createRenovationTask/{id}", existingRenovationRecordId)
                        .param("name", INVALID_EMOJI_TASK_NAME)
                        .param("renovationDescription", VALID_TASK_DESCRIPTION)
                        .param("rooms", roomList.get(0).toString(), roomList.get(1).toString())
                        .param("taskDueDate", VALID_TASK_DUE_DATE))
                .andExpect(status().is4xxClientError())
                .andExpect(redirectedUrl(null));
    }

    @Test
    void testEditRenovationRecordTask_EmojisInName_UserNotRedirectedAndTaskNotUpdated() throws Exception {
        mockMvc.perform(post("/editRenovationTask/{id}/update", existingTaskId)
                        .param("name", INVALID_EMOJI_TASK_NAME)
                        .param("renovationDescription", VALID_TASK_DESCRIPTION)
                        .param("rooms", roomList.get(0).toString(), roomList.get(1).toString()))
                .andExpect(status().is4xxClientError())
                .andExpect(redirectedUrl(null));

        Task updatedTask = taskService.getTaskWithRooms(existingTaskId);
        Assertions.assertEquals(VALID_TASK_NAME, updatedTask.getName());
        Assertions.assertEquals(VALID_TASK_DESCRIPTION, updatedTask.getDescription());
        Assertions.assertEquals(2, updatedTask.getRooms().size());
    }

    @Test
    @WithMockUser(roles = "CONFIRMED")
    void testGetCreateRenovationRecordTaskPage_UserComesFromRenovationDetailsPageOnDetailsTab_ReturnToDetailsParameterSetInModelCorrectly() throws Exception {
        Mockito.when(accountService.checkRenovationRecordBelongsToUser(account, existingRenovationRecordId))
                .thenReturn(true);

        mockMvc.perform(get("/createRenovationTask/{id}", existingRenovationRecordId))
                .andExpect(status().isOk())
                .andExpect(model().attribute("returnTo", DETAILS_TAB));
    }

    @Test
    @WithMockUser(roles = "CONFIRMED")
    void testGetCreateRenovationRecordTaskPage_UserComesFromRenovationDetailsPageOnCalendarTab_ReturnToDetailsParameterSetInModelCorrectly() throws Exception {
        Mockito.when(accountService.checkRenovationRecordBelongsToUser(account, existingRenovationRecordId))
                .thenReturn(true);

        mockMvc.perform(get("/createCalendarTask/{id}?date=" + VALID_TASK_DUE_DATE, existingRenovationRecordId))
                .andExpect(status().isOk())
                .andExpect(model().attribute("returnTo", CALENDAR_TAB));
    }

    @Test
    void testCreateRenovationRecordTask_UserCameFromRenovationDetailsPageOnDetailsTab_ReturnToDetailsTab() throws Exception {
        mockMvc.perform(post("/createRenovationTask/{id}", existingRenovationRecordId)
                        .param("name", VALID_TASK_NAME)
                        .param("taskDescription", VALID_TASK_DESCRIPTION)
                        .param("roomSelection", roomList.get(0).toString(), roomList.get(1).toString())
                        .param("taskDueDate", VALID_TASK_DUE_DATE)
                        .param("returnTo", DETAILS_TAB))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/" + existingRenovationRecordId + "/renovationDetails?tab=" + DETAILS_TAB + "&isSearching=false"));
    }

    @Test
    void testCreateRenovationRecordTask_UserCameFromRenovationDetailsPageOnCalendarTab_ReturnToCalendarTab() throws Exception {
        mockMvc.perform(post("/createRenovationTask/{id}", existingRenovationRecordId)
                        .param("name", VALID_TASK_NAME)
                        .param("taskDescription", VALID_TASK_DESCRIPTION)
                        .param("roomSelection", roomList.get(0).toString(), roomList.get(1).toString())
                        .param("taskDueDate", VALID_TASK_DUE_DATE)
                        .param("returnTo", CALENDAR_TAB))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/" + existingRenovationRecordId + "/renovationDetails?tab=" + CALENDAR_TAB + "&date=" + VALID_TASK_DUE_DATE + "&isSearching=false"));
    }

    @Test
    void testCreateRenovationRecordTask_ValidationFormError_UserNotRedirectedAndReturnToTabPersisted() throws Exception {
        mockMvc.perform(post("/createRenovationTask/{id}", existingRenovationRecordId)
                        .param("name", INVALID_TASK_NAME)
                        .param("taskDescription", VALID_TASK_DESCRIPTION)
                        .param("roomSelection", roomList.get(0).toString(), roomList.get(1).toString())
                        .param("taskDueDate", VALID_TASK_DUE_DATE)
                        .param("returnTo", DETAILS_TAB))
                .andExpect(status().is2xxSuccessful())
                .andExpect(model().attributeExists("returnTo"))
                .andExpect(model().attribute("returnTo", DETAILS_TAB));
    }
}