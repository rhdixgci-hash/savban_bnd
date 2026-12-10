# Savarban Business Platform - Agent Instructions

You are working on an additive B2B product connected to Savarban. Inspect the repository and current implementation before changing anything.

## Product intent
Build a practical operating system for automotive service businesses, parts sellers and multi-branch operators:
- Customer Club / CRM
- Vehicle-aware customer and service history
- Loyalty and retention
- Products, services, stock and suppliers
- Sales, service orders and operational reporting
- Later: purchasing, accounting exports, staff scheduling, campaigns and multi-branch analytics

## Engineering rules
- Backend: Java 21, Spring Boot, REST, PostgreSQL, Flyway, JPA.
- Frontend: Next.js App Router, TypeScript, RTL-first Persian UX.
- Keep business domains modular. Do not split into multiple deployable microservices without a concrete reason.
- Keep controllers thin. Put use cases and tenant-scoped rules in application services.
- All tenant-owned queries must include organization scope.
- Organization IDs in paths are not authentication. Never treat them as authorization.
- Use DTOs at API boundaries. Do not expose JPA entities.
- Use database migrations. Never rely on Hibernate schema auto-update outside disposable local experiments.
- Add tests for tenant isolation, loyalty balance changes, stock mutations and order transitions.
- Loyalty points are ledger-based. Do not mutate balances without a corresponding transaction record.
- Use `BigDecimal` for money. Never use floating-point types for currency.
- Avoid hard-coded business rules; model configurable policies where appropriate.
- Preserve existing Savarban consumer app contracts. Integration must happen through explicit APIs/events.
- Do not invent backend contracts. Update OpenAPI and implementation together.
- Do not add mock data to production flows. Mark fixtures and demo seeders clearly.

## Product and learning workflow
For substantial tasks:
1. State the user/business problem.
2. Identify the domain and data ownership.
3. Explain the design choice and trade-offs.
4. Implement a thin vertical slice.
5. Add tests and API contract updates.
6. Explain the code so the founder learns the engineering concepts.
7. Update `docs/ROADMAP.md`, relevant domain docs and `docs/DECISIONS.md`.

## MCP-first tools
Use connected MCP tools for Figma, Git, database inspection, documentation retrieval and browser testing where available. Do not claim a tool action succeeded unless its result confirms success. If a required MCP capability is unavailable, state the limitation and propose the narrowest fallback.
