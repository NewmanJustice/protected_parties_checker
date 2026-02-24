# Test Specification - Reporting Feature

## Understanding
The Reporting feature enables Compliance Officers to export detection history via REST API. Key capabilities include:
- Request detection reports via `GET /api/reports/detections`
- Filter by date range, user, score threshold, and action type
- Export in JSON (default) or CSV format
- Paginate large result sets (max 1000 per page)
- Role-based access control (compliance role required)
- Audit logging of all report generation actions

## AC to Test ID Mapping

### Story: Request Detection Report (story-request-detection-report.md)
| AC | Test ID | Scenario |
|----|---------|----------|
| AC-1 | RDR-1.1 | Authenticated compliance user gets 200 OK with report |
| AC-2 | RDR-2.1 | Response includes generatedAt, recordCount, filtersApplied |
| AC-3 | RDR-3.1 | Empty criteria returns 200 with empty entries and recordCount=0 |
| AC-4 | RDR-4.1 | Default format is JSON (application/json) |
| AC-5 | RDR-5.1 | Each entry contains required fields (timestamp, user, action, etc.) |

### Story: Filter Reports (story-filter-reports.md)
| AC | Test ID | Scenario |
|----|---------|----------|
| AC-1 | FR-1.1 | Filter by dateFrom/dateTo returns entries in range (inclusive) |
| AC-2 | FR-2.1 | Filter by user returns only that user's entries |
| AC-3 | FR-3.1 | Filter by minScore/maxScore returns entries in range |
| AC-4 | FR-4.1 | Filter by action returns only matching action type |
| AC-5 | FR-5.1 | Multiple filters combine with AND logic |
| AC-6 | FR-6.1 | dateFrom after dateTo returns 400 Bad Request |
| AC-7 | FR-7.1 | Score outside 0-100 returns 400 Bad Request |

### Story: Export CSV (story-export-csv.md)
| AC | Test ID | Scenario |
|----|---------|----------|
| AC-1 | CSV-1.1 | format=csv returns text/csv content type |
| AC-2 | CSV-2.1 | CSV contains correct header row |
| AC-3 | CSV-3.1 | CSV data rows match detection entries |
| AC-4 | CSV-4.1 | Special characters escaped per RFC 4180 |
| AC-5 | CSV-5.1 | Empty result returns CSV with header only |
| AC-6 | CSV-6.1 | Filters apply to CSV export |
| AC-7 | CSV-7.1 | Invalid format returns 400 with supported formats list |

### Story: Paginate Results (story-paginate-results.md)
| AC | Test ID | Scenario |
|----|---------|----------|
| AC-1 | PAG-1.1 | page parameter returns specific page |
| AC-2 | PAG-2.1 | pageSize limits entries returned |
| AC-3 | PAG-3.1 | No params returns first page with default size |
| AC-4 | PAG-4.1 | Response includes pagination metadata |
| AC-5 | PAG-5.1 | pageSize > 1000 capped at 1000 |
| AC-6 | PAG-6.1 | Out of range page returns empty entries with metadata |
| AC-7 | PAG-7.1 | Pagination works with filters |

### Story: Authorize Report Access (story-authorize-report-access.md)
| AC | Test ID | Scenario |
|----|---------|----------|
| AC-1 | AUTH-1.1 | Compliance role gets 200 OK |
| AC-2 | AUTH-2.1 | No auth returns 401 Unauthorized |
| AC-3 | AUTH-3.1 | Non-compliance role returns 403 Forbidden |
| AC-4 | AUTH-4.1 | Invalid/expired token returns 401 |
| AC-5 | AUTH-5.1 | Unauthorized access logged to audit |

### Story: Audit Report Generation (story-audit-report-generation.md)
| AC | Test ID | Scenario |
|----|---------|----------|
| AC-1 | AUD-1.1 | Successful report creates REPORT_GENERATED audit entry |
| AC-2 | AUD-2.1 | Audit entry contains required fields |
| AC-3 | AUD-3.1 | Audit entries are immutable |
| AC-4 | AUD-4.1 | Failed requests do not create REPORT_GENERATED entry |
| AC-5 | AUD-5.1 | Audit log queryable by REPORT_GENERATED action |

## Key Assumptions
- Bearer token auth pattern follows existing tests (e.g., `Bearer valid-compliance-officer`)
- Audit log provides queryable API for verification
- Test data exists in audit log or is seeded by test setup
- Date filters use ISO-8601 format (e.g., `2024-01-01T00:00:00Z`)
- Score values are integers 0-100 (inclusive)
- Pagination is 1-indexed (page=1 is first page)
- CSV escaping follows RFC 4180 standard
