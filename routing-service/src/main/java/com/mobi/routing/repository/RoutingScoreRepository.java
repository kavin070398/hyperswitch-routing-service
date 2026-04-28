package com.mobi.routing.repository;

/**
 * RoutingScoreRepository participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
 */
public interface RoutingScoreRepository {
    /**
     * Defines the successScore contract used by the routing service.
     *
     */
    double successScore(String profileId, String connectorLabel);

    /**
     * Defines the isEliminated contract used by the routing service.
     *
     */
    boolean isEliminated(String profileId, String connectorLabel);

    /**
     * Defines the hasContract contract used by the routing service.
     *
     */
    boolean hasContract(String profileId, String connectorLabel);

    /**
     * Defines the contractScore contract used by the routing service.
     *
     */
    double contractScore(String profileId, String connectorLabel);

    /**
     * Defines the updateFromAttemptStatus contract used by the routing service.
     *
     */
    void updateFromAttemptStatus(String profileId, String connectorLabel, String status);
}
