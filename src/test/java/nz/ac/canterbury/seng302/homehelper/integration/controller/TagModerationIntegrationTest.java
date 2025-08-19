package nz.ac.canterbury.seng302.homehelper.integration.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestTemplate;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;



@SpringBootTest
@AutoConfigureMockMvc
class TagModerationIntegrationTest {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private MockMvc mockMvc;

    @Value("${PERSPECTIVE_API_KEY}")
    private String apiKey;

    private MockRestServiceServer mockServer;

    @BeforeEach
    void setUp() {
        mockServer = MockRestServiceServer.createServer(restTemplate);
    }

    @Test
    void TestAnalyseModerationToxicityScore_APIReturnsToxicityScore_CorrectlyReturnsToxicityScore() throws Exception {
        // Expected API response
        String perspectiveApiResponse = """
            {
              "attributeScores": {
                "TOXICITY": {
                  "summaryScore": {
                    "value": 0.6
                  }
                }
              }
            }
        """;
        mockServer.expect(requestTo("https://commentanalyzer.googleapis.com/v1alpha1/comments:analyze?key=" + apiKey))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(perspectiveApiResponse, MediaType.APPLICATION_JSON));

        mockMvc.perform(post("/moderation/analyse")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\": \"This is a comment\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attributeScores.TOXICITY.summaryScore.value").value(0.6));

        mockServer.verify();
    }

    @Test
    void TestAnalyseModerationInsultScore_APIReturnsInsultScore_CorrectlyReturnsInsultScore() throws Exception {
        // Expected API response
        String perspectiveApiResponse = """
            {
              "attributeScores": {
                "INSULT": {
                  "summaryScore": {
                    "value": 0.1
                  }
                }
              }
            }
        """;
        mockServer.expect(requestTo("https://commentanalyzer.googleapis.com/v1alpha1/comments:analyze?key=" + apiKey))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(perspectiveApiResponse, MediaType.APPLICATION_JSON));

        mockMvc.perform(post("/moderation/analyse")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\": \"This is another comment\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attributeScores.INSULT.summaryScore.value").value(0.1));

        mockServer.verify();
    }

    @Test
    void TestAnalyseModerationProfanityScore_APIReturnsProfanityScore_CorrectlyReturnsProfanityScore() throws Exception {
        // Expected API response
        String perspectiveApiResponse = """
            {
              "attributeScores": {
                "PROFANITY": {
                  "summaryScore": {
                    "value": 0.9
                  }
                }
              }
            }
        """;
        mockServer.expect(requestTo("https://commentanalyzer.googleapis.com/v1alpha1/comments:analyze?key=" + apiKey))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(perspectiveApiResponse, MediaType.APPLICATION_JSON));

        mockMvc.perform(post("/moderation/analyse")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\": \"Profane comment\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attributeScores.PROFANITY.summaryScore.value").value(0.9));

        mockServer.verify();
    }

    @Test
    void TestAnalyseModerationIdentityAttackScore_APIReturnsIdentityAttackScore_CorrectlyReturnsIdentityAttackScore() throws Exception {
        // Expected API response
        String perspectiveApiResponse = """
            {
              "attributeScores": {
                "IDENTITY_ATTACK": {
                  "summaryScore": {
                    "value": 0.2
                  }
                }
              }
            }
        """;
        mockServer.expect(requestTo("https://commentanalyzer.googleapis.com/v1alpha1/comments:analyze?key=" + apiKey))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(perspectiveApiResponse, MediaType.APPLICATION_JSON));

        mockMvc.perform(post("/moderation/analyse")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\": \"Identity comment\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attributeScores.IDENTITY_ATTACK.summaryScore.value").value(0.2));

        mockServer.verify();
    }

    @Test
    void TestAnalyseModerationThreatScore_APIReturnsThreatScore_CorrectlyReturnsThreatScore() throws Exception {
        // Expected API response
        String perspectiveApiResponse = """
            {
              "attributeScores": {
                "THREAT": {
                  "summaryScore": {
                    "value": 0.1
                  }
                }
              }
            }
        """;
        mockServer.expect(requestTo("https://commentanalyzer.googleapis.com/v1alpha1/comments:analyze?key=" + apiKey))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(perspectiveApiResponse, MediaType.APPLICATION_JSON));

        mockMvc.perform(post("/moderation/analyse")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\": \"Threat comment\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attributeScores.THREAT.summaryScore.value").value(0.1));

        mockServer.verify();
    }

    @Test
    void TestAnalyseModerationSevereToxicityScore_APIReturnsSevereToxicityScore_CorrectlyReturnsSevereToxicityScore() throws Exception {
        // Expected API response
        String perspectiveApiResponse = """
            {
              "attributeScores": {
                "SEVERE_TOXICITY": {
                  "summaryScore": {
                    "value": 0.7
                  }
                }
              }
            }
        """;
        mockServer.expect(requestTo("https://commentanalyzer.googleapis.com/v1alpha1/comments:analyze?key=" + apiKey))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(perspectiveApiResponse, MediaType.APPLICATION_JSON));

        mockMvc.perform(post("/moderation/analyse")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\": \"SEVERE toxic comment\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attributeScores.SEVERE_TOXICITY.summaryScore.value").value(0.7));

        mockServer.verify();
    }

    @Test
    void TestAnalyseModeration_AllScores_APIReturnsAllScores_CorrectlyReturnsAllScores() throws Exception {
        String perspectiveApiResponse = """
        {
          "attributeScores": {
            "TOXICITY": { "summaryScore": { "value": 0.6 } },
            "INSULT": { "summaryScore": { "value": 0.1 } },
            "PROFANITY": { "summaryScore": { "value": 0.9 } },
            "IDENTITY_ATTACK": { "summaryScore": { "value": 0.2 } },
            "THREAT": { "summaryScore": { "value": 0.1 } },
            "SEVERE_TOXICITY": { "summaryScore": { "value": 0.7 } }
          }
        }
    """;

        mockServer.expect(requestTo("https://commentanalyzer.googleapis.com/v1alpha1/comments:analyze?key=" + apiKey))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(perspectiveApiResponse, MediaType.APPLICATION_JSON));

        mockMvc.perform(post("/moderation/analyse")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\": \"Comprehensive comment\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.attributeScores.TOXICITY.summaryScore.value").value(0.6))
                .andExpect(jsonPath("$.attributeScores.INSULT.summaryScore.value").value(0.1))
                .andExpect(jsonPath("$.attributeScores.PROFANITY.summaryScore.value").value(0.9))
                .andExpect(jsonPath("$.attributeScores.IDENTITY_ATTACK.summaryScore.value").value(0.2))
                .andExpect(jsonPath("$.attributeScores.THREAT.summaryScore.value").value(0.1))
                .andExpect(jsonPath("$.attributeScores.SEVERE_TOXICITY.summaryScore.value").value(0.7));

        mockServer.verify();
    }

    @Test
    void TestAnalyseModeration_APIReturns500_ControllerHandlesGracefully() throws Exception {
        mockServer.expect(requestTo("https://commentanalyzer.googleapis.com/v1alpha1/comments:analyze?key=" + apiKey))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));

        mockMvc.perform(post("/moderation/analyse")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\": \"Error case\"}"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("Perspective API failed"));

        mockServer.verify();
    }

    @Test
    void TestAnalyseModeration_APITimeout_ControllerHandlesGracefully() throws Exception {
        mockServer.expect(requestTo("https://commentanalyzer.googleapis.com/v1alpha1/comments:analyze?key=" + apiKey))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withException(new java.net.SocketTimeoutException("Timeout")));

        mockMvc.perform(post("/moderation/analyse")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\": \"Timeout case\"}"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("Perspective API failed"));

        mockServer.verify();
    }

    @Test
    void TestAnalyseModeration_APIInvalidJson_ControllerHandlesGracefully() throws Exception {
        String invalidJson = "{invalid-json";

        mockServer.expect(requestTo("https://commentanalyzer.googleapis.com/v1alpha1/comments:analyze?key=" + apiKey))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(invalidJson, MediaType.APPLICATION_JSON));

        mockMvc.perform(post("/moderation/analyse")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\": \"Invalid JSON case\"}"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("Perspective API failed"));

        mockServer.verify();
    }




}
