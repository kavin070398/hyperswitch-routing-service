package com.mobi.routing.engine;

import com.mobi.routing.domain.*;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * StaticRoutingEngine participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
 */
@Service
public class StaticRoutingEngine {
    private final RuleEvaluator ruleEvaluator;
    private final VolumeSplitSelector volumeSplitSelector;

    /**
     * Executes the StaticRoutingEngine step of the routing service flow.
     *
     */
    public StaticRoutingEngine(RuleEvaluator ruleEvaluator, VolumeSplitSelector volumeSplitSelector) {
        this.ruleEvaluator = ruleEvaluator;
        this.volumeSplitSelector = volumeSplitSelector;
    }

    /**
     * Executes the evaluate step of the routing service flow.
     *
     */
    public List<ConnectorChoice> evaluate(RoutingAlgorithm algorithm, RoutingFacts facts) {
        return switch (algorithm) {
            case SingleRoutingAlgorithm single -> List.of(single.connector());
            case PriorityRoutingAlgorithm priority -> priority.connectors();
            case VolumeSplitRoutingAlgorithm volumeSplit -> volumeSplitSelector.selectAndOrder(volumeSplit.splits());
            case RuleBasedRoutingAlgorithm ruleBased -> ruleEvaluator.evaluate(ruleBased, facts);
        };
    }
}
