package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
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
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
public class RenovationFormControllerDescriptionIntegrationTest {

    private MockMvc mockMvc;

    @Autowired
    private RenovationRecordRepository renovationRecordRepository; // Mock the repository so we don't actually deal with data storage

    @MockBean
    private AccountService accountService; // Mock the account service

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private RoomService roomService;

    @Autowired
    private RenovationRecordService renovationRecordService;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private RenovationFormController renovationFormController;

    private static final int MAX_DESCRIPTION_LENGTH = 512;
    private static final String STREET_ADDRESS = "12 Ilam road";
    private static final String SUBURB = "Redwood";
    private static final String CITY = "Christchurch";
    private static final String COUNTRY = "NZ";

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
    void testCreateRenovationRecord_InvalidInputLongDescription_RecordNotCreatedAndErrorRaisedToModel() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        Room room1 = new Room();
        room1.setName("Living Room");
        Room room2 = new Room();
        room2.setName("Bedroom");

        String invalidlongDescription = "a".repeat(MAX_DESCRIPTION_LENGTH + 100);

        mockMvc.perform(MockMvcRequestBuilders.post("/createRenovationRecord")
                                .param("name", "John")
                                .param("renovationDescription", invalidlongDescription)
                                .param("rooms", room1.getName(), room2.getName())
                                .param("streetAddress", STREET_ADDRESS)
                                .param("suburb", SUBURB)
                                .param("city", CITY))
                        .param("name", "John")
                        .param("renovationDescription", invalidlongDescription)
                        .param("rooms", room1.getName(), room2.getName())
                        .param("streetAddress", STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("country", COUNTRY))
                .andExpect(view().name("createRenovationRecordPage"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("descriptionError", "Renovation record description must be 512 " +
                        "characters or less"));

        List<RenovationRecord> renovationRecords = renovationRecordService.getAllRenovationRecords();
        Assertions.assertTrue(renovationRecords.isEmpty());
    }

    @Test
    void testCreateRenovationRecord_ValidInputsDescriptionAtMaxLength_CorrectlyRedirectedAndRecordCreated() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        Room room1 = new Room();
        room1.setName("Living Room");
        Room room2 = new Room();
        room2.setName("Bedroom");

        String validLongDescription = "a".repeat(MAX_DESCRIPTION_LENGTH);

        mockMvc.perform(MockMvcRequestBuilders.post("/createRenovationRecord")
                                .param("name", "John")
                                .param("renovationDescription", validLongDescription)
                                .param("rooms", room1.getName(), room2.getName())
                                .param("streetAddress", STREET_ADDRESS)
                                .param("suburb", SUBURB)
                                .param("city", CITY))
                        .param("name", "John")
                        .param("renovationDescription", validLongDescription)
                        .param("rooms", room1.getName(), room2.getName()).param("streetAddress",STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("country", COUNTRY))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/myRenovations"));

