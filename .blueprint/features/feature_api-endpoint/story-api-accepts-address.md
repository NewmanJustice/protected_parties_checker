# User Story: API Accepts Address and Returns Match Score

**As a** Compliance Officer
**I want** to submit an address to the protected parties API endpoint and receive a deterministic, explainable match score
**So that** I can reliably determine if an address is likely to belong to a protected party, ensuring compliance and reducing manual effort.

## Acceptance Criteria

1. **Given** a valid UK-format address is submitted to the API endpoint
   **When** the request is processed
   **Then** the API returns a JSON response containing a match score (0-100) and an explainability breakdown referencing matched tokens, their weights, and scoring components.

2. **Given** the address contains a postcode
   **When** the API processes the request
   **Then** postcode similarity is scored according to exact, sector, or district match as per system rules.

3. **Given** the address contains house/flat numbers
   **When** the API processes the request
   **Then** number similarity is scored and factored into the final score as per the weighted formula.

4. **Given** the address contains street/building text
   **When** the API processes the request
   **Then** text similarity is computed using Weighted Jaccard with IDF weights, excluding generic tokens and numbers.

5. **Given** the API returns a match score
   **When** the score is capped due to postcode or number mismatch
   **Then** the response includes the capped value and the reason for capping in the explainability output.

6. **Given** the API is accessed by an authorized user
   **When** a detection action occurs
   **Then** the action is logged for audit purposes.

## Out of Scope
- UI or presentation layer
- Downstream enforcement actions
- Modifying protected party data sources
- Integrations not specified in the business context

_See feature spec: `.blueprint/features/feature_api-endpoint/FEATURE_SPEC.md` for shared context._
