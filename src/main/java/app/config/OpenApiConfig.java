package app.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "Protected Parties Checker API",
        version = "1.0.0",
        description = "API for checking addresses against protected parties database"
    ),
    tags = {
        @Tag(name = "Public API", description = "Public facing API endpoints"),
        @Tag(name = "Admin", description = "Administrative endpoints"),
        @Tag(name = "Health", description = "Health and status endpoints")
    }
)
@SecurityScheme(
    name = "BearerAuth",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT"
)
public class OpenApiConfig {
}
