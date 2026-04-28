package com.mobi.routing.telemetry;

import com.mobi.routing.api.dto.RoutingDecisionRequest;
import com.mobi.routing.domain.*;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

/**
 * RoutingDecisionTraceService participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
 */
@Service
public class RoutingDecisionTraceService {
    private final Map<String, RoutingDecisionTrace> traces = new ConcurrentHashMap<>();

    /**
     * Executes the record step of the routing service flow.
     *
     */
    public String record(
            RoutingDecisionRequest request,
            RoutingAlgorithm algorithm,
            List<ConnectorChoice> staticSelection,
            List<ConnectorChoice> dynamicSelection,
            List<ConnectorChoice> eligibleSelection,
            List<ConnectorChoice> finalSelection
    ) {
        String traceId = "rt_" + UUID.randomUUID().toString().replace("-", "");
        traces.put(traceId, new RoutingDecisionTrace(
                traceId,
                request.requestId(),
                request.merchantId(),
                request.profileId(),
                request.transactionType(),
                algorithm == null ? null : algorithm.algorithmId(),
                staticSelection,
                dynamicSelection,
                eligibleSelection,
                finalSelection,
                Instant.now()
        ));
        return traceId;
    }
}
