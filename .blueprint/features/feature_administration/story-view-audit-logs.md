# Story: View Audit Logs

_Reference: `.blueprint/features/feature_administration/FEATURE_SPEC.md`_

---

## User Story

As a System Administrator, I want to view audit logs with filtering and pagination so that I can review operational history and investigate issues.

---

## Context / Scope

- Actor: System Administrator
- Route: `GET /admin/audit-logs`
- Query parameters:
  - `startDate` (optional): ISO date, filter logs from this date
  - `endDate` (optional): ISO date, filter logs until this date
  - `actionType` (optional): Filter by action type (e.g., DATA_SOURCE_TOGGLED, SCORING_CONFIG_UPDATED)
  - `user` (optional): Filter by acting user
  - `page` (optional, default: 0): Page number for pagination
  - `size` (optional, default: 50): Page size
- Entry condition: User is authenticated with System Administrator role

---

## Acceptance Criteria

**AC-1 — Display paginated audit logs**
- Given I am authenticated as a System Administrator,
- When I request audit logs without filters,
- Then I receive a paginated list of audit entries ordered by timestamp descending,
- And each entry contains: timestamp, user, actionType, and details.

**AC-2 — Filter by date range**
- Given I am authenticated as a System Administrator,
- When I request audit logs with startDate=2026-02-01 and endDate=2026-02-15,
- Then I receive only entries with timestamps within that date range (inclusive).

**AC-3 — Filter by action type**
- Given I am authenticated as a System Administrator,
- When I request audit logs with actionType=SCORING_CONFIG_UPDATED,
- Then I receive only entries where actionType equals SCORING_CONFIG_UPDATED.

**AC-4 — Filter by user**
- Given I am authenticated as a System Administrator,
- When I request audit logs with user=admin@example.com,
- Then I receive only entries where the acting user matches admin@example.com.

**AC-5 — Empty result set**
- Given I am authenticated as a System Administrator,
- When I request audit logs with filters that match no entries,
- Then I receive HTTP 200 with an empty list and totalElements: 0.

**AC-6 — Pagination metadata**
- Given I am authenticated as a System Administrator,
- When I request audit logs with page=1 and size=20,
- Then the response includes:
  - Current page number
  - Total pages
  - Total elements
  - Page size.

**AC-7 — Unauthorised access denied**
- Given I am authenticated as a non-admin role,
- When I request audit logs,
- Then I receive HTTP 403 Forbidden.

---

## Out of Scope

- Modifying or deleting audit log entries (logs are immutable)
- Exporting audit logs to external formats
- Real-time streaming of new audit entries
