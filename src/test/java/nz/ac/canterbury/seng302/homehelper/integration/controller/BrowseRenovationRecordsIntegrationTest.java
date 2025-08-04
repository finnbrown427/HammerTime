package nz.ac.canterbury.seng302.homehelper.integration.controller;

import jakarta.transaction.Transactional;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import nz.ac.canterbury.seng302.homehelper.service.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.springframework.data.domain.Page;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.servlet.ModelAndView;


@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class BrowseRenovationRecordsIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RenovationRecordRepository renovationRecordRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private RenovationRecordService renovationRecordService;

    @Autowired
    private RoomService roomService;

    @Autowired
    private AccountRepository accountRepository;

    @MockBean
    private AccountService accountService;

    @Autowired
    private TaskService taskService;

    List<RenovationRecord> publicRecords;
    Account account;
    @Autowired
    private TaskRepository taskRepository;

    private long renovationID; // Example renovation ID for testing

    @BeforeEach
    public void setUp() {
        // Add test data using actual repositories
        Account account = new Account("bob@email.com", "bob", "bobson", "password", "spikyhair");
        accountRepository.save(account);
        Mockito.when(accountService.getAccountByEmail("bob@email.com")).thenReturn(account);

        // When record ownership is checked, force it to be owned by bob@gmail.com
        Mockito.when(accountService.checkRenovationRecordBelongsToUser(
                        Mockito.eq(account), Mockito.anyLong()))
                .thenReturn(true);



        List<String> recordNames = Arrays.asList("Public Renovation", "Public Upgrade", "Public Room Remodel", "Public Makeover", "Public Conversion");
        List<String> roomNames = Arrays.asList("Kitchen", "Bathroom", "Living Room", "Bedroom", "Garage");
        List<String> taskNames = Arrays.asList("Painting", "Flooring", "Cabinets", "Lighting", "Furniture");
        List<String> taskDescriptions = Arrays.asList("Paint walls", "Install new flooring", "Replace cabinets", "Upgrade lighting", "Add new furniture");
        List<LocalDate> taskDates = Arrays.asList(
                LocalDate.parse("2026-11-12"),
                LocalDate.parse("2027-11-12"),
                LocalDate.parse("2027-08-02"),
                LocalDate.parse("2028-01-01"),
                LocalDate.parse("2029-01-01"),
                LocalDate.parse("2029-05-01")
        );

        publicRecords = new ArrayList<>();

        for (int i = 0; i < 5; i++) {
            RenovationRecord record = createAndSavePublicRenovationRecord(account, recordNames, roomNames, taskNames, taskDescriptions, taskDates);
            publicRecords.add(record);
        }

        publicRecords.sort(Comparator.comparing(RenovationRecord::getCreatedTimestamp).reversed()); // newest first
        renovationID = publicRecords.get(0).getId(); // Example renovation ID for testing
    }

    @AfterEach
    void tearDown() {
        renovationRecordRepository.deleteAll();
        roomRepository.deleteAll();
        taskRepository.deleteAll();
        accountRepository.deleteAll();
    }

    private RenovationRecord createAndSavePublicRenovationRecord(Account account,
                                                                 List<String> recordNames,
                                                                 List<String> roomNames,
                                                                 List<String> taskNames,
                                                                 List<String> taskDescriptions,
                                                                 List<LocalDate> taskDates) {
        Random random = new Random();
        RenovationRecord renovationRecord = new RenovationRecord(
                recordNames.get(random.nextInt(recordNames.size())),
                "Renovation Record Description Goes Here",
                new ArrayList<>(),
                account,
                List.of()
        );
        renovationRecord.setIsPublic(true);

        LocalDate baseDate = LocalDate.now().minusDays(1); // yesterday
        LocalDateTime dateTime = baseDate.atStartOfDay()
                .plusHours(random.nextInt(24))
                .plusMinutes(random.nextInt(60))
                .plusSeconds(random.nextInt(60));
        renovationRecord.setCreatedTimestamp(dateTime);

        List<Room> rooms = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            Room room = new Room();
            room.setName(roomNames.get(random.nextInt(roomNames.size())));
            room.setRenovationRecord(renovationRecord);
            rooms.add(room);
        }

        List<Task> tasks = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            Task task = new Task();
            task.setName(taskNames.get(random.nextInt(taskNames.size())));
            task.setDescription(taskDescriptions.get(random.nextInt(taskDescriptions.size())));
            task.setDate(taskDates.get(random.nextInt(taskDates.size())));
            task.setRenovationRecord(renovationRecord);
            task.setRooms(rooms);
            tasks.add(task);
        }

        renovationRecord.setRooms(rooms);
        renovationRecord.setTasks(tasks);

        // Save records using the service
        renovationRecordService.save(renovationRecord);
        rooms.forEach(roomService::saveRoom);
        tasks.forEach(taskService::saveTask);

        return renovationRecord;
    }



    @Test
    @WithMockUser(roles = "CONFIRMED")
    public void testBrowseRenovationsPage_whenUserLoggedIn_AllPublicRecordsBelongToModel() throws Exception {
        MvcResult result = mockMvc.perform(get("/browseRenovationsPage"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("records"))
                .andReturn();

        ModelAndView mv = result.getModelAndView();
        Page<RenovationRecord> records = (Page<RenovationRecord>) mv.getModel().get("records");

        assertEquals(publicRecords, records.getContent());
    }

    @Test
    public void testBrowseRenovationsDetailsPage_whenNotLoggedIn_UserRedirectedToLogin() throws Exception {
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn(null);
        mockMvc.perform(get("/" + renovationID + "/browseRenovationDetails?page=1&pageSize=3"))
                .andExpect(status().isFound()) // 302 redirect
                .andExpect(redirectedUrl("/login"));
    }



    @Test
    @WithMockUser(roles = "CONFIRMED")
    public void testSetCreateRecordToPublic_SetRecordToPublic_RecordExistsInBrowseRenovations() throws Exception {
        Room room1 = new Room();
        room1.setName("Living Room");
        Room room2 = new Room();
        room2.setName("Bedroom");

        List<String> recordNames = List.of("Public Renovation");
        List<String> roomNames = List.of("Kitchen");
        List<String> taskNames = List.of("Painting");
        List<String> taskDescriptions = List.of("Paint walls");
        List<LocalDate> taskDates = List.of(LocalDate.parse("2026-11-12"));

        RenovationRecord createdRenovationRecord = createAndSavePublicRenovationRecord(
                account, recordNames, roomNames, taskNames, taskDescriptions, taskDates
        );

        publicRecords.add(createdRenovationRecord);
        publicRecords.sort(Comparator.comparing(RenovationRecord::getCreatedTimestamp).reversed()); // newest first

        MvcResult result = mockMvc.perform(get("/browseRenovationsPage"))
                .andExpect(status().isOk())
                .andExpect(view().name("browseRenovationsPage"))
                .andExpect(model().attributeExists("records"))
                .andReturn();

        ModelAndView mv = result.getModelAndView();
        Page<RenovationRecord> recordsPage = (Page<RenovationRecord>) mv.getModel().get("records");

        // Compare contents, ignoring pagination wrapper
        assertEquals(publicRecords, recordsPage.getContent());
    }



    @Test
    @WithMockUser(roles = "CONFIRMED")
    public void testSetCreateRecordToPublic_SetRecordToPrivate_RecordDoesNotExistInBrowseRenovations() throws Exception {
        Room room1 = new Room();
        room1.setName("Living Room");
        Room room2 = new Room();
        room2.setName("Bedroom");

        List<String> recordNames = List.of("Public Renovation");
        List<String> roomNames = List.of("Kitchen");
        List<String> taskNames = List.of("Painting");
        List<String> taskDescriptions = List.of("Paint walls");
        List<LocalDate> taskDates = List.of(LocalDate.parse("2026-11-12"));

        RenovationRecord createdRenovationRecord = createAndSavePublicRenovationRecord(
                account, recordNames, roomNames, taskNames, taskDescriptions, taskDates
        );

        publicRecords.add(createdRenovationRecord);
        publicRecords.sort(Comparator.comparing(RenovationRecord::getCreatedTimestamp).reversed());

        // Change to private and save
        createdRenovationRecord.setIsPublic(false);
        renovationRecordRepository.save(createdRenovationRecord);
        publicRecords.remove(createdRenovationRecord);

        MvcResult result = mockMvc.perform(get("/browseRenovationsPage"))
                .andExpect(status().isOk())
                .andExpect(view().name("browseRenovationsPage"))
                .andExpect(model().attributeExists("records"))
                .andReturn();

        ModelAndView mv = result.getModelAndView();
        Page<RenovationRecord> recordsPage = (Page<RenovationRecord>) mv.getModel().get("records");

        // Check that the private record is not in the list
        assertEquals(publicRecords, recordsPage.getContent());
    }



    @Test
    @WithMockUser(roles = "CONFIRMED")
    public void testNoPublicRecords_SetAllRecordsToPrivate_NoRecordsExistInBrowseRenovations() throws Exception {
        Room room1 = new Room();
        room1.setName("Living Room");
        Room room2 = new Room();
        room2.setName("Bedroom");

        List<String> recordNames = List.of("Public Renovation");
        List<String> roomNames = List.of("Kitchen");
        List<String> taskNames = List.of("Painting");
        List<String> taskDescriptions = List.of("Paint walls");
        List<LocalDate> taskDates = List.of(LocalDate.parse("2026-11-12"));

        RenovationRecord createdRenovationRecord = createAndSavePublicRenovationRecord(
                account, recordNames, roomNames, taskNames, taskDescriptions, taskDates
        );
        publicRecords.add(createdRenovationRecord);
        publicRecords.sort(Comparator.comparing(RenovationRecord::getCreatedTimestamp).reversed());

        // Set all records to private and remove from publicRecords
        createdRenovationRecord.setIsPublic(false);
        Iterator<RenovationRecord> iterator = publicRecords.iterator();
        while (iterator.hasNext()) {
            RenovationRecord record = iterator.next();
            record.setIsPublic(false);
            iterator.remove(); // Safely remove during iteration
        }

        MvcResult result = mockMvc.perform(get("/browseRenovationsPage"))
                .andExpect(status().isOk())
                .andExpect(view().name("browseRenovationsPage"))
                .andExpect(model().attributeExists("records"))
                .andReturn();

        ModelAndView mv = result.getModelAndView();
        Page<RenovationRecord> recordsPage = (Page<RenovationRecord>) mv.getModel().get("records");

        assertTrue(recordsPage.isEmpty(), "Expected no public records to be shown");
    }

    @Test
    @WithMockUser(roles = "CONFIRMED")
    void publicRecordPage_NonOwnerWithoutEmailAccessesPublicRecord_NoEditOrAddButtonsShown() throws Exception {
        Mockito.when(accountService.checkRenovationRecordBelongsToUser(
                        Mockito.eq(account), Mockito.anyLong()))
                .thenReturn(false);
        mockMvc.perform(get("/" + renovationID + "/browseRenovationDetails?page=1&pageSize=3"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("userOwnsRecord", is(false)))
                .andExpect(content().string(not(containsString("Edit Renovation Record"))))
                .andExpect(content().string(not(containsString("Edit Task"))))
                .andExpect(content().string(not(containsString("Add New Task"))))
                .andExpect(content().string(not(containsString("Add tags here"))));
    }

    @Test
    @WithMockUser(username = "zach@email.com", roles = "CONFIRMED")
    void publicRecordPage_NonOwnerWithEmailAccessesPublicRecord_NoEditOrAddButtonsShown() throws Exception {
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("zach@email.com");
        mockMvc.perform(get("/" + renovationID + "/browseRenovationDetails?page=1&pageSize=3"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("userOwnsRecord", is(false)))
                .andExpect(content().string(not(containsString("Edit Renovation Record"))))
                .andExpect(content().string(not(containsString("Edit Task"))))
                .andExpect(content().string(not(containsString("Add New Task"))))
                .andExpect(content().string(not(containsString("Add tags here"))));
    }

    @Test
    @WithMockUser(username = "someone@email.com", roles = "UNCONFIRMED")
    void publicRecordPage_unconfirmedUser_UserRedirectedToLogin() throws Exception {
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("someone@email.com");

        mockMvc.perform(get("/" + renovationID + "/browseRenovationDetails?page=1&pageSize=3"))
                .andExpect(status().isFound()) // 302 redirect
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(username = "bob@email.com", roles = "CONFIRMED")
    void privateRecordPage_ConfirmedOwner_UserCanEdit() throws Exception {
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");

        RenovationRecord record = publicRecords.get(0);
        Long recordID = record.getId();
        record.setIsPublic(false);
        renovationRecordRepository.save(record);

        mockMvc.perform(get("/" + recordID + "/browseRenovationDetails?page=1&pageSize=3"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("userOwnsRecord", is(true)))
                .andExpect(content().string((containsString("Edit Renovation Record"))))
                .andExpect(content().string((containsString("Edit Task"))))
                .andExpect(content().string((containsString("Add New Task"))))
                .andExpect(content().string((containsString("Add tags here"))));
    }

    @Test
    @WithMockUser(username = "debra@email.com", roles = "CONFIRMED")
    void privateRecordPage_ConfirmedNonOwner_UserCannotAccess404Raised() throws Exception {
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("debra@email.com");

        RenovationRecord record = publicRecords.get(0);
        Long recordID = record.getId();
        record.setIsPublic(false);
        renovationRecordRepository.save(record);

        mockMvc.perform(get("/" + recordID + "/browseRenovationDetails?page=1&pageSize=3"))
                .andExpect(status().isNotFound());
    }



    @Test
    @WithMockUser(username = "bob@email.com", roles = "CONFIRMED")
    void publicRecordPage_showsEditAndAddButtons_toOwner() throws Exception {
        Mockito.when(accountService.getCurrentUserEmail()).thenReturn("bob@email.com");

        System.out.println(((renovationRecordService.getRenovationRecordById(renovationID)).getAccount()).getEmail());
        mockMvc.perform(get("/" + renovationID + "/browseRenovationDetails?page=1&pageSize=3"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("userOwnsRecord", is(true)))
                .andExpect(content().string((containsString("Edit Renovation Record"))))
                .andExpect(content().string((containsString("Edit Task"))))
                .andExpect(content().string((containsString("Add New Task"))))
                .andExpect(content().string((containsString("Add tags here"))));
    }

    @Test
    @WithMockUser(roles = "CONFIRMED")
    void browseDetails_InvalidTaskPaginationParams_HandlesOk() throws Exception {
        mockMvc.perform(get("/" + renovationID + "/browseRenovationDetails?page=-1&pageSize=-1"))
                .andExpect(status().isOk());
    }


}