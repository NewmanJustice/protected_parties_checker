# Feature Specification: Health Monitoring

_Reference: `.blueprint/system_specification/SYSTEM_SPEC.md`_

---

## 1. Feature Intent

**Why this feature exists.**

The Health Monitoring feature provides operational observability for the Protected Parties Checker API, enabling:

- **Load balancer integration**: Unauthenticated health endpoints allow infrastructure components (load balancers, Kubernetes) to verify service availability without requiring API credentials
- **Container orchestration support**: Distinct liveness and readiness probes enable proper pod lifecycle management in containerised deployments
- **Operational visibility**: Basic metrics provide insight into system behaviour (request throughput, latency, error rates) for capacity planning and incident response

This feature directly supports the system's non-functional requirement of 99.9% uptime by providing the observability primitives necessary to detect, diagnose, and respond to availability issues.

---

## 2. Scope

### In Scope

- **Unauthenticated health endpoint** (`/health`): Simple UP/DOWN status for load balancer checks
- **Liveness probe** (`/health/live`): Indicates whether the application process is running and should not be restarted
- **Readiness probe** (`/health/ready`): Indicates whether the application can accept traffic (dependencies initialised, index loaded)
- **Basic metrics endpoint** (`/metrics`): Exposes request counts, latency percentiles, and error rates
- **Ingestion health integration**: Readiness status reflects whether the protected address index is loaded and available

### Out of Scope

- **Authenticated metrics**: Metrics endpoint is unauthenticated (standard practice for scraping); sensitive business metrics should remain on `/admin/status`
- **Distributed tracing**: Request correlation IDs and trace propagation (separate concern)
- **Alerting and notification**: Push-based alerting on health state changes (infrastructure responsibility)
- **Custom business metrics**: Detection accuracy, match rate distributions (deferred to reporting feature)
- **Metrics persistence**: Time-series storage and historical analysis (external Prometheus/Grafana responsibility)

---

## 3. Actors Involved

### Infrastructure/Platform (Non-Human)

**What it can do:**
- Poll health endpoints to determine service availability
- Route or remove traffic based on readiness status
- Restart service based on liveness status
- Scrape metrics endpoint for observability data

**What it cannot do:**
- Access authenticated endpoints
- Modify system state

### Site Reliability Engineer / Operations

**What they can do:**
- View current health status via health endpoints
- View current metrics via metrics endpoint
- Configure monitoring infrastructure to consume these endpoints

**What they cannot do:**
- Access protected party data via health endpoints
- Modify scoring configuration via health endpoints

---

## 4. Behaviour Overview

### Basic Health Check (`/health`)

**Happy path:**
1. Infrastructure component requests `/health`
2. System returns HTTP 200 with status `UP` if application is running
3. System returns HTTP 503 with status `DOWN` if critical failure detected

**Response format:**
```json
{
  "status": "UP"
}
```

### Liveness Probe (`/health/live`)

**Happy path:**
1. Kubernetes requests `/health/live`
2. System returns HTTP 200 if JVM is running and not deadlocked
3. System returns HTTP 503 if application is in unrecoverable state

**Behaviour:**
- Should almost always return UP unless application is in catastrophic failure
- Returning DOWN triggers container restart (use sparingly)

### Readiness Probe (`/health/ready`)

**Happy path:**
1. Kubernetes requests `/health/ready`
2. System checks:
   - Protected address index is loaded (ingestion state = READY)
   - Database connections (if any) are valid
3. System returns HTTP 200 if all checks pass
4. System returns HTTP 503 if any critical dependency is unavailable

**Response format:**
```json
{
  "status": "UP",
  "components": {
    "addressIndex": {
      "status": "UP",
      "details": {
        "state": "READY",
        "addressCount": 1247
      }
    }
  }
}
```

**Alternative (not ready):**
- During startup/reload: returns 503 until index is loaded
- After ingestion failure: returns 503 until resolved

### Metrics Endpoint (`/metrics`)

**Happy path:**
1. Prometheus scrapes `/metrics`
2. System returns Prometheus-format metrics including:
   - `http_server_requests_seconds_count` - request count by endpoint and status
   - `http_server_requests_seconds_sum` - total request time
   - `http_server_requests_seconds_bucket` - latency histogram buckets
   - `protected_parties_index_size` - number of indexed addresses
   - `protected_parties_index_state` - current ingestion state (gauge)

---

## 5. State & Lifecycle Interactions

### States Observed

- **Ingestion State**: Readiness probe observes but does not modify ingestion state
  - PENDING: readiness returns DOWN (not yet initialised)
  - LOADING: readiness returns DOWN (initialisation in progress)
  - READY: readiness returns UP
  - ERROR: readiness returns DOWN (failed to load)

### Feature Classification

- **State-observing**: Health monitoring reads system state but never modifies it
- **State-constraining**: Readiness status constrains traffic routing (external effect)

### Lifecycle Position

