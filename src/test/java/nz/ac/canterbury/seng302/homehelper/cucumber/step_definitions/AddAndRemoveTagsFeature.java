package nz.ac.canterbury.seng302.homehelper.cucumber.step_definitions;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import nz.ac.canterbury.seng302.homehelper.entity.Account;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.service.AccountService;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.TagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static org.hamcrest.Matchers.containsString;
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
    private TagService tagService;

    private MvcResult result;
    private MockHttpSession session;
    private Long renovationRecordId;

    private RenovationRecord renovationRecord;
    private String firstTagName;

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
    }

    @Given("I am on the renovation details page for the existing record, I can see a list of tags with names {string}")
    public void i_am_on_the_renovation_details_page_for_the_existing_record(String listOfTagNames) throws Exception {
        result = mockMvc.perform(get("/" + renovationRecordId + "/renovationDetails")
                        .session(session)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andReturn();

        String html = result.getResponse().getContentAsString();

        for (String expectedTag : listOfTagNames.split(",")) {
            String trimmed = expectedTag.trim();
            assertTrue(html.contains(trimmed));
        }
    }

    @Transactional
    @Given("The record has tags named {string} and {string}")
    public void the_record_has_tags_named(String string, String string2) {
        renovationRecord.setTags(new ArrayList<>());

        Tag tag1 = tagService.saveTag(new Tag(string));
        Tag tag2 = tagService.saveTag(new Tag(string2));

        renovationRecord.addTag(tag1);
        renovationRecord.addTag(tag2);

        renovationRecordService.save(renovationRecord);

        assertEquals(2, renovationRecordService.getRenovationRecordById(renovationRecordId).getTags().size());
    }

    @Then("I am on the renovation details page for the existing record {string}, I can see a list of tags with names {string} and {string}")
    public void i_am_on_the_renovation_details_page_for_the_existing_record_i_can_see_a_list_of_tags_with_names(String recordName, String tag1, String tag2) throws Exception {
        result = mockMvc.perform(get("/" + renovationRecordId + "/renovationDetails")
                        .session(session)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string((containsString(tag1))))
                .andExpect(content().string((containsString(tag2))))
                .andReturn();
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
        System.out.println(responseBody);
        assertTrue(responseBody.contains(errorMessage));
    }

    @Transactional
    @Then("the tag is not added to the renovation record with name {string}")
    public void the_tag_is_not_added_to_the_renovation_record_with_name(String tagName) {
        RenovationRecord updatedRecord = renovationRecordService.getRenovationRecordById(renovationRecordId);
        assertFalse(updatedRecord.getTags().stream().anyMatch(tag -> tag.getName().equalsIgnoreCase(tagName)));
    }


    @Given("I add {string}")
    public void i_add(String tag5) throws Exception {
        result = mockMvc.perform(post("/addTag")
                        .session(session)
                        .with(csrf())
                        .param("tagName", tag5)
                        .param("renovationId", String.valueOf(renovationRecordId)))
                .andReturn();
        assertEquals(200, result.getResponse().getStatus());
    }

    @Transactional
    @When("I try to add {string}")
    public void i_try_to_add(String tag6) throws Exception {
        result = mockMvc.perform(post("/addTag")
                        .session(session)
                        .with(csrf())
                        .param("tagName", tag6)
                        .param("renovationId", String.valueOf(renovationRecordId)))
                .andReturn();
    }

    @Transactional
    @Then("error message {string} is displayed")
    public void error_message_is_displayed(String errorMessage) throws Exception {
        assertEquals(400, result.getResponse().getStatus());

        String responseBody = result.getResponse().getContentAsString();
        assertTrue(responseBody.contains(errorMessage));
    }

    @Given("renovation record with name {string} is marked as public.")
    public void renovation_record_with_name_is_marked_as_public(String string) {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

    @Given("I am on the renovation details page for the existing record {string}, I can see a list of tags with names {string}")
    public void i_am_on_the_renovation_details_page_for_the_existing_record_i_can_see_a_list_of_tags_with_names(String string, String string2) {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }


    @When("I click on {string}")
    public void i_click_on(String string) {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

    @Then("the input is cleared")
    public void the_input_is_cleared() {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

    @Then("Error Message {string} is displayed to the user")
    public void error_message_is_displayed_to_the_user(String string) {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

    @Then("{string} is added to renovation record {string}")
    public void is_added_to_renovation_record(String string, String string2) {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }



    @Then("I cannot add another tag")
    public void i_cannot_add_another_tag() {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }


    @Given("{string} is not part of any tags in the tag list saved")
    public void is_not_part_of_any_tags_in_the_tag_list_saved(String string) {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

    @When("I click the {string} button")
    public void i_click_the_button(String string) {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

    @Then("this tag is added to the database in lowercase")
    public void this_tag_is_added_to_the_database_in_lowercase() {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

    @Then("The tag appears in the autocomplete list when {string} is typed")
    public void the_tag_appears_in_the_autocomplete_list_when_is_typed(String string) {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

    @Then("The suggestions include {string} and {string}")
    public void the_suggestions_include_and(String string, String string2) {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

    @When("I type in the string {string}")
    public void i_type_in_the_string(String string) {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

    @Given("I type in {string}")
    public void i_type_in(String string) {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

    @Given("Message for error {string} is displayed")
    public void message_for_error_is_displayed(String string) {
        // Write code here that turns the phrase above into concrete actions
        throw new io.cucumber.java.PendingException();
    }

}