        List<RenovationRecord> renovationRecords = renovationRecordService.getAllRenovationRecords(); // Gets the
        // most recent record
        RenovationRecord capturedFormResult = renovationRecords.get(renovationRecords.size() - 1);
        Assertions.assertEquals("John", capturedFormResult.getName());
        Assertions.assertEquals(validLongDescription, capturedFormResult.getRenovationDescription());
        Assertions.assertEquals(2, capturedFormResult.getRooms().size());
        Assertions.assertEquals("Living Room", capturedFormResult.getRooms().get(0).getName());
        Assertions.assertEquals("Bedroom", capturedFormResult.getRooms().get(1).getName());
    }

    @Test
    void testCreateRenovationRecord_ValidInputsDescriptionSpacesAtMaxLength_CorrectlyRedirectedAndRecordCreatedWithDescriptionTrimmed() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        Room room1 = new Room();
        room1.setName("Living Room");
        Room room2 = new Room();
        room2.setName("Bedroom");

        String validLongDescription = " ".repeat(MAX_DESCRIPTION_LENGTH);

        mockMvc.perform(MockMvcRequestBuilders.post("/createRenovationRecord")
                                .param("name", "John")
                                .param("renovationDescription", validLongDescription)
                                .param("rooms", room1.getName(), room2.getName())
                                .param("streetAddress", STREET_ADDRESS)
                                .param("suburb", SUBURB)
                                .param("city", CITY))
                        .param("name", "John")
                        .param("renovationDescription", validLongDescription)
                        .param("rooms", room1.getName(), room2.getName())
                        .param("streetAddress",STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("country", COUNTRY))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/myRenovations"));

        List<RenovationRecord> renovationRecords = renovationRecordService.getAllRenovationRecords(); // Gets the
        // most recent record
        RenovationRecord capturedFormResult = renovationRecords.get(renovationRecords.size() - 1);
        Assertions.assertEquals("John", capturedFormResult.getName());
        Assertions.assertEquals("", capturedFormResult.getRenovationDescription());
        Assertions.assertEquals(2, capturedFormResult.getRooms().size());
        Assertions.assertEquals("Living Room", capturedFormResult.getRooms().get(0).getName());
        Assertions.assertEquals("Bedroom", capturedFormResult.getRooms().get(1).getName());
    }

    @Test
    void testCreateRenovationRecord_ValidInputsDescriptionSpacesGreaterThanMaxLength_RecordCreaterUserRedirectedAndDescriptionTrimmed() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        Room room1 = new Room();
        room1.setName("Living Room");
        Room room2 = new Room();
        room2.setName("Bedroom");

        String validLongDescription = " ".repeat(MAX_DESCRIPTION_LENGTH + 1);

        mockMvc.perform(MockMvcRequestBuilders.post("/createRenovationRecord")
                            .param("name", "John")
                            .param("renovationDescription", validLongDescription)
                            .param("rooms", room1.getName(), room2.getName())
                            .param("streetAddress", STREET_ADDRESS)
                            .param("suburb", SUBURB)
                            .param("city", CITY)
                            .param("country", COUNTRY))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/myRenovations"));

        List<RenovationRecord> renovationRecords = renovationRecordService.getAllRenovationRecords(); // Gets the
        // most recent record
        RenovationRecord capturedFormResult = renovationRecords.get(renovationRecords.size() - 1);
        Assertions.assertEquals("John", capturedFormResult.getName());
        Assertions.assertEquals("", capturedFormResult.getRenovationDescription());
        Assertions.assertEquals(2, capturedFormResult.getRooms().size());
        Assertions.assertEquals("Living Room", capturedFormResult.getRooms().get(0).getName());
        Assertions.assertEquals("Bedroom", capturedFormResult.getRooms().get(1).getName());
    }

    @Test
    void testCreateRenovationRecord_ValidInputsDescriptionSpacesAtTheStart_RecordCreaterUserRedirectedAndDescriptionTrimmed() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        Room room1 = new Room();
        room1.setName("Living Room");
        Room room2 = new Room();
        room2.setName("Bedroom");

        String validSpacesAtStartDescription = " ".repeat(MAX_DESCRIPTION_LENGTH / 2);
        validSpacesAtStartDescription = validSpacesAtStartDescription + "Renovation description with spaces at the " +
                "start";

        mockMvc.perform(MockMvcRequestBuilders.post("/createRenovationRecord")
                        .param("name", "John")
                        .param("renovationDescription", validSpacesAtStartDescription)
                        .param("rooms", room1.getName(), room2.getName())
                        .param("streetAddress",STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/myRenovations"));

        List<RenovationRecord> renovationRecords = renovationRecordService.getAllRenovationRecords(); // Gets the
        // most recent record
        RenovationRecord capturedFormResult = renovationRecords.get(renovationRecords.size() - 1);
        Assertions.assertEquals("John", capturedFormResult.getName());
        Assertions.assertEquals("Renovation description with spaces at the start",
                                capturedFormResult.getRenovationDescription());
        Assertions.assertEquals(2, capturedFormResult.getRooms().size());
        Assertions.assertEquals("Living Room", capturedFormResult.getRooms().get(0).getName());
        Assertions.assertEquals("Bedroom", capturedFormResult.getRooms().get(1).getName());
    }

    @Test
    void testCreateRenovationRecord_ValidInputsDescriptionSpacesAtTheEnd_RecordCreaterUserRedirectedAndDescriptionTrimmed() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        Room room1 = new Room();
        room1.setName("Living Room");
        Room room2 = new Room();
        room2.setName("Bedroom");

        String validSpacesAtEndDescription = "Renovation description with spaces at the end" +
                " ".repeat(MAX_DESCRIPTION_LENGTH / 2);

        mockMvc.perform(MockMvcRequestBuilders.post("/createRenovationRecord")
                        .param("name", "John")
                        .param("renovationDescription", validSpacesAtEndDescription)
                        .param("rooms", room1.getName(), room2.getName())
                        .param("streetAddress",STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/myRenovations"));

        List<RenovationRecord> renovationRecords = renovationRecordService.getAllRenovationRecords(); // Gets the
        // most recent record
        RenovationRecord capturedFormResult = renovationRecords.get(renovationRecords.size() - 1);
        Assertions.assertEquals("John", capturedFormResult.getName());
        Assertions.assertEquals("Renovation description with spaces at the end",
                                capturedFormResult.getRenovationDescription());
        Assertions.assertEquals(2, capturedFormResult.getRooms().size());
        Assertions.assertEquals("Living Room", capturedFormResult.getRooms().get(0).getName());
        Assertions.assertEquals("Bedroom", capturedFormResult.getRooms().get(1).getName());
    }

    @Test
    void testEditRenovationRecord_InvalidInputLongDescription_RecordNotUpdatedAndErrorRaisedToModel() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        RenovationRecord renovationRecord = new RenovationRecord("John", "Living room renovation", List.of(), account
                , List.of());
        renovationRecordRepository.save(renovationRecord);
        String oldDescription = renovationRecord.getRenovationDescription();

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

        String invalidlongDescription = "a".repeat(MAX_DESCRIPTION_LENGTH + 100);


        mockMvc.perform(post("/editRenovationRecord/{id}/update", existingRenovationRecordId)
                        .param("id", renovationRecord.getId().toString())
                        .param("name", "John")
                        .param("renovationDescription", invalidlongDescription)
                        .param("rooms", roomParams.get(0), roomParams.get(1))
                        .param("originalName", "John")
                        .param("streetAddress",STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY))
                .andExpect(view().name("editRenovationRecordPage"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("descriptionError", "Renovation record description must be 512 " +
                        "characters or less"));

        List<RenovationRecord> renovationRecords = renovationRecordService.getAllRenovationRecords();

        // Verify all details remain, description is not updated
        RenovationRecord capturedFormResult = renovationRecords.get(renovationRecords.size() - 1);
        Assertions.assertEquals("John", capturedFormResult.getName());
        Assertions.assertEquals(oldDescription, capturedFormResult.getRenovationDescription());
        Assertions.assertEquals(2, capturedFormResult.getRooms().size());
        Assertions.assertEquals("Living Room", capturedFormResult.getRooms().get(0).getName());
        Assertions.assertEquals("Bedroom", capturedFormResult.getRooms().get(1).getName());
    }

    @Test
    void testEditRenovationRecord_ValidInputsDescriptionAtMaxLength_CorrectlyRedirectedAndRecordUpdated() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        RenovationRecord renovationRecord = new RenovationRecord("John", "Living room renovation", List.of(), account
                , List.of());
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

        String validLongDescription = "a".repeat(MAX_DESCRIPTION_LENGTH);


        mockMvc.perform(post("/editRenovationRecord/{id}/update", existingRenovationRecordId)
                        .param("id", renovationRecord.getId().toString())
                        .param("name", "John")
                        .param("renovationDescription", validLongDescription)
                        .param("rooms", roomParams.get(0), roomParams.get(1))
                        .param("originalName", "John")
                        .param("streetAddress",STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY))
                .andExpect(view().name("redirect:/{id}/renovationDetails"))
                .andExpect(status().is3xxRedirection());

        List<RenovationRecord> renovationRecords = renovationRecordService.getAllRenovationRecords(); // Gets the
        // most recent record
        RenovationRecord capturedFormResult = renovationRecords.get(renovationRecords.size() - 1);
        Assertions.assertEquals("John", capturedFormResult.getName());
        Assertions.assertEquals(validLongDescription, capturedFormResult.getRenovationDescription());
        Assertions.assertEquals(2, capturedFormResult.getRooms().size());
        Assertions.assertEquals("Living Room", capturedFormResult.getRooms().get(0).getName());
        Assertions.assertEquals("Bedroom", capturedFormResult.getRooms().get(1).getName());
    }

    @Test
    void testEditRenovationRecord_ValidInputsDescriptionSpacesAtMaxLength_CorrectlyRedirectedAndRecordUpdatedWithDescriptionTrimmed() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        RenovationRecord renovationRecord = new RenovationRecord("John", "Living room renovation", List.of(), account
                , List.of());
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

        String validLongDescription = " ".repeat(MAX_DESCRIPTION_LENGTH);

        mockMvc.perform(post("/editRenovationRecord/{id}/update", existingRenovationRecordId)
                        .param("id", renovationRecord.getId().toString())
                        .param("name", "John")
                        .param("renovationDescription", validLongDescription)
                        .param("rooms", roomParams.get(0), roomParams.get(1))
                        .param("originalName", "John")
                        .param("streetAddress",STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY))
                .andExpect(view().name("redirect:/{id}/renovationDetails"))
                .andExpect(status().is3xxRedirection());

        List<RenovationRecord> renovationRecords = renovationRecordService.getAllRenovationRecords(); // Gets the
        // most recent record
        RenovationRecord capturedFormResult = renovationRecords.get(renovationRecords.size() - 1);
        Assertions.assertEquals("John", capturedFormResult.getName());
        Assertions.assertEquals("", capturedFormResult.getRenovationDescription());
        Assertions.assertEquals(2, capturedFormResult.getRooms().size());
        Assertions.assertEquals("Living Room", capturedFormResult.getRooms().get(0).getName());
        Assertions.assertEquals("Bedroom", capturedFormResult.getRooms().get(1).getName());
    }

    @Test
    void testEditRenovationRecord_ValidInputsDescriptionSpacesGreaterThanMaxLength_RecordUpdatedUserRedirectedAndDescriptionTrimmed() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        RenovationRecord renovationRecord = new RenovationRecord("John", "Living room renovation", List.of(), account
                , List.of());
        renovationRecordRepository.save(renovationRecord);
        String oldDescription = renovationRecord.getRenovationDescription();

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

        String validLongDescription = " ".repeat(MAX_DESCRIPTION_LENGTH + 1);

        mockMvc.perform(post("/editRenovationRecord/{id}/update", existingRenovationRecordId)
                        .param("id", renovationRecord.getId().toString())
                        .param("name", "John")
                        .param("renovationDescription", validLongDescription)
                        .param("rooms", roomParams.get(0), roomParams.get(1))
                        .param("originalName", "John")
                        .param("streetAddress",STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY))
                .andExpect(view().name("redirect:/{id}/renovationDetails"))
                .andExpect(status().is3xxRedirection());

        List<RenovationRecord> renovationRecords = renovationRecordService.getAllRenovationRecords(); // Gets the
        // most recent record
        RenovationRecord capturedFormResult = renovationRecords.get(renovationRecords.size() - 1);
        Assertions.assertEquals("John", capturedFormResult.getName());
        Assertions.assertEquals("", capturedFormResult.getRenovationDescription());
        Assertions.assertEquals(2, capturedFormResult.getRooms().size());
        Assertions.assertEquals("Living Room", capturedFormResult.getRooms().get(0).getName());
        Assertions.assertEquals("Bedroom", capturedFormResult.getRooms().get(1).getName());
    }

    @Test
    void testEditRenovationRecord_ValidInputsDescriptionSpacesAtTheStart_RecordUpdatedUserRedirectedAndDescriptionTrimmed() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        RenovationRecord renovationRecord = new RenovationRecord("John", "Living room renovation", List.of(), account
                , List.of());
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

        String validSpacesAtStartDescription = " ".repeat(MAX_DESCRIPTION_LENGTH / 2) + "Renovation description with " +
                "spaces at the start";

        mockMvc.perform(post("/editRenovationRecord/{id}/update", existingRenovationRecordId)
                        .param("id", renovationRecord.getId().toString())
                        .param("name", "John")
                        .param("renovationDescription", validSpacesAtStartDescription)
                        .param("rooms", roomParams.get(0), roomParams.get(1))
                        .param("originalName", "John")
                        .param("streetAddress",STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY))
                .andExpect(view().name("redirect:/{id}/renovationDetails"))
                .andExpect(status().is3xxRedirection());

        List<RenovationRecord> renovationRecords = renovationRecordService.getAllRenovationRecords(); // Gets the
        // most recent record
        RenovationRecord capturedFormResult = renovationRecords.get(renovationRecords.size() - 1);
        Assertions.assertEquals("John", capturedFormResult.getName());
        Assertions.assertEquals("Renovation description with spaces at the start",
                                capturedFormResult.getRenovationDescription());
        Assertions.assertEquals(2, capturedFormResult.getRooms().size());
        Assertions.assertEquals("Living Room", capturedFormResult.getRooms().get(0).getName());
        Assertions.assertEquals("Bedroom", capturedFormResult.getRooms().get(1).getName());
    }

    @Test
    void testEditRenovationRecord_ValidInputsDescriptionSpacesAtTheEnd_RecordUpdatedUserRedirectedAndDescriptionTrimmed() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        RenovationRecord renovationRecord = new RenovationRecord("John", "Living room renovation", List.of(), account
                , List.of());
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

        String validSpacesAtEndDescription =
                "Renovation description with spaces at the end" + " ".repeat(MAX_DESCRIPTION_LENGTH / 2);

        mockMvc.perform(post("/editRenovationRecord/{id}/update", existingRenovationRecordId)
                        .param("id", renovationRecord.getId().toString())
                        .param("name", "John")
                        .param("renovationDescription", validSpacesAtEndDescription)
                        .param("rooms", roomParams.get(0), roomParams.get(1))
                        .param("originalName", "John")
                        .param("streetAddress",STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY))
                .andExpect(view().name("redirect:/{id}/renovationDetails"))
                .andExpect(status().is3xxRedirection());

        List<RenovationRecord> renovationRecords = renovationRecordService.getAllRenovationRecords(); // Gets the
        // most recent record
        RenovationRecord capturedFormResult = renovationRecords.get(renovationRecords.size() - 1);
        Assertions.assertEquals("John", capturedFormResult.getName());
        Assertions.assertEquals("Renovation description with spaces at the end",
                                capturedFormResult.getRenovationDescription());
        Assertions.assertEquals(2, capturedFormResult.getRooms().size());
        Assertions.assertEquals("Living Room", capturedFormResult.getRooms().get(0).getName());
        Assertions.assertEquals("Bedroom", capturedFormResult.getRooms().get(1).getName());
    }


}
