# Story — Audit Report Generation

## User story
As a System Administrator, I want all report generation actions logged to the audit trail so that I can monitor compliance reporting activity and maintain a complete audit history.

---

## Context / scope
- Actors: System Administrator (monitoring), Compliance Officer (generates reports)
- Cross-cutting auditability concern for all reporting endpoints
- Route:
  - `GET /api/reports/detections` (triggers audit entry on success)
- Report generation itself becomes part of the immutable audit trail
- See: `.blueprint/features/feature_reporting/FEATURE_SPEC.md` for full feature context

---

## Acceptance criteria

**AC-1 — Successful report generation is logged**
- Given I successfully generate a detection report,
- When the report is returned,
- Then an audit entry is created with action type `REPORT_GENERATED`.

**AC-2 — Audit entry contains required fields**
- Given a report generation audit entry is created,
- Then the entry includes:
  - `timestamp` (when report was generated),
  - `user` (who requested the report),
  - `action` (`REPORT_GENERATED`),
  - `filtersApplied` (filter parameters used),
  - `recordCount` (number of entries returned),
  - `format` (json or csv).

**AC-3 — Audit entry is immutable**
- Given a report generation audit entry is created,
- Then the entry cannot be modified or deleted,
- And it is stored in the same audit log as detection entries.

**AC-4 — Failed report requests not logged as generated**
- Given a report request fails due to validation error (400) or authorization failure (401/403),
- Then no `REPORT_GENERATED` audit entry is created,
- And (for auth failures) an unauthorized access audit entry is created instead.

**AC-5 — Audit log queryable for report activity**
- Given report generation audit entries exist,
- When I query the audit log filtering by action type `REPORT_GENERATED`,
- Then I can retrieve a history of all report generation activity.

---

## Out of scope
- Separate reporting endpoint for audit log queries (uses existing audit infrastructure)
- Report generation notifications or alerts
- Audit log retention policies
- Audit log export as separate feature
- Performance metrics logging (separate concern)
