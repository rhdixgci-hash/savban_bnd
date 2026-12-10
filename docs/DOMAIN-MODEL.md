# Domain model

## Bounded contexts

- **Organization:** tenant, branch, staff membership and access policy.
- **Customer Relationship:** customer profile, contact preferences, tags and visit history.
- **Customer Club:** loyalty account, points ledger, rewards and campaigns.
- **Catalog:** product/service definitions, SKU, price and active status.
- **Inventory:** branch stock, movements, reservations and purchase receiving.
- **Service Operations:** service order, line items, vehicle reference, status and assignment.
- **Sales:** sale, payment references, returns and receipts.
- **Reporting:** read models and business metrics.

## Ownership rules

- An organization owns its customers, catalog, orders and loyalty accounts.
- A branch is an operational location inside an organization.
- `organization_id` and `branch_id` are real foreign keys. Cross-table references use
  composite keys `(organization_id, id)` so an order or loyalty account cannot point at
  another tenant's row, even if an application bug allowed it.
- A customer can exist independently in multiple organizations. Do not globally merge business customer profiles.
- Consumer Savarban accounts and vehicle records remain in the consumer domain. Link them only through an explicit, consented integration.
- Loyalty points are represented by immutable transactions. Balance is a derived/read-optimized value.
- Money uses decimal precision and explicit currency. Initial default is IRR but currency must be stored, not assumed globally.

## First entities

Implemented: `Organization`, `Branch`, `BusinessCustomer`, `Product`, `LoyaltyAccount`,
`LoyaltyTransaction`, `ServiceOrder`.

Not yet modelled: staff membership and roles. That is the remaining Phase 0 item and the
prerequisite for deriving the tenant from an authenticated principal instead of the URL.

## Important invariants

1. Every tenant-owned entity has `organization_id`.
2. Every read/write query is scoped by organization.
3. A branch referenced by an operation must belong to the same organization.
4. Loyalty transaction amount cannot be zero.
5. Redemption cannot make the account balance negative.
6. Service order state transitions must be explicit and auditable.
7. A product price and order total are snapshots at transaction time.
8. Deactivation is preferred over destructive deletion for business records.
9. `organization_id` references an existing `organizations` row, and every branch reference
   points at a branch of the same organization.
