# Routing Service

Production-grade Spring Boot routing service that migrates the Hyperswitch routing engine into a focused Java application.

The service owns connector ordering only. Payment execution, connector API calls, refunds, mandates, and webhook state remain outside this service. Callers request an ordered connector list, attempt payment execution, then report the final attempt result back through the score update API.

## Feature Coverage

The implementation mirrors the business routing flow extracted from Hyperswitch:

```text
Routing request
 -> normalize routing facts
 -> load active routing algorithm for merchant/profile/transaction type
 -> evaluate static routing algorithm
 -> apply dynamic routing strategies
 -> filter by connector eligibility, active MCA, and capability graph
 -> append fallback connectors without duplicates
 -> return ordered connector list with decision trace
```

Implemented routing capabilities:

- Static routing: single connector, priority list, volume split, and rule-based routing.
- Advanced rule model: nested if-statements, comparison operators, metadata-driven facts, and default output.
- Dynamic routing: success-rate ordering, elimination ordering, and contract-based ordering.
- Eligibility filtering: request eligible list, active merchant connector account, and connector capability graph hook.
- Fallback strategy: default/profile fallback plus de-duplicated append semantics.
- Score update loop: post-payment result updates success and elimination scores.
- Traceability: every decision records static, dynamic, eligible, and final connector lists.

## Technology

- Java 21
- Spring Boot 4.0.6
- Maven
- Spring MVC
- Bean Validation
- Caffeine cache
- Actuator

## Project Structure

```text
src/main/java/com/mobi/routing
  api             REST controllers
  api/dto         Request and response DTOs
  application     Use-case orchestration services
  common          Exceptions and error response handling
  domain          Routing facts, algorithms, rules, connector choices, traces
  dynamic         Dynamic routing strategy chain
  eligibility     Active MCA and capability filtering
  engine          Static routing, rule evaluation, condition evaluation, volume split
  fallback        Fallback connector handling
  repository      Repository ports and in-memory adapters
  telemetry       Routing decision trace capture
```

Every package includes `package-info.java`, and public classes, interfaces, and methods are documented with JavaDoc.

## Setup

Prerequisites:

- JDK 21+
- Maven 3.9+

Build and test:

```bash
mvn test
```

Run locally:

```bash
mvn spring-boot:run
```

Health check:

```bash
curl http://localhost:8090/actuator/health
```

## Persistence and Sample Data

The current project uses repository interfaces with in-memory adapters. Data is stored in Java process memory, not in a database. The configured Caffeine cache is available for cache-backed adapters and hot-path optimization, but it is not the source of truth in this implementation.

Current storage:

- Routing algorithms: in-memory map through `RoutingAlgorithmRepository`.
- Active algorithm pointers: in-memory map keyed by merchant, profile, and transaction type.
- Fallback/default connectors: in-memory map through `DefaultRoutingConfigRepository`.
- Merchant connector account activity: in-memory set through `MerchantConnectorAccountRepository`.
- Connector capability checks: in-memory adapter hook through `ConnectorCapabilityRepository`.
- Dynamic routing scores and eliminations: in-memory map through `RoutingScoreRepository`.

The service inserts deterministic sample data on startup through `SampleDataInitializer`. Because the repositories are in-memory, changes made through APIs are lost when the application stops and the startup data is loaded again on the next run.

Seeded merchant: `merchant_demo`

| Profile | Algorithm | Purpose |
| --- | --- | --- |
| `profile_priority` | `routing_priority_sample` | Priority order: `stripe`, `adyen`, `checkout`; seeded scores allow dynamic success-rate reordering. |
| `profile_single` | `routing_single_sample` | Single connector selection with fallback append behavior. |
| `profile_volume` | `routing_volume_sample` | Volume split: `stripe` 60%, `adyen` 30%, `checkout` 10%. |
| `profile_rule` | `routing_rule_sample` | Rule match for high-value US Visa card payments, otherwise default routing. |

For production, keep the repository interfaces and replace the in-memory adapters with Postgres or Redis-backed adapters. A common deployment split is durable algorithm/config storage in Postgres, active-score windows in Redis, and local Caffeine for short-lived read-through caching.

## API Usage

### 1. Create a Routing Algorithm

```bash
curl -X POST http://localhost:8090/routing/algorithms \
  -H "content-type: application/json" \
  -d '{
    "algorithmId":"AL001",
    "merchantId": "merchant_123",
    "profileId": "profile_abc",
    "transactionType": "PAYMENT",
    "type": "PRIORITY",
    "connectors": [
      {"connector": "stripe", "merchantConnectorAccountId": "mca_1"},
      {"connector": "adyen", "merchantConnectorAccountId": "mca_2"}
    ]
  }'
```

