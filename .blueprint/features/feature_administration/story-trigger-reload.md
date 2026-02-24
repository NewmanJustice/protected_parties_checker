# Story: Trigger Configuration Reload

_Reference: `.blueprint/features/feature_administration/FEATURE_SPEC.md`_

---

## User Story

As a System Administrator, I want to trigger a configuration reload so that data source changes and updated files are re-ingested without restarting the application.

---

## Context / Scope

- Actor: System Administrator
- Route: `POST /admin/reload`
- This endpoint triggers:
  1. Re-reading data source configurations
  2. Re-ingesting all enabled data sources
  3. Rebuilding the IDF index
- Entry condition: User is authenticated with System Administrator role

---

## Acceptance Criteria

**AC-1 — Trigger reload successfully**
- Given I am authenticated as a System Administrator,
- And the system is in READY state,
- When I trigger a reload,
- Then the system transitions to LOADING state,
- And I receive HTTP 202 Accepted with a status indicating reload has started.

**AC-2 — Reload completes successfully**
- Given a reload has been triggered,
- When all enabled data sources are successfully re-ingested,
- Then the system transitions to READY state,
- And the index reflects the latest data from all enabled sources.

**AC-3 — Reload handles source errors gracefully**
- Given a reload has been triggered,
- When one data source fails to load (e.g., file not found),
- Then the system transitions to ERROR state,
- And the error is recorded in system status with the failing source name and reason,
- And other sources that loaded successfully remain available.

**AC-4 — Concurrent reload prevented**
- Given I am authenticated as a System Administrator,
- And a reload is already in progress (state = LOADING),
- When I attempt to trigger another reload,
- Then I receive HTTP 409 Conflict with message: "Reload already in progress".

**AC-5 — Reload action is audit logged**
- Given I am authenticated as a System Administrator,
- When I trigger a reload,
- Then an audit log entry is created with:
  - Timestamp
  - My user identity
  - Action type: "RELOAD_TRIGGERED"
  - Details including sources being reloaded.

**AC-6 — Reload completion is audit logged**
- Given a reload was triggered,
- When the reload completes (successfully or with errors),
- Then an audit log entry is created with:
  - Action type: "RELOAD_COMPLETED"
  - Final state (READY or ERROR)
  - Duration
  - Error details if applicable.

**AC-7 — Unauthorised access denied**
- Given I am authenticated as a non-admin role,
- When I attempt to trigger a reload,
- Then I receive HTTP 403 Forbidden.

---

## Out of Scope

- Selective reload of individual data sources
- Rollback to previous index on failure
- Real-time progress streaming during reload
