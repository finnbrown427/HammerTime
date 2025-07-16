package nz.ac.canterbury.seng302.homehelper.unit.controller;

import nz.ac.canterbury.seng302.homehelper.controller.TagModerationController;
import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.entity.Tag;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.TagService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class TagModerationControllerTest {

    @InjectMocks
    private TagModerationController tagModerationController;

    @Mock
    private RenovationRecordService renovationRecordService;

    @Mock
    private TagService tagService;

    @Mock
    private RestTemplate restTemplate;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        tagModerationController = new TagModerationController(renovationRecordService, tagService, restTemplate);
    }

    @Test
    void analyze_returnsToxicityScoresFromPerspectiveAPI_noErrorReceived() {
        String text = "some input";
        String url = "https://commentanalyzer.googleapis.com/v1alpha1/comments:analyze?key=null"; // key not set

        Map<String, Object> mockResponse = Map.of(
                "attributeScores", Map.of(
                        "TOXICITY", Map.of("summaryScore", Map.of("value", 0.8))
                )
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        when(restTemplate.postForEntity(eq(url), any(), eq(Map.class)))
                .thenReturn(new ResponseEntity<>(mockResponse, HttpStatus.OK));

        ResponseEntity<Map<String, Object>> response = tagModerationController.analyze(Map.of("text", text));

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().containsKey("attributeScores"));
    }

    @Test
    void analyze_returnsInternalServerError_onException() {
        when(restTemplate.postForEntity(anyString(), any(), eq(Map.class)))
                .thenThrow(new RuntimeException("API down"));

        ResponseEntity<Map<String, Object>> response = tagModerationController.analyze(Map.of("text", "bad tag"));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Perspective API failed", response.getBody().get("error"));
    }

    @Test
    void checkTagValidation_validTag_returnsTrue() {
        String tagName = "kitchen";
        Long renovationId = 42L;

        RenovationRecord mockRecord = mock(RenovationRecord.class);
        List<Tag> existingTags = List.of(new Tag("bathroom"), new Tag("bedroom"));

        when(renovationRecordService.getRenovationRecordById(renovationId)).thenReturn(mockRecord);
        when(mockRecord.getTags()).thenReturn(existingTags);

        Map<String, String> validationResult = Map.of("isValid", "true");
        when(tagService.isValidTag(tagName, existingTags)).thenReturn(validationResult);

        ResponseEntity<Map<String, String>> response = tagModerationController.checkTagValidation(tagName, renovationId);

        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals("true", response.getBody().get("isValid"));
    }


    @Test
    void checkTagValidation_invalidTag_returnsFalse() {
        // Arrange
        String tagName = "!!!";
        Long renovationId = 43L;

        RenovationRecord mockRecord = mock(RenovationRecord.class);
        List<Tag> existingTags = List.of(new Tag("bathroom"), new Tag("bedroom"));

        when(renovationRecordService.getRenovationRecordById(renovationId)).thenReturn(mockRecord);
        when(mockRecord.getTags()).thenReturn(existingTags);

        Map<String, String> validationResult = Map.of("isValid", "false");
        when(tagService.isValidTag(tagName, existingTags)).thenReturn(validationResult);

        ResponseEntity<Map<String, String>> response = tagModerationController.checkTagValidation(tagName, renovationId);

        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
        assertEquals("false", response.getBody().get("isValid"));
    }

}
