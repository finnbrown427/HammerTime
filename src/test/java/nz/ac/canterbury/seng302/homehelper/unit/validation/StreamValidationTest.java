package nz.ac.canterbury.seng302.homehelper.unit.validation;

import nz.ac.canterbury.seng302.homehelper.validation.StreamValidator;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.ui.Model;

import static org.junit.jupiter.api.Assertions.*;

public class StreamValidationTest {
    public static final int MAX_STREAM_TITLE_LENGTH = 256;
    public static final int MAX_STREAM_DESCRIPTION_LENGTH = 512;

    private final StreamValidator validator = new StreamValidator();

    @Test
    void testIsInvalidStreamGenre_emptyGenre_returnsTrue() {
        Model model = Mockito.mock(Model.class);
        assertTrue(validator.isInvalidStreamGenre("", model));
    }

    @Test
    void testIsInvalidStreamGenre_nullGenre_returnsTrue() {
        Model model = Mockito.mock(Model.class);
        assertTrue(validator.isInvalidStreamGenre(null, model));
    }

    @Test
    void testIsInvalidStreamGenre_nonEmptyGenre_returnsFalse() {
        Model model = Mockito.mock(Model.class);
        assertFalse(validator.isInvalidStreamGenre("Action", model));
    }

    @Test
    void testIsInvalidStreamTitle_emptyTitle_returnsTrue() {
        Model model = Mockito.mock(Model.class);
        assertTrue(validator.isInvalidStreamTitle("", model));
    }

    @Test
    void testIsInvalidStreamTitle_nullTitle_returnsTrue() {
        Model model = Mockito.mock(Model.class);
        assertTrue(validator.isInvalidStreamTitle(null, model));
    }

    @Test
    void testIsInvalidStreamTitle_longTitle_returnsTrue() {
        Model model = Mockito.mock(Model.class);
        String longTitle = "a".repeat(MAX_STREAM_TITLE_LENGTH + 1);
        assertTrue(validator.isInvalidStreamTitle(longTitle, model));
    }

    @Test
    void testIsInvalidStreamTitle_validTitle_returnsFalse() {
        Model model = Mockito.mock(Model.class);
        String validTitle = "Valid Stream Title";
        assertFalse(validator.isInvalidStreamTitle(validTitle, model));
    }

    @Test
    void testIsInvalidStreamTitle_maxLength_returnsFalse() {
        Model model = Mockito.mock(Model.class);
        String title = "a".repeat(MAX_STREAM_TITLE_LENGTH);
        assertFalse(validator.isInvalidStreamTitle(title, model));
    }

    @Test
    void testIsInvalidStreamDescription_emptyDescription_returnsTrue() {
        Model model = Mockito.mock(Model.class);
        assertTrue(validator.isInvalidStreamDescription("", model));
    }

    @Test
    void testIsInvalidStreamDescription_nullDescription_returnsTrue() {
        Model model = Mockito.mock(Model.class);
        assertTrue(validator.isInvalidStreamDescription(null, model));
    }

    @Test
    void testIsInvalidStreamDescription_longDescription_returnsTrue() {
        Model model = Mockito.mock(Model.class);
        String longDesc = "a".repeat(MAX_STREAM_DESCRIPTION_LENGTH + 1);
        assertTrue(validator.isInvalidStreamDescription(longDesc, model));
    }

    @Test
    void testIsInvalidStreamDescription_validDescription_returnsFalse() {
        Model model = Mockito.mock(Model.class);
        String validDesc = "This is a valid stream description.";
        assertFalse(validator.isInvalidStreamDescription(validDesc, model));
    }

    @Test
    void testIsInvalidStreamDescription_maxLength_returnsFalse() {
        Model model = Mockito.mock(Model.class);
        String desc = "a".repeat(MAX_STREAM_DESCRIPTION_LENGTH);
        assertFalse(validator.isInvalidStreamDescription(desc, model));
    }
}
