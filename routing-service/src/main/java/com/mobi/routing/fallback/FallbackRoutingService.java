package com.mobi.routing.fallback;

import com.mobi.routing.api.dto.RoutingDecisionRequest;
import com.mobi.routing.domain.ConnectorChoice;
import com.mobi.routing.repository.DefaultRoutingConfigRepository;
import java.util.LinkedHashSet;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * FallbackRoutingService participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
 */
@Service
public class FallbackRoutingService {
    private final DefaultRoutingConfigRepository repository;

    /**
     * Executes the FallbackRoutingService step of the routing service flow.
     *
     */
    public FallbackRoutingService(DefaultRoutingConfigRepository repository) {
        this.repository = repository;
    }

    /**
     * Executes the getDefaultFallbacks step of the routing service flow.
     *
     */
    public List<ConnectorChoice> getDefaultFallbacks(RoutingDecisionRequest request) {
        List<ConnectorChoice> requestFallbacks = request.fallbackConnectors();
        if (requestFallbacks != null && !requestFallbacks.isEmpty()) {
            return requestFallbacks;
        }
        return repository.findDefaultFallbacks(request.profileId(), request.transactionType());
    }

    /**
     * Executes the appendFallbacks step of the routing service flow.
     *
     */
    public List<ConnectorChoice> appendFallbacks(List<ConnectorChoice> selected, List<ConnectorChoice> fallback) {
        LinkedHashSet<ConnectorChoice> ordered = new LinkedHashSet<>();
        if (selected != null) {
            ordered.addAll(selected);
        }
        if (fallback != null) {
            ordered.addAll(fallback);
        }
        return List.copyOf(ordered);
    }
}
