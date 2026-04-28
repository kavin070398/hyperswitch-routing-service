# Routing Feature Usage Guide

This guide explains how to use the routing service effectively from configuration to runtime decisions. It covers identifiers, algorithm setup, activation, decision requests, dynamic routing updates, seeded sample data, and realistic use cases.

## Core Flow

Every routing setup follows the same lifecycle:

```text
1. Configure fallback/default connectors for a profile and transaction type
2. Create or update a routing algorithm
3. Activate the algorithm
4. Send routing decision requests
5. Execute payment using the ordered connector list
6. Send payment attempt result back to update routing scores
```

The service only decides connector order. It does not call connector APIs, authorize payments, capture payments, or process webhooks.

## Important Identifiers

| Field | Meaning | Example | Notes |
| --- | --- | --- | --- |
| `algorithmId` | Unique identifier for a routing algorithm. | `routing_priority_sample` | Optional on create. If supplied, it is used as the algorithm id. If omitted, the service generates one. |
| `merchantId` | Merchant/account owning the routing configuration. | `merchant_demo` | Active algorithm lookup is scoped by merchant. |
| `profileId` | Business profile, payment profile, or routing profile. | `profile_priority` | Use profiles to separate brands, countries, business lines, or environments. |
| `transactionType` | Payment flow type. | `PAYMENT` | Supported: `PAYMENT`, `PAYOUT`, `THREE_DS_AUTHENTICATION`. |
| `type` | Static routing algorithm type. | `PRIORITY` | Supported: `SINGLE`, `PRIORITY`, `VOLUME_SPLIT`, `RULE_BASED`. |
| `connector` | One connector/MCA pair. | `stripe/mca_1` | Used by `SINGLE` algorithms. |
| `connectors` | Ordered connector/MCA list. | `stripe`, `adyen`, `checkout` | Used by `PRIORITY` algorithms and some rule outputs. |
| `splits` | Weighted connector distribution list. | `60/30/10` | Used by `VOLUME_SPLIT`. |
| `rules` | Rule tree evaluated against request facts. | `visa_us_high_value` | Used by `RULE_BASED`. |
| `defaultSelection` | Rule fallback output when no rule matches. | `stripe`, `checkout` | Required for safe rule-based routing. |
| `eligibleConnectors` | Request-level connector allow-list. | `["adyen"]` | Filters selected candidates before fallback append. |
| `fallbackConnectors` | Request-level fallback override. | `adyen`, `checkout` | Overrides configured profile defaults for that request. |
| `requestId` | Stable id for deterministic routing decisions. | `pay_123` | Recommended for volume split consistency. |

## Seeded Sample Data

The local application inserts sample data on startup. The current storage is in-memory, so API-created changes reset when the application restarts.

Seeded merchant:

```text
merchant_demo
```

Seeded connectors:

| Connector | Merchant Connector Account |
| --- | --- |
| `stripe` | `mca_1` |
| `adyen` | `mca_2` |
| `checkout` | `mca_3` |

Seeded profiles:

| Profile | Algorithm Id | Algorithm Type | Use Case |
| --- | --- | --- | --- |
| `profile_priority` | `routing_priority_sample` | `PRIORITY` | Prefer a stable connector order while still allowing dynamic reordering from scores. |
| `profile_single` | `routing_single_sample` | `SINGLE` | Force one primary connector and append fallbacks. |
| `profile_volume` | `routing_volume_sample` | `VOLUME_SPLIT` | Distribute traffic across connectors by weight. |
| `profile_rule` | `routing_rule_sample` | `RULE_BASED` | Route high-value US Visa card payments differently from normal payments. |

## Running Locally

```bash
mvn spring-boot:run
```

Health check:

```bash
curl http://localhost:8090/actuator/health
```

Run automated tests:

```bash
mvn test
```

## API Endpoints

| Endpoint | Purpose |
| --- | --- |
| `POST /routing/algorithms` | Create or update a routing algorithm. |
| `POST /routing/algorithms/{algorithmId}/activate` | Activate one algorithm for merchant/profile/transaction type. |
| `GET /routing/algorithms/active` | Inspect the active algorithm for a merchant/profile/transaction type. |
| `PUT /routing/defaults` | Configure fallback connectors for profile/transaction type. |
| `POST /routing/decide` | Return ordered connectors for one routing request. |
| `POST /routing/scores/update` | Update success-rate and elimination score data after a payment attempt. |

