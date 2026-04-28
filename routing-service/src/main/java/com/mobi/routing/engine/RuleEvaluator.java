package com.mobi.routing.engine;

import com.mobi.routing.common.RoutingException;
import com.mobi.routing.domain.*;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * RuleEvaluator participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
 */
@Component
public class RuleEvaluator {
    private final ConditionEvaluator conditionEvaluator;
    private final VolumeSplitSelector volumeSplitSelector;

    /**
     * Executes the RuleEvaluator step of the routing service flow.
     *
     */
    public RuleEvaluator(ConditionEvaluator conditionEvaluator, VolumeSplitSelector volumeSplitSelector) {
        this.conditionEvaluator = conditionEvaluator;
        this.volumeSplitSelector = volumeSplitSelector;
    }

    /**
     * Executes the evaluate step of the routing service flow.
     *
     */
    public List<ConnectorChoice> evaluate(RuleBasedRoutingAlgorithm algorithm, RoutingFacts facts) {
        if (algorithm.rules() != null) {
            for (RoutingRule rule : algorithm.rules()) {
                if (matchesAny(rule.statements(), facts)) {
                    /**
                     * Defines the materialize contract used by the routing service.
                     *
                     */
                    return materialize(rule.output());
                }
            }
        }
        /**
         * Defines the materialize contract used by the routing service.
         *
         */
        return materialize(algorithm.defaultSelection());
    }

    private boolean matchesAny(List<IfStatement> statements, RoutingFacts facts) {
        if (statements == null || statements.isEmpty()) {
            return false;
        }
        return statements.stream().anyMatch(statement -> matches(statement, facts));
    }

    private boolean matches(IfStatement statement, RoutingFacts facts) {
        boolean current = statement.conditions() == null
                || statement.conditions().stream().allMatch(condition -> conditionEvaluator.matches(condition, facts));
        if (!current) {
            return false;
        }
        return statement.nested() == null || statement.nested().isEmpty() || matchesAny(statement.nested(), facts);
    }

    /**
     * Executes the materialize step of the routing service flow.
     *
     */
    public List<ConnectorChoice> materialize(RoutingOutput output) {
        if (output == null) {
            /**
             * Defines the RoutingException contract used by the routing service.
             *
             */
            throw new RoutingException("Rule based routing requires a default selection");
        }
        return switch (output.type()) {
            case SINGLE -> List.of(output.connector());
            case PRIORITY, VOLUME_SPLIT_PRIORITY -> output.connectors();
            case VOLUME_SPLIT -> volumeSplitSelector.selectAndOrder(output.splits());
        };
    }
}
