# Architecture Specification — Protected Parties Checker

## 1. Architecture Intent
This document defines the high-level architecture for the Protected Parties Checker system, as specified in `.blueprint/system_specification/SYSTEM_SPEC.md`. The intent is to provide a robust, explainable, and performant solution for automated protected party detection and scoring, supporting compliance and auditability.

---

## 2. System Context & Integration
- **Primary interface:** RESTful API endpoint (Java-based), deployable as a service or embeddable as a library.
- **Consumers:** Internal business services requiring protected party checks.
- **Data sources:** JSON files containing protected addresses (e.g., `uk_crown_properties.json`, `uk_embassies.json`, `uk_public_properties.json`).
- **Out of scope:** Downstream enforcement, unspecified external integrations.

---

## 3. Key Components & Responsibilities
- **API Layer:** Exposes address-check endpoint, handles authentication/authorization.
- **Address Normalization & Parsing Module:** Standardizes and tokenizes input and data source addresses.
- **Protected Address Index:** Prepares and stores token/IDF weights and domain-specific rules at startup.
- **Candidate Selector:** Efficiently narrows comparison set using deterministic filters (e.g., postcode, high-signal tokens).
- **Scoring Engine:** Computes weighted similarity scores (postcode, number, text) and applies gating/caps.
- **Explainability & Logging:** Generates explainable outputs and immutable audit logs for each check.
- **Admin/Data Ingestion Tools:** For loading and validating protected address data.

---

## 4. Data Flow Overview
1. **Startup:**
   - Ingest and normalize protected address data.
   - Build IDF dictionary and apply domain rules.
2. **Runtime (API call):**
   - Normalize and parse input address.
   - Select candidate protected addresses.
   - Score components and combine for final result.
   - Log action and return explainable result.

---

## 5. Key Design Patterns & Principles
- **Deterministic, explainable algorithms** for compliance and audit.
- **Separation of concerns** (API, normalization, scoring, logging).
- **Immutable audit logging** for traceability.
- **Configurable weighting and rules** for adaptability.
- **Modular, testable components** (supporting both API and library use).

---

## 6. Security & Auditability
- **Role-based access control** for API endpoints.
- **Immutable, timestamped audit logs** for all detection actions.
- **Input validation** on all data ingestion and API calls.

---

## 7. Non-Functional Considerations
- **Performance:** Efficient candidate selection and scoring for large datasets.
- **Availability:** Target 99.9% uptime.
- **Scalability:** Modular ingestion and scoring to support growing data sources.
- **Usability:** Clear, explainable outputs for non-technical users.

---

## 8. Assumptions & Open Questions
- All protected address data is available in JSON and can be normalized as described.
- Consumers will integrate via REST API or Java library.
- Open: Details of user authentication/authorization and audit log storage format.

---

## 9. Change Log
| Date       | Change                | Reason         |
|------------|-----------------------|----------------|
| 2024-06-07 | Initial architecture  | System design  |
