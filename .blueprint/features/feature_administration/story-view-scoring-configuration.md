# Story: View Scoring Configuration

_Reference: `.blueprint/features/feature_administration/FEATURE_SPEC.md`_

---

## User Story

As a System Administrator, I want to view the current scoring weights and capping thresholds so that I can understand how the detection engine is configured.

---

## Context / Scope

- Actor: System Administrator
- Route: `GET /admin/scoring`
- This endpoint returns:
  - Component weights: postcode_weight, numbers_weight, text_weight
  - Capping thresholds: postcode_mismatch_cap, number_mismatch_cap
- Entry condition: User is authenticated with System Administrator role

---

## Acceptance Criteria

**AC-1 — Display current scoring weights**
- Given I am authenticated as a System Administrator,
- When I request the scoring configuration,
- Then I receive the current values for:
  - postcode_weight (e.g., 40)
  - numbers_weight (e.g., 20)
  - text_weight (e.g., 40)
- And the response includes HTTP 200.

**AC-2 — Display capping thresholds**
- Given I am authenticated as a System Administrator,
- When I request the scoring configuration,
- Then I receive the current capping thresholds:
  - postcode_mismatch_cap (e.g., 30)
  - number_mismatch_cap (e.g., 40)

**AC-3 — Unauthorised access denied**
- Given I am authenticated as a non-admin role,
- When I request the scoring configuration,
- Then I receive HTTP 403 Forbidden.

**AC-4 — Unauthenticated access denied**
- Given I am not authenticated,
- When I request the scoring configuration,
- Then I receive HTTP 401 Unauthorized.

**AC-5 — View action is logged**
- Given I am authenticated as a System Administrator,
- When I successfully retrieve the scoring configuration,
- Then the action is logged at INFO level with my user identity.

---

## Out of Scope

- Modifying scoring weights (covered in separate story)
- Historical scoring configuration values
- Per-source scoring weight overrides
