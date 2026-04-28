package com.mobi.routing.application;

import com.mobi.routing.api.dto.RoutingAlgorithmRequest;
import com.mobi.routing.api.dto.RoutingScoreUpdateRequest;
import com.mobi.routing.domain.*;
import java.util.List;
import java.util.Map;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * SampleDataInitializer loads deterministic development data for manual API testing.
 *
 * <p>The application currently uses in-memory repositories, so this data is inserted on every
 * application startup and is lost when the process stops. Production deployments should replace
 * the repository adapters with durable database/cache-backed implementations.</p>
 */
@Component
public class SampleDataInitializer implements CommandLineRunner {
    private final RoutingConfigService routingConfigService;
    private final RoutingScoreService routingScoreService;

    /**
     * Executes the SampleDataInitializer step of the routing service flow.
     *
     * @param routingConfigService routingConfigService value carried by this routing component
     * @param routingScoreService routingScoreService value carried by this routing component
     */
    public SampleDataInitializer(
            RoutingConfigService routingConfigService,
            RoutingScoreService routingScoreService
    ) {
        this.routingConfigService = routingConfigService;
        this.routingScoreService = routingScoreService;
    }

    /**
     * Inserts sample routing algorithms, fallback connectors, and score data.
     *
     * @param args startup arguments supplied by Spring Boot
     */
    @Override
    public void run(String... args) {
        ConnectorChoice stripe = new ConnectorChoice("stripe", "mca_1");
        ConnectorChoice adyen = new ConnectorChoice("adyen", "mca_2");
        ConnectorChoice checkout = new ConnectorChoice("checkout", "mca_3");

        seedPriorityProfile(stripe, adyen, checkout);
        seedSingleProfile(stripe, adyen);
        seedVolumeProfile(stripe, adyen, checkout);
        seedRuleProfile(stripe, adyen, checkout);
        seedScores();
    }

    private void seedPriorityProfile(ConnectorChoice stripe, ConnectorChoice adyen, ConnectorChoice checkout) {
        routingConfigService.updateDefaults("profile_priority", TransactionType.PAYMENT, List.of(stripe, adyen, checkout));
        RoutingAlgorithm algorithm = routingConfigService.upsertAlgorithm(new RoutingAlgorithmRequest(
                "routing_priority_sample",
                "merchant_demo",
                "profile_priority",
                TransactionType.PAYMENT,
                AlgorithmType.PRIORITY,
                null,
                List.of(stripe, adyen, checkout),
                null,
                null,
                null
        ));
        routingConfigService.activate(algorithm.algorithmId());
    }

    private void seedSingleProfile(ConnectorChoice stripe, ConnectorChoice fallback) {
        routingConfigService.updateDefaults("profile_single", TransactionType.PAYMENT, List.of(fallback));
        RoutingAlgorithm algorithm = routingConfigService.upsertAlgorithm(new RoutingAlgorithmRequest(
                "routing_single_sample",
                "merchant_demo",
                "profile_single",
                TransactionType.PAYMENT,
                AlgorithmType.SINGLE,
                stripe,
                null,
                null,
                null,
                null
        ));
        routingConfigService.activate(algorithm.algorithmId());
    }

    private void seedVolumeProfile(ConnectorChoice stripe, ConnectorChoice adyen, ConnectorChoice checkout) {
        routingConfigService.updateDefaults("profile_volume", TransactionType.PAYMENT, List.of(stripe, adyen, checkout));
        RoutingAlgorithm algorithm = routingConfigService.upsertAlgorithm(new RoutingAlgorithmRequest(
                "routing_volume_sample",
                "merchant_demo",
                "profile_volume",
                TransactionType.PAYMENT,
                AlgorithmType.VOLUME_SPLIT,
                null,
                null,
                List.of(
                        new ConnectorVolumeSplit(60, stripe),
                        new ConnectorVolumeSplit(30, adyen),
                        new ConnectorVolumeSplit(10, checkout)
                ),
                null,
                null
        ));
        routingConfigService.activate(algorithm.algorithmId());
    }

    private void seedRuleProfile(ConnectorChoice stripe, ConnectorChoice adyen, ConnectorChoice checkout) {
        routingConfigService.updateDefaults("profile_rule", TransactionType.PAYMENT, List.of(stripe, adyen, checkout));

        RoutingRule visaUsHighValue = new RoutingRule(
                "visa_us_high_value",
                new RoutingOutput(RoutingOutputType.PRIORITY, null, List.of(adyen, stripe, checkout), null),
                List.of(new IfStatement(
                        List.of(
                                new Condition("payment_method", ComparisonOperator.EQUALS, "card", Map.of()),
                                new Condition("card_network", ComparisonOperator.EQUALS, "visa", Map.of()),
                                new Condition("billing_country", ComparisonOperator.EQUALS, "US", Map.of()),
                                new Condition("amount", ComparisonOperator.GREATER_THAN_OR_EQUALS, 10000, Map.of())
                        ),
                        null
                ))
        );

        RoutingAlgorithm algorithm = routingConfigService.upsertAlgorithm(new RoutingAlgorithmRequest(
                "routing_rule_sample",
                "merchant_demo",
                "profile_rule",
                TransactionType.PAYMENT,
                AlgorithmType.RULE_BASED,
                null,
                null,
                null,
                List.of(visaUsHighValue),
                new RoutingOutput(RoutingOutputType.PRIORITY, null, List.of(stripe, checkout), null)
        ));
        routingConfigService.activate(algorithm.algorithmId());
    }

    private void seedScores() {
        routingScoreService.updateScore(new RoutingScoreUpdateRequest(
                "merchant_demo", "profile_priority", "pay_seed_1", "adyen", "mca_2", "AUTHORIZED"
        ));
        routingScoreService.updateScore(new RoutingScoreUpdateRequest(
                "merchant_demo", "profile_priority", "pay_seed_2", "stripe", "mca_1", "FAILED"
        ));
        routingScoreService.updateScore(new RoutingScoreUpdateRequest(
                "merchant_demo", "profile_rule", "pay_seed_3", "adyen", "mca_2", "AUTHORIZED"
        ));
    }
}
