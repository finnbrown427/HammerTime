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

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
public class RenovationFormControllerDescriptionIntegrationTest {
    @Autowired
    private RenovationFormController demoFormController; // Autowire a real controller

    private MockMvc mockMvc;

    @Autowired
    private nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService RenovationRecordService; // Autowire a real service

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
    void testCreateRenovationRecord_InvalidInputsLongDescription_RecordNotCreatedAndErrorRaisedToModel() throws Exception {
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
                        .param("rooms", room1.getName(), room2.getName()))
                .andExpect(view().name("createRenovationRecordPage"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("errorMessage", "Renovation record description must be 512 characters or less"));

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
                        .param("rooms", room1.getName(), room2.getName()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/myRenovations"));

        List<RenovationRecord> renovationRecords = renovationRecordService.getAllRenovationRecords(); // Gets the most recent record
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
                        .param("rooms", room1.getName(), room2.getName()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/myRenovations"));

        List<RenovationRecord> renovationRecords = renovationRecordService.getAllRenovationRecords(); // Gets the most recent record
        RenovationRecord capturedFormResult = renovationRecords.get(renovationRecords.size() - 1);
        Assertions.assertEquals("John", capturedFormResult.getName());
        Assertions.assertEquals("", capturedFormResult.getRenovationDescription());
        Assertions.assertEquals(2, capturedFormResult.getRooms().size());
        Assertions.assertEquals("Living Room", capturedFormResult.getRooms().get(0).getName());
        Assertions.assertEquals("Bedroom", capturedFormResult.getRooms().get(1).getName());
    }

    @Test
    void testCreateRenovationRecord_InvalidInputsDescriptionSpacesGreaterThanMaxLength_RecordNotCreatedAndErrorRaisedToModel() throws Exception {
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
                        .param("rooms", room1.getName(), room2.getName()))
                .andExpect(view().name("createRenovationRecordPage"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("errorMessage", "Renovation record description must be 512 characters or less"));

        List<RenovationRecord> renovationRecords = renovationRecordService.getAllRenovationRecords();
        Assertions.assertTrue(renovationRecords.isEmpty());
    }
}
