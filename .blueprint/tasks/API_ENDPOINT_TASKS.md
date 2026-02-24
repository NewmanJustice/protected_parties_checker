# Engineering Task Breakdown: RESTful API Endpoint for Address Matching

_References: [Feature List](../features/FEATURES.md), [System Spec](../system_specification/SYSTEM_SPEC.md)_

## Epic: RESTful API Endpoint for Address Matching

### 1. API Design & Specification
- Define OpenAPI/Swagger spec for the address matching endpoint (input, output, error cases)
- Specify explainability fields in response (component scores, matched tokens, thresholds)
- Document API authentication and access control requirements

### 2. Address Normalization & Parsing
- Implement normalization logic for input addresses (case, punctuation, abbreviation expansion)
- Parse input into postcode, numbers, and street/building tokens
- Unit test normalization and parsing for UK address edge cases

### 3. Protected Party Data Indexing
- Normalize and tokenize protected party data sources (crown, embassies, public properties)
- Build IDF-weighted token index from protected addresses
- Apply domain-specific weighting rules (downweight generic, upweight high-signal tokens)
- Validate and log data quality issues during ingestion

### 4. Matching & Scoring Logic
- Implement postcode similarity scoring (exact, sector, district)
- Implement number similarity scoring (house/flat/unit)
- Implement weighted Jaccard text similarity using IDF weights
- Combine component scores into final deterministic match score (0-100) with gating/capping rules
- Unit test scoring logic with representative address pairs

### 5. API Implementation
- Implement RESTful endpoint in Java (Spring Boot or similar)
- Integrate normalization, parsing, and scoring pipeline
- Enforce role-based access control on endpoint
- Return explainability output in API response
- Handle error cases and input validation

### 6. Security & Audit Logging
- Log all detection actions and data access events (immutable audit logs)
- Restrict access to authorized users only
- Unit test access control and logging

### 7. Deployment & Integration
- Support both API deployment and library usage
- Provide deployment instructions and integration guide

## Dependencies
- Data indexing (3) must be complete before scoring logic (4) and API implementation (5)
- Normalization/parsing (2) is prerequisite for scoring (4)
- Security/audit logging (6) depends on API implementation (5)

## Change Log
- v0.1 Initial engineering task breakdown for API endpoint feature
