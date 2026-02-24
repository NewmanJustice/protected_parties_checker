# Story: Report Ingestion Status and Index Readiness

## User story

As a System Administrator, I want to view the ingestion status and index readiness so that I can verify data was loaded correctly and troubleshoot any issues.

---

## Context / scope

- Actor: System Administrator, Data Analyst
- Feature: Data Ingestion & IDF Indexing
- Entry condition: Ingestion process has started or completed
- Exit condition: Status information available via API endpoint
- This story captures: Index state transitions, status reporting, degraded mode handling

See: `.blueprint/features/feature_data-ingestion/FEATURE_SPEC.md` for full feature context.

---

## Acceptance criteria

**AC-1 — Track index lifecycle states**
- Given the ingestion process is running,
- When state transitions occur,
- Then the system tracks and reports current state: INDEX_LOADING (sources being read), INDEX_COMPUTING (IDF weights being calculated), INDEX_READY (fully populated), or INDEX_DEGRADED (partial load with errors).

**AC-2 — Report ingestion statistics via status endpoint**
- Given ingestion has completed (INDEX_READY or INDEX_DEGRADED),
- When the status endpoint is queried,
- Then the response includes: current state, total sources configured, sources successfully loaded, total addresses indexed, total unique tokens, error count, ingestion duration.

**AC-3 — Handle empty corpus with degraded state**
- Given no valid addresses were loaded from any source,
- When ingestion completes,
- Then the system logs an error,
- And if fallback test data is configured, the system loads fallback data,
- And the index state is set to INDEX_DEGRADED,
- And the status endpoint reports the degraded reason.

**AC-4 — Prevent matching until index is ready**
- Given the index state is INDEX_LOADING or INDEX_COMPUTING,
- When a matching request is received,
- Then the system returns an appropriate error (503 Service Unavailable or equivalent),
- And the response indicates the index is not yet ready.

**AC-5 — Allow matching in degraded mode with warning**
- Given the index state is INDEX_DEGRADED,
- When a matching request is received,
- Then the system processes the request,
- And includes a warning in the response that results may be incomplete due to degraded index.

---

## Out of scope

- Exposing individual address data through status endpoint (counts only for security)
- Detailed error logs via API (available in server logs only)
- User interface for status viewing
- Push notifications for state changes
