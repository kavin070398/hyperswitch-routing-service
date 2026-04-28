package com.mobi.routing.application;

import com.mobi.routing.api.dto.RoutingDecisionRequest;
import com.mobi.routing.api.dto.RoutingDecisionResponse;
import com.mobi.routing.domain.*;
import com.mobi.routing.dynamic.DynamicRoutingConfigService;
import com.mobi.routing.dynamic.DynamicRoutingEngine;
import com.mobi.routing.eligibility.EligibilityService;
import com.mobi.routing.engine.RoutingAlgorithmResolver;
import com.mobi.routing.engine.StaticRoutingEngine;
import com.mobi.routing.fallback.FallbackRoutingService;
import com.mobi.routing.telemetry.RoutingDecisionTraceService;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * RoutingDecisionService participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
 */
@Service
public class RoutingDecisionService {
    private final RoutingAlgorithmResolver algorithmResolver;
    private final StaticRoutingEngine staticRoutingEngine;
    private final DynamicRoutingEngine dynamicRoutingEngine;
    private final DynamicRoutingConfigService dynamicRoutingConfigService;
    private final EligibilityService eligibilityService;
    private final FallbackRoutingService fallbackRoutingService;
    private final RoutingDecisionTraceService traceService;

    /**
     * Executes the RoutingDecisionService step of the routing service flow.
     *
     */
    public RoutingDecisionService(
            RoutingAlgorithmResolver algorithmResolver,
            StaticRoutingEngine staticRoutingEngine,
            DynamicRoutingEngine dynamicRoutingEngine,
            DynamicRoutingConfigService dynamicRoutingConfigService,
            EligibilityService eligibilityService,
            FallbackRoutingService fallbackRoutingService,
            RoutingDecisionTraceService traceService
    ) {
        this.algorithmResolver = algorithmResolver;
        this.staticRoutingEngine = staticRoutingEngine;
        this.dynamicRoutingEngine = dynamicRoutingEngine;
        this.dynamicRoutingConfigService = dynamicRoutingConfigService;
        this.eligibilityService = eligibilityService;
        this.fallbackRoutingService = fallbackRoutingService;
        this.traceService = traceService;
    }

    /**
     * Executes the decide step of the routing service flow.
     *
     */
    public RoutingDecisionResponse decide(RoutingDecisionRequest request) {
        RoutingFacts facts = request.facts();
        RoutingAlgorithm algorithm = algorithmResolver
                .resolveActiveAlgorithm(request.merchantId(), request.profileId(), request.transactionType())
                .orElse(null);

        List<ConnectorChoice> staticSelection = algorithm == null
                ? fallbackRoutingService.getDefaultFallbacks(request)
                : staticRoutingEngine.evaluate(algorithm, facts);

        DynamicRoutingConfig dynamicConfig = dynamicRoutingConfigService.getConfig(request.merchantId(), request.profileId());
        List<ConnectorChoice> dynamicSelection = dynamicRoutingEngine.applyIfEnabled(staticSelection, request, facts, dynamicConfig);

        List<ConnectorChoice> eligibleSelection = eligibilityService.filter(
                dynamicSelection,
                request.merchantId(),
                request.profileId(),
                request.transactionType(),
                facts,
                request.eligibleConnectors()
        );

        List<ConnectorChoice> fallbacks = fallbackRoutingService.getDefaultFallbacks(request);
        List<ConnectorChoice> finalSelection = fallbackRoutingService.appendFallbacks(eligibleSelection, fallbacks);

        String traceId = traceService.record(request, algorithm, staticSelection, dynamicSelection, eligibleSelection, finalSelection);

        return new RoutingDecisionResponse(
                finalSelection,
                approach(algorithm),
                algorithm == null ? null : algorithm.algorithmId(),
                finalSelection.size() > eligibleSelection.size(),
                traceId,
                Map.of(
                        "staticCount", staticSelection.size(),
                        "dynamicCount", dynamicSelection.size(),
                        "eligibleCount", eligibleSelection.size(),
                        "finalCount", finalSelection.size()
                )
        );
    }

    private RoutingApproach approach(RoutingAlgorithm algorithm) {
        if (algorithm == null) {
            return RoutingApproach.DEFAULT_FALLBACK;
        }
        return switch (algorithm.type()) {
            case SINGLE -> RoutingApproach.STRAIGHT_THROUGH_ROUTING;
            case PRIORITY -> RoutingApproach.PRIORITY_ROUTING;
            case VOLUME_SPLIT -> RoutingApproach.VOLUME_BASED_ROUTING;
            case RULE_BASED -> RoutingApproach.RULE_BASED_ROUTING;
        };
    }
}
