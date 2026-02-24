# Story: Liveness Probe

_Reference: `.blueprint/features/feature_health-monitoring/FEATURE_SPEC.md`_

---

## User Story

As **Kubernetes**, I want to poll a liveness probe endpoint so that I can determine whether the application process should be restarted.

---

## Context / Scope

- Actor: Container orchestration platform (Kubernetes)
- Endpoint: `GET /health/live`
- Unauthenticated access required
- Liveness semantics: "Is the process running and not deadlocked?"
- Returning DOWN triggers container restart (should be conservative)

---

## Acceptance Criteria

**AC-1 — Liveness probe returns UP when JVM is responsive**
- Given the JVM is running and responsive,
- When a GET request is made to `/health/live`,
- Then the response status code is `200`,
- And the response body contains `{"status": "UP"}`.

**AC-2 — Liveness probe returns DOWN on catastrophic failure**
- Given the application is in an unrecoverable state (e.g., deadlock, out of memory),
- When a GET request is made to `/health/live`,
- Then the response status code is `503`,
- And the response body contains `{"status": "DOWN"}`.

**AC-3 — Liveness probe is independent of dependency state**
- Given the protected address index is not loaded (ingestion state is PENDING, LOADING, or ERROR),
- When a GET request is made to `/health/live`,
- Then the response status code is `200`,
- And the response body contains `{"status": "UP"}`,
- Because liveness should only reflect application process health, not dependency availability.

**AC-4 — Liveness probe does not require authentication**
- Given no authentication token is provided in the request,
- When a GET request is made to `/health/live`,
- Then the request is processed without authentication error.

**AC-5 — Liveness probe responds within performance threshold**
- Given the application is running,
- When a GET request is made to `/health/live`,
- Then the response is returned within 100ms under normal conditions.

---

## Out of Scope

- Checking dependency availability (that is readiness, not liveness)
- Detailed diagnostic information in response
- Custom liveness checks beyond JVM health
- Audit logging of liveness probe requests
