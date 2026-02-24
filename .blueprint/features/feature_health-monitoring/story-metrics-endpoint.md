# Story: Metrics Endpoint

_Reference: `.blueprint/features/feature_health-monitoring/FEATURE_SPEC.md`_

---

## User Story

As a **Site Reliability Engineer**, I want to scrape a Prometheus-format metrics endpoint so that I can monitor system performance and behaviour for capacity planning and incident response.

---

## Context / Scope

- Actor: Prometheus (infrastructure) / Site Reliability Engineer
- Endpoint: `GET /metrics`
- Unauthenticated access required (standard practice for metrics scraping)
- Exposes operational metrics only, not business data
- Prometheus text format expected

---

## Acceptance Criteria

**AC-1 — Metrics endpoint returns Prometheus format**
- Given Prometheus is configured to scrape the application,
- When a GET request is made to `/metrics`,
- Then the response status code is `200`,
- And the response content type is `text/plain; charset=utf-8`,
- And the response body is in Prometheus exposition format.

**AC-2 — Metrics include HTTP request counts**
- Given the application has processed HTTP requests,
- When a GET request is made to `/metrics`,
- Then the response includes `http_server_requests_seconds_count` metric,
- And the metric is labelled by endpoint and HTTP status code.

**AC-3 — Metrics include HTTP request latency**
- Given the application has processed HTTP requests,
- When a GET request is made to `/metrics`,
- Then the response includes `http_server_requests_seconds_sum` metric,
- And the response includes `http_server_requests_seconds_bucket` histogram buckets.

**AC-4 — Metrics include protected address index size**
- Given the protected address index is loaded,
- When a GET request is made to `/metrics`,
- Then the response includes `protected_parties_index_size` gauge,
- And the value reflects the current number of indexed addresses.

**AC-5 — Metrics include ingestion state**
- Given the application is running,
- When a GET request is made to `/metrics`,
- Then the response includes `protected_parties_index_state` gauge,
- And the value reflects the current ingestion state.

**AC-6 — Metrics endpoint does not require authentication**
- Given no authentication token is provided in the request,
- When a GET request is made to `/metrics`,
- Then the request is processed without authentication error.

**AC-7 — Metrics endpoint responds within performance threshold**
- Given the application is running,
- When a GET request is made to `/metrics`,
- Then the response is returned within 500ms under normal conditions.

---

## Out of Scope

- Authenticated metrics access (standard Prometheus scraping is unauthenticated)
- Business metrics (detection accuracy, match rate distributions)
- Metrics persistence and historical analysis (Prometheus/Grafana responsibility)
- Push-based metrics (pull model only)
- Custom alerting rules (infrastructure responsibility)
- Audit logging of metrics endpoint requests
