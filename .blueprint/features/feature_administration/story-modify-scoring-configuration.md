# Story: Modify Scoring Configuration

_Reference: `.blueprint/features/feature_administration/FEATURE_SPEC.md`_

---

## User Story

As a System Administrator, I want to modify scoring weights and capping thresholds so that I can tune detection accuracy without requiring code changes.

---

## Context / Scope

- Actor: System Administrator
- Route: `PUT /admin/scoring`
- This endpoint modifies:
  - Component weights: postcode_weight, numbers_weight, text_weight
  - Capping thresholds: postcode_mismatch_cap, number_mismatch_cap
- Entry condition: User is authenticated with System Administrator role

---

## Acceptance Criteria

**AC-1 — Update scoring weights**
- Given I am authenticated as a System Administrator,
- When I submit new weights (postcode: 50, numbers: 20, text: 30) that sum to 100,
- Then the scoring engine is updated with the new weights,
- And I receive HTTP 200 with the updated configuration.

**AC-2 — Weights must sum to 100**
- Given I am authenticated as a System Administrator,
- When I submit weights that do not sum to 100 (e.g., 50, 30, 30 = 110),
- Then I receive HTTP 400 with validation error: "Component weights must sum to 100",
- And the existing configuration remains unchanged.

**AC-3 — Update capping thresholds**
- Given I am authenticated as a System Administrator,
- When I submit valid cap values (postcode_mismatch_cap: 25, number_mismatch_cap: 35),
- Then the scoring engine is updated with the new caps,
- And I receive HTTP 200 with the updated configuration.

**AC-4 — Cap values must be 0-100**
- Given I am authenticated as a System Administrator,
- When I submit a cap value outside 0-100 range (e.g., postcode_mismatch_cap: 150),
- Then I receive HTTP 400 with validation error: "Cap values must be between 0 and 100",
- And the existing configuration remains unchanged.

**AC-5 — Partial update rejected**
- Given I am authenticated as a System Administrator,
- When I submit a request with missing required fields,
- Then I receive HTTP 400 with validation error listing missing fields,
- And the existing configuration remains unchanged.

**AC-6 — Change is audit logged**
- Given I am authenticated as a System Administrator,
- When I successfully modify the scoring configuration,
- Then an audit log entry is created with:
  - Timestamp
  - My user identity
  - Action type: "SCORING_CONFIG_UPDATED"
  - Before and after values for all modified fields.

**AC-7 — Unauthorised access denied**
- Given I am authenticated as a non-admin role,
- When I attempt to modify scoring configuration,
- Then I receive HTTP 403 Forbidden.

---

## Out of Scope

- Persisting changes to configuration file (runtime-only per current assumption)
- Minimum/maximum bounds on individual weights
- Optimistic locking for concurrent modifications
