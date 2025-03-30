package nz.ac.canterbury.seng302.homehelper.integration.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import net.minidev.json.JSONArray;
import nz.ac.canterbury.seng302.homehelper.controller.AccountController;
import nz.ac.canterbury.seng302.homehelper.controller.RenovationFormController;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.RoomService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
class RenovationFormControllerIntegrationTest {
    @Autowired
    private RenovationFormController demoFormController; // Autowire a real controller

    private MockMvc mockMvc;

    @Autowired
    private RenovationRecordService RenovationRecordService; // Autowire a real service

    @Autowired
    private RenovationRecordRepository renovationRecordRepository; // Mock the repository so we don't actually deal with data storage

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
    void testGetCreateRenovationForm_DefaultValues() throws Exception {
        mockMvc.perform(get("/createRenovationRecord"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("displayName", ""))
                .andExpect(model().attribute("displayRenovationDescription", ""))
                .andExpect(model().attributeExists("errorMessage"));
    }

    @Test
    void testCreateRenovationRecord_ValidInputs_CorrectlyRedirectedAndRecordCreated() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccount("bob@email.com")).thenReturn(account);

        Room room1 = new Room();
        room1.setName("Living Room");
        Room room2 = new Room();
        room2.setName("Bedroom");

        mockMvc.perform(MockMvcRequestBuilders.post("/createRenovationRecord")
                        .param("name", "John")
                        .param("renovationDescription", "Living room renovation")
                        .param("rooms", room1.getName(), room2.getName()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/myRenovations"));

        List<RenovationRecord> renovationRecords = renovationRecordService.getAllRenovationRecords(); // Gets the most recent record
        RenovationRecord capturedFormResult = renovationRecords.get(renovationRecords.size() - 1);
        Assertions.assertEquals("John", capturedFormResult.getName());
        Assertions.assertEquals("Living room renovation", capturedFormResult.getRenovationDescription());
        Assertions.assertEquals(2, capturedFormResult.getRooms().size());
        Assertions.assertEquals("Living Room", capturedFormResult.getRooms().get(0).getName());
        Assertions.assertEquals("Bedroom", capturedFormResult.getRooms().get(1).getName());
    }

    @Test
    void testCreateRenovationRecord_NoRoomsOrDescriptionGiven_CorrectlyRedirectedAndRecordCreated() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccount("bob@email.com")).thenReturn(account);

        mockMvc.perform(MockMvcRequestBuilders.post("/createRenovationRecord")
                        .param("name", "John")
                        .param("renovationDescription", "")
                        .param("rooms", (String) null))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/myRenovations"));

