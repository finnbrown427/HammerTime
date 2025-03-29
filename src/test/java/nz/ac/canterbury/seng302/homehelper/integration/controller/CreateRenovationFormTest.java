package nz.ac.canterbury.seng302.homehelper.integration.controller;

import nz.ac.canterbury.seng302.homehelper.entity.Room;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.util.Arrays;
import java.util.List;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class CreateRenovationFormTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void testCreateRecord_withParams() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/createRenovationRecord")
                        .param("displayName", "56 Brighton Street")
                        .param("displayRenovationDescription", "This is a lovely house")
                        .param("errorMessages", "Invalid input")
                        .param("displayRooms", "Living Room"))
                .andExpect(status().isOk()) // Expect HTTP 200 OK status

                // Ensure the correct link is returned
                .andExpect(view().name("createRenovationRecordPage"))

                // Check variables are set correctly
                .andExpect(model().attribute("displayName", "56 Brighton Street"))
                .andExpect(model().attribute("displayRenovationDescription", "This is a lovely house"))
                .andExpect(model().attribute("displayRooms", List.of("Living Room")))
                .andExpect(model().attribute("errorMessage", "Invalid input"));
    }

    @Test
    public void testCreateRecord_withoutParams() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/createRenovationRecord"))
                .andExpect(status().isOk())
                .andExpect(view().name("createRenovationRecordPage"))
                .andExpect(model().attribute("displayName", ""))
                .andExpect(model().attribute("displayRenovationDescription", ""))
                .andExpect(model().attribute("displayRooms", List.of()))
                .andExpect(model().attribute("errorMessage", ""));

    }
}
