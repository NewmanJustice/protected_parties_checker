# Story — Endpoint Documentation Annotations

## User story
As an API consumer, I want each endpoint to have clear descriptions, parameter definitions, and request/response examples so that I can understand how to call the API correctly.

---

## Context / scope
- All public, admin, and health endpoints
- Documentation generated from controller annotations
- Applies to controllers: `ProtectedPartiesController`, `IngestionController`, `ReportController`, `AdminController`
- This work adds: OpenAPI annotations to existing controller methods

---

## Acceptance criteria

**AC-1 — Each endpoint has operation summary**
- Given I view an endpoint in Swagger UI,
- When I expand the endpoint,
- Then I see a concise summary describing what the operation does.

**AC-2 — Request parameters documented**
- Given an endpoint accepts path, query, or header parameters,
- When I view the endpoint documentation,
- Then each parameter shows: name, location (path/query/header), required/optional, data type, and description.

**AC-3 — Request body schema documented**
- Given an endpoint accepts a request body,
- When I view the endpoint documentation,
- Then the request body shows the schema with field names, types, and descriptions.

**AC-4 — Response schemas documented with examples**
- Given an endpoint returns a response,
- When I view the endpoint documentation,
- Then I see response schemas for success (2xx) and error (4xx/5xx) cases with example payloads.

**AC-5 — Endpoints tagged by functional area**
- Given I view the OpenAPI specification,
- When I inspect endpoint tags,
- Then each endpoint is assigned to exactly one tag: "Public API", "Admin", or "Health".

---

## Out of scope
- Documentation of internal/test endpoints (to be excluded or tagged "Internal")
- Internationalisation of documentation text
- Versioned documentation for deprecated endpoints
