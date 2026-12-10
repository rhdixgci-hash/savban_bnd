# Savarban Business Platform

A full-stack B2B SaaS foundation for Savarban:
- Java 21 + Spring Boot 3.5 + Spring Data JPA + PostgreSQL
- Next.js App Router + TypeScript business workspace
- Customer Club / CRM, loyalty ledger, products, service orders
- Organization-scoped API design, branch-ready domain model
- Docker Compose for local development

This is an additive service. It does **not** replace or rewrite the existing Savarban consumer application.

## Architecture

```text
Existing Savarban Next.js app
          |
          | server-to-server API / authenticated browser API
          v
Savarban Business Platform
  ├── business-web (Next.js)
  └── business-api (Spring Boot)
          |
          v
      PostgreSQL
```

The backend is intentionally a **modular monolith with a deployable service boundary**. Customer Club, CRM, catalog, inventory, sales and service operations are domain modules inside one Spring Boot service. Extract a module only when scale, team ownership or deployment needs justify it.

## Included first vertical slice

- Organization and branch foundation
- Customer records
- Product/service catalog
- Loyalty account balance and immutable point transactions
- Service orders
- Dashboard summary endpoint
- Next.js RTL workspace with dashboard, customers and catalog screens
- Docker Compose, Flyway migration, API contract and implementation roadmap

## Requirements

- Java 21
- Maven 3.9+
- Node.js 22+
- npm 10+
- Docker Desktop (optional, for PostgreSQL)

## Run locally

### 1. Start PostgreSQL

From this directory (the Compose file lives in `infra/`):

```bash
docker compose -f infra/docker-compose.yml up -d business-db
```

### 2. Run the API

```bash
cd services/business-api
mvn spring-boot:run
```

API: `http://localhost:8086`  
Health: `http://localhost:8086/actuator/health`

The default local database is configured in `application.yml`. Override it with environment variables for other environments.

### 3. Run the web workspace

In another terminal:

```bash
cd apps/business-web
cp .env.example .env.local
npm install
npm run dev
```

Workspace: `http://localhost:3001`

## Demo organization

The API is organization-scoped. Create a demo organization, branch and sample records with the seed endpoint, which is enabled only in the `local` profile:

```bash
curl -X POST http://localhost:8086/api/v1/dev/seed
```

The seed is idempotent and returns the fixed demo `organizationId` and `branchId`. Repeated calls do not create duplicates. Organization creation is a provisioning step and is not a public endpoint; the organization profile can be read and updated, and branches can be managed at:

- `GET|PUT /api/v1/organizations/{organizationId}`
- `GET|POST /api/v1/organizations/{organizationId}/branches`
- `GET|PUT /api/v1/organizations/{organizationId}/branches/{branchId}`

For API calls, use the returned organization ID in the URL:
`/api/v1/organizations/{organizationId}/customers`

The Next.js app reads `NEXT_PUBLIC_DEMO_ORGANIZATION_ID`. Set it in `.env.local` after seeding.

## Important security boundary

The URL organization ID is a **scoping key, not authentication**. This starter does not yet include production identity, user sessions, organization membership enforcement, subscription entitlements or fine-grained RBAC. Do not expose it publicly with real customer data until those controls are implemented.

Recommended production sequence:
1. OIDC authentication (Keycloak or a managed identity provider).
2. Resolve organization membership from the authenticated principal, never from a client-controlled organization ID alone.
3. Enforce role/permission checks at the application service layer.
4. Add audit events for financial, loyalty, inventory and staff actions.
5. Add rate limits, secrets management, backups, restore drills and observability.
6. Add tenant isolation tests before onboarding real businesses.

## Integration with existing Savarban

Keep the existing consumer application and database stable. Integrate through an explicit API boundary:
- Existing consumer app can link a vehicle owner to a business customer only after consent and identity matching.
- Do not copy consumer profile data into a business tenant by default.
- Keep business-owned customer records and consumer-owned vehicle records as separate aggregates.
- Use an integration/outbox process for reliable cross-service events later.
- Never let the business service query the consumer database directly.

See `docs/INTEGRATION-WITH-SAVARBAN.md`.

## Project map

```text
apps/business-web/             Next.js business workspace
services/business-api/         Spring Boot service
contracts/openapi.yaml         HTTP API contract starter
docs/                           Product, domain, architecture and roadmap
infra/docker-compose.yml        Local infrastructure
```

## Build checks

```bash
cd services/business-api && mvn test
cd apps/business-web && npm run lint
```

The starter is intentionally small enough to understand and extend. The roadmap identifies the production work that is not yet implemented.
