# Story: Load Protected Address Sources

## User story

As a System Administrator, I want the system to load protected address data from configured JSON files on startup so that all protected parties are available for address matching.

---

## Context / scope

- Actor: System (Automated), System Administrator
- Feature: Data Ingestion & IDF Indexing
- Entry condition: Application startup or manual re-ingestion trigger
- Exit condition: All configured sources loaded (or failed with logged errors)
- This story captures: Loading raw JSON data from multiple source files

See: `.blueprint/features/feature_data-ingestion/FEATURE_SPEC.md` for full feature context.

---

## Acceptance criteria

**AC-1 — Load enabled data sources on startup**
- Given the application is starting,
- When data source configuration specifies enabled JSON files (crown properties, embassies, public properties),
- Then the system loads each enabled file from the configured path.

**AC-2 — Validate required fields per entry**
- Given a JSON source file is being loaded,
- When an entry is read,
- Then the system validates the entry has required fields (id or auto-generates one, type, rawText or addressLines),
- And valid entries are accepted for indexing.

**AC-3 — Handle missing source file gracefully**
- Given a configured source file path does not exist,
- When the system attempts to load that source,
- Then the system logs a warning with the file path,
- And the system continues loading other configured sources,
- And the missing source is reported in ingestion status.

**AC-4 — Handle malformed entry gracefully**
- Given a source file contains a malformed entry (missing required fields, invalid JSON structure),
- When the system processes that entry,
- Then the system logs the entry ID (or index) and error reason,
- And the system skips that entry,
- And the system continues processing remaining entries.

**AC-5 — Log ingestion metrics per source**
- Given a source file has been fully processed,
- When loading completes for that source,
- Then the system logs: source name, entries loaded count, entries skipped count.

---

## Out of scope

- Address normalization and tokenization (see story-normalize-tokenize.md)
- IDF weight computation (see story-idf-computation.md)
- Real-time data source updates / hot-reload
- External API data source integration
- User interface for data source management
