# Implementation Plan: Swagger/OpenAPI Documentation

## Summary

Add SpringDoc OpenAPI 2.x to expose interactive Swagger UI at `/swagger-ui/index.html` and machine-readable OpenAPI 3.0 specs at `/v3/api-docs`. Annotate all four controllers (`ProtectedPartiesController`, `IngestionController`, `ReportController`, `AdminController`) with OpenAPI metadata including tags ("Public API", "Admin", "Health"), operation summaries, and a `BearerAuth` security scheme. Update `AuthenticationFilter` to allow unauthenticated access to documentation endpoints.

## Files to Create/Modify

| Path | Action | Purpose |
|------|--------|---------|
| `build.gradle` | Modify | Add SpringDoc OpenAPI dependency |
| `src/main/java/app/config/OpenApiConfig.java` | Create | Configure API info, tags, and BearerAuth security scheme |
| `src/main/java/app/api/ProtectedPartiesController.java` | Modify | Add `@Tag`, `@Operation`, `@SecurityRequirement` annotations |
| `src/main/java/app/api/AdminController.java` | Modify | Add `@Tag("Admin")`, `@Operation`, `@SecurityRequirement` annotations |
| `src/main/java/app/api/IngestionController.java` | Modify | Add `@Tag("Public API")`, `@Operation` annotations |
| `src/main/java/app/api/ReportController.java` | Modify | Add `@Tag("Public API")`, `@Operation`, `@SecurityRequirement` annotations |
| `src/main/java/app/security/AuthenticationFilter.java` | Modify | Whitelist `/swagger-ui/**`, `/v3/api-docs/**` paths |
| `src/main/resources/application.properties` | Modify | Add SpringDoc configuration (API title, grouping) |

## Implementation Steps

1. **Add SpringDoc dependency** - Add `org.springdoc:springdoc-openapi-starter-webmvc-ui:2.5.0` to `build.gradle` dependencies.

2. **Configure OpenAPI metadata** - Create `OpenApiConfig.java` with `@OpenAPIDefinition` specifying title "Protected Parties Checker API", version, description, and define tags ("Public API", "Admin", "Health"). Add `@SecurityScheme` for BearerAuth (type=HTTP, scheme=bearer, bearerFormat=JWT).

3. **Whitelist documentation paths in AuthenticationFilter** - Update `isPublicApiPath()` to include `/swagger-ui/**`, `/v3/api-docs`, `/v3/api-docs.yaml`, and `/swagger-ui.html`.

4. **Annotate ProtectedPartiesController** - Add `@Tag(name = "Public API")` at class level. Add `@Operation` with summary/description to `/match` endpoint. Add `@SecurityRequirement(name = "BearerAuth")` to protected endpoints. Exclude test endpoints with `@Hidden`.

5. **Annotate AdminController** - Add `@Tag(name = "Admin")` at class level. Add `@Operation` annotations to all endpoints. Add `@SecurityRequirement(name = "BearerAuth")` with description noting System Administrator role required.

6. **Annotate IngestionController and ReportController** - Add `@Tag(name = "Public API")` to IngestionController. Add `@Tag(name = "Public API")` and `@SecurityRequirement` to ReportController's `/detections` endpoint (Compliance Officer required).

7. **Configure health endpoint documentation** - Add SpringDoc configuration in `application.properties` to expose actuator health endpoint in docs with `@Tag(name = "Health")`, or create a minimal HealthController wrapper if actuator endpoints don't appear in spec.

8. **Run tests and verify** - Execute `./gradlew test --tests SwaggerDocsTest` to validate all 12 test cases pass.

## Risks/Questions

- **Health endpoint exposure**: Spring Boot Actuator `/health` endpoint may not auto-appear in SpringDoc spec. May need `springdoc.show-actuator=true` or a custom controller wrapper.
- **Test endpoint visibility**: `/api/protected-parties/test/*` endpoints should be hidden using `@Hidden` annotation to exclude from documentation per feature spec.
- **Security requirement granularity**: Tests expect `/api/protected-parties/match` POST to have security requirement. Verify annotation placement (method vs class level) for correct output.