        List<RenovationRecord> renovationRecords = renovationRecordService.getAllRenovationRecords(); // Gets the most recent record
        RenovationRecord capturedFormResult = renovationRecords.get(renovationRecords.size() - 1);
        Assertions.assertEquals("John", capturedFormResult.getName());
        Assertions.assertEquals("", capturedFormResult.getRenovationDescription());
        Assertions.assertEquals(0, capturedFormResult.getRooms().size());
    }

    @Test
    void testCreateRenovationRecord_InvalidInput_NotRedirected() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccount("bob@email.com")).thenReturn(account);

        mockMvc.perform(MockMvcRequestBuilders.post("/createRenovationRecord")
                        .param("name", (String) null)
                        .param("renovationDescription", (String) null)
                        .param("rooms", (String) null))
                .andExpect(status().is4xxClientError())
                .andExpect(redirectedUrl(null));
    }

    @Test
    void testEditRenovationRecord_ValidInputs_UserRedirectedAndAttributesChanged() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccount("bob@email.com")).thenReturn(account);

        RenovationRecord renovationRecord = new RenovationRecord("John", "Living room renovation", List.of(), account, List.of());
        renovationRecordRepository.save(renovationRecord);

        Room room1 = new Room();
        room1.setName("Living Room");
        room1.setRenovationRecord(renovationRecord);
        Room room2 = new Room();
        room2.setName("Bedroom");
        room2.setRenovationRecord(renovationRecord);
        List<Room> roomList = List.of(room1, room2);
        roomService.saveRoomList(roomList);

        List<Room> rooms = (List<Room>) roomRepository.findAll();
        List<String> roomParams = rooms.stream()
                .map(room -> room.getName() + ":" + room.getId())
                .collect(Collectors.toList());
        roomParams.add("Kitchen:null"); // gotta turn each into "roomName:id"

        Long existingRenovationRecordId = renovationRecord.getId();

        mockMvc.perform(post("/editRenovationRecord/{id}/update", existingRenovationRecordId)
                        .param("id", renovationRecord.getId().toString())
                        .param("name", "I Like Integration Tests")
                        .param("renovationDescription", "I do not")
                        .param("rooms", roomParams.get(0), roomParams.get(1), roomParams.get(2))
                        .param("originalName", "John"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/myRenovations"));
        RenovationRecord updatedRenovationRecord = renovationRecordService.getRenovationRecordById(existingRenovationRecordId);
        Assertions.assertEquals("I Like Integration Tests", updatedRenovationRecord.getName());
        Assertions.assertEquals("I do not", updatedRenovationRecord.getRenovationDescription());
        Assertions.assertEquals(3, updatedRenovationRecord.getRooms().size());

        List<String> roomNames = updatedRenovationRecord.getRooms().stream()
                .map(Room::getName)
                .toList();
        Assertions.assertTrue(roomNames.contains("Living Room"));
        Assertions.assertTrue(roomNames.contains("Bedroom"));
        Assertions.assertTrue(roomNames.contains("Kitchen"));
    }

    @Test
    void testEditRenovationRecord_NoChangesMade_UserRedirectedAndAttributesStayTheSame() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccount("bob@email.com")).thenReturn(account);

        RenovationRecord renovationRecord = new RenovationRecord("John", "Living room renovation", List.of(), account, List.of());
        renovationRecordRepository.save(renovationRecord);

        Room room1 = new Room();
        room1.setName("Living Room");
        room1.setRenovationRecord(renovationRecord);
        Room room2 = new Room();
        room2.setName("Bedroom");
        room2.setRenovationRecord(renovationRecord);
        List<Room> roomList = List.of(room1, room2);
        roomService.saveRoomList(roomList);

        List<Room> rooms = (List<Room>) roomRepository.findAll();
        List<String> roomParams = rooms.stream()
                .map(room -> room.getName() + ":" + room.getId())
                .toList();

        Long existingRenovationRecordId = renovationRecord.getId();

        mockMvc.perform(post("/editRenovationRecord/{id}/update", existingRenovationRecordId)
                        .param("id", renovationRecord.getId().toString())
                        .param("name", "John")
                        .param("renovationDescription", "Living room renovation")
                        .param("rooms", roomParams.get(0), roomParams.get(1))
                        .param("originalName", "John"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/myRenovations"));
        RenovationRecord updatedRenovationRecord = renovationRecordService.getRenovationRecordById(existingRenovationRecordId);
        Assertions.assertEquals("John", updatedRenovationRecord.getName());
        Assertions.assertEquals("Living room renovation", updatedRenovationRecord.getRenovationDescription());
        Assertions.assertEquals(2, updatedRenovationRecord.getRooms().size());

        List<String> roomNames = updatedRenovationRecord.getRooms().stream()
                .map(Room::getName)
                .toList();
        Assertions.assertTrue(roomNames.contains("Living Room"));
        Assertions.assertTrue(roomNames.contains("Bedroom"));
    }

    @Test
    void testEditRenovationRecord_RoomsDeleted_UserRedirectedAndRenovationRecordUpdated() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccount("bob@email.com")).thenReturn(account);

        RenovationRecord renovationRecord = new RenovationRecord("John", "Living room renovation", List.of(), account, List.of());
        renovationRecordRepository.save(renovationRecord);

        Room room1 = new Room();
        room1.setName("Living Room");
        room1.setRenovationRecord(renovationRecord);
        Room room2 = new Room();
        room2.setName("Bedroom");
        room2.setRenovationRecord(renovationRecord);
        List<Room> roomList = List.of(room1, room2);
        roomService.saveRoomList(roomList);

        List<Room> rooms = (List<Room>) roomRepository.findAll();
        List<String> roomParams = rooms.stream()
                .map(room -> room.getName() + ":" + room.getId())
                .toList();

        Long existingRenovationRecordId = renovationRecord.getId();

        mockMvc.perform(post("/editRenovationRecord/{id}/update", existingRenovationRecordId)
                        .param("id", renovationRecord.getId().toString())
                        .param("name", "John")
                        .param("renovationDescription", "Living room renovation")
                        .param("rooms", (String) null)
                        .param("originalName", "John"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/myRenovations"));
        RenovationRecord updatedRenovationRecord = renovationRecordService.getRenovationRecordById(existingRenovationRecordId);
        Assertions.assertEquals("John", updatedRenovationRecord.getName());
        Assertions.assertEquals("Living room renovation", updatedRenovationRecord.getRenovationDescription());
        Assertions.assertEquals(0, updatedRenovationRecord.getRooms().size());
    }

    @Test
    void testEditRenovationRecord_InvalidInputs_UserNotRedirected() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccount("bob@email.com")).thenReturn(account);

        RenovationRecord renovationRecord = new RenovationRecord("John", "Living room renovation", List.of(), account, List.of());
        renovationRecordRepository.save(renovationRecord);

        Long existingRenovationRecordId = renovationRecord.getId();

        mockMvc.perform(post("/editRenovationRecord/{id}/update", existingRenovationRecordId)
                        .param("id", renovationRecord.getId().toString())
                        .param("name", (String) null)
                        .param("renovationDescription", (String) null)
                        .param("rooms", (String) null)
                        .param("originalName", "John"))
                .andExpect(status().is4xxClientError())
                .andExpect(redirectedUrl(null));
    }
}
