# Feature Specification - Data Ingestion & IDF Indexing

## 1. Feature Intent

**Why this feature exists.**

The Protected Parties Checker requires accurate, deterministic address matching against protected party data sources. This feature establishes the foundational data ingestion pipeline that:

- **Problem being addressed:** The current implementation has basic data loading (see `ProtectedAddressIndex.java`) but lacks robust multi-source ingestion, proper IDF computation across the full corpus, data quality validation, and configurable source management.
- **User or system need:** Compliance Officers and consuming systems need confidence that all protected addresses are correctly loaded, normalized, indexed, and weighted to enable accurate matching scores.
- **How this supports system purpose:** Per the System Spec (`.blueprint/system_specification/SYSTEM_SPEC.md`), Step 0 requires building an IDF dictionary from all protected addresses before runtime matching can occur. This feature fulfills that foundational requirement.

---

## 2. Scope

### In Scope

- Multi-source data ingestion from configured JSON files (crown properties, embassies, public properties)
- Unified normalization of all ingested addresses (uppercase, punctuation removal, abbreviation standardization)
- Tokenization of protected addresses into postcode, numbers, and text tokens
- Document frequency (DF) computation across the entire protected address corpus
- IDF weight calculation using the formula: `idf[t] = ln((N + 1) / (df[t] + 1)) + 1`
- Domain-specific weight adjustments (downweighting generic terms, upweighting high-signal terms)
- Data quality validation during ingestion (malformed entries, missing required fields)
- Ingestion status reporting and error logging
- Configurable data source management (enable/disable sources, add new sources)
- Leveraging pre-computed canonical data from source files (tokens, bigrams, numbers)

### Out of Scope

- Real-time data source updates (batch ingestion only for v1)
- External API data source integration (files only for v1)
- User interface for data source management (API/config only)
- Address matching and scoring logic (covered by Scoring & Detection feature)
- Audit logging of ingestion events (covered by Audit Logging feature)

---

## 3. Actors Involved

### System Administrator
- **Can do:** Configure data sources, trigger re-ingestion, view ingestion status and errors
- **Cannot do:** Modify protected address data directly through the system

### System (Automated)
- **Can do:** Load data sources on startup, compute IDF weights, validate data quality, report errors
- **Cannot do:** Make decisions about whether to include/exclude malformed data (fails or logs per configuration)

### Data Analyst
- **Can do:** Review ingestion reports, understand data quality issues
- **Cannot do:** Modify source data through this feature

---

## 4. Behaviour Overview

### Happy-Path Behaviour
1. On application startup (or manual trigger), the system reads the configured data sources
2. For each enabled source file, the system:
   - Loads raw JSON entries
   - Validates required fields (id, type, rawText or addressLines)
   - Normalizes address text (uppercase, remove punctuation, expand abbreviations)
   - Tokenizes into structured components (postcode, numbers, text tokens)
   - Optionally uses pre-computed canonical data if present in source
3. After all sources are loaded, the system computes corpus-wide document frequency for each token
4. IDF weights are calculated and domain multipliers applied
5. The index is marked ready for matching operations
6. Ingestion metrics are logged (sources loaded, addresses indexed, tokens weighted, errors encountered)

### Key Alternatives
- **Source file not found:** Log warning, continue with other sources, report in status
- **Malformed entry:** Log entry ID and error, skip entry, continue ingestion
- **Empty corpus:** Log error, apply fallback test data (configurable), mark index as degraded
- **Pre-computed canonical data present:** Use canonical tokens/bigrams directly instead of re-computing

### User-Visible Outcomes
- IDF weights populated and available for scoring engine
- Protected addresses indexed and searchable
- Ingestion status endpoint returns source counts, error counts, index readiness

---

## 5. State & Lifecycle Interactions

### States Entered
- **INDEX_LOADING:** Data sources being read and validated
- **INDEX_COMPUTING:** IDF weights being calculated
- **INDEX_READY:** Index fully populated and available for matching
- **INDEX_DEGRADED:** Index partially loaded with errors or fallback data

### States Exited
- **INDEX_UNINITIALIZED:** Initial state before ingestion begins

### State Characteristics
- This feature is **state-creating** (creates the protected address index)
- This feature is **state-constraining** (matching cannot proceed until INDEX_READY or INDEX_DEGRADED)

---

## 6. Rules & Decision Logic

### R1: IDF Computation Rule
- **Description:** Calculate Inverse Document Frequency for each unique token across all protected addresses
- **Inputs:** Token, total document count (N), document frequency for token (df)
- **Outputs:** IDF weight value
- **Formula:** `idf[t] = ln((N + 1) / (df[t] + 1)) + 1`
- **Deterministic:** Yes

### R2: Domain Weight Multiplier Rule
- **Description:** Adjust IDF weights based on domain knowledge of address tokens
- **Inputs:** Token, base IDF weight
- **Outputs:** Adjusted weight
- **Logic:**
  - Generic terms (STREET, ROAD, AVENUE, DRIVE, LANE, COURT, PLACE, HOUSE, BUILDING, FLAT, UNIT, THE): multiply by 0.5
  - High-signal terms (EMBASSY, PALACE, CASTLE, PARLIAMENT, CROWN, COMMISSION, HIGH, ROYAL, DOWNING, BUCKINGHAM): multiply by 2.0
  - Other terms: multiply by 1.0
