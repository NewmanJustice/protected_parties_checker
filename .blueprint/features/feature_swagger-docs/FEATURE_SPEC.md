# Feature Specification — Swagger/OpenAPI Documentation

## 1. Feature Intent
**Why this feature exists.**

- Enable developers and API consumers to understand, explore, and test the Protected Parties Checker API without reading source code
- Provide machine-readable API definitions (OpenAPI 3.0) for client generation and integration tooling
- Support compliance and audit requirements by documenting security constraints and access controls

> Aligns with System Spec (.blueprint/system_specification/SYSTEM_SPEC.md): the system is an API endpoint for consuming services; documentation supports this integration model.

---

## 2. Scope
### In Scope
- OpenAPI 3.0 specification generation from existing controllers
- Swagger UI for interactive API exploration
- Documentation of all public, admin, and health endpoints
- Security scheme documentation (Bearer token authentication)
- Request/response schema definitions with examples
- Endpoint grouping by functional area (Public API, Admin, Health)

### Out of Scope
- API versioning (no version prefix currently exists)
- Authentication/authorization enforcement (handled by existing AuthenticationFilter)
- Client SDK generation (consumers can generate from OpenAPI spec)
- Hosted documentation outside the application

---

## 3. Actors Involved

| Actor | Can Do | Cannot Do |
|-------|--------|-----------|
| API Consumer (any role) | View Swagger UI, read OpenAPI spec, use "Try it out" for endpoints they can access | Access admin documentation detail without System Administrator role (if UI protection is added later) |
| System Administrator | View all documentation including admin endpoints | N/A |
| Monitoring Systems | Fetch /openapi.json or /openapi.yaml for integration tooling | N/A |

---

## 4. Behaviour Overview

**Happy-path:**
1. User navigates to `/swagger-ui.html` or `/swagger-ui/index.html`
2. Swagger UI renders showing all documented endpoints grouped by tag
3. User expands an endpoint, views request/response schemas
4. User clicks "Try it out", enters parameters, executes request
5. Response is displayed with status code and body

**Key alternatives:**
- Machine clients fetch `/v3/api-docs` (JSON) or `/v3/api-docs.yaml` for programmatic access
- Requests to documented endpoints still require valid authentication headers

**User-visible outcomes:**
- Interactive API documentation at a well-known URL
- Downloadable OpenAPI specification

---

## 5. State & Lifecycle Interactions

This feature is **state-neutral**:
- Does not create, transition, or constrain system states
- Documents existing behaviour; does not modify it
- Available whenever the application is running (no special lifecycle phase)

---

## 6. Rules & Decision Logic

| Rule | Description | Inputs | Outputs | Type |
|------|-------------|--------|---------|------|
| Endpoint visibility | All endpoints defined in controllers are documented | Controller annotations | OpenAPI spec | Deterministic |
| Authentication display | Security requirements shown per-endpoint based on existing access rules | AuthenticationFilter rules | securitySchemes in spec | Deterministic |
| Schema generation | Request/response DTOs generate schema definitions | Java model classes | OpenAPI components/schemas | Deterministic |

---

## 7. Dependencies

**System components:**
- All existing controllers: `ProtectedPartiesController`, `IngestionController`, `ReportController`, `AdminController`
- Model classes in `app.model.*` for schema generation
- Health endpoints (currently Spring Boot Actuator or custom)

**Technical dependencies:**
- SpringDoc OpenAPI library (recommended) or Springfox
- Spring Boot auto-configuration for OpenAPI endpoint exposure

**Policy dependencies:**
- None; documentation does not enforce access control

---

## 8. Non-Functional Considerations

| Concern | Requirement |
|---------|-------------|
| Performance | Swagger UI and OpenAPI spec served from static/cached resources; no material impact on API latency |
| Security | Documentation endpoints (/swagger-ui/**, /v3/api-docs) should be publicly accessible for usability, but consider restricting in production if sensitive endpoint details are a concern |
| Availability | Documentation available whenever application is running |

---

## 9. Assumptions & Open Questions

**Assumptions:**
- SpringDoc OpenAPI 2.x will be used (aligns with Spring Boot 3.x and Jakarta EE)
- Health endpoints are documented even though unauthenticated
- Test endpoints (e.g., /api/protected-parties/test/*) may be excluded from documentation or tagged separately

**Open Questions:**
- Should admin endpoint documentation be visible to all users, or should Swagger UI be restricted by role?
- Should test/mock endpoints be documented or excluded?
- What contact/license metadata should appear in the OpenAPI info block?

---

## 10. Impact on System Specification

**Reinforces existing assumptions:**
- The system is an API-first service designed for integration by consuming services
- Security is role-based; documentation makes these constraints explicit

**No contradictions identified.**

---

## 11. Handover to BA (Cass)

**Story themes:**
1. Add SpringDoc OpenAPI dependency and basic configuration
2. Annotate controllers with OpenAPI metadata (tags, operation summaries, descriptions)
3. Document security schemes and per-endpoint requirements
4. Add request/response examples to key endpoints
5. Configure Swagger UI appearance and grouping

**Expected story boundaries:**
- Each controller can be documented as a separate story
- Configuration/setup is a distinct story from annotation work

**Areas needing careful framing:**
- Decide on handling of test endpoints (document, exclude, or tag as "internal")
- Clarify production access policy for documentation endpoints

---

## 12. Change Log (Feature-Level)
| Date | Change | Reason | Raised By |
|------|--------|--------|-----------|
| 2026-02-24 | Initial draft | Feature request for API documentation | Alex |
