# Story: Readiness Probe

_Reference: `.blueprint/features/feature_health-monitoring/FEATURE_SPEC.md`_

---

## User Story

As **Kubernetes**, I want to poll a readiness probe endpoint so that I can determine whether the application can accept traffic.

---

## Context / Scope

- Actor: Container orchestration platform (Kubernetes)
- Endpoint: `GET /health/ready`
- Unauthenticated access required
- Readiness semantics: "Can the application serve requests successfully?"
- Returning DOWN removes pod from service (traffic routing stops)
- Integrates with ingestion state to ensure index is loaded before accepting traffic

---

## Acceptance Criteria

**AC-1 — Readiness probe returns UP when index is loaded**
- Given the protected address index is loaded (ingestion state is READY),
- When a GET request is made to `/health/ready`,
- Then the response status code is `200`,
- And the response body contains status `UP` with component details.

**AC-2 — Readiness probe returns component details**
- Given the application is ready,
- When a GET request is made to `/health/ready`,
- Then the response body includes:
  ```json
  {
    "status": "UP",
    "components": {
      "addressIndex": {
        "status": "UP",
        "details": {
          "state": "READY",
          "addressCount": <number>
        }
      }
    }
  }
  ```

**AC-3 — Readiness probe returns DOWN during startup**
- Given the protected address index is initialising (ingestion state is PENDING or LOADING),
- When a GET request is made to `/health/ready`,
- Then the response status code is `503`,
- And the response body contains status `DOWN`.

**AC-4 — Readiness probe returns DOWN on ingestion failure**
- Given the protected address index failed to load (ingestion state is ERROR),
- When a GET request is made to `/health/ready`,
- Then the response status code is `503`,
- And the response body contains status `DOWN`,
- And the addressIndex component status reflects the error state.

**AC-5 — Readiness probe does not require authentication**
- Given no authentication token is provided in the request,
- When a GET request is made to `/health/ready`,
- Then the request is processed without authentication error.

**AC-6 — Readiness probe responds within performance threshold**
- Given the application is running,
- When a GET request is made to `/health/ready`,
- Then the response is returned within 100ms under normal conditions.

---

## Out of Scope

- Modifying ingestion state (readiness is state-observing only)
- Exposing protected party data in health response
- Database connection checks (no database in current architecture)
- External service dependency checks (none currently)
- Audit logging of readiness probe requests