## Step 1: Configure Default Fallbacks

Fallbacks protect payment execution when the selected connector fails. Defaults are scoped by `profileId` and `transactionType`.

```bash
curl -X PUT "http://localhost:8090/routing/defaults?profileId=profile_custom&transactionType=PAYMENT" \
  -H "content-type: application/json" \
  -d '[
    {"connector": "stripe", "merchantConnectorAccountId": "mca_1"},
    {"connector": "adyen", "merchantConnectorAccountId": "mca_2"},
    {"connector": "checkout", "merchantConnectorAccountId": "mca_3"}
  ]'
```

Effective usage:

- Keep fallback connectors broad enough to recover from connector outages.
- Avoid duplicate connector/MCA entries; the fallback service de-duplicates, but clean config is easier to operate.
- Use request-level `fallbackConnectors` only for special transactions that need a temporary fallback override.

## Step 2: Create Algorithms

### SINGLE

Use `SINGLE` when a profile must always start with one connector. This is useful for a newly onboarded merchant, connector certification, or a business profile with a contractual primary connector.

```bash
curl -X POST http://localhost:8090/routing/algorithms \
  -H "content-type: application/json" \
  -d '{
    "algorithmId": "routing_single_custom",
    "merchantId": "merchant_custom",
    "profileId": "profile_custom_single",
    "transactionType": "PAYMENT",
    "type": "SINGLE",
    "connector": {
      "connector": "stripe",
      "merchantConnectorAccountId": "mca_1"
    }
  }'
```

Expected static output:

```text
stripe/mca_1
```

The final decision can still append fallback connectors.

### PRIORITY

Use `PRIORITY` when business wants an ordered preference list. The first connector is most preferred, then the second, then the third.

```bash
curl -X POST http://localhost:8090/routing/algorithms \
  -H "content-type: application/json" \
  -d '{
    "algorithmId": "routing_priority_custom",
    "merchantId": "merchant_custom",
    "profileId": "profile_custom_priority",
    "transactionType": "PAYMENT",
    "type": "PRIORITY",
    "connectors": [
      {"connector": "stripe", "merchantConnectorAccountId": "mca_1"},
      {"connector": "adyen", "merchantConnectorAccountId": "mca_2"},
      {"connector": "checkout", "merchantConnectorAccountId": "mca_3"}
    ]
  }'
```

Effective usage:

- Put commercially preferred or most reliable connectors first.
- Let dynamic routing reorder the list when success-rate or elimination signals indicate a better runtime choice.
- Keep at least two connectors for resilience.

### VOLUME_SPLIT

Use `VOLUME_SPLIT` to distribute payment traffic across connectors. This is useful for cost optimization, gradual migration, A/B testing, or managing connector limits.

```bash
curl -X POST http://localhost:8090/routing/algorithms \
  -H "content-type: application/json" \
  -d '{
    "algorithmId": "routing_volume_custom",
    "merchantId": "merchant_custom",
    "profileId": "profile_custom_volume",
    "transactionType": "PAYMENT",
    "type": "VOLUME_SPLIT",
    "splits": [
      {
        "weight": 60,
        "connector": {"connector": "stripe", "merchantConnectorAccountId": "mca_1"}
      },
      {
        "weight": 30,
        "connector": {"connector": "adyen", "merchantConnectorAccountId": "mca_2"}
      },
      {
        "weight": 10,
        "connector": {"connector": "checkout", "merchantConnectorAccountId": "mca_3"}
      }
    ]
  }'
```

Effective usage:

- Use a stable `requestId` in decision requests for deterministic selection.
- Keep weights understandable, usually totaling 100.
- Use small percentages for canarying a new connector.

### RULE_BASED

Use `RULE_BASED` when routing depends on payment facts such as amount, currency, payment method, card network, country, capture method, metadata, or mandate details.

