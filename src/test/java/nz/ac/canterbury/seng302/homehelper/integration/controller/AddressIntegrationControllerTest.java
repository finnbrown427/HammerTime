package nz.ac.canterbury.seng302.homehelper.integration.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

@SpringBootTest
@AutoConfigureMockMvc
public class AddressIntegrationControllerTest {

    @Value("${geoapify.api-key}")
    private String geoapifyApiKey;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RestTemplate restTemplate;

    private MockRestServiceServer mockServer;

    @BeforeEach
    public void setUp() {
        mockServer = MockRestServiceServer.createServer(restTemplate);
    }

    @Test
    public void testSearchAddress_validQueryNoResults_returnEmptyArray() throws Exception {
        mockServer.expect(requestTo("https://api.geoapify.com/v1/ipinfo?apiKey=" + geoapifyApiKey))
                .andRespond(withSuccess("{\"country\":\"NZ\",\"city\":{\"name\":\"Christchurch\"},\"location\":{\"latitude\":-43.5321,\"longitude\":172.6362}}", MediaType.APPLICATION_JSON));

        mockServer.expect(requestTo("https://api.geoapify.com/v1/geocode/autocomplete?text=test&bias=proximity:172.636200,-43.532100&limit=10&apiKey=" + geoapifyApiKey))
                .andRespond(withSuccess("{\"features\":[]}", MediaType.APPLICATION_JSON));

        mockMvc.perform(get("/api/address/search")
                        .param("query", "test"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray());

        mockServer.verify();
    }

    @Test
    public void testSearchAddress_validQueryWithResults_returnResults() throws Exception {
        mockServer.expect(requestTo("https://api.geoapify.com/v1/ipinfo?apiKey=" + geoapifyApiKey))
                .andRespond(withSuccess("{\"country\":\"NZ\",\"city\":{\"name\":\"Christchurch\"},\"location\":{\"latitude\":-43.5321,\"longitude\":172.6362}}", MediaType.APPLICATION_JSON));

        mockServer.expect(requestTo("https://api.geoapify.com/v1/geocode/autocomplete?text=test&bias=proximity:172.636200,-43.532100&limit=10&apiKey=" + geoapifyApiKey))
                .andRespond(withSuccess("{\"features\":[{\"properties\":{\"formatted\":\"Test Address, Christchurch, New Zealand\"}}]}", MediaType.APPLICATION_JSON));

        mockMvc.perform(get("/api/address/search")
                        .param("query", "test"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0][0].properties.formatted").value("Test Address, Christchurch, New Zealand"));
        mockServer.verify();
    }

    @Test
    public void testSearchAddress_invalidQuery_returnEmptyArray() throws Exception {
        mockMvc.perform(get("/api/address/search")
                        .param("query", ""))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    public void testSearchAddress_validQueryWithMultipleResults_returnsResults() throws Exception {
        mockServer.expect(requestTo("https://api.geoapify.com/v1/ipinfo?apiKey=" + geoapifyApiKey))
                .andRespond(withSuccess("{\"country\":\"NZ\",\"city\":{\"name\":\"Christchurch\"},\"location\":{\"latitude\":-43.5321,\"longitude\":172.6362}}", MediaType.APPLICATION_JSON));

        mockServer.expect(requestTo("https://api.geoapify.com/v1/geocode/autocomplete?text=test&bias=proximity:172.636200,-43.532100&limit=10&apiKey=" + geoapifyApiKey))
                .andRespond(withSuccess("{\"features\":[{\"properties\":{\"formatted\":\"Test Address 1, Christchurch, New Zealand\"}},{\"properties\":{\"formatted\":\"Test Address 2, Christchurch, New Zealand\"}}]}", MediaType.APPLICATION_JSON));

        mockMvc.perform(get("/api/address/search")
                        .param("query", "test"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0][0].properties.formatted").value("Test Address 1, Christchurch, New Zealand"))
                .andExpect(jsonPath("$[0][1].properties.formatted").value("Test Address 2, Christchurch, New Zealand"));
        mockServer.verify();
    }

    @Test
    public void testSearchAddress_apiThrowsException_returnsEmptyArray() throws Exception {
        mockServer.expect(requestTo("https://api.geoapify.com/v1/ipinfo?apiKey=" + geoapifyApiKey))
                .andRespond(request -> {
                    throw new RuntimeException("Simulated API error");
                });

        mockMvc.perform(get("/api/address/search")
                        .param("query", "test"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    //ChatGPT helped add this test to get 100% coverage
    @Test
    public void testSearchAddress_validQueryButMissingFeatures_returnsEmptyList() throws Exception {
        mockServer.expect(requestTo("https://api.geoapify.com/v1/ipinfo?apiKey=" + geoapifyApiKey))
                .andRespond(withSuccess("""
                {
                    "country": "NZ",
                    "city": {"name": "Christchurch"},
                    "location": {"latitude": -43.5321, "longitude": 172.6362}
                }
            """, MediaType.APPLICATION_JSON));

        mockServer.expect(requestTo("https://api.geoapify.com/v1/geocode/autocomplete?text=test&bias=proximity:172.636200,-43.532100&limit=10&apiKey=" + geoapifyApiKey))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));

        mockMvc.perform(get("/api/address/search")
                        .param("query", "test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));

        mockServer.verify();
    }


}