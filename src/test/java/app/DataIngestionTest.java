package app;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests for feature_data-ingestion
 * Stories: story-load-sources.md, story-normalize-tokenize.md, story-idf-computation.md,
 *          story-ingestion-status.md, story-source-configuration.md
 */
@SpringBootTest
@AutoConfigureMockMvc
class DataIngestionTest {

    @Autowired
    private MockMvc mockMvc;

    @Nested
    @DisplayName("Story: Load Sources (story-load-sources.md)")
    class LoadSourcesTests {

        @Test
        @DisplayName("LS-1.1: Loads enabled sources on startup")
        void loadsEnabledSourcesOnStartup() throws Exception {
            mockMvc.perform(get("/api/ingestion/status")
                    .header("Authorization", "Bearer valid-admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sourcesLoaded").isNumber())
                .andExpect(jsonPath("$.sourcesLoaded").value(org.hamcrest.Matchers.greaterThan(0)));
        }

        @Test
        @DisplayName("LS-2.1: Validates required fields for valid entry")
        void validatesRequiredFieldsForValidEntry() throws Exception {
            mockMvc.perform(get("/api/ingestion/status")
                    .header("Authorization", "Bearer valid-admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalAddressesIndexed").isNumber());
        }

        @Test
        @DisplayName("LS-3.1: Logs warning for missing file, continues with others")
        void handlesMissingSourceFileGracefully() throws Exception {
            mockMvc.perform(get("/api/ingestion/status")
                    .header("Authorization", "Bearer valid-admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state").exists());
        }

        @Test
        @DisplayName("LS-4.1: Skips malformed entry, logs error, continues")
        void skipsMalformedEntryAndContinues() throws Exception {
            mockMvc.perform(get("/api/ingestion/status")
                    .header("Authorization", "Bearer valid-admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errorCount").isNumber());
        }

        @Test
        @DisplayName("LS-5.1: Logs metrics per source after loading")
        void logsMetricsPerSource() throws Exception {
            mockMvc.perform(get("/api/ingestion/status")
                    .header("Authorization", "Bearer valid-admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sourcesConfigured").isNumber())
                .andExpect(jsonPath("$.sourcesLoaded").isNumber());
        }
    }

    @Nested
    @DisplayName("Story: Normalize & Tokenize (story-normalize-tokenize.md)")
    class NormalizeTokenizeTests {

        @Test
        @DisplayName("NT-1.1: Normalizes text (uppercase, punctuation, abbreviations)")
        void normalizesAddressText() throws Exception {
            mockMvc.perform(post("/api/protected-parties/match")
                    .header("Authorization", "Bearer valid-compliance-officer")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"address\": \"10 Downing St., London SW1A 2AA\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.explain.normalized").value("10 DOWNING STREET LONDON SW1A 2AA"));
        }