```bash
curl -X POST http://localhost:8090/routing/algorithms \
  -H "content-type: application/json" \
  -d '{
    "algorithmId": "routing_rule_custom",
    "merchantId": "merchant_custom",
    "profileId": "profile_custom_rule",
    "transactionType": "PAYMENT",
    "type": "RULE_BASED",
    "rules": [
      {
        "name": "visa_us_high_value",
        "output": {
          "type": "PRIORITY",
          "connectors": [
            {"connector": "adyen", "merchantConnectorAccountId": "mca_2"},
            {"connector": "stripe", "merchantConnectorAccountId": "mca_1"},
            {"connector": "checkout", "merchantConnectorAccountId": "mca_3"}
          ]
        },
        "statements": [
          {
            "conditions": [
              {"lhs": "payment_method", "operator": "EQUALS", "value": "card", "metadata": {}},
              {"lhs": "card_network", "operator": "EQUALS", "value": "visa", "metadata": {}},
              {"lhs": "billing_country", "operator": "EQUALS", "value": "US", "metadata": {}},
              {"lhs": "amount", "operator": "GREATER_THAN_OR_EQUALS", "value": 10000, "metadata": {}}
            ]
          }
        ]
      }
    ],
    "defaultSelection": {
      "type": "PRIORITY",
      "connectors": [
        {"connector": "stripe", "merchantConnectorAccountId": "mca_1"},
        {"connector": "checkout", "merchantConnectorAccountId": "mca_3"}
      ]
    }
  }'
```

Effective usage:

- Order rules from most specific to least specific.
- Always configure `defaultSelection`; otherwise unmatched requests cannot route safely.
- Use metadata keys for merchant-specific conditions that are not first-class routing facts.
- Keep rule outputs small and intentional. Fallbacks can provide broad recovery.

## Step 3: Activate an Algorithm

Creating an algorithm does not make it active. Activate it after validation.

```bash
curl -X POST http://localhost:8090/routing/algorithms/routing_priority_custom/activate
```

Activation points the merchant/profile/transaction type to that algorithm. Only one algorithm is active per scope.

Inspect active config:

```bash
curl "http://localhost:8090/routing/algorithms/active?merchantId=merchant_custom&profileId=profile_custom_priority&transactionType=PAYMENT"
```

## Step 4: Request a Routing Decision

```bash
curl -X POST http://localhost:8090/routing/decide \
  -H "content-type: application/json" \
  -d '{
    "merchantId": "merchant_demo",
    "profileId": "profile_rule",
    "transactionType": "PAYMENT",
    "requestId": "pay_10001",
    "facts": {
      "amount": 15000,
      "currency": "USD",
      "paymentMethod": "card",
      "paymentMethodType": "credit",
      "cardNetwork": "visa",
      "billingCountry": "US",
      "metadata": {
        "customer_segment": "premium"
      }
    }
  }'
```

Typical response:

```json
{
  "connectors": [
    {"connector": "adyen", "merchantConnectorAccountId": "mca_2"},
    {"connector": "stripe", "merchantConnectorAccountId": "mca_1"},
    {"connector": "checkout", "merchantConnectorAccountId": "mca_3"}
  ],
  "routingApproach": "RULE_BASED_ROUTING",
  "algorithmId": "routing_rule_sample",
  "fallbackApplied": true,
  "decisionTraceId": "rt_abc123",
  "debug": {
    "staticCount": 3,
    "dynamicCount": 3,
    "eligibleCount": 3,
    "finalCount": 3
  }
}
```

How to interpret the response:

- `connectors`: attempt payment in this order.
- `routingApproach`: high-level route category selected by the static algorithm.
- `algorithmId`: active algorithm used for the decision.
- `fallbackApplied`: true when fallback processing participated in final connector generation.
- `decisionTraceId`: trace identifier for debugging.
- `debug.staticCount`: number of connectors after static algorithm evaluation.
- `debug.dynamicCount`: number of connectors after dynamic routing.
- `debug.eligibleCount`: number of connectors after eligibility filtering.
- `debug.finalCount`: final connector count after fallback append.

## Step 5: Update Scores After Payment Execution

After the payment service attempts a connector, call the score update endpoint.

```bash
curl -X POST http://localhost:8090/routing/scores/update \
  -H "content-type: application/json" \
  -d '{
    "merchantId": "merchant_demo",
    "profileId": "profile_priority",
    "paymentId": "pay_manual_001",
    "connector": "stripe",
    "merchantConnectorAccountId": "mca_1",
    "status": "AUTHORIZED"
  }'
```

Success-like statuses:

- `AUTHORIZED`
- `CHARGED`
- `SUCCESS`

Failure-like statuses:

- `FAILED`
- `AUTHENTICATION_FAILED`

Effective usage:

