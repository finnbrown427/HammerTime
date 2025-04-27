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
import nz.ac.canterbury.seng302.homehelper.service.TaskService;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
class RenovationFromControllerIntegrationErrorTest {
    private MockMvc mockMvc;

    @Autowired
    private RenovationRecordRepository renovationRecordRepository; // Mock the repository so we don't actually deal with data storage

    @MockBean
    private AccountService accountService; // Mock the account service

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private RenovationRecordService renovationRecordService;

    @Autowired
    private RoomRepository roomRepository;



    @Autowired
    private RenovationFormController renovationFormController;

    private static final int MAX_DESCRIPTION_LENGTH = 512;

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
    void testCreateRenovationRecord_InvalidInputLongDescriptionAndName_RecordNotSavedAndBothErrorsRaisedToModel() throws Exception {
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
                        .param("name", "House1!!@!@#")
                        .param("renovationDescription", invalidlongDescription)
                        .param("rooms", room1.getName(), room2.getName()))
                .andExpect(view().name("createRenovationRecordPage"))
                .andExpect(status().isOk())
                .andExpect(model().attributeDoesNotExist("roomError"))
                .andExpect(model().attribute("nameError","Renovation record name must only include letters, " +
                        "numbers, spaces, dots, hyphens or apostrophes"))
                .andExpect(model().attribute("descriptionError", "Renovation record description must be 512 characters or less"));

