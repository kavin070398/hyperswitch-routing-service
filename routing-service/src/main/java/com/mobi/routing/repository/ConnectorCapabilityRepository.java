package com.mobi.routing.repository;

import com.mobi.routing.domain.*;

/**
 * ConnectorCapabilityRepository participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
 */
public interface ConnectorCapabilityRepository {
    /**
     * Defines the isSupported contract used by the routing service.
     *
     */
    boolean isSupported(ConnectorChoice choice, TransactionType transactionType, RoutingFacts facts);
}
