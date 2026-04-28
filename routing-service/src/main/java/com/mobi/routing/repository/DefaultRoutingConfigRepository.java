package com.mobi.routing.repository;

import com.mobi.routing.domain.ConnectorChoice;
import com.mobi.routing.domain.TransactionType;
import java.util.List;

/**
 * DefaultRoutingConfigRepository participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
 */
public interface DefaultRoutingConfigRepository {
    /**
     * Defines the findDefaultFallbacks contract used by the routing service.
     *
     */
    List<ConnectorChoice> findDefaultFallbacks(String profileId, TransactionType transactionType);

    /**
     * Defines the saveDefaultFallbacks contract used by the routing service.
     *
     */
    List<ConnectorChoice> saveDefaultFallbacks(String profileId, TransactionType transactionType, List<ConnectorChoice> connectors);
}
