package nz.ac.canterbury.seng302.homehelper.controller;

import nz.ac.canterbury.seng302.homehelper.entity.RenovationRecord;
import nz.ac.canterbury.seng302.homehelper.service.RenovationRecordService;
import nz.ac.canterbury.seng302.homehelper.service.TagService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/moderation")
public class TagModerationController {
    private RenovationRecordService renovationRecordService;
    private TagService tagService;
    private final RestTemplate restTemplate;

    @Value("${PERSPECTIVE_API_KEY}")
    private String apiKey;

    public TagModerationController(RenovationRecordService renovationRecordService,
                                   TagService tagService,
                                   RestTemplate restTemplate) {
        this.renovationRecordService = renovationRecordService;
        this.tagService = tagService;
        this.restTemplate = restTemplate;
    }

    /**
     * Calls Perspective API with tag name entered by user which creates a profanity score.
     * @param request Request passed to the fetch call in JS
     * @return API profanity scores
     */
    @PostMapping("/analyse")
    public ResponseEntity<Map<String, Object>> analyse(@RequestBody Map<String, String> request) {
        String text = request.get("text");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> body = Map.of(
                "comment", Map.of("text", text),
                "languages", List.of("en"),
                "requestedAttributes", Map.of(
                        "TOXICITY", Map.of(),
                        "INSULT", Map.of(),
                        "PROFANITY", Map.of(),
                        "IDENTITY_ATTACK", Map.of(),
                        "THREAT", Map.of(),
                        "SEVERE_TOXICITY", Map.of()
                )
        );

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
        String url = "https://commentanalyzer.googleapis.com/v1alpha1/comments:analyze?key=" + apiKey;

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);
            return ResponseEntity.ok(response.getBody());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Perspective API failed"));
        }
    }

    /**
     * Endpoint that is called on manually moderate tags by checking against the words list.
     * @param tagName tag name entered by user
     * @param renovationId associated renovation record Id
     * @return Response Entity with a boolean if the tag is valid it is true, otherwise false.
     */
    @PostMapping("/checkTagValidation")
    public ResponseEntity<Map<String, String>> checkTagValidation(@RequestParam String tagName,
                                                                  @RequestParam Long renovationId) {
        RenovationRecord renovationRecord = renovationRecordService.getRenovationRecordById(renovationId);
        Map<String, String> result = tagService.isValidTag(tagName, renovationRecord.getTags());
        return ResponseEntity.ok(result);
    }
}

