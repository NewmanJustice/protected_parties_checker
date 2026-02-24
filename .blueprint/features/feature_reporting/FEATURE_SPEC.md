# Feature Specification — Reporting

## 1. Feature Intent
**Why this feature exists.**

Compliance officers require the ability to export detection history and results for review, evidence gathering, and regulatory submission. The Protected Parties Checker already produces match results with explainability data and logs all detection actions via the audit system. This feature surfaces that information as exportable reports, bridging the gap between operational detection and compliance documentation.

This feature directly supports the system lifecycle step "Generate reports" (see `.blueprint/system_specification/SYSTEM_SPEC.md`) and the key rule that "Reports must be exportable in standard formats."

---

## 2. Scope

### In Scope
- API endpoints to generate and retrieve reports
- Filtering detection results by date range, user, score threshold, and result status
- Export formats: JSON (structured), CSV (tabular)
- Report metadata: generation timestamp, filter criteria applied, record count
- Pagination for large result sets
- Audit logging of report generation actions

### Out of Scope
- PDF generation (deferred to future iteration)
- Scheduled/automated report generation (future enhancement)
- Email delivery of reports
- Long-term report storage or archival
- UI for report configuration (API-first approach)
- Real-time streaming exports

---

## 3. Actors Involved

### Compliance Officer
- **Can:** Request detection reports with filters, download reports in supported formats, view report generation history
- **Cannot:** Access reports without appropriate role authorization, modify underlying audit data

### System Administrator
- **Can:** Monitor report generation activity, configure report retention policies (if implemented)
- **Cannot:** Generate compliance reports without compliance role

### Consuming Service (API Client)
- **Can:** Programmatically request reports via REST API
- **Cannot:** Bypass authentication or role requirements

---

## 4. Behaviour Overview

### Happy Path
1. User (with appropriate role) requests a detection report via API
2. System validates request parameters and user authorization
3. System queries audit log data based on specified filters
4. System formats results in requested export format (JSON or CSV)
5. System logs the report generation action to audit trail
6. System returns the report data with metadata

### Key Alternatives
- **No results match filters:** Return empty report with metadata indicating zero records
- **Large result set:** Apply pagination; return first page with continuation token or pagination metadata
- **Invalid date range:** Return validation error with guidance
- **Unauthorized user:** Return 403 Forbidden; log unauthorized access attempt

### User-Visible Outcomes
- Downloadable report file in requested format
- Report metadata including record count, filter criteria, generation timestamp
- Confirmation that report generation was logged for audit purposes

---

## 5. State & Lifecycle Interactions

This feature is **state-reading, not state-modifying**.

- **States accessed:** Detection audit logs (read-only access to historical detection records)
- **States created:** Report generation audit entries (new audit log entries for report actions)
- **States not affected:** Detection results, protected address data, system configuration

The reporting feature operates after the detection lifecycle has completed. It reads from the immutable audit log without modifying detection state.

---

## 6. Rules & Decision Logic

### R1: Filter Application
- **Description:** All filter parameters are optional and combined with AND logic
- **Inputs:** dateFrom, dateTo, user, minScore, maxScore, action
- **Outputs:** Filtered set of audit entries
- **Deterministic:** Yes

### R2: Date Range Validation
- **Description:** dateFrom must not be after dateTo; both must be valid ISO-8601 timestamps
- **Inputs:** dateFrom, dateTo
- **Outputs:** Validation pass/fail
- **Deterministic:** Yes

### R3: Score Threshold
- **Description:** minScore and maxScore must be integers 0-100
- **Inputs:** minScore, maxScore
- **Outputs:** Filtered entries where score falls within range (inclusive)
- **Deterministic:** Yes

### R4: Pagination Limits
- **Description:** Maximum page size capped at configurable limit (default: 1000 records)
- **Inputs:** pageSize, pageNumber
- **Outputs:** Paginated result set
- **Deterministic:** Yes

### R5: Export Format Selection
- **Description:** Default format is JSON; CSV available on request
- **Inputs:** format parameter (json|csv)
- **Outputs:** Formatted report data
- **Deterministic:** Yes

---

## 7. Dependencies

### System Components
- **AuditLogger:** Primary data source for detection history (see `src/main/java/app/audit/AuditLogger.java`)
- **AuditEntry:** Data model for audit records (see `src/main/java/app/audit/AuditEntry.java`)
- **AuthenticationFilter:** Role-based access control enforcement

### Operational Dependencies
- Audit log data must be available and queryable
- System must have sufficient memory/resources to assemble report data

### Policy Dependencies
- Data retention policies (if any) determine how far back reports can query
- Role definitions must include reporting permissions

---

## 8. Non-Functional Considerations

### Performance
- Report generation should complete within reasonable time for typical queries (target: <5s for up to 10,000 records)
- Pagination required to prevent memory exhaustion on large datasets
- Consider query optimization if audit log grows large

### Auditability
- All report generation actions must be logged with: user, timestamp, filters applied, record count returned
- Report generation itself becomes part of the audit trail

### Error Tolerance
- Partial failures should be avoided; report generation is atomic
- Clear error messages for invalid parameters

### Security
- Reports contain potentially sensitive detection data
- Role-based access control must be enforced
- Consider rate limiting to prevent abuse

---

## 9. Assumptions & Open Questions

### Assumptions
- The existing AuditLogger provides sufficient data for compliance reporting needs
- Current in-memory audit log storage is acceptable for MVP; persistence enhancement may be needed for production
- JSON and CSV formats meet immediate regulatory requirements

### Open Questions
1. **Retention period:** How long should audit data be retained and queryable? (Impacts storage and query performance)
2. **Report signing:** Should reports include digital signatures or checksums for integrity verification?
3. **Additional formats:** Are PDF or XML exports required for specific regulatory submissions?
4. **Historical data:** If audit log is currently ephemeral, how will historical reports be supported?

---

## 10. Impact on System Specification

This feature **reinforces** existing system assumptions:
- Aligns with lifecycle step "Generate reports"
- Implements key rule "Reports must be exportable in standard formats"
- Extends auditability by logging report generation actions
- Leverages existing role-based access control

### Tension Identified
The current `AuditLogger` implementation uses in-memory storage with JSON file persistence. For robust reporting capabilities, the audit subsystem may need enhancement:
- Queryable persistence (database storage)
- Indexed fields for efficient filtering
- Retention management

**Recommendation:** This feature specification assumes the current audit infrastructure. A separate feature or system spec update may be warranted if audit persistence needs significant enhancement. Flagging this for consideration but not proposing a breaking change at this time.

---

## 11. Handover to BA (Cass)

### Story Themes
1. **Report Request:** User can request a detection report via API endpoint
2. **Filtering:** User can filter reports by date range, user, and score
3. **Export Formats:** User can export reports in JSON or CSV format
4. **Pagination:** User can navigate large result sets via pagination
5. **Authorization:** Only authorized users can generate reports
6. **Audit Trail:** Report generation actions are logged

### Expected Story Boundaries
- Each format (JSON, CSV) may warrant separate implementation stories
- Filtering logic could be one story or split by filter type
- Authorization and audit logging may be cross-cutting acceptance criteria

### Areas Needing Careful Story Framing
- **Empty results:** Ensure stories cover the "no matches" scenario explicitly
- **Error handling:** Stories should specify behavior for invalid inputs
- **Performance:** Consider whether performance criteria belong in stories or as NFRs

---

## 12. Change Log (Feature-Level)
| Date       | Change                              | Reason                          | Raised By |
|------------|-------------------------------------|----------------------------------|-----------|
| 2026-02-24 | Initial feature specification draft | New feature for compliance export | Alex      |
