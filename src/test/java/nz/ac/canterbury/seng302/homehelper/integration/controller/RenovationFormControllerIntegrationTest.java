package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.RenovationFormController;
import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.repository.*;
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
    private TagRepository tagRepository;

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
    @Autowired
    private TagService tagService;

    private static final String STREET_ADDRESS = "12 Ilam road";
    private static final String SUBURB = "Redwood";
    private static final String CITY = "Christchurch";
    private static final String COUNTRY = "Mexico";
    private static final String POSTCODE = "12345";

    private static final String STREET_ADDRESS2 = "5 Clyde ave";
    private static final String SUBURB2 = "Brighton";
    private static final String CITY2 = "Wellington";
    private static final String COUNTRY2 = "New zealand ";
    private static final String POSTCODE2 = "4812";
    @Autowired
    private AddressRepository addressRepository;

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
                .andExpect(model().attribute("displayRenovationDescription", ""));
    }

    @Test
    void testCreateRenovationRecord_ValidInputs_CorrectlyRedirectedAndRecordCreated() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        Room room1 = new Room();
        room1.setName("Living Room");
        Room room2 = new Room();
        room2.setName("Bedroom");

        mockMvc.perform(MockMvcRequestBuilders.post("/createRenovationRecord")
                        .param("name", "John")
                        .param("renovationDescription", "Living room renovation")
                        .param("rooms", room1.getName(), room2.getName())
                        .param("streetAddress",STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/myRenovations"));

        List<RenovationRecord> renovationRecords = renovationRecordService.getAllRenovationRecords(); // Gets the most recent record
        RenovationRecord capturedFormResult = renovationRecords.get(renovationRecords.size() - 1);
        Assertions.assertEquals("John", capturedFormResult.getName());
        Assertions.assertEquals("Living room renovation", capturedFormResult.getRenovationDescription());
        Assertions.assertEquals(2, capturedFormResult.getRooms().size());
        Assertions.assertEquals("Living Room", capturedFormResult.getRooms().get(0).getName());
        Assertions.assertEquals("Bedroom", capturedFormResult.getRooms().get(1).getName());

        //Assert Address entity created
        Assertions.assertNotNull(capturedFormResult.getAddress());
    }

    @Test
    void testCreateRenovationRecord_ValidInputsLongDescription_CorrectlyRedirectedAndRecordCreated() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        Room room1 = new Room();
        room1.setName("Living Room");
        Room room2 = new Room();
        room2.setName("Bedroom");

        String longDescription = "";

        mockMvc.perform(MockMvcRequestBuilders.post("/createRenovationRecord")
                        .param("name", "John")
                        .param("renovationDescription", "Living room renovation")
                        .param("rooms", room1.getName(), room2.getName())
                        .param("streetAddress",STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE))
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
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        mockMvc.perform(MockMvcRequestBuilders.post("/createRenovationRecord")
                        .param("name", "John")
                        .param("renovationDescription", "")
                        .param("rooms", (String) null)
                        .param("streetAddress",STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE))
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
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        mockMvc.perform(MockMvcRequestBuilders.post("/createRenovationRecord")
                        .param("name", (String) null)
                        .param("renovationDescription", (String) null)
                        .param("rooms", (String) null)
                        .param("streetAddress",STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE))
                .andExpect(status().is4xxClientError())
                .andExpect(redirectedUrl(null));
    }

    @Test
    void testEditRenovationRecord_ValidInputs_UserRedirectedAndAttributesChanged() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        RenovationRecord renovationRecord = new RenovationRecord("John", "Living room renovation", List.of(), account, List.of());
        Address address = new Address(STREET_ADDRESS2, SUBURB2, CITY2, COUNTRY2, POSTCODE2);
        addressRepository.save(address);
        renovationRecord.setAddress(address);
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
                        .param("originalName", "John")
                        .param("streetAddress",STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/" + existingRenovationRecordId + "/renovationDetails"));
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
        Assertions.assertNotEquals(updatedRenovationRecord.getAddress().getStreetAddress(), address.getStreetAddress());
    }

    @Test
    void testEditRenovationRecord_NoChangesMade_UserRedirectedAndAttributesStayTheSame() throws Exception {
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
                        .param("originalName", "John")
                        .param("streetAddress",STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/" + existingRenovationRecordId + "/renovationDetails"));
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
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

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
                        .param("originalName", "John")
                        .param("streetAddress",STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/" + existingRenovationRecordId + "/renovationDetails"));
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
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        RenovationRecord renovationRecord = new RenovationRecord("John", "Living room renovation", List.of(), account, List.of());
        renovationRecordRepository.save(renovationRecord);

        Long existingRenovationRecordId = renovationRecord.getId();

        mockMvc.perform(post("/editRenovationRecord/{id}/update", existingRenovationRecordId)
                        .param("id", renovationRecord.getId().toString())
                        .param("name", (String) null)
                        .param("renovationDescription", (String) null)
                        .param("rooms", (String) null)
                        .param("originalName", "John")
                        .param("streetAddress",STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY))
                .andExpect(status().is4xxClientError())
                .andExpect(redirectedUrl(null));
    }

    @Test
    void testEditRenovationRecord_NameNotUniqueDueToWhitespace_UserStaysOnEditPage() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        RenovationRecord existingRecord = new RenovationRecord("House", "Original house record", List.of(), account, List.of());
        renovationRecordRepository.save(existingRecord);

        RenovationRecord recordToEdit = new RenovationRecord("House 2", "Some renovation", List.of(), account, List.of());
        renovationRecordRepository.save(recordToEdit);

        Long idToEdit = recordToEdit.getId();

        // Perform POST to try updating to a conflicting name with whitespace
        mockMvc.perform(post("/editRenovationRecord/{id}/update", idToEdit)
                        .param("id", idToEdit.toString())
                        .param("name", "     House  ") // name with whitespace
                        .param("renovationDescription", "Some renovation")
                        .param("rooms", (String) null)
                        .param("originalName", "House 2")
                        .param("streetAddress",STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE))
                .andExpect(status().isOk()) // stays on same page, not redirected
                .andExpect(view().name("editRenovationRecordPage"))
                .andExpect(model().attributeExists("nameError"))
                .andExpect(model().attribute("nameError", "Renovation names must be unique"));

        // Ensure the record was not updated
        RenovationRecord result = renovationRecordService.getRenovationRecordById(idToEdit);
        Assertions.assertEquals("House 2", result.getName()); // should not have changed
        Assertions.assertEquals("Some renovation", result.getRenovationDescription());
    }

    @Test
    void testCreateRenovationRecord_NameNotUniqueDueToWhitespace_UserStaysOnCreatePage() throws Exception {
        Account account = new Account("alice@email.com", "Alice", "Smith", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("alice@email.com");
        Mockito.when(accountService.getAccountByEmail("alice@email.com")).thenReturn(account);

        RenovationRecord existingRecord = new RenovationRecord("Kitchen Remodel", "Original kitchen project", List.of(), account, List.of());
        renovationRecordRepository.save(existingRecord);

        // Perform POST to try creating a new record with a conflicting name with whitespace
        mockMvc.perform(post("/createRenovationRecord")
                        .param("name", "   Kitchen Remodel   ") // name with whitespace
                        .param("renovationDescription", "New kitchen design")
                        .param("rooms", (String) null)
                        .param("streetAddress",STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE))
                .andExpect(status().isOk()) // stays on the same page
                .andExpect(view().name("createRenovationRecordPage"))
                .andExpect(model().attributeExists("nameError"))
                .andExpect(model().attribute("nameError", "Renovation names must be unique"));

        // Ensure the duplicate record was not created
        List<RenovationRecord> allRecords = renovationRecordRepository.findAll();
        long matchingCount = allRecords.stream()
                .filter(r -> r.getName().strip().equalsIgnoreCase("Kitchen Remodel"))
                .count();
        Assertions.assertEquals(1, matchingCount); // Only the original should exist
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

    @Test
    void testUpdateTaskIcon_ValidIconAndTask_UpdatedSuccessfully() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn(account.getEmail());
        Mockito.when(accountService.getAccountByEmail(account.getEmail())).thenReturn(account);

        RenovationRecord renovationRecord = new RenovationRecord("John", "Living room renovation", List.of(), account, List.of());
        renovationRecordRepository.save(renovationRecord);

        Task task = new Task(renovationRecord, "Bathroom tiles", "New tiles in bathroom", null, null);
        taskService.saveTask(task);
        Long existingTaskId = task.getId();

        mockMvc.perform(post("/setTaskIcon")
                        .param("taskId", existingTaskId.toString())
                        .param("iconFilename", "icon.png"))
                .andExpect(status().isOk())
                .andExpect(content().string("Icon set successfully"));

        Task updatedTask = taskService.getTaskById(existingTaskId);
        Assertions.assertEquals("icon.png", updatedTask.getIcon());
    }
}
