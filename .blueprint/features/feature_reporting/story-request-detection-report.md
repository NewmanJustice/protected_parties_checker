# Story — Request Detection Report

## User story
As a Compliance Officer, I want to request a detection report via API so that I can retrieve historical detection results for compliance review.

---

## Context / scope
- Actor: Compliance Officer (or API client with appropriate role)
- This is the foundational story for the reporting feature
- Route:
  - `GET /api/reports/detections`
- This endpoint returns: Detection audit log entries formatted as a report with metadata
- See: `.blueprint/features/feature_reporting/FEATURE_SPEC.md` for full feature context

---

## Acceptance criteria

**AC-1 — Successful report request**
- Given I am an authenticated user with the compliance role,
- When I send a GET request to `/api/reports/detections`,
- Then I receive a 200 OK response,
- And the response contains a report object with detection entries and metadata.

**AC-2 — Report metadata included**
- Given I request a detection report,
- When the report is generated successfully,
- Then the response includes metadata containing:
  - `generatedAt` (ISO-8601 timestamp),
  - `recordCount` (integer count of entries returned),
  - `filtersApplied` (object showing which filters were used).

**AC-3 — Empty result handling**
- Given no detection entries match the request criteria,
- When I request a detection report,
- Then I receive a 200 OK response,
- And the response contains an empty entries array,
- And `recordCount` is 0.

**AC-4 — Default format is JSON**
- Given I do not specify a format parameter,
- When I request a detection report,
- Then the response Content-Type is `application/json`,
- And the report data is returned as a JSON object.

**AC-5 — Report contains detection entry fields**
- Given detection entries exist in the audit log,
- When I request a detection report,
- Then each entry includes:
  - `timestamp` (when detection occurred),
  - `user` (who performed the detection),
  - `action` (detection action type),
  - `inputAddress` (address checked),
  - `matchScore` (0-100 integer),
  - `matchedParty` (protected party matched, if any),
  - `explainability` (scoring breakdown).

---

## Out of scope
- Filtering logic (covered in separate story)
- CSV export format (covered in separate story)
- Pagination (covered in separate story)
- Authorization enforcement details (covered in separate story)
- Audit logging of report generation (covered in separate story)
