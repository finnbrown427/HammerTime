package nz.ac.canterbury.seng302.homehelper.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/address")
public class AddressController {

    @Value("${locationiq.api-key}")
    private String apiKey;

    @GetMapping("/search")
    public ResponseEntity<?> searchAddress(@RequestParam String query) {
        try {
            if (query == null || query.trim().length() < 2 || !query.matches(".*[a-zA-Z].*")) {
                return ResponseEntity.ok(List.of());
            }

            String viewbox = "172.153015,-43.903829,173.196716,-43.272206";
            String url = String.format(
                    "https://us1.locationiq.com/v1/search.php?key=%s&q=%s&format=json&viewbox=%s&bounded=0&addressdetails=1",
                    apiKey, query, viewbox
            );


            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<List> response = restTemplate.getForEntity(url, List.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                List<Map<String, Object>> results = response.getBody();
                if (results == null || results.isEmpty()) {
                    return ResponseEntity.ok(List.of());
                }
                return ResponseEntity.ok(results);
            } else {
                return ResponseEntity.ok(List.of());
            }

        } catch (Exception e) {
            System.err.println("LocationIQ API error: " + e.getMessage());
            return ResponseEntity.ok(List.of());
        }
    }
}
