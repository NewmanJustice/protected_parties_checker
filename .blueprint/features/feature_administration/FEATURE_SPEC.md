# Feature Specification: Administration

_Reference: `.blueprint/system_specification/SYSTEM_SPEC.md`_

---

## 1. Feature Intent

**Why this feature exists.**

The Administration feature enables System Administrators to manage and configure the Protected Parties Checker system without requiring code changes or redeployment. It addresses the operational need to:

- Adapt to evolving data sources (e.g., new property lists, updated embassy data)
- Tune detection accuracy through scoring weight adjustments
- Monitor system health and diagnose issues in production
- Review operational history via audit logs

This feature supports the system purpose by ensuring the detection engine remains accurate, maintainable, and observable as data and requirements evolve.

---

## 2. Scope

### In Scope

- **Data Source Management**: View, enable/disable, and modify data source configurations (path, enabled state)
- **Scoring Configuration**: View and modify scoring weights (postcode, numbers, text) and capping thresholds
- **System Monitoring**: View system health status, ingestion status, and indexed data statistics
- **Audit Log Access**: View immutable audit logs with filtering and pagination
- **Configuration Reload**: Trigger re-ingestion of data sources without restart

### Out of Scope

- **User Management**: Creating, modifying, or deleting user accounts or tokens (external identity provider)
- **Data Source Content Editing**: Modifying the actual address data within source files
- **Audit Log Modification**: Audit logs remain immutable; no edit or delete capability
- **Rule Engine Customisation**: Adding new types of detection rules (e.g., custom gating logic) beyond weight adjustment
- **Real-time Alerting**: Push notifications or alerting on system events (deferred)

---

## 3. Actors Involved

### System Administrator

**What they can do:**
- View all data source configurations and their current state
- Enable or disable individual data sources
- Modify scoring weights (postcode, numbers, text component weights)
- Modify capping thresholds (postcode mismatch cap, number mismatch cap)
- View system health and ingestion status
- Trigger data reload/re-ingestion
- View audit logs with filtering by date range, action type, and user

**What they cannot do:**
- Access protected party detection endpoints directly (not their operational role)
- Modify audit logs
- Create or delete data source files
- Bypass the authentication mechanism

### Compliance Officer / Data Analyst

**What they can do:**
- Continue using detection and reporting features as normal

**What they cannot do:**
- Access administration endpoints (restricted to System Administrator role)

---

## 4. Behaviour Overview

### Data Source Configuration Management

**Happy path:**
1. Administrator requests list of configured data sources
2. System returns list with name, path, enabled status for each source
3. Administrator modifies a source's enabled flag
4. System updates configuration and confirms change
5. Change is logged to audit trail

**Alternatives:**
- If source path is invalid on enable, system returns validation error
- If configuration update fails, system rolls back and returns error

### Scoring Weight Configuration

**Happy path:**
1. Administrator requests current scoring configuration
2. System returns weights (postcode, numbers, text) and caps (postcode mismatch, number mismatch)
3. Administrator submits modified weights
4. System validates weights sum to 100 and caps are within valid range (0-100)
5. System applies new configuration to scoring engine
6. Change is logged to audit trail

**Alternatives:**
- Invalid weight sum (not 100): rejected with validation error
- Cap value out of range: rejected with validation error

### System Monitoring

**Happy path:**
1. Administrator requests system status
2. System returns aggregated health information:
   - Ingestion state (PENDING, LOADING, READY, ERROR)
   - Sources configured vs. sources loaded
   - Total addresses indexed
   - Total unique tokens
   - Error count
   - Last ingestion duration

### Audit Log Access

**Happy path:**
1. Administrator requests audit logs with optional filters
2. System returns paginated list of audit entries (timestamp, user, action, details)
3. Administrator can page through results or apply filters

**Alternatives:**
- No logs matching filter: empty result set returned

### Configuration Reload

**Happy path:**
1. Administrator triggers reload
2. System re-reads data source configurations
3. System re-ingests all enabled data sources
4. System rebuilds IDF index
5. System returns new ingestion status
6. Action is logged to audit trail

---

## 5. State & Lifecycle Interactions

### States Affected

- **Ingestion State**: Administration can trigger transitions from READY to LOADING back to READY (or ERROR)
- **Configuration State**: Data source enabled flags and scoring weights represent mutable system state

### Feature Classification

- **State-transitioning**: Reload operation transitions ingestion state
- **State-modifying**: Configuration changes modify scoring engine behaviour

### Lifecycle Position

Administration operates across the system lifecycle, primarily affecting:
- Step 1 (Ingest data sources): Can reconfigure which sources are ingested
- Step 2 (Apply detection rules): Can modify scoring weights that affect detection

---

## 6. Rules & Decision Logic

### R1: Scoring Weight Validation

