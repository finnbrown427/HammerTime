package nz.ac.canterbury.seng302.homehelper.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/address")
public class AddressController {

    @Value("${geoapify.api-key}")
    private String geoapifyApiKey;

    private final RestTemplate restTemplate;
    private static final Logger logger = LoggerFactory.getLogger(AddressController.class);

    // Default coordinates for Christchurch, New Zealand
    private double lat = -43.5321;
    private double lon = 172.6362;

    private static final Pattern LETTER_PATTERN = Pattern.compile("[a-zA-Z]");

    public AddressController(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchAddress(@RequestParam String query) {
        try {
            if (query == null || query.trim().length() < 2 || !LETTER_PATTERN.matcher(query).find()) {
                return ResponseEntity.ok(List.of());
            }

            // Get location from Geoapify's IP info
            String ipInfoUrl = String.format("https://api.geoapify.com/v1/ipinfo?apiKey=%s", geoapifyApiKey);
            Map<String, Object> ipInfo = restTemplate.getForObject(ipInfoUrl, Map.class);

            String cityName = "";

            // Extract country and city info from IP info
            if (ipInfo != null && ipInfo.containsKey("country") && ipInfo.containsKey("city")) {
                Map<String, Object> city = (Map<String, Object>) ipInfo.get("city");
                if (city.get("name") instanceof String retrievedCityName) {
                    cityName = retrievedCityName;
                }
            }

            // Extract latitude and longitude from IP info
            if (ipInfo != null && ipInfo.containsKey("location")) {
                Map<String, Object> location = (Map<String, Object>) ipInfo.get("location");
                if (location.get("latitude") instanceof Number && location.get("longitude") instanceof Number) {
                    lat = ((Number) location.get("latitude")).doubleValue();
                    lon = ((Number) location.get("longitude")).doubleValue();
                }
            }

            // Call Geoapify autocomplete API with bias
            String autocompleteUrl = String.format(
                    "https://api.geoapify.com/v1/geocode/autocomplete?text=%s&bias=proximity:%.6f,%.6f&limit=10&apiKey=%s",
                    query, lon, lat, geoapifyApiKey
            );

            ResponseEntity<Map> response = restTemplate.getForEntity(autocompleteUrl, Map.class);

            if (response.getStatusCode().is2xxSuccessful()) {
                Map<String, Object> responseBody = response.getBody();
                if (responseBody != null && responseBody.containsKey("features")) {
                    List<?> features = (List<?>) responseBody.get("features");
                    return ResponseEntity.ok(List.of(features, cityName));
                }
            }

        } catch (Exception e) {
            logger.error("Geoapify error occurred during address search", e);
            return ResponseEntity.ok(List.of());
        }

        return ResponseEntity.ok(List.of());
    }
}