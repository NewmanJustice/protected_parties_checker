# Implementation Plan: Administration Feature

## Summary

Implement REST endpoints under `/admin/*` for System Administrators to manage data sources, scoring configuration, system status, audit logs, and trigger reloads. This requires extending `AuthenticationFilter` to protect admin routes, making `ScoringEngine` weights mutable, enhancing `AuditLogger` with filtering/pagination, and creating a new `AdminController` as the API entry point.

---

## Files to Create/Modify

| Path | Action | Purpose |
|------|--------|---------|
| `src/main/java/app/api/AdminController.java` | Create | REST controller for all `/admin/*` endpoints |
| `src/main/java/app/service/ScoringEngine.java` | Modify | Add mutable weights/caps with getters/setters |
| `src/main/java/app/security/AuthenticationFilter.java` | Modify | Add `/admin/*` route protection requiring System Administrator role |
| `src/main/java/app/audit/AuditLogger.java` | Modify | Add admin action logging and filtered/paginated query support |
| `src/main/java/app/audit/AuditEntry.java` | Modify | Add `actionType` and `details` fields for admin audit entries |
| `src/main/java/app/model/ScoringConfigDto.java` | Create | Request/response DTO for scoring configuration |
| `src/main/java/app/model/DataSourceDto.java` | Create | Response DTO for data source information |
| `src/main/java/app/model/AuditLogResponse.java` | Create | Paginated response wrapper for audit logs |
| `src/main/java/app/model/SystemStatusDto.java` | Create | Response DTO extending IngestionStatus with ingestionState field |
| `src/main/java/app/config/IngestionConfig.java` | Modify | Add method to find source by name, support enable/disable toggle |

---

## Implementation Steps

1. **Extend AuthenticationFilter** - Add `/admin/*` path matching; require `System Administrator` role; return 403 for non-admin tokens.

2. **Create DTOs** - Create `ScoringConfigDto` (postcodeWeight, numbersWeight, textWeight, postcodeMismatchCap, numberMismatchCap), `DataSourceDto` (name, path, enabled), `SystemStatusDto`, and `AuditLogResponse` (content list, pagination metadata).

3. **Make ScoringEngine mutable** - Convert static weight/cap constants to instance fields with getters/setters; add validation methods for weight sum (must equal 100) and cap range (0-100).

4. **Enhance AuditLogger** - Add `logAdminAction(user, actionType, details)` method; add `getFilteredLogs(startDate, endDate, actionType, user, page, size)` query method returning paginated results sorted descending by timestamp.

5. **Extend AuditEntry** - Add `actionType` (enum: DATA_SOURCE_TOGGLED, SCORING_CONFIG_UPDATED, RELOAD_TRIGGERED, RELOAD_COMPLETED, etc.) and `details` (JSON string for before/after values) fields.

6. **Modify IngestionConfig** - Add `findByName(String name)` method returning Optional<DataSource>; ensure setEnabled() on DataSource works at runtime.

7. **Create AdminController** - Implement endpoints:
   - `GET /admin/data-sources` - Return list of DataSourceDto from IngestionConfig
   - `PATCH /admin/data-sources/{name}` - Toggle enabled flag, validate path if enabling, log action
   - `GET /admin/scoring` - Return current ScoringConfigDto from ScoringEngine
   - `PUT /admin/scoring` - Validate and update weights/caps, log action
   - `GET /admin/status` - Return SystemStatusDto from ProtectedAddressIndex
   - `GET /admin/audit-logs` - Return paginated AuditLogResponse with optional filters
   - `POST /admin/reload` - Check not already LOADING (409), trigger async reload, return 202

8. **Add reload concurrency control** - Use AtomicBoolean or synchronization in ProtectedAddressIndex to prevent concurrent reloads; return current state if already loading.

9. **Wire INFO logging** - Add `@Slf4j` or Logger to AdminController; log view operations at INFO level with user identity.

10. **Run tests** - Execute `AdministrationTest` to verify all endpoints return expected status codes and response shapes.

---

## Risks/Questions

- **Test expects 403 for no-auth (VDS_4_1)**: Spec says 401, test asserts 403 - implementation should match test behavior (403).
- **Reload async pattern**: Test TR_1_1 expects 202; reload should run async and status polled via GET /admin/status.
- **Concurrent modification**: No optimistic locking required per story scope; last-write-wins is acceptable.
- **Persistence**: Configuration changes are runtime-only per current assumption; restart resets to `application.yml` values.
