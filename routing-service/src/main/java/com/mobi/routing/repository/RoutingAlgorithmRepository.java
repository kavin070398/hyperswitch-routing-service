package com.mobi.routing.repository;

import com.mobi.routing.domain.RoutingAlgorithm;
import com.mobi.routing.domain.TransactionType;
import java.util.Optional;

/**
 * RoutingAlgorithmRepository participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
 */
public interface RoutingAlgorithmRepository {
    /**
     * Defines the save contract used by the routing service.
     *
     */
    RoutingAlgorithm save(RoutingAlgorithm algorithm);

    /**
     * Defines the findById contract used by the routing service.
     *
     */
    Optional<RoutingAlgorithm> findById(String algorithmId);

    /**
     * Defines the findActive contract used by the routing service.
     *
     */
    Optional<RoutingAlgorithm> findActive(String merchantId, String profileId, TransactionType transactionType);

    /**
     * Defines the activate contract used by the routing service.
     *
     */
    void activate(String algorithmId);
}
