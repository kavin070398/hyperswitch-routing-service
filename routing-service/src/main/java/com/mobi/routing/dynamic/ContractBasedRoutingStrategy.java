package com.mobi.routing.dynamic;

import com.mobi.routing.api.dto.RoutingDecisionRequest;
import com.mobi.routing.domain.*;
import com.mobi.routing.repository.RoutingScoreRepository;
import java.util.Comparator;
import java.util.List;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * ContractBasedRoutingStrategy participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
 */
@Order(30)
@Component
public class ContractBasedRoutingStrategy implements DynamicRoutingStrategy {
    private final RoutingScoreRepository scoreRepository;

    /**
     * Executes the ContractBasedRoutingStrategy step of the routing service flow.
     *
     */
    public ContractBasedRoutingStrategy(RoutingScoreRepository scoreRepository) {
        this.scoreRepository = scoreRepository;
    }

    /**
     * Executes the supports step of the routing service flow.
     *
     */
    @Override
    public boolean supports(DynamicRoutingConfig config) {
        return config.contractEnabled();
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
        List<ConnectorChoice> contracted = connectors.stream()
                .filter(choice -> scoreRepository.hasContract(request.profileId(), choice.label()))
                .sorted(Comparator.comparingDouble((ConnectorChoice c) ->
                        scoreRepository.contractScore(request.profileId(), c.label())).reversed())
                .toList();
        List<ConnectorChoice> others = connectors.stream()
                .filter(choice -> !scoreRepository.hasContract(request.profileId(), choice.label()))
                .toList();
        return java.util.stream.Stream.concat(contracted.stream(), others.stream()).toList();
    }
}