- Send score updates for every connector attempt, not only the final payment result.
- Use the same `profileId` that was used for the routing decision.
- Send failures promptly so elimination routing can push poor-performing connectors down.

## Rule Conditions and Facts

Supported condition operators:

| Operator | Meaning |
| --- | --- |
| `EQUALS` | Field equals value. |
| `NOT_EQUALS` | Field does not equal value. |
| `GREATER_THAN` | Numeric field is greater than value. |
| `GREATER_THAN_OR_EQUALS` | Numeric field is greater than or equal to value. |
| `LESS_THAN` | Numeric field is less than value. |
| `LESS_THAN_OR_EQUALS` | Numeric field is less than or equal to value. |
| `IN` | Field is present in a supplied list. |
| `NOT_IN` | Field is not present in a supplied list. |
| `EXISTS` | Field exists and is not null. |
| `NOT_EXISTS` | Field does not exist or is null. |

Supported first-class fact keys:

| Rule `lhs` | Request field |
| --- | --- |
| `amount` | `facts.amount` |
| `currency` | `facts.currency` |
| `payment_method` | `facts.paymentMethod` |
| `payment_method_type` | `facts.paymentMethodType` |
| `card_network` | `facts.cardNetwork` |
| `card_bin` | `facts.cardBin` |
| `extended_card_bin` | `facts.extendedCardBin` |
| `authentication_type` | `facts.authenticationType` |
| `capture_method` | `facts.captureMethod` |
| `billing_country` | `facts.billingCountry` |
| `business_country` | `facts.businessCountry` |
| `business_label` | `facts.businessLabel` |
| `setup_future_usage` | `facts.setupFutureUsage` |
| `payment_type` | `facts.paymentType` |
| `mandate_type` | `facts.mandateType` |
| `mandate_acceptance_type` | `facts.mandateAcceptanceType` |
| `transaction_initiator` | `facts.transactionInitiator` |

If a rule key is not one of the first-class keys, it is read from `facts.metadata`.

Example metadata rule:

```json
{
  "lhs": "customer_segment",
  "operator": "EQUALS",
  "value": "premium",
  "metadata": {}
}
```

Decision request:

```json
{
  "facts": {
    "metadata": {
      "customer_segment": "premium"
    }
  }
}
```

## Dynamic Routing Features

Dynamic routing runs after static algorithm evaluation and before eligibility filtering.

```text
static algorithm output
 -> success-rate routing
 -> elimination routing
 -> contract-based routing
 -> eligibility filtering
 -> fallback append
```

### Success-Rate Dynamic Routing

Success-rate routing sorts connectors by score, highest first.

Use case:

- Connector `adyen` is currently authorizing better than `stripe`.
- Static priority says `stripe`, `adyen`, `checkout`.
- Success-rate dynamic routing can move `adyen` earlier.

How to influence it:

```bash
curl -X POST http://localhost:8090/routing/scores/update \
  -H "content-type: application/json" \
  -d '{
    "merchantId": "merchant_demo",
    "profileId": "profile_priority",
    "paymentId": "pay_success_001",
    "connector": "adyen",
    "merchantConnectorAccountId": "mca_2",
    "status": "AUTHORIZED"
  }'
```

### Elimination Routing

Elimination routing pushes eliminated connectors later in the ordered list.

Use case:

- A connector repeatedly fails.
- Its score falls below the elimination threshold.
- Future decisions keep it behind healthier connectors.

How to influence it:

```bash
curl -X POST http://localhost:8090/routing/scores/update \
  -H "content-type: application/json" \
  -d '{
    "merchantId": "merchant_demo",
    "profileId": "profile_priority",
    "paymentId": "pay_fail_001",
    "connector": "stripe",
    "merchantConnectorAccountId": "mca_1",
    "status": "FAILED"
  }'
```

Repeat the failure update several times, then call `/routing/decide` for `profile_priority`.

### Contract-Based Routing

Contract-based routing is implemented in the engine and orders connectors with contract scores ahead of non-contracted connectors. In the current sample application, contract scores are available at repository level but there is no public endpoint yet for managing them.

Current state:

- Strategy exists and is enabled.
- Repository supports `hasContract` and `contractScore`.
- No public API currently inserts or updates contract scores.

Recommended next production endpoint:

```text
PUT /routing/contracts
```

Suggested payload:

