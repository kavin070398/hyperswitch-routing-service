package com.mobi.routing.application;

import com.mobi.routing.api.dto.RoutingAlgorithmRequest;
import com.mobi.routing.api.dto.RoutingDecisionRequest;
import com.mobi.routing.api.dto.RoutingDecisionResponse;
import com.mobi.routing.domain.*;
import com.mobi.routing.dynamic.*;
import com.mobi.routing.eligibility.*;
import com.mobi.routing.engine.*;
import com.mobi.routing.fallback.FallbackRoutingService;
import com.mobi.routing.repository.*;
import com.mobi.routing.telemetry.RoutingDecisionTraceService;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests the complete routing decision orchestration flow.
 */
class RoutingDecisionServiceTest {
    /**
     * Verifies algorithm resolution, static routing, dynamic routing, eligibility, fallback, and response generation.
     */
    @Test
    void decideReturnsOrderedConnectors() {
        InMemoryRoutingAlgorithmRepository algorithmRepository = new InMemoryRoutingAlgorithmRepository();
        InMemoryDefaultRoutingConfigRepository defaultRepository = new InMemoryDefaultRoutingConfigRepository();
        InMemoryRoutingScoreRepository scoreRepository = new InMemoryRoutingScoreRepository();

        RoutingConfigService configService = new RoutingConfigService(algorithmRepository, defaultRepository);
        ConnectorChoice stripe = new ConnectorChoice("stripe", "mca_1");
        ConnectorChoice adyen = new ConnectorChoice("adyen", "mca_2");

        RoutingAlgorithm algorithm = configService.upsertAlgorithm(new RoutingAlgorithmRequest(
                null,
                "merchant_1",
                "profile_1",
                TransactionType.PAYMENT,
                AlgorithmType.PRIORITY,
                null,
                List.of(stripe, adyen),
                null,
                null,
                null
        ));
        configService.activate(algorithm.algorithmId());

        RoutingDecisionService service = new RoutingDecisionService(
                new RoutingAlgorithmResolver(algorithmRepository),
                new StaticRoutingEngine(new RuleEvaluator(new ConditionEvaluator(), new VolumeSplitSelector()), new VolumeSplitSelector()),
                new DynamicRoutingEngine(List.of(
                        new SuccessRateRoutingStrategy(scoreRepository),
                        new EliminationRoutingStrategy(scoreRepository),
                        new ContractBasedRoutingStrategy(scoreRepository)
                )),
                new DynamicRoutingConfigService(true, true, true),
                new EligibilityService(
                        new MerchantConnectorAccountService(new InMemoryMerchantConnectorAccountRepository()),
                        new CapabilityGraphService(new InMemoryConnectorCapabilityRepository()),
                        true
                ),
                new FallbackRoutingService(defaultRepository),
                new RoutingDecisionTraceService()
        );

        RoutingDecisionResponse response = service.decide(new RoutingDecisionRequest(
                "merchant_1",
                "profile_1",
                TransactionType.PAYMENT,
                new RoutingFacts(1000L, "USD", "card", "credit", "visa", null, null, null, null, "US", null, null, null, null, null, null, null, Map.of()),
                null,
                List.of(stripe, adyen),
                "req_1"
        ));

        assertThat(response.connectors()).containsExactly(stripe, adyen);
        assertThat(response.routingApproach()).isEqualTo(RoutingApproach.PRIORITY_ROUTING);
        assertThat(response.decisionTraceId()).startsWith("rt_");
    }
}
