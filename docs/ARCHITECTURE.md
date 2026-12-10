# Architecture

## Deployment shape

Two independently deployable applications:
- `business-api`: Spring Boot REST service.
- `business-web`: Next.js web workspace.

PostgreSQL is the initial persistence layer. The backend is a modular monolith internally, not a collection of network-dependent services.

## Why modular monolith first?

The business domains are related and the product is pre-validation. A single service reduces operational overhead, transaction complexity and local resource usage. Package boundaries and domain events preserve the option to extract Inventory, Loyalty or Messaging later.

## Backend package boundaries

- `organization`
- `customer`
- `catalog`
- `loyalty`
- `serviceorder`
- `shared`

Controllers expose DTOs. Application services enforce tenant scope and business invariants. Repositories must include `organizationId` in tenant-owned lookups.

Tenant ownership is also enforced by the database: `organization_id` is a foreign key to
`organizations`, and cross-table references use composite keys `(organization_id, id)`.
A service-layer bug therefore produces a constraint violation instead of a cross-tenant read.

## Frontend boundaries

- `(workspace)/dashboard`
- `(workspace)/customers`
- `(workspace)/catalog`
- `(workspace)/loyalty`
- `(workspace)/operations`
- `lib/api`

The current UI is a functional foundation, not a final brand/design pass. Keep Persian RTL as the default. Keep API calls in server-side modules where possible.

## Reliability roadmap

- Add transactional outbox for events.
- Add idempotency keys to sale/order/loyalty commands.
- Add optimistic locking to stock and loyalty aggregates.
- Add structured audit log and correlation IDs.
- Add OpenTelemetry traces and metrics.
