# Story: Basic Health Endpoint

_Reference: `.blueprint/features/feature_health-monitoring/FEATURE_SPEC.md`_

---

## User Story

As an **infrastructure component** (load balancer), I want to poll a simple health endpoint so that I can determine whether the service is available for traffic routing.

---

## Context / Scope

- Actor: Infrastructure/Platform (non-human)
- Endpoint: `GET /health`
- Unauthenticated access required
- This endpoint provides the simplest possible health signal for load balancer integration

---

## Acceptance Criteria

**AC-1 — Health endpoint returns UP when service is running**
- Given the application is running normally,
- When a GET request is made to `/health`,
- Then the response status code is `200`,
- And the response body contains `{"status": "UP"}`.

**AC-2 — Health endpoint returns DOWN on critical failure**
- Given the application has detected a critical unrecoverable failure,
- When a GET request is made to `/health`,
- Then the response status code is `503`,
- And the response body contains `{"status": "DOWN"}`.

**AC-3 — Health endpoint does not require authentication**
- Given no authentication token is provided in the request,
- When a GET request is made to `/health`,
- Then the request is processed without authentication error,
- And the response is returned as per AC-1 or AC-2.

**AC-4 — Health endpoint responds within performance threshold**
- Given the application is running,
- When a GET request is made to `/health`,
- Then the response is returned within 100ms under normal conditions.

**AC-5 — Health endpoint does not expose sensitive data**
- Given a GET request is made to `/health`,
- When the response is returned,
- Then the response body contains only the status field,
- And no protected party data, credentials, or internal system details are exposed.

---

## Out of Scope

- Detailed component status (covered by readiness probe)
- Metrics exposure (covered by metrics endpoint story)
- Authenticated health checks (intentionally unauthenticated)
- Health check request audit logging (high volume, no business significance)
