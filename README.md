# Protected Parties Checker

A Java/Spring Boot API that checks input addresses against a database of protected party addresses (UK crown properties, embassies, and public buildings) and returns a deterministic match score with full explainability.

## Quick Start

```bash
# Build and test
./gradlew build

# Run the application
./gradlew bootRun

# Access Swagger UI
open http://localhost:8080/swagger-ui/index.html
```

## API Endpoints

| Endpoint | Auth | Description |
|----------|------|-------------|
| `POST /api/protected-parties/match` | Bearer token | Match an address |
| `GET /api/ingestion/status` | Bearer token | View index status |
| `GET /api/reports/detections` | Compliance Officer | Export detection reports |
| `GET /admin/*` | System Administrator | Admin endpoints |
| `GET /health` | None | Health check |
| `GET /swagger-ui/index.html` | None | API documentation |

### Test Tokens

| Token | Role |
|-------|------|
| `valid-compliance-officer` | Compliance Officer |
| `valid-data-analyst` | Data Analyst |
| `valid-system-admin` | System Administrator |

---

## Scoring Algorithm

The matching algorithm computes a **deterministic score from 0-100** based on three components:

### Component Weights

| Component | Weight | Description |
|-----------|--------|-------------|
| **Postcode** | 40% | UK postcode similarity |
| **Numbers** | 20% | House/flat number matching |
| **Text** | 40% | Street/building name similarity |

```
Final Score = (Postcode Score × 40) + (Numbers Score × 20) + (Text Score × 40)
```

---

## Component Scoring

### 1. Postcode Scoring (0.0 - 1.0)

UK postcodes have two parts:
- **Outward code**: Area + district (e.g., `SW1A`)
- **Inward code**: Sector + unit (e.g., `2AA`)

| Match Type | Score | Example |
|------------|-------|---------|
| Exact match | **1.0** | `SW1A 2AA` = `SW1A 2AA` |
| Same sector | **0.8** | `SW1A 2AA` ≈ `SW1A 2BB` (both `SW1A 2`) |
| Same district | **0.6** | `SW1A 2AA` ≈ `SW1A 1AA` (both `SW1A`) |
| No match | **0.0** | `SW1A 2AA` ≠ `EC1A 1BB` |

### 2. Numbers Scoring (0.0 - 1.0)

Compares house numbers, flat numbers, and unit numbers.

| Scenario | Score | Example |
|----------|-------|---------|
| Both have numbers, match found | **1.0** | `[10]` matches `[10]` |
| Both have numbers, no match | **0.0** | `[10]` vs `[20]` |
| Both empty (landmarks) | **0.5** | `[]` vs `[]` (neutral) |
| One has numbers, other doesn't | **0.0** | `[10]` vs `[]` |

### 3. Text Scoring (0.0 - 1.0)

Uses **Weighted Jaccard Similarity** with IDF (Inverse Document Frequency) weights.

```
Text Score = Σ(weight of matching tokens) / Σ(weight of all tokens)
```

**How it works:**
1. Tokenize both addresses into words
2. Remove postcode parts and numbers (scored separately)
3. Weight each token by rarity (IDF) - rare words score higher
4. Calculate intersection ÷ union of weighted tokens

| Token Type | IDF Weight | Rationale |
|------------|------------|-----------|
| Rare (e.g., BUCKINGHAM) | High (~5-10) | Distinctive, high signal |
| Common (e.g., STREET) | Low (~1-2) | Appears in many addresses |

---

## Score Capping

To prevent false positives, scores are **capped** when key components don't match:

| Condition | Maximum Score |
|-----------|---------------|
| Postcode mismatch (score = 0) | **50** |
| Number mismatch (score = 0, both have numbers) | **80** |

---

## Worked Examples

### Example 1: Perfect Match (Score: 100)

**Input:** `10 Downing Street, Westminster, London SW1A 2AA`

| Component | Input | Candidate | Score | Weighted |
|-----------|-------|-----------|-------|----------|
| Postcode | SW1A 2AA | SW1A 2AA | 1.0 | 40 |
| Numbers | [10] | [10] | 1.0 | 20 |
| Text | [DOWNING, STREET, WESTMINSTER, LONDON] | [DOWNING, STREET, WESTMINSTER, LONDON] | 1.0 | 40 |
| **Total** | | | | **100** |

---

### Example 2: Landmark Match (Score: 90)

**Input:** `Windsor Castle, Windsor SL4 1NJ`

| Component | Input | Candidate | Score | Weighted |
|-----------|-------|-----------|-------|----------|
| Postcode | SL4 1NJ | SL4 1NJ | 1.0 | 40 |
| Numbers | [] | [] | 0.5 (neutral) | 10 |
| Text | [WINDSOR, CASTLE] | [WINDSOR, CASTLE] | 1.0 | 40 |
| **Total** | | | | **90** |

*Note: Landmarks without house numbers receive a neutral 0.5 for the numbers component.*

---

### Example 3: Partial Match (Score: 88)

**Input:** `Buckingham Palace, Westminster, London SW1A 1AA, UK`

