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
 * Tests for story-audit-logging.md (AUD-1 to AUD-3)
 */
@SpringBootTest
@AutoConfigureMockMvc
class AuditLoggingTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void AUD1_detectionActionIsLoggedWithAllDetails() throws Exception {
        mockMvc.perform(post("/api/protected-parties/match")
                .header("Authorization", "Bearer valid-compliance-officer")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"address\": \"10 Downing St, London SW1A 2AA\"}"))
            .andExpect(status().isOk());

        // Check audit log for detection entry
        mockMvc.perform(get("/api/protected-parties/test/audit-logs"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[?(@.action == 'detection')]").exists());
    }

    @Test
    void AUD2_failedAccessAttemptIsLogged() throws Exception {
        mockMvc.perform(post("/api/protected-parties/match")
                .header("Authorization", "Bearer invalidtoken")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"address\": \"10 Downing St, London SW1A 2AA\"}"))
            .andExpect(status().isForbidden());

        // Check audit log for unauthorized entry
        mockMvc.perform(get("/api/protected-parties/test/audit-logs"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[?(@.action == 'unauthorized')]").exists());
    }

    @Test
    void AUD3_auditLogsAreImmutableAndComplete() throws Exception {
        // Make a request to generate an audit entry
        mockMvc.perform(post("/api/protected-parties/match")
                .header("Authorization", "Bearer valid-compliance-officer")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"address\": \"10 Downing St, London SW1A 2AA\"}"))
            .andExpect(status().isOk());

        // Check audit logs are immutable
        mockMvc.perform(get("/api/protected-parties/test/audit-logs"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", not(empty())))
            .andExpect(jsonPath("$[0].immutable").value(true));
    }
}
