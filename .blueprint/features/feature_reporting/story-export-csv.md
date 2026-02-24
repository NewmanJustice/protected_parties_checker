# Story — Export Report as CSV

## User story
As a Compliance Officer, I want to export detection reports in CSV format so that I can analyse the data in spreadsheet tools or submit it in tabular format for regulatory compliance.

---

## Context / scope
- Actor: Compliance Officer (or API client with appropriate role)
- Builds on: `story-request-detection-report.md`
- Route:
  - `GET /api/reports/detections?format=csv`
- CSV format provides tabular export suitable for spreadsheet analysis
- See: `.blueprint/features/feature_reporting/FEATURE_SPEC.md` for full feature context

---

## Acceptance criteria

**AC-1 — Request CSV format**
- Given I am an authenticated user with the compliance role,
- When I send a GET request to `/api/reports/detections?format=csv`,
- Then I receive a 200 OK response,
- And the response Content-Type is `text/csv`.

**AC-2 — CSV contains header row**
- Given I request a CSV report,
- When the report is generated,
- Then the first row contains column headers:
  - `timestamp`, `user`, `action`, `inputAddress`, `matchScore`, `matchedParty`.

**AC-3 — CSV data rows match entries**
- Given detection entries exist,
- When I request a CSV report,
- Then each detection entry is represented as one row,
- And values are correctly mapped to columns.

**AC-4 — CSV handles special characters**
- Given a detection entry contains commas, quotes, or newlines in field values,
- When I request a CSV report,
- Then those values are properly escaped according to RFC 4180,
- And the CSV remains parseable.

**AC-5 — Empty CSV report**
- Given no detection entries match the request criteria,
- When I request a CSV report,
- Then I receive a 200 OK response,
- And the CSV contains only the header row.

**AC-6 — Filters apply to CSV export**
- Given I specify filter parameters alongside `format=csv`,
- When I request a CSV report,
- Then the same filtering logic applies as for JSON format.

**AC-7 — Invalid format parameter**
- Given I specify an unsupported format value (e.g., `format=pdf`),
- When I request a detection report,
- Then I receive a 400 Bad Request response,
- And the error message indicates supported formats are `json` and `csv`.

---

## Out of scope
- PDF export format (deferred to future iteration)
- XML export format
- Custom column selection
- Column reordering
- Explainability field in CSV (complex nested data not suitable for tabular format)
