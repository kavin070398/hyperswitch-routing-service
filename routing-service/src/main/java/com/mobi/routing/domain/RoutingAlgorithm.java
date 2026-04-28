package com.mobi.routing.domain;

/**
 * RoutingAlgorithm participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
 */
public sealed interface RoutingAlgorithm
        permits SingleRoutingAlgorithm, PriorityRoutingAlgorithm, VolumeSplitRoutingAlgorithm, RuleBasedRoutingAlgorithm {
    /**
     * Defines the algorithmId contract used by the routing service.
     *
     */
    String algorithmId();

    /**
     * Defines the merchantId contract used by the routing service.
     *
     */
    String merchantId();

    /**
     * Defines the profileId contract used by the routing service.
     *
     */
    String profileId();

    /**
     * Defines the transactionType contract used by the routing service.
     *
     */
    TransactionType transactionType();

    /**
     * Defines the type contract used by the routing service.
     *
     */
    AlgorithmType type();
}
