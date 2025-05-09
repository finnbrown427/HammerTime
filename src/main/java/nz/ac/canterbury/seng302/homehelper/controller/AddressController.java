package nz.ac.canterbury.seng302.homehelper.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/address")
public class AddressController {

    @Value("${LOCATIONIQ_API_KEY}")
    private String apiKey;

    @GetMapping("/search")
    public List<Map<String, Object>> searchAddress(@RequestParam String query) {
        String viewbox = "172.153015,-43.903829,173.196716,-43.272206";
        String url = String.format(
                "https://us1.locationiq.com/v1/search.php?key=%s&q=%s&format=json&viewbox=%s&bounded=0",
                apiKey, query, viewbox
                //TODO check json format thing and debug until it works
        );

        RestTemplate restTemplate = new RestTemplate();
        return restTemplate.getForObject(url, List.class);
    }
}
