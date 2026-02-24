package app;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AdministrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Nested
    class ViewDataSources {
        @Test
        void VDS_1_1_adminRetrievesDataSourceList() throws Exception {
            mockMvc.perform(get("/admin/data-sources")
                    .header("Authorization", "Bearer valid-system-admin"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray());
        }

        @Test
        void VDS_3_1_nonAdminGetsForbidden() throws Exception {
            mockMvc.perform(get("/admin/data-sources")
                    .header("Authorization", "Bearer valid-compliance-officer"))
                    .andExpect(status().isForbidden());
        }

        @Test
        void VDS_4_1_noAuthGetsForbidden() throws Exception {
            mockMvc.perform(get("/admin/data-sources"))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    class ToggleDataSource {
        @Test
        void TDS_1_1_enableDisabledSourceReturns200() throws Exception {
            mockMvc.perform(patch("/admin/data-sources/uk_embassies")
                    .header("Authorization", "Bearer valid-system-admin")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"enabled\": true}"))
                    .andExpect(status().isOk());
        }

        @Test
        void TDS_2_1_disableEnabledSourceReturns200() throws Exception {
            mockMvc.perform(patch("/admin/data-sources/uk_crown_properties")
                    .header("Authorization", "Bearer valid-system-admin")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"enabled\": false}"))
                    .andExpect(status().isOk());
        }

        @Test
        void TDS_4_1_nonExistentSourceReturns404() throws Exception {
            mockMvc.perform(patch("/admin/data-sources/nonexistent_source")
                    .header("Authorization", "Bearer valid-system-admin")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"enabled\": true}"))
                    .andExpect(status().isNotFound());
        }

        @Test
        void TDS_6_1_nonAdminGetsForbidden() throws Exception {
            mockMvc.perform(patch("/admin/data-sources/uk_embassies")
                    .header("Authorization", "Bearer valid-compliance-officer")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"enabled\": true}"))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    class ViewScoringConfiguration {
        @Test
        void VSC_1_1_adminRetrievesWeights() throws Exception {
            mockMvc.perform(get("/admin/scoring")
                    .header("Authorization", "Bearer valid-system-admin"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.postcodeWeight").exists())
                    .andExpect(jsonPath("$.numbersWeight").exists())
                    .andExpect(jsonPath("$.textWeight").exists());
        }

        @Test
        void VSC_2_1_adminRetrievesCaps() throws Exception {
            mockMvc.perform(get("/admin/scoring")
                    .header("Authorization", "Bearer valid-system-admin"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.postcodeMismatchCap").exists())
                    .andExpect(jsonPath("$.numberMismatchCap").exists());
        }

        @Test
        void VSC_3_1_nonAdminGetsForbidden() throws Exception {
            mockMvc.perform(get("/admin/scoring")
                    .header("Authorization", "Bearer valid-compliance-officer"))
                    .andExpect(status().isForbidden());
        }

        @Test
        void VSC_4_1_noAuthGetsForbidden() throws Exception {
            mockMvc.perform(get("/admin/scoring"))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    class ModifyScoringConfiguration {
        @Test
        void MSC_1_1_validWeightsSumTo100Accepted() throws Exception {
            mockMvc.perform(put("/admin/scoring")
                    .header("Authorization", "Bearer valid-system-admin")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"postcodeWeight\":50,\"numbersWeight\":20,\"textWeight\":30,\"postcodeMismatchCap\":30,\"numberMismatchCap\":40}"))
                    .andExpect(status().isOk());
        }

        @Test
        void MSC_2_1_weightsNotSumTo100Rejected() throws Exception {
            mockMvc.perform(put("/admin/scoring")
                    .header("Authorization", "Bearer valid-system-admin")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"postcodeWeight\":50,\"numbersWeight\":30,\"textWeight\":30,\"postcodeMismatchCap\":30,\"numberMismatchCap\":40}"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        void MSC_4_1_capOutsideRangeRejected() throws Exception {
            mockMvc.perform(put("/admin/scoring")
                    .header("Authorization", "Bearer valid-system-admin")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"postcodeWeight\":40,\"numbersWeight\":20,\"textWeight\":40,\"postcodeMismatchCap\":150,\"numberMismatchCap\":40}"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        void MSC_5_1_missingFieldsRejected() throws Exception {
            mockMvc.perform(put("/admin/scoring")
                    .header("Authorization", "Bearer valid-system-admin")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"postcodeWeight\":40}"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        void MSC_7_1_nonAdminGetsForbidden() throws Exception {
            mockMvc.perform(put("/admin/scoring")
                    .header("Authorization", "Bearer valid-compliance-officer")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"postcodeWeight\":40,\"numbersWeight\":20,\"textWeight\":40,\"postcodeMismatchCap\":30,\"numberMismatchCap\":40}"))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    class ViewSystemStatus {
        @Test
        void VSS_1_1_adminRetrievesIngestionState() throws Exception {
            mockMvc.perform(get("/admin/status")
                    .header("Authorization", "Bearer valid-system-admin"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.ingestionState").exists());
        }

        @Test
        void VSS_2_1_adminRetrievesSourceStatistics() throws Exception {
            mockMvc.perform(get("/admin/status")
                    .header("Authorization", "Bearer valid-system-admin"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.sourcesConfigured").exists())
                    .andExpect(jsonPath("$.sourcesLoaded").exists());
        }

        @Test
        void VSS_3_1_adminRetrievesIndexStatistics() throws Exception {
            mockMvc.perform(get("/admin/status")
                    .header("Authorization", "Bearer valid-system-admin"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.totalAddressesIndexed").exists())
                    .andExpect(jsonPath("$.totalUniqueTokens").exists());
        }

        @Test
        void VSS_4_1_adminRetrievesPerformanceMetrics() throws Exception {
            mockMvc.perform(get("/admin/status")
                    .header("Authorization", "Bearer valid-system-admin"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.lastIngestionDurationMs").exists())
                    .andExpect(jsonPath("$.errorCount").exists());
        }

        @Test
        void VSS_5_1_nonAdminGetsForbidden() throws Exception {
            mockMvc.perform(get("/admin/status")
                    .header("Authorization", "Bearer valid-compliance-officer"))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    class ViewAuditLogs {
        @Test
        void VAL_1_1_adminRetrievesPaginatedLogs() throws Exception {
            mockMvc.perform(get("/admin/audit-logs")
                    .header("Authorization", "Bearer valid-system-admin"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray());
        }

        @Test
        void VAL_2_1_filterByDateRangeWorks() throws Exception {
            mockMvc.perform(get("/admin/audit-logs")
                    .param("startDate", "2026-02-01")
                    .param("endDate", "2026-02-15")
                    .header("Authorization", "Bearer valid-system-admin"))
                    .andExpect(status().isOk());
        }

        @Test
        void VAL_3_1_filterByActionTypeWorks() throws Exception {
            mockMvc.perform(get("/admin/audit-logs")
                    .param("actionType", "SCORING_CONFIG_UPDATED")
                    .header("Authorization", "Bearer valid-system-admin"))
                    .andExpect(status().isOk());
        }

        @Test
        void VAL_4_1_filterByUserWorks() throws Exception {
            mockMvc.perform(get("/admin/audit-logs")
                    .param("user", "admin@example.com")
                    .header("Authorization", "Bearer valid-system-admin"))
                    .andExpect(status().isOk());
        }

        @Test
        void VAL_6_1_paginationMetadataIncluded() throws Exception {
            mockMvc.perform(get("/admin/audit-logs")
                    .param("page", "0")
                    .param("size", "20")
                    .header("Authorization", "Bearer valid-system-admin"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.totalElements").exists())
                    .andExpect(jsonPath("$.totalPages").exists());
        }

        @Test
        void VAL_7_1_nonAdminGetsForbidden() throws Exception {
            mockMvc.perform(get("/admin/audit-logs")
                    .header("Authorization", "Bearer valid-compliance-officer"))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    class TriggerReload {
        @Test
        void TR_1_1_triggerReloadReturns202() throws Exception {
            mockMvc.perform(post("/admin/reload")
                    .header("Authorization", "Bearer valid-system-admin"))
                    .andExpect(status().isAccepted());
        }

        @Test
        void TR_7_1_nonAdminGetsForbidden() throws Exception {
            mockMvc.perform(post("/admin/reload")
                    .header("Authorization", "Bearer valid-compliance-officer"))
                    .andExpect(status().isForbidden());
        }
    }
}
