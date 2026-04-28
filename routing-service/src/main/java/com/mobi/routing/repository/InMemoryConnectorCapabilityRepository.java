package com.mobi.routing.repository;

import com.mobi.routing.domain.*;
import org.springframework.stereotype.Repository;

/**
 * InMemoryConnectorCapabilityRepository participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
 */
@Repository
public class InMemoryConnectorCapabilityRepository implements ConnectorCapabilityRepository {
    /**
     * Executes the isSupported step of the routing service flow.
     *
     */
    @Override
    public boolean isSupported(ConnectorChoice choice, TransactionType transactionType, RoutingFacts facts) {
        return choice.connector() != null && !choice.connector().isBlank();
    }
}
