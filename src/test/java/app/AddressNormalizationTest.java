package app;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests for story-address-normalization.md (AN-1 to AN-4)
 */
@SpringBootTest
@AutoConfigureMockMvc
class AddressNormalizationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void AN1_addressIsNormalizedAsPerSystemRules() throws Exception {
        mockMvc.perform(post("/api/protected-parties/match")
                .header("Authorization", "Bearer valid-compliance-officer")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"address\": \"10 Downing St., London SW1A 2AA\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.explain.normalized").value("10 DOWNING STREET LONDON SW1A 2AA"));
    }

    @Test
    void AN2_protectedPartyDataIsNormalizedTokenizedAtLoad() throws Exception {
        mockMvc.perform(get("/api/protected-parties/test/protected-data")
                .header("Authorization", "Bearer valid-compliance-officer"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].normalized").exists())
            .andExpect(jsonPath("$[0].tokens").exists());
    }

    @Test
    void AN3_tokenizationExtractsPostcodeNumbersText() throws Exception {
        mockMvc.perform(post("/api/protected-parties/match")
                .header("Authorization", "Bearer valid-compliance-officer")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"address\": \"221B Baker Street, London NW1 6XE\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.explain.tokens.postcode").value("NW1 6XE"))
            .andExpect(jsonPath("$.explain.tokens.numbers[0]").value("221"))
            .andExpect(jsonPath("$.explain.tokens.text").isArray());
    }

    @Test
    void AN4_explainabilityOutputReferencesNormalizedTokenizedForms() throws Exception {
        mockMvc.perform(post("/api/protected-parties/match")
                .header("Authorization", "Bearer valid-compliance-officer")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"address\": \"Flat 5, 10 Downing St, London SW1A 2AA\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.explain.normalized").exists())
            .andExpect(jsonPath("$.explain.tokens").exists());
    }
}
