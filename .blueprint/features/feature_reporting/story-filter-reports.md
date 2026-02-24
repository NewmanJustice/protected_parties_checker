# Story — Filter Detection Reports

## User story
As a Compliance Officer, I want to filter detection reports by date range, user, and score so that I can retrieve specific subsets of detection history relevant to my review.

---

## Context / scope
- Actor: Compliance Officer (or API client with appropriate role)
- Builds on: `story-request-detection-report.md`
- Route:
  - `GET /api/reports/detections?dateFrom=&dateTo=&user=&minScore=&maxScore=&action=`
- All filter parameters are optional and combined with AND logic
- See: `.blueprint/features/feature_reporting/FEATURE_SPEC.md` for full feature context

---

## Acceptance criteria

**AC-1 — Filter by date range**
- Given I specify `dateFrom` and/or `dateTo` parameters (ISO-8601 format),
- When I request a detection report,
- Then only entries with timestamps within the specified range are returned,
- And the range is inclusive of both boundaries.

**AC-2 — Filter by user**
- Given I specify a `user` parameter,
- When I request a detection report,
- Then only entries where the detection was performed by that user are returned.

**AC-3 — Filter by score range**
- Given I specify `minScore` and/or `maxScore` parameters (integers 0-100),
- When I request a detection report,
- Then only entries with matchScore within the specified range are returned,
- And the range is inclusive of both boundaries.

**AC-4 — Filter by action type**
- Given I specify an `action` parameter,
- When I request a detection report,
- Then only entries with that action type are returned.

**AC-5 — Filters combine with AND logic**
- Given I specify multiple filter parameters,
- When I request a detection report,
- Then only entries matching ALL specified criteria are returned.

**AC-6 — Invalid date range validation**
- Given I specify a `dateFrom` that is after `dateTo`,
- When I request a detection report,
- Then I receive a 400 Bad Request response,
- And the error message indicates the date range is invalid.

**AC-7 — Invalid score range validation**
- Given I specify `minScore` or `maxScore` outside 0-100,
- When I request a detection report,
- Then I receive a 400 Bad Request response,
- And the error message indicates the score value is invalid.

---

## Out of scope
- Complex query operators (OR, NOT)
- Full-text search within address fields
- Regex or wildcard matching on user parameter
- Saved filter presets
