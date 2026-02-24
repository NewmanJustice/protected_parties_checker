# Story — Authorize Report Access

## User story
As a System Administrator, I want report access restricted to authorized users so that sensitive detection data is protected from unauthorized access.

---

## Context / scope
- Actors: Compliance Officer (authorized), System Administrator (monitoring), Unauthorized User (denied)
- Cross-cutting security concern for all reporting endpoints
- Route:
  - `GET /api/reports/detections` (requires compliance role)
- Leverages existing role-based access control (RBAC) infrastructure
- See: `.blueprint/features/feature_reporting/FEATURE_SPEC.md` for full feature context

---

## Acceptance criteria

**AC-1 — Authenticated user with compliance role succeeds**
- Given I am authenticated with a valid token,
- And my user account has the compliance role,
- When I request a detection report,
- Then I receive a 200 OK response with the report data.

**AC-2 — Unauthenticated request rejected**
- Given I send a request without authentication credentials,
- When I request a detection report,
- Then I receive a 401 Unauthorized response,
- And no report data is returned.

**AC-3 — Authenticated user without compliance role rejected**
- Given I am authenticated with a valid token,
- And my user account does NOT have the compliance role,
- When I request a detection report,
- Then I receive a 403 Forbidden response,
- And no report data is returned.

**AC-4 — Expired or invalid token rejected**
- Given I send a request with an expired or malformed authentication token,
- When I request a detection report,
- Then I receive a 401 Unauthorized response,
- And no report data is returned.

**AC-5 — Unauthorized access attempt logged**
- Given an unauthorized access attempt occurs (401 or 403),
- When the request is rejected,
- Then the attempt is logged to the audit trail,
- And the log includes: timestamp, attempted user (if identifiable), endpoint, and rejection reason.

---

## Out of scope
- User management or role assignment (separate system concern)
- Multi-tenancy or data segregation between compliance officers
- Fine-grained permissions (e.g., restricting date ranges per user)
- OAuth/OIDC integration specifics (implementation detail)
- Rate limiting (could be separate story if needed)
