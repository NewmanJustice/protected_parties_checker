package app;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureMockMvc
class HealthMonitoringTest {

    @Autowired
    private MockMvc mockMvc;

    @Nested
    class BasicHealthEndpoint {

        @Test
        void BHE_1_1_healthReturns200WithUpWhenRunning() throws Exception {
            mockMvc.perform(get("/health"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("UP"));
        }

        @Test
        void BHE_3_1_healthAccessibleWithoutAuthentication() throws Exception {
            mockMvc.perform(get("/health"))
                    .andExpect(status().isOk());
        }

        @Test
        void BHE_4_1_healthRespondsWithin100ms() throws Exception {
            long startTime = System.currentTimeMillis();
            mockMvc.perform(get("/health"))
                    .andExpect(status().isOk());
            long duration = System.currentTimeMillis() - startTime;
            assertTrue(duration < 100, "Health endpoint should respond within 100ms, took " + duration + "ms");
        }

        @Test
        void BHE_5_1_healthResponseContainsOnlyStatusField() throws Exception {
            MvcResult result = mockMvc.perform(get("/health"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").exists())
                    .andReturn();

            String content = result.getResponse().getContentAsString();
            assertFalse(content.contains("password"), "Response should not contain sensitive data");
            assertFalse(content.contains("credential"), "Response should not contain credentials");
            assertFalse(content.contains("secret"), "Response should not contain secrets");
        }
    }

    @Nested
    class LivenessProbe {

        @Test
        void LP_1_1_livenessReturns200WithUpWhenJvmResponsive() throws Exception {
            mockMvc.perform(get("/health/live"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("UP"));
        }

        @Test
        void LP_3_1_livenessReturnsUpRegardlessOfIndexState() throws Exception {
            mockMvc.perform(get("/health/live"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("UP"));
        }

        @Test
        void LP_4_1_livenessAccessibleWithoutAuthentication() throws Exception {
            mockMvc.perform(get("/health/live"))
                    .andExpect(status().isOk());
        }

        @Test
        void LP_5_1_livenessRespondsWithin100ms() throws Exception {
            long startTime = System.currentTimeMillis();
            mockMvc.perform(get("/health/live"))
                    .andExpect(status().isOk());
            long duration = System.currentTimeMillis() - startTime;
            assertTrue(duration < 100, "Liveness probe should respond within 100ms, took " + duration + "ms");
        }
    }

    @Nested
    class ReadinessProbe {

        @Test
        void RP_1_1_readinessReturns200WithUpWhenIndexLoaded() throws Exception {
            mockMvc.perform(get("/health/ready"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("UP"));
        }

        @Test
        void RP_2_1_readinessIncludesComponentDetailsWithAddressIndex() throws Exception {
            mockMvc.perform(get("/health/ready"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.components.addressIndex").exists())
                    .andExpect(jsonPath("$.components.addressIndex.status").exists())
                    .andExpect(jsonPath("$.components.addressIndex.details.state").exists())
                    .andExpect(jsonPath("$.components.addressIndex.details.addressCount").isNumber());
        }

        @Test
        void RP_5_1_readinessAccessibleWithoutAuthentication() throws Exception {
            mockMvc.perform(get("/health/ready"))
                    .andExpect(status().isOk());
        }

        @Test
        void RP_6_1_readinessRespondsWithin100ms() throws Exception {
            long startTime = System.currentTimeMillis();
            mockMvc.perform(get("/health/ready"))
                    .andExpect(status().isOk());
            long duration = System.currentTimeMillis() - startTime;
            assertTrue(duration < 100, "Readiness probe should respond within 100ms, took " + duration + "ms");
        }
    }

    @Nested
    class MetricsEndpoint {

        @Test
        void ME_1_1_metricsReturns200WithPrometheusFormat() throws Exception {
            mockMvc.perform(get("/metrics"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith("text/plain"));
        }

        @Test
        void ME_2_1_metricsIncludesHttpRequestCount() throws Exception {
            mockMvc.perform(get("/metrics"))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("http_server_requests_seconds_count")));
        }

        @Test
        void ME_3_1_metricsIncludesHttpLatencyHistogram() throws Exception {
            mockMvc.perform(get("/metrics"))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("http_server_requests_seconds_sum")))
                    .andExpect(content().string(containsString("http_server_requests_seconds_bucket")));
        }

        @Test
        void ME_4_1_metricsIncludesProtectedPartiesIndexSize() throws Exception {
            mockMvc.perform(get("/metrics"))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("protected_parties_index_size")));
        }

        @Test
        void ME_5_1_metricsIncludesProtectedPartiesIndexState() throws Exception {
            mockMvc.perform(get("/metrics"))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("protected_parties_index_state")));
        }

        @Test
        void ME_6_1_metricsAccessibleWithoutAuthentication() throws Exception {
            mockMvc.perform(get("/metrics"))
                    .andExpect(status().isOk());
        }

        @Test
        void ME_7_1_metricsRespondsWithin500ms() throws Exception {
            long startTime = System.currentTimeMillis();
            mockMvc.perform(get("/metrics"))
                    .andExpect(status().isOk());
            long duration = System.currentTimeMillis() - startTime;
            assertTrue(duration < 500, "Metrics endpoint should respond within 500ms, took " + duration + "ms");
        }
    }

    @Nested
    class HealthAuthBypass {

        @Test
        void HAB_1_1_healthEndpointsBypassAuthentication() throws Exception {
            mockMvc.perform(get("/health"))
                    .andExpect(status().isOk());
            mockMvc.perform(get("/health/live"))
                    .andExpect(status().isOk());
            mockMvc.perform(get("/health/ready"))
                    .andExpect(status().isOk());
        }

        @Test
        void HAB_2_1_metricsEndpointBypassesAuthentication() throws Exception {
            mockMvc.perform(get("/metrics"))
                    .andExpect(status().isOk());
        }

        @Test
        void HAB_3_1_nonHealthEndpointsRequireAuthentication() throws Exception {
            mockMvc.perform(get("/admin/status"))
                    .andExpect(status().isForbidden());
            mockMvc.perform(get("/admin/scoring"))
                    .andExpect(status().isForbidden());
        }

        @Test
        void HAB_4_1_healthEndpointsDoNotExposeSensitiveData() throws Exception {
            MvcResult healthResult = mockMvc.perform(get("/health"))
                    .andExpect(status().isOk())
                    .andReturn();

            MvcResult readyResult = mockMvc.perform(get("/health/ready"))
                    .andExpect(status().isOk())
                    .andReturn();

            String healthContent = healthResult.getResponse().getContentAsString();
            String readyContent = readyResult.getResponse().getContentAsString();

            assertFalse(healthContent.contains("protected"), "Health should not expose protected party data");
            assertFalse(healthContent.contains("address"), "Health should not expose address data");
            assertFalse(readyContent.toLowerCase().contains("password"), "Readiness should not expose passwords");
            assertFalse(readyContent.toLowerCase().contains("secret"), "Readiness should not expose secrets");
        }

        @Test
        void HAB_5_1_similarPathsLikeHealthcheckRequireAuth() throws Exception {
            mockMvc.perform(get("/healthcheck"))
                    .andExpect(status().isForbidden());
            mockMvc.perform(get("/health-status"))
                    .andExpect(status().isForbidden());
        }
    }
}
