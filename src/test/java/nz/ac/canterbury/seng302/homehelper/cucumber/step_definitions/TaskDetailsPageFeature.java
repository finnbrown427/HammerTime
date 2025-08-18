package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.cucumber.TestContext;
import nz.ac.canterbury.seng302.homehelper.entity.*;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.TagService;
import nz.ac.canterbury.seng302.homehelper.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.io.UnsupportedEncodingException;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class TaskDetailsPageFeature {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountService accountService;

    @Autowired
    private RenovationRecordService renovationRecordService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TaskService taskService;

    @Autowired
    private TestContext context;

    private Long renovationRecordId;
    private Long taskId;

    @Before
    @After
    public void tearDown() {
        accountRepository.deleteAll();
        context.clearContext();
    }



    @And("there is an existing public renovation record with name {string}, description {string}, and no tags. The renovation record has no rooms or tasks, for user with email {string}")
    public void there_is_an_existing_public_record_with_name_description_for_user(String renovationRecordName, String renovationDescription, String userEmail) {
        Account account = accountService.getAccountByEmail(userEmail);
        RenovationRecord tempRenovationRecord = new RenovationRecord(renovationRecordName, renovationDescription, null, account, null);
        tempRenovationRecord.setIsPublic(true);

        renovationRecordService.addRenovationRecord(tempRenovationRecord);
        renovationRecordId = tempRenovationRecord.getId();
    }

    @And("user {string} adds a task with name {string} and description {string} to their existing renovation record")
    public void user_adds_task_with_name_description_to_record(String userEmail, String taskName, String taskDescription) {
        RenovationRecord renovationRecord = renovationRecordService.getRenovationRecordById(renovationRecordId);

        Task task = new Task(renovationRecord, taskName, taskDescription, List.of(), null);
        taskService.saveTask(task);

        taskId = task.getId();
    }

    @Given("I am on the task details page for the task with name {string} linked")
    public void iAmOnTheTaskDetailsPageForTheTaskWithNameLinked(String taskName) throws Exception {
        MvcResult result = mockMvc.perform(get("/taskDetails/" + taskId)
                        .session(context.getSession())
                        .with(csrf()))
                .andExpect(status().isOk())
                .andReturn();
        
        context.setMvcResult(result);
        
        // Verify we're on the correct page by checking the task name is displayed
        String html = result.getResponse().getContentAsString();
        assertTrue(html.contains(taskName));
    }

    @When("I click the back to renovation record button")
    public void i_go_back_to_renovation_record() throws Exception {
        MvcResult result = mockMvc.perform(get("/" + renovationRecordId + "/renovationDetails")
                        .session(context.getSession())
                        .with(csrf()))
                .andExpect(status().isOk())
                .andReturn();

        context.setMvcResult(result);
    }

    @Then("I am taken back to the Renovation Record Details page for the renovation record with name {string}")
    public void iAmTakenBackToTheRenovationRecordDetailsPageForTheRenovationRecordWithNameAndTheTaskPaginationRemainsTheSame(String renovationRecordName) throws UnsupportedEncodingException {
        String html = context.getMvcResult().getResponse().getContentAsString();

        assertTrue(html.contains(renovationRecordName));
        
        assertTrue(html.contains("test task"));
    }

    @Given("I have previously searched for public renovation records with query {string} on page {int}")
    public void iHavePreviouslySearchedForPublicRenovationRecordsWithQueryOnPage(String searchQuery, int pageNumber) {
        context.getSession().setAttribute("searchContext", Map.of(
                "query", searchQuery,
                "tags", List.of(),
                "page", pageNumber,
                "pageSize", 1
        ));
    }

    @When("I am on the task details page for the task with name {string} linked from search")
    public void iAmOnTheTaskDetailsPageForTheTaskWithNameLinkedFromSearch(String taskName) throws Exception {
        MvcResult result = mockMvc.perform(get("/taskDetails/" + taskId)
                        .session(context.getSession())
                        .with(csrf()))
                .andExpect(status().isOk())
                .andReturn();
        
        context.setMvcResult(result);
        
        String html = result.getResponse().getContentAsString();
        assertTrue(html.contains(taskName));
    }

    @Then("I am taken back to the Renovation Record Details page for the renovation record with name {string} and there is a back to search results button")
    public void iAmTakenBackToTheRenovationRecordDetailsPageForTheRenovationRecordWithNameAndTheTaskPaginationRemainsTheSameAndThereIsABackToSearchResultsButton(String renovationRecordName) throws Exception {
        MvcResult result = mockMvc.perform(get("/" + renovationRecordId + "/renovationDetails?isSearching=true")
                        .session(context.getSession())
                        .with(csrf()))
                .andExpect(status().isOk())
                .andReturn();

        context.setMvcResult(result);
        
        String html = result.getResponse().getContentAsString();
        
        assertTrue(html.contains(renovationRecordName));
        assertTrue(html.contains("Back to search results"));
    }

    @And("the back to search results button remembers my previous query {string} and page number {int}")
    public void theBackToSearchResultsButtonRemembersMyPreviousQueryAndPageNumber(String query, int pageNumber) throws Exception {
        MvcResult result = mockMvc.perform(get("/" + renovationRecordId + "/renovationDetails?isSearching=true")
                        .session(context.getSession())
                        .with(csrf()))
                .andExpect(status().isOk())
                .andReturn();

        context.setMvcResult(result);
        
        String html = result.getResponse().getContentAsString();

        assertTrue(html.contains("<a href=\"/renovationSearchResultsPage?query=" + query + "&amp;page=" + pageNumber + "&amp;pageSize=1"));
    }
}
