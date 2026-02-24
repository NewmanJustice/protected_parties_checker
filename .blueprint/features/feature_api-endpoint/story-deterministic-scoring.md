# User Story: Deterministic Scoring and Explainability

**As a** Compliance Officer
**I want** the API to use deterministic, explainable rules for scoring address matches
**So that** I can understand and justify why an address was flagged or not flagged as a protected party.

## Acceptance Criteria

1. **Given** an address is submitted to the API
   **When** the match score is computed
   **Then** the scoring uses deterministic rules for postcode, number, and text similarity as described in the system specification.

2. **Given** a match score is returned
   **When** the explainability output is generated
   **Then** it details which tokens matched, their weights, and the contribution of each scoring component.

3. **Given** a score is capped due to postcode or number mismatch
   **When** the response is returned
   **Then** the explainability output includes the reason for capping and the capped value.

4. **Given** a user reviews the API response
   **When** the explainability output is present
   **Then** it is sufficient to reconstruct the scoring decision step-by-step.

## Out of Scope
- Non-deterministic or machine learning-based scoring
- Opaque or black-box scoring logic
- UI for explainability review

_See feature spec: `.blueprint/features/feature_api-endpoint/FEATURE_SPEC.md` for shared context._
