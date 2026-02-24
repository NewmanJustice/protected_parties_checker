# Test Specification: Data Ingestion & IDF Indexing

## Understanding

The Data Ingestion feature establishes the foundational pipeline for loading, normalizing, tokenizing, and weighting protected address data. It consists of 5 user stories covering:
1. Loading protected address sources from JSON files (story-load-sources.md)
2. Normalizing and tokenizing addresses (story-normalize-tokenize.md)
3. Computing IDF weights with domain adjustments (story-idf-computation.md)
4. Reporting ingestion status and index readiness (story-ingestion-status.md)
5. Configuring data sources (story-source-configuration.md)

The system transitions through states: INDEX_LOADING -> INDEX_COMPUTING -> INDEX_READY (or INDEX_DEGRADED).

---

## AC to Test ID Mapping

### Story: Load Sources (LS)

| AC | Test ID | Scenario |
|----|---------|----------|
| AC-1 | LS-1.1 | Loads enabled sources on startup |
| AC-2 | LS-2.1 | Validates required fields (valid entry) |
| AC-2 | LS-2.2 | Auto-generates ID when missing |
| AC-3 | LS-3.1 | Logs warning for missing file, continues with others |
| AC-4 | LS-4.1 | Skips malformed entry, logs error, continues |
| AC-5 | LS-5.1 | Logs metrics per source after loading |

### Story: Normalize & Tokenize (NT)

| AC | Test ID | Scenario |
|----|---------|----------|
| AC-1 | NT-1.1 | Normalizes text (uppercase, punctuation, abbreviations) |
| AC-2 | NT-2.1 | Extracts UK postcode |
| AC-3 | NT-3.1 | Extracts house numbers |
| AC-3 | NT-3.2 | Extracts flat/unit numbers |
| AC-4 | NT-4.1 | Extracts text tokens, excludes pure numerics |
| AC-5 | NT-5.1 | Uses pre-computed canonical data when available |

### Story: IDF Computation (IDF)

| AC | Test ID | Scenario |
|----|---------|----------|
| AC-1 | IDF-1.1 | Computes document frequency per token |
| AC-2 | IDF-2.1 | Calculates IDF using smoothed formula |
| AC-3 | IDF-3.1 | Applies 0.5x multiplier to generic terms |
| AC-3 | IDF-3.2 | Applies 2.0x multiplier to high-signal terms |
| AC-4 | IDF-4.1 | Clamps weights to configured bounds |
| AC-5 | IDF-5.1 | Logs IDF computation summary |

### Story: Ingestion Status (IS)

| AC | Test ID | Scenario |
|----|---------|----------|
| AC-1 | IS-1.1 | Tracks index lifecycle states |
| AC-2 | IS-2.1 | Reports statistics via status endpoint |
| AC-3 | IS-3.1 | Handles empty corpus with degraded state |
| AC-4 | IS-4.1 | Returns 503 when index not ready |
| AC-5 | IS-5.1 | Allows matching in degraded mode with warning |

### Story: Source Configuration (SC)

| AC | Test ID | Scenario |
|----|---------|----------|
| AC-1 | SC-1.1 | Uses paths from application properties |
| AC-2 | SC-2.1 | Skips disabled sources |
| AC-3 | SC-3.1 | Loads new source added to config |
| AC-4 | SC-4.1 | Re-ingestion clears and reloads index |
| AC-5 | SC-5.1 | Validates source configuration on startup |

---

## Key Assumptions

- JSON source files follow the schema: `{id, type, rawText/addressLines, canonical?}`
- UK postcode regex: `[A-Z]{1,2}[0-9][A-Z0-9]?\s?[0-9][A-Z]{2}`
- Status endpoint path: `/api/ingestion/status`
- Re-ingestion endpoint: `/api/ingestion/reload` (POST)
- Default min_weight=0.1, max_weight=10.0 for clamping
- INDEX_DEGRADED allows matching with warning header
- Fallback test data is configurable via properties
