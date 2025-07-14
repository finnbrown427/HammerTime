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

    @Test
    @WithMockUser(roles = "CONFIRMED")
    void testGetCreateRenovationRecordTask_RenovationExists_CorrectDataDisplayed() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);

        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        RenovationRecord renovationRecord = new RenovationRecord("John", "Living room renovation", List.of(), account, List.of());
        renovationRecordRepository.save(renovationRecord);

        Long existingRenovationRecordId = renovationRecord.getId();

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
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        RenovationRecord renovationRecord = new RenovationRecord("John", "Living room renovation", List.of(), account, List.of());
        renovationRecordRepository.save(renovationRecord);

        Long existingRenovationRecordId = renovationRecord.getId();
        mockMvc.perform(post("/createRenovationTask/{id}", existingRenovationRecordId)
                        .param("name", "Bathroom tiles")
                        .param("taskDescription", "New tiles in bathroom")
                        .param("roomSelection", (String) null)
                        .param("taskDueDate", ""))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/" + existingRenovationRecordId + "/renovationDetails"));

        RenovationRecord updatedRenovationRecord = renovationRecordService.getRenovationRecordById(existingRenovationRecordId);
        Long newTaskId = updatedRenovationRecord.getTasks().getLast().getId();
        Task newTask = taskService.getTaskWithRooms(newTaskId);
        Assertions.assertEquals("Bathroom tiles", newTask.getName());
        Assertions.assertEquals("New tiles in bathroom", newTask.getDescription());
        Assertions.assertNull(newTask.getDate());
        Assertions.assertEquals(0, newTask.getRooms().size());
    }

    @Test
    void testCreateRenovationRecordTask_InvalidInputs_UserNotRedirected() throws Exception { // Or error messages?
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        RenovationRecord renovationRecord = new RenovationRecord("John", "Living room renovation", List.of(), account, List.of());
        renovationRecordRepository.save(renovationRecord);

        Long existingRenovationRecordId = renovationRecord.getId();
        mockMvc.perform(MockMvcRequestBuilders.post("/createRenovationTask/{id}", existingRenovationRecordId)
                        .param("name", (String) null)
                        .param("renovationDescription", (String) null)
                        .param("rooms", (String) null))
                .andExpect(status().is4xxClientError())
                .andExpect(redirectedUrl(null));
    }


    @Test
    void testCreateRenovationRecordTask_AllInputsProvidedAndValid_UserRedirectedAndTaskCreated() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        RenovationRecord renovationRecord = new RenovationRecord("John", "Living room renovation", List.of(), account, List.of());
        renovationRecordRepository.save(renovationRecord);

        Room room1 = new Room();
        room1.setName("Living Room");
        room1.setRenovationRecord(renovationRecord);
        Room room2 = new Room();
        room2.setName("Bedroom");
        room2.setRenovationRecord(renovationRecord);
        roomService.saveRoom(room1);
        roomService.saveRoom(room2);
        List<Long> roomList = List.of(room1.getId(), room2.getId());

        Long existingRenovationRecordId = renovationRecord.getId();
        mockMvc.perform(post("/createRenovationTask/{id}", existingRenovationRecordId)
                        .param("name", "Bathroom tiles")
                        .param("taskDescription", "New tiles in bathroom")
                        .param("roomSelection", roomList.get(0).toString(), roomList.get(1).toString())
                        .param("taskDueDate", "2025-11-10"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/" + existingRenovationRecordId + "/renovationDetails"));


        RenovationRecord updatedRenovationRecord = renovationRecordService.getRenovationRecordById(existingRenovationRecordId);
        Long newTaskId = updatedRenovationRecord.getTasks().getLast().getId();
        Task newTask = taskService.getTaskWithRooms(newTaskId);
        Assertions.assertEquals("Bathroom tiles", newTask.getName());
        Assertions.assertEquals("New tiles in bathroom", newTask.getDescription());
        Assertions.assertEquals("2025-11-10", newTask.getDate().toString());
        Assertions.assertEquals(2, newTask.getRooms().size());
    }

    @Test
    void testEditRenovationRecordTask_AllInputsProvidedAndValid_UserRedirectedAndTaskUpdated() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        RenovationRecord renovationRecord = new RenovationRecord("John", "Living room renovation", List.of(), account, List.of());
        renovationRecordRepository.save(renovationRecord);

        Room room1 = new Room();
        room1.setName("Living Room");
        room1.setRenovationRecord(renovationRecord);
        Room room2 = new Room();
        room2.setName("Bedroom");
        room2.setRenovationRecord(renovationRecord);
        roomService.saveRoom(room1);
        roomService.saveRoom(room2);
        List<Long> roomList = List.of(room1.getId(), room2.getId());

        Task task = new Task(renovationRecord, "Bathroom tiles", "New tiles in bathroom", null, null);
        taskService.saveTask(task);
        Long existingTaskId = task.getId();
        mockMvc.perform(post("/editRenovationTask/{id}/update", existingTaskId)
                        .param("name", "Bathroom floor")
                        .param("taskDescription", "New roof in bathroom")
                        .param("roomSelection", roomList.get(0).toString(), roomList.get(1).toString())
                        .param("taskDueDate", "2025-11-10"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/" + renovationRecord.getId() + "/renovationDetails?page=0&pageSize=0"));

        Task updatedTask = taskService.getTaskWithRooms(existingTaskId);
        Assertions.assertEquals("Bathroom floor", updatedTask.getName());
        Assertions.assertEquals("New roof in bathroom", updatedTask.getDescription());
        Assertions.assertEquals("2025-11-10", updatedTask.getDate().toString());
        Assertions.assertEquals(2, updatedTask.getRooms().size());
    }

    @Test
    void testEditRenovationRecordTask_NoDueDateOrRoomsSelected_UserRedirectedAndTaskUpdated() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        RenovationRecord renovationRecord = new RenovationRecord("John", "Living room renovation", List.of(), account, List.of());
        renovationRecordRepository.save(renovationRecord);

        Room room1 = new Room();
        room1.setName("Living Room");
        room1.setRenovationRecord(renovationRecord);
        Room room2 = new Room();
        room2.setName("Bedroom");
        room2.setRenovationRecord(renovationRecord);
        roomService.saveRoom(room1);
        roomService.saveRoom(room2);
        List<Long> roomList = List.of(room1.getId(), room2.getId());

        Task task = new Task(renovationRecord, "Bathroom tiles", "New tiles in bathroom", List.of(room1,room2), LocalDate.of(25,11,10));
        taskService.saveTask(task);
        Long renovationId = renovationRecord.getId();
        Long existingTaskId = task.getId();
        mockMvc.perform(post("/editRenovationTask/{id}/update", existingTaskId)
                        .param("name", "Bathroom floor")
                        .param("taskDescription", "New roof in bathroom")
                        .param("roomSelection", (String) null)
                        .param("taskDueDate", ""))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/" + renovationId + "/renovationDetails?page=0&pageSize=0"));

        Task updatedTask = taskService.getTaskWithRooms(existingTaskId);
        Assertions.assertEquals("Bathroom floor", updatedTask.getName());
        Assertions.assertEquals("New roof in bathroom", updatedTask.getDescription());
        Assertions.assertNull(updatedTask.getDate());
        Assertions.assertEquals(0, updatedTask.getRooms().size());
    }

    @Test
    void testEditRenovationRecordTask_FieldsInvalid_UserNotRedirectedAndTaskNotUpdated() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        RenovationRecord renovationRecord = new RenovationRecord("John", "Living room renovation", List.of(), account, List.of());
        renovationRecordRepository.save(renovationRecord);

        Room room1 = new Room();
        room1.setName("Living Room");
        room1.setRenovationRecord(renovationRecord);
        Room room2 = new Room();
        room2.setName("Bedroom");
        room2.setRenovationRecord(renovationRecord);
        roomService.saveRoom(room1);
        roomService.saveRoom(room2);
        List<Long> roomList = List.of(room1.getId(), room2.getId());

        Task task = new Task(renovationRecord, "Bathroom tiles", "New tiles in bathroom", List.of(room1,room2), LocalDate.of(25,11,10));
        taskService.saveTask(task);
        Long existingTaskId = task.getId();
        mockMvc.perform(post("/editRenovationTask/{id}/update", existingTaskId)
                        .param("name", "!")
                        .param("renovationDescription", (String) null)
                        .param("rooms", (String) null))
                .andExpect(status().is4xxClientError())
                .andExpect(redirectedUrl(null));

        Task updatedTask = taskService.getTaskWithRooms(existingTaskId);
        Assertions.assertEquals("Bathroom tiles", updatedTask.getName());
        Assertions.assertEquals("New tiles in bathroom", updatedTask.getDescription());
        Assertions.assertEquals(2, updatedTask.getRooms().size());
    }

    @Test
    void testEditRenovationRecordTask_FieldsEmpty_UserNotRedirectedAndTaskNotUpdated() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        RenovationRecord renovationRecord = new RenovationRecord("John", "Living room renovation", List.of(), account, List.of());
        renovationRecordRepository.save(renovationRecord);

        Room room1 = new Room();
        room1.setName("Living Room");
        room1.setRenovationRecord(renovationRecord);
        Room room2 = new Room();
        room2.setName("Bedroom");
        room2.setRenovationRecord(renovationRecord);
        roomService.saveRoom(room1);
        roomService.saveRoom(room2);
        List<Long> roomList = List.of(room1.getId(), room2.getId());

        Task task = new Task(renovationRecord, "Bathroom tiles", "New tiles in bathroom", List.of(room1,room2), LocalDate.of(25,11,10));
        taskService.saveTask(task);
        Long existingTaskId = task.getId();
        mockMvc.perform(post("/editRenovationTask/{id}/update", existingTaskId)
                        .param("name", (String) null)
                        .param("renovationDescription", (String) null)
                        .param("rooms", (String) null))
                .andExpect(status().is4xxClientError())
                .andExpect(redirectedUrl(null));

        Task updatedTask = taskService.getTaskWithRooms(existingTaskId);
        Assertions.assertEquals("Bathroom tiles", updatedTask.getName());
        Assertions.assertEquals("New tiles in bathroom", updatedTask.getDescription());
        Assertions.assertEquals(2, updatedTask.getRooms().size());
    }

}
