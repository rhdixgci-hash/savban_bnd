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
