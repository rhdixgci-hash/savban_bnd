# Delivery roadmap

## Phase 0 - Foundation
- [x] Separate Spring Boot API and Next.js workspace.
- [x] Organization-scoped API paths.
- [x] Organization and branch aggregates; database-enforced tenant ownership.
- [x] Flyway schema for first vertical slice.
- [x] Customer, catalog, loyalty and service order endpoints.
- [x] Tenant isolation integration tests (HTTP level).
- [ ] Flyway migration test against real PostgreSQL (Testcontainers).
- [ ] Authentication and organization membership.

## Phase 1 - Customer Club pilot
- Customer import with validation and duplicate review.
- Consent and contact preference records.
- Customer tags and segments.
- Loyalty earn/redeem policies and reward catalog.
- Customer visit timeline.
- Branch-level staff roles.
- Pilot with 2-3 workshops; observe actual usage.

## Phase 2 - ERP operations
- Inventory balances and stock movement ledger.
- Suppliers and purchase orders.
- Service order line items, technician assignment and checklists.
- Sales, returns and payment references.
- Printable customer receipt / service handover.
- CSV import/export and audit log.

## Phase 3 - SaaS operations
- Subscription plans, entitlements and usage metering.
- Organization onboarding and guided setup.
- Billing integration appropriate to target market.
- Backups, restore tests, monitoring and incident runbooks.
- Feature flags and controlled migrations.

## Phase 4 - Ecosystem
- Consent-based consumer Savarban integration.
- Messaging provider adapters.
- Multi-branch analytics.
- External accounting exports.
- Public partner API and webhooks.

## Definition of done for a production feature
- Acceptance criteria and tenant scope documented.
- API contract updated.
- Validation and error model implemented.
- Unit + integration tests.
- Audit requirements considered.
- RTL/mobile UX reviewed.
- Observability and failure behavior defined.
- Docs and roadmap updated.
