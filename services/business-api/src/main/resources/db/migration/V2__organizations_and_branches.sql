-- V2: make the tenant real.
--
-- Before this migration an organization_id was just a free UUID with no owner row,
-- so "branch belongs to the same organization" could not be enforced anywhere.
-- This migration creates the tenant aggregates and then adds database-level
-- tenant integrity to every organization-owned table.

CREATE TABLE organizations (
  id UUID PRIMARY KEY,
  name VARCHAR(140) NOT NULL,
  slug VARCHAR(60) NOT NULL,
  currency VARCHAR(3) NOT NULL,
  active BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMPTZ NOT NULL,
  updated_at TIMESTAMPTZ NOT NULL,
  CONSTRAINT uq_organizations_slug UNIQUE (slug)
);

CREATE TABLE branches (
  id UUID PRIMARY KEY,
  organization_id UUID NOT NULL REFERENCES organizations(id),
  name VARCHAR(140) NOT NULL,
  code VARCHAR(24) NOT NULL,
  city VARCHAR(80),
  address VARCHAR(300),
  active BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMPTZ NOT NULL,
  CONSTRAINT uq_branches_org_code UNIQUE (organization_id, code)
);
CREATE INDEX idx_branches_org ON branches(organization_id, name);

-- Data repair: any tenant id already stored must get a parent organization row,
-- otherwise adding the foreign keys below would fail. This is not demo data;
-- it preserves whatever the previous starter already wrote (typically the dev seed).
INSERT INTO organizations (id, name, slug, currency, active, created_at, updated_at)
SELECT t.organization_id,
       'Migrated organization',
       'migrated-' || replace(t.organization_id::text, '-', ''),
       'IRR', TRUE, now(), now()
FROM (
  SELECT organization_id FROM business_customers
  UNION
  SELECT organization_id FROM business_products
  UNION
  SELECT organization_id FROM loyalty_accounts
  UNION
  SELECT organization_id FROM service_orders
) AS t
WHERE NOT EXISTS (SELECT 1 FROM organizations o WHERE o.id = t.organization_id);

-- branch_id previously held unvalidated UUIDs that never referenced a real row.
-- Clear them so the branch foreign keys can be created honestly.
UPDATE business_customers SET branch_id = NULL WHERE branch_id IS NOT NULL;
UPDATE service_orders SET branch_id = NULL WHERE branch_id IS NOT NULL;

-- Composite unique keys so tenant ownership can be part of a foreign key.
ALTER TABLE business_customers
  ADD CONSTRAINT uq_customers_org_id UNIQUE (organization_id, id);
ALTER TABLE loyalty_accounts
  ADD CONSTRAINT uq_loyalty_accounts_org_id UNIQUE (organization_id, id);

-- Organization ownership.
ALTER TABLE business_customers
  ADD CONSTRAINT fk_customers_organization FOREIGN KEY (organization_id) REFERENCES organizations(id);
ALTER TABLE business_products
  ADD CONSTRAINT fk_products_organization FOREIGN KEY (organization_id) REFERENCES organizations(id);
ALTER TABLE loyalty_accounts
  ADD CONSTRAINT fk_loyalty_accounts_organization FOREIGN KEY (organization_id) REFERENCES organizations(id);
ALTER TABLE loyalty_transactions
  ADD CONSTRAINT fk_loyalty_transactions_organization FOREIGN KEY (organization_id) REFERENCES organizations(id);
ALTER TABLE service_orders
  ADD CONSTRAINT fk_service_orders_organization FOREIGN KEY (organization_id) REFERENCES organizations(id);

-- Branch ownership.
ALTER TABLE business_customers
  ADD CONSTRAINT fk_customers_branch FOREIGN KEY (branch_id) REFERENCES branches(id);
ALTER TABLE service_orders
  ADD CONSTRAINT fk_service_orders_branch FOREIGN KEY (branch_id) REFERENCES branches(id);

-- Tenant-scoped references: the database now rejects an order or loyalty record that
-- points at a row owned by a different organization.
ALTER TABLE service_orders
  DROP CONSTRAINT IF EXISTS service_orders_customer_id_fkey;
ALTER TABLE service_orders
  ADD CONSTRAINT fk_service_orders_customer
  FOREIGN KEY (organization_id, customer_id) REFERENCES business_customers(organization_id, id);

ALTER TABLE loyalty_accounts
  ADD CONSTRAINT fk_loyalty_accounts_customer
  FOREIGN KEY (organization_id, customer_id) REFERENCES business_customers(organization_id, id);

ALTER TABLE loyalty_transactions
  DROP CONSTRAINT IF EXISTS loyalty_transactions_account_id_fkey;
ALTER TABLE loyalty_transactions
  ADD CONSTRAINT fk_loyalty_transactions_account
  FOREIGN KEY (organization_id, account_id) REFERENCES loyalty_accounts(organization_id, id);
