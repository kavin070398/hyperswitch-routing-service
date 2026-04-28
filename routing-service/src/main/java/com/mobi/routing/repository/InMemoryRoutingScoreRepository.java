package com.mobi.routing.repository;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

/**
 * InMemoryRoutingScoreRepository participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
 */
@Repository
public class InMemoryRoutingScoreRepository implements RoutingScoreRepository {
    private final Map<String, Double> successScores = new ConcurrentHashMap<>();
    private final Map<String, Double> contractScores = new ConcurrentHashMap<>();
    private final Set<String> eliminated = ConcurrentHashMap.newKeySet();

    /**
     * Executes the successScore step of the routing service flow.
     *
     */
    @Override
    public double successScore(String profileId, String connectorLabel) {
        return successScores.getOrDefault(key(profileId, connectorLabel), 0.5);
    }

    /**
     * Executes the isEliminated step of the routing service flow.
     *
     */
    @Override
    public boolean isEliminated(String profileId, String connectorLabel) {
        return eliminated.contains(key(profileId, connectorLabel));
    }

    /**
     * Executes the hasContract step of the routing service flow.
     *
     */
    @Override
    public boolean hasContract(String profileId, String connectorLabel) {
        return contractScores.containsKey(key(profileId, connectorLabel));
    }

    /**
     * Executes the contractScore step of the routing service flow.
     *
     */
    @Override
    public double contractScore(String profileId, String connectorLabel) {
        return contractScores.getOrDefault(key(profileId, connectorLabel), 0.0);
    }

    /**
     * Executes the updateFromAttemptStatus step of the routing service flow.
     *
     */
    @Override
    public void updateFromAttemptStatus(String profileId, String connectorLabel, String status) {
        String key = key(profileId, connectorLabel);
        if ("AUTHORIZED".equalsIgnoreCase(status) || "CHARGED".equalsIgnoreCase(status) || "SUCCESS".equalsIgnoreCase(status)) {
            successScores.merge(key, 1.0, (oldValue, value) -> Math.min(1.0, oldValue + 0.05));
            eliminated.remove(key);
        } else if ("FAILED".equalsIgnoreCase(status) || "AUTHENTICATION_FAILED".equalsIgnoreCase(status)) {
            successScores.merge(key, 0.0, (oldValue, value) -> Math.max(0.0, oldValue - 0.10));
            if (successScores.getOrDefault(key, 0.5) < 0.2) {
                eliminated.add(key);
            }
        }
    }

    private String key(String profileId, String connectorLabel) {
        return profileId + "|" + connectorLabel;
    }
}
