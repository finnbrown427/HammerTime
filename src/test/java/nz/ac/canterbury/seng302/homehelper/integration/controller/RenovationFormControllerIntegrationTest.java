package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.annotation.PostConstruct;
import nz.ac.canterbury.seng302.homehelper.controller.RenovationFormController;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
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
                .andExpect(model().attribute("displayRooms", ""))
                .andExpect(model().attributeDoesNotExist("errorMessage"));
    }
    @Test
    void testCreatePostForm_ValidInput() throws Exception {
        mockMvc.perform(post("/createRenovationRecord")
                        .param("name", "John")
                        .param("renovationDescription", "Living room renovation")
                        .param("rooms", "Living Room"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/myRenovations"));

        ArgumentCaptor<RenovationRecord> formResultCaptor = ArgumentCaptor.forClass(RenovationRecord.class);
        Mockito.verify(formRepository).save(formResultCaptor.capture());
        RenovationRecord capturedFormResult = formResultCaptor.getValue();
        Assertions.assertEquals("John", capturedFormResult.getName());
        Assertions.assertEquals("Living room renovation", capturedFormResult.getRenovationDescription());
        Assertions.assertEquals(List.of("Living Room"), capturedFormResult.getRooms());
    }
    @Test
    void testEditPostForm_ValidInput() throws Exception {
        RenovationRecord existingRecord = new RenovationRecord("John" , "Living room renovation", List.of("Living Room"));
        existingRecord.setId(1L);
        Mockito.when(formRepository.findById(1L)).thenReturn(java.util.Optional.of(existingRecord));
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
        Assertions.assertEquals(List.of("Living Room"), capturedFormResult.getRooms());
    }
}
