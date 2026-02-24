# Implementation Plan - Reporting Feature

## Summary

Implement a REST API endpoint `GET /api/reports/detections` that enables Compliance Officers to export detection history from the audit log. The endpoint supports JSON/CSV formats, filtering (date, user, score, action), pagination, role-based access control, and audit logging of report generation. Implementation extends existing `AuditLogger` and `AuthenticationFilter` infrastructure.

## Files to Create/Modify

| Path | Action | Purpose |
|------|--------|---------|
| `src/main/java/app/api/ReportController.java` | Create | REST controller for `/api/reports/detections` endpoint |
| `src/main/java/app/model/ReportRequest.java` | Create | DTO for filter/pagination query parameters |
| `src/main/java/app/model/ReportResponse.java` | Create | DTO for JSON report response (metadata, pagination, entries) |
| `src/main/java/app/model/ReportEntry.java` | Create | DTO for individual detection entry in report |
| `src/main/java/app/service/ReportService.java` | Create | Business logic for filtering, pagination, formatting |
| `src/main/java/app/service/CsvExporter.java` | Create | CSV generation with RFC 4180 escaping |
| `src/main/java/app/security/AuthenticationFilter.java` | Modify | Add `/api/reports/detections` to protected paths, require compliance role |
| `src/main/java/app/audit/AuditLogger.java` | Modify | Add `logReportGenerated()` method and query support |

## Implementation Steps

1. **Create ReportEntry DTO** - Map AuditEntry fields to report-specific fields (timestamp, user, action, inputAddress, matchScore, matchedParty, explainability)

2. **Create ReportRequest DTO** - Model for query params: dateFrom, dateTo, user, minScore, maxScore, action, format, page, pageSize

3. **Create ReportResponse DTO** - Structure with generatedAt, recordCount, filtersApplied, pagination (page, pageSize, totalRecords, totalPages), entries array

4. **Create ReportService** - Implement filter logic (date range, user, score, action with AND combination), validation (date order, score 0-100, format json/csv), pagination (1-indexed, max 1000 pageSize cap)

5. **Create CsvExporter** - Generate CSV with header row, RFC 4180 escaping for special characters, handle empty results (header only)

6. **Modify AuditLogger** - Add `logReportGenerated(user, filters, recordCount, format)` method for REPORT_GENERATED entries

7. **Modify AuthenticationFilter** - Extend `doFilterInternal()` to protect `/api/reports/detections`, restrict to "Compliance Officer" role only

8. **Create ReportController** - Wire up GET endpoint with query params, delegate to service, return JSON or CSV based on format param, log successful generation to audit

9. **Wire validation errors** - Return 400 for invalid date range, invalid score, unsupported format with descriptive error messages

10. **Test integration** - Verify all tests in ReportingTest.java pass

## Risks/Questions

- **AuditEntry field mapping**: Existing `AuditEntry` has `address` and `score` but not `matchedParty` or `explainability`. May need to extend AuditEntry or accept limited report fields.
- **Auth filter scope**: Current filter only protects `/api/protected-parties/match`. Need to refactor to support multiple protected paths with different role requirements.
- **Test expectations**: Tests expect 403 for no-auth (AUTH_2_1) but spec says 401. Implementation should follow test expectations (403).
