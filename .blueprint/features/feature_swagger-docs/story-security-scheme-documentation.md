# Story — Security Scheme Documentation

## User story
As an API consumer, I want the API documentation to clearly show which endpoints require authentication and what credentials are needed so that I can correctly authenticate my requests.

---

## Context / scope
- Security requirements derived from existing `AuthenticationFilter` rules
- Bearer token authentication scheme
- Applies to all endpoints with access restrictions
- This work adds: Security scheme definitions and per-endpoint security requirements

---

## Acceptance criteria

**AC-1 — Bearer token scheme defined**
- Given I fetch the OpenAPI specification,
- When I inspect the `components/securitySchemes` section,
- Then I see a "BearerAuth" scheme defined with type "http", scheme "bearer", and bearerFormat "JWT".

**AC-2 — Protected endpoints show security requirement**
- Given an endpoint requires authentication,
- When I view the endpoint in Swagger UI,
- Then a lock icon is displayed and the security requirement "BearerAuth" is listed.

**AC-3 — Public endpoints show no security requirement**
- Given an endpoint is publicly accessible (e.g., health check),
- When I view the endpoint in Swagger UI,
- Then no lock icon is displayed and no security requirement is listed.

**AC-4 — Swagger UI supports authorization header**
- Given I am viewing Swagger UI,
- When I click the "Authorize" button and enter a Bearer token,
- Then subsequent "Try it out" requests include the Authorization header with the token.

**AC-5 — Admin endpoints indicate elevated access**
- Given an admin endpoint requires System Administrator role,
- When I view the endpoint documentation,
- Then the description or security notes indicate that elevated permissions are required.

---

## Out of scope
- Enforcement of authentication (handled by existing AuthenticationFilter)
- OAuth2 flows or API key authentication schemes
- Role enumeration in OpenAPI (roles documented in descriptions only)
