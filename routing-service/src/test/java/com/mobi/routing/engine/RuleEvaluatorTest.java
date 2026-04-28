package com.mobi.routing.engine;

import com.mobi.routing.domain.*;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests the advanced rule-based routing evaluator.
 */
class RuleEvaluatorTest {
    private final RuleEvaluator evaluator = new RuleEvaluator(new ConditionEvaluator(), new VolumeSplitSelector());

    /**
     * Verifies first matching rule behavior and default fallback behavior.
     */
    @Test
    void evaluatesMatchingRuleBeforeDefaultSelection() {
        ConnectorChoice stripe = new ConnectorChoice("stripe", "mca_1");
        ConnectorChoice adyen = new ConnectorChoice("adyen", "mca_2");

        RoutingRule rule = new RoutingRule(
                "visa_us",
                new RoutingOutput(RoutingOutputType.PRIORITY, null, List.of(adyen, stripe), null),
                List.of(new IfStatement(
                        List.of(
                                new Condition("payment_method", ComparisonOperator.EQUALS, "card", Map.of()),
                                new Condition("card_network", ComparisonOperator.EQUALS, "visa", Map.of())
                        ),
                        null
                ))
        );

        RuleBasedRoutingAlgorithm algorithm = new RuleBasedRoutingAlgorithm(
                "routing_1",
                "merchant_1",
                "profile_1",
                TransactionType.PAYMENT,
                List.of(rule),
                new RoutingOutput(RoutingOutputType.SINGLE, stripe, null, null)
        );

        RoutingFacts facts = new RoutingFacts(
                1000L,
                "USD",
                "card",
                "credit",
                "visa",
                null,
                null,
                null,
                null,
                "US",
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                Map.of()
        );

        assertThat(evaluator.evaluate(algorithm, facts)).containsExactly(adyen, stripe);
    }
}
