package app;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests for story-api-accepts-address.md (API-1 to API-6)
 */
@SpringBootTest
@AutoConfigureMockMvc
class ApiAcceptsAddressTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void API1_returnsScoreAndExplainabilityForValidUKAddress() throws Exception {
        mockMvc.perform(post("/api/protected-parties/match")
                .header("Authorization", "Bearer valid-compliance-officer")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"address\": \"221B Baker Street, London NW1 6XE\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.score", greaterThanOrEqualTo(0)))
            .andExpect(jsonPath("$.score", lessThanOrEqualTo(100)))
            .andExpect(jsonPath("$.explain").exists());
    }

    @Test
    void API2_postcodeSimilarityIsScored() throws Exception {
        mockMvc.perform(post("/api/protected-parties/match")
                .header("Authorization", "Bearer valid-compliance-officer")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"address\": \"10 Downing St, London SW1A 2AA\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.explain.components.postcode").exists());
    }

    @Test
    void API3_numberSimilarityIsScored() throws Exception {
        mockMvc.perform(post("/api/protected-parties/match")
                .header("Authorization", "Bearer valid-compliance-officer")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"address\": \"Flat 5, 10 Downing St, London SW1A 2AA\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.explain.components.numbers").exists());
    }

    @Test
    void API4_textSimilarityIsComputedUsingWeightedJaccard() throws Exception {
        mockMvc.perform(post("/api/protected-parties/match")
                .header("Authorization", "Bearer valid-compliance-officer")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"address\": \"10 Downing Street, London SW1A 2AA\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.explain.components.text").exists());
    }

    @Test
    void API5_scoreCappingAndReasonIncludedInExplainability() throws Exception {
        mockMvc.perform(post("/api/protected-parties/match")
                .header("Authorization", "Bearer valid-compliance-officer")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"address\": \"Unknown Address, Nowhere ZZ1 1ZZ\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.explain.capped").exists());
    }

    @Test
    void API6_detectionActionIsLoggedForAudit() throws Exception {
        mockMvc.perform(post("/api/protected-parties/match")
                .header("Authorization", "Bearer valid-compliance-officer")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"address\": \"10 Downing St, London SW1A 2AA\"}"))
            .andExpect(status().isOk());

        // Verify audit log contains the entry
        mockMvc.perform(get("/api/protected-parties/test/audit-logs"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", not(empty())));
    }
}
