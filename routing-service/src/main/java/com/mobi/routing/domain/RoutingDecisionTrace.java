package com.mobi.routing.domain;

import java.time.Instant;
import java.util.List;

/**
 * RoutingDecisionTrace participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
  * @param traceId traceId value carried by this routing model
  * @param requestId requestId value carried by this routing model
  * @param merchantId merchantId value carried by this routing model
  * @param profileId profileId value carried by this routing model
  * @param transactionType transactionType value carried by this routing model
  * @param algorithmId algorithmId value carried by this routing model
  * @param staticSelection staticSelection value carried by this routing model
  * @param dynamicSelection dynamicSelection value carried by this routing model
  * @param eligibleSelection eligibleSelection value carried by this routing model
  * @param finalSelection finalSelection value carried by this routing model
  * @param createdAt createdAt value carried by this routing model
 */
public record RoutingDecisionTrace(
        String traceId,
        String requestId,
        String merchantId,
        String profileId,
        TransactionType transactionType,
        String algorithmId,
        List<ConnectorChoice> staticSelection,
        List<ConnectorChoice> dynamicSelection,
        List<ConnectorChoice> eligibleSelection,
        List<ConnectorChoice> finalSelection,
        Instant createdAt
) {
}
