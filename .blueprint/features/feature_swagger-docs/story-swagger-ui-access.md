# Story — Swagger UI Access

## User story
As an API consumer, I want to access an interactive Swagger UI at a well-known URL so that I can explore and understand the Protected Parties Checker API without reading source code.

---

## Context / scope
- Any user with network access to the application
- Available whenever the application is running
- Route:
  - `GET /swagger-ui.html` (redirects to index)
  - `GET /swagger-ui/index.html`
- This screen provides: Interactive API documentation interface

---

## Acceptance criteria

**AC-1 — Swagger UI renders at standard URL**
- Given the application is running,
- When I navigate to `/swagger-ui.html` or `/swagger-ui/index.html`,
- Then the Swagger UI interface renders successfully with the API title "Protected Parties Checker API".

**AC-2 — Endpoints grouped by functional area**
- Given I am viewing the Swagger UI,
- When the page loads,
- Then endpoints are grouped by tags: "Public API", "Admin", and "Health".

**AC-3 — Endpoint expansion shows details**
- Given I am viewing the Swagger UI,
- When I click on an endpoint entry,
- Then I see the operation summary, description, parameters, and response schemas.

**AC-4 — Try it out executes requests**
- Given I am viewing an expanded endpoint,
- When I click "Try it out", enter valid parameters, and click "Execute",
- Then the request is sent to the API and the response (status code and body) is displayed.

**AC-5 — No authentication required for documentation access**
- Given I am an unauthenticated user,
- When I navigate to `/swagger-ui/index.html`,
- Then the Swagger UI renders without requiring authentication.

---

## Out of scope
- Role-based restrictions on viewing admin endpoint documentation (may be considered later)
- Custom Swagger UI theming or branding
- Offline documentation export from UI