The response contains the generated `algorithmId`.

### 2. Activate the Algorithm

```bash
curl -X POST http://localhost:8090/routing/algorithms/{algorithmId}/activate
```

Activation is scoped by merchant, profile, and transaction type.

### 3. Configure Fallbacks

```bash
curl -X PUT "http://localhost:8090/routing/defaults?profileId=profile_abc&transactionType=PAYMENT" \
  -H "content-type: application/json" \
  -d '[
    {"connector": "stripe", "merchantConnectorAccountId": "mca_1"},
    {"connector": "adyen", "merchantConnectorAccountId": "mca_2"}
  ]'
```

### 4. Decide Connector Order

```bash
curl -X POST http://localhost:8090/routing/decide \
  -H "content-type: application/json" \
  -d '{
    "merchantId": "merchant_123",
    "profileId": "profile_abc",
    "transactionType": "PAYMENT",
    "facts": {
      "amount": 10000,
      "currency": "USD",
      "paymentMethod": "card",
      "paymentMethodType": "credit",
      "cardNetwork": "visa",
      "billingCountry": "US",
      "metadata": {}
    }
  }'
```

Response:

```json
{
  "connectors": [
    {"connector": "stripe", "merchantConnectorAccountId": "mca_1"},
    {"connector": "adyen", "merchantConnectorAccountId": "mca_2"}
  ],
  "routingApproach": "PRIORITY_ROUTING",
  "algorithmId": "routing_xxx",
  "fallbackApplied": false,
  "decisionTraceId": "rt_xxx",
  "debug": {
    "staticCount": 2,
    "dynamicCount": 2,
    "eligibleCount": 2,
    "finalCount": 2
  }
}
```

### 5. Update Scores After Payment Attempt

```bash
curl -X POST http://localhost:8090/routing/scores/update \
  -H "content-type: application/json" \
  -d '{
    "merchantId": "merchant_123",
    "profileId": "profile_abc",
    "paymentId": "pay_123",
    "connector": "stripe",
    "merchantConnectorAccountId": "mca_1",
    "status": "AUTHORIZED"
  }'
```

## Routing Scenario Test Matrix

Start the service first:

```bash
mvn spring-boot:run
```

Use the seeded request body below as a baseline and change only the `profileId`, facts, or eligibility fields per scenario.

### 1. Priority Routing

```bash
curl -X POST http://localhost:8090/routing/decide \
  -H "content-type: application/json" \
  -d '{
    "merchantId": "merchant_demo",
    "profileId": "profile_priority",
    "transactionType": "PAYMENT",
    "facts": {
      "amount": 10000,
      "currency": "USD",
      "paymentMethod": "card",
      "paymentMethodType": "credit",
      "cardNetwork": "visa",
      "billingCountry": "US",
      "metadata": {}
    }
  }'
```

Expected: ordered connectors are returned from the priority algorithm, then dynamic routing may reorder them using seeded success/failure scores.

### 2. Single Connector Routing

```bash
curl -X POST http://localhost:8090/routing/decide \
  -H "content-type: application/json" \
  -d '{
    "merchantId": "merchant_demo",
    "profileId": "profile_single",
    "transactionType": "PAYMENT",
    "facts": {
      "amount": 2500,
      "currency": "USD",
      "paymentMethod": "card",
      "metadata": {}
    }
  }'
```

Expected: `stripe` is selected first and configured fallback connectors are appended without duplicates.

### 3. Volume Split Routing

```bash
curl -X POST http://localhost:8090/routing/decide \
  -H "content-type: application/json" \
  -d '{
    "merchantId": "merchant_demo",
    "profileId": "profile_volume",
    "transactionType": "PAYMENT",
    "requestId": "volume-test-001",
    "facts": {
      "amount": 4000,
      "currency": "USD",
      "paymentMethod": "card",
      "metadata": {}
    }
  }'
```

Expected: the first connector is selected by deterministic weighted routing from `requestId`; change `requestId` repeatedly to test the 60/30/10 distribution.

### 4. Rule Match: High-Value US Visa

```bash
curl -X POST http://localhost:8090/routing/decide \
  -H "content-type: application/json" \
  -d '{
    "merchantId": "merchant_demo",
    "profileId": "profile_rule",
    "transactionType": "PAYMENT",
    "facts": {
      "amount": 15000,
      "currency": "USD",
      "paymentMethod": "card",
      "paymentMethodType": "credit",
      "cardNetwork": "visa",
      "billingCountry": "US",
      "metadata": {}
    }
  }'
```

