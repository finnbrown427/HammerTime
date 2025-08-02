package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.After;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Room;
import nz.ac.canterbury.seng302.homehelper.entity.Task;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RenovationRecordRepository;
import nz.ac.canterbury.seng302.homehelper.repository.RoomRepository;
import nz.ac.canterbury.seng302.homehelper.repository.TaskRepository;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.TaskService;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class AddTaskIconFeature {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountService accountService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private RenovationRecordRepository renovationRecordRepository;

    @Autowired
    private RenovationRecordService renovationRecordService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private RoomRepository roomRepository;

    private MockHttpSession session;
    private MvcResult result;

    private Long renovationRecordId;
    private Long taskId;

    private static final String ICON_PATH = "new-icon.png";
    private static final String DEFAULT_ICON_PATH = "wrench-adjustable-circle.svg";
    private static final String STREET_ADDRESS = "12 Ilam road";
    private static final String SUBURB = "Redwood";
    private static final String CITY = "Christchurch";
    private static final String COUNTRY = "New Zealand";
    private static final String POSTCODE = "1234";

    private static final String USERNAME = "spikyhair";





    @After
    public void tearDown() {
        accountRepository.deleteAll();
    }

    @Given("I create a user with first name {string}, last name {string}, email {string} and password {string} and confirm the account")
    public void i_create_a_new_user(String firstName, String lastName, String email, String password, String username) throws Exception {
        Account account = new Account(email, firstName, lastName, password, USERNAME);
        accountService.addAccount(account);
        account.grantAuthority("ROLE_CONFIRMED");
        String confirmationCode = account.getConfirmationCode();
        accountService.confirmAccount(account, confirmationCode, null);
        result = mockMvc.perform(post("/login")
                        .param("username", email)
                        .param("password", password)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        session = (MockHttpSession) result.getRequest().getSession(false);
        assertNotNull(session);
        assertEquals("/confirmation", result.getResponse().getRedirectedUrl());
    }

    @Given("I am on the edit renovation task page")
    public void i_am_on_the_edit_renovation_task_page() throws Exception {
        mockMvc.perform(post("/editRenovationTask/{id}", 1)
                        .session(session)
                        .with(csrf()))
                .andReturn();
    }

    @And("I have an owned renovation record titled {string} with a task")
    public void iHaveAnOwnedRenovationRecordTitledWithATask(String renovationName) throws Exception {
        Room room1 = new Room();
        room1.setName("Living Room");
        Room room2 = new Room();
        room2.setName("Bedroom");
        room1 = roomRepository.save(room1);
        room2 = roomRepository.save(room2);

        result = mockMvc.perform(post("/createRenovationRecord")
                        .session(session)
                        .param("name", renovationName)
                        .param("renovationDescription", "Living room renovation")
                        .param("rooms", room1.getName(), room2.getName())
                        .param("streetAddress", STREET_ADDRESS)
                        .param("suburb", SUBURB)
                        .param("city", CITY)
                        .param("country",COUNTRY)
                        .param("postcode", POSTCODE)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        session = (MockHttpSession) result.getRequest().getSession(false);

        List<RenovationRecord> records = renovationRecordRepository.findAll();
        for (RenovationRecord record : records) {
            renovationRecordId = record.getId();
        }

        RenovationRecord renovationRecord = renovationRecordService.getRenovationRecordById(renovationRecordId);
        Assertions.assertEquals("/" + renovationRecord.getId() + "/renovationDetails", result.getResponse().getRedirectedUrl());

        Task task1 = new Task(renovationRecord, "Task 1", "Task 1 description", List.of(room1), LocalDate.now());
        renovationRecord.setTasks(List.of(task1));
        taskService.saveTask(task1);
        renovationRecordRepository.save(renovationRecord);
        taskId = task1.getId();
        assertNotNull(taskRepository.findById(taskId));
    }

    @When("I select a new icon and click confirm")
    public void i_select_a_new_icon_and_click_confirm() throws Exception {
        mockMvc.perform(post("/setTaskIcon")
                        .param("taskId", taskId.toString())
                        .param("iconFilename", ICON_PATH)
                        .session(session)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andReturn();
    }

    @Then("The selected icon updated for the task")
    public void the_selected_icon_updated_for_the_task() {
        String iconPath = taskService.getTaskById(taskId).getIcon();
        assertEquals(ICON_PATH, iconPath);
    }

    @When("I click the remove button")
    public void i_click_the_remove_button() throws Exception {
        mockMvc.perform(post("/removeTaskIcon")
                        .param("taskId", taskId.toString())
                        .session(session)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andReturn();
    }

    @Then("The selected icon is removed and the default icon \\(wrench) is displayed")
    public void the_selected_icon_is_removed_and_the_default_icon_wrench_is_displayed() {
        String iconPath = taskService.getTaskById(taskId).getIcon();
        assertEquals(DEFAULT_ICON_PATH, iconPath);
    }


}