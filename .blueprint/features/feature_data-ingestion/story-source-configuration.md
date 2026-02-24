# Story: Configure Data Sources

## User story

As a System Administrator, I want to configure which data sources are enabled and specify their file paths so that I can control which protected address datasets are loaded.

---

## Context / scope

- Actor: System Administrator
- Feature: Data Ingestion & IDF Indexing
- Entry condition: System deployment or configuration change
- Exit condition: Data source configuration applied
- This story captures: Source enablement, path configuration, re-ingestion trigger

See: `.blueprint/features/feature_data-ingestion/FEATURE_SPEC.md` for full feature context.

---

## Acceptance criteria

**AC-1 — Configure data source paths via application properties**
- Given the application is being configured,
- When data source paths are specified in application properties (or environment variables),
- Then the system uses those paths to locate source files,
- And supports both classpath and filesystem paths.

**AC-2 — Enable or disable individual sources**
- Given multiple data sources are configured (crown properties, embassies, public properties),
- When a source is marked as disabled in configuration,
- Then the system skips loading that source,
- And logs that the source was skipped due to configuration.

**AC-3 — Add new source without code changes**
- Given a new protected address source file is available,
- When the administrator adds the source path to configuration,
- Then the system loads the new source on next startup,
- And the new source follows the same validation and normalization rules.

**AC-4 — Trigger re-ingestion manually**
- Given the index is in INDEX_READY or INDEX_DEGRADED state,
- When the administrator triggers re-ingestion (via API endpoint or management action),
- Then the system clears the current index,
- And reloads all configured sources,
- And recomputes IDF weights,
- And transitions through INDEX_LOADING to INDEX_COMPUTING to INDEX_READY (or INDEX_DEGRADED).

**AC-5 — Validate source configuration on startup**
- Given the application is starting,
- When the system reads data source configuration,
- Then the system validates all configured paths are syntactically valid,
- And logs any configuration warnings (e.g., duplicate sources, empty source list).

---

## Out of scope

- Hot-reload of configuration without restart (deferred to v2)
- User interface for configuration management
- External API data sources
- Dynamic source discovery
