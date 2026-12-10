# Architecture decision records

## ADR-001: Modular monolith for the first B2B release
Status: Accepted

One Spring Boot deployable with strict domain package boundaries. Extract services only after validated scale/team boundaries justify distributed operations.

## ADR-002: Separate B2B database ownership
Status: Accepted

Business data belongs to the B2B service. The existing Savarban consumer app remains the owner of consumer profiles and vehicle records.

## ADR-003: Organization-scoped resource paths
Status: Accepted for starter only

`/organizations/{organizationId}/...` makes tenant scope explicit. It is not an authorization mechanism. Production must derive and verify tenant access from authenticated membership.

## ADR-004: Ledger-based loyalty
Status: Accepted

Every earn, redeem or adjustment is an immutable transaction. Account balance is derived and/or maintained transactionally.

## ADR-005: Organization and branch are first-class aggregates with database-enforced ownership
Status: Accepted

The tenant was previously only a UUID in URLs and foreign-key-less columns, so
"a branch must belong to the same organization" could not be enforced. V2 creates
`organizations` and `branches`, adds organization foreign keys to every tenant-owned
table, and replaces cross-table references with composite foreign keys
`(organization_id, <id>)` so the database rejects cross-tenant rows.

Consequences:
- Tenant isolation now fails safe at the storage layer, not only in service code.
- URLs remain a scoping key, never an authorization mechanism (ADR-003 unchanged).
- V2 repairs pre-existing data: unknown tenant ids get a `Migrated organization` row,
  and legacy `branch_id` values (which never referenced a real row) are cleared.
- Organization creation stays a provisioning/onboarding concern; it is not a public
  endpoint. The local profile creates the demo tenant through the dev seed.
- Membership, roles and authentication remain open and are the next Phase 0 item.

## ADR-006: Reject invalid input at the boundary instead of returning 500
Status: Accepted

Request DTOs carry length and format constraints matching the database columns, and
`ApiExceptionHandler` maps constraint, integrity and concurrency failures to 400/409
problem responses. A client mistake must never surface as a generic server error.