- **Deterministic:** Yes

### R3: Weight Clamping Rule
- **Description:** Ensure weights stay within reasonable bounds
- **Inputs:** Adjusted weight, min_weight, max_weight (configurable)
- **Outputs:** Clamped weight
- **Formula:** `w(t) = clamp(adjusted_idf, min_w, max_w)`
- **Deterministic:** Yes

### R4: Data Validation Rule
- **Description:** Validate each source entry has required fields
- **Inputs:** JSON entry
- **Outputs:** Valid entry or validation error
- **Required fields:** id (or auto-generate), type, rawText (or addressLines to construct)
- **Deterministic:** Yes

---

## 7. Dependencies

### System Components
- **AddressNormalizer:** For text normalization and tokenization
- **ScoringEngine:** Consumer of IDF weights (must be notified when index is ready)
- **Configuration Service:** For data source paths and ingestion settings

### External Systems
- None (file-based ingestion only)

### Policy Dependencies
- Protected party data sources must be provided in expected JSON format
- Data source updates require application restart or manual re-ingestion trigger

### Operational Dependencies
- Data files must be accessible at configured paths (classpath or filesystem)
- Sufficient memory to hold full index in memory

---

## 8. Non-Functional Considerations

### Performance Sensitivity
- Ingestion is startup-time operation; should complete within reasonable bounds (target: <10s for 10,000 addresses)
- IDF computation is O(N*T) where N=addresses, T=average tokens per address
- Index must be held in memory for fast runtime matching

### Error Tolerance
- Partial ingestion acceptable (skip malformed entries)
- System should remain functional with degraded index (logged and reported)
- Fallback data optional for development/testing scenarios

### Audit/Logging Needs
- Log ingestion start/complete with timestamps
- Log per-source statistics (loaded count, error count)
- Log validation errors with entry ID and reason
- Log final index statistics (total addresses, unique tokens, weight range)

### Security Implications
- Data files contain protected party information; file access should be restricted at OS level
- No sensitive data exposed through status endpoints (counts only, not addresses)

---

## 9. Assumptions & Open Questions

### Assumptions
- Data files are in JSON array format with consistent schema
- All data sources use the same address schema (id, type, rawText, optional canonical)
- Pre-computed canonical data (when present) is trustworthy and correctly normalized
- Memory is sufficient to hold the full index (~1MB per 10,000 addresses estimated)
- Single-threaded ingestion is acceptable for v1

### Open Questions
1. **Q:** Should we support hot-reload of data sources without restart?
   - **Proposed answer:** Defer to v2; v1 requires restart or explicit re-ingestion trigger
2. **Q:** What is the expected maximum corpus size?
   - **Assumption:** Up to 100,000 protected addresses for v1
3. **Q:** Should failed validation stop ingestion or continue?
   - **Proposed answer:** Continue with logging; configurable fail-fast mode for strict environments
4. **Q:** Should IDF weights be persisted or always recomputed?
   - **Proposed answer:** Recompute on startup for v1; consider caching for large corpora in v2

---

## 10. Impact on System Specification

### Alignment Assessment

This feature **reinforces** existing system assumptions:
- System Spec Step 0 explicitly requires building an IDF dictionary from protected addresses
- The three-component approach (postcode, numbers, text tokens) aligns with Spec Step 2
- Domain multiplier concept directly implements Spec section 0.4

### Potential Tensions

**Tension 1: Canonical Data Usage**
- The data files contain pre-computed canonical data (tokens, bigrams, synonyms)
- Current implementation re-computes normalization/tokenization
- **Proposed resolution:** Feature should leverage canonical data when present, falling back to re-computation when absent

**Tension 2: Bigram Handling**
- Data files include bigrams; System Spec does not explicitly address bigram weighting
- **Proposed resolution:** For v1, index unigrams only; flag bigram support as future enhancement

No system spec changes proposed at this time.

---

## 11. Handover to BA (Cass)

### Story Themes

1. **Core Ingestion Pipeline**
   - Load addresses from configured JSON files
   - Normalize and tokenize each address
   - Handle missing files and malformed entries gracefully

2. **IDF Computation**
   - Compute document frequency across corpus
   - Calculate IDF weights with domain adjustments
   - Clamp weights to configured bounds

3. **Data Source Configuration**
   - Configure which sources are enabled
   - Add new source file paths
   - View ingestion status and statistics

4. **Error Handling & Reporting**
   - Validate entries during ingestion
   - Log and report validation errors
   - Support degraded-mode operation

### Expected Story Boundaries
- Each story should be independently testable
- Configuration stories may be thin vertical slices
- Core pipeline stories should include validation behaviour

### Areas Needing Careful Story Framing
- The relationship between startup ingestion and on-demand re-ingestion
- How to test IDF computation accuracy (golden-file approach recommended)
- What constitutes "index ready" vs "index degraded"

---

## 12. Change Log (Feature-Level)

| Date       | Change                          | Reason                                       | Raised By |
|------------|---------------------------------|----------------------------------------------|-----------|
| 2026-02-24 | Initial feature specification   | Define data ingestion feature scope and rules | Alex      |
