package com.mobi.routing.api;

import com.mobi.routing.api.dto.RoutingScoreUpdateRequest;
import com.mobi.routing.application.RoutingScoreService;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.web.bind.annotation.*;

/**
 * RoutingScoreController participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
 */
@RestController
@RequestMapping("/routing/scores")
public class RoutingScoreController {
    private final RoutingScoreService routingScoreService;

    /**
     * Executes the RoutingScoreController step of the routing service flow.
     *
     */
    public RoutingScoreController(RoutingScoreService routingScoreService) {
        this.routingScoreService = routingScoreService;
    }

    /**
     * Executes the update step of the routing service flow.
     *
     */
    @PostMapping("/update")
    public Map<String, Object> update(@Valid @RequestBody RoutingScoreUpdateRequest request) {
        routingScoreService.updateScore(request);
        return Map.of("status", "accepted");
    }
}
