package com.mobi.routing.application;

import com.mobi.routing.api.dto.RoutingAlgorithmRequest;
import com.mobi.routing.common.RoutingException;
import com.mobi.routing.domain.*;
import com.mobi.routing.repository.DefaultRoutingConfigRepository;
import com.mobi.routing.repository.RoutingAlgorithmRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

/**
 * RoutingConfigService participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
 */
@Service
public class RoutingConfigService {
    private final RoutingAlgorithmRepository algorithmRepository;
    private final DefaultRoutingConfigRepository defaultRepository;

    /**
     * Executes the RoutingConfigService step of the routing service flow.
     *
     */
    public RoutingConfigService(
            RoutingAlgorithmRepository algorithmRepository,
            DefaultRoutingConfigRepository defaultRepository
    ) {
        this.algorithmRepository = algorithmRepository;
        this.defaultRepository = defaultRepository;
    }

    /**
     * Executes the upsertAlgorithm step of the routing service flow.
     *
     */
    public RoutingAlgorithm upsertAlgorithm(RoutingAlgorithmRequest request) {
        String id = request.algorithmId() == null || request.algorithmId().isBlank()
                ? "routing_" + UUID.randomUUID().toString().replace("-", "")
                : request.algorithmId();

        RoutingAlgorithm algorithm = switch (request.type()) {
            case SINGLE -> new SingleRoutingAlgorithm(id, request.merchantId(), request.profileId(), request.transactionType(), request.connector());
            case PRIORITY -> new PriorityRoutingAlgorithm(id, request.merchantId(), request.profileId(), request.transactionType(), request.connectors());
            case VOLUME_SPLIT -> new VolumeSplitRoutingAlgorithm(id, request.merchantId(), request.profileId(), request.transactionType(), request.splits());
            case RULE_BASED -> new RuleBasedRoutingAlgorithm(id, request.merchantId(), request.profileId(), request.transactionType(), request.rules(), request.defaultSelection());
        };

        return algorithmRepository.save(algorithm);
    }

    /**
     * Executes the activate step of the routing service flow.
     *
     */
    public RoutingAlgorithm activate(String algorithmId) {
        algorithmRepository.activate(algorithmId);
        return algorithmRepository.findById(algorithmId)
                .orElseThrow(() -> new RoutingException("Routing algorithm not found: " + algorithmId));
    }

    /**
     * Executes the getActive step of the routing service flow.
     *
     */
    public RoutingAlgorithm getActive(String merchantId, String profileId, TransactionType transactionType) {
        return algorithmRepository.findActive(merchantId, profileId, transactionType)
                .orElseThrow(() -> new RoutingException("No active routing algorithm found"));
    }

    /**
     * Executes the updateDefaults step of the routing service flow.
     *
     */
    public List<ConnectorChoice> updateDefaults(String profileId, TransactionType transactionType, List<ConnectorChoice> connectors) {
        return defaultRepository.saveDefaultFallbacks(profileId, transactionType, connectors);
    }
}
