package com.mobi.routing.dynamic;

import com.mobi.routing.api.dto.RoutingDecisionRequest;
import com.mobi.routing.domain.*;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * DynamicRoutingEngine participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
 */
@Service
public class DynamicRoutingEngine {
    private final List<DynamicRoutingStrategy> strategies;

    /**
     * Executes the DynamicRoutingEngine step of the routing service flow.
     *
     */
    public DynamicRoutingEngine(List<DynamicRoutingStrategy> strategies) {
        this.strategies = strategies;
    }

    /**
     * Executes the applyIfEnabled step of the routing service flow.
     *
     */
    public List<ConnectorChoice> applyIfEnabled(
            List<ConnectorChoice> connectors,
            RoutingDecisionRequest request,
            RoutingFacts facts,
            DynamicRoutingConfig config
    ) {
        List<ConnectorChoice> ordered = connectors;
        for (DynamicRoutingStrategy strategy : strategies) {
            if (strategy.supports(config)) {
                ordered = strategy.reorder(ordered, request, facts, config);
            }
        }
        return ordered;
    }
}
