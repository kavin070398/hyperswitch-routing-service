# Business Logic Parity

This document maps the migrated Java service to the Hyperswitch routing behavior.

## Extracted Hyperswitch Flow

```text
Routing request
 -> build routing input facts
 -> load active routing algorithm for merchant/profile/transaction type
 -> evaluate static algorithm
 -> optionally apply dynamic routing
 -> filter by connector eligibility / capability graph / active MCA
 -> append fallback connectors
 -> return ordered connector list
```

## Migrated Functional Areas

| Hyperswitch Behavior | Java Implementation |
|---|---|
| `RoutableConnectorChoice` | `ConnectorChoice` |
| `StaticRoutingAlgorithm::Single` | `SingleRoutingAlgorithm` |
| `StaticRoutingAlgorithm::Priority` | `PriorityRoutingAlgorithm` |
| `StaticRoutingAlgorithm::VolumeSplit` | `VolumeSplitRoutingAlgorithm` and `VolumeSplitSelector` |
| `StaticRoutingAlgorithm::Advanced` | `RuleBasedRoutingAlgorithm` and `RuleEvaluator` |
| `Program`, `Rule`, `IfStatement`, `Comparison` | `RoutingRule`, `IfStatement`, `Condition` |
| Backend input / DSL facts | `RoutingFacts` |
| Active routing algorithm lookup | `RoutingAlgorithmResolver` |
| Fallback routing config | `FallbackRoutingService` |
| Constraint graph eligibility | `CapabilityGraphService` |
| Active MCA filtering | `MerchantConnectorAccountService` and `EligibilityService` |
| Success-rate routing | `SuccessRateRoutingStrategy` |
| Elimination routing | `EliminationRoutingStrategy` |
| Contract-based routing | `ContractBasedRoutingStrategy` |
| Update gateway score | `RoutingScoreService` |
| Routing event / trace | `RoutingDecisionTraceService` |

## Important Semantics Preserved

- Volume split returns the full connector order, with the selected split moved to the front.
- Priority order is preserved unless dynamic routing reorders it.
- Eligibility runs after static and dynamic routing.
- Fallback connectors are appended after eligible selections.
- Duplicates are removed while preserving order.
- Dynamic routing is a strategy chain, matching the existing flow where success, elimination, and contract routing can be composed.
- Connector score updates are performed after caller-side payment execution.

## Adaptations

The Java service intentionally does not include payment execution, connector calls, refunds, or payment state transitions. Those are outside the routing boundary in the target architecture.

Infrastructure-specific Hyperswitch dependencies are represented as replaceable ports:

- database storage
- Redis cache
- dynamic routing gRPC clients
- connector capability graph
- routing event sink

The in-memory adapters preserve flow behavior for development. Production adapters should provide the same contracts using durable storage and live scoring/capability data.
