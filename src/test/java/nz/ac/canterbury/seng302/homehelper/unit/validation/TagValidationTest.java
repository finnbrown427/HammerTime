package nz.ac.canterbury.seng302.homehelper.unit.validation;

import io.cucumber.java.BeforeAll;
import nz.ac.canterbury.seng302.homehelper.validation.TagValidator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TagValidationTest {
    public static TagValidator validator;

    @BeforeAll
    public static void setUp() {
        validator = new TagValidator();
        validator.loadConfigs();
    }

    @Test
    public void TagValidationTester() {
        assertTrue(validator.isProfaneTag("fuck"));
        assertTrue(validator.isProfaneTag("shit"));
        assertTrue(validator.isProfaneTag("ass"));
        assertTrue(validator.isProfaneTag("bitch"));
        assertTrue(validator.isProfaneTag("cunt"));
        assertTrue(validator.isProfaneTag("damn"));
        assertTrue(validator.isProfaneTag("hell"));
        assertTrue(validator.isProfaneTag("piss"));

        // Variations and Related Terms
        assertTrue(validator.isProfaneTag("fucker"));
        assertTrue(validator.isProfaneTag("shitter"));
        assertTrue(validator.isProfaneTag("asshole"));
        assertTrue(validator.isProfaneTag("bitches"));
        assertTrue(validator.isProfaneTag("damnit"));
        assertTrue(validator.isProfaneTag("goddamn"));
        assertTrue(validator.isProfaneTag("motherfucker")); // Assuming your method name is consistent
        assertTrue(validator.isProfaneTag("cocksucker"));

        // Case Sensitivity (Should be caught by lowercase conversion)
        assertTrue(validator.isProfaneTag("FUCK"));
        assertTrue(validator.isProfaneTag("ShIt"));
        assertTrue(validator.isProfaneTag("AsS"));
        assertTrue(validator.isProfaneTag("BITCH"));

        // Multiple Word Tags (Requires appropriate handling in your validator)
        // This assumes your validator can detect profanity within phrases.
        // If your validator only checks individual words after tokenization,
        // you might need to remove some of these or adjust your validator.
        assertTrue(validator.isProfaneTag("son of a bitch"));
        assertTrue(validator.isProfaneTag("what the hell")); // Assuming "hell" is on your list

        // Spaces within Profanity
        assertTrue(validator.isProfaneTag("f u c k"));
        assertTrue(validator.isProfaneTag("s h i t"));
        assertTrue(validator.isProfaneTag("a s s"));
        assertTrue(validator.isProfaneTag("b i t c h"));

        // Special Characters within Profanity (Requires normalization)
        assertTrue(validator.isProfaneTag("f.u.c.k"));
        assertTrue(validator.isProfaneTag("s-h-i-t"));
        assertTrue(validator.isProfaneTag("a_s_s"));
        assertTrue(validator.isProfaneTag("b@tch"));

        // Numbers within Profanity (Leet Speak - Requires normalization/substitution handling)
        assertTrue(validator.isProfaneTag("fu(k"));
        assertTrue(validator.isProfaneTag("sh1t"));
        assertTrue(validator.isProfaneTag("a55"));
        assertTrue(validator.isProfaneTag("b1tch"));
        assertTrue(validator.isProfaneTag("$hit"));

        // Mixed Special Characters, Spaces, and Numbers
        assertTrue(validator.isProfaneTag("f u ( k"));
        assertTrue(validator.isProfaneTag("s.h 1 t"));
        assertTrue(validator.isProfaneTag("a_5_s"));
        assertTrue(validator.isProfaneTag("b @ 1 t c h"));

        // Profanity at the Beginning/End of a Tag
        assertTrue(validator.isProfaneTag("fuck this tag"));
        assertTrue(validator.isProfaneTag("this tag is shit"));
        assertTrue(validator.isProfaneTag("ass tag"));
        assertTrue(validator.isProfaneTag("tag bitch"));

        // Profanity in the Middle of a Tag
        assertTrue(validator.isProfaneTag("this is a fuck tag"));
        assertTrue(validator.isProfaneTag("a tag with shit in it"));
        assertTrue(validator.isProfaneTag("middle ass tag"));
        assertTrue(validator.isProfaneTag("tag with bitch in the middle"));

        // Tags with Punctuation (Requires normalization)
        assertTrue(validator.isProfaneTag("fuck!"));
        assertTrue(validator.isProfaneTag("shit?"));
        assertTrue(validator.isProfaneTag("ass."));
        assertTrue(validator.isProfaneTag("bitch,"));

        // Tags with Leading/Trailing Spaces (Requires trimming)
        assertTrue(validator.isProfaneTag(" fuck "));
        assertTrue(validator.isProfaneTag(" shit "));
        assertTrue(validator.isProfaneTag(" ass "));
        assertTrue(validator.isProfaneTag(" bitch "));

        // Tags with Mixed Profanity and Non-Profanity
        assertTrue(validator.isProfaneTag("awesome tag with a fuck"));
        assertTrue(validator.isProfaneTag("a little shit in this otherwise good tag"));

        // Tags with Multiple Profanities
        assertTrue(validator.isProfaneTag("fuck shit ass"));
        assertTrue(validator.isProfaneTag("bitch cunt whore"));

        // Note: The following cases (substrings) should ideally NOT be flagged
        // if they are legitimate words. If your current implementation flags them,
        // you'll need to refine your logic (e.g., use word boundaries in regex).
         assertFalse(validator.isProfaneTag("scunthorpe"));
         assertFalse(validator.isProfaneTag("assume"));
         assertFalse(validator.isProfaneTag("manipulate"));
    }
}
