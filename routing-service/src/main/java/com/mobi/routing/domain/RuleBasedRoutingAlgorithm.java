package com.mobi.routing.domain;

import java.util.List;

/**
 * RuleBasedRoutingAlgorithm participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
  * @param algorithmId algorithmId value carried by this routing model
  * @param merchantId merchantId value carried by this routing model
  * @param profileId profileId value carried by this routing model
  * @param transactionType transactionType value carried by this routing model
  * @param rules rules value carried by this routing model
  * @param defaultSelection defaultSelection value carried by this routing model
 */
public record RuleBasedRoutingAlgorithm(
        String algorithmId,
        String merchantId,
        String profileId,
        TransactionType transactionType,
        List<RoutingRule> rules,
        RoutingOutput defaultSelection
) implements RoutingAlgorithm {
    /**
     * Executes the type step of the routing service flow.
     *
     */
    @Override
    public AlgorithmType type() {
        return AlgorithmType.RULE_BASED;
    }
}