Health monitoring operates as a cross-cutting concern that spans the entire lifecycle:
- Observes Step 1 (Ingest) completion via readiness probe
- Measures Steps 2-4 (Detection, Reporting) via request metrics

---

## 6. Rules & Decision Logic

### R1: Liveness Determination

| Attribute | Value |
|-----------|-------|
| Description | Application is alive if JVM is responsive and not deadlocked |
| Inputs | JVM thread state, memory availability |
| Output | UP (HTTP 200) or DOWN (HTTP 503) |
| Type | Deterministic |

### R2: Readiness Determination

| Attribute | Value |
|-----------|-------|
| Description | Application is ready if address index is loaded and in READY state |
| Inputs | IngestionStatus.state |
| Output | UP (HTTP 200) or DOWN (HTTP 503) |
| Type | Deterministic |

### R3: Health Endpoint Authentication

| Attribute | Value |
|-----------|-------|
| Description | Health and metrics endpoints bypass authentication |
| Inputs | Request path |
| Output | Allow without token if path matches `/health/**` or `/metrics` |
| Type | Deterministic |

---

## 7. Dependencies

### System Components

- **ProtectedAddressIndex**: Provides `getStatus()` for readiness determination
- **AuthenticationFilter**: Must be configured to exclude health endpoints from token validation

### External Systems

- **Prometheus** (optional): For metrics scraping and storage
- **Kubernetes/Load Balancer** (optional): For health probe consumption

### Technical Dependencies

- **Spring Boot Actuator**: Provides health check framework and metrics infrastructure
- **Micrometer**: Provides metrics abstraction and Prometheus export format

---

## 8. Non-Functional Considerations

### Performance

- Health endpoints must respond within 100ms under normal conditions
- Metrics endpoint should respond within 500ms (may involve aggregation)
- Health checks should not trigger expensive operations (no database queries, no external calls)

### Security

- Health endpoints are intentionally unauthenticated to support infrastructure integration
- Health endpoints must not expose sensitive information (no protected party data, no credentials)
- Metrics endpoint exposes operational data only (counts, latencies), not business data

### Availability

- Health endpoints must remain available even when other system components are degraded
- Metrics collection must not impact primary API performance

### Auditability

- Health check requests should not be audit logged (high volume, no business significance)
- Metrics endpoint requests should not be audit logged

---

## 9. Assumptions & Open Questions

### Assumptions

- Spring Boot Actuator is an acceptable dependency for health infrastructure
- Prometheus format is the expected metrics export format
- Kubernetes-style liveness/readiness semantics are appropriate for deployment environment
- Metrics retention and alerting are external infrastructure concerns (Prometheus/Grafana)

### Open Questions

1. **Metrics granularity**: Should latency histograms include endpoint-level breakdown, or only aggregate?
2. **Additional components**: Are there other components beyond addressIndex that should affect readiness (e.g., external services if added later)?
3. **Metrics security**: Should `/metrics` require authentication in non-development environments?

---

## 10. Impact on System Specification

### Alignment Assessment

This feature **reinforces** existing system assumptions:
- Directly implements the 99.9% availability non-functional requirement
- Supports the "monitoring of system health" administration feature from FEATURES.md
- Complements existing `/admin/status` endpoint by adding unauthenticated probe endpoints

### Relationship to Existing Features

- **Administration Feature**: `/admin/status` provides authenticated, detailed system status for administrators. Health monitoring provides unauthenticated, minimal status for infrastructure. These are complementary, not overlapping.
- The existing `SystemStatusDto.fromIngestionStatus()` pattern can be reused for readiness probe implementation.

### No Tensions Identified

This feature is additive and does not conflict with any existing system specification elements.

---

## 11. Handover to BA (Cass)

### Story Themes

1. **Basic Health Endpoint**: Simple UP/DOWN health check for load balancers
2. **Liveness Probe**: Kubernetes-compatible liveness endpoint
3. **Readiness Probe**: Kubernetes-compatible readiness endpoint with index state integration
4. **Metrics Endpoint**: Prometheus-format metrics exposure
5. **Authentication Bypass**: Configure auth filter to allow unauthenticated health access

### Expected Story Boundaries

- Each endpoint type (health, live, ready, metrics) maps to one story
- Authentication bypass configuration is a supporting story (may be combined with endpoint story)
- Acceptance criteria should include response format, status codes, and performance requirements

### Areas Needing Careful Framing

- **Readiness vs Liveness semantics**: Stories should clearly distinguish when each is appropriate (liveness = "should I restart?", readiness = "should I route traffic?")
- **Metrics scope**: Story should specify which metrics are included vs excluded
- **Security implications**: Story should acknowledge the intentional lack of authentication and the security boundaries it implies

---

## 12. Change Log (Feature-Level)

| Date | Change | Reason | Raised By |
|------|--------|--------|-----------|
| 2026-02-24 | Initial feature specification | Final feature for Protected Parties Checker API | Alex |