| Component | Input | Candidate | Score | Weighted |
|-----------|-------|-----------|-------|----------|
| Postcode | SW1A 1AA | SW1A 1AA | 1.0 | 40 |
| Numbers | [] | [] | 0.5 | 10 |
| Text | [BUCKINGHAM, PALACE, WESTMINSTER, LONDON, UK] | [BUCKINGHAM, PALACE, WESTMINSTER, LONDON] | 0.95 | 38 |
| **Total** | | | | **88** |

*Note: Text score is 0.95 because input has "UK" which candidate doesn't have.*

---

### Example 4: District Match Only (Score: 54)

**Input:** `123 Downing Street, Westminster, London SW1A 9ZZ`

| Component | Input | Candidate | Score | Weighted |
|-----------|-------|-----------|-------|----------|
| Postcode | SW1A 9ZZ | SW1A 2AA | 0.6 (same district) | 24 |
| Numbers | [123] | [10] | 0.0 (mismatch) | 0 |
| Text | [DOWNING, STREET, WESTMINSTER, LONDON] | [DOWNING, STREET, WESTMINSTER, LONDON] | 1.0 | 40 |
| **Raw Total** | | | | 64 |
| **After Cap** | | Number mismatch cap | | **64** (no cap needed) |

---

### Example 5: Postcode Mismatch - Capped (Score: 50)

**Input:** `10 Downing Street, Westminster, London EC1A 1BB`

| Component | Input | Candidate | Score | Weighted |
|-----------|-------|-----------|-------|----------|
| Postcode | EC1A 1BB | SW1A 2AA | 0.0 | 0 |
| Numbers | [10] | [10] | 1.0 | 20 |
| Text | [DOWNING, STREET, WESTMINSTER, LONDON] | [DOWNING, STREET, WESTMINSTER, LONDON] | 1.0 | 40 |
| **Raw Total** | | | | 60 |
| **After Cap** | | Postcode mismatch cap (50) | | **50** |

*Note: Despite high text and number matches, the postcode mismatch caps the score at 50.*

---

## Explainability Output

Every match response includes full explainability:

```json
{
  "score": 88,
  "explain": {
    "normalized": "BUCKINGHAM PALACE WESTMINSTER LONDON SW1A 1AA UK",
    "tokens": {
      "postcode": "SW1A 1AA",
      "numbers": [],
      "text": ["BUCKINGHAM", "PALACE", "WESTMINSTER", "LONDON", "UK"]
    },
    "weights": {
      "postcode": 40,
      "numbers": 20,
      "text": 40
    },
    "components": {
      "postcode": {
        "input": "SW1A 1AA",
        "candidate": "SW1A 1AA",
        "score": 1.0
      },
      "numbers": {
        "input": [],
        "candidate": [],
        "score": 0.5
      },
      "text": {
        "input": ["BUCKINGHAM", "PALACE", "WESTMINSTER", "LONDON", "UK"],
        "candidate": ["BUCKINGHAM", "PALACE", "WESTMINSTER", "LONDON"],
        "score": 0.9545763557626701
      }
    },
    "capped": false,
    "cappedReason": ""
  }
}
```

---

## Score Interpretation

| Score Range | Interpretation | Action |
|-------------|----------------|--------|
| **90-100** | Very high confidence match | Review required |
| **70-89** | High confidence match | Review recommended |
| **50-69** | Moderate match | Manual verification |
| **30-49** | Low match (likely capped) | Probably not a match |
| **0-29** | No significant match | No action needed |

---

## Data Sources

The system indexes addresses from three JSON files:

| File | Records | Type |
|------|---------|------|
| `uk_crown_properties.json` | 22 | Royal residences, palaces |
| `uk_embassies.json` | 161 | Foreign embassies and high commissions |
| `uk_public_properties.json` | 58 | Government buildings |

---

## Configuration

Scoring weights and caps can be adjusted via admin API:

```bash
# View current configuration
curl http://localhost:8080/admin/scoring \
  -H "Authorization: Bearer valid-system-admin"

# Update weights (must sum to 100)
curl -X PUT http://localhost:8080/admin/scoring \
  -H "Authorization: Bearer valid-system-admin" \
  -H "Content-Type: application/json" \
  -d '{"postcodeWeight": 50, "numbersWeight": 10, "textWeight": 40}'
```

---

## Architecture

```
src/main/java/app/
├── Application.java              # Spring Boot entry point
├── api/                          # REST controllers
├── model/                        # DTOs and domain objects
├── service/
│   ├── AddressNormalizer.java    # Normalize and tokenize
│   ├── ScoringEngine.java        # Weighted scoring logic
│   └── ProtectedAddressIndex.java # Data loading and IDF
├── security/                     # Authentication filter
├── audit/                        # Audit logging
├── config/                       # Configuration classes
└── health/                       # Health indicators
```

---

## Testing

```bash
# Run all tests
./gradlew test

# Run specific test class
./gradlew test --tests "app.ScoringTest"
```

**Test Coverage:** 139 tests across 7 test classes.
