package com.mobi.routing.api.dto;

import com.mobi.routing.domain.ConnectorChoice;
import com.mobi.routing.domain.RoutingApproach;
import java.util.List;
import java.util.Map;

/**
 * RoutingDecisionResponse participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
  * @param connectors connectors value carried by this routing model
  * @param routingApproach routingApproach value carried by this routing model
  * @param algorithmId algorithmId value carried by this routing model
  * @param fallbackApplied fallbackApplied value carried by this routing model
  * @param decisionTraceId decisionTraceId value carried by this routing model
  * @param debug debug value carried by this routing model
 */
public record RoutingDecisionResponse(
        List<ConnectorChoice> connectors,
        RoutingApproach routingApproach,
        String algorithmId,
        boolean fallbackApplied,
        String decisionTraceId,
        Map<String, Object> debug
) {
}
