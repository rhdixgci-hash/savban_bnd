# Integration with the existing Savarban consumer app

## Principle

The B2B service is an independent bounded context. Do not couple it to the consumer app's Prisma schema or query its database directly.

## Candidate integration flows

1. A consumer chooses to share a vehicle/service record with a selected business.
2. The consumer app issues a short-lived, scoped consent token or publishes an integration event.
3. The B2B API verifies the token/event and stores a business-owned reference.
4. The business sees only the fields explicitly shared and permitted.
5. Revocation/consent changes are propagated and audited.

## Suggested future events

- `ConsumerVehicleShareGranted`
- `ConsumerVehicleShareRevoked`
- `ServiceOrderCompleted`
- `LoyaltyPointsEarned`
- `LoyaltyRewardRedeemed`

Use an outbox/inbox pattern for reliable delivery. Do not use direct database reads across applications.

## Local integration

The Next.js business workspace currently calls the Spring API directly through `BUSINESS_API_URL`. For production, route requests through authenticated server-side handlers or a gateway. Do not expose service credentials in `NEXT_PUBLIC_*` variables.
