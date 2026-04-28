package com.mobi.routing.repository;

import com.mobi.routing.common.RoutingException;
import com.mobi.routing.domain.RoutingAlgorithm;
import com.mobi.routing.domain.TransactionType;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

/**
 * InMemoryRoutingAlgorithmRepository participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
 */
@Repository
public class InMemoryRoutingAlgorithmRepository implements RoutingAlgorithmRepository {
    private final Map<String, RoutingAlgorithm> algorithms = new ConcurrentHashMap<>();
    private final Map<String, String> activeByScope = new ConcurrentHashMap<>();

    /**
     * Executes the save step of the routing service flow.
     *
     */
    @Override
    public RoutingAlgorithm save(RoutingAlgorithm algorithm) {
        algorithms.put(algorithm.algorithmId(), algorithm);
        return algorithm;
    }

    /**
     * Executes the findById step of the routing service flow.
     *
     */
    @Override
    public Optional<RoutingAlgorithm> findById(String algorithmId) {
        return Optional.ofNullable(algorithms.get(algorithmId));
    }

    /**
     * Executes the findActive step of the routing service flow.
     *
     */
    @Override
    public Optional<RoutingAlgorithm> findActive(String merchantId, String profileId, TransactionType transactionType) {
        return Optional.ofNullable(activeByScope.get(key(merchantId, profileId, transactionType)))
                .flatMap(this::findById);
    }

    /**
     * Executes the activate step of the routing service flow.
     *
     */
    @Override
    public void activate(String algorithmId) {
        RoutingAlgorithm algorithm = findById(algorithmId)
                .orElseThrow(() -> new RoutingException("Routing algorithm not found: " + algorithmId));
        activeByScope.put(key(algorithm.merchantId(), algorithm.profileId(), algorithm.transactionType()), algorithmId);
    }

    private String key(String merchantId, String profileId, TransactionType transactionType) {
        return merchantId + "|" + profileId + "|" + transactionType;
    }
}
