package com.mobi.routing.dynamic;

import com.mobi.routing.api.dto.RoutingDecisionRequest;
import com.mobi.routing.domain.*;
import java.util.List;

/**
 * DynamicRoutingStrategy participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
 */
public interface DynamicRoutingStrategy {
    /**
     * Defines the supports contract used by the routing service.
     *
     */
    boolean supports(DynamicRoutingConfig config);

    List<ConnectorChoice> reorder(
            List<ConnectorChoice> connectors,
            RoutingDecisionRequest request,
            RoutingFacts facts,
            DynamicRoutingConfig config
    );
}
