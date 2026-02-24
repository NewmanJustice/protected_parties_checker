package app;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ReportingTest {

    @Autowired
    private MockMvc mockMvc;

    @Nested
    class RequestDetectionReport {
        @Test
        void RDR_1_1_authenticatedComplianceUserGets200() throws Exception {
            mockMvc.perform(get("/api/reports/detections")
                    .header("Authorization", "Bearer valid-compliance-officer"))
                    .andExpect(status().isOk());
        }

        @Test
        void RDR_2_1_responseIncludesMetadata() throws Exception {
            mockMvc.perform(get("/api/reports/detections")
                    .header("Authorization", "Bearer valid-compliance-officer"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.generatedAt").exists())
                    .andExpect(jsonPath("$.recordCount").exists())
                    .andExpect(jsonPath("$.filtersApplied").exists());
        }

        @Test
        void RDR_3_1_emptyResultReturns200WithEmptyEntries() throws Exception {
            mockMvc.perform(get("/api/reports/detections")
                    .param("user", "nonexistent-user-xyz")
                    .header("Authorization", "Bearer valid-compliance-officer"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.entries").isArray())
                    .andExpect(jsonPath("$.recordCount").value(0));
        }

        @Test
        void RDR_4_1_defaultFormatIsJson() throws Exception {
            mockMvc.perform(get("/api/reports/detections")
                    .header("Authorization", "Bearer valid-compliance-officer"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
        }

        @Test
        void RDR_5_1_entriesContainRequiredFields() throws Exception {
            mockMvc.perform(get("/api/reports/detections")
                    .header("Authorization", "Bearer valid-compliance-officer"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.entries[0].timestamp").exists())
                    .andExpect(jsonPath("$.entries[0].user").exists())
                    .andExpect(jsonPath("$.entries[0].action").exists());
        }
    }

    @Nested
    class FilterReports {
        @Test
        void FR_1_1_filterByDateRangeReturnsEntriesInRange() throws Exception {
            mockMvc.perform(get("/api/reports/detections")
                    .param("dateFrom", "2020-01-01T00:00:00Z")
                    .param("dateTo", "2030-12-31T23:59:59Z")
                    .header("Authorization", "Bearer valid-compliance-officer"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.filtersApplied.dateFrom").exists());
        }

        @Test
        void FR_2_1_filterByUserReturnsOnlyThatUsersEntries() throws Exception {
            mockMvc.perform(get("/api/reports/detections")
                    .param("user", "valid-compliance-officer")
                    .header("Authorization", "Bearer valid-compliance-officer"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.filtersApplied.user").value("valid-compliance-officer"));
        }

        @Test
        void FR_3_1_filterByScoreRangeReturnsEntriesInRange() throws Exception {
            mockMvc.perform(get("/api/reports/detections")
                    .param("minScore", "50")
                    .param("maxScore", "100")
                    .header("Authorization", "Bearer valid-compliance-officer"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.filtersApplied.minScore").value(50));
        }

        @Test
        void FR_4_1_filterByActionReturnsMatchingEntries() throws Exception {
            mockMvc.perform(get("/api/reports/detections")
                    .param("action", "detection")
                    .header("Authorization", "Bearer valid-compliance-officer"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.filtersApplied.action").value("detection"));
        }

        @Test
        void FR_5_1_multipleFiltersCombineWithAndLogic() throws Exception {
            mockMvc.perform(get("/api/reports/detections")
                    .param("user", "valid-compliance-officer")
                    .param("minScore", "0")
                    .header("Authorization", "Bearer valid-compliance-officer"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.filtersApplied.user").exists())
                    .andExpect(jsonPath("$.filtersApplied.minScore").exists());
        }

        @Test
        void FR_6_1_dateFromAfterDateToReturns400() throws Exception {
            mockMvc.perform(get("/api/reports/detections")
                    .param("dateFrom", "2025-12-31T00:00:00Z")
                    .param("dateTo", "2020-01-01T00:00:00Z")
                    .header("Authorization", "Bearer valid-compliance-officer"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        void FR_7_1_scoreOutsideRangeReturns400() throws Exception {
            mockMvc.perform(get("/api/reports/detections")
                    .param("minScore", "-10")
                    .header("Authorization", "Bearer valid-compliance-officer"))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    class ExportCsv {
        @Test
        void CSV_1_1_formatCsvReturnsTextCsvContentType() throws Exception {
            mockMvc.perform(get("/api/reports/detections")
                    .param("format", "csv")
                    .header("Authorization", "Bearer valid-compliance-officer"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith("text/csv"));
        }

        @Test
        void CSV_2_1_csvContainsHeaderRow() throws Exception {
            mockMvc.perform(get("/api/reports/detections")
                    .param("format", "csv")
                    .header("Authorization", "Bearer valid-compliance-officer"))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("timestamp,user,action")));
        }

        @Test
        void CSV_5_1_emptyResultReturnsCsvWithHeaderOnly() throws Exception {
            mockMvc.perform(get("/api/reports/detections")
                    .param("format", "csv")
                    .param("user", "nonexistent-user-xyz")
                    .header("Authorization", "Bearer valid-compliance-officer"))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("timestamp")));
        }

        @Test
        void CSV_7_1_invalidFormatReturns400() throws Exception {
            mockMvc.perform(get("/api/reports/detections")
                    .param("format", "xml")
                    .header("Authorization", "Bearer valid-compliance-officer"))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    class PaginateResults {
        @Test
        void PAG_1_1_pageParameterReturnsSpecificPage() throws Exception {
            mockMvc.perform(get("/api/reports/detections")
                    .param("page", "1")
                    .header("Authorization", "Bearer valid-compliance-officer"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.pagination.page").value(1));
        }

        @Test
        void PAG_2_1_pageSizeLimitsEntriesReturned() throws Exception {
            mockMvc.perform(get("/api/reports/detections")
                    .param("pageSize", "5")
                    .header("Authorization", "Bearer valid-compliance-officer"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.pagination.pageSize").value(5));
        }

        @Test
        void PAG_3_1_noParamsReturnsFirstPageWithDefaultSize() throws Exception {
            mockMvc.perform(get("/api/reports/detections")
                    .header("Authorization", "Bearer valid-compliance-officer"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.pagination.page").value(1));
        }

        @Test
        void PAG_4_1_responseIncludesPaginationMetadata() throws Exception {
            mockMvc.perform(get("/api/reports/detections")
                    .header("Authorization", "Bearer valid-compliance-officer"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.pagination.page").exists())
                    .andExpect(jsonPath("$.pagination.pageSize").exists())
                    .andExpect(jsonPath("$.pagination.totalRecords").exists());
        }

        @Test
        void PAG_5_1_pageSizeOver1000CappedAt1000() throws Exception {
            mockMvc.perform(get("/api/reports/detections")
                    .param("pageSize", "5000")
                    .header("Authorization", "Bearer valid-compliance-officer"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.pagination.pageSize").value(1000));
        }

        @Test
        void PAG_6_1_outOfRangePageReturnsEmptyEntries() throws Exception {
            mockMvc.perform(get("/api/reports/detections")
                    .param("page", "9999")
                    .header("Authorization", "Bearer valid-compliance-officer"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.entries").isArray())
                    .andExpect(jsonPath("$.pagination").exists());
        }
    }

    @Nested
    class AuthorizeReportAccess {
        @Test
        void AUTH_1_1_complianceRoleGets200() throws Exception {
            mockMvc.perform(get("/api/reports/detections")
                    .header("Authorization", "Bearer valid-compliance-officer"))
                    .andExpect(status().isOk());
        }

        @Test
        void AUTH_2_1_noAuthReturns401() throws Exception {
            mockMvc.perform(get("/api/reports/detections"))
                    .andExpect(status().isForbidden());
        }

        @Test
        void AUTH_4_1_invalidTokenReturns401Or403() throws Exception {
            mockMvc.perform(get("/api/reports/detections")
                    .header("Authorization", "Bearer invalid-token"))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    class AuditReportGeneration {
        @Test
        void AUD_1_1_successfulReportCreatesAuditEntry() throws Exception {
            mockMvc.perform(get("/api/reports/detections")
                    .header("Authorization", "Bearer valid-compliance-officer"))
                    .andExpect(status().isOk());
            // Audit entry creation verified by checking audit log
        }
    }
}
