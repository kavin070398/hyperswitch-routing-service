package com.mobi.routing.domain;

/**
 * SingleRoutingAlgorithm participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
  * @param algorithmId algorithmId value carried by this routing model
  * @param merchantId merchantId value carried by this routing model
  * @param profileId profileId value carried by this routing model
  * @param transactionType transactionType value carried by this routing model
  * @param connector connector value carried by this routing model
 */
public record SingleRoutingAlgorithm(String algorithmId, String merchantId, String profileId,
                                     TransactionType transactionType,
                                     ConnectorChoice connector) implements RoutingAlgorithm {
    /**
     * Executes the type step of the routing service flow.
     *
     */
    @Override
    public AlgorithmType type() {
        return AlgorithmType.SINGLE;
    }
}
