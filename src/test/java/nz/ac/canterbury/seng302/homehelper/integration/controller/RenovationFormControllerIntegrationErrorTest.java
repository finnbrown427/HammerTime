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
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.TaskService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.thymeleaf.spring6.expression.Mvc;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
class RenovationFormControllerIntegrationErrorTest {
    private MockMvc mockMvc;

    @Autowired
    private RenovationRecordRepository renovationRecordRepository; // Mock the repository so we don't actually deal with data storage

    @MockBean
    private AccountService accountService; // Mock the account service

    @MockBean
    private TaskService taskService;

    @Autowired
    private AccountRepository accountRepository;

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
    private static final String COUNTRY = "UK";
    private static final String POSTCODE = "1234";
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

    @Test
    void testCreateRenovationRecord_InvalidInputLongDescriptionAndInvalidCharName_RecordNotSavedAndBothErrorsRaisedToModel() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password", USERNAME);
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        Room room1 = new Room();
        room1.setName("Living Room");
        Room room2 = new Room();
        room2.setName("Bedroom");

        String invalidLongDescription = "a".repeat(MAX_DESCRIPTION_LENGTH + 100);

        mockMvc.perform(MockMvcRequestBuilders.post("/createRenovationRecord")
                        .param("name", "House1!!@!@#")
                        .param("renovationDescription", invalidLongDescription)
                        .param("rooms", room1.getName(), room2.getName())
                        .param("streetAddress",STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE))
                .andExpect(view().name("createRenovationRecordPage"))
                .andExpect(status().isOk())
                .andExpect(model().attributeDoesNotExist("roomError"))
                .andExpect(model().attribute("nameError", "Renovation record name must only include letters, " +
                        "numbers, spaces, dots, hyphens or apostrophes"))
                .andExpect(model().attribute("descriptionError", "Renovation record description must be 512 " +
                        "characters or less"));

