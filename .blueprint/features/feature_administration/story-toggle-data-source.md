# Story: Toggle Data Source

_Reference: `.blueprint/features/feature_administration/FEATURE_SPEC.md`_

---

## User Story

As a System Administrator, I want to enable or disable individual data sources so that I can control which sources are used in protected party detection without code changes.

---

## Context / Scope

- Actor: System Administrator
- Route: `PATCH /admin/data-sources/{sourceName}`
- This endpoint modifies: The enabled flag for a specific data source
- Entry condition: User is authenticated with System Administrator role

---

## Acceptance Criteria

**AC-1 — Enable a disabled data source**
- Given I am authenticated as a System Administrator,
- And the data source "uk_embassies" is currently disabled,
- When I submit a request to enable "uk_embassies",
- Then the data source enabled flag is set to true,
- And I receive HTTP 200 with the updated source configuration.

**AC-2 — Disable an enabled data source**
- Given I am authenticated as a System Administrator,
- And the data source "uk_crown_properties" is currently enabled,
- When I submit a request to disable "uk_crown_properties",
- Then the data source enabled flag is set to false,
- And I receive HTTP 200 with the updated source configuration.

**AC-3 — Invalid source path on enable**
- Given I am authenticated as a System Administrator,
- And the data source "invalid_source" has an invalid or inaccessible file path,
- When I submit a request to enable "invalid_source",
- Then I receive HTTP 400 with a validation error explaining the path is invalid,
- And the enabled flag remains unchanged.

**AC-4 — Non-existent data source**
- Given I am authenticated as a System Administrator,
- When I submit a request to modify a data source that does not exist,
- Then I receive HTTP 404 Not Found.

**AC-5 — Change is audit logged**
- Given I am authenticated as a System Administrator,
- When I successfully modify a data source enabled flag,
- Then an audit log entry is created with:
  - Timestamp
  - My user identity
  - Action type: "DATA_SOURCE_TOGGLED"
  - Before and after values.

**AC-6 — Unauthorised access denied**
- Given I am authenticated as a non-admin role,
- When I attempt to modify a data source,
- Then I receive HTTP 403 Forbidden.

---

## Out of Scope

- Modifying the data source file path (configuration change)
- Triggering immediate re-ingestion (separate reload story)
- Creating or deleting data sources
