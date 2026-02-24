# User Story: Address Normalization and Tokenization

**As a** Data Analyst
**I want** the API to normalize and tokenize input addresses and protected party records consistently
**So that** scoring is accurate, deterministic, and explainable regardless of input formatting or abbreviations.

## Acceptance Criteria

1. **Given** an address is submitted to the API
   **When** the address is processed
   **Then** it is normalized (uppercased, punctuation removed, spaces collapsed, abbreviations expanded) as per system rules.

2. **Given** protected party data sources are loaded
   **When** the system starts or refreshes data
   **Then** all protected addresses are normalized and tokenized using the same logic as for input addresses.

3. **Given** an address is normalized
   **When** tokenization occurs
   **Then** postcode, numbers, and remaining text tokens are extracted and stored separately.

4. **Given** normalization and tokenization are performed
   **When** the API returns a match score
   **Then** the explainability output references the normalized and tokenized forms used in scoring.

## Out of Scope
- Custom normalization rules for non-UK addresses
- Manual override of normalization/tokenization logic
- UI for normalization review

_See feature spec: `.blueprint/features/feature_api-endpoint/FEATURE_SPEC.md` for shared context._
