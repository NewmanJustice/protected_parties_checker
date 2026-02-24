# Implementation Plan: Health Monitoring

## Summary

Implement health monitoring endpoints (`/health`, `/health/live`, `/health/ready`, `/metrics`) using Spring Boot Actuator and Micrometer for Prometheus metrics. The implementation requires adding actuator dependencies, creating a custom health indicator for the address index, registering custom metrics gauges, and updating the authentication filter to bypass health/metrics paths.

## Files to Create/Modify

| Path | Action | Purpose |
|------|--------|---------|
| `build.gradle` | Modify | Add spring-boot-starter-actuator and micrometer-registry-prometheus dependencies |
| `src/main/resources/application.properties` | Modify | Configure actuator endpoints, health groups, and metrics exposure |
| `src/main/java/app/health/AddressIndexHealthIndicator.java` | Create | Custom health indicator that checks ProtectedAddressIndex state for readiness probe |
| `src/main/java/app/metrics/IndexMetrics.java` | Create | Register custom Prometheus gauges for protected_parties_index_size and protected_parties_index_state |
| `src/main/java/app/security/AuthenticationFilter.java` | Modify | Add path matching to bypass /health/**, /metrics endpoints |

## Implementation Steps

1. **Add dependencies to build.gradle**
   - Add `spring-boot-starter-actuator` for health infrastructure
   - Add `micrometer-registry-prometheus` for Prometheus metrics export

2. **Configure actuator in application.properties**
   - Expose health and prometheus endpoints: `management.endpoints.web.exposure.include=health,prometheus`
   - Map actuator paths: `management.endpoints.web.base-path=/` and custom mappings for `/health`, `/health/live`, `/health/ready`, `/metrics`
   - Enable health details: `management.endpoint.health.show-details=always`
   - Configure health groups: liveness (simple) and readiness (with addressIndex)

3. **Create AddressIndexHealthIndicator**
   - Implement `HealthIndicator` interface
   - Inject `ProtectedAddressIndex` dependency
   - Return UP when state is INDEX_READY or INDEX_DEGRADED
   - Return DOWN when state is INDEX_UNINITIALIZED, INDEX_LOADING, or INDEX_COMPUTING
   - Include details: state name and addressCount

4. **Create IndexMetrics component**
   - Use Micrometer `MeterRegistry` to register gauges
   - Register `protected_parties_index_size` gauge bound to `index.getProtectedAddresses().size()`
   - Register `protected_parties_index_state` gauge with numeric mapping of IndexState enum

5. **Update AuthenticationFilter**
   - Add path matching for `/health`, `/health/**`, and `/metrics`
   - Short-circuit these paths before token validation (allow through without auth)

6. **Verify endpoint mappings**
   - `/health` maps to basic health (UP/DOWN only)
   - `/health/live` maps to liveness group (always UP if JVM running)
   - `/health/ready` maps to readiness group (includes addressIndex indicator)
   - `/metrics` maps to Prometheus endpoint

7. **Run tests and validate**
   - Execute `./gradlew test` to verify all HealthMonitoringTest cases pass
   - Verify no regression in existing tests

## Risks/Questions

- **IndexState enum values**: Current enum has INDEX_UNINITIALIZED, INDEX_LOADING, INDEX_COMPUTING, INDEX_READY, INDEX_DEGRADED. Feature spec mentions PENDING/LOADING/READY/ERROR states. Will map: UNINITIALIZED/LOADING/COMPUTING to "not ready", READY/DEGRADED to "ready".
- **Actuator path mapping**: Default actuator base path is `/actuator`. Need to verify configuration correctly maps `/health` directly (not `/actuator/health`).
- **HAB-4_1 test assertion**: Test asserts health response should not contain "address" string, but readiness response includes "addressIndex" component. May need to verify this test expectation is correct or adjust response field naming.
