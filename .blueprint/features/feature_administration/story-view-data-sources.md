# Story: View Data Sources

_Reference: `.blueprint/features/feature_administration/FEATURE_SPEC.md`_

---

## User Story

As a System Administrator, I want to view all configured data sources and their current state so that I can understand which sources are active in the detection engine.

---

## Context / Scope

- Actor: System Administrator
- Route: `GET /admin/data-sources`
- This screen displays: List of data sources with name, path, and enabled status
- Entry condition: User is authenticated with System Administrator role

---

## Acceptance Criteria

**AC-1 — Display data source list**
- Given I am authenticated as a System Administrator,
- When I request the list of data sources,
- Then I receive a list containing each configured source with its name, file path, and enabled status.

**AC-2 — Empty state handling**
- Given no data sources are configured,
- When I request the list of data sources,
- Then I receive an empty list with HTTP 200.

**AC-3 — Unauthorised access denied**
- Given I am authenticated as a Compliance Officer or Data Analyst (non-admin role),
- When I request the list of data sources,
- Then I receive HTTP 403 Forbidden.

**AC-4 — Unauthenticated access denied**
- Given I am not authenticated (no Bearer token),
- When I request the list of data sources,
- Then I receive HTTP 401 Unauthorized.

**AC-5 — View action is logged**
- Given I am authenticated as a System Administrator,
- When I successfully retrieve the data source list,
- Then the action is logged at INFO level with my user identity.

---

## Out of Scope

- Modifying data source configurations (covered in separate story)
- Creating or deleting data source files
- Viewing content within data source files
