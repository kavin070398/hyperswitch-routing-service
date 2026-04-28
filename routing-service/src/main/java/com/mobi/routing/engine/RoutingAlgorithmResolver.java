package com.mobi.routing.engine;

import com.mobi.routing.domain.RoutingAlgorithm;
import com.mobi.routing.domain.TransactionType;
import com.mobi.routing.repository.RoutingAlgorithmRepository;
import java.util.Optional;
import org.springframework.stereotype.Service;

/**
 * RoutingAlgorithmResolver participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
 */
@Service
public class RoutingAlgorithmResolver {
    private final RoutingAlgorithmRepository repository;

    /**
     * Executes the RoutingAlgorithmResolver step of the routing service flow.
     *
     */
    public RoutingAlgorithmResolver(RoutingAlgorithmRepository repository) {
        this.repository = repository;
    }

    /**
     * Executes the resolveActiveAlgorithm step of the routing service flow.
     *
     */
    public Optional<RoutingAlgorithm> resolveActiveAlgorithm(
            String merchantId,
            String profileId,
            TransactionType transactionType
    ) {
        return repository.findActive(merchantId, profileId, transactionType);
    }
}