| Attribute | Value |
|-----------|-------|
| Description | Component weights must sum to 100 |
| Inputs | postcode_weight, numbers_weight, text_weight |
| Output | Valid (accept) or Invalid (reject with reason) |
| Type | Deterministic |

### R2: Cap Value Validation

| Attribute | Value |
|-----------|-------|
| Description | Cap values must be between 0 and 100 inclusive |
| Inputs | postcode_mismatch_cap, number_mismatch_cap |
| Output | Valid (accept) or Invalid (reject with reason) |
| Type | Deterministic |

### R3: Data Source Path Validation

| Attribute | Value |
|-----------|-------|
| Description | Enabled data sources must have valid, accessible file paths |
| Inputs | source_path, enabled_flag |
| Output | Valid (accept) or Invalid (reject with reason) |
| Type | Deterministic |

### R4: Role-Based Access

| Attribute | Value |
|-----------|-------|
| Description | Only System Administrator role can access administration endpoints |
| Inputs | Bearer token, requested endpoint |
| Output | Allow or Deny (403 Forbidden) |
| Type | Deterministic |

---

## 7. Dependencies

### System Components

- **IngestionConfig**: Existing configuration class holding data source definitions
- **ScoringEngine**: Existing service holding scoring weights and caps
- **ProtectedAddressIndex**: Existing service providing ingestion status and reload capability
- **AuditLogger**: Existing service providing audit log storage and retrieval
- **AuthenticationFilter**: Existing filter enforcing role-based access

### External Systems

- None (file-based data sources are local)

### Policy Dependencies

- Audit logs must remain immutable per system specification
- All administrative actions must be logged per cross-cutting concerns

---

## 8. Non-Functional Considerations

### Security

- All administration endpoints must require System Administrator role
- Configuration changes must be audit-logged with the acting user
- Audit log viewing must not allow modification or deletion

### Auditability

- Log all configuration reads (view operations) at INFO level
- Log all configuration changes (mutations) as audit entries
- Include before/after values for configuration changes where practical

### Performance

- Audit log queries should support pagination to handle large log volumes
- Reload operation may cause brief service degradation; consider returning immediately with async status

### Resilience

- Configuration changes should be validated before application
- Failed reloads should not corrupt existing working configuration
- System should remain functional if audit log persistence fails (in-memory backup)

---

## 9. Assumptions & Open Questions

### Assumptions

- Scoring weights are hot-reloadable without application restart
- System Administrator tokens follow the existing `valid-system-admin` pattern
- Audit log filtering requirements are date range, action type, and user (to be confirmed)

### Open Questions

1. **Persistence**: Should configuration changes be persisted to file, or are they runtime-only? Current IngestionConfig is Spring-managed from `application.yml`.
2. **Concurrent Modification**: How should concurrent admin modifications be handled? Last-write-wins, or optimistic locking?
3. **Audit Log Retention**: Should there be a maximum retention period or log rotation policy?
4. **Weight Constraints**: Should there be minimum/maximum bounds on individual weights (e.g., postcode weight cannot be less than 10)?

---

## 10. Impact on System Specification

### Alignment Assessment

This feature **reinforces** existing system assumptions:
- Supports the System Administrator actor defined in SYSTEM_SPEC
- Extends the existing audit logging cross-cutting concern
- Aligns with the modular rule engine mitigation strategy

### Minor Tensions

The System Spec lists scoring weights as fixed (40/20/40 in Step 5). This feature proposes making them configurable. This is a **stretch** rather than contradiction - configurability supports the "modular rule engine" risk mitigation.

**Recommendation**: No system spec change required. The fixed values become defaults; configurability is an operational enhancement.

---

## 11. Handover to BA (Cass)

### Story Themes

1. **Data Source Management**: Stories covering viewing, enabling/disabling data sources
2. **Scoring Configuration**: Stories covering viewing and modifying scoring weights and caps
3. **System Monitoring**: Stories covering health status and ingestion status viewing
4. **Audit Log Viewing**: Stories covering viewing, filtering, and paginating audit logs
5. **Configuration Reload**: Stories covering triggering and monitoring re-ingestion

### Expected Story Boundaries

- Each CRUD operation (Create/Read/Update/Delete where applicable) typically maps to one story
- View operations may be combined (e.g., "View system status" as single story)
- Validation and error handling should be covered within the relevant mutation stories

### Areas Needing Careful Framing

- **Reload behaviour**: Define expected behaviour during reload (service availability, error handling)
- **Audit log filtering**: Confirm filter requirements before elaborating stories
- **Configuration persistence**: Clarify whether changes survive restart before writing update stories

---

## 12. Change Log (Feature-Level)

| Date | Change | Reason | Raised By |
|------|--------|--------|-----------|
| 2026-02-24 | Initial feature specification | New feature elaboration from FEATURES.md | Alex |