        List<RenovationRecord> renovationRecords = renovationRecordService.getAllRenovationRecords();
        Assertions.assertTrue(renovationRecords.isEmpty());
    }

    @Test
    void testCreateRenovationRecord_InvalidInputLongDescriptionAndEmptyName_RecordNotSavedAndBothErrorsRaisedToModel() throws Exception {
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
                        .param("name", "")
                        .param("renovationDescription", invalidlongDescription)
                        .param("rooms", room1.getName(), room2.getName()))
                .andExpect(view().name("createRenovationRecordPage"))
                .andExpect(status().isOk())
                .andExpect(model().attributeDoesNotExist("roomError"))
                .andExpect(model().attribute("nameError","Renovation record name cannot be empty"))
                .andExpect(model().attribute("descriptionError", "Renovation record description must be 512 characters or less"));

        List<RenovationRecord> renovationRecords = renovationRecordService.getAllRenovationRecords();
        Assertions.assertTrue(renovationRecords.isEmpty());
    }

    @Test
    void testCreateRenovationRecord_InvalidInputInvalidCharNameAndInvalidRoomName_RecordNotSavedAndBothErrorsRaisedToModel() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        Room room1 = new Room();
        room1.setName("Living Room");
        Room room2 = new Room();
        room2.setName("!!");

        String invalidlongDescription = "a".repeat(MAX_DESCRIPTION_LENGTH);

        mockMvc.perform(MockMvcRequestBuilders.post("/createRenovationRecord")
                        .param("name", "Name!@!#")
                        .param("renovationDescription", invalidlongDescription)
                        .param("rooms", room1.getName(), room2.getName()))
                .andExpect(view().name("createRenovationRecordPage"))
                .andExpect(status().isOk())
                .andExpect(model().attributeDoesNotExist("descriptionError"))
                .andExpect(model().attribute("nameError","Renovation record name must only include letters, numbers, spaces, dots, hyphens or apostrophes"))
                .andExpect(model().attribute("roomError", "Renovation record room names must only include letters, numbers, spaces, dots, hyphens or apostrophes"));

        List<RenovationRecord> renovationRecords = renovationRecordService.getAllRenovationRecords();
        Assertions.assertTrue(renovationRecords.isEmpty());
    }

    @Test
    void testCreateRenovationRecord_InvalidInputEmptyNameAndInvalidRoomName_RecordNotSavedAndBothErrorsRaisedToModel() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        Room room1 = new Room();
        room1.setName("Living Room!@");
        Room room2 = new Room();
        room2.setName("Bedroom!11");

        String invalidlongDescription = "a".repeat(MAX_DESCRIPTION_LENGTH);

        mockMvc.perform(MockMvcRequestBuilders.post("/createRenovationRecord")
                        .param("name", "")
                        .param("renovationDescription", invalidlongDescription)
                        .param("rooms", room1.getName(), room2.getName()))
                .andExpect(view().name("createRenovationRecordPage"))
                .andExpect(status().isOk())
                .andExpect(model().attributeDoesNotExist("descriptionError"))
                .andExpect(model().attribute("nameError","Renovation record name cannot be empty"))
                .andExpect(model().attribute("roomError", "Renovation record room names must only include letters, numbers, spaces, dots, hyphens or apostrophes"));

        List<RenovationRecord> renovationRecords = renovationRecordService.getAllRenovationRecords();
        Assertions.assertTrue(renovationRecords.isEmpty());
    }

    @Test
    void testCreateRenovationRecord_InvalidInputLongDescriptionAndInvalidRoomName_RecordNotSavedAndBothErrorsRaisedToModel() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        Room room1 = new Room();
        room1.setName("Living Room!@");
        Room room2 = new Room();
        room2.setName("Bedroom!11");

        String invalidlongDescription = "a".repeat(MAX_DESCRIPTION_LENGTH + 10);

        mockMvc.perform(MockMvcRequestBuilders.post("/createRenovationRecord")
                        .param("name", "House")
                        .param("renovationDescription", invalidlongDescription)
                        .param("rooms", room1.getName(), room2.getName()))
                .andExpect(view().name("createRenovationRecordPage"))
                .andExpect(status().isOk())
                .andExpect(model().attributeDoesNotExist("nameError"))
                .andExpect(model().attribute("descriptionError","Renovation record description must be 512 characters or less"))
                .andExpect(model().attribute("roomError", "Renovation record room names must only include letters, numbers, spaces, dots, hyphens or apostrophes"));

        List<RenovationRecord> renovationRecords = renovationRecordService.getAllRenovationRecords();
        Assertions.assertTrue(renovationRecords.isEmpty());
    }


    @Test
    void testCreateRenovationRecord_InvalidInputLongDescriptionAndEmptyNameAndInvalidRoomName_RecordNotSavedAndAllErrorsRaisedToModel() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        Room room1 = new Room();
        room1.setName("@!@#Living Room");
        Room room2 = new Room();
        room2.setName("Bedroom");

        String invalidlongDescription = "a".repeat(MAX_DESCRIPTION_LENGTH + 100);

        mockMvc.perform(MockMvcRequestBuilders.post("/createRenovationRecord")
                        .param("name", "")
                        .param("renovationDescription", invalidlongDescription)
                        .param("rooms", room1.getName(), room2.getName()))
                .andExpect(view().name("createRenovationRecordPage"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("nameError","Renovation record name cannot be empty"))
                .andExpect(model().attribute("descriptionError", "Renovation record description must be 512 characters or less"))
                .andExpect(model().attribute("roomError", "Renovation record room names must only include letters, numbers, spaces, dots, hyphens or apostrophes"));

        List<RenovationRecord> renovationRecords = renovationRecordService.getAllRenovationRecords();
        Assertions.assertTrue(renovationRecords.isEmpty());
    }

    @Test
    void testCreateRenovationRecord_InvalidFloatingRoomNameInvalidLongDescriptionInvalidEmptyName_RecordNotSavedAndAllErrorsRaisedToModel() throws Exception {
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
                        .param("name", "")
                        .param("renovationDescription", invalidlongDescription)
                        .param("rooms", room1.getName(), room2.getName())
                        .param("floatingRoomName", "Room!@!"))
                .andExpect(view().name("createRenovationRecordPage"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("nameError","Renovation record name cannot be empty"))
                .andExpect(model().attribute("descriptionError", "Renovation record description must be 512 characters or less"))
                .andExpect(model().attribute("roomError", "Renovation record room names must only include letters, numbers, spaces, dots, hyphens or apostrophes"));

        List<RenovationRecord> renovationRecords = renovationRecordService.getAllRenovationRecords();
        Assertions.assertTrue(renovationRecords.isEmpty());
    }

    @Test
    void testCreateRenovationRecord_InvalidFloatingRoomName_RecordNotSavedAndAllErrorRaisedToModel() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        Room room1 = new Room();
        room1.setName("Living Room");
        Room room2 = new Room();
        room2.setName("Bedroom");

        String invalidlongDescription = "a".repeat(MAX_DESCRIPTION_LENGTH - 10);

        mockMvc.perform(MockMvcRequestBuilders.post("/createRenovationRecord")
                        .param("name", "Apartment")
                        .param("renovationDescription", invalidlongDescription)
                        .param("rooms", room1.getName(), room2.getName())
                        .param("floatingRoomName", "Room!@!"))
                .andExpect(view().name("createRenovationRecordPage"))
                .andExpect(status().isOk())
                .andExpect(model().attributeDoesNotExist("nameError"))
                .andExpect(model().attributeDoesNotExist("descriptionError"))
                .andExpect(model().attribute("roomError", "Renovation record room names must only include letters, numbers, spaces, dots, hyphens or apostrophes"));

        List<RenovationRecord> renovationRecords = renovationRecordService.getAllRenovationRecords();
        Assertions.assertTrue(renovationRecords.isEmpty());
    }

    @Test
    void testCreateRenovationRecord_ValidInputLongDescriptionAndEmptyNameAndInvalidRoomName_RecordSavedAndNoErrorsRaisedToModel() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        Room room1 = new Room();
        room1.setName("Living Room");
        Room room2 = new Room();
        room2.setName("Bedroom");


        String validDescription = "a".repeat(MAX_DESCRIPTION_LENGTH);

        mockMvc.perform(MockMvcRequestBuilders.post("/createRenovationRecord")
                        .param("name", "House")
                        .param("renovationDescription", validDescription)
                        .param("rooms", room1.getName(), room2.getName()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/myRenovations"))
                .andExpect(model().attributeDoesNotExist("nameError"))
                .andExpect(model().attributeDoesNotExist("descriptionError"))
                .andExpect(model().attributeDoesNotExist("roomError"));

        List<RenovationRecord> renovationRecords = renovationRecordService.getAllRenovationRecords(); // Gets the most recent record
        RenovationRecord capturedFormResult = renovationRecords.get(renovationRecords.size() - 1);
        Assertions.assertEquals("House", capturedFormResult.getName());
        Assertions.assertEquals(validDescription, capturedFormResult.getRenovationDescription());
        Assertions.assertEquals(2, capturedFormResult.getRooms().size());
        Assertions.assertEquals("Living Room", capturedFormResult.getRooms().get(0).getName());
        Assertions.assertEquals("Bedroom", capturedFormResult.getRooms().get(1).getName());

    }
}
