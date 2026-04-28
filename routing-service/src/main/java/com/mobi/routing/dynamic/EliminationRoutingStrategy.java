package com.mobi.routing.dynamic;

import com.mobi.routing.api.dto.RoutingDecisionRequest;
import com.mobi.routing.domain.*;
import com.mobi.routing.repository.RoutingScoreRepository;
import java.util.Comparator;
import java.util.List;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * EliminationRoutingStrategy participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
 */
@Order(20)
@Component
public class EliminationRoutingStrategy implements DynamicRoutingStrategy {
    private final RoutingScoreRepository scoreRepository;

    /**
     * Executes the EliminationRoutingStrategy step of the routing service flow.
     *
     */
    public EliminationRoutingStrategy(RoutingScoreRepository scoreRepository) {
        this.scoreRepository = scoreRepository;
    }

    /**
     * Executes the supports step of the routing service flow.
     *
     */
    @Override
    public boolean supports(DynamicRoutingConfig config) {
        return config.eliminationEnabled();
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
                .sorted(Comparator.comparing(choice -> scoreRepository.isEliminated(request.profileId(), choice.label())))
                .toList();
    }
}