Expected: the `visa_us_high_value` rule matches and returns `adyen`, `stripe`, then `checkout`, subject to dynamic routing and eligibility filters.

### 5. Rule Default Path

```bash
curl -X POST http://localhost:8090/routing/decide \
  -H "content-type: application/json" \
  -d '{
    "merchantId": "merchant_demo",
    "profileId": "profile_rule",
    "transactionType": "PAYMENT",
    "facts": {
      "amount": 500,
      "currency": "USD",
      "paymentMethod": "card",
      "paymentMethodType": "credit",
      "cardNetwork": "mastercard",
      "billingCountry": "GB",
      "metadata": {}
    }
  }'
```

Expected: the rule condition does not match, so the default selection returns `stripe` and `checkout`, followed by fallback append behavior.

### 6. Eligibility Filtering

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

Expected: static/dynamic candidates are filtered to `adyen` before fallback connectors are appended. The in-memory MCA adapter treats `mca_1`, `mca_2`, and `mca_3` as active.

### 7. Request-Level Fallback

```bash
curl -X POST http://localhost:8090/routing/decide \
  -H "content-type: application/json" \
  -d '{
    "merchantId": "merchant_demo",
    "profileId": "profile_single",
    "transactionType": "PAYMENT",
    "fallbackConnectors": [
      {"connector": "adyen", "merchantConnectorAccountId": "mca_2"},
      {"connector": "checkout", "merchantConnectorAccountId": "mca_3"}
    ],
    "facts": {
      "amount": 7000,
      "currency": "USD",
      "paymentMethod": "card",
      "metadata": {}
    }
  }'
```

Expected: request-level fallback connectors override configured defaults and are appended without duplicating the selected connector.

### 8. Score Update and Dynamic Routing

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

Expected: the score repository records the attempt in memory. Subsequent decisions for the same merchant/profile can use the updated score in dynamic ordering.

### 9. Inspect Active Algorithm

```bash
curl "http://localhost:8090/routing/algorithms/active?merchantId=merchant_demo&profileId=profile_rule&transactionType=PAYMENT"
```

Expected: returns `routing_rule_sample`.

## Automated Tests

Run all routing tests:

```bash
mvn test
```

Current automated coverage includes:

- Rule condition evaluation and default routing.
- Volume split deterministic selection and validation.
- Fallback append and de-duplication behavior.
- End-to-end decision flow with static routing, dynamic routing, eligibility filtering, and response generation.

## Rule-Based Routing Example

```json
{
  "merchantId": "merchant_123",
  "profileId": "profile_abc",
  "transactionType": "PAYMENT",
  "type": "RULE_BASED",
  "rules": [
    {
      "name": "visa_us_high_value",
      "output": {
        "type": "PRIORITY",
        "connectors": [
          {"connector": "adyen", "merchantConnectorAccountId": "mca_2"},
          {"connector": "stripe", "merchantConnectorAccountId": "mca_1"}
        ]
      },
      "statements": [
        {
          "conditions": [
            {"lhs": "payment_method", "operator": "EQUALS", "value": "card"},
            {"lhs": "card_network", "operator": "EQUALS", "value": "visa"},
            {"lhs": "billing_country", "operator": "EQUALS", "value": "US"},
            {"lhs": "amount", "operator": "GREATER_THAN_OR_EQUALS", "value": 10000}
          ]
        }
      ]
    }
  ],
  "defaultSelection": {
    "type": "PRIORITY",
    "connectors": [
      {"connector": "stripe", "merchantConnectorAccountId": "mca_1"}
    ]
  }
}
```

## Production Adaptation

The repository layer is currently implemented with in-memory adapters so the service runs immediately. For production, replace the repository interfaces with Postgres/Redis-backed implementations:

- `RoutingAlgorithmRepository`
- `DefaultRoutingConfigRepository`
- `MerchantConnectorAccountRepository`
- `ConnectorCapabilityRepository`
- `RoutingScoreRepository`

The application and domain layers do not need to change when persistence is swapped.

## Documentation

Additional documentation:

- [Architecture](docs/ARCHITECTURE.md)
- [Business Logic Parity](docs/BUSINESS_LOGIC_PARITY.md)
- [API Guide](docs/API.md)
- [Routing Feature Usage Guide](docs/ROUTING_FEATURE_USAGE.md)
- [Operations](docs/OPERATIONS.md)
