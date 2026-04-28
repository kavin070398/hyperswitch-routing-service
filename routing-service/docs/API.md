# API Guide

## Seeded Sample Data

The local application inserts sample routing data on startup because the default repositories are in-memory adapters.

| Merchant | Profile | Algorithm | Scenario |
| --- | --- | --- | --- |
| `merchant_demo` | `profile_priority` | `routing_priority_sample` | Priority routing with seeded dynamic scores. |
| `merchant_demo` | `profile_single` | `routing_single_sample` | Single connector routing plus fallback append. |
| `merchant_demo` | `profile_volume` | `routing_volume_sample` | Deterministic weighted routing across 60/30/10 splits. |
| `merchant_demo` | `profile_rule` | `routing_rule_sample` | Rule-based routing for high-value US Visa payments plus default path. |

The sample connectors are `stripe/mca_1`, `adyen/mca_2`, and `checkout/mca_3`. The in-memory MCA adapter treats these merchant connector accounts as active.

## Decide Routing

`POST /routing/decide`

Returns ordered connector choices.

Required fields:

- `merchantId`
- `profileId`
- `transactionType`
- `facts`

Optional fields:

- `eligibleConnectors`
- `fallbackConnectors`
- `requestId`

## Create or Update Algorithm

`POST /routing/algorithms`

Supported `type` values:

- `SINGLE`
- `PRIORITY`
- `VOLUME_SPLIT`
- `RULE_BASED`

## Activate Algorithm

`POST /routing/algorithms/{algorithmId}/activate`

Activates an algorithm for its merchant/profile/transaction type scope.

## Get Active Algorithm

`GET /routing/algorithms/active?merchantId=...&profileId=...&transactionType=PAYMENT`

## Update Defaults

`PUT /routing/defaults?profileId=...&transactionType=PAYMENT`

The body is a connector list.

## Update Scores

`POST /routing/scores/update`

Used by the payment execution service after an attempt finishes.

Supported success-like statuses:

- `AUTHORIZED`
- `CHARGED`
- `SUCCESS`

Supported failure-like statuses:

- `FAILED`
- `AUTHENTICATION_FAILED`
