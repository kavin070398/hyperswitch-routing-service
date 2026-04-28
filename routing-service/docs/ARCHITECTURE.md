# Architecture

## Purpose

The routing service is a dedicated decision engine. It receives normalized transaction facts and returns an ordered list of connector choices. It does not execute connector calls or mutate payment state.

## Components

```text
Controller
  -> Application service
    -> Static routing engine
    -> Dynamic routing engine
    -> Eligibility service
    -> Fallback service
    -> Trace service
```

## Main Decision Sequence

1. Validate request using Bean Validation.
2. Resolve active algorithm using merchant ID, profile ID, and transaction type.
3. If no active algorithm exists, use fallback connectors.
4. Evaluate the static algorithm:
   - `SINGLE`: one connector.
   - `PRIORITY`: configured order.
   - `VOLUME_SPLIT`: weighted random connector moved to the front.
   - `RULE_BASED`: first matching rule output, otherwise default output.
5. Apply dynamic routing strategies in deterministic Spring order:
   - success-rate strategy
   - elimination strategy
   - contract-based strategy
6. Filter by eligibility:
   - request eligible connector list
   - active merchant connector account
   - connector capability graph
7. Append fallback connectors without duplicates.
8. Record a trace.
9. Return ordered connectors and metadata.

## Design Patterns

- Strategy pattern for dynamic routing.
- Repository ports for persistence independence.
- Pipeline orchestration in `RoutingDecisionService`.
- Rule evaluator for advanced merchant-defined routing.
- Capability service as an anti-corruption boundary for connector support data.

## Persistence Boundary

The default implementation uses in-memory repositories. These are intentionally replaceable adapters. Production deployments should back them with Postgres, Redis, or the existing merchant/account service.

## Scalability

Routing decisions are CPU-light and read-heavy. Recommended production setup:

- Cache active algorithms by `merchantId/profileId/transactionType`.
- Cache connector capability graphs by profile.
- Store score windows in Redis or a scoring service.
- Emit trace events asynchronously.
- Use horizontal stateless Spring Boot replicas.
