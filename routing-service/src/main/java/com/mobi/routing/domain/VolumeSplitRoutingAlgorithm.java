package com.mobi.routing.domain;

import java.util.List;

/**
 * VolumeSplitRoutingAlgorithm participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
  * @param algorithmId algorithmId value carried by this routing model
  * @param merchantId merchantId value carried by this routing model
  * @param profileId profileId value carried by this routing model
  * @param transactionType transactionType value carried by this routing model
  * @param splits splits value carried by this routing model
 */
public record VolumeSplitRoutingAlgorithm(
        String algorithmId,
        String merchantId,
        String profileId,
        TransactionType transactionType,
        List<ConnectorVolumeSplit> splits
) implements RoutingAlgorithm {
    /**
     * Executes the type step of the routing service flow.
     *
     */
    @Override
    public AlgorithmType type() {
        return AlgorithmType.VOLUME_SPLIT;
    }
}
