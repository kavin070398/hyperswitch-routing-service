package com.mobi.routing.api;

import com.mobi.routing.api.dto.RoutingDecisionRequest;
import com.mobi.routing.api.dto.RoutingDecisionResponse;
import com.mobi.routing.application.RoutingDecisionService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * RoutingDecisionController participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
 */
@RestController
@RequestMapping("/routing")
public class RoutingDecisionController {
    private final RoutingDecisionService routingDecisionService;

    /**
     * Executes the RoutingDecisionController step of the routing service flow.
     *
     */
    public RoutingDecisionController(RoutingDecisionService routingDecisionService) {
        this.routingDecisionService = routingDecisionService;
    }

    /**
     * Executes the decide step of the routing service flow.
     *
     */
    @PostMapping("/decide")
    public RoutingDecisionResponse decide(@Valid @RequestBody RoutingDecisionRequest request) {
        return routingDecisionService.decide(request);
    }
}
