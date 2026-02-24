# Implementation Plan: Data Ingestion & IDF Indexing

## Summary

This feature enhances the existing `ProtectedAddressIndex` service to support configurable multi-source data ingestion with robust validation, index lifecycle state management, weight clamping, and status reporting via new REST endpoints. The implementation adds configuration-driven source management, a new controller for ingestion status/reload operations, and refactors the index to track state transitions (INDEX_LOADING -> INDEX_COMPUTING -> INDEX_READY/INDEX_DEGRADED).

---

## Files to Create/Modify

| Path | Action | Purpose |
|------|--------|---------|
| `src/main/resources/application.properties` | Modify | Add data source paths, enabled flags, and weight clamping config |
| `src/main/java/app/config/IngestionConfig.java` | Create | Configuration properties class for data sources |
| `src/main/java/app/model/IndexState.java` | Create | Enum for index lifecycle states |
| `src/main/java/app/model/IngestionStatus.java` | Create | DTO for status endpoint response |
| `src/main/java/app/service/ProtectedAddressIndex.java` | Modify | Add state tracking, configurable sources, weight clamping, metrics |
| `src/main/java/app/api/IngestionController.java` | Create | REST endpoints: GET /status, GET /idf-weights, POST /reload |
| `src/main/java/app/service/AddressNormalizer.java` | Modify | Add support for using pre-computed canonical data |

---

## Implementation Steps

1. **Add configuration properties** - Create `IngestionConfig` with `@ConfigurationProperties` to hold source paths, enabled flags, min/max weight bounds. Update `application.properties` with default values.

2. **Create IndexState enum** - Define states: `INDEX_UNINITIALIZED`, `INDEX_LOADING`, `INDEX_COMPUTING`, `INDEX_READY`, `INDEX_DEGRADED`.

3. **Create IngestionStatus DTO** - Model for status response: state, sourcesConfigured, sourcesLoaded, totalAddressesIndexed, totalUniqueTokens, errorCount, ingestionDurationMs.

4. **Refactor ProtectedAddressIndex** - Inject `IngestionConfig`; track state transitions; iterate configured sources with enabled check; add per-entry validation (log malformed, skip, continue); track metrics (counts, errors, duration); implement weight clamping after domain multiplier.

5. **Add canonical data support** - When source entry contains pre-computed `tokens` field, use directly instead of re-computing; log when canonical data is used.

6. **Add reload capability** - Implement `reload()` method that clears index, resets state, reloads all sources, recomputes IDF. Thread-safe state updates.

7. **Create IngestionController** - Implement `GET /api/ingestion/status` returning `IngestionStatus`; `GET /api/ingestion/idf-weights` returning weights map with min/max bounds; `POST /api/ingestion/reload` triggering re-ingestion.

8. **Add index-not-ready guard** - In `ProtectedPartiesController.match()`, check index state; return 503 if LOADING/COMPUTING; add warning header if DEGRADED.

9. **Add logging** - Log ingestion start/complete with timestamps; per-source stats; validation errors with entry ID; IDF summary (token count, weight range, top/bottom 5 tokens).

10. **Verify tests pass** - Run `DataIngestionTest` suite; ensure all 25 test cases pass.

---

## Risks/Questions

- **Thread safety on reload**: If reload is called during a match request, need synchronization. Propose: use `ReentrantReadWriteLock` or AtomicReference for index swap.
- **Test data files**: Tests expect sources loaded; ensure test resources include sample JSON files or fallback data is used.
- **503 test (IS-4.1)**: Test currently expects 200 when ready; a dedicated test with index-not-ready state may require test profile or mock setup.
