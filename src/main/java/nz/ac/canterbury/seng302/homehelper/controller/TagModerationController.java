package nz.ac.canterbury.seng302.homehelper.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/moderation")
public class TagModerationController {

    @Value("${PERSPECTIVE_API_KEY}")
    private String apiKey;

    @PostMapping("/analyse")
    public ResponseEntity<Map<String, Object>> analyze(@RequestBody Map<String, String> request) {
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
            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);
            return ResponseEntity.ok(response.getBody());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Perspective API failed"));
        }
    }
}

