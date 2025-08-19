package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.Before;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.repository.AccountRepository;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.TagService;
import nz.ac.canterbury.seng302.homehelper.cucumber.TestContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.io.UnsupportedEncodingException;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class AddAndRemoveTagsFeature {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountService accountService;

    @Autowired
    private RenovationRecordService renovationRecordService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TagService tagService;

    @Autowired
    private TestContext context;

    private MvcResult result;
    private MockHttpSession session;
    private Long renovationRecordId;

    private RenovationRecord renovationRecord;
    private String firstTagName;

    @Before
    public void tearDown() {
        accountRepository.deleteAll();
    }

    @And("there is an existing renovation record with name {string}, description {string}, and list of tags with names {string}. The renovation record has no rooms or tasks, for user with email {string}")
    public void there_is_an_existing_record_with_name_description_tags_for_user(String renovationRecordName, String renovationDescription, String listOfTagNames, String userEmail) {
        Account account = accountService.getAccountByEmail(userEmail);
        RenovationRecord tempRenovationRecord = new RenovationRecord(renovationRecordName, renovationDescription, null, account, null);

        List<String> names = Arrays.stream(listOfTagNames.split(","))
                .map(String::trim)
                .toList();

        List<Tag> tags = names.stream()
                .map(name -> {
                    Tag t = new Tag(name);
                    t.addRenovationRecord(tempRenovationRecord);
                    return tagService.saveTag(t);
                })
                .collect(Collectors.toList());

        firstTagName = names.get(0);

        tempRenovationRecord.setTags(tags);

        renovationRecordService.addRenovationRecord(tempRenovationRecord);
        renovationRecordId = tempRenovationRecord.getId();
        renovationRecord = tempRenovationRecord;
    }

    @And("the user is logged successfully into user {string} with password {string}")
    public void i_successfully_log_into_user(String username, String password) throws Exception {
        result = mockMvc.perform(post("/login")
                                         .param("username", username)
                                         .param("password", password)
                                         .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        session = (MockHttpSession) result.getRequest().getSession(false);
        assertNotNull(session);
        assertEquals("/confirmation", result.getResponse().getRedirectedUrl());
        
        context.setSession(session);
    }

    @Given("I am on the renovation details page for the existing record, I can see a list of tags with names {string}")
    public void i_am_on_the_renovation_details_page_for_the_existing_record(String listOfTagNames) throws Exception {
        result = mockMvc.perform(get("/" + renovationRecordId + "/renovationDetails")
                                         .session(session)
                                         .with(csrf()))
                .andExpect(status().isOk())
                .andReturn();

        String html = result.getResponse().getContentAsString();

        for(String expectedTag : listOfTagNames.split(",")) {
            String trimmed = expectedTag.trim();
            assertTrue(html.contains(trimmed));
        }
    }


    @When("I click a little \"x\" icon next to the first tag")
    public void i_click_the_x_icon_next_to_the_tag() throws Exception {
        String html = result.getResponse().getContentAsString();

        Pattern p = Pattern.compile("<input[^>]+name=\"tags\"[^>]+value=\"[^:]+:(\\d+)\"");
        Matcher m = p.matcher(html);
        assertTrue(m.find());
        int firstTagId = Integer.parseInt(m.group(1));

        mockMvc.perform(post("/removeTag")
                                .with(csrf())
                                .param("tagId", String.valueOf(firstTagId))
                                .param("renovationId", String.valueOf(renovationRecordId)))
                .andExpect(status().isOk())
                .andExpect(content().string("Tag removed successfully!"));
    }

    @Transactional
    @Then("only that tag is removed both from the ui and from that renovation record")
    public void the_tag_is_removed_both_from_the_tag_and_renovation_record() throws Exception {
        MvcResult mvcResult = mockMvc.perform(get("/" + renovationRecordId + "/renovationDetails")
                                                      .session(session)
                                                      .with(csrf()))
                .andExpect(status().isOk())
                .andReturn();

        String html = mvcResult.getResponse().getContentAsString();
        assertFalse(html.contains(firstTagName));

        RenovationRecord updatedRecord = renovationRecordService.getRenovationRecordById(renovationRecord.getId());
        assertFalse(updatedRecord.getTags().stream().anyMatch(t -> t.getName().equals(firstTagName)));
    }

    @When("I input a tag with inappropriate name {string}")
    public void i_input_a_inappropriate_tag_name(String tagName) throws Exception {
        result = mockMvc.perform(post("/addTag")
                                         .session(session)
                                         .with(csrf())
                                         .param("tagName", tagName)
                                         .param("renovationId", String.valueOf(renovationRecordId)))
                .andReturn();
    }

    @Transactional
    @Then("the tag with name {string} is not added to the renovation record, and I receive an error message telling me that my tag is not following the system language standards")
    public void tag_not_added_and_error_message_shown(String tagNameToCheck) throws UnsupportedEncodingException {
        assertEquals(400, result.getResponse().getStatus());

        String responseBody = result.getResponse().getContentAsString();
        assertTrue(responseBody.contains("Tag is not following the system language standards"));

        RenovationRecord updatedRecord = renovationRecordService.getRenovationRecordById(renovationRecordId);
        assertFalse(updatedRecord.getTags().stream().anyMatch(tag -> tag.getName().equalsIgnoreCase(tagNameToCheck)));
    }

//    AC2

    @When("I add the invalid tag {string}")
    public void i_add_the_invalid_tag(String invalidTag) throws Exception {
        result = mockMvc.perform(post("/addTag")
                                         .session(session)
                                         .with(csrf())
                                         .param("tagName", invalidTag)
                                         .param("renovationId", String.valueOf(renovationRecordId)))
                .andReturn();
        assertEquals(400, result.getResponse().getStatus());
    }

    @Then("an error message saying {string} is displayed")
    public void an_error_message_saying_is_displayed(String errorMessage) throws Exception {
        assertEquals(400, result.getResponse().getStatus());

        String responseBody = result.getResponse().getContentAsString();
        assertTrue(responseBody.contains(errorMessage));
    }

    @Transactional
    @Then("the tag is not added to the renovation record with name {string}")
    public void the_tag_is_not_added_to_the_renovation_record_with_name(String tagName) {
        RenovationRecord updatedRecord = renovationRecordService.getRenovationRecordById(renovationRecordId);
        assertFalse(updatedRecord.getTags().stream().anyMatch(tag -> tag.getName().equalsIgnoreCase(tagName)));
    }

    //    AC3
    @Transactional
    @Given("renovation record with name {string} is marked as public.")
    public void renovation_record_with_name_is_marked_as_public(String renovationRecordName) {
        RenovationRecord retrievedRecord = renovationRecordService.getAllRenovationRecords().stream().filter(r -> Objects.equals(r.getName(), renovationRecordName)).toList().get(0);
        retrievedRecord.setIsPublic(true);
        renovationRecord = retrievedRecord;
        renovationRecordId = retrievedRecord.getId();
        renovationRecordService.save(retrievedRecord);
    }

    @When("I am logged in as user with email {string} and password {string} and view the public record")
    public void i_am_logged_in_as_user_with_email_and_password_and_view_the_public_record(String email, String password) throws Exception {
        result = mockMvc.perform(post("/login")
                                         .param("username", email)
                                         .param("password", password)
                                         .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        session = (MockHttpSession) result.getRequest().getSession(false);
        assertNotNull(session);
        assertEquals("/confirmation", result.getResponse().getRedirectedUrl());

        result = mockMvc.perform(get("/" + renovationRecordId + "/browseRenovationDetails")
                                         .session(session)
                                         .with(csrf()))
                .andExpect(status().isOk())
                .andReturn();
    }

    @Then("I can see tags with names {string} and {string}")
    public void i_can_see_tags_with_names_and(String tagName1, String tagName2) throws UnsupportedEncodingException {
        String html = result.getResponse().getContentAsString();
        assertTrue(html.contains(tagName1.trim().toLowerCase()));
        assertTrue(html.contains(tagName2.trim().toLowerCase()));
    }

//    AC5

    @Transactional
    @Given("I add {string} to renovation record {string}")
    public void i_add_to_renovation_record(String tag5, String renovationName) throws Exception {
        result = mockMvc.perform(post("/addTag")
                                         .session(session)
                                         .with(csrf())
                                         .param("tagName", tag5)
                                         .param("renovationId", String.valueOf(renovationRecordId)))
                .andReturn();
        assertEquals(201, result.getResponse().getStatus());
        renovationRecord = renovationRecordService.getRenovationRecordById(renovationRecordId);

        assertEquals(5, renovationRecord.getTags().size());
    }

    @Transactional
    @When("I try to add {string} to renovation record {string}")
    public void i_try_to_add_to_renovation_record(String tag6, String renovationName) throws Exception {
        result = mockMvc.perform(post("/addTag")
                                         .session(session)
                                         .with(csrf())
                                         .param("tagName", tag6)
                                         .param("renovationId", String.valueOf(renovationRecordId)))
                .andReturn();
    }

    @Transactional
    @Then("The tag is not added to renovation record {string}")
    public void the_tag_is_not_added_to_renovation_record(String renovationName) {
        renovationRecord = renovationRecordService.getRenovationRecordById(renovationRecordId);
        assertEquals(5, renovationRecord.getTags().size());
    }

    @Transactional
    @Then("error message {string} is displayed")
    public void error_message_is_displayed(String errorMessage) throws Exception {
        assertEquals(400, result.getResponse().getStatus());

        String responseBody = result.getResponse().getContentAsString();
        assertTrue(responseBody.contains(errorMessage));
    }
}