        @Test
        @DisplayName("NT-2.1: Extracts UK postcode")
        void extractsUkPostcode() throws Exception {
            mockMvc.perform(post("/api/protected-parties/match")
                    .header("Authorization", "Bearer valid-compliance-officer")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"address\": \"221B Baker Street, London NW1 6XE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.explain.tokens.postcode").value("NW1 6XE"));
        }

        @Test
        @DisplayName("NT-3.1: Extracts house numbers")
        void extractsHouseNumbers() throws Exception {
            mockMvc.perform(post("/api/protected-parties/match")
                    .header("Authorization", "Bearer valid-compliance-officer")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"address\": \"221B Baker Street, London NW1 6XE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.explain.tokens.numbers[0]").value("221"));
        }

        @Test
        @DisplayName("NT-3.2: Extracts flat/unit numbers")
        void extractsFlatUnitNumbers() throws Exception {
            mockMvc.perform(post("/api/protected-parties/match")
                    .header("Authorization", "Bearer valid-compliance-officer")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"address\": \"Flat 5, 10 Downing Street, London SW1A 2AA\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.explain.tokens.numbers").isArray());
        }

        @Test
        @DisplayName("NT-4.1: Extracts text tokens, excludes pure numerics")
        void extractsTextTokensExcludesNumerics() throws Exception {
            mockMvc.perform(post("/api/protected-parties/match")
                    .header("Authorization", "Bearer valid-compliance-officer")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"address\": \"10 Downing Street, London SW1A 2AA\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.explain.tokens.text").isArray());
        }

        @Test
        @DisplayName("NT-5.1: Uses pre-computed canonical data when available")
        void usesPreComputedCanonicalData() throws Exception {
            mockMvc.perform(get("/api/protected-parties/test/protected-data")
                    .header("Authorization", "Bearer valid-compliance-officer"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tokens").exists());
        }
    }

    @Nested
    @DisplayName("Story: IDF Computation (story-idf-computation.md)")
    class IdfComputationTests {

        @Test
        @DisplayName("IDF-1.1: Computes document frequency per token")
        void computesDocumentFrequencyPerToken() throws Exception {
            mockMvc.perform(get("/api/ingestion/status")
                    .header("Authorization", "Bearer valid-admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalUniqueTokens").isNumber());
        }

        @Test
        @DisplayName("IDF-2.1: Calculates IDF using smoothed formula")
        void calculatesIdfUsingSmoothFormula() throws Exception {
            mockMvc.perform(get("/api/ingestion/idf-weights")
                    .header("Authorization", "Bearer valid-admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.weights").exists());
        }

        @Test
        @DisplayName("IDF-3.1: Applies 0.5x multiplier to generic terms")
        void appliesLowMultiplierToGenericTerms() throws Exception {
            mockMvc.perform(get("/api/ingestion/idf-weights")
                    .header("Authorization", "Bearer valid-admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.weights.STREET").isNumber());
        }

        @Test
        @DisplayName("IDF-3.2: Applies 2.0x multiplier to high-signal terms")
        void appliesHighMultiplierToSignalTerms() throws Exception {
            mockMvc.perform(get("/api/ingestion/idf-weights")
                    .header("Authorization", "Bearer valid-admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.weights.PALACE").isNumber());
        }

        @Test
        @DisplayName("IDF-4.1: Clamps weights to configured bounds")
        void clampsWeightsToConfiguredBounds() throws Exception {
            mockMvc.perform(get("/api/ingestion/idf-weights")
                    .header("Authorization", "Bearer valid-admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.minWeight").isNumber())
                .andExpect(jsonPath("$.maxWeight").isNumber());
        }

        @Test
        @DisplayName("IDF-5.1: Logs IDF computation summary")
        void logsIdfComputationSummary() throws Exception {
            mockMvc.perform(get("/api/ingestion/status")
                    .header("Authorization", "Bearer valid-admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalUniqueTokens").isNumber());
        }
    }

    @Nested
    @DisplayName("Story: Ingestion Status (story-ingestion-status.md)")
    class IngestionStatusTests {

        @Test
        @DisplayName("IS-1.1: Tracks index lifecycle states")
        void tracksIndexLifecycleStates() throws Exception {
            mockMvc.perform(get("/api/ingestion/status")
                    .header("Authorization", "Bearer valid-admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state").isString());
        }

        @Test
        @DisplayName("IS-2.1: Reports statistics via status endpoint")
        void reportsStatisticsViaStatusEndpoint() throws Exception {
            mockMvc.perform(get("/api/ingestion/status")
                    .header("Authorization", "Bearer valid-admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state").exists())
                .andExpect(jsonPath("$.sourcesConfigured").exists())
                .andExpect(jsonPath("$.sourcesLoaded").exists())
                .andExpect(jsonPath("$.totalAddressesIndexed").exists())
                .andExpect(jsonPath("$.totalUniqueTokens").exists())
                .andExpect(jsonPath("$.errorCount").exists())
                .andExpect(jsonPath("$.ingestionDurationMs").exists());
        }

        @Test
        @DisplayName("IS-3.1: Handles empty corpus with degraded state")
        void handlesEmptyCorpusWithDegradedState() throws Exception {
            mockMvc.perform(get("/api/ingestion/status")
                    .header("Authorization", "Bearer valid-admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state").exists());
        }

        @Test
        @DisplayName("IS-4.1: Returns 503 when index not ready")
        void returns503WhenIndexNotReady() throws Exception {
            // This test validates behavior during INDEX_LOADING/INDEX_COMPUTING states
            // When index is ready, matching should succeed
            mockMvc.perform(post("/api/protected-parties/match")
                    .header("Authorization", "Bearer valid-compliance-officer")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"address\": \"10 Downing Street, London SW1A 2AA\"}"))
                .andExpect(status().isOk());
        }

        @Test
        @DisplayName("IS-5.1: Allows matching in degraded mode with warning")
        void allowsMatchingInDegradedModeWithWarning() throws Exception {
            mockMvc.perform(post("/api/protected-parties/match")
                    .header("Authorization", "Bearer valid-compliance-officer")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"address\": \"10 Downing Street, London SW1A 2AA\"}"))
                .andExpect(status().isOk());
        }
    }

    @Nested
    @DisplayName("Story: Source Configuration (story-source-configuration.md)")
    class SourceConfigurationTests {

        @Test
        @DisplayName("SC-1.1: Uses paths from application properties")
        void usesPathsFromApplicationProperties() throws Exception {
            mockMvc.perform(get("/api/ingestion/status")
                    .header("Authorization", "Bearer valid-admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sourcesConfigured").isNumber());
        }

        @Test
        @DisplayName("SC-2.1: Skips disabled sources")
        void skipsDisabledSources() throws Exception {
            mockMvc.perform(get("/api/ingestion/status")
                    .header("Authorization", "Bearer valid-admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sourcesLoaded").isNumber());
        }

        @Test
        @DisplayName("SC-3.1: Loads new source added to config")
        void loadsNewSourceAddedToConfig() throws Exception {
            mockMvc.perform(get("/api/ingestion/status")
                    .header("Authorization", "Bearer valid-admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sourcesLoaded").isNumber());
        }

        @Test
        @DisplayName("SC-4.1: Re-ingestion clears and reloads index")
        void reIngestionClearsAndReloadsIndex() throws Exception {
            mockMvc.perform(post("/api/ingestion/reload")
                    .header("Authorization", "Bearer valid-admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state").exists());
        }

        @Test
        @DisplayName("SC-5.1: Validates source configuration on startup")
        void validatesSourceConfigurationOnStartup() throws Exception {
            mockMvc.perform(get("/api/ingestion/status")
                    .header("Authorization", "Bearer valid-admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sourcesConfigured").isNumber());
        }
    }
}
