# Story — Paginate Report Results

## User story
As a Compliance Officer, I want to paginate large detection reports so that I can retrieve results in manageable chunks without overwhelming system resources.

---

## Context / scope
- Actor: Compliance Officer (or API client with appropriate role)
- Builds on: `story-request-detection-report.md`
- Route:
  - `GET /api/reports/detections?page=&pageSize=`
- Maximum page size is capped at system limit (default: 1000 records)
- See: `.blueprint/features/feature_reporting/FEATURE_SPEC.md` for full feature context

---

## Acceptance criteria

**AC-1 — Request specific page**
- Given I specify a `page` parameter (1-indexed),
- When I request a detection report,
- Then I receive the entries for that page only.

**AC-2 — Request specific page size**
- Given I specify a `pageSize` parameter,
- When I request a detection report,
- Then at most that many entries are returned.

**AC-3 — Default pagination behaviour**
- Given I do not specify pagination parameters,
- When I request a detection report,
- Then the first page is returned with the default page size.

**AC-4 — Pagination metadata in response**
- Given I request a paginated report,
- When the report is generated,
- Then the response metadata includes:
  - `page` (current page number),
  - `pageSize` (entries per page),
  - `totalRecords` (total matching entries across all pages),
  - `totalPages` (calculated total pages).

**AC-5 — Page size cap enforced**
- Given I specify a `pageSize` greater than the system maximum (1000),
- When I request a detection report,
- Then `pageSize` is capped at the maximum,
- And the response proceeds with the capped value.

**AC-6 — Out of range page returns empty**
- Given I request a page number beyond the total pages,
- When I request a detection report,
- Then I receive a 200 OK response,
- And the entries array is empty,
- And the pagination metadata still reflects total counts.

**AC-7 — Pagination works with filters**
- Given I specify both filter parameters and pagination parameters,
- When I request a detection report,
- Then filters are applied first,
- And pagination is applied to the filtered result set.

---

## Out of scope
- Cursor-based pagination (offset-based pagination is used)
- Streaming/chunked transfer encoding
- Configurable system-wide page size limit via API
- Sorting options (entries returned in timestamp order by default)
