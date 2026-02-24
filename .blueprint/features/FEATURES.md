# Protected Parties Checker: Feature List

_Reference: .blueprint/system_specification/SYSTEM_SPEC.md_

## API
- Provide a RESTful API endpoint that accepts an address and returns a deterministic, weighted match score against protected party data sources.
- Support both API deployment and library usage for integration flexibility.

## Data Ingestion & Indexing
- Ingest and normalize protected party address data from multiple sources (e.g., crown properties, embassies, public properties).
- Build and maintain an IDF-weighted token index for efficient and accurate matching.
- Validate data quality during ingestion and log any issues.

## Scoring & Detection
- Parse and normalize input addresses, extracting postcode, numbers, and street/building tokens.
- Apply rule-based and weighted similarity algorithms (postcode, numbers, weighted Jaccard for text) to compute a final match score (0-100).
- Implement deterministic gating and capping rules to reduce false positives.

## Explainability & Reporting
- Return detailed explainability output with each match, including component scores, matched tokens, and applied thresholds.
- Generate exportable reports of detection results in standard formats.

## Security & Access Control
- Enforce role-based access control for all API and data access.
- Restrict protected party data and detection results to authorized users only.

## Audit Logging
- Log all detection actions and data access events in immutable audit logs.
- Provide audit trails for compliance and review.

## Administration
- Allow system administrators to manage data sources and configure detection rules.
- Support monitoring of system health, data ingestion status, and audit logs.

## Non-Functional Features
- Ensure high availability (99.9% uptime) and scalable performance for large data volumes.
- Provide an intuitive UI for non-technical users (if applicable).

---

## Change Log
- v0.1 Initial feature list based on SYSTEM_SPEC.md
