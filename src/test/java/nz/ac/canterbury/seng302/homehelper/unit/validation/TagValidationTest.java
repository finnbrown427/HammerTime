package nz.ac.canterbury.seng302.homehelper.unit.validation;

import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.validation.TagValidator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class TagValidationTest {

    private static TagValidator validator;

    @BeforeAll
    public static void setUp() {
        validator = new TagValidator();
    }

    @ParameterizedTest
    @CsvSource({
            // Profanity words and phrases (expected true)
            "'fuck', true",
            "'shit', true",
            "'ass', true",
            "'bitch', true",
            "'cunt', true",
            "'damn', true",
            "'piss', true",
            "'fucker', true",
            "'shitter', true",
            "'asshole', true",
            "'bitches', true",
            "'damnit', true",
            "'goddamn', true",
            "'motherfucker', true",
            "'cocksucker', true",
            // Variations and case sensitivity
            "'FUCK', true",
            "'ShIt', true",
            "'AsS', true",
            "'BITCH', true",
            // Phrases
            "'son of a bitch', true",

            // With spaces, symbols, numbers, etc.
            "'f u c k', true",
            "'s h i t', true",
            "'a s s', true",
            "'b i t c h', true",
            "'f.u.c.k', true",
            "'s-h-i-t', true",
            "'a_s_s', true",
            "'b*tch', true",
            "'fu(k', true",
            "'sh1t', true",
            "'a55', true",
            "'b1tch', true",
            "'$hit', true",
            "'f u ( k', true",
            "'s.h 1 t', true",
            "'a_5_s', true",
            // Profanity within sentences
            "'fuck this tag', true",
            "'this tag is shit', true",
            "'ass tag', true",
            "'tag bitch', true",
            "'this is a fuck tag', true",
            "'a tag with shit in it', true",
            "'middle ass tag', true",
            "'tag with bitch in the middle', true",
            "'this is a fucking tag', true",
            "'another MotherfuCking tag', true",
            // Punctuation normalization
            "'fuck!', true",
            "'shit?', true",
            "'ass.', true",
            "'bitch,', true",
            // Leading/trailing spaces
            "' fuck ', true",
            "' shit ', true",
            "' ass ', true",
            "' bitch ', true",
            // Multiple profanities
            "'fuck shit ass', true",
            "'bitch cunt whore', true",
            "'crap', true",
            "'crappy', true",
            "'crapulous', false",
            "'dickens', false",
            "'picking', false",
            "'titanium', false",
            "'fart', false",
            "'farting', false",
            "'suck', false",
            "'sucker', false",
            "'passenger', false",
            "'passerby', false",
            "'assistant', false",
            "'classroom', false",
            "'cautionary', false",
            "'butterfly', false",
            "'massive', false",
            "'massive attack', false",
            "'fascist', false",
            "'bastardize', false",
            "'assailant', false",
            "'assiduous', false",
            "'assumption', false",
            "'f&*$k', false"
    })
    public void testProfanityTags(String tag, boolean expected) {
        boolean result = validator.isProfaneTag(tag);
        assertEquals(expected, result, "Failed on input: " + tag);
    }

    @ParameterizedTest
    @CsvSource({
            // Non-profanity words (expected false)
            "'scunthorpe', false",
            "'assume', false",
            "'hell', false",
            "'manipulate', false",
            "'what the hell', false",
            // Profanity words (expected true)
            "'shit', true",
            "'bastard', true",
            "'damn', true",
            "'asshole', true",
            "'fuck', true",
            "'motherfucker', true",
            "'bitch', true",
            "'cunt', true",
            "'bollocks', true",
            "'damn it', true",
            "'son of a bitch', true",
            "'goddamn', true",
            "'piss', true",
            "'dick', true",
            "'pussy', true",
            "'tits', true",
            // Edge cases and similar words
            "'ass', true",
            "'assorted', false",
            "'class', false",
            "'pass', false",
            "'passion', false",
            "'bitchy', true",
            "'cunting', false",
            "'mothering', false",
            "'shitload', true",
            "'bullshit', true",
            "'screw', false",
            "'damnation', false",
            "'wanker', true",
            "'twat', true",
            "'prick', true",
            "'assassin', false",
            "'titan', false",
            "'pimple', false",
            "'fart', false",
            "'farting', false",
            "'suck', false",
            "'sucker', false",
    })
    public void testCleanTags(String tag, boolean expected) {
        boolean result = validator.isProfaneTag(tag);
        assertEquals(expected, result, "Failed on input: " + tag);
    }


    @ParameterizedTest
    @CsvSource({
            "valid tag, false",
            "ff, false",
            "23, true",
            "%^$$, true",
            "34&&hjsdf, false",
            " , true",
            "f, true"
    })
    public void testTagIsInvalidFormat(String tag, boolean expected) {
        List<Tag> tagArray = List.of();
        Map<String, String> result = validator.validateTag(tag, tagArray);
        assertEquals(expected, Boolean.valueOf(result.get("errored")), "Failed on input: " + tag);
    }
}

