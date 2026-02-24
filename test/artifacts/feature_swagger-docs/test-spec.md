# Test Specification: Swagger/OpenAPI Documentation

## Understanding

This feature adds interactive API documentation via Swagger UI and machine-readable OpenAPI 3.0 specification endpoints to the Protected Parties Checker API. The documentation should be accessible without authentication, display all endpoints grouped by functional area (Public API, Admin, Health), include security scheme definitions for Bearer token authentication, and provide request/response schemas with examples.

Four user stories cover: (1) Swagger UI access, (2) OpenAPI spec endpoints, (3) endpoint documentation annotations, and (4) security scheme documentation.

---

## AC to Test ID Mapping

### Story: Swagger UI Access

| AC | Test ID | Scenario |
|----|---------|----------|
| AC-1 | SUI-1.1 | Swagger UI renders at /swagger-ui.html |
| AC-1 | SUI-1.2 | Swagger UI renders at /swagger-ui/index.html |
| AC-2 | SUI-2.1 | Endpoints grouped by tags (Public API, Admin, Health) |
| AC-5 | SUI-5.1 | Swagger UI accessible without authentication |

### Story: OpenAPI Specification Endpoint

| AC | Test ID | Scenario |
|----|---------|----------|
| AC-1 | OAS-1.1 | /v3/api-docs returns JSON with 200 |
| AC-2 | OAS-2.1 | /v3/api-docs.yaml returns YAML with 200 |
| AC-3 | OAS-3.1 | OpenAPI spec contains title, version, description |
| AC-4 | OAS-4.1 | Paths object includes documented endpoints |
| AC-5 | OAS-5.1 | OpenAPI spec accessible without authentication |

### Story: Endpoint Documentation

| AC | Test ID | Scenario |
|----|---------|----------|
| AC-5 | ED-5.1 | Each endpoint has a tag assigned |

### Story: Security Scheme Documentation

| AC | Test ID | Scenario |
|----|---------|----------|
| AC-1 | SEC-1.1 | BearerAuth security scheme defined in components |
| AC-2 | SEC-2.1 | Protected endpoints have security requirements |
| AC-3 | SEC-3.1 | Health endpoints have no security requirement |

---

## Key Assumptions

- SpringDoc OpenAPI 2.x will be used, exposing endpoints at `/v3/api-docs` and `/swagger-ui/index.html`
- The API title in OpenAPI spec will be "Protected Parties Checker API"
- Tags used are exactly: "Public API", "Admin", "Health"
- Documentation endpoints bypass AuthenticationFilter (publicly accessible)
- YAML endpoint returns content type containing "yaml" (may be `application/x-yaml` or `text/yaml`)
- AC-3, AC-4 from Swagger UI story (endpoint expansion, try-it-out) are UI interaction tests - not feasible in MockMvc; out of scope
- AC-1, AC-2, AC-3, AC-4 from Endpoint Documentation story verify annotation presence - tested via OpenAPI spec structure
- AC-4 from Security story (Authorize button) is UI interaction - out of scope for backend tests

---

## Traceability

| Story | ACs Covered | Test IDs |
|-------|-------------|----------|
| Swagger UI Access | AC-1, AC-2, AC-5 | SUI-1.1, SUI-1.2, SUI-2.1, SUI-5.1 |
| OpenAPI Spec Endpoint | AC-1 to AC-5 | OAS-1.1 to OAS-5.1 |
| Endpoint Documentation | AC-5 | ED-5.1 |
| Security Scheme | AC-1 to AC-3 | SEC-1.1 to SEC-3.1 |
