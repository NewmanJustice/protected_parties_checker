# Test Specification: Health Monitoring Feature

## Understanding

The Health Monitoring feature provides operational observability for the Protected Parties Checker API:
- `/health` - Simple UP/DOWN status for load balancer integration
- `/health/live` - Liveness probe for Kubernetes (JVM health only)
- `/health/ready` - Readiness probe (index loaded and READY state)
- `/metrics` - Prometheus-format metrics endpoint
- All endpoints bypass authentication for infrastructure access
- Readiness integrates with ingestion state (PENDING/LOADING/READY/ERROR)

## AC to Test ID Mapping

### Story: Basic Health Endpoint

| AC | Test ID | Scenario |
|----|---------|----------|
| AC-1 | BHE-1.1 | Health returns 200 with UP when running |
| AC-2 | BHE-2.1 | Health returns 503 with DOWN on failure (skip - requires failure simulation) |
| AC-3 | BHE-3.1 | Health accessible without authentication |
| AC-4 | BHE-4.1 | Health responds within 100ms |
| AC-5 | BHE-5.1 | Health response contains only status field |

### Story: Liveness Probe

| AC | Test ID | Scenario |
|----|---------|----------|
| AC-1 | LP-1.1 | Liveness returns 200 with UP when JVM responsive |
| AC-2 | LP-2.1 | Liveness returns 503 on catastrophic failure (skip - requires failure simulation) |
| AC-3 | LP-3.1 | Liveness returns UP regardless of index state |
| AC-4 | LP-4.1 | Liveness accessible without authentication |
| AC-5 | LP-5.1 | Liveness responds within 100ms |

### Story: Readiness Probe

| AC | Test ID | Scenario |
|----|---------|----------|
| AC-1 | RP-1.1 | Readiness returns 200 with UP when index loaded |
| AC-2 | RP-2.1 | Readiness includes component details with addressIndex |
| AC-3 | RP-3.1 | Readiness returns 503 during startup (skip - timing dependent) |
| AC-4 | RP-4.1 | Readiness returns 503 on ingestion ERROR (skip - requires error state) |
| AC-5 | RP-5.1 | Readiness accessible without authentication |
| AC-6 | RP-6.1 | Readiness responds within 100ms |

### Story: Metrics Endpoint

| AC | Test ID | Scenario |
|----|---------|----------|
| AC-1 | ME-1.1 | Metrics returns 200 with Prometheus format |
| AC-2 | ME-2.1 | Metrics includes HTTP request count |
| AC-3 | ME-3.1 | Metrics includes HTTP latency histogram |
| AC-4 | ME-4.1 | Metrics includes protected_parties_index_size |
| AC-5 | ME-5.1 | Metrics includes protected_parties_index_state |
| AC-6 | ME-6.1 | Metrics accessible without authentication |
| AC-7 | ME-7.1 | Metrics responds within 500ms |

### Story: Health Auth Bypass

| AC | Test ID | Scenario |
|----|---------|----------|
| AC-1 | HAB-1.1 | Health endpoints bypass authentication |
| AC-2 | HAB-2.1 | Metrics endpoint bypasses authentication |
| AC-3 | HAB-3.1 | Non-health endpoints require authentication |
| AC-4 | HAB-4.1 | Health endpoints do not expose sensitive data |
| AC-5 | HAB-5.1 | Similar paths like /healthcheck require auth |

## Key Assumptions

- Spring Boot Actuator provides the health check infrastructure
- Micrometer provides Prometheus metrics export
- Index state is READY after application startup in test context
- Performance thresholds (100ms, 500ms) tested under normal test conditions
- Catastrophic failure tests skipped - cannot safely simulate JVM deadlock/OOM
- Ingestion ERROR state tests skipped - requires specific test setup for failure injection
- Content-type for metrics may vary slightly based on Prometheus library version
