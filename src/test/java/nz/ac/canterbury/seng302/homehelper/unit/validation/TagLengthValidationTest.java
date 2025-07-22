package nz.ac.canterbury.seng302.homehelper.unit.validation;

import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.validation.TagValidator;
import nz.ac.canterbury.seng302.homehelper.validation.ValidationLimits;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class TagValidatorTest {

    private TagValidator validator;

    static class TagLengthValidationTest extends TagValidator {
        @Override
        public void loadConfigs() {
            // Do this to mock the loading of the profanity list, as is not used in these tests.
        }
    }

    @BeforeEach
    void setUp() {
        validator = new TagLengthValidationTest();
    }

    @Test
    void whenTagNameTooLong_thenErroredTrueAndLengthMessage() {
        int max = ValidationLimits.MAX_TAG_LENGTH;
        String tooLong = "x".repeat(max + 1);
        List<Tag> emptyList = Collections.emptyList();

        Map<String, String> result = validator.validateTag(tooLong, emptyList);

        assertEquals("true",  result.get("errored"), "errored flag should be 'true'");
        assertEquals(
                "Tag name cannot not exceed " + max + " characters",
                result.get("message"),
                "message should mention the MAX_TAG_LENGTH"
        );
    }

    @Test
    void whenTagNameTooLong_superLongTag_thenErroredTrueAndLengthMessage() {
        int max = ValidationLimits.MAX_TAG_LENGTH;
        String tooLong = "x".repeat(max + 1000);
        List<Tag> emptyList = Collections.emptyList();

        Map<String, String> result = validator.validateTag(tooLong, emptyList);

        assertEquals("true",  result.get("errored"), "errored flag should be 'true'");
        assertEquals(
                "Tag name cannot not exceed " + max + " characters",
                result.get("message"),
                "message should mention the MAX_TAG_LENGTH"
        );
    }

    @Test
    void testLongTagName_tagNameAtMaxLength_thenNoError() {
        int max = ValidationLimits.MAX_TAG_LENGTH;
        String exactlyMax = "y".repeat(max);
        List<Tag> emptyList = Collections.emptyList();

        Map<String, String> result = validator.validateTag(exactlyMax, emptyList);

        assertEquals("false", result.get("errored"));
        assertEquals("",      result.get("message"));
    }

    @Test
    void testValidTagName_tagNameAtValidLength_thenNoError() {
        String niceTag = "i love seng302";
        List<Tag> emptyList = Collections.emptyList();

        Map<String, String> result = validator.validateTag(niceTag, emptyList);

        assertEquals("false", result.get("errored"));
        assertEquals("",      result.get("message"));
    }
}
