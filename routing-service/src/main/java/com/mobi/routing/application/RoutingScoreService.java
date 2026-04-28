package com.mobi.routing.application;

import com.mobi.routing.api.dto.RoutingScoreUpdateRequest;
import com.mobi.routing.repository.RoutingScoreRepository;
import org.springframework.stereotype.Service;

/**
 * RoutingScoreService participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
 */
@Service
public class RoutingScoreService {
    private final RoutingScoreRepository scoreRepository;

    /**
     * Executes the RoutingScoreService step of the routing service flow.
     *
     */
    public RoutingScoreService(RoutingScoreRepository scoreRepository) {
        this.scoreRepository = scoreRepository;
    }

    /**
     * Executes the updateScore step of the routing service flow.
     *
     */
    public void updateScore(RoutingScoreUpdateRequest request) {
        scoreRepository.updateFromAttemptStatus(request.profileId(), request.connectorLabel(), request.status());
    }
}
