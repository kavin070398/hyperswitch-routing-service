package com.mobi.routing.dynamic;

import com.mobi.routing.api.dto.RoutingDecisionRequest;
import com.mobi.routing.domain.*;
import com.mobi.routing.repository.RoutingScoreRepository;
import java.util.Comparator;
import java.util.List;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * SuccessRateRoutingStrategy participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
 */
@Order(10)
@Component
public class SuccessRateRoutingStrategy implements DynamicRoutingStrategy {
    private final RoutingScoreRepository scoreRepository;

    /**
     * Executes the SuccessRateRoutingStrategy step of the routing service flow.
     *
     */
    public SuccessRateRoutingStrategy(RoutingScoreRepository scoreRepository) {
        this.scoreRepository = scoreRepository;
    }

    /**
     * Executes the supports step of the routing service flow.
     *
     */
    @Override
    public boolean supports(DynamicRoutingConfig config) {
        return config.successRateEnabled();
    }

    /**
     * Executes the reorder step of the routing service flow.
     *
     */
    @Override
    public List<ConnectorChoice> reorder(
            List<ConnectorChoice> connectors,
            RoutingDecisionRequest request,
            RoutingFacts facts,
            DynamicRoutingConfig config
    ) {
        return connectors.stream()
                .sorted(Comparator.comparingDouble((ConnectorChoice c) ->
                        scoreRepository.successScore(request.profileId(), c.label())).reversed())
                .toList();
    }
}
