# Story: View System Status

_Reference: `.blueprint/features/feature_administration/FEATURE_SPEC.md`_

---

## User Story

As a System Administrator, I want to view system health and ingestion status so that I can monitor the operational state of the detection engine.

---

## Context / Scope

- Actor: System Administrator
- Route: `GET /admin/status`
- This endpoint returns aggregated health information:
  - Ingestion state (PENDING, LOADING, READY, ERROR)
  - Sources configured vs. sources loaded
  - Total addresses indexed
  - Total unique tokens
  - Error count
  - Last ingestion duration
- Entry condition: User is authenticated with System Administrator role

---

## Acceptance Criteria

**AC-1 — Display ingestion state**
- Given I am authenticated as a System Administrator,
- When I request the system status,
- Then I receive the current ingestion state as one of: PENDING, LOADING, READY, ERROR.

**AC-2 — Display source statistics**
- Given I am authenticated as a System Administrator,
- When I request the system status,
- Then I receive:
  - Number of configured data sources
  - Number of successfully loaded data sources
  - List of failed sources (if any) with error reasons.

**AC-3 — Display index statistics**
- Given I am authenticated as a System Administrator,
- When I request the system status,
- Then I receive:
  - Total addresses indexed across all sources
  - Total unique tokens in the IDF index.

**AC-4 — Display performance metrics**
- Given I am authenticated as a System Administrator,
- When I request the system status,
- Then I receive:
  - Last ingestion duration in milliseconds
  - Total error count since last reload.

**AC-5 — Unauthorised access denied**
- Given I am authenticated as a non-admin role,
- When I request the system status,
- Then I receive HTTP 403 Forbidden.

**AC-6 — View action is logged**
- Given I am authenticated as a System Administrator,
- When I successfully retrieve the system status,
- Then the action is logged at INFO level with my user identity.

---

## Out of Scope

- Historical status snapshots or trends
- Real-time alerting on state changes
- Detailed per-address diagnostics
