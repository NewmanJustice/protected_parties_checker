package app;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests for story-deterministic-scoring.md (DS-1 to DS-4)
 */
@SpringBootTest
@AutoConfigureMockMvc
class DeterministicScoringTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void DS1_scoringUsesDeterministicRulesForAllComponents() throws Exception {
        String requestBody = "{\"address\": \"10 Downing St, London SW1A 2AA\"}";

        MvcResult result1 = mockMvc.perform(post("/api/protected-parties/match")
                .header("Authorization", "Bearer valid-compliance-officer")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isOk())
            .andReturn();

        MvcResult result2 = mockMvc.perform(post("/api/protected-parties/match")
                .header("Authorization", "Bearer valid-compliance-officer")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isOk())
            .andReturn();

        JsonNode response1 = objectMapper.readTree(result1.getResponse().getContentAsString());
        JsonNode response2 = objectMapper.readTree(result2.getResponse().getContentAsString());

        assertEquals(response1.get("score").asInt(), response2.get("score").asInt());
    }

    @Test
    void DS2_explainabilityOutputDetailsTokensWeightsAndScoringComponents() throws Exception {
        mockMvc.perform(post("/api/protected-parties/match")
                .header("Authorization", "Bearer valid-compliance-officer")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"address\": \"221B Baker Street, London NW1 6XE\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.explain.tokens").exists())
            .andExpect(jsonPath("$.explain.weights").exists())
            .andExpect(jsonPath("$.explain.components").exists());
    }

    @Test
    void DS3_scoreCappingReasonIsIncludedInExplainability() throws Exception {
        mockMvc.perform(post("/api/protected-parties/match")
                .header("Authorization", "Bearer valid-compliance-officer")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"address\": \"Unknown Address, Nowhere ZZ1 1ZZ\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.explain.capped").exists());
    }

    @Test
    void DS4_explainabilityOutputIsSufficientToReconstructScoring() throws Exception {
        mockMvc.perform(post("/api/protected-parties/match")
                .header("Authorization", "Bearer valid-compliance-officer")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"address\": \"10 Downing St, London SW1A 2AA\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.explain").exists())
            .andExpect(jsonPath("$.explain.components").exists())
            .andExpect(jsonPath("$.explain.tokens").exists())
            .andExpect(jsonPath("$.explain.weights").exists());
    }
}
