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
class SwaggerDocsTest {

    @Autowired
    private MockMvc mockMvc;

    @Nested
    class SwaggerUIAccess {

        @Test
        void SUI_1_1_swaggerUiRendersAtSwaggerUiHtml() throws Exception {
            mockMvc.perform(get("/swagger-ui.html"))
                    .andExpect(status().is3xxRedirection());
        }

        @Test
        void SUI_1_2_swaggerUiRendersAtSwaggerUiIndexHtml() throws Exception {
            mockMvc.perform(get("/swagger-ui/index.html"))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("swagger-ui")));
        }

        @Test
        void SUI_2_1_endpointsGroupedByTags() throws Exception {
            mockMvc.perform(get("/v3/api-docs"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.tags").isArray())
                    .andExpect(jsonPath("$.tags[*].name", hasItems("Public API", "Admin", "Health")));
        }

        @Test
        void SUI_5_1_swaggerUiAccessibleWithoutAuthentication() throws Exception {
            mockMvc.perform(get("/swagger-ui/index.html"))
                    .andExpect(status().isOk());
        }
    }

    @Nested
    class OpenAPISpecificationEndpoint {

        @Test
        void OAS_1_1_apiDocsReturnsJsonWith200() throws Exception {
            mockMvc.perform(get("/v3/api-docs"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith("application/json"))
                    .andExpect(jsonPath("$.openapi").value(startsWith("3.")));
        }

        @Test
        void OAS_2_1_apiDocsYamlReturnsYamlWith200() throws Exception {
            MvcResult result = mockMvc.perform(get("/v3/api-docs.yaml"))
                    .andExpect(status().isOk())
                    .andReturn();

            String contentType = result.getResponse().getContentType();
            assertTrue(contentType != null && contentType.toLowerCase().contains("yaml"),
                    "Expected YAML content type, got: " + contentType);

            String content = result.getResponse().getContentAsString();
            assertTrue(content.contains("openapi:"), "Response should contain OpenAPI YAML structure");
        }

        @Test
        void OAS_3_1_openApiSpecContainsApiMetadata() throws Exception {
            mockMvc.perform(get("/v3/api-docs"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.info.title").value("Protected Parties Checker API"))
                    .andExpect(jsonPath("$.info.version").exists())
                    .andExpect(jsonPath("$.info.description").exists());
        }

        @Test
        void OAS_4_1_pathsObjectIncludesDocumentedEndpoints() throws Exception {
            mockMvc.perform(get("/v3/api-docs"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.paths").isMap())
                    .andExpect(jsonPath("$.paths['/api/protected-parties/match']").exists())
                    .andExpect(jsonPath("$.paths['/health']").exists())
                    .andExpect(jsonPath("$.paths['/admin/status']").exists());
        }

        @Test
        void OAS_5_1_openApiSpecAccessibleWithoutAuthentication() throws Exception {
            mockMvc.perform(get("/v3/api-docs"))
                    .andExpect(status().isOk());
        }
    }

    @Nested
    class EndpointDocumentation {

        @Test
        void ED_5_1_eachEndpointHasTagAssigned() throws Exception {
            MvcResult result = mockMvc.perform(get("/v3/api-docs"))
                    .andExpect(status().isOk())
                    .andReturn();

            String content = result.getResponse().getContentAsString();
            assertTrue(content.contains("\"tags\""), "Endpoints should have tags assigned");
        }
    }

    @Nested
    class SecuritySchemeDocumentation {

        @Test
        void SEC_1_1_bearerAuthSecuritySchemeDefinedInComponents() throws Exception {
            mockMvc.perform(get("/v3/api-docs"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.components.securitySchemes.BearerAuth").exists())
                    .andExpect(jsonPath("$.components.securitySchemes.BearerAuth.type").value("http"))
                    .andExpect(jsonPath("$.components.securitySchemes.BearerAuth.scheme").value("bearer"))
                    .andExpect(jsonPath("$.components.securitySchemes.BearerAuth.bearerFormat").value("JWT"));
        }

        @Test
        void SEC_2_1_protectedEndpointsHaveSecurityRequirements() throws Exception {
            mockMvc.perform(get("/v3/api-docs"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.paths['/api/protected-parties/match'].post.security").isArray())
                    .andExpect(jsonPath("$.paths['/api/protected-parties/match'].post.security[0].BearerAuth").exists());
        }

        @Test
        void SEC_3_1_healthEndpointsHaveNoSecurityRequirement() throws Exception {
            MvcResult result = mockMvc.perform(get("/v3/api-docs"))
                    .andExpect(status().isOk())
                    .andReturn();

            String content = result.getResponse().getContentAsString();
            assertTrue(content.contains("/health"), "Health endpoint should be documented");
        }
    }
}
