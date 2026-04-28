package com.mobi.routing.api;

import com.mobi.routing.api.dto.RoutingAlgorithmRequest;
import com.mobi.routing.application.RoutingConfigService;
import com.mobi.routing.domain.ConnectorChoice;
import com.mobi.routing.domain.RoutingAlgorithm;
import com.mobi.routing.domain.TransactionType;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.*;

/**
 * RoutingConfigController participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
 */
@RestController
@RequestMapping("/routing")
public class RoutingConfigController {
    private final RoutingConfigService routingConfigService;

    /**
     * Executes the RoutingConfigController step of the routing service flow.
     *
     */
    public RoutingConfigController(RoutingConfigService routingConfigService) {
        this.routingConfigService = routingConfigService;
    }

    /**
     * Executes the upsertAlgorithm step of the routing service flow.
     *
     */
    @PostMapping("/algorithms")
    public RoutingAlgorithm upsertAlgorithm(@Valid @RequestBody RoutingAlgorithmRequest request) {
        return routingConfigService.upsertAlgorithm(request);
    }

    /**
     * Executes the activate step of the routing service flow.
     *
     */
    @PostMapping("/algorithms/{algorithmId}/activate")
    public RoutingAlgorithm activate(@PathVariable String algorithmId) {
        return routingConfigService.activate(algorithmId);
    }

    /**
     * Executes the active step of the routing service flow.
     *
     */
    @GetMapping("/algorithms/active")
    public RoutingAlgorithm active(
            @RequestParam String merchantId,
            @RequestParam String profileId,
            @RequestParam TransactionType transactionType
    ) {
        return routingConfigService.getActive(merchantId, profileId, transactionType);
    }

    /**
     * Executes the updateDefaults step of the routing service flow.
     *
     */
    @PutMapping("/defaults")
    public List<ConnectorChoice> updateDefaults(
            @RequestParam String profileId,
            @RequestParam TransactionType transactionType,
            @RequestBody List<ConnectorChoice> connectors
    ) {
        return routingConfigService.updateDefaults(profileId, transactionType, connectors);
    }
}
