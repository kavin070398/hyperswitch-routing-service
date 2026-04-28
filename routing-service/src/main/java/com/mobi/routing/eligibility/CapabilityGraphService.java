package com.mobi.routing.eligibility;

import com.mobi.routing.domain.*;
import com.mobi.routing.repository.ConnectorCapabilityRepository;
import org.springframework.stereotype.Service;

/**
 * CapabilityGraphService participates in the routing service domain and preserves the migrated Hyperswitch routing behavior.
 */
@Service
public class CapabilityGraphService {
    private final ConnectorCapabilityRepository repository;

    /**
     * Executes the CapabilityGraphService step of the routing service flow.
     *
     */
    public CapabilityGraphService(ConnectorCapabilityRepository repository) {
        this.repository = repository;
    }

    /**
     * Executes the isSupported step of the routing service flow.
     *
     */
    public boolean isSupported(ConnectorChoice choice, TransactionType transactionType, RoutingFacts facts) {
        return repository.isSupported(choice, transactionType, facts);
    }
}
