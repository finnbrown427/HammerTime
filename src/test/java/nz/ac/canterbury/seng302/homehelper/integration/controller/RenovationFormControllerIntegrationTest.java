package nz.ac.canterbury.seng302.homehelper.integration.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import net.minidev.json.JSONArray;
import nz.ac.canterbury.seng302.homehelper.controller.RenovationFormController;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.RoomService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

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

    @MockBean
    private RenovationRecordRepository formRepository; // Mock the repository so we don't actually deal with data storage

    @MockBean
    private AccountService accountService; // Mock the account service

    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private RenovationRecordService renovationRecordService;

    // Set up MockMvc manually
    @PostConstruct
    public void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(demoFormController).build();
    }

    @Test
    void testGetForm_DefaultValues() throws Exception {
        mockMvc.perform(get("/createRenovationRecord"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("displayName", ""))
                .andExpect(model().attribute("displayRenovationDescription", ""))
                .andExpect(model().attribute("displayRooms", List.of()))
                .andExpect(model().attributeExists("errorMessage"));
    }

    @Test
    void testCreatePostForm_ValidInput() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        account.setId(1L);

        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");
        Mockito.when(accountService.getAccount("bob@email.com")).thenReturn(account);

        Room room = new Room();
        room.setName("Living Room");

        RenovationRecord renovationRecord = new RenovationRecord("John", "Living room renovation", List.of(room), account);
        Mockito.when(formRepository.save(Mockito.any(RenovationRecord.class))).thenReturn(renovationRecord);

        mockMvc.perform(post("/createRenovationRecord")
                        .param("name", "John")
                        .param("renovationDescription", "Living room renovation")
                        .param("rooms", "Living Room:null"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/myRenovations"));

        ArgumentCaptor<RenovationRecord> formResultCaptor = ArgumentCaptor.forClass(RenovationRecord.class);
        Mockito.verify(formRepository).save(formResultCaptor.capture());
        RenovationRecord capturedFormResult = formResultCaptor.getValue();
        Assertions.assertEquals("John", capturedFormResult.getName());
        Assertions.assertEquals("Living room renovation", capturedFormResult.getRenovationDescription());
        Assertions.assertEquals(1, capturedFormResult.getRooms().size());
        Assertions.assertEquals("Living Room", capturedFormResult.getRooms().get(0).getName());
//        Assertions.assertEquals(account, capturedFormResult.getAccount());
    }

    @Test
    void testEditPostForm_ValidInput() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        Room room = new Room();
        room.setName("Living Room");
        RenovationRecord existingRecord = new RenovationRecord("John", "Living room renovation", List.of(room), account);
        existingRecord.setId(1L);
        Mockito.when(formRepository.findById(1L)).thenReturn(java.util.Optional.of(existingRecord));
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("test@example.com");
        Mockito.when(accountService.getAccount("test@example.com")).thenReturn(account);

        mockMvc.perform(post("/editRenovationRecord/{id}/update", 1L)
                        .param("name", "Johny")
                        .param("renovationDescription", "Living room renovation")
                        .param("rooms", "Living Room")
                        .param("originalName", "John"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/myRenovations"));

        ArgumentCaptor<RenovationRecord> formResultCaptor = ArgumentCaptor.forClass(RenovationRecord.class);
        Mockito.verify(formRepository).save(formResultCaptor.capture());
        RenovationRecord capturedFormResult = formResultCaptor.getValue();
        Assertions.assertEquals("Johny", capturedFormResult.getName());
        Assertions.assertEquals("Living room renovation", capturedFormResult.getRenovationDescription());
        Assertions.assertEquals(1, capturedFormResult.getRooms().size());
        Assertions.assertEquals("Living Room", capturedFormResult.getRooms().get(0).getName());
//        Assertions.assertEquals(account, capturedFormResult.getAccount());
    }

    @Test
    void testCreateRenovationRecord_ValidInputs_CorrectlyRedirected() throws Exception {
        Account account = new Account("bob@email.com", "bob", "bobson", "password");
        account.setId(1L);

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

        ArgumentCaptor<RenovationRecord> formResultCaptor = ArgumentCaptor.forClass(RenovationRecord.class);
        Mockito.verify(formRepository).save(formResultCaptor.capture());
        RenovationRecord capturedFormResult = formResultCaptor.getValue();
        Assertions.assertEquals("John", capturedFormResult.getName());
        Assertions.assertEquals("Living room renovation", capturedFormResult.getRenovationDescription());
        Assertions.assertEquals(2, capturedFormResult.getRooms().size());
        Assertions.assertEquals("Living Room", capturedFormResult.getRooms().get(0).getName());
        Assertions.assertEquals("Bedroom", capturedFormResult.getRooms().get(1).getName());
    }
}
