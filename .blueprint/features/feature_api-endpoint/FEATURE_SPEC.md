# Feature Specification — API Endpoint

## 1. Feature Intent
**Why this feature exists.**

- Problem: Manual identification of protected parties is error-prone and inefficient, risking compliance failures.
- Need: Provide a deterministic, explainable API endpoint for address matching against protected parties lists.
- Supports system purpose: Automates protected party detection, reduces manual effort, and ensures compliance (see .blueprint/system_specification/SYSTEM_SPEC.md).

---

## 2. Scope
### In Scope
- Expose an API endpoint that accepts an address and returns a weighted match score against protected parties data sources.
- Deterministic, explainable scoring using postcode, numeric, and token similarity (Weighted Jaccard with IDF weights).
- Input normalization, tokenization, and component extraction as per system spec.
- Explainability output: show which tokens matched, their weights, and scoring breakdown.

### Out of Scope
- Downstream enforcement actions.
- UI or presentation layer.
- Integrations not specified in business context.

---

## 3. Actors Involved
- **Compliance Officer**: Queries the API to check addresses for protected party status; cannot modify detection logic.
- **Data Analyst**: Consumes API results for reporting; cannot alter scoring rules.
- **System Administrator**: Manages API deployment and access; cannot access protected party data directly.

---

## 4. Behaviour Overview
- Accepts address input via API call.
- Normalizes and parses input.
- Selects candidate protected addresses using deterministic filters (postcode, high-signal tokens).
- Computes component scores (postcode, numbers, text similarity).
- Applies weighted formula and caps for final score.
- Returns score and explainability breakdown.
- Logs detection action for audit.

---

## 5. State & Lifecycle Interactions
- Reads protected party data sources (pre-indexed/normalized at startup or offline).
- Logs each detection action (audit log).
- Does not create or modify protected party records.
- State-constraining: enforces access and audit rules.

---

## 6. Rules & Decision Logic
- Deterministic rules for normalization, tokenization, and scoring (see .blueprint/system_specification/SYSTEM_SPEC.md).
- Inputs: address string, protected party data sources.
- Outputs: match score (0-100), explainability details.
- All rules are deterministic and explainable.

---

## 7. Dependencies
- Protected party data sources (JSON files).
- System audit logging.
- Role-based access control.

---

## 8. Non-Functional Considerations
- Performance: Must handle high query volume with low latency.
- Audit/logging: All queries must be logged immutably.
- Security: Only authorized users can access the API.

---

## 9. Assumptions & Open Questions
- Assumes protected party data is pre-normalized and indexed at startup.
- Assumes address input is UK-format.
- Open: Are there additional data sources or formats to support?
- Open: What are the thresholds for flagging a match?

---

## 10. Impact on System Specification
- Reinforces system intent for deterministic, explainable detection.
- No contradiction with current system boundaries or rules.

---

## 11. Handover to BA (Cass)
- Story themes: API endpoint, address normalization, scoring logic, explainability output, audit logging, access control.
- Expected boundaries: No UI, no enforcement actions, no data source modification.
- Areas needing careful framing: Explainability requirements, performance under load, extensibility for new data sources.

---

## 12. Change Log (Feature-Level)
| Date       | Change                | Reason                        | Raised By |
|------------|-----------------------|-------------------------------|-----------|
| 2024-06-10 | Initial specification | Feature inception             | Alex      |