```json
{
  "merchantId": "merchant_demo",
  "profileId": "profile_priority",
  "connector": "adyen",
  "merchantConnectorAccountId": "mca_2",
  "contractScore": 0.95,
  "minVolume": 1000,
  "maxVolume": 50000,
  "currency": "USD"
}
```

## Eligibility Filtering

Eligibility filtering removes connectors that are not allowed for the current request.

Inputs:

- `eligibleConnectors` from request.
- Active merchant connector account check.
- Capability graph check.

Example:

```bash
curl -X POST http://localhost:8090/routing/decide \
  -H "content-type: application/json" \
  -d '{
    "merchantId": "merchant_demo",
    "profileId": "profile_priority",
    "transactionType": "PAYMENT",
    "eligibleConnectors": ["adyen"],
    "facts": {
      "amount": 10000,
      "currency": "USD",
      "paymentMethod": "card",
      "metadata": {}
    }
  }'
```

Expected behavior:

- Static/dynamic result is filtered to `adyen`.
- Fallback processing then appends fallback connectors without duplicates.

## End-to-End Use Cases

### Use Case 1: Stable Merchant With Preferred Connectors

Use:

- `PRIORITY`
- Defaults/fallbacks
- Success-rate dynamic routing

Recommended setup:

```text
stripe -> adyen -> checkout
```

Best for:

- Normal production traffic.
- Merchants with clear connector preferences.
- Routing that should be predictable but still adapt to failures.

Seeded sample:

```text
merchant_demo / profile_priority / routing_priority_sample
```

### Use Case 2: New Connector Rollout

Use:

- `VOLUME_SPLIT`
- Stable `requestId`
- Score updates

Recommended setup:

```text
stripe 90%
adyen 10%
```

Increase traffic after monitoring authorization rate, latency, and error rate.

Seeded sample:

```text
merchant_demo / profile_volume / routing_volume_sample
```

### Use Case 3: High-Value Card Routing

Use:

- `RULE_BASED`
- Conditions on `amount`, `card_network`, `billing_country`, and `payment_method`
- Default selection

Recommended rule:

```text
IF payment_method = card
AND card_network = visa
AND billing_country = US
AND amount >= 10000
THEN adyen -> stripe -> checkout
ELSE stripe -> checkout
```

Seeded sample:

```text
merchant_demo / profile_rule / routing_rule_sample
```

### Use Case 4: Connector Incident Handling

Use:

- Score updates with `FAILED`
- Elimination routing
- Fallback connectors

Operational flow:

```text
1. Payment attempt fails on a connector.
2. Payment service posts failure to /routing/scores/update.
3. Connector score drops.
4. If the score is low enough, elimination routing pushes it later.
5. Fallbacks keep payment attempts available.
```

### Use Case 5: Force Connector for Certification

Use:

- `SINGLE`
- Request-level fallback if needed

Recommended setup:

```text
single connector: stripe/mca_1
fallback: adyen/mca_2
```

Seeded sample:

```text
merchant_demo / profile_single / routing_single_sample
```

## Effective Usage Checklist

- Always activate an algorithm after creating or updating it.
- Always configure defaults/fallbacks for production profiles.
- Use `requestId` for volume split decisions.
- Send score updates for every connector attempt.
- Keep rule defaults configured.
- Keep rules specific and ordered from most specific to least specific.
- Keep merchant/profile/transaction type scope consistent across create, activate, decide, and score update calls.
- Use `eligibleConnectors` to enforce request-specific connector availability.
- Treat in-memory repositories as development-only storage.

## Troubleshooting

| Symptom | Likely Cause | Fix |
| --- | --- | --- |
| `No active routing algorithm found` | Algorithm was created but not activated, or wrong merchant/profile/transaction type was used. | Call activation endpoint and verify active algorithm. |
| Rule does not match | `lhs` key does not match fact key, value type mismatch, or condition too strict. | Check supported fact keys and request payload. |
| Volume split seems inconsistent | Missing or changing `requestId`. | Use a stable payment/request id. |
| Dynamic routing does not visibly change order | Scores are equal or not enough updates have been sent. | Send score updates and retry decisions. |
| Contract routing has no effect | No contract scores are loaded. | Add a contract configuration repository/API before using in production. |
| Data disappears after restart | Current adapters are in-memory. | Replace repository adapters with database/Redis implementations. |

