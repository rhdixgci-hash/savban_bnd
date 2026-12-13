CREATE TABLE business_customers (
  id UUID PRIMARY KEY,
  organization_id UUID NOT NULL,
  branch_id UUID,
  full_name VARCHAR(120) NOT NULL,
  mobile VARCHAR(32),
  email VARCHAR(160),
  notes VARCHAR(500),
  active BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_business_customers_org ON business_customers(organization_id, created_at DESC);

CREATE TABLE business_products (
  id UUID PRIMARY KEY,
  organization_id UUID NOT NULL,
  name VARCHAR(140) NOT NULL,
  sku VARCHAR(40),
  unit_price NUMERIC(18,2) NOT NULL,
  currency VARCHAR(3) NOT NULL,
  service_item BOOLEAN NOT NULL DEFAULT FALSE,
  active BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_business_products_org ON business_products(organization_id, name);

CREATE TABLE loyalty_accounts (
  id UUID PRIMARY KEY,
  organization_id UUID NOT NULL,
  customer_id UUID NOT NULL,
  balance BIGINT NOT NULL DEFAULT 0,
  version BIGINT NOT NULL DEFAULT 0,
  CONSTRAINT uq_loyalty_org_customer UNIQUE(organization_id, customer_id)
);

CREATE TABLE loyalty_transactions (
  id UUID PRIMARY KEY,
  organization_id UUID NOT NULL,
  account_id UUID NOT NULL REFERENCES loyalty_accounts(id),
  points_delta BIGINT NOT NULL CHECK(points_delta <> 0),
  type VARCHAR(24) NOT NULL,
  description VARCHAR(300),
  created_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_loyalty_tx_org_account ON loyalty_transactions(organization_id, account_id, created_at DESC);

CREATE TABLE service_orders (
  id UUID PRIMARY KEY,
  organization_id UUID NOT NULL,
  branch_id UUID,
  customer_id UUID NOT NULL REFERENCES business_customers(id),
  vehicle_reference VARCHAR(100),
  status VARCHAR(24) NOT NULL DEFAULT 'OPEN',
  description VARCHAR(1000),
  created_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_service_orders_org ON service_orders(organization_id, created_at DESC);
