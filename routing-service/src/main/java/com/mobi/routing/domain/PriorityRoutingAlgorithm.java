package com.mobi.routing.domain;

import java.util.List;

/**
 * PriorityRoutingAlgorithm participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
  * @param algorithmId algorithmId value carried by this routing model
  * @param merchantId merchantId value carried by this routing model
  * @param profileId profileId value carried by this routing model
  * @param transactionType transactionType value carried by this routing model
  * @param connectors connectors value carried by this routing model
 */
public record PriorityRoutingAlgorithm(
        String algorithmId,
        String merchantId,
        String profileId,
        TransactionType transactionType,
        List<ConnectorChoice> connectors) implements RoutingAlgorithm {
    /**
     * Executes the type step of the routing service flow.
     *
     */
    @Override
    public AlgorithmType type() {
        return AlgorithmType.PRIORITY;
    }
}
