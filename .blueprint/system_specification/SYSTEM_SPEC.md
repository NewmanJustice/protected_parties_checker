# System Specification: Protected Parties Checker

## Purpose
Automate the identification and management of protected parties within the business context, ensuring compliance and reducing manual effort.

## Key description
The system should be an API endpoint which consuming services can pass an address and the protected parties checker will returned a determanistic weighted score of the liklihood that the input matches an address with the data source. This should be written in Java with the ability to either deploy as an API or wrap as a library.  

## Overview of the approach
You’ll compute your final “% match” like this:
- Extract/score postcode (separately; rule-based)
- Extract/score numbers (house/flat; separately; rule-based)
- Compute text similarity on the remaining tokens using Weighted Jaccard with IDF weights
- Combine those with a weighted component formula into a final 0–100 score
- Apply thresholds / gating (e.g., postcode mismatch caps score)
- This stays deterministic and explainable: you can show which tokens matched and their weights

## Things to improve the accuracy
- Normalize the input
- Tokenize after normalization
- Use the protected users address list datasoure in the most efficent way i.e the canonical, bigrams, and token values within the JSON objects. 

## Step-by-step algorithm
### Step 0: Prepare your protected list “index” (offline, or on startup)
You have a list of protected addresses (or records). Build an IDF dictionary from them.
#### 0.1 Normalise and tokenise each protected address
For each protected address record:
- normalise text
- extract postcode, numbers
- tokenise the “street/building” remainder into tokens
#### 0.2 Compute document frequency (DF)
Document frequency of a token = “how many protected addresses contain this token at least once”.
Example:
token "ST" might appear in 70% of protected addresses → high DF
token "DOWNING" might appear in 1 address → low DF
#### 0.3 Convert DF to IDF weights
Example code
``` JS 
Let:
N = number of protected addresses
df[t] = number of protected addresses containing token t
A common IDF formula (smooth + avoids division by zero):
idf[t] = ln((N + 1) / (df[t] + 1)) + 1
```
Properties:
- If token appears in almost every protected address → IDF close to 1 (low weight)
- If token is rare → higher IDF
#### 0.4 Clamp and adjust weights for domain rules
Pure IDF is good, but addresses have quirks. Add deterministic rules:
- Downweight generic tokens hard:
ST, RD, AVE, DR, LN, PL, CT, HOUSE, BUILDING, FLAT, UNIT
- Upweight “high-signal” tokens:
EMBASSY, HIGH, COMMISSION, PALACE, CASTLE, PARLIAMENT, etc.
- Handle numeric tokens separately:
Don’t include pure numbers in this token weighting (score them separately)
So your final token weight is something like:
w(t) = clamp(idf[t], min_w, max_w) * domain_multiplier(t)
Where domain_multiplier(t) might be:
0.2 for generic words
2.0 for high-signal words
1.0 otherwise

### Step 1: Normalise the input address (runtime)
Given user input:
- uppercase
- remove punctuation (keep alphanumerics and spaces)
- collapse spaces
- expand/standardise abbreviations consistently (your chosen mapping)

Before moving to step 2, normalise the protected_parties_checker/data/uk_crown_properties.json, protected_parties_checker/data/uk_embassies.json, and protected_parties_checker/data/uk_public_properties.json in the same way as described in step 1. 

### Step 2: Parse components (runtime)
Extract:
- postcode (if present)
- numbers: house number, flat/unit (if you can detect)
- remaining “street/building text”
Practical tips:
- Postcode: use a UK postcode regex; store it separately.
- Numbers: extract leading number, plus patterns like FLAT 2, UNIT 4, APARTMENT 7.

### Step 3: Candidate selection (speed + accuracy)
Don’t compare the input to every protected address unless the list is tiny.
Deterministic filters:
If postcode exists: only compare to protected addresses with same postcode district or sector.
Else: filter by presence of at least one “high-signal” token (e.g., EMBASSY, PALACE) to reduce comparisons.
This reduces false matches and makes it faster.

### Step 4: Score components
#### 4.1 Postcode similarity (0..1)
Rule-based:
- exact postcode match → 1.0
- same sector → 0.8
- same district → 0.6
- else → 0.0
You can also treat “missing postcode” as neutral (e.g., 0.5) or just reduce total confidence. I’d usually treat missing postcode as “no boost”.
#### 4.2 Number similarity (0..1)
Rule-based:
- both present and equal → 1.0
- both present and different → 0.0 (or even a hard cap on final score)
- one missing → 0.5 (neutral-ish)
If you extract flat/unit separately:
flat mismatch could be less severe than house number mismatch (depends on your needs).
#### 4.3 Text similarity via Weighted Jaccard (0..1)
Tokenise the remaining text into tokens.
Remove:
- stopwords
- pure numbers (handled in number similarity)
- Build sets (or multisets—start with sets; it’s fine for addresses). For example 
``` JS 
Let:
A = set of tokens from input
B = set of tokens from protected address
w(t) = weight for token t
Weighted Jaccard:
sim = (sum(w(t) for t in A ∩ B)) / (sum(w(t) for t in A ∪ B))
```
That gives 0..1.
Why this works: matching on rare tokens (“DOWNING”) contributes a lot; matching on common tokens (“ST”) contributes little.

### Step 5: Combine into final percent
Example weights (tuneable):
- postcode: 0.50
- numbers: 0.20
- text: 0.30
- final = 100 * (0.5*pc_sim + 0.2*num_sim + 0.3*text_sim)
Add deterministic “caps” (important!)
To avoid nonsense high scores:
- If both postcodes present and district differs → final = min(final, 30)
- If both house numbers present and differ → final = min(final, 40) (or lower)
- Caps make false positives much rarer.
- Explainability output (what to log)
For each decision, you can log:
- parsed postcode + similarity result
- parsed numbers + similarity result
- matched tokens (intersection) with their weights
- total union weight
- final score + threshold
Example explanation:
“Flagged at 88%: postcode sector matched (0.8), house number matched (1.0), tokens matched: DOWNING(w=3.2), WHITEHALL(w=2.7).”

## Business Context
See: `.business_context/` for detailed business drivers, regulatory requirements, and stakeholder analysis.

## System Boundaries
- In scope: Data ingestion, protected party detection, reporting, audit logging.
- Out of scope: Downstream enforcement, external system integrations not specified in context.

## Key Actors
- Compliance Officer
- Data Analyst
- System Administrator

## Domain Concepts
- Protected Party
- Data Source
- Detection Rule
- Audit Log

## Lifecycle Overview
1. Ingest data sources
2. Apply detection rules
3. Generate reports
4. Log actions for audit

## Key Rules
- Only authorized users can access protected party data.
- All detection actions must be logged.
- Reports must be exportable in standard formats.

## Cross-Cutting Concerns
- Security: Role-based access control
- Auditability: Immutable logs
- Performance: Handle large data volumes

## Non-Functional Requirements
- Availability: 99.9% uptime
- Scalability: Support for increasing data sources
- Usability: Intuitive UI for non-technical users

## Risks & Mitigations
- Data quality issues → Validate on ingestion
- Regulatory changes → Modular rule engine

## Change Log
- v0.1 Initial draft
