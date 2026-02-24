# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build and Test Commands

```bash
./gradlew build                             # Build the project
./gradlew test                              # Run all tests
./gradlew test --tests "*.AddressNormalizationTest"  # Run specific test class
./gradlew bootRun                           # Run the Spring Boot application
```

Requires Java 17+.

## Architecture Overview

### Protected Parties Checker API

A Spring Boot REST API that checks input addresses against protected party lists (UK crown properties, embassies, public properties) and returns a deterministic match score with explainability.

**Single endpoint:** `POST /api/protected-parties/match`
- Accepts JSON body with `address` field
- Requires Bearer token authentication (role-based access control)
- Returns `{ score: 0-100, explain: {...} }` with component breakdowns

### Scoring Algorithm

The matching uses a weighted scoring approach:
1. **Address normalization** - Uppercase, remove punctuation, expand abbreviations (ST→STREET, etc.)
2. **Tokenization** - Extract postcode, house/flat numbers, and remaining text tokens
3. **Component scoring:**
   - Postcode similarity (40% weight) - exact match only
   - Number similarity (20% weight) - house/flat number matching
   - Text similarity (40% weight) - Weighted Jaccard with IDF token weights
4. **Score capping** - Postcode mismatch caps at 50, number mismatch caps at 80

### Package Structure

```
src/main/java/app/
├── Application.java              # Spring Boot entry point
├── api/
│   └── ProtectedPartiesController.java  # REST endpoint
├── model/                        # DTOs and domain objects
│   ├── AddressTokens.java
│   ├── MatchRequest.java
│   ├── MatchResponse.java
│   ├── Explanation.java
│   └── ProtectedAddress.java
├── service/                      # Business logic
│   ├── AddressNormalizer.java    # Normalize and tokenize addresses
│   ├── ScoringEngine.java        # Weighted Jaccard scoring
│   └── ProtectedAddressIndex.java # Load data, compute IDF weights
├── security/
│   └── AuthenticationFilter.java # Bearer token validation
└── audit/
    └── AuditLogger.java          # Immutable audit logging
```

### Data Files

- `src/main/resources/uk_crown_properties.json`
- `src/main/resources/uk_embassies.json`
- `src/main/resources/uk_public_properties.json`

## Multi-Agent Development Workflow

This project uses the **orchestr8** framework for structured feature development via the `/implement-feature` skill.

### Pipeline: Alex → Cass → Nigel → Codey

| Agent | Role | Output |
|-------|------|--------|
| Alex | System Specification | Feature specs in `.blueprint/features/feature_{slug}/FEATURE_SPEC.md` |
| Cass | Story Writer | User stories in `.blueprint/features/feature_{slug}/story-*.md` |
| Nigel | Tester | Test specs and JUnit tests in `src/test/java/app/` |
| Codey | Developer | Implementation code |

### Blueprint Structure

- `.blueprint/system_specification/SYSTEM_SPEC.md` - System-level specification and algorithm details
- `.blueprint/architecture/ARCHITECTURE_SPEC.md` - Component architecture
- `.blueprint/features/` - Feature specs and user stories
- `.blueprint/agents/` - Agent role definitions
- `.blueprint/ways_of_working/DEVELOPMENT_RITUAL.md` - Development checklist and failure-mode rituals
- `.business_context/` - Domain glossary and business context

### Development Ritual

Tests define behavior. Before implementing:
1. Read story and acceptance criteria
2. Read tester understanding and test plan
3. Run baseline tests (expected failures only)
4. Implement incrementally, running tests after each change
5. Never weaken or delete tests
