# User Story: Audit Logging of Detection Actions

**As a** System Administrator
**I want** every detection action performed by the API to be logged immutably
**So that** all queries are auditable for compliance and security purposes.

## Acceptance Criteria

1. **Given** an address is submitted to the API endpoint
   **When** a detection action occurs
   **Then** the action is logged with timestamp, user identity, input address, and match score.

2. **Given** an unauthorized user attempts to access the API
   **When** the request is rejected
   **Then** the failed access attempt is logged for audit.

3. **Given** audit logs are generated
   **When** a compliance review is performed
   **Then** logs are immutable and include all required details for each detection action.

## Out of Scope
- Manual editing or deletion of audit logs
- UI for audit log review
- Downstream enforcement or alerting based on logs

_See feature spec: `.blueprint/features/feature_api-endpoint/FEATURE_SPEC.md` for shared context._
