# Story — OpenAPI Specification Endpoint

## User story
As an integration developer, I want to fetch the OpenAPI specification in JSON or YAML format so that I can generate client SDKs or import the API definition into integration tooling.

---

## Context / scope
- API consumers and monitoring systems
- Machine-readable format for programmatic access
- Route:
  - `GET /v3/api-docs` (JSON format)
  - `GET /v3/api-docs.yaml` (YAML format)
- This endpoint provides: OpenAPI 3.0 specification document

---

## Acceptance criteria

**AC-1 — JSON specification available**
- Given the application is running,
- When I send a GET request to `/v3/api-docs`,
- Then I receive a 200 response with Content-Type `application/json` containing a valid OpenAPI 3.0 specification.

**AC-2 — YAML specification available**
- Given the application is running,
- When I send a GET request to `/v3/api-docs.yaml`,
- Then I receive a 200 response with Content-Type `application/x-yaml` containing a valid OpenAPI 3.0 specification.

**AC-3 — Specification includes API metadata**
- Given I fetch the OpenAPI specification,
- When I inspect the `info` object,
- Then it contains: `title` ("Protected Parties Checker API"), `version`, and `description`.

**AC-4 — All documented endpoints present**
- Given I fetch the OpenAPI specification,
- When I inspect the `paths` object,
- Then it includes paths for protected parties, ingestion, reports, admin, and health endpoints.

**AC-5 — No authentication required**
- Given I am an unauthenticated client,
- When I send a GET request to `/v3/api-docs`,
- Then I receive the specification without authentication errors.

---

## Out of scope
- API versioning in URL path (e.g., `/v1/api-docs`)
- Multiple specification versions for different API versions
- Client SDK generation (consumers generate from the spec themselves)
