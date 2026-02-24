# Story: Compute IDF Weights with Domain Adjustments

## User story

As a System, I want to compute IDF weights for all tokens across the protected address corpus so that the scoring engine can weight matches by token significance.

---

## Context / scope

- Actor: System (Automated)
- Feature: Data Ingestion & IDF Indexing
- Entry condition: All addresses loaded, normalized, and tokenized
- Exit condition: IDF dictionary populated with weights for all tokens
- This story captures: Document frequency calculation, IDF formula, domain multipliers, weight clamping

See: `.blueprint/features/feature_data-ingestion/FEATURE_SPEC.md` for full feature context.

---

## Acceptance criteria

**AC-1 — Compute document frequency for each token**
- Given all protected addresses have been tokenized,
- When the system computes document frequency,
- Then for each unique token, the system counts how many protected addresses contain that token at least once,
- And stores this as df[token].

**AC-2 — Calculate IDF weight using smoothed formula**
- Given document frequency (df) for a token and total document count (N),
- When the system calculates IDF,
- Then the system applies the formula: `idf[t] = ln((N + 1) / (df[t] + 1)) + 1`,
- And stores the base IDF weight for the token.

**AC-3 — Apply domain weight multipliers**
- Given a base IDF weight for a token,
- When the system applies domain adjustments,
- Then generic terms (STREET, ROAD, AVENUE, DRIVE, LANE, COURT, PLACE, HOUSE, BUILDING, FLAT, UNIT, THE) are multiplied by 0.5,
- And high-signal terms (EMBASSY, PALACE, CASTLE, PARLIAMENT, CROWN, COMMISSION, HIGH, ROYAL, DOWNING, BUCKINGHAM) are multiplied by 2.0,
- And other terms retain multiplier 1.0.

**AC-4 — Clamp weights to configured bounds**
- Given an adjusted IDF weight,
- When the system clamps the weight,
- Then the weight is constrained to configured min_weight and max_weight bounds,
- And the final clamped weight is stored in the IDF dictionary.

**AC-5 — Log IDF computation summary**
- Given IDF computation completes,
- When the system logs the summary,
- Then the log includes: total unique tokens, weight range (min to max), tokens with highest weights (top 5), tokens with lowest weights (bottom 5).

---

## Out of scope

- Persisting IDF weights to disk (recomputed on startup for v1)
- Bigram weighting
- Custom domain multiplier configuration (hardcoded for v1)
- Incremental IDF updates (full recomputation only)
