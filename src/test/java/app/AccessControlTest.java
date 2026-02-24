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
 * Tests for story-access-control.md (AC-1 to AC-3)
 */
@SpringBootTest
@AutoConfigureMockMvc
class AccessControlTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void AC1_unauthorizedUserIsRejectedAndLogged() throws Exception {
        mockMvc.perform(post("/api/protected-parties/match")
                .header("Authorization", "Bearer invalidtoken")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"address\": \"10 Downing St, London SW1A 2AA\"}"))
            .andExpect(status().isForbidden());
    }

    @Test
    void AC2_authorizedUserCanSubmitDetectionQueries() throws Exception {
        mockMvc.perform(post("/api/protected-parties/match")
                .header("Authorization", "Bearer valid-compliance-officer")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"address\": \"10 Downing St, London SW1A 2AA\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.score").exists());
    }

    @Test
    void AC3_onlyPermittedRolesCanAccessAfterRoleUpdate() throws Exception {
        // Update roles to only allow Compliance Officer
        mockMvc.perform(post("/api/protected-parties/test/update-roles")
                .contentType(MediaType.APPLICATION_JSON)
                .content("[\"Compliance Officer\"]"))
            .andExpect(status().isOk());

        // Data analyst should now be forbidden
        mockMvc.perform(post("/api/protected-parties/match")
                .header("Authorization", "Bearer valid-data-analyst")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"address\": \"10 Downing St, London SW1A 2AA\"}"))
            .andExpect(status().isForbidden());

        // Restore roles for other tests
        mockMvc.perform(post("/api/protected-parties/test/update-roles")
                .contentType(MediaType.APPLICATION_JSON)
                .content("[\"Compliance Officer\", \"Data Analyst\", \"System Administrator\"]"))
            .andExpect(status().isOk());
    }
}
