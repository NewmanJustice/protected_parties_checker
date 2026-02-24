# Story: Normalize and Tokenize Protected Addresses

## User story

As a System, I want to normalize and tokenize each loaded protected address so that addresses are consistently formatted for accurate IDF computation and matching.

---

## Context / scope

- Actor: System (Automated)
- Feature: Data Ingestion & IDF Indexing
- Entry condition: Raw address data loaded from source files
- Exit condition: All addresses normalized with tokens extracted
- This story captures: Text normalization, tokenization into postcode/numbers/text tokens

See: `.blueprint/features/feature_data-ingestion/FEATURE_SPEC.md` for full feature context.

---

## Acceptance criteria

**AC-1 — Normalize address text**
- Given a raw address text from a loaded entry,
- When the system normalizes the address,
- Then the system converts text to uppercase,
- And removes punctuation (keeping alphanumerics and spaces),
- And collapses multiple spaces to single spaces,
- And standardizes abbreviations (ST to STREET, RD to ROAD, AVE to AVENUE, DR to DRIVE, LN to LANE, CT to COURT, PL to PLACE).

**AC-2 — Extract postcode component**
- Given a normalized address text,
- When the system tokenizes the address,
- Then the system extracts any valid UK postcode using a regex pattern,
- And stores the postcode as a separate component.

**AC-3 — Extract numeric components**
- Given a normalized address text,
- When the system tokenizes the address,
- Then the system extracts house numbers (leading numerics),
- And extracts flat/unit numbers (patterns like FLAT 2, UNIT 4, APARTMENT 7),
- And stores these numbers as separate components.

**AC-4 — Extract text tokens**
- Given a normalized address with postcode and numbers extracted,
- When the system tokenizes the remaining text,
- Then the system splits on whitespace into individual tokens,
- And excludes pure numeric tokens (handled in number extraction),
- And stores the resulting token set for the address.

**AC-5 — Use pre-computed canonical data when available**
- Given a source entry contains pre-computed canonical data (tokens, bigrams),
- When the system processes that entry,
- Then the system uses the canonical tokens directly instead of re-computing,
- And logs that canonical data was used.

---

## Out of scope

- IDF weight computation (see story-idf-computation.md)
- Bigram indexing (deferred to future enhancement)
- Synonym expansion beyond standard abbreviations
- Runtime address normalization for input matching (separate feature)