        List<RenovationRecord> renovationRecords = renovationRecordService.getAllRenovationRecords();
        Assertions.assertTrue(renovationRecords.isEmpty());
    }

    @Test
    void testCreateRenovationRecord_InvalidInputLongDescriptionAndEmptyName_RecordNotSavedAndBothErrorsRaisedToModel() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password", USERNAME);
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        Room room1 = new Room();
        room1.setName("Living Room");
        Room room2 = new Room();
        room2.setName("Bedroom");

        String invalidLongDescription = "a".repeat(MAX_DESCRIPTION_LENGTH + 100);

        mockMvc.perform(MockMvcRequestBuilders.post("/createRenovationRecord")
                        .param("name", "")
                        .param("renovationDescription", invalidLongDescription)
                        .param("rooms", room1.getName(), room2.getName())
                        .param("streetAddress",STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE))
                .andExpect(view().name("createRenovationRecordPage"))
                .andExpect(status().isOk())
                .andExpect(model().attributeDoesNotExist("roomError"))
                .andExpect(model().attribute("nameError", "Renovation record name cannot be empty"))
                .andExpect(model().attribute("descriptionError", "Renovation record description must be 512 " +
                        "characters or less"));

        List<RenovationRecord> renovationRecords = renovationRecordService.getAllRenovationRecords();
        Assertions.assertTrue(renovationRecords.isEmpty());
    }

    @Test
    void testCreateRenovationRecord_InvalidInputInvalidCharNameAndInvalidRoomName_RecordNotSavedAndBothErrorsRaisedToModel() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password", USERNAME);
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        Room room1 = new Room();
        room1.setName("Living Room");
        Room room2 = new Room();
        room2.setName("!!");

        String invalidLongDescription = "a".repeat(MAX_DESCRIPTION_LENGTH);

        mockMvc.perform(MockMvcRequestBuilders.post("/createRenovationRecord")
                        .param("name", "Name!@!#")
                        .param("renovationDescription", invalidLongDescription)
                        .param("rooms", room1.getName(), room2.getName())
                        .param("streetAddress",STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE))
                .andExpect(view().name("createRenovationRecordPage"))
                .andExpect(status().isOk())
                .andExpect(model().attributeDoesNotExist("descriptionError"))
                .andExpect(model().attribute("nameError", "Renovation record name must only include letters, numbers," +
                        " spaces, dots, hyphens or apostrophes"))
                .andExpect(model().attribute("roomError", "Renovation record room names must only include letters, " +
                        "numbers, spaces, dots, hyphens or apostrophes"));

        List<RenovationRecord> renovationRecords = renovationRecordService.getAllRenovationRecords();
        Assertions.assertTrue(renovationRecords.isEmpty());
    }

    @Test
    void testCreateRenovationRecord_InvalidInputEmptyNameAndInvalidRoomName_RecordNotSavedAndBothErrorsRaisedToModel() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password", USERNAME);
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        Room room1 = new Room();
        room1.setName("Living Room!@");
        Room room2 = new Room();
        room2.setName("Bedroom!11");

        String validDescription = "a".repeat(MAX_DESCRIPTION_LENGTH);

        mockMvc.perform(MockMvcRequestBuilders.post("/createRenovationRecord")
                        .param("name", "")
                        .param("renovationDescription", validDescription)
                        .param("rooms", room1.getName(), room2.getName())
                        .param("streetAddress",STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE))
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
        Account account = new Account("bob@email.com", "bob", "bobson", "password", USERNAME);
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        Room room1 = new Room();
        room1.setName("Living Room!@");
        Room room2 = new Room();
        room2.setName("Bedroom!11");

        String invalidLongDescription = "a".repeat(MAX_DESCRIPTION_LENGTH + 10);

        mockMvc.perform(MockMvcRequestBuilders.post("/createRenovationRecord")
                        .param("name", "House")
                        .param("renovationDescription", invalidLongDescription)
                        .param("rooms", room1.getName(), room2.getName())
                        .param("streetAddress",STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE))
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
        Account account = new Account("bob@email.com", "bob", "bobson", "password", USERNAME);
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        Room room1 = new Room();
        room1.setName("@!@#Living Room");
        Room room2 = new Room();
        room2.setName("Bedroom");

        String invalidLongDescription = "a".repeat(MAX_DESCRIPTION_LENGTH + 100);

        mockMvc.perform(MockMvcRequestBuilders.post("/createRenovationRecord")
                        .param("name", "")
                        .param("renovationDescription", invalidLongDescription)
                        .param("rooms", room1.getName(), room2.getName())
                        .param("streetAddress",STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE))
                .andExpect(view().name("createRenovationRecordPage"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("nameError","Renovation record name cannot be empty"))
                .andExpect(model().attribute("descriptionError", "Renovation record description must be 512 characters or less"))
                .andExpect(model().attribute("roomError", "Renovation record room names must only include letters, numbers, spaces, dots, hyphens or apostrophes"));

        List<RenovationRecord> renovationRecords = renovationRecordService.getAllRenovationRecords();
        Assertions.assertTrue(renovationRecords.isEmpty());
    }

    @Test
    void testCreateRenovationRecord_InvalidFloatingRoomName_RecordSavedAndNoErrorRaisedToModel() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password", USERNAME);
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        Room room1 = new Room();
        room1.setName("Living Room");
        Room room2 = new Room();
        room2.setName("Bedroom");

        String validDescription = "a".repeat(MAX_DESCRIPTION_LENGTH - 10);

        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.post("/createRenovationRecord")
                        .param("name", "Apartment")
                        .param("renovationDescription", validDescription)
                        .param("rooms", room1.getName(), room2.getName())
                        .param("floatingRoomName", "Room!@!")
                        .param("streetAddress",STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE))
                .andExpect(status().is3xxRedirection())
                .andExpect(model().attributeDoesNotExist("nameError"))
                .andExpect(model().attributeDoesNotExist("descriptionError"))
                .andExpect(model().attributeDoesNotExist("roomError"))
                .andReturn();

        List<RenovationRecord> renovationRecords = renovationRecordService.getAllRenovationRecords(); // Gets the most recent record
        RenovationRecord capturedFormResult = renovationRecords.get(renovationRecords.size() - 1);
        Assertions.assertEquals("Apartment", capturedFormResult.getName());
        Assertions.assertEquals(validDescription, capturedFormResult.getRenovationDescription());
        Assertions.assertEquals(2, capturedFormResult.getRooms().size());
        Assertions.assertEquals("Living Room", capturedFormResult.getRooms().get(0).getName());
        Assertions.assertEquals("Bedroom", capturedFormResult.getRooms().get(1).getName());

        Assertions.assertEquals("/" + capturedFormResult.getId() + "/renovationDetails", result.getResponse().getRedirectedUrl());

    }

    @Test
    void testCreateRenovationRecord_ValidInputLongDescriptionAndEmptyNameAndInvalidRoomName_RecordSavedAndNoErrorsRaisedToModel() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password", USERNAME);
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        Room room1 = new Room();
        room1.setName("Living Room");
        Room room2 = new Room();
        room2.setName("Bedroom");


        String validDescription = "a".repeat(MAX_DESCRIPTION_LENGTH);

        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.post("/createRenovationRecord")
                        .param("name", "House")
                        .param("renovationDescription", validDescription)
                        .param("rooms", room1.getName(), room2.getName())
                        .param("streetAddress",STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE))
                .andExpect(status().is3xxRedirection())
                .andExpect(model().attributeDoesNotExist("nameError"))
                .andExpect(model().attributeDoesNotExist("descriptionError"))
                .andExpect(model().attributeDoesNotExist("roomError"))
                .andReturn();

        List<RenovationRecord> renovationRecords = renovationRecordService.getAllRenovationRecords(); // Gets the most recent record
        RenovationRecord capturedFormResult = renovationRecords.get(renovationRecords.size() - 1);
        Assertions.assertEquals("House", capturedFormResult.getName());
        Assertions.assertEquals(validDescription, capturedFormResult.getRenovationDescription());
        Assertions.assertEquals(2, capturedFormResult.getRooms().size());
        Assertions.assertEquals("Living Room", capturedFormResult.getRooms().get(0).getName());
        Assertions.assertEquals("Bedroom", capturedFormResult.getRooms().get(1).getName());

        Assertions.assertEquals("/" + capturedFormResult.getId() + "/renovationDetails", result.getResponse().getRedirectedUrl());


    }

    @Test
    void testUpdateRenovationRecord_InvalidInputLongDescriptionAndInvalidCharName_RecordNotUpdatedAndBothErrorsRaisedToModel() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password", USERNAME);
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        Room room1 = new Room();
        room1.setName("Living Room");
        Room room2 = new Room();
        room2.setName("Bedroom");

        String validDescription = "a".repeat(MAX_DESCRIPTION_LENGTH);

        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.post("/createRenovationRecord")
                        .param("name", "House")
                        .param("renovationDescription", validDescription)
                        .param("rooms", room1.getName(), room2.getName())
                        .param("streetAddress",STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE))
                .andExpect(status().is3xxRedirection())
                .andExpect(model().attributeDoesNotExist("nameError"))
                .andExpect(model().attributeDoesNotExist("descriptionError"))
                .andExpect(model().attributeDoesNotExist("roomError"))
                .andReturn();

        String invalidLongDescription = "a".repeat(MAX_DESCRIPTION_LENGTH + 100);

        List<RenovationRecord> renovationRecords = renovationRecordService.getAllRenovationRecords(); // Gets the most recent record
        RenovationRecord record = renovationRecords.get(renovationRecords.size() - 1);

        Assertions.assertEquals("/" + record.getId() + "/renovationDetails", result.getResponse().getRedirectedUrl());


        mockMvc.perform(post("/editRenovationRecord/" + record.getId() + "/update")
                        .param("name", "Invalid@Name!!")
                        .param("renovationDescription", invalidLongDescription)
                        .param("rooms", room1.getName())
                        .param("originalName", record.getName())
                        .param("streetAddress",STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE))
                .andExpect(view().name("editRenovationRecordPage"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("nameError", "Renovation record name must only include letters, numbers, spaces, dots, hyphens or apostrophes"))
                .andExpect(model().attribute("descriptionError", "Renovation record description must be 512 characters or less"))
                .andExpect(model().attributeDoesNotExist("roomError"));

        RenovationRecord updatedRecord = renovationRecordRepository.findById(record.getId()).orElseThrow();
        Assertions.assertEquals("House", updatedRecord.getName());
        Assertions.assertEquals(validDescription, updatedRecord.getRenovationDescription());
    }

    @Test
    void testUpdateRenovationRecord_InvalidInputInvalidCharNameOnly_RecordNotUpdatedAndNameErrorRaised() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password", USERNAME);
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        Room room1 = new Room();
        room1.setName("Living Room");

        String validDescription = "This is a valid description.";

        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.post("/createRenovationRecord")
                        .param("name", "GoodName")
                        .param("renovationDescription", validDescription)
                        .param("rooms", room1.getName())
                        .param("streetAddress",STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE))
                .andExpect(status().is3xxRedirection())
                .andExpect(model().attributeDoesNotExist("nameError"))
                .andExpect(model().attributeDoesNotExist("descriptionError"))
                .andExpect(model().attributeDoesNotExist("roomError"))
                .andReturn();

        List<RenovationRecord> renovationRecords = renovationRecordService.getAllRenovationRecords();
        RenovationRecord record = renovationRecords.get(renovationRecords.size() - 1);

        Assertions.assertEquals("/" + record.getId() + "/renovationDetails", result.getResponse().getRedirectedUrl());


        mockMvc.perform(post("/editRenovationRecord/" + record.getId() + "/update")
                        .param("name", "Bad@Name!!")
                        .param("renovationDescription", validDescription)
                        .param("rooms", room1.getName())
                        .param("originalName", record.getName())
                        .param("streetAddress",STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE))
                .andExpect(view().name("editRenovationRecordPage"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("nameError", "Renovation record name must only include letters, numbers, spaces, dots, hyphens or apostrophes"))
                .andExpect(model().attributeDoesNotExist("descriptionError"))
                .andExpect(model().attributeDoesNotExist("roomError"));

        RenovationRecord updatedRecord = renovationRecordRepository.findById(record.getId()).orElseThrow();
        Assertions.assertEquals("GoodName", updatedRecord.getName());
        Assertions.assertEquals(validDescription, updatedRecord.getRenovationDescription());
    }

    @Test
    void testUpdateRenovationRecord_InvalidFloatingRoomNameProvided_RecordUpdatedSuccessfullyButFloatingRoomNameErrorRaised() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password", USERNAME);
        accountRepository.save(account);
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        Room room1 = new Room();
        room1.setName("Dining Room");

        String validDescription = "Renovating the dining area.";

        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.post("/createRenovationRecord")
                        .param("name", "DiningRenovation")
                        .param("renovationDescription", validDescription)
                        .param("rooms", room1.getName())
                        .param("streetAddress",STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE))
                .andExpect(status().is3xxRedirection())
                .andExpect(model().attributeDoesNotExist("nameError"))
                .andExpect(model().attributeDoesNotExist("descriptionError"))
                .andExpect(model().attributeDoesNotExist("roomError"))
                .andReturn();

        List<RenovationRecord> renovationRecords = renovationRecordService.getAllRenovationRecords();
        RenovationRecord record = renovationRecords.get(renovationRecords.size() - 1);

        Assertions.assertEquals("/" + record.getId() + "/renovationDetails", result.getResponse().getRedirectedUrl());


        // Attempt to update with an invalid floating room name, but submitting valid data
        mockMvc.perform(post("/editRenovationRecord/" + record.getId() + "/update")
                        .param("name", "DiningRenovationUpdated")
                        .param("renovationDescription", "Updated description for dining renovation.")
                        .param("rooms", room1.getName())
                        .param("floatingRoomName", "Invalid@Room#Name!!") // invalid floating room name
                        .param("roomErrorExists", "true") // indicate floating room name error
                        .param("originalName", record.getName())
                        .param("streetAddress",STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country", COUNTRY)
                        .param("postcode", POSTCODE))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/" + record.getId() + "/renovationDetails?isSearching=false"));

        RenovationRecord updatedRecord = renovationRecordRepository.findById(record.getId()).orElseThrow();
        Assertions.assertEquals("DiningRenovationUpdated", updatedRecord.getName());
        Assertions.assertEquals("Updated description for dining renovation.", updatedRecord.getRenovationDescription());
    }

    @Test
    void testUpdateTaskIcon_TaskNotFound_UpdateUnsuccessful() throws Exception {
        Long notFoundTaskId = 404L;
        String icon = "icon.png";

        Mockito.when(taskService.getTaskById(notFoundTaskId)).thenReturn(null);

        mockMvc.perform(post("/setTaskIcon")
                        .param("taskId", notFoundTaskId.toString())
                        .param("iconFilename", icon))
                .andExpect(status().isNotFound())
                .andExpect(content().string(""));
    }
